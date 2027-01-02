package com.xeli.createmetalogistics.integration.jei.category

import com.simibubi.create.AllBlocks
import com.simibubi.create.compat.jei.category.CreateRecipeCategory
import com.simibubi.create.compat.jei.category.animations.AnimatedDeployer
import com.simibubi.create.foundation.gui.AllGuiTextures
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.LogisticsMod.Companion.translation
import com.xeli.createmetalogistics.integration.CustomDeployerRecipeCanBeDisplayed
import com.xeli.createmetalogistics.integration.jei.ModRecipeTypes
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.gui.placement.VerticalAlignment
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.world.item.ItemStack


class CustomDeployingCategory(helper: IGuiHelper) : IRecipeCategory<CustomDeployerRecipeCanBeDisplayed> {
    private val icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, ItemStack(AllBlocks.DEPLOYER))
    private val title = Component.translatable("${LogisticsMod.MODID}.jei.custom_deploying")

    private val deployer = AnimatedDeployer()

    override fun getWidth(): Int = 177
    override fun getHeight(): Int = 70 + 20 * 3

    override fun getRecipeType(): RecipeType<CustomDeployerRecipeCanBeDisplayed> = ModRecipeTypes.CUSTOM_DEPLOYING
    override fun getTitle(): Component = title
    override fun getIcon(): IDrawable = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: CustomDeployerRecipeCanBeDisplayed, focuses: IFocusGroup) {
        builder.addInputSlot(27, 51)
            .setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
            .addIngredients(recipe.targetItem)
        builder.addInputSlot(51, 5)
            .setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
            .addIngredients(recipe.heldItem)
        builder.addOutputSlot(132, 51)
            .setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
            .addItemStacks(recipe.getPossibleResultItems())
        val sideOutput = recipe.getPossibleSideOutputs()
        if (sideOutput.isNotEmpty()) {
            for ((i, output) in sideOutput.withIndex()) {
                builder.addOutputSlot(132, 51 + 19 + (i * -19))
                    .setBackground(CreateRecipeCategory.getRenderedSlot(), -1, -1)
                    .addRichTooltipCallback { recipeSlotView, tooltip ->
                        tooltip.add(translation("jei.custom_deploying.side_output"))
                    }
                    .addItemStacks(output)
            }
        }
    }

    override fun draw(
        recipe: CustomDeployerRecipeCanBeDisplayed,
        recipeSlotsView: IRecipeSlotsView,
        guiGraphics: GuiGraphics,
        mouseX: Double,
        mouseY: Double
    ) {
        AllGuiTextures.JEI_SHADOW.render(guiGraphics, 62, 57)
        AllGuiTextures.JEI_DOWN_ARROW.render(
            guiGraphics,
            126,
            29 + (if ((listOf(recipe.getPossibleResultItems()) + recipe.getPossibleResultItems()).size > 2) -19 else 0)
        )
        deployer.draw(guiGraphics, width / 2 - 13, 22)
    }

    override fun createRecipeExtras(builder: IRecipeExtrasBuilder, recipe: CustomDeployerRecipeCanBeDisplayed, focuses: IFocusGroup) {
        if (recipe.description.isNotEmpty()) {
            val lines: List<FormattedText> = recipe.description.map { it as FormattedText }
            builder.addText(lines, width, height).setTextAlignment(VerticalAlignment.BOTTOM)
        }
    }
}
