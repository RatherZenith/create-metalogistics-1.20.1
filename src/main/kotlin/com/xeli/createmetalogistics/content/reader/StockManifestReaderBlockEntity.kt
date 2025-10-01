package com.xeli.createmetalogistics.content.reader

import com.simibubi.create.AllBlockEntityTypes
import com.simibubi.create.AllBlocks
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.IdentifiedInventory
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity
import com.simibubi.create.content.logistics.packager.PackagingRequest
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.ReaderMenu
import com.xeli.createmetalogistics.util.EncoderContext
import com.xeli.createmetalogistics.util.ownerOptional
import net.createmod.catnip.data.Pair
import net.minecraft.Util
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import org.apache.commons.lang3.mutable.MutableBoolean
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.min
import net.minecraft.world.entity.player.Inventory as PlayerInventory

// Stock manifest reader BE:
/*
    Store cataloged items inside `summary`
    Connect to create stock networks
    Use com.xeli.createmetalogistics.mixin.LogisticallyLinkedBehaviourMixin to list the fake packager
    (`fakePackager`) as a source of items to the connected stock network
    Override methods of the fake packager so that when an item is requested,
    instead of producing an item, it collects the requests into a ticket.
    Tickets are stored inside `inventory` or `storedTickets`

    Menu for item interaction (insert manifests into input, remove tickets from output slot)
 */
class StockManifestReaderBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestReaderBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    private var summary: InventorySummary = InventorySummary()
    private var originFreqId: UUID? = null
    private var storedTickets: MutableList<TicketData> = mutableListOf()
    val inventory: ItemStackHandler = Inventory()

    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)

        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.get("QueuedTickets").runIfPresent(TicketData.CODEC.listOf()) {
                storedTickets = it.toMutableList()
            }
            tag.get("Manifest").runIfPresent(BigItemStack.CODEC.listOf(), summary::addAllBigItemStacks)
            tag.get("ManifestOriginFreqId").runIfPresent(UUIDUtil.CODEC) {
                originFreqId = it
            }
        }
        inventory.deserializeNBT(registries, tag.getCompound("inventory"))
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)

        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.store("QueuedTickets", TicketData.CODEC.listOf(), storedTickets)

            // it seems like sending empty stacks to the player will cause a crash,
            // (no matter what the cause of those empty stacks is)
            tag.store("Manifest", BigItemStack.CODEC.listOf(), summary.stacks.also {
                for ((index, stack) in it.iterator().withIndex()) {
                    if (stack.stack.isEmpty) {
                        LogisticsMod.LOGGER.info("Empty stack detected in inventory summary in slot $index in ${this@StockManifestReaderBlockEntity} at ${level?.dimension()} ${blockPos}")
                    }
                }
            }.filter { !it.stack.isEmpty })
        }

        originFreqId?.let {
            tag.putUUID("ManifestOriginFreqId", it)
        }
        tag.put("inventory", inventory.serializeNBT(registries))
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
        return ReaderMenu(i, inventory, this)
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.stock_manifest_reader")
    }

    // Block functionality
    fun getManifestSummary(): InventorySummary {
        return summary
    }

    private fun takeItemsFromSummary(mergedRequests: PartialMergedRequests) {
        for (bigItemStack in mergedRequests.items) {
            summary.add(bigItemStack.stack, -bigItemStack.count)
        }
    }

    fun replaceSummaryFromManifest(manifestItem: ItemStack, entity: LivingEntity? = null) {
        if (manifestItem.`is`(ModItems.manifestItem)) {
            level?.playSound(null, blockPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.08f, 1.0f)
            val task = Runnable {
                val data = manifestItem.get(ModDataComponents.MANIFEST)
                originFreqId = data?.originNetworkId?.getOrNull()
                summary = InventorySummary().also {
                    if (data != null) {
                        for (item in data.list) {
                            it.add(item)
                        }
                    }
                }
            }

            Util.backgroundExecutor().submit(task)
            // manifestItem.consume(1, entity)
        }
    }

    private fun tryAddTicketItem() {
        if (storedTickets.isNotEmpty() && inventory.getStackInSlot(0).isEmpty) {
            val ticket = storedTickets.removeFirst()
            val itemStack = ItemStack(ModItems.ticketItem.get())
            itemStack.set(ModDataComponents.TICKET, ticket)
            inventory.setStackInSlot(0, itemStack)
            level?.playSound(null, blockPos, SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.BLOCKS, 1.0f, 1.0f)
        }
    }

    override fun tick() {
        super.tick()
        tryAddTicketItem()
    }

    fun generateTicket(requests: List<PackagingRequest>): Boolean {
        val mergedRequests = PartialMergedRequests(requests)
        // .also{it.debugPrint()}
        takeItemsFromSummary(mergedRequests)
        storedTickets.add(
            TicketData(
                mergedRequests.items,
                mergedRequests.address,
                originNetworkId = Optional.ofNullable(originFreqId),
                requestNetworkOwnerId = behaviour.ownerOptional
            )
        )
        return true
    }

    fun isBusy(requestType: RequestType): Boolean {
        val size = storedTickets.size
        return when (requestType) {
            RequestType.PLAYER -> size >= 50
            RequestType.REDSTONE -> size >= 20
            RequestType.RESTOCK -> size >= 10
        }
    }

    private val fakePackager = object :
        PackagerBlockEntity(AllBlockEntityTypes.PACKAGER.get(), this.blockPos, AllBlocks.PACKAGER.defaultState) {
        // override fun
        override fun isTooBusyFor(type: RequestType): Boolean {
            return this@StockManifestReaderBlockEntity.isBusy(type)
        }

        override fun attemptToSend(queuedRequests: MutableList<PackagingRequest>) {
            // THIS is where we send a ticket. Package metadata will be lost but address can be retained
            // Collect orders
            val address = queuedRequests.first().address
            val orderId = queuedRequests.first().orderId
            val orders = queuedRequests.filter { it.address == address && it.orderId == orderId }

            queuedRequests.removeAll(orders)
            generateTicket(orders)
        }

        override fun triggerStockCheck() {
            // do nothing
        }

        override fun notifyUpdate() {
            // do nothing
        }

        override fun flashLink() {
            // maybe a visual effect?
            // super.flashLink()
        }
    }

    fun fakePackagerBlockEntity(): PackagerBlockEntity = fakePackager


    fun processRequest(
        stack: ItemStack,
        amount: Int,
        address: String,
        linkIndex: Int,
        finalLink: MutableBoolean,
        orderId: Int,
        context: PackageOrderWithCrafts?,
        ignoredHandler: IdentifiedInventory?
    ): Pair<PackagerBlockEntity, PackagingRequest>? {
        val packager: PackagerBlockEntity = fakePackagerBlockEntity()

        val availableCount = summary.getCountOf(stack)
        if (availableCount == 0) return null
        val toWithdraw = min(amount.toDouble(), availableCount.toDouble()).toInt()
        return Pair.of(
            packager,
            PackagingRequest.create(stack, toWithdraw, address, linkIndex, finalLink, 0, orderId, context)
        )
    }

    companion object {

        @JvmStatic
        fun registerCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.stockManifestReaderBlockEntityType.get(),
                { be, d ->
                    be.inventory
                }
            )
        }
    }

    private class PartialMergedRequests(requests: List<PackagingRequest>) {
        val address: String
        val orderId: Int

        init {
            val first = requests.first()
            address = first.address
            orderId = first.orderId
        }

        val items: List<BigItemStack> = buildList {
            for (request in requests) {
                val itemStack = request.item
                if (!request.isEmpty) {
                    val matchingItem = this.firstOrNull { ItemStack.isSameItemSameComponents(itemStack, it.stack) }
                    if (matchingItem != null) {
                        matchingItem.count += request.count
                    } else {
                        add(BigItemStack(itemStack, request.count))
                    }
                }
            }
        }

        fun debugPrint() {
            LogisticsMod.LOGGER.info("Should create a ticket with address: $address, orderId: $orderId, items: $items")
        }
    }

    private inner class Inventory : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate)
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (slot != 1) return stack
            if (!stack.`is`(ModItems.manifestItem)) return stack
            return stack.copyWithCount(stack.count - 1).also {
                if (!simulate) {
                    replaceSummaryFromManifest(manifestItem = stack)
                    this.onContentsChanged(slot)
                }
            }
            // return super.insertItem(slot, stack, simulate)
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            if (slot == 0) {
                return stack.`is`(ModItems.ticketItem)
            }
            return stack.`is`(ModItems.manifestItem)
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            if (slot == 1) {
                if (stack.`is`(ModItems.manifestItem)) {
                    replaceSummaryFromManifest(manifestItem = stack)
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
