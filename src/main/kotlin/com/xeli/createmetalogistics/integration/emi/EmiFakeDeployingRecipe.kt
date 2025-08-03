package com.xeli.createmetalogistics.integration.emi

import com.simibubi.create.compat.jei.category.CreateRecipeCategory
import com.simibubi.create.compat.jei.category.animations.AnimatedDeployer
import com.simibubi.create.foundation.gui.AllGuiTextures
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.LogisticsMod.Companion.translation
import com.xeli.createmetalogistics.recipe.FakeDeployingRecipe
import dev.emi.emi.api.recipe.EmiRecipe
import dev.emi.emi.api.recipe.EmiRecipeCategory
import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import dev.emi.emi.api.widget.SlotWidget
import dev.emi.emi.api.widget.WidgetHolder
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

class EmiFakeDeployingRecipe(val recipe: FakeDeployingRecipe): EmiRecipe {
    private val deployer = AnimatedDeployer()
    override fun getCategory(): EmiRecipeCategory = MyEMIPlugin.CUSTOM_DEPLOYING_CATEGORY

    private val id: ResourceLocation
    init {
        val from = LogisticsMod.FAKE_DEPLOYING_RECIPE_REGISTRY.getKey(recipe)!!.path
        id = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "/$from")
    }
    override fun getId(): ResourceLocation = id

    override fun getCatalysts(): MutableList<EmiIngredient> = mutableListOf(
        MyEMIPlugin.DEPLOYER_WORKSTATION
    )
    override fun getInputs(): MutableList<EmiIngredient> = mutableListOf(
        EmiIngredient.of(recipe.targetItem),
        EmiIngredient.of(recipe.heldItem)
    )

    override fun getOutputs(): MutableList<EmiStack> = mutableListOf() /*(listOf(
        EmiStack.of(recipe.mainOutput),
    ) + recipe.sideOutput.map {
        EmiStack.of(it)
    }).toMutableList()*/

    override fun getDisplayWidth(): Int = 177

    override fun getDisplayHeight(): Int = 70 + 20 * 3

    override fun addWidgets(widgets: WidgetHolder) {
        fun SlotWidget.styleAsCreate() = backgroundTexture(AllGuiTextures.JEI_SLOT.location, AllGuiTextures.JEI_SLOT.startX, AllGuiTextures.JEI_SLOT.startY)
        widgets.addDrawable(0, 0, displayWidth, displayHeight) {
            guiGraphics: GuiGraphics, x: Int, y: Int, delta: Float ->
            AllGuiTextures.JEI_SHADOW.render(guiGraphics, 62, 57)
            AllGuiTextures.JEI_DOWN_ARROW.render(
                guiGraphics,
                126,
                29 + (if ((listOf(recipe.mainOutput) + recipe.sideOutput).size > 2) -19 else 0)
            )
            deployer.draw(guiGraphics, displayWidth / 2 - 13, 22)
        }
        val font = Minecraft.getInstance().font
        val lines = recipe.description
        val heights = lines.map {font.wordWrapHeight(it, displayWidth)}
        val totalHeight = heights.sum()
        widgets.addDrawable(0, 0, displayWidth, displayHeight) {
            // do word wrapping
            guiGraphics: GuiGraphics, x: Int, y: Int, delta: Float ->
            var lineHeight = totalHeight
            for((i, line) in lines.withIndex().reversed()) {
                guiGraphics.drawWordWrap(font, line, 0, displayHeight - lineHeight, displayWidth, 25)
                lineHeight -= heights[i]
            }
        }
        widgets.addSlot(
            EmiIngredient.of(recipe.targetItem),
            27,
            51
        )
            .styleAsCreate()
        widgets.addSlot(
            EmiIngredient.of(recipe.heldItem),
            51,
            5
        )
            .styleAsCreate()
        widgets.addSlot(
            EmiIngredient.of(recipe.mainOutput),
            132,
            51
        )
            .styleAsCreate()
            .recipeContext(this)
        if(recipe.sideOutput.isNotEmpty()) {
            for((i, output) in recipe.sideOutput.withIndex()) {
                widgets.addSlot(EmiIngredient.of(output), 132, 51 + 19 + (i * -19))
                    .appendTooltip(translation("jei.custom_deploying.side_output"))
                    .styleAsCreate()
            }
        }

    }
}