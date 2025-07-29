package com.xeli.createmetalogistics.recipe

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity
import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.component.ModDataComponents
import net.minecraft.world.item.ItemStack

fun splitTicket(stack: ItemStack, keep: List<BigItemStack>, remove: List<BigItemStack>): Pair<ItemStack, ItemStack> {
    val ticketData = stack.get(ModDataComponents.TICKET)!!
    val craftingResult = if(keep.isEmpty()) {
        stack.copy().also {
            it.set(ModDataComponents.TICKET, ticketData.copy(list = keep))
        }
    } else {
        ItemStack.EMPTY
    }
    val removeResult = if(remove.isEmpty()) {
        stack.copy().also {
            it.set(ModDataComponents.TICKET, ticketData.copy(list = remove))
        }
    } else {
        ItemStack.EMPTY
    }
    return Pair(craftingResult, removeResult)
}
fun splitManifest(stack: ItemStack, keep: List<BigItemStack>, remove: List<BigItemStack>): Pair<ItemStack, ItemStack> {
    val manifestData = stack.get(ModDataComponents.MANIFEST)!!
    val craftingResult = if(keep.isEmpty()) {
        stack.copy().also {
            it.set(ModDataComponents.MANIFEST, manifestData.copy(list = keep))
        }
    } else {
        ItemStack.EMPTY
    }
    val removeResult = if(remove.isEmpty()) {
        stack.copy().also {
            it.set(ModDataComponents.MANIFEST, manifestData.copy(list = remove))
        }
    } else {
        ItemStack.EMPTY
    }
    return Pair(craftingResult, removeResult)
}

inline fun<T> bySplitting(deployer: DeployerBlockEntity, stack: ItemStack, crossinline split: (ItemStack, T, T) -> Pair<ItemStack, ItemStack>, crossinline getter: (ItemStack) -> Pair<T, T>) = lambda@{
    val (keep, remove) = getter(stack)
    val (craftingResult, removeResult) = split(stack, keep, remove)
    if(!removeResult.isEmpty) {
        deployer.player.inventory.add(removeResult)
    }
    return@lambda craftingResult
}