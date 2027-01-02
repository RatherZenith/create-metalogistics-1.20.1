package com.xeli.createmetalogistics.util

import com.simibubi.create.content.equipment.clipboard.ClipboardEntry
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import net.minecraft.world.item.ItemStack

fun requestedItemsFromClipboard(clipboard: ItemStack): List<BigItemStack> {
    val pages = ClipboardEntry.readAll(clipboard)
    val items = InventorySummary()
    for (page in pages) {
        for (entry in page) {
            if (!entry.icon.isEmpty && !entry.checked) {
                items.add(BigItemStack(entry.icon, entry.itemAmount))
            }
        }
    }
    return items.stacksByCount
}

fun clearRequestedItemsFromClipboard(clipboard: ItemStack) {
    val pages = ClipboardEntry.readAll(clipboard)
    var changed = false
    for (page in pages) {
        for (entry in page) {
            if (!entry.icon.isEmpty && !entry.checked) {
                entry.checked = true
                changed = true
            }
        }
    }
    if (changed) {
        ClipboardEntry.saveAll(pages, clipboard)
    }
}

fun hasClipboardContent(clipboard: ItemStack): Boolean {
    for (page in ClipboardEntry.readAll(clipboard)) {
        if (page.isNotEmpty()) return true
    }
    return false
}
