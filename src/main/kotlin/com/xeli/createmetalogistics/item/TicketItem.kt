package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.util.altDown
import com.xeli.createmetalogistics.util.shiftDown
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import kotlin.math.min

class TicketItem(settings: Properties) : Item(settings) {
    override fun appendHoverText(
        stack: ItemStack,
        level: Level?,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        stack.get(ModDataComponents.TICKET)?.let { ticketData ->
            // "Encoded stacks: X"
            tooltipComponents.add(
                Component.translatable(
                    "item.createmetalogistics.ticket.tooltip1",
                    ticketData.list.size
                )
            )

            // Show package address (forwarding address)
            val stringToDisplay = if (shiftDown()) ticketData.packageAddress else {
                if (ticketData.packageAddress.length > 18) {
                    ticketData.packageAddress.substring(18) + "..."
                } else {
                    ticketData.packageAddress
                }
            }

            // Show origin ID and this network's owner ID
            tooltipComponents.add(Component.translatable("item.createmetalogistics.ticket.tooltip2", stringToDisplay))
            if (altDown()) {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.ticket.tooltip3",
                        ticketData.requestNetworkOwnerId.forTooltipLong()
                    )
                )
            }
            if (altDown()) {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.ticket.tooltip4",
                        ticketData.originNetworkId.forTooltipLong()
                    )
                )
            }

            // List items
            // Note: Maximum number of types in a single package order is normally 9
            val maxItems = if (shiftDown()) 10 else 1
            val itemRange = min(maxItems, ticketData.list.size)
            for (i in 0 until itemRange) {
                val bigItemStack = ticketData.list[i]
                tooltipComponents.add(
                    Component.literal("  ").append(bigItemStack.stack.hoverName).append(" x${bigItemStack.count}")
                        .withStyle(ChatFormatting.DARK_GRAY)
                )
            }
            if (ticketData.list.size > maxItems) {
                tooltipComponents.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY))
            }
        }
        super.appendHoverText(stack, level, tooltipComponents, tooltipFlag)
    }
}
