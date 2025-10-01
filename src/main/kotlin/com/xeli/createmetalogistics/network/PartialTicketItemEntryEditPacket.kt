package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.ticketcrate.PartialTicketItemEntry
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadContext
import java.util.*

data class PartialTicketItemEntryEditPacket(
    val blockPos: BlockPos,
    val slot: Int,
    val newTicketEntry: Optional<PartialTicketItemEntry>
) : CustomPacketPayload {
    companion object {
        val TYPE = CustomPacketPayload.Type<PartialTicketItemEntryEditPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "ticket_crate_entry_edit")
        )
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PartialTicketItemEntryEditPacket> =
            StreamCodec.composite(
                BlockPos.STREAM_CODEC,
                PartialTicketItemEntryEditPacket::blockPos,
                ByteBufCodecs.INT,
                PartialTicketItemEntryEditPacket::slot,
                ByteBufCodecs.optional(PartialTicketItemEntry.STREAM_CODEC),
                PartialTicketItemEntryEditPacket::newTicketEntry,
                ::PartialTicketItemEntryEditPacket
            )
        const val MAX_ITEM_COUNT = 999

        object ServerPayloadHandler {
            fun handlePacket(packet: PartialTicketItemEntryEditPacket, context: IPayloadContext) {
                if(packet.newTicketEntry.isPresent) {
                    val entry = packet.newTicketEntry.get()
                    if(entry.item.count < 1 || entry.item.count > MAX_ITEM_COUNT) {
                        throw IllegalStateException("Player may not set item count in a ticket entry below 1 or above $MAX_ITEM_COUNT")
                    }
                }
                val level = context.player().level()

                val blockEntity = level.getBlockEntity(packet.blockPos)
                if (blockEntity is TicketCrateBlockEntity) {
                    blockEntity.playerTrySetEntry(context.player(), packet.slot, packet.newTicketEntry)
                }
            }
        }
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
