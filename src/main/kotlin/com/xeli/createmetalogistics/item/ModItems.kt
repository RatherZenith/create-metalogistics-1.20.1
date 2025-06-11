package com.xeli.createmetalogistics.item

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister

object ModItems {
    val ITEMS = DeferredRegister.createItems(LogisticsMod.MODID)

    val manifestItem = ITEMS.registerItem("manifest") {
        ManifestItem(Item.Properties().stacksTo(1))
    }
    val ticketItem = ITEMS.registerItem("ticket") {
        TicketItem(Item.Properties().stacksTo(1))
    }

    val stockManifestReaderBlockItem = ITEMS.registerItem("stock_manifest_reader") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestReaderBlock.get(), Item.Properties())
    }
    val stockManifestCompilerBlockItem = ITEMS.registerItem("stock_manifest_compiler") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestCompilerBlock.get(), Item.Properties())
    }
    val stationChunkLoaderBlockItem = ITEMS.registerItem("station_chunk_loader") {
        StationChunkLoaderBlockItem(ModBlocks.stationChunkLoader.get(), Item.Properties())
    }
    val compilerExpanderBlockItem = ITEMS.registerItem("compiler_expander") {
        BlockItem(ModBlocks.compilerExpanderBlock.get(), Item.Properties())
    }

    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}