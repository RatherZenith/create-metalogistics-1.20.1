package com.xeli.createmetalogistics.content.ticketcrate

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import java.util.*

class TicketCrateBlockItem(block: TicketCrateBlock, properties: Properties) : LogisticallyLinkedBlockItem(block, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        tooltipContext: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        if (tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip1"))
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip2"))
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip3"))
        }
        super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag)
    }
}