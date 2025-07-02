package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.AllSoundEvents
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.blockentity.SnapshotReceiver.Companion.generateSingleManifest
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ManifestItem
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.ownerOptional
import com.xeli.createmetalogistics.screen.custom.CompilerMenu
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ByIdMap
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

class StockManifestCompilerBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    private var summary: InventorySummary = InventorySummary()
    private var storedTickets: MutableList<TicketData> = mutableListOf()
    public val inventory: ItemStackHandler = object : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate).also {
                if (!simulate) {
                    onContentsChanged(0)
                }
            }
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            if (slot == 0) {
                return stack.`is`(ModItems.manifestItem)
            }
            return stack.`is`(ModItems.ticketItem)
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (stack.isEmpty) return ItemStack.EMPTY
            if (!isItemValid(slot, stack)) return stack
            if (slot != 1) return stack
            if (!simulate) {
                // accept items
                if (stack.`is`(ModItems.ticketItem)) {
                    makeRequest(stack.get(ModDataComponents.TICKET)!!)
                }
                onContentsChanged(slot)

            }
            return stack.copyWithCount(stack.count - 1)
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
    public var connectedModules: MutableList<BlockPos> = mutableListOf()
        private set

    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)

        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            securityPolicy = SecurityPolicy.entries[tag.getInt("SecurityPolicy")]
            cooldown = tag.getInt("cooldown")
            tag.get("connectedModules").runIfPresent(BlockPos.CODEC.listOf()) {
                connectedModules = it.toMutableList()
            }

            inventory.deserializeNBT(registries, tag)
        }
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)

        // registries.createSerializationContext(NbtOps.INSTANCE)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.putInt("SecurityPolicy", securityPolicy.ordinal)
            tag.putInt("cooldown", cooldown)
            tag.store("connectedModules", BlockPos.CODEC.listOf(), connectedModules)

            tag.put("inventory", inventory.serializeNBT(registries))
        }
    }

    private var cooldown: Int = 0
    public var securityPolicy = SecurityPolicy.SAME_ORIGIN

    override fun tick() {
        super.tick()
        if (cooldown > 10 && cooldown <= 30) {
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
        if (cooldown <= 0) {
            return
        }
        cooldown--
    }


    /*private fun numberOfConnectedExpanderBlocks(): Int {
        // search for connected expander blocks
        val searchQueue = mutableSetOf<BlockPos>(blockPos)
        val exclude = mutableSetOf<BlockPos>(blockPos)
        while (searchQueue.size > 0) {
            val current = searchQueue.first()
            searchQueue.remove(current)
            for (direction in Direction.entries) {
                val next = current.offset(direction.normal)
                if (next !in exclude && level!!.getBlockState(next).`is`(ModBlocks.compilerExpanderBlock)) {
                    searchQueue.add(next)
                    exclude.add(next)
                }
            }
        }
        return exclude.size
    }*/

    private fun <T> ItemStack.erase(holder: DeferredHolder<DataComponentType<*>, DataComponentType<T>>): ItemStack =
        copy().also {
            it.set<T>(holder, null)
        }

    private fun removeMetadata(stack: BigItemStack): BigItemStack = when {
        // remove metadata from items when necessary - i.e. from tickets and manifests, to avoid
        // including their data inside manifests when they're stored in a network
        stack.stack.get(ModDataComponents.TICKET) != null -> {
            BigItemStack(
                stack.stack.erase(ModDataComponents.TICKET),
                stack.count
            )
        }

        stack.stack.get(ModDataComponents.MANIFEST) != null -> {
            BigItemStack(
                stack.stack.erase(ModDataComponents.MANIFEST),
                stack.count
            )
        }

        else -> stack
    }

    fun maxEntries() = 8000 // min(100 + numberOfConnectedExpanderBlocks() * 100, 8000)

    fun generateManifest(summary: List<BigItemStack>): Boolean {
        if (cooldown > 0) {
            return false
        }
        val sizeOfFun = fun(stack: BigItemStack): Int {
            return max(ManifestItem.nbtSize(stack.stack.save(level!!.registryAccess())).toDouble() / 128, 1.0).toInt()
        }

        val receivers = buildList {
            add(CompilerSnapshotReceiver(this@StockManifestCompilerBlockEntity, sizeOfFun, maxEntries(), behaviour.freqId))
            for (module in validExpansionModules()) {
                add(ModuleSnapshotReceiver(module, sizeOfFun, module.maxEntries(), behaviour.freqId))
            }
        }
        SnapshotReceiver.distributeItemsToAllReceivers(receivers, summary)

        /*val itemStack = ItemStack(ModItems.manifestItem.get())
        itemStack.set(
            ModDataComponents.MANIFEST, ManifestData(
                list = limitedRequests,
                sourceSize = summary.size,
                originNetworkId = Optional.of(behaviour.freqId)
            )
        )*/

        cooldown = 80

        return true
    }

    private class CompilerSnapshotReceiver(
        val be: StockManifestCompilerBlockEntity,
        val sizeOfFun: (BigItemStack) -> Int,
        override val capacity: Int,
        val originFrequency: UUID
    ) : SnapshotReceiver<BigItemStack> {
        override val BigItemStack.sizeOf: Int
            get() = sizeOfFun(this)

        override fun consumeItems(
            items: List<BigItemStack>,
            startIndex: Int,
            stopIndex: Int
        ): SnapshotReceiver.ConsumptionResult<BigItemStack> {
            val (data, result) = generateSingleManifest(items, startIndex, stopIndex)

            val itemStack = ItemStack(ModItems.manifestItem.get())
            itemStack.set(
                ModDataComponents.MANIFEST,
                ManifestData(
                    list = data.list,
                    sourceSize = data.sourceSize,
                    originNetworkId = Optional.of(originFrequency),
                    sourceRangeStart = Optional.of(data.slice.first),
                    sourceRangeEnd = Optional.of(data.slice.second)
                )
            )
            be.inventory.setStackInSlot(0, itemStack)

            return result
        }
    }

    private class ModuleSnapshotReceiver(
        val be: CompilerExpansionModuleBlockEntity,
        val sizeOfFun: (BigItemStack) -> Int,
        override val capacity: Int,
        val originFrequency: UUID
    ) : SnapshotReceiver<BigItemStack> {
        override val BigItemStack.sizeOf: Int
            get() = sizeOfFun(this)

        override fun consumeItems(
            items: List<BigItemStack>,
            startIndex: Int,
            stopIndex: Int
        ): SnapshotReceiver.ConsumptionResult<BigItemStack> {
            val (data, result) = generateSingleManifest(items, startIndex, stopIndex)

            val itemStack = ItemStack(ModItems.manifestItem.get())
            itemStack.set(
                ModDataComponents.MANIFEST,
                ManifestData(
                    list = data.list,
                    sourceSize = data.sourceSize,
                    originNetworkId = Optional.of(originFrequency),
                    sourceRangeStart = Optional.of(data.slice.first),
                    sourceRangeEnd = Optional.of(data.slice.second)
                )
            )
            be.acceptManifestTrigger(itemStack)

            return result
        }
    }

    fun drops() {
        val inv = SimpleContainer(inventory.slots)
        for (i in 0 until inventory.slots) {
            inv.setItem(i, inventory.getStackInSlot(i))
        }

        Containers.dropContents(level!!, worldPosition, inv)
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
            val BY_ID = ByIdMap.continuous(
                SecurityPolicy::ordinal,
                SecurityPolicy.entries.toTypedArray(),
                ByIdMap.OutOfBoundsStrategy.ZERO
            )

            val ID_STREAM_CODEC = ByteBufCodecs.idMapper(
                BY_ID, SecurityPolicy::ordinal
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
    }

    override fun createMenu(i: Int, inventory: Inventory, player: Player): AbstractContainerMenu {
        return CompilerMenu(i, inventory, this, securityPolicy, validExpansionModules().size)
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.stock_manifest_compiler")
    }

    fun playerTryMakeEdit(player: Player, policy: SecurityPolicy) {
        if (player.canInteractWithBlock(blockPos, 4.0)) {
            if (behaviour.mayAdministrate(player)) {
                this.securityPolicy = policy
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.stock_manifest_compiler.access_denied"),
                    false
                )
            }
        }
    }

    fun validExpansionModules() = connectedModules.mapNotNull { pos ->
        level?.getBlockEntity(pos) as? CompilerExpansionModuleBlockEntity
    }

}
