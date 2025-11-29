package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource.ZERO
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity
import com.xeli.createmetalogistics.component.ModDataComponents
import net.createmod.catnip.data.IntAttached
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import java.util.stream.Stream

class TicketListItemsDisplaySource: ValueListDisplaySource() {
    override fun provideEntries(context: DisplayLinkContext, maxRows: Int): Stream<IntAttached<MutableComponent>> {
        val sourceBE = context.sourceBlockEntity as? SmartObserverBlockEntity ?: return Stream.empty()

        val accumulator = sequence {
            for((index, matchingItem) in sourceBE.matchingItems(sourceBE.filter)) {
                if(matchingItem.has(ModDataComponents.TICKET)) {
                    val items = matchingItem.get(ModDataComponents.TICKET)!!.list
                    for(item in items) {
                        if(sourceBE.filter(item.stack)) {
                            yield(item)
                        }
                    }
                }
            }
        }

        return accumulator.asIterable().accumulate(maxRows)
    }

    override fun getTranslationKey(): String = "list_items_in_tickets"

    override fun valueFirst(): Boolean = true
}