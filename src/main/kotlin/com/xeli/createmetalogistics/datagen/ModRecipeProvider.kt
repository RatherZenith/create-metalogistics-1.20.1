package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.data.recipes.ShapelessRecipeBuilder
import net.neoforged.neoforge.common.conditions.IConditionBuilder
import java.util.concurrent.CompletableFuture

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
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock.asItem())
            .pattern("F")
            .pattern("C")
            .define('F', AllBlocks.FACTORY_GAUGE.asItem())
            .define('C', AllBlocks.BRASS_CASING.asItem())
            .save(output)

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestReaderBlock)
            .requires(ModBlocks.stockManifestReaderBlock)
            .save(output, "stock_manifest_reader_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock)
            .requires(ModBlocks.stockManifestCompilerBlock)
            .save(output, "stock_manifest_compiler_clear")
    }
}