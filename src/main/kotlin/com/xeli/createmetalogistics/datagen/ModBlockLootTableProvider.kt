package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Block

class ModBlockLootTableProvider :
    BlockLootSubProvider(setOf(), FeatureFlags.REGISTRY.allFlags()) {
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
        return ModBlocks.BLOCKS.entries.map { it.get() }
    }
}
