package com.xeli.createmetalogistics

import com.xeli.createmetalogistics.content.compiler.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlock
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterBlock
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlock
import com.xeli.createmetalogistics.content.stations.StationChunkLoaderBlock
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlock
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredBlock
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier


object ModBlocks {
    val BLOCKS: DeferredRegister.Blocks = DeferredRegister.createBlocks(LogisticsMod.MODID)
    val stockManifestCompilerBlock: DeferredBlock<StockManifestCompilerBlock> =
        BLOCKS.registerBlock("stock_manifest_compiler") {
            StockManifestCompilerBlock(
                BlockBehaviour.Properties.of().sound(
                    SoundType.METAL
                ).noOcclusion()
                    .destroyTime(1.0f)
            )
        }

    val compilerExpansionModuleBlock: DeferredBlock<CompilerExpansionModuleBlock> = BLOCKS.registerBlock("expansion_module") {
        CompilerExpansionModuleBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.CHERRY_WOOD
            )
                .destroyTime(1.0f)
        )
    }

    val stockManifestReaderBlock: DeferredBlock<StockManifestReaderBlock> =
        BLOCKS.registerBlock("stock_manifest_reader") {
            StockManifestReaderBlock(
                BlockBehaviour.Properties.of().sound(
                    SoundType.METAL
                )
                    .noOcclusion()
                    .destroyTime(1.0f)
            )
        }

    val stationChunkLoaderBlock: DeferredBlock<StationChunkLoaderBlock> = BLOCKS.registerBlock("station_chunk_loader") {
        StationChunkLoaderBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            )
                .noOcclusion()
                .destroyTime(1.2f)
                .requiresCorrectToolForDrops()
                // .forceSolidOff()
                .isViewBlocking { state, getter, pos -> false }
        )
    }

    val ticketCrateBlock: DeferredBlock<TicketCrateBlock> = BLOCKS.registerBlock("ticket_crate") {
        TicketCrateBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.WOOD
            )
                .instrument(NoteBlockInstrument.BASS)
                .requiresCorrectToolForDrops()
                .strength(3.5f)
        )
    }

    val filterRequesterBlock: DeferredBlock<FilterRequesterBlock> = BLOCKS.registerBlock("filter_requester") {
        FilterRequesterBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            )
                .noOcclusion()
                .requiresCorrectToolForDrops()
                .strength(3.5f)
                .destroyTime(1.2f)
        )
    }

    private fun <T : Block> registerBlock(name: String, block: Supplier<T>): DeferredBlock<T> =
        BLOCKS.register(name, block).also {
            registerBlockItem(name, it)
        }

    private fun <T : Block> registerBlockItem(name: String, block: DeferredBlock<T>) {
        ModItems.ITEMS.register(name, Supplier<BlockItem> { BlockItem(block.get(), Item.Properties()) })
    }

    fun register(eventBus: IEventBus) {
        BLOCKS.register(eventBus)
    }
}