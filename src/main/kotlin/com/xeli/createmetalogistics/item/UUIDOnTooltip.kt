package com.xeli.createmetalogistics.item

import java.util.UUID
import java.util.Optional

fun Optional<UUID>.forTooltip(): String {
    if(isEmpty) return "null"
    val fullString = get().toString()
    return "${fullString.subSequence(0, 5)}..."
}
fun Optional<UUID>.forTooltipLong(): String {
    if(isEmpty) return "null"
    val fullString = get().toString()
    return fullString
}