package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.registries.DeferredHolder

class ModBlockLootTableProvider(registries: HolderLookup.Provider) :
    BlockLootSubProvider(setOf(), FeatureFlags.REGISTRY.allFlags(), registries) {
    override fun generate() {
        dropSelf(ModBlocks.stockManifestCompilerBlock.get())
        dropSelf(ModBlocks.stockManifestReaderBlock.get())
        dropSelf(ModBlocks.stationChunkLoaderBlock.get())
        dropSelf(ModBlocks.compilerExpansionModuleBlock.get())
        dropSelf(ModBlocks.ticketCrateBlock.get())
        // dropSelf(ModBlocks.compilerExpanderBlock.get())
        dropSelf(ModBlocks.filterRequesterBlock.get())
    }

    override fun getKnownBlocks(): Iterable<Block> {
        val streamMap = ModBlocks.BLOCKS.entries.stream().map { obj: DeferredHolder<Block, out Block> -> obj.value() }
        return Iterable(streamMap::iterator)
    }
}