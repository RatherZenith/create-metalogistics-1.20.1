package com.xeli.createmetalogistics.content.ticketcrate

import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import java.util.*
import java.util.function.Supplier

data class PartialTicketItemEntryEditPacket(
    val blockPos: BlockPos,
    val slot: Int,
    val newTicketEntry: Optional<PartialTicketItemEntry>
) {
    companion object {
        const val MAX_ITEM_COUNT = 999

        fun encode(msg: PartialTicketItemEntryEditPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeInt(msg.slot)
            val entry = msg.newTicketEntry
            buf.writeBoolean(entry.isPresent)
            if (entry.isPresent) {
                PartialTicketItemEntry.encode(entry.get(), buf)
            }
        }

        fun decode(buf: FriendlyByteBuf): PartialTicketItemEntryEditPacket {
            val blockPos = buf.readBlockPos()
            val slot = buf.readInt()
            val entry = if (buf.readBoolean()) Optional.of(PartialTicketItemEntry.decode(buf)) else Optional.empty()
            return PartialTicketItemEntryEditPacket(blockPos, slot, entry)
        }

        fun handle(msg: PartialTicketItemEntryEditPacket, ctx: Supplier<NetworkEvent.Context>) {
            ctx.get().enqueueWork {
                if (msg.newTicketEntry.isPresent) {
                    val entry = msg.newTicketEntry.get()
                    if (entry.item.count < 1 || entry.item.count > MAX_ITEM_COUNT) {
                        throw IllegalStateException("Player may not set item count in a ticket entry below 1 or above $MAX_ITEM_COUNT")
                    }
                }
                val sender = ctx.get().sender ?: return@enqueueWork
                val level = sender.level()

                val blockEntity = level.getBlockEntity(msg.blockPos)
                if (blockEntity is TicketCrateBlockEntity) {
                    blockEntity.playerTrySetEntry(sender, msg.slot, msg.newTicketEntry)
                }
            }
            ctx.get().packetHandled = true
        }
    }
}
