package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import com.xeli.createmetalogistics.component.has
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class TicketAddressDisplaySource: SingleLineDisplaySource() {
    // Get the address of the first ticket
    override fun provideLine(context: DisplayLinkContext, stats: DisplayTargetStats): MutableComponent {
        val sourceBE = context.sourceBlockEntity as? SmartObserverBlockEntity ?: return EMPTY_LINE

        for((index, matchingItem) in sourceBE.matchingItems(sourceBE.filter)) {
            if(matchingItem.has(ModDataComponents.TICKET)) {
                return Component.literal(matchingItem.get(ModDataComponents.TICKET)!!.packageAddress)
            }
        }
        return EMPTY_LINE
    }

    override fun getTranslationKey(): String = "read_ticket_address"
    override fun allowsLabeling(context: DisplayLinkContext): Boolean = true
}