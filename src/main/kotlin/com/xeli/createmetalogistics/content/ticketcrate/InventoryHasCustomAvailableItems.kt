package com.xeli.createmetalogistics.content.ticketcrate

import com.simibubi.create.content.logistics.packager.InventorySummary

interface InventoryHasCustomAvailableItems {
    fun transferAvailableItems(mutable: InventorySummary)
}