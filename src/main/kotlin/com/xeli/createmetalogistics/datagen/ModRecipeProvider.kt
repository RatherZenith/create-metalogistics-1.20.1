package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder
import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.advancements.CriterionTriggerInstance
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.*
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Blocks
import net.minecraftforge.common.crafting.conditions.IConditionBuilder
import java.util.function.Consumer

class ModRecipeProvider(packOutput: PackOutput) :
    RecipeProvider(packOutput), IConditionBuilder {
    override fun buildRecipes(output: Consumer<FinishedRecipe>) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.stockManifestReaderBlock.get().asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.STOCK_LINK.asItem())
            .define('B', AllItems.BELT_CONNECTOR.asItem())
            .define('C', AllBlocks.BRASS_CASING.asItem())
            .unlockedBy(hasName(AllBlocks.STOCK_LINK), hasItem(AllBlocks.STOCK_LINK))
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.stockManifestCompilerBlock.get().asItem())
            .pattern(" r ")
            .pattern("aBa")
            .pattern(" C ")
            .define('r', Items.REDSTONE)
            .define('a', AllItems.BELT_CONNECTOR.asItem())
            .define('B', AllBlocks.STOCK_LINK.asItem())
            .define('C', AllItems.BRASS_SHEET.asItem())
            .unlockedBy(hasName(AllBlocks.STOCK_LINK), hasItem(AllBlocks.STOCK_LINK))
            .save(output)

        // additional recipes are to reset the logistically linked block items
        // (same as in base create)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestReaderBlock.get())
            .requires(ModBlocks.stockManifestReaderBlock.get())
            .unlockedBy(hasName(ModBlocks.stockManifestReaderBlock.get()), hasItem(ModBlocks.stockManifestReaderBlock.get()))
            .save(output, "stock_manifest_reader_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.stockManifestCompilerBlock.get())
            .requires(ModBlocks.stockManifestCompilerBlock.get())
            .unlockedBy(hasName(ModBlocks.stockManifestCompilerBlock.get()), hasItem(ModBlocks.stockManifestCompilerBlock.get()))
            .save(output, "stock_manifest_compiler_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.ticketCrateBlock.get())
            .requires(ModBlocks.ticketCrateBlock.get())
            .unlockedBy(hasName(ModBlocks.ticketCrateBlock.get()), hasItem(ModBlocks.ticketCrateBlock.get()))
            .save(output, "ticket_crate_clear")
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.filterRequesterBlock.get())
            .requires(ModBlocks.filterRequesterBlock.get())
            .unlockedBy(hasName(ModBlocks.filterRequesterBlock.get()), hasItem(ModBlocks.filterRequesterBlock.get()))
            .save(output, "filter_requester_clear")

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.compilerExpansionModuleBlock.get().asItem())
            .pattern("L")
            .pattern("B")
            .pattern("C")
            .define('L', AllBlocks.FACTORY_GAUGE.asItem())
            .define('B', Blocks.BARREL.asItem())
            .define('C', AllItems.BRASS_SHEET)
            .unlockedBy(hasName(AllBlocks.FACTORY_GAUGE), hasItem(AllBlocks.FACTORY_GAUGE))
            .save(output)
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ticketCrateBlock.get().asItem(), 4)
            .pattern("PCP")
            .pattern("ABA")
            .define('P', AllBlocks.PLACARD.asItem())
            .define('A', AllItems.ANDESITE_ALLOY)
            .define('B', Blocks.BARREL.asItem())
            .define('C', AllBlocks.BOUND_CARDBOARD_BLOCK.asItem())
            .unlockedBy(hasName(ModBlocks.stockManifestCompilerBlock.get()), hasItem(ModBlocks.stockManifestCompilerBlock.get()))
            .save(output)

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.filterRequesterBlock.get().asItem())
            .pattern("E")
            .pattern("R")
            .pattern("S")
            .define('E', AllItems.ELECTRON_TUBE)
            .define('S', AllItems.BRASS_SHEET)
            .define('R', AllBlocks.REDSTONE_REQUESTER.asItem())
            .unlockedBy(hasName(AllBlocks.REDSTONE_REQUESTER), hasItem(AllBlocks.REDSTONE_REQUESTER))
            .save(output)

        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoaderBlock.get())
            .patternLine("bbb")
            .patternLine(" e ")
            .patternLine(" c ")
            .patternLine("bbb")
            .key('b', Blocks.SOUL_SAND)
            .key('e', Items.ENDER_PEARL)
            .key('c', AllBlocks.RAILWAY_CASING)
            .build(output, "station_chunk_loader_1")
        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.stationChunkLoaderBlock.get())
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

    companion object {
        // mirrors RecipeProvider#getHasName / RecipeProvider#has
        private fun hasName(itemLike: ItemLike): String =
            "has_" + BuiltInRegistries.ITEM.getKey(itemLike.asItem()).path

        private fun hasItem(itemLike: ItemLike): CriterionTriggerInstance =
            InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(itemLike).build())
    }
}
