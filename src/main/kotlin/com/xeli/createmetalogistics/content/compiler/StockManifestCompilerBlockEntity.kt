package com.xeli.createmetalogistics.content.compiler

import com.simibubi.create.AllSoundEvents
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.MyConfig
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.content.compiler.distribution.CompilerSnapshotReceiver
import com.xeli.createmetalogistics.content.compiler.distribution.ModuleSnapshotReceiver
import com.xeli.createmetalogistics.content.compiler.distribution.SnapshotReceiver
import com.xeli.createmetalogistics.item.ManifestItem
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.CompilerMenu
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import com.xeli.createmetalogistics.util.filterHasInNetwork
import com.xeli.createmetalogistics.util.ownerOptional
import net.minecraft.Util
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.registries.DeferredHolder
import ru.zznty.create_factory_abstractions.generic.support.GenericLogisticsManager
import ru.zznty.create_factory_abstractions.generic.support.GenericOrder
import net.minecraft.world.entity.player.Inventory as PlayerInventory

// Stock manifest reader BE:
/*
    `generateManifest` triggered by StockManifestCompilerBlock.triggerManifest (triggered by redstone signal, limited by cooldown period)
    "manifest" consists of a full list of item stacks, that list is split into "snapshot" slices,
    metadata is added, and then the slices are distributed between SnapshotReceiver instances
    (which can be stock manifest compilers or expansion modules).

    Menu for item interaction/adjusting `securityPolicy` and `acceptancePolicy` modes
 */
class StockManifestCompilerBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    val inventory: ItemStackHandler = Inventory()
    var connectedModules: MutableList<BlockPos> = mutableListOf()
        private set

    @get:Synchronized
    @set:Synchronized
    private var cooldown: Int = 0
    // private var generateManifestNextTick = false
    var securityPolicy: SecurityPolicy = SecurityPolicy.default
    var acceptancePolicy: AcceptancePolicy = AcceptancePolicy.default

    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)
        registries.nbtCtx {
            securityPolicy = SecurityPolicy.entries[tag.getInt("SecurityPolicy")]
            acceptancePolicy = AcceptancePolicy.entries[tag.getInt("AcceptancePolicy")]
            cooldown = tag.getInt("cooldown")
            if(cooldown == -1) {
                cooldown = 0
                // Probably not useful or necessary,
                // generateManifestNextTick = true
            }
            tag.get("connectedModules").runIfPresent(BlockPos.CODEC.listOf()) {
                connectedModules = it.toMutableList()
            }

            inventory.deserializeNBT(registries, tag.getCompound("inventory"))
        }
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)

        // registries.createSerializationContext(NbtOps.INSTANCE)
        registries.nbtCtx {
            tag.putInt("SecurityPolicy", securityPolicy.ordinal)
            tag.putInt("AcceptancePolicy", acceptancePolicy.ordinal)
            tag.putInt("cooldown", cooldown)
            tag.store("connectedModules", BlockPos.CODEC.listOf(), connectedModules)

            tag.put("inventory", inventory.serializeNBT(registries))
        }
    }

    override fun tick() {
        super.tick()
        if (cooldown <= 0) {
            return
        }
        if ((cooldown % 80) > 10 && (cooldown % 80) <= 30) {
            level?.playSound(
                null, blockPos, SoundEvent.createFixedRangeEvent(
                    AllSoundEvents.SCROLL_VALUE.id,
                    12.0f
                ), SoundSource.BLOCKS, 0.2f, level!!.random.nextFloat() * 1f + 0.5f
            )
            level?.playSound(
                null, blockPos, SoundEvent.createFixedRangeEvent(
                    SoundEvents.CALCITE_HIT.location,
                    12.0f
                ), SoundSource.BLOCKS, 0.15f, level!!.random.nextFloat() * 1.95f
            )
        }
        if (cooldown == 1) {
            level?.playSound(
                null, blockPos, SoundEvent.createFixedRangeEvent(
                    AllSoundEvents.DESK_BELL_USE.id,
                    8.0f
                ), SoundSource.BLOCKS, 0.6f, 1.0f
            )
        }
        cooldown--
    }

    override fun invalidate() {
        super.invalidate()
        invalidateCapabilities()
    }

    // Related methods
    fun drops() {
        val inv = SimpleContainer(inventory.slots)
        for (i in 0 until inventory.slots) {
            inv.setItem(i, inventory.getStackInSlot(i))
        }
        Containers.dropContents(level!!, worldPosition, inv)
    }

    // Menu provider methods
    override fun createMenu(i: Int, inventory: PlayerInventory, player: Player): AbstractContainerMenu {
        return CompilerMenu(i, inventory, this, securityPolicy, acceptancePolicy, validExpansionModules().size)
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.stock_manifest_compiler")
    }

    // Related methods
    fun playerTryMakeEdit(player: Player, policy: SecurityPolicy) {
        if (player.canInteractWithBlock(blockPos, 4.0)) {
            if (behaviour.mayAdministrate(player)) {
                this.securityPolicy = policy
                setChanged()
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.stock_manifest_compiler.access_denied"),
                    false
                )
            }
        }
    }
    fun playerTryMakeEdit(player: Player, policy: AcceptancePolicy) {
        if (player.canInteractWithBlock(blockPos, 4.0)) {
            if (behaviour.mayAdministrate(player)) {
                this.acceptancePolicy = policy
                setChanged()
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.stock_manifest_compiler.access_denied"),
                    false
                )
            }
        }
    }

    // Block functionality
    fun maxEntries() = MyConfig.manifestMaxBytes
    fun validExpansionModules() = connectedModules.mapNotNull { pos ->
        level?.getBlockEntity(pos) as? CompilerExpansionModuleBlockEntity
    }

    fun generateManifest(summary: List<BigItemStack>): Boolean {
        if (cooldown > 0 || cooldown == -1) {
            return false
        }
        cooldown = -1
        val expansionModules = validExpansionModules()
        val task = Runnable {
            val sizeOfFun = fun(stack: BigItemStack): Int {
                val itemEncoding = stack.stack.save(level!!.registryAccess())
                return ManifestItem.nbtSize(itemEncoding).toInt()
            }

            val summaryToSend = summary.map(::removeMetadata)

            val receivers = buildList {
                add(
                    CompilerSnapshotReceiver(
                        be = this@StockManifestCompilerBlockEntity,
                        sizeOfFun = sizeOfFun,
                        capacity = maxEntries(),
                        originFrequency = behaviour.freqId,
                        originOwnerId = behaviour.ownerOptional
                    )
                )
                for (module in expansionModules) {
                    add(
                        ModuleSnapshotReceiver(
                            be = module,
                            sizeOfFun = sizeOfFun,
                            capacity = module.maxEntries(),
                            originFrequency = behaviour.freqId,
                            originOwnerId = behaviour.ownerOptional
                        )
                    )
                }
            }
            val receivedSnapshots = SnapshotReceiver.distributeToAllReceivers(receivers, summaryToSend)
            val remainingSnapshotReceivers = receivers - receivedSnapshots

            for (receiver in remainingSnapshotReceivers) {
                if (receiver is ModuleSnapshotReceiver) {
                    receiver.generateBlankManifest(
                        ManifestData(listOf(), summaryToSend.size)
                    )
                }
            }
            cooldown =
                baseCooldown + (receivedSnapshots.size * CompilerExpansionModuleBlockEntity.cooldownModifier).toInt()
        }
        Util.backgroundExecutor().submit(task)
        return true
    }

    fun makeRequest(ticketData: TicketData) {
        if (!securityPolicy.canTicketMakeRequest(this, ticketData)) {
            // Make failure sound
            level?.playSound(null, blockPos, AllSoundEvents.DENY.mainEvent, SoundSource.BLOCKS, 0.5f, 1.0f)
            // com.simibubi.create.AllSoundEvents.DENY.playAt(level, worldPosition, 0.5f, 1.0f, false)
            return
        }
        if(level?.isClientSide == false) {
            val order = PackageOrderWithCrafts.simple(ticketData.list)
            GenericLogisticsManager.broadcastPackageRequest(
                this.behaviour.freqId,
                LogisticallyLinkedBehaviour.RequestType.REDSTONE,
                GenericOrder.of(order),
                null,
                ticketData.packageAddress
            )
        }

        // Make success sound
        level?.playSound(null, blockPos, AllSoundEvents.STOCK_LINK.mainEvent, SoundSource.BLOCKS, 1.0f, 1.0f)
        // com.simibubi.create.AllSoundEvents.STOCK_LINK.playAt(level, worldPosition, 1.0f, 1.0f, false);
        // Make success particles
        // ...
    }

    fun playGenerateManifestSound() {
        level?.playSound(null, blockPos, SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.BLOCKS, 1.0f, 1.5f + level!!.random.nextFloat() * 0.5f)
    }

    companion object {
        fun registerCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
                { be, d ->
                    be.inventory
                }
            )
        }

        val baseCooldown
            get() = MyConfig.compilerCooldown
    }

    private fun <T> ItemStack.eraseComponent(holder: DeferredHolder<DataComponentType<*>, DataComponentType<T>>): ItemStack =
        copy().also {
            it.set<T>(holder, null)
        }

    private fun removeMetadata(stack: BigItemStack): BigItemStack = when {
        // remove metadata from items when necessary - i.e. from tickets and manifests, to avoid
        // including their data inside manifests when they're stored in a network
        stack.stack.get(ModDataComponents.TICKET) != null -> {
            BigItemStack(
                stack.stack.eraseComponent(ModDataComponents.TICKET),
                stack.count
            )
        }

        stack.stack.get(ModDataComponents.MANIFEST) != null -> {
            BigItemStack(
                stack.stack.eraseComponent(ModDataComponents.MANIFEST),
                stack.count
            )
        }

        else -> stack
    }

    private inner class Inventory : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            // if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate).also {
                if (!simulate) {
                    onContentsChanged(slot)
                }
            }
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            if (slot == 0) {
                return stack.`is`(ModItems.manifestItem)
            }
            if (!stack.`is`(ModItems.ticketItem) || !stack.has(ModDataComponents.TICKET)) {
                return false
            }
            if(level!!.isClientSide) {
                // cannot fully simulate the block's stock network (or behaviour) on the client,
                // but we want tickets to be accepted in the screen
                return true
            }
            when (acceptancePolicy) {
                AcceptancePolicy.ACCEPT_PARTIAL_CONSUME_ALL -> return true
                AcceptancePolicy.REQUIRE_ALL -> {
                    val data = stack.get(ModDataComponents.TICKET)!!
                    val network = this@StockManifestCompilerBlockEntity.behaviour
                    val remainder = data.filterHasInNetwork(network).second
                    return remainder.isEmpty()
                }
                AcceptancePolicy.ACCEPT_PARTIAL_CONSUME_PART -> return true
            }
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (stack.isEmpty) return ItemStack.EMPTY
            if (!isItemValid(slot, stack)) return stack
            if (slot != 1) return stack
            if (!getStackInSlot(1).isEmpty) return stack
            if(level!!.isClientSide) {
                // cannot fully simulate the block's stock network (or behaviour) on the client,
                // but we want tickets to be accepted in the screen
                if(!simulate) {
                    onContentsChanged(slot)
                }
                return stack.copyWithCount(stack.count - 1)
            }
            return acceptancePolicy.processTicketWith(
                stack = stack,
                behaviour = behaviour,
                sendRequest = {
                    ticketData ->
                    // To make a request from the stock network
                    if (!simulate) {
                        makeRequest(ticketData)
                    }
                },
                placeInOutput = {
                    ticketData ->
                    if(!simulate) {
                        super.setStackInSlot(1, stack.copy().also {
                            it.set(ModDataComponents.TICKET, ticketData)
                        })
                        onContentsChanged(slot)
                    }
                }
            )
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            if (slot == 1) {
                if (stack.`is`(ModItems.ticketItem)) {
                    if(!level!!.isClientSide) {
                        val resultStack = acceptancePolicy.processTicketWith(
                            stack = stack,
                            behaviour = behaviour,
                            sendRequest = this@StockManifestCompilerBlockEntity::makeRequest,
                            placeInOutput = {
                                    ticketData ->
                                super.setStackInSlot(1, stack.copy().also {
                                    it.set(ModDataComponents.TICKET, ticketData)
                                })
                                onContentsChanged(slot)
                            }
                        )
                        if(resultStack == stack) {
                            Block.popResource(level!!, blockPos, resultStack)
                        }
                    }

                }
            } else if (slot == 0) {
                super.setStackInSlot(slot, stack)
            }
        }

        override fun onContentsChanged(slot: Int) {
            setChanged()
            if (!level!!.isClientSide()) {
                level!!.sendBlockUpdated(blockPos, blockState, blockState, 3)
            }
        }
    }
}
