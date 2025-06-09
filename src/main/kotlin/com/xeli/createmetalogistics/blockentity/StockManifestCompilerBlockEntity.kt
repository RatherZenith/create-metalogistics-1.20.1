package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ManifestItem
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import kotlin.math.max
import kotlin.math.min

class StockManifestCompilerBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
    pos,
    state
) {
    private var summary: InventorySummary = InventorySummary()
    private var storedTickets: MutableList<TicketData> = mutableListOf()
    private var inventory: ItemStackHandler = object: ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if(slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate)
        }
        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if(slot != 1) return stack
            if(!stack.`is`(ModItems.ticketItem)) return stack
            if(!simulate) {
                LogisticsMod.LOGGER.info("Accepting ticket")
                makeRequest(stack.get(ModDataComponents.TICKET)!!)
            }
            return stack.copyWithCount(stack.count - 1)
            // return super.insertItem(slot, stack, simulate)
        }
        override fun onContentsChanged(slot: Int) {
            setChanged()
            if (!level!!.isClientSide()) {
                level!!.sendBlockUpdated(blockPos, blockState, blockState, 3)
            }
        }
    }
    private var cooldown: Int = 0
    fun numberOfConnectedExpanderBlocks(): Int {
        // search for connected expander blocks
        val searchQueue = mutableSetOf<BlockPos>(blockPos)
        val exclude = mutableSetOf<BlockPos>(blockPos)
        while(searchQueue.size > 0) {
            val current = searchQueue.first()
            searchQueue.remove(current)
            for(direction in Direction.entries) {
                val next = current.offset(direction.normal)
                if(next !in exclude && level!!.getBlockState(next).`is`(ModBlocks.compilerExpanderBlock)) {
                    searchQueue.add(next)
                    exclude.add(next)
                }
            }
        }
        return exclude.size
    }
    fun maxEntries() = min(100 + numberOfConnectedExpanderBlocks() * 100, 8000)
    public fun generateManifest(summary: List<BigItemStack>): Boolean {
        val limitedRequests = summary.take(maxEntries())
            .also{
                LogisticsMod.LOGGER.info("Compiler entries: $it")
            }
            .let {
                ManifestItem.takeFromSourceUntil(it, maxEntries()) {
                    max(ManifestItem.nbtSize(it.stack.save(level!!.registryAccess())).toDouble() / 128, 1.0).toInt()
                }
            }

        val itemStack = ItemStack(ModItems.manifestItem.get())
        itemStack.set(ModDataComponents.MANIFEST, ManifestData(limitedRequests, summary.size))
        inventory.setStackInSlot(0, itemStack)

        return true
    }

    fun makeRequest(ticketData: TicketData) {
        val order = PackageOrderWithCrafts.simple(ticketData.list)
        this.broadcastPackageRequest(LogisticallyLinkedBehaviour.RequestType.REDSTONE, order, null, ticketData.packageAddress)
    }

    companion object {
        fun registerCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
                {
                        be, d -> be.inventory
                }
            )
        }
    }
}
