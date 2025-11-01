package com.xeli.createmetalogistics.integration.jei

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.screen.custom.FilterRequesterScreen
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.handlers.IGhostIngredientHandler
import mezz.jei.api.ingredients.ITypedIngredient
import net.minecraft.client.renderer.Rect2i
import net.minecraft.world.item.ItemStack

object FilterRequesterScreenGhostHandler : IGhostIngredientHandler<FilterRequesterScreen> {
    override fun <I : Any> getTargetsTyped(
        gui: FilterRequesterScreen,
        ingredient: ITypedIngredient<I>,
        doStart: Boolean
    ): List<IGhostIngredientHandler.Target<I>> {
        val menu = gui.menu
        // todo: handle fluid (generic, etc) types if a fluid packager is added
        LogisticsMod.LOGGER.info("Ingredient class: ${ingredient.type}")
        if (ingredient.type != VanillaTypes.ITEM_STACK) {
            return emptyList()
        }
        val targets = buildList {
            for (slot in menu.ghostSlots) {
                add(object : IGhostIngredientHandler.Target<I> {
                    override fun accept(ingredient: I) {
                        ingredient as ItemStack
                        if(menu.canUseAsFilterItem(ingredient)) {
                            slot.set(ingredient.copyWithCount(1))
                            menu.filterItemChanged(ingredient)
                        }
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