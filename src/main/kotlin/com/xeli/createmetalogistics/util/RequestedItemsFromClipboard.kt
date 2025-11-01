package com.xeli.createmetalogistics.util

import com.simibubi.create.AllDataComponents
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import net.minecraft.world.item.ItemStack

fun requestedItemsFromClipboard(clipboard: ItemStack): List<BigItemStack> {
    val pages = clipboard.get(AllDataComponents.CLIPBOARD_CONTENT) ?: return emptyList()
    val items = InventorySummary()
    for(page in pages.pages) {
        for(entry in page) {
            if(!entry.icon.isEmpty && !entry.checked) {
                items.add(BigItemStack(entry.icon, entry.itemAmount))
            }
        }
    }
    return items.stacksByCount
}

fun clearRequestedItemsFromClipboard(clipboard: ItemStack) {
    val pages = clipboard.get(AllDataComponents.CLIPBOARD_CONTENT) ?: return
    for(page in pages.pages) {
        for(entry in page) {
            if(!entry.icon.isEmpty && !entry.checked) {
                entry.checked = true
            }
        }
    }
    clipboard.set(AllDataComponents.CLIPBOARD_CONTENT, pages)
}