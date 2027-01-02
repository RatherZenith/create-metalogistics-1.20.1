package com.xeli.createmetalogistics

import com.xeli.createmetalogistics.content.compiler.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlock
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterBlock
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlock
import com.xeli.createmetalogistics.content.stations.StationChunkLoaderBlock
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier


object ModBlocks {
    val BLOCKS: DeferredRegister<Block> = DeferredRegister.create(ForgeRegistries.BLOCKS, LogisticsMod.MODID)

    val stockManifestCompilerBlock: RegistryObject<StockManifestCompilerBlock> =
        registerBlock("stock_manifest_compiler") {
            StockManifestCompilerBlock(
                BlockBehaviour.Properties.of().sound(
                    SoundType.METAL
                ).noOcclusion()
                    .destroyTime(1.0f)
            )
        }

    val compilerExpansionModuleBlock: RegistryObject<CompilerExpansionModuleBlock> = registerBlock("expansion_module") {
        CompilerExpansionModuleBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.CHERRY_WOOD
            )
                .destroyTime(1.0f)
        )
    }

    val stockManifestReaderBlock: RegistryObject<StockManifestReaderBlock> =
        registerBlock("stock_manifest_reader") {
            StockManifestReaderBlock(
                BlockBehaviour.Properties.of().sound(
                    SoundType.METAL
                )
                    .noOcclusion()
                    .destroyTime(1.0f)
            )
        }

    val stationChunkLoaderBlock: RegistryObject<StationChunkLoaderBlock> = registerBlock("station_chunk_loader") {
        StationChunkLoaderBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            )
                .noOcclusion()
                .destroyTime(1.2f)
                .requiresCorrectToolForDrops()
                // .forceSolidOff()
                .isViewBlocking { _, _, _ -> false }
        )
    }

    val ticketCrateBlock: RegistryObject<TicketCrateBlock> = registerBlock("ticket_crate") {
        TicketCrateBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.WOOD
            )
                .instrument(NoteBlockInstrument.BASS)
                .requiresCorrectToolForDrops()
                .strength(3.5f)
        )
    }

    val filterRequesterBlock: RegistryObject<FilterRequesterBlock> = registerBlock("filter_requester") {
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

    // Block items are registered by ModItems (they need dedicated BlockItem subclasses),
    // so no generic BlockItem is registered here.
    private fun <T : Block> registerBlock(name: String, block: Supplier<T>): RegistryObject<T> =
        BLOCKS.register(name, block)

    fun register(eventBus: IEventBus) {
        BLOCKS.register(eventBus)
    }
}
