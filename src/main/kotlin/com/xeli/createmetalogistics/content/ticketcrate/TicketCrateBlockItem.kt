package com.xeli.createmetalogistics.content.ticketcrate

import com.xeli.createmetalogistics.util.altDown
import com.xeli.createmetalogistics.util.shiftDown
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import java.util.*

class TicketCrateBlockItem(block: TicketCrateBlock, properties: Properties) : LogisticallyLinkedBlockItem(block, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        level: Level?,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        if (shiftDown()) {
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip1"))
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip2"))
            tooltipComponents.add(Component.translatable("block.createmetalogistics.ticket_crate.tooltip3"))
        }
        super.appendHoverText(stack, level, tooltipComponents, tooltipFlag)
    }
}
