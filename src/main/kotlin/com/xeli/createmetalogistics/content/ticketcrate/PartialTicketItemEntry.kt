package com.xeli.createmetalogistics.content.ticketcrate

import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.ModNbt
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.component.set
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.util.ownerOptional
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.item.ItemStack
import java.util.*

data class PartialTicketItemEntry(
    val item: BigItemStack,
    val packageAddress: Optional<String> = Optional.empty()
) {
    companion object {
        fun read(tag: CompoundTag): PartialTicketItemEntry = PartialTicketItemEntry(
            BigItemStack.read(tag.getCompound("item")),
            ModNbt.readOptionalString(tag, "packageAddress")
        )

        fun encode(entry: PartialTicketItemEntry, buf: FriendlyByteBuf) {
            entry.item.send(buf)
            val address = entry.packageAddress
            buf.writeBoolean(address.isPresent)
            if (address.isPresent) {
                buf.writeUtf(address.get())
            }
        }

        fun decode(buf: FriendlyByteBuf): PartialTicketItemEntry {
            val item = BigItemStack.receive(buf)
            val address = if (buf.readBoolean()) Optional.of(buf.readUtf()) else Optional.empty()
            return PartialTicketItemEntry(item, address)
        }
    }

    fun write(): CompoundTag {
        val tag = CompoundTag()
        tag.put("item", item.write())
        ModNbt.writeOptionalString(tag, "packageAddress", packageAddress)
        return tag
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
