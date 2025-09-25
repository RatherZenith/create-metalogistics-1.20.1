package com.xeli.createmetalogistics.integration.emi

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import dev.emi.emi.api.EmiDragDropHandler
import dev.emi.emi.api.stack.EmiIngredient
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.gui.handlers.IGhostIngredientHandler
import mezz.jei.api.ingredients.ITypedIngredient
import net.minecraft.client.renderer.Rect2i
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
object TicketCrateScreenGhostHandler {
    fun handleDragDrop(screen: TicketCrateScreen, slot: Slot, emiIngredient: EmiIngredient) {
        val stack = (emiIngredient.emiStacks.firstOrNull() ?: return).itemStack
        slot.set(stack.copyWithCount(1))
        val index = screen.menu.ghostSlots.indexOf(slot)
        screen.menu.editSlot(index, stack)
    }
}