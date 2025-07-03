package com.xeli.createmetalogistics.component

import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.world.item.ItemStack

fun areEqualBigItemStack(list1: List<BigItemStack>, list2: List<BigItemStack>): Boolean {
    if (list1.size != list2.size) return false
    for (i in list1.indices) {
        if (!ItemStack.isSameItemSameComponents(list1[i].stack, list2[i].stack)) {
            return false
        }
        if (list1[i].count != list2[i].count) {
            return false
        }
    }
    return true
}

fun areEqualItemStack(list1: List<ItemStack>, list2: List<ItemStack>): Boolean {
    if (list1.size != list2.size) return false
    for (i in list1.indices) {
        if (!ItemStack.isSameItemSameComponents(list1[i], list2[i])) {
            return false
        }
        if (list1[i].count != list2[i].count) {
            return false
        }
    }
    return true
}