package com.xeli.createmetalogistics.integration.emi

import com.simibubi.create.AllBlocks
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.recipe.ModRecipeTypes
import com.xeli.createmetalogistics.screen.custom.FilterRequesterScreen
import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import dev.emi.emi.api.EmiDragDropHandler
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.recipe.EmiRecipeCategory
import dev.emi.emi.api.stack.EmiStack
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.fml.loading.LoadingModList

@EmiEntrypoint
class MyEMIPlugin : EmiPlugin {
    companion object {
        fun isEMILoaded(): Boolean {
            for (mod in LoadingModList.get().mods) {
                if (mod.modId == "emi") return true
            }
            return false
        }

        val DEPLOYER_WORKSTATION: EmiStack = EmiStack.of(AllBlocks.DEPLOYER)
        val CUSTOM_DEPLOYING_CATEGORY = EmiRecipeCategory(
            ResourceLocation(LogisticsMod.MODID, "custom_deploying"),
            DEPLOYER_WORKSTATION
        )
    }

    override fun register(registry: EmiRegistry) {

        registry.addEmiStack(EmiStack.of(ModItems.ticketItem.get()))
        registry.addEmiStack(EmiStack.of(ModItems.manifestItem.get()))
        var jeiPresent: Boolean = false
        try {
            Class.forName("mezz.jei.api.gui.drawable.IDrawable")
            // see if IDrawable is present (for AnimatedKinetics), then we can create deployer visuals
            jeiPresent = Class.forName("mezz.jei.api.gui.drawable.IDrawable") != null
        } catch (e: ClassNotFoundException) {
            LogisticsMod.LOGGER.info("JEI not present; not attempting to add EMI integration")
        }
        if(jeiPresent) {
            val recipesHolder = Minecraft.getInstance()
                .connection
                ?.recipeManager
                ?.getAllRecipesFor(ModRecipeTypes.DEPLOYING_WITH_DATA.get())
                ?: return
            for (recipe in recipesHolder) {
                registry.addRecipe(EmiFakeDeployingRecipe(recipe.id, recipe))
            }
            registry.addCategory(CUSTOM_DEPLOYING_CATEGORY)
            registry.addWorkstation(CUSTOM_DEPLOYING_CATEGORY, DEPLOYER_WORKSTATION)
        }

        registry.addDragDropHandler(
            TicketCrateScreen::class.java, EmiDragDropHandler.SlotBased(
                { screen: TicketCrateScreen ->
                    screen.menu.ghostSlots
                },
                TicketCrateScreenDragDropHandler::handleDragDrop
            )
        )
        registry.addDragDropHandler(FilterRequesterScreen::class.java, EmiDragDropHandler.SlotBased(
            {
                screen: FilterRequesterScreen ->
                screen.menu.ghostSlots
            },
            FilterRequesterScreenDragDropHandler::handleDragDrop
        ))
    }
}
