package com.xeli.createmetalogistics.content.reader

import com.simibubi.create.AllBlockEntityTypes
import com.simibubi.create.AllBlocks
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.IdentifiedInventory
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity
import com.simibubi.create.content.logistics.packager.PackagingRequest
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.ReaderMenu
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import com.xeli.createmetalogistics.util.ownerOptional
import net.createmod.catnip.data.Pair
import net.minecraft.Util
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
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
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import org.apache.commons.lang3.mutable.MutableBoolean
import ru.zznty.create_factory_abstractions.api.generic.stack.GenericStack
import ru.zznty.create_factory_abstractions.generic.key.item.ItemKey
import ru.zznty.create_factory_abstractions.generic.support.GenericOrder
import ru.zznty.create_factory_abstractions.generic.support.GenericPackagerBlockEntity
import ru.zznty.create_factory_abstractions.generic.support.GenericPackagerLinkBlockEntity
import ru.zznty.create_factory_abstractions.generic.support.GenericRequest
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
), MenuProvider, GenericPackagerLinkBlockEntity {
    private var summary: InventorySummary = InventorySummary()
    private var originFreqId: UUID? = null
    private var storedTickets: MutableList<TicketData> = mutableListOf()
    val inventory: ItemStackHandler = Inventory()

    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)
        registries.nbtCtx {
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

        registries.nbtCtx {
            tag.store("QueuedTickets", TicketData.CODEC.listOf(), storedTickets)

            // it seems like sending empty stacks to the player will cause a crash,
            // (no matter what the cause of those empty stacks is)
            tag.store("Manifest", BigItemStack.CODEC.listOf(), summary.stacks.also {
                for ((index, stack) in it.iterator().withIndex()) {
                    if (stack.stack.isEmpty) {
                        LogisticsMod.LOGGER.warn("Empty stack detected in inventory summary in slot $index in ${this@StockManifestReaderBlockEntity} at ${level?.dimension()} ${blockPos}")
                    }
                }
            }.filter { !it.stack.isEmpty && it.count > 0 })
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
            if(summary.getCountOf(bigItemStack.stack) < 0) {
                LogisticsMod.LOGGER.warn("Count of ${bigItemStack.stack} in $this at $blockPos is below 0 (${summary.getCountOf(bigItemStack.stack)})")
                summary.add(bigItemStack.stack, -summary.getCountOf(bigItemStack.stack))
                throw IllegalStateException("Invalid summary count in $this at $blockPos")
            }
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
        PackagerBlockEntity(
            AllBlockEntityTypes.PACKAGER.get(),
            this.blockPos,
            AllBlocks.PACKAGER.defaultState
        ),
        GenericPackagerBlockEntity
    {
        // override fun
        override fun isTooBusyFor(type: RequestType): Boolean {
            return this@StockManifestReaderBlockEntity.isBusy(type)
        }

        override fun attemptToSend(queuedRequests: MutableList<PackagingRequest>) {
            // THIS is where we send a ticket. Package metadata will be lost but address can be retained
            // Collect orders
            LogisticsMod.LOGGER.info("[Fake packager] Attempting to send requested orders $queuedRequests")

            val acceptedRequests = queuedRequests.filter{it !in ignoreOrders}
            if(acceptedRequests.isEmpty()) return

            val address = acceptedRequests.first().address
            val orderId = acceptedRequests.first().orderId

            // Bug in how orders are sent by GenericLogisticsManager (CFA) causes repeated orders,
            // but correct behavior needs the repeat orders to be ignored
            // (also see behavior prior to cfl compat)
            val orders = acceptedRequests.filter { it.address == address && it.orderId == orderId }

            ignoreOrders.addAll(orders)
            queuedRequests.removeAll(orders)

            generateTicket(orders)
        }

        //
        // see:
        //   io.github.nbcss.createfactorycontroller.mixin.PackagerBlockEntityMixin
        //   io.github.nbcss.higherlogisticspatch.mixin.PackagerSharedInventoryMixin
        //    (https://github.com/nbcss/create-higher-logistics-patch/blob/main/src/main/java/io/github/nbcss/higherlogisticspatch/mixin/PackagerSharedInventoryMixin.java)
        // or any other installed mod that adds a packager block entity mixin;
        //  may stop packages from being "requested" or listed by a logistics manager if the PackagerBlockEntity
        //  does not fulfill certain preconditions expected by said functions.
        override fun getAvailableItems(): InventorySummary {
            return summary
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

        var ignoreOrders = mutableSetOf<Any>()
        override fun attemptToSendGeneric(queuedRequests: MutableCollection<GenericRequest>) {
            val requests = ArrayList<PackagingRequest>(queuedRequests.size)
            val requestMapper: MutableMap<GenericRequest, PackagingRequest> = mutableMapOf()
            for (request in queuedRequests) {
                if(request in ignoreOrders) continue
                val key = request.stack.key
                if (key is ItemKey) {
                    val proxyRequest = PackagingRequest(
                        key.stack,
                        request.count(),
                        request.address(),
                        request.linkIndex(),
                        request.finalLink(),
                        request.packageCounter(),
                        request.orderId(),
                        if (request.context() == null) null else request.context()!!.asCrafting()
                    )
                    requests.add(
                        proxyRequest
                    )
                    requestMapper[request] = proxyRequest
                }
            }
            if(requests.isNotEmpty()) {
                attemptToSend(requests)
                val keysToRemove = requestMapper.filter { it.value !in requests }.keys
                queuedRequests.removeAll(keysToRemove)
                ignoreOrders.addAll(keysToRemove)
            }
        }
        private val genericPackager = GenericPackagerBlockEntity.from(this)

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

    override fun lazyTick() {
        fakePackager.ignoreOrders.clear()
    }

    override fun processRequest(
        genericStack: GenericStack,
        address: String,
        linkIndex: Int,
        finalLink: MutableBoolean,
        orderId: Int,
        orderContext: GenericOrder?,
        ignoredHandler: IdentifiedInventory?
    ): Pair<PackagerBlockEntity, GenericRequest>? {
        val packager: PackagerBlockEntity = fakePackagerBlockEntity()

        val key = genericStack.key as? ItemKey ?: return null
        val amount = genericStack.amount
        val stack = key.stack

        val availableCount = summary.getCountOf(stack)
        if (availableCount == 0) return null
        val toWithdraw = min(amount.toDouble(), availableCount.toDouble()).toInt()
        return Pair.of(
            packager,
            GenericRequest.create(genericStack, toWithdraw, address, linkIndex, finalLink, orderId, 0, orderContext)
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

        fun patternIsInManifestReader(pattern: BigItemStack, network: UUID): Boolean {
            for(link in LogisticallyLinkedBehaviour.getAllPresent(network, false)) {
                val be = link.blockEntity
                if(be is StockManifestReaderBlockEntity) {
                    val list = be.getManifestSummary()
                    if(list.getCountOf(pattern.stack) > 0) {
                        return true
                    }
                }
            }
            return false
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
