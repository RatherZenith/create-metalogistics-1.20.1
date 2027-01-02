package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.AllTags
import com.simibubi.create.content.logistics.box.PackageStyles
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.recipe.DeployingWithDataPresetTransformation
import com.xeli.createmetalogistics.recipe.PresetCustomDeployerRecipeBuilder
import dev.khloeleclair.create.additionallogistics.common.registries.CALBlocks
import net.minecraft.data.recipes.FinishedRecipe
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition
import java.util.function.Consumer

object ModCustomDeployingRecipes {
    fun buildRecipes(output: Consumer<FinishedRecipe>) {
        val ticketOrManifest = Ingredient.of(ModItems.ticketItem.get(), ModItems.manifestItem.get())
        withBuilder(output, "filter_and_stock_link_on_ingredient") {
            heldInput(Ingredient.of(AllItems.FILTER))
            canUseStockLink()
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addDescription(listOf(
                description("ticket_with_filter_and_stock_link")
            ))
            setPreset(DeployingWithDataPresetTransformation.FILTER_HAS_IN_NETWORK)
        }

        withBuilder(output, "ticket_from_manifest") {
            val heldItems: List<ItemLike> = (
                listOf(
                    AllBlocks.STOCK_LINK,
                    AllBlocks.STOCK_TICKER,
                    AllBlocks.REDSTONE_REQUESTER,
                    AllBlocks.FACTORY_GAUGE,
                    ModItems.stockManifestCompilerBlockItem.get(),
                    ModItems.stockManifestReaderBlockItem.get()
                )
                    + AllBlocks.TABLE_CLOTHS
            )
            heldInput(Ingredient.of(
                heldItems.map {
                    ItemStack(it)
                }.stream()
            ))
            canUseSign()
            target(Ingredient.of(ModItems.manifestItem.get()))
            mainOutputs(Ingredient.of(ModItems.ticketItem.get()))
            addDescription(listOf(
                description("ticket_from_manifest")
            ))
            setPreset(DeployingWithDataPresetTransformation.CONVERT_TO_TICKET)
        }
        withBuilder(output, "filters_on_ingredient") {
            val filters = Ingredient.of(AllItems.FILTER, AllItems.ATTRIBUTE_FILTER, AllItems.PACKAGE_FILTER)
            heldInput(filters)
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("filters")
            ))
            setPreset(DeployingWithDataPresetTransformation.FILTER)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.ANDESITE_FUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("andesite_funnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.BRASS_FUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("brass_funnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM_STACK)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.BRASS_TUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("brass_tunnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM_TYPE)
        }

        withBuilder(output) {
            val packages = Ingredient.of(
                PackageStyles.ALL_BOXES.map{ItemStack(it)}.stream()
            )
            heldInput(Ingredient.of(Items.NAME_TAG))
            target(Ingredient.of(AllTags.AllItemTags.PACKAGES.tag))
            mainOutputs(packages)
            addDescription(listOf(
                description("name_tag")
            ))
            setPreset(DeployingWithDataPresetTransformation.RENAME_PACKAGE)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(ModItems.ticketCrateBlockItem.get()))
            target(Ingredient.of(AllBlocks.CLIPBOARD))
            mainOutputs(Ingredient.of(AllBlocks.CLIPBOARD))
            canUseSign()
            addSideOutput(Ingredient.of(ModItems.ticketItem.get()))
            addDescription(listOf(
                description("ticket_crate_on_clipboard")
            ))
            setPreset(DeployingWithDataPresetTransformation.TRANSFER_CLIPBOARD_CONTENTS)
        }

        withBuilder(output) {
            heldInput(Ingredient.of(CALBlocks.PACKAGE_EDITOR.get()))
            target(Ingredient.of(ModItems.ticketItem.get()))
            mainOutputs(Ingredient.of(ModItems.ticketItem.get()))
            canUseSign()
            withCondition(
                ModLoadedCondition("createadditionallogistics")
            )
            addDescription(listOf(
                description("package_editor_on_ticket")
            ))
            setPreset(DeployingWithDataPresetTransformation.EDIT_TICKET_ADDRESS)
        }
    }
    fun description(string: String) = modId("jei.deploying.$string")
    fun modId(string: String) = "${LogisticsMod.MODID}.$string"
    private inline fun withBuilder(output: Consumer<FinishedRecipe>, crossinline action: PresetCustomDeployerRecipeBuilder.() -> Unit) {
        val builder = PresetCustomDeployerRecipeBuilder()
        builder.action()
        val name = builder.deployingRecipeName()
        builder.save(output, name)
    }
    private inline fun withBuilder(output: Consumer<FinishedRecipe>, id: String, crossinline action: PresetCustomDeployerRecipeBuilder.() -> Unit) {
        val builder = PresetCustomDeployerRecipeBuilder()
        builder.action()
        builder.save(output, id)
    }
}
