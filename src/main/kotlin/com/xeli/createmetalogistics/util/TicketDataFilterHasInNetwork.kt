package com.xeli.createmetalogistics.util

import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager
import com.xeli.createmetalogistics.component.TicketData

fun TicketData.filterHasInNetwork(network: LogisticallyLinkedBehaviour): Pair<List<BigItemStack>, List<BigItemStack>> {
    val summary = LogisticsManager.getSummaryOfNetwork(network.freqId, true)
    val itemsCanBeTaken = mutableListOf<BigItemStack>()
    val remainder = mutableListOf<BigItemStack>()
    for (item in list) {
        val count = summary.getCountOf(item.stack)
        if (count >= item.count) {
            itemsCanBeTaken.add(item)
        } else if (count > 0) {
            itemsCanBeTaken.add(BigItemStack(item.stack, count))
            remainder.add(BigItemStack(item.stack, item.count - count))
        } else {
            remainder.add(item)
        }
    }
    return Pair(itemsCanBeTaken, remainder)
}