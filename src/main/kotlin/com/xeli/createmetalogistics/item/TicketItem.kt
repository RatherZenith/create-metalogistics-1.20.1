package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import kotlin.jvm.optionals.getOrNull
import kotlin.math.min

class TicketItem(settings: Properties): Item(settings) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        stack.get(ModDataComponents.TICKET)?.let {
            ticketData ->
            tooltipComponents.add(Component.literal("Encoded stacks: ${ticketData.list.size}"))
            val stringToDisplay = if(tooltipFlag.hasShiftDown()) ticketData.packageAddress else {
                if(ticketData.packageAddress.length > 18) {
                    ticketData.packageAddress.substring(18) + "..."
                } else {
                    ticketData.packageAddress
                }
            }
            tooltipComponents.add(Component.literal("Forwarding address: \"${ticketData.packageAddress}\""))
            if(tooltipFlag.hasAltDown()) {
                tooltipComponents.add(Component.literal("Network owner ID (if locked): ${ticketData.requestNetworkOwnerId.forTooltipLong()}"))
            }
            if(tooltipFlag.hasAltDown()) {
                tooltipComponents.add(Component.literal("Manifest origin ID: ${ticketData.originNetworkId.forTooltipLong()}"))
            }
            val maxItems = if(tooltipFlag.hasShiftDown()) 10 else 1
            val itemRange = min(maxItems, ticketData.list.size)
            for(i in 0 until itemRange) {
                val bigItemStack = ticketData.list[i]
                tooltipComponents.add(Component.literal("  ").append(bigItemStack.stack.hoverName).append(" x${bigItemStack.count}").withStyle(ChatFormatting.DARK_GRAY))
                bigItemStack.stack.hoverName.plainCopy()
            }
            if(ticketData.list.size > maxItems) {
                tooltipComponents.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY))
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }
}