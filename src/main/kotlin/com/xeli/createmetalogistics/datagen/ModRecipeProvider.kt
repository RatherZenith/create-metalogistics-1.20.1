package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder
import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.*
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.neoforged.neoforge.common.conditions.IConditionBuilder
import java.util.concurrent.CompletableFuture

class ModRecipeProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    RecipeProvider(packOutput, lookupProvider), IConditionBuilder {
    override fun buildRecipes(output: RecipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.stockManifestReaderBlock.asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.STOCK_LINK.asItem())
            .define('B', AllItems.BELT_CONNECTOR.asItem())
            .define('C', AllBlocks.BRASS_CASING.asItem())
            .unlockedBy(getHasName(AllBlocks.STOCK_LINK), has(AllBlocks.STOCK_LINK))
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.stockManifestCompilerBlock.asItem())
            .pattern(" r ")
            .pattern("aBa")
            .pattern(" C ")
            .define('r', Items.REDSTONE)
            .define('a', AllItems.BELT_CONNECTOR.asItem())
            .define('B', AllBlocks.STOCK_LINK.asItem())
            .define('C', AllItems.BRASS_SHEET.asItem())
            .unlockedBy(getHasName(AllBlocks.STOCK_LINK), has(AllBlocks.STOCK_LINK))
            .save(output)

        // additional recipes are to reset the logistically linked block items
        // (same as in base create)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestReaderBlock)
            .requires(ModBlocks.stockManifestReaderBlock)
            .unlockedBy(getHasName(ModBlocks.stockManifestReaderBlock), has(ModBlocks.stockManifestReaderBlock))
            .save(output, "stock_manifest_reader_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock)
            .requires(ModBlocks.stockManifestCompilerBlock)
            .unlockedBy(getHasName(ModBlocks.stockManifestCompilerBlock), has(ModBlocks.stockManifestCompilerBlock))
            .save(output, "stock_manifest_compiler_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.ticketCrateBlock)
            .requires(ModBlocks.ticketCrateBlock)
            .unlockedBy(getHasName(ModBlocks.ticketCrateBlock), has(ModBlocks.ticketCrateBlock))
            .save(output, "ticket_crate_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.filterRequesterBlock)
            .requires(ModBlocks.filterRequesterBlock)
            .unlockedBy(getHasName(ModBlocks.filterRequesterBlock), has(ModBlocks.filterRequesterBlock))
            .save(output, "filter_requester_clear")

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.compilerExpansionModuleBlock.asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.FACTORY_GAUGE.asItem())
            .define('B', Blocks.BARREL.asItem())
            .define('C', AllItems.BRASS_SHEET)
            .unlockedBy(getHasName(AllBlocks.FACTORY_GAUGE), has(AllBlocks.FACTORY_GAUGE))
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ticketCrateBlock.asItem(), 4)
            .pattern("PCP")
            .pattern("ABA")
            .define('P', AllBlocks.PLACARD.asItem())
            .define('A', AllItems.ANDESITE_ALLOY)
            .define('B', Blocks.BARREL.asItem())
            .define('C', AllBlocks.BOUND_CARDBOARD_BLOCK.asItem())
            .unlockedBy(getHasName(ModBlocks.stockManifestCompilerBlock), has(ModBlocks.stockManifestCompilerBlock))
            .save(output)

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.filterRequesterBlock.asItem())
            .pattern("E")
            .pattern("R")
            .pattern("S")
            .define('E', AllItems.ELECTRON_TUBE)
            .define('S', AllItems.BRASS_SHEET)
            .define('R', AllBlocks.REDSTONE_REQUESTER.asItem())
            .unlockedBy(getHasName(AllBlocks.REDSTONE_REQUESTER), has(AllBlocks.REDSTONE_REQUESTER))
            .save(output)

        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoaderBlock)
            .patternLine("bbb")
            .patternLine(" e ")
            .patternLine(" c ")
            .patternLine("bbb")
            .key('b', Blocks.SOUL_SAND)
            .key('e', Items.ENDER_PEARL)
            .key('c', AllBlocks.RAILWAY_CASING)
            .build(output, "station_chunk_loader_1")
        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoaderBlock)
            .patternLine("bbb")
            .patternLine(" c ")
            .patternLine(" e ")
            .patternLine("bbb")
            .key('b', Blocks.SOUL_SAND)
            .key('e', Items.ENDER_PEARL)
            .key('c', AllBlocks.RAILWAY_CASING)
            .build(output, "station_chunk_loader_2")

        ModCustomDeployingRecipes.buildRecipes(output)
    }
}