package com.xeli.createmetalogistics.item

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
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
    // (the items for these blocks can be quite complicated, actually)
    val stockManifestCompilerBlockItem: DeferredItem<LogisticallyLinkedBlockItem> = ITEMS.registerItem("stock_manifest_compiler") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestCompilerBlock.get(), Item.Properties())
    }
    val compilerExpansionModuleBlockItem: DeferredItem<BlockItem> = ITEMS.registerItem("expansion_module") {
        ExpansionModuleBlockItem(ModBlocks.compilerExpansionModuleBlock.get(), Item.Properties())
    }
    val stockManifestReaderBlockItem: DeferredItem<LogisticallyLinkedBlockItem> = ITEMS.registerItem("stock_manifest_reader") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestReaderBlock.get(), Item.Properties())
    }
    val stationChunkLoaderBlockItem: DeferredItem<StationChunkLoaderBlockItem> = ITEMS.registerItem("station_chunk_loader") {
        StationChunkLoaderBlockItem(ModBlocks.stationChunkLoader.get(), Item.Properties())
    }

    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}