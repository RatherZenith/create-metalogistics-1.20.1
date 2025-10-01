package com.xeli.createmetalogistics.content.compiler

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.util.filterHasInNetwork
import io.netty.buffer.ByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import net.minecraft.world.item.ItemStack
import java.util.function.IntFunction

enum class AcceptancePolicy {
    ACCEPT_PARTIAL_CONSUME_ALL,
    REQUIRE_ALL,
    ACCEPT_PARTIAL_CONSUME_PART;

    open fun getDescription(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}.description")

    open fun getName(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}")

    inline fun processTicketWith(stack: ItemStack, behaviour: LogisticallyLinkedBehaviour, crossinline sendRequest: (TicketData) -> Unit, crossinline placeInOutput: (TicketData) -> Unit): ItemStack {
        // we want to avoid calling `filterHasInNetwork` unless it's required for the chosen mode
        val data = stack.ticketData
        when(this) {
            ACCEPT_PARTIAL_CONSUME_ALL -> {
                sendRequest(data)
                return stack.copyWithCount(stack.count - 1)
            }
            REQUIRE_ALL -> {
                val remainder = data.filterHasInNetwork(behaviour).second
                if(remainder.isEmpty()) {
                    sendRequest(data)
                    return stack.copyWithCount(stack.count - 1)
                }
                return stack
            }
            ACCEPT_PARTIAL_CONSUME_PART -> {
                val (itemsHasInNetwork, remainder) = data.filterHasInNetwork(behaviour)
                if(remainder.isEmpty()) {
                    sendRequest(data)
                    return stack.copyWithCount(stack.count - 1)
                } else {
                    val acceptData = data.copy(list = itemsHasInNetwork)
                    val remainderData = data.copy(list = remainder)
                    sendRequest(acceptData)
                    placeInOutput(remainderData)
                    return stack.copyWithCount(stack.count - 1)
                }
            }
        }
    }

    companion object {
        val default = ACCEPT_PARTIAL_CONSUME_ALL
        val BY_ID: IntFunction<AcceptancePolicy> = ByIdMap.continuous(
            AcceptancePolicy::ordinal,
            entries.toTypedArray(),
            ByIdMap.OutOfBoundsStrategy.ZERO
        )

        val ID_STREAM_CODEC: StreamCodec<ByteBuf, AcceptancePolicy> = ByteBufCodecs.idMapper(
            BY_ID, AcceptancePolicy::ordinal
        )
        val ItemStack.ticketData: TicketData
            get() = get(ModDataComponents.TICKET)!!
    }
}