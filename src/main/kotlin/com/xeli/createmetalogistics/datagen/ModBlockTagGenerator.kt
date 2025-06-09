package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class ModBlockTagGenerator(
    output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper
) :
    BlockTagsProvider(output, lookupProvider, LogisticsMod.MODID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        /*tag(BlockTags.MINEABLE_WITH_PICKAXE).add<Block>(

        )*/
    }
}