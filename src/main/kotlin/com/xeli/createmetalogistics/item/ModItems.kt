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
        Item(Item.Properties())
    }
    val ticketItem = ITEMS.registerItem("ticket") {
        Item(Item.Properties())
    }

    val stockManifestReaderBlockItem = ITEMS.registerItem("stock_manifest_reader") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestReaderBlock.get(), Item.Properties())
    }
    val stockManifestCompilerBlockItem = ITEMS.registerItem("stock_manifest_compiler") {
        LogisticallyLinkedBlockItem(ModBlocks.stockManifestCompilerBlock.get(), Item.Properties())
    }
    val stationChunkLoaderBlockItem = ITEMS.registerItem("station_chunk_loader") {
        BlockItem(ModBlocks.stationChunkLoader.get(), Item.Properties())
    }

    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}