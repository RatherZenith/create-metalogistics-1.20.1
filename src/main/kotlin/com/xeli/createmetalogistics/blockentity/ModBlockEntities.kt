package com.xeli.createmetalogistics.blockentity

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.BlockEntityType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModBlockEntities {
    val BLOCK_ENTITIES: DeferredRegister<BlockEntityType<*>> = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, LogisticsMod.MODID)

    val stockManifestCompilerBlockEntityType: DeferredHolder<BlockEntityType<*>, BlockEntityType<StockManifestCompilerBlockEntity>> = BLOCK_ENTITIES.register("stock_manifest_compiler", Supplier {
        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        BlockEntityType.Builder.of(
            ::StockManifestCompilerBlockEntity, ModBlocks.stockManifestCompilerBlock.get()
        ).build(null)
    })

    val stockManifestReaderBlockEntityType: DeferredHolder<BlockEntityType<*>, BlockEntityType<StockManifestReaderBlockEntity>> = BLOCK_ENTITIES.register("stock_manifest_reader", Supplier {
        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        BlockEntityType.Builder.of(
            ::StockManifestReaderBlockEntity, ModBlocks.stockManifestReaderBlock.get()
        ).build(null)
    })

    val stationChunkLoaderBlockEntityType: DeferredHolder<BlockEntityType<*>, BlockEntityType<StationChunkLoaderBlockEntity>> = BLOCK_ENTITIES.register("station_chunkloader", Supplier {
        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        BlockEntityType.Builder.of(
            ::StationChunkLoaderBlockEntity, ModBlocks.stationChunkLoader.get()
        ).build(null)
    })

    val compilerExpansionModuleBlockEntityType: DeferredHolder<BlockEntityType<*>, BlockEntityType<CompilerExpansionModuleBlockEntity>> = BLOCK_ENTITIES.register("expansion_module", Supplier {
        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        BlockEntityType.Builder.of(
            ::CompilerExpansionModuleBlockEntity, ModBlocks.compilerExpansionModuleBlock.get() // ModBlocks.stationChunkLoader.get()
        ).build(null)
    })


    fun register(eventBus: IEventBus) {
        BLOCK_ENTITIES.register(eventBus)
    }
}