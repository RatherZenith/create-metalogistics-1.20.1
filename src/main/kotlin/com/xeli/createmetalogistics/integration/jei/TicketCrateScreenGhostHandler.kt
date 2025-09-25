package com.xeli.createmetalogistics.integration.jei

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.handlers.IGhostIngredientHandler
import mezz.jei.api.ingredients.ITypedIngredient
import net.minecraft.client.renderer.Rect2i
import net.minecraft.world.item.ItemStack

object TicketCrateScreenGhostHandler : IGhostIngredientHandler<TicketCrateScreen> {
    override fun <I : Any> getTargetsTyped(
        gui: TicketCrateScreen,
        ingredient: ITypedIngredient<I>,
        doStart: Boolean
    ): List<IGhostIngredientHandler.Target<I>> {
        val menu = gui.menu
        // todo: handle fluid (generic, etc) types if fluid tickets are added
        LogisticsMod.LOGGER.info("Ingredient class: ${ingredient.type}")
        if (ingredient.type != VanillaTypes.ITEM_STACK) {
            return emptyList()
        }
        val targets = buildList {
            for (slot in menu.ghostSlots) {
                add(object : IGhostIngredientHandler.Target<I> {
                    override fun accept(ingredient: I) {
                        LogisticsMod.LOGGER.info("Ghost ingredient type: ${ingredient::class.qualifiedName}")
                        ingredient as ItemStack
                        slot.set(ingredient.copyWithCount(1))
                        menu.editSlot(menu.ghostSlots.indexOf(slot), ingredient)
                    }

                    override fun getArea(): Rect2i {
                        return Rect2i(
                            gui.guiLeft + slot.x, gui.guiTop + slot.y, 16, 16
                        )
                    }
                })
            }
        }
        return targets
    }

    override fun onComplete() {

    }
}