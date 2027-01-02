package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraftforge.data.event.GatherDataEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import java.util.*

object DataGenerators {
    @SubscribeEvent
    fun gatherData(event: GatherDataEvent) {
        LogisticsMod.LOGGER.info("Loading gatherdata")
        val generator = event.generator
        val packOutput = generator.packOutput
        val existingFileHelper = event.existingFileHelper

        generator.addProvider(event.includeClient(), ModBlockStateProvider(packOutput, existingFileHelper))
        generator.addProvider(
            event.includeServer(),
            ModBlockTagGenerator(packOutput, event.lookupProvider, existingFileHelper)
        )

        generator.addProvider(
            event.includeServer(),
            LootTableProvider(
                packOutput,
                Collections.emptySet(),
                listOf(LootTableProvider.SubProviderEntry(::ModBlockLootTableProvider, LootContextParamSets.BLOCK))
            )
        )

        generator.addProvider(event.includeClient(), ModItemModelProvider(packOutput, existingFileHelper))
        generator.addProvider(event.includeServer(), ModRecipeProvider(packOutput))
    }
}
