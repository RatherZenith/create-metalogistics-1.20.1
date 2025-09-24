package com.xeli.createmetalogistics.content.ticketcrate

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.util.ownerOptional
import io.netty.buffer.ByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import java.util.*

data class PartialTicketItemEntry(
    val item: BigItemStack,
    val packageAddress: Optional<String> = Optional.empty()
) {
    companion object {
        val CODEC: Codec<PartialTicketItemEntry> = RecordCodecBuilder.create { instance ->
            instance.group(
                BigItemStack.CODEC.fieldOf("item").forGetter(PartialTicketItemEntry::item),
                Codec.STRING.optionalFieldOf("packageAddress").forGetter(PartialTicketItemEntry::packageAddress)
            ).apply(instance, ::PartialTicketItemEntry)
        }
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PartialTicketItemEntry> = StreamCodec.composite(
            BigItemStack.STREAM_CODEC, PartialTicketItemEntry::item,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), PartialTicketItemEntry::packageAddress,
            ::PartialTicketItemEntry
        )
    }

    fun toTicketItemWithNetwork(networkBehaviour: LogisticallyLinkedBehaviour, defaultAddress: String = ""): ItemStack {
        val owner = networkBehaviour.ownerOptional

        val ticket = TicketData(
            listOf(item),
            packageAddress.orElse(defaultAddress),
            Optional.empty(),
            owner
        )
        val itemStack = ItemStack(ModItems.ticketItem.get())
        itemStack.set(ModDataComponents.TICKET, ticket)
        return itemStack
    }
}