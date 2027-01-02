package com.xeli.createmetalogistics.util

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity
import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import com.xeli.createmetalogistics.component.set
import net.minecraft.world.item.ItemStack

// splitTicket: given a ticket,
//  put the items on keep into one copy of the ticket (craftingResult)
//  and the items on remove into another copy (removeResult)
//  (if either are empty, put an empty item stack instead of a ticket)
fun splitTicket(stack: ItemStack, keep: List<BigItemStack>, remove: List<BigItemStack>): Pair<ItemStack, ItemStack> {
    val ticketData = stack.get(ModDataComponents.TICKET)!!
    val craftingResult: ItemStack
    if (keep.isNotEmpty()) {
        craftingResult = stack.copy()
        craftingResult.set(ModDataComponents.TICKET, ticketData.copy(list = keep))
    } else {
        craftingResult = ItemStack.EMPTY
    }

    val removeResult: ItemStack
    if (remove.isNotEmpty()) {
        removeResult = stack.copy()
        removeResult.set(ModDataComponents.TICKET, ticketData.copy(list = remove))
    } else {
        removeResult = ItemStack.EMPTY
    }
    return Pair(craftingResult, removeResult)
}

fun splitManifest(stack: ItemStack, keep: List<BigItemStack>, remove: List<BigItemStack>): Pair<ItemStack, ItemStack> {
    val manifestData = stack.get(ModDataComponents.MANIFEST)!!
    val craftingResult: ItemStack
    if (keep.isNotEmpty()) {
        craftingResult = stack.copy()
        craftingResult.set(ModDataComponents.MANIFEST, manifestData.copy(list = keep))
    } else {
        craftingResult = ItemStack.EMPTY
    }

    val removeResult: ItemStack
    if (remove.isNotEmpty()) {
        removeResult = stack.copy()
        removeResult.set(ModDataComponents.MANIFEST, manifestData.copy(list = remove))
    } else {
        removeResult = ItemStack.EMPTY
    }
    return Pair(craftingResult, removeResult)
}

// bySplitting - given an itemstack, a filter, and a splitting function (splitTicket, splitManifest),
// return a function that filters the stack and moves the second result of the splitting function into a deployer
inline fun <T> bySplitting(
    deployer: DeployerBlockEntity,
    stack: ItemStack,
    crossinline split: (ItemStack, T, T) -> Pair<ItemStack, ItemStack>,
    crossinline filter: (ItemStack) -> Pair<T, T>
) = func@{
    val (keep, remove) = filter(stack)
    val (craftingResult, removeResult) = split(stack, keep, remove)
    if (!removeResult.isEmpty) {
        deployer.player.inventory.add(removeResult)
    }
    return@func craftingResult
}
