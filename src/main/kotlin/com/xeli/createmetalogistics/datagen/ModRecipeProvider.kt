package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.AllRecipeTypes
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe
import com.simibubi.create.content.processing.recipe.ProcessingRecipe
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeBuilder
import com.simibubi.create.foundation.data.recipe.CreateRecipeProvider.I
import com.simibubi.create.foundation.data.recipe.CrushingRecipeGen
import com.simibubi.create.foundation.data.recipe.MechanicalCraftingRecipeBuilder
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.*
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.common.conditions.IConditionBuilder
import java.util.concurrent.CompletableFuture
import java.util.function.UnaryOperator

class ModRecipeProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    RecipeProvider(packOutput, lookupProvider), IConditionBuilder {
    override fun buildRecipes(output: RecipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.stockManifestReaderBlock.asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.STOCK_LINK.asItem())
            .define('B', AllItems.BELT_CONNECTOR.asItem())
            .define('C', AllBlocks.BRASS_CASING.asItem())
            .unlockedBy(getHasName(AllBlocks.STOCK_LINK), has(AllBlocks.STOCK_LINK))
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock.asItem())
            .pattern(" r ")
            .pattern("aBa")
            .pattern(" C ")
            .define('r', Items.REDSTONE)
            .define('a', AllItems.BELT_CONNECTOR.asItem())
            .define('B', AllBlocks.STOCK_LINK.asItem())
            .define('C', AllItems.BRASS_SHEET.asItem())
            .unlockedBy(getHasName(AllBlocks.STOCK_LINK), has(AllBlocks.STOCK_LINK))
            .save(output)

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestReaderBlock)
            .requires(ModBlocks.stockManifestReaderBlock)
            .unlockedBy(getHasName(ModBlocks.stockManifestReaderBlock), has(ModBlocks.stockManifestReaderBlock))
            .save(output, "stock_manifest_reader_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock)
            .requires(ModBlocks.stockManifestCompilerBlock)
            .unlockedBy(getHasName(ModBlocks.stockManifestCompilerBlock), has(ModBlocks.stockManifestCompilerBlock))
            .save(output, "stock_manifest_compiler_clear")

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.compilerExpansionModuleBlock.asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.FACTORY_GAUGE.asItem())
            .define('B', Blocks.BARREL.asItem())
            .define('C', AllItems.BRASS_SHEET)
            .unlockedBy(getHasName(AllBlocks.FACTORY_GAUGE), has(AllBlocks.FACTORY_GAUGE))
            .save(output)

        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoader)
            .patternLine("bbb")
            .patternLine(" e ")
            .patternLine(" c ")
            .patternLine("bbb")
            .key('b', Blocks.SOUL_SAND)
            .key('e', Items.ENDER_PEARL)
            .key('c', AllBlocks.RAILWAY_CASING)
            .build(output, "station_chunk_loader_1")
        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoader)
            .patternLine("bbb")
            .patternLine(" c ")
            .patternLine(" e ")
            .patternLine("bbb")
            .key('b', Blocks.SOUL_SAND)
            .key('e', Items.ENDER_PEARL)
            .key('c', AllBlocks.RAILWAY_CASING)
            .build(output, "station_chunk_loader_2")
    }
}