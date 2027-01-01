package com.xeli.createmetalogistics.content.compiler.distribution

interface SnapshotReceiver<T> {
    fun consumeItems(items: List<T>, startIndex: Int, stopIndex: Int = items.size): ConsumptionResult<T>
    val T.sizeOf: Int
    val capacity: Int

    class ConsumptionResult<T>(
        val itemsTaken: Int,
        val nextStartIndex: Int
    )

    class IncompleteManifestData<T>(
        val slice: Pair<Int, Int>, // start and end indices
        val list: List<T>,
        val sourceSize: Int
    )

    companion object {
        fun <T> distributeToAllReceivers(
            receivers: Iterable<SnapshotReceiver<T>>,
            items: List<T>
        ): List<SnapshotReceiver<T>> {
            var internalIndex = 0
            val touchedReceivers = mutableListOf<SnapshotReceiver<T>>()
            for (receiver in receivers) {
                val result = receiver.consumeItems(items, internalIndex)
                internalIndex = result.nextStartIndex
                touchedReceivers.add(receiver)
                if (internalIndex !in items.indices) {
                    return touchedReceivers
                }
            }
            return touchedReceivers
        }
    }

    fun generateSingleManifest(
        items: List<T>,
        startIndex: Int,
        stopIndex: Int = items.size
    ): Pair<IncompleteManifestData<T>, ConsumptionResult<T>> {
        val subList = items.listIterator(startIndex)
        val manifest = takeFromSourceUntil(subList, capacity) { t -> t.sizeOf }

        if (startIndex + manifest.size == items.size) {
            return Pair(
                IncompleteManifestData(startIndex to startIndex + manifest.size, manifest, items.size),
                ConsumptionResult(manifest.size, items.size)
            )
        } else {
            return Pair(
                IncompleteManifestData(startIndex to startIndex + manifest.size, manifest, items.size),
                ConsumptionResult(manifest.size, subList.nextIndex() - 1)
            )
        }
    }

    private inline fun <T> takeFromSourceUntil(list: ListIterator<T>, amount: Int, counter: (T) -> Int) = buildList {
        var remaining = amount
        for (element in list) {
            val complexity = counter(element)
            // Desired behavior - skip over elements that will never fit in a receiver, assuming all receivers are of the same capacity
            if (complexity <= amount) {
                if (complexity > remaining) return@buildList
                add(element)
                remaining -= counter(element)
            }
        }
    }
}