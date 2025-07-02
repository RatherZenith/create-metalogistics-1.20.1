package com.xeli.createmetalogistics.distribution

import com.simibubi.create.content.logistics.BigItemStack

interface SnapshotReceiver<T> {
    fun consumeItems(items: List<T>, startIndex: Int, stopIndex: Int = items.size): ConsumptionResult<T>
    val T.sizeOf: Int
    val capacity: Int

    class ConsumptionResult<T> (
        val itemsTaken: Int,
        val nextStartIndex: Int
    )
    class IncompleteManifestData(
        val slice: Pair<Int,Int>, // start and end indices
        val list: List<BigItemStack>,
        val sourceSize: Int
    )

    companion object {
        fun<T> distributeItemsToAllReceivers(receivers: Iterable<SnapshotReceiver<T>>, items: List<T>) {
            var internalIndex = 0
            for(receiver in receivers) {
                val result = receiver.consumeItems(items, internalIndex)
                internalIndex = result.nextStartIndex
                if(internalIndex !in items.indices) {
                    return
                }
            }
        }
        fun SnapshotReceiver<BigItemStack>.generateSingleManifest(items: List<BigItemStack>, startIndex: Int, stopIndex: Int = items.size): Pair<IncompleteManifestData, ConsumptionResult<BigItemStack>> {
            val subList = items.listIterator(startIndex)
            val manifest = takeFromSourceUntil(subList, capacity) { t -> t.sizeOf }

            if(startIndex + manifest.size == items.size) {
                return Pair(IncompleteManifestData(startIndex to startIndex + manifest.size, manifest, items.size), ConsumptionResult(manifest.size, items.size))
            } else {
                return Pair(IncompleteManifestData(startIndex to startIndex + manifest.size, manifest, items.size), ConsumptionResult(manifest.size, subList.nextIndex() - 1))
            }

        }
    }


    fun<T> takeFromSourceUntil(list: ListIterator<T>, amount: Int, counter: (T) -> Int) = buildList {
        var remaining = amount
        for(element in list) {
            if(counter(element) > remaining) return@buildList
            add(element)
            remaining -= counter(element)
        }
    }
}