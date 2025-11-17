package com.xeli.createmetalogistics.content.ticketcrate

import com.simibubi.create.content.logistics.packager.InventorySummary
import ru.zznty.create_factory_abstractions.api.generic.capability.GenericInventory
import ru.zznty.create_factory_abstractions.api.generic.capability.GenericInventorySummaryProvider
import ru.zznty.create_factory_abstractions.api.generic.key.GenericKey
import ru.zznty.create_factory_abstractions.api.generic.key.GenericKeyRegistration
import ru.zznty.create_factory_abstractions.generic.key.item.ItemKey
import ru.zznty.create_factory_abstractions.generic.support.GenericInventorySummary

interface InventoryHasCustomAvailableItems: GenericInventorySummaryProvider, GenericInventory {
    fun transferAvailableItems(mutable: InventorySummary)

    // CFL compat
    override fun get(registration: GenericKeyRegistration): GenericInventorySummaryProvider? {
        return this
    }
    override fun apply(summary: GenericInventorySummary) {
        transferAvailableItems(summary.asSummary())
        // ?
    }
}