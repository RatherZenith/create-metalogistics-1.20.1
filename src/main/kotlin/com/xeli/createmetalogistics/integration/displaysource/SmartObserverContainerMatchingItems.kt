package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour
import com.simibubi.create.foundation.item.CountedItemStackList
import net.createmod.catnip.data.IntAttached
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemStackHandler
import java.lang.IllegalArgumentException
import java.util.stream.Stream

inline fun SmartObserverBlockEntity.matchingItems(crossinline filter: (ItemStack) -> Boolean) = sequence<Pair<Int, ItemStack>> {
    val invManipulationBehaviour = getBehaviour(InvManipulationBehaviour.TYPE)
    val handler = invManipulationBehaviour.inventory ?: return@sequence

    for(i in 0 until handler.slots) {
        val stack = handler.getStackInSlot(i)
        if(filter(stack)) {
            yield(i to stack)
        }
    }
}

val SmartObserverBlockEntity.filter: (ItemStack) -> Boolean
    get() = getBehaviour(FilteringBehaviour.TYPE)::test

fun Iterable<BigItemStack>.accumulate(limit: Int): Stream<IntAttached<MutableComponent>> {
    CountedItemStackList(ItemStackHandler(0), null).apply {
        for(item in this@accumulate) {
            add(item.stack, item.count)
        }
        return getTopNames(limit)
    }
}