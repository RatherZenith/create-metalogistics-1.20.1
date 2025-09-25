package com.xeli.createmetalogistics.content.compiler

import com.simibubi.create.AllSoundEvents
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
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
import com.xeli.createmetalogistics.util.EncoderContext
import com.xeli.createmetalogistics.util.filterHasInNetwork
import com.xeli.createmetalogistics.util.ownerOptional
import io.netty.buffer.ByteBuf
import net.minecraft.Util
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ByIdMap
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.function.IntFunction
import kotlin.jvm.optionals.getOrNull
import net.minecraft.world.entity.player.Inventory as PlayerInventory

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
    var securityPolicy: SecurityPolicy = SecurityPolicy.default
    var acceptancePolicy: AcceptancePolicy = AcceptancePolicy.default

    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)

        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            securityPolicy = SecurityPolicy.entries[tag.getInt("SecurityPolicy")]
            acceptancePolicy = AcceptancePolicy.entries[tag.getInt("AcceptancePolicy")]
            cooldown = tag.getInt("cooldown")
            tag.get("connectedModules").runIfPresent(BlockPos.CODEC.listOf()) {
                connectedModules = it.toMutableList()
            }

            inventory.deserializeNBT(registries, tag.getCompound("inventory"))
        }
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)

        // registries.createSerializationContext(NbtOps.INSTANCE)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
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
        if (inventory != null) {
            invalidateCapabilities()
        }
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

    enum class SecurityPolicy(val requiresOwner: Boolean = false, val requiresOrigin: Boolean = false) {
        // For security, players can set 1 of 4 modes;
        // SAME_OWNER means that if the compiler is on a locked network, the ticket must come from a network that's locked
        // and has the same owner
        // SAME_ORIGIN means that the ticket must come from a manifest created by a compiler from this network
        // (i.e. it can't be spoofed by a ticket made by somebody else, and it can't be substituted)

        ANY(),
        SAME_OWNER(requiresOwner = true),
        SAME_ORIGIN(requiresOrigin = true),
        SAME_OWNER_SAME_ORIGIN(requiresOwner = true, requiresOrigin = true);

        fun canTicketMakeRequest(compiler: StockManifestCompilerBlockEntity, ticketData: TicketData): Boolean {
            if (requiresOwner) {
                val owner = compiler.behaviour.ownerOptional
                if (owner.isPresent && owner != ticketData.requestNetworkOwnerId) {
                    return false
                }
            }
            if (requiresOrigin) {
                val originFrequencyId = compiler.behaviour.freqId
                if (originFrequencyId != ticketData.originNetworkId.getOrNull()) {
                    return false
                }
            }
            return true
        }

        open fun getDescription(): Component =
            Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}.description")

        open fun getName(): Component =
            Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}")

        companion object {
            val default = SAME_ORIGIN
            val BY_ID: IntFunction<SecurityPolicy> = ByIdMap.continuous(
                SecurityPolicy::ordinal,
                SecurityPolicy.entries.toTypedArray(),
                ByIdMap.OutOfBoundsStrategy.ZERO
            )

            val ID_STREAM_CODEC: StreamCodec<ByteBuf, SecurityPolicy> = ByteBufCodecs.idMapper(
                BY_ID, SecurityPolicy::ordinal
            )
        }
    }

    enum class AcceptancePolicy {
        ACCEPT_PARTIAL_CONSUME_ALL,
        REQUIRE_ALL,
        ACCEPT_PARTIAL_CONSUME_PART;

        open fun getDescription(): Component =
            Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}.description")

        open fun getName(): Component =
            Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}")

        companion object {
            val default = ACCEPT_PARTIAL_CONSUME_ALL
            val BY_ID: IntFunction<AcceptancePolicy> = ByIdMap.continuous(
                AcceptancePolicy::ordinal,
                AcceptancePolicy.entries.toTypedArray(),
                ByIdMap.OutOfBoundsStrategy.ZERO
            )

            val ID_STREAM_CODEC: StreamCodec<ByteBuf, AcceptancePolicy> = ByteBufCodecs.idMapper(
                BY_ID, AcceptancePolicy::ordinal
            )
        }
    }

    fun makeRequest(ticketData: TicketData) {
        if (!securityPolicy.canTicketMakeRequest(this, ticketData)) {
            // Make failure sound
            level?.playSound(null, blockPos, AllSoundEvents.DENY.mainEvent, SoundSource.BLOCKS, 0.5f, 1.0f)
            // com.simibubi.create.AllSoundEvents.DENY.playAt(level, worldPosition, 0.5f, 1.0f, false)
            return
        }
        val order = PackageOrderWithCrafts.simple(ticketData.list)
        this.broadcastPackageRequest(
            LogisticallyLinkedBehaviour.RequestType.REDSTONE,
            order,
            null,
            ticketData.packageAddress
        )
        // Make success sound
        level?.playSound(null, blockPos, AllSoundEvents.STOCK_LINK.mainEvent, SoundSource.BLOCKS, 1.0f, 1.0f)
        // com.simibubi.create.AllSoundEvents.STOCK_LINK.playAt(level, worldPosition, 1.0f, 1.0f, false);
        // Make success particles
        // ...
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
            when(acceptancePolicy) {
                AcceptancePolicy.ACCEPT_PARTIAL_CONSUME_ALL -> {
                    if (!simulate) {
                        // accept items
                        if (stack.`is`(ModItems.ticketItem)) {
                            makeRequest(stack.get(ModDataComponents.TICKET)!!)
                        }
                        onContentsChanged(slot)

                    }
                    return stack.copyWithCount(stack.count - 1)
                }
                AcceptancePolicy.REQUIRE_ALL -> {
                    val data = stack.get(ModDataComponents.TICKET)!!
                    val remainder = data.filterHasInNetwork(behaviour).second
                    if(remainder.isEmpty()) {
                        if (!simulate) {
                            // accept items
                            if (stack.`is`(ModItems.ticketItem)) {
                                makeRequest(stack.get(ModDataComponents.TICKET)!!)
                            }
                            onContentsChanged(slot)

                        }
                        return stack.copyWithCount(stack.count - 1)
                    }
                    return stack
                }
                AcceptancePolicy.ACCEPT_PARTIAL_CONSUME_PART -> {
                    val data = stack.get(ModDataComponents.TICKET)!!
                    val (itemsHasInNetwork, remainder) = data.filterHasInNetwork(behaviour)
                    if(remainder.isEmpty()) {
                        if (!simulate) {
                            // accept items
                            if (stack.`is`(ModItems.ticketItem)) {
                                makeRequest(data)
                            }
                            onContentsChanged(slot)
                        }
                        return stack.copyWithCount(stack.count - 1)
                    } else {
                        if(itemsHasInNetwork.isNotEmpty()) {
                            // accept items and place the remainder back onto the ticket
                            val acceptData = data.copy(list = itemsHasInNetwork)
                            val remainderData = data.copy(list = remainder)
                            if (!simulate) {
                                if (stack.`is`(ModItems.ticketItem)) {
                                    makeRequest(acceptData)
                                }
                                super.setStackInSlot(1, stack.copy().also {
                                    it.set(ModDataComponents.TICKET, remainderData)
                                })
                                onContentsChanged(slot)
                            }
                            return stack.copyWithCount(stack.count - 1)
                        }
                        return stack
                    }
                }
            }
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            if (slot == 1) {
                if (stack.`is`(ModItems.ticketItem)) {
                    makeRequest(stack.get(ModDataComponents.TICKET)!!)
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
