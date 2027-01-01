package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class ModBlockTagGenerator(
    output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper
) :
    BlockTagsProvider(output, lookupProvider, LogisticsMod.MODID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
            ModBlocks.stockManifestReaderBlock.get(),
            ModBlocks.stockManifestCompilerBlock.get(),
            ModBlocks.stationChunkLoaderBlock.get(),
            ModBlocks.ticketCrateBlock.get(),
            ModBlocks.filterRequesterBlock.get()
        )
        tag(BlockTags.MINEABLE_WITH_AXE).add(
            ModBlocks.stockManifestReaderBlock.get(),
            ModBlocks.stockManifestCompilerBlock.get(),
            ModBlocks.compilerExpansionModuleBlock.get(),
            ModBlocks.ticketCrateBlock.get(),
        )
    }
}