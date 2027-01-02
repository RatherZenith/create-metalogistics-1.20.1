package com.xeli.createmetalogistics.integration.emi

import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import dev.emi.emi.api.stack.EmiIngredient
import net.minecraft.world.inventory.Slot
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
object TicketCrateScreenDragDropHandler {
    fun handleDragDrop(screen: TicketCrateScreen, slot: Slot, emiIngredient: EmiIngredient) {
        val stack = (emiIngredient.emiStacks.firstOrNull() ?: return).itemStack
        slot.set(stack.copyWithCount(1))
        val index = screen.menu.ghostSlots.indexOf(slot)
        screen.menu.editSlot(index, stack)
    }
}