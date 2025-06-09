package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.AllBlockEntityTypes
import com.simibubi.create.AllBlocks
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.IdentifiedInventory
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity
import com.simibubi.create.content.logistics.packager.PackagingRequest
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import net.createmod.catnip.data.Pair
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.state.BlockState
import org.apache.commons.lang3.mutable.MutableBoolean
import kotlin.math.min

class StockManifestReaderBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestReaderBlockEntityType.get(),
    pos,
    state
) {
    private val summary: InventorySummary = InventorySummary().also{it.add(BigItemStack(ItemStack(Items.APPLE), 100))}
    public fun getManifestSummary(): InventorySummary {
        return summary
    }

    private fun takeItemsFromSummary(mergedRequests: PartialMergedRequests) {
        for(bigItemStack in mergedRequests.items) {
            summary.add(bigItemStack.stack, -bigItemStack.count)
        }
    }

    private class PartialMergedRequests(requests: List<PackagingRequest>) {
        val address: String
        val orderId: Int
        val items: List<BigItemStack> = buildList {
            for(request in requests) {
                val itemStack = request.item
                if(!request.isEmpty) {
                    val matchingItem = this.firstOrNull { ItemStack.isSameItemSameComponents(itemStack, it.stack) }
                    if(matchingItem != null) {
                        matchingItem.count += request.count
                    } else {
                        add(BigItemStack(itemStack, request.count))
                    }
                }
            }
        }
        init {
            val first = requests.first()
            address = first.address
            orderId = first.orderId
        }

        fun debugPrint() {
            LogisticsMod.LOGGER.info("Should create a ticket with address: $address, orderId: $orderId, items: $items")
        }
    }

    public fun generateTicket(requests: List<PackagingRequest>): Boolean {
        val mergedRequests = PartialMergedRequests(requests)
            .also{it.debugPrint()}
        takeItemsFromSummary(mergedRequests)

        val itemStack = ItemStack(ModItems.ticketItem.get())
        val itemStackEntity = level?.addFreshEntity(
            ItemEntity(level!!, blockPos.x.toDouble(), blockPos.y.toDouble() + 1.0, blockPos.z.toDouble(), itemStack)
        )
        return true
    }

    fun isBusy() = false

    fun fakePackagerBlockEntity(): PackagerBlockEntity = object: PackagerBlockEntity(AllBlockEntityTypes.PACKAGER.get(), this.blockPos, AllBlocks.PACKAGER.defaultState) {
        // override fun
        override fun isTooBusyFor(type: LogisticallyLinkedBehaviour.RequestType): Boolean {
            return this@StockManifestReaderBlockEntity.isBusy()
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


    fun processRequest(stack: ItemStack, amount: Int, address: String, linkIndex: Int, finalLink: MutableBoolean, orderId: Int, context: PackageOrderWithCrafts, ignoredHandler: IdentifiedInventory?): Pair<PackagerBlockEntity, PackagingRequest>? {
        val packager: PackagerBlockEntity = fakePackagerBlockEntity()

        val availableCount = summary.getCountOf(stack)
        if (availableCount == 0) return null
        val toWithdraw = min(amount.toDouble(), availableCount.toDouble()).toInt()
        return Pair.of(
            packager,
            PackagingRequest.create(stack, toWithdraw, address, linkIndex, finalLink, 0, orderId, context)
        )
    }
}
