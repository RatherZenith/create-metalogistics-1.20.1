package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import com.xeli.createmetalogistics.component.has
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class TicketCountItemsDisplaySource: NumericSingleLineDisplaySource() {
    override fun provideLine(context: DisplayLinkContext, stats: DisplayTargetStats): MutableComponent {
        val sourceBE = context.sourceBlockEntity as? SmartObserverBlockEntity ?: return ZERO.copy()

        var counts = 0
        for((index, matchingItem) in sourceBE.matchingItems(sourceBE.filter)) {
            if(matchingItem.has(ModDataComponents.TICKET)) {
                val items = matchingItem.get(ModDataComponents.TICKET)!!.list
                for(item in items) {
                    if(sourceBE.filter(item.stack)) {
                        counts += item.count
                    }
                }
            }
        }
        return Component.literal(counts.toString())
    }

    override fun getTranslationKey(): String = "count_items_in_tickets"

    override fun allowsLabeling(context: DisplayLinkContext): Boolean = true
}