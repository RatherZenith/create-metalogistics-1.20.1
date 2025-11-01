package com.xeli.createmetalogistics

import com.xeli.createmetalogistics.content.compiler.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterBlockEntity
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlockEntity
import com.xeli.createmetalogistics.content.stations.StationChunkLoaderBlockEntity
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredBlock
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

typealias Holder<E> = DeferredHolder<BlockEntityType<*>, BlockEntityType<E>>

object ModBlockEntities {
    val BLOCK_ENTITIES: DeferredRegister<BlockEntityType<*>> =
        DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, LogisticsMod.MODID)

    val stockManifestCompilerBlockEntityType: Holder<StockManifestCompilerBlockEntity> =
        registerSimpleBE(
            "stock_manifest_compiler",
            ::StockManifestCompilerBlockEntity,
            ModBlocks.stockManifestCompilerBlock
        )

    val stockManifestReaderBlockEntityType: Holder<StockManifestReaderBlockEntity> =
        registerSimpleBE(
            "stock_manifest_reader",
            ::StockManifestReaderBlockEntity,
            ModBlocks.stockManifestReaderBlock
        )
    val stationChunkLoaderBlockEntityType: Holder<StationChunkLoaderBlockEntity> =
        registerSimpleBE(
            "station_chunkloader",
            ::StationChunkLoaderBlockEntity,
            ModBlocks.stationChunkLoaderBlock
        )
    val compilerExpansionModuleBlockEntityType: Holder<CompilerExpansionModuleBlockEntity> =
        registerSimpleBE(
            "expansion_module",
            ::CompilerExpansionModuleBlockEntity,
            ModBlocks.compilerExpansionModuleBlock
        )
    val ticketCrateBlockEntityType: Holder<TicketCrateBlockEntity> =
        registerSimpleBE(
            "ticket_crate",
            ::TicketCrateBlockEntity,
            ModBlocks.ticketCrateBlock
            // ModBlocks.ticketCrateBlock
        )

    val filterRequesterBlockEntity: Holder<FilterRequesterBlockEntity> =
        registerSimpleBE(
            "filter_requester",
            ::FilterRequesterBlockEntity,
            ModBlocks.filterRequesterBlock
        )

    private fun <E : BlockEntity, B : Block> registerSimpleBE(
        name: String,
        constructor: (BlockPos, BlockState) -> E,
        block: DeferredBlock<B>
    ) =
        BLOCK_ENTITIES.register(name, Supplier {
            @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
            BlockEntityType.Builder.of(
                constructor, block.get()
            ).build(null)
        })

    fun register(eventBus: IEventBus) {
        BLOCK_ENTITIES.register(eventBus)
    }
}