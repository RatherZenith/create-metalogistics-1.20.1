package com.xeli.createmetalogistics.block

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredBlock
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier


object ModBlocks {
    val BLOCKS = DeferredRegister.createBlocks(LogisticsMod.MODID)
    val stockManifestCompilerBlock = BLOCKS.registerBlock("stock_manifest_compiler") {
        StockManifestCompilerBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            ).noOcclusion()
        )
    }

    val compilerExpanderBlock = BLOCKS.registerBlock("compiler_expander") {
        Block(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            )
        )
    }

    val stockManifestReaderBlock = BLOCKS.registerBlock("stock_manifest_reader") {
        StockManifestReaderBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            ).noOcclusion()
        )
    }

    val stationChunkLoader = BLOCKS.registerBlock("station_chunk_loader") {
        StationChunkLoaderBlock(
            BlockBehaviour.Properties.of().sound(
                SoundType.METAL
            )
                .noOcclusion()
                // .forceSolidOff()
                .isViewBlocking{state, getter, pos -> false}
        )
    }


    private fun <T : Block> registerBlock(name: String, block: Supplier<T>): DeferredBlock<T> =
        BLOCKS.register(name, block).also {
            registerBlockItem(name, it)
        }

    private fun <T : Block> registerBlockItem(name: String, block: DeferredBlock<T>) {
        ModItems.ITEMS.register<BlockItem>(name, Supplier<BlockItem> { BlockItem(block.get(), Item.Properties()) })
    }

    fun register(eventBus: IEventBus) {
        BLOCKS.register(eventBus)
    }
}