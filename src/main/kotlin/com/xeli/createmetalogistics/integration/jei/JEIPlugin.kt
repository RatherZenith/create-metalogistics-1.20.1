package com.xeli.createmetalogistics.integration.jei

import com.simibubi.create.AllBlocks
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.LogisticsMod.Companion.translation
import com.xeli.createmetalogistics.integration.jei.category.CustomDeployingCategory
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.FilterRequesterScreen
import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.registration.*
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation

@JeiPlugin
@SuppressWarnings("unused")
class JEIPlugin : IModPlugin {
    val ID: ResourceLocation = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "jei_plugin")
    override fun getPluginUid(): ResourceLocation {
        return ID
    }

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        registration.addRecipeCategories(CustomDeployingCategory(registration.jeiHelpers.guiHelper))
    }

    override fun registerExtraIngredients(registration: IExtraIngredientRegistration) {
        registration.addExtraItemStacks(listOf(ModItems.ticketItem.toStack(), ModItems.manifestItem.toStack()))
    }

    override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
        registration.addRecipeCatalyst(AllBlocks.DEPLOYER.asStack(), ModRecipeTypes.CUSTOM_DEPLOYING)
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        registration.addIngredientInfo(ModItems.ticketItem, translation("jei.ticket_description"))
        registration.addIngredientInfo(ModItems.manifestItem, translation("jei.manifest_description"))

        val fakeDeployingRecipes = LogisticsMod.FAKE_DEPLOYING_RECIPE_REGISTRY.toList()

        // see CreateJEI
        val recipesHolder = Minecraft.getInstance()
            .connection
            ?.recipeManager
            ?.getAllRecipesFor(com.xeli.createmetalogistics.recipe.ModRecipeTypes.DEPLOYING_WITH_DATA.get())
            ?: return
        registration.addRecipes(ModRecipeTypes.CUSTOM_DEPLOYING, recipesHolder.map {it.value})
    }

    override fun registerGuiHandlers(registration: IGuiHandlerRegistration) {
        registration.addGhostIngredientHandler(TicketCrateScreen::class.java, TicketCrateScreenGhostHandler)
        registration.addGhostIngredientHandler(FilterRequesterScreen::class.java, FilterRequesterScreenGhostHandler)
    }
}