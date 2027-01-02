package com.xeli.createmetalogistics.integration.emi

import com.xeli.createmetalogistics.screen.custom.FilterRequesterScreen
import dev.emi.emi.api.stack.EmiIngredient
import net.minecraft.world.inventory.Slot
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
object FilterRequesterScreenDragDropHandler {
    fun handleDragDrop(screen: FilterRequesterScreen, slot: Slot, emiIngredient: EmiIngredient) {
        val stack = (emiIngredient.emiStacks.firstOrNull() ?: return).itemStack
        if(!screen.menu.canUseAsFilterItem(stack)) return

        slot.set(stack.copyWithCount(1))
        val index = screen.menu.ghostSlots.indexOf(slot)
        screen.menu.filterItemChanged(stack.copy())
    }
}