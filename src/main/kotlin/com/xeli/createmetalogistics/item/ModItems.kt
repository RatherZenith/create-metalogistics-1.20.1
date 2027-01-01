package com.xeli.createmetalogistics.item

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.compiler.ExpansionModuleBlockItem
import com.xeli.createmetalogistics.content.stations.StationChunkLoaderBlockItem
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockItem
import net.minecraft.network.chat.Component
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredItem
import net.neoforged.neoforge.registries.DeferredRegister

object ModItems {
    val ITEMS: DeferredRegister.Items = DeferredRegister.createItems(LogisticsMod.MODID)

    val manifestItem: DeferredItem<ManifestItem> = ITEMS.registerItem("manifest") {
        ManifestItem(Item.Properties().stacksTo(1))
    }
    val ticketItem: DeferredItem<TicketItem> = ITEMS.registerItem("ticket") {
        TicketItem(Item.Properties().stacksTo(1))
    }

    // Blocks
    val stockManifestCompilerBlockItem: DeferredItem<LogisticallyLinkedBlockItem> =
        ITEMS.registerItem("stock_manifest_compiler") {
            LogisticallyLinkedBlockItem(ModBlocks.stockManifestCompilerBlock.get(), Item.Properties())
        }
    val compilerExpansionModuleBlockItem: DeferredItem<BlockItem> = ITEMS.registerItem("expansion_module") {
        ExpansionModuleBlockItem(ModBlocks.compilerExpansionModuleBlock.get(), Item.Properties())
    }
    val stockManifestReaderBlockItem: DeferredItem<LogisticallyLinkedBlockItem> =
        ITEMS.registerItem("stock_manifest_reader") {
            LogisticallyLinkedBlockItem(ModBlocks.stockManifestReaderBlock.get(), Item.Properties())
        }
    val stationChunkLoaderBlockItem: DeferredItem<StationChunkLoaderBlockItem> =
        ITEMS.registerItem("station_chunk_loader") {
            StationChunkLoaderBlockItem(ModBlocks.stationChunkLoaderBlock.get(), Item.Properties())
        }
    val ticketCrateBlockItem: DeferredItem<LogisticallyLinkedBlockItem> = ITEMS.registerItem("ticket_crate") {
        TicketCrateBlockItem(ModBlocks.ticketCrateBlock.get(), Item.Properties())
    }
    val filterRequesterBlockItem: DeferredItem<LogisticallyLinkedBlockItem> = ITEMS.registerItem("filter_requester") {
        object: LogisticallyLinkedBlockItem(ModBlocks.filterRequesterBlock.get(), Item.Properties()) {
            override fun appendHoverText(
                stack: ItemStack,
                tooltipContext: TooltipContext,
                tooltipComponents: MutableList<Component>,
                tooltipFlag: TooltipFlag
            ) {
                if (tooltipFlag.hasShiftDown()) {
                    tooltipComponents.add(Component.translatable("block.createmetalogistics.filter_requester.tooltip1"))
                    tooltipComponents.add(Component.translatable("block.createmetalogistics.filter_requester.tooltip2"))
                }
                super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag)
            }
        }
    }

    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}