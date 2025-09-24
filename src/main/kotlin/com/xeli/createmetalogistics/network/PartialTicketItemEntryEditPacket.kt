package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.content.ticketcrate.PartialTicketItemEntry
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockEntity
import io.netty.buffer.ByteBuf
import mezz.jei.api.helpers.ICodecHelper
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.neoforged.neoforge.network.handling.IPayloadContext
import java.util.*

data class PartialTicketItemEntryEditPacket(
    val blockPos: BlockPos,
    val slot: Int,
    val newTicketEntry: Optional<PartialTicketItemEntry>
): CustomPacketPayload
{
    companion object {
        val TYPE = CustomPacketPayload.Type<PartialTicketItemEntryEditPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "ticket_crate_entry_edit")
        )
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PartialTicketItemEntryEditPacket> = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PartialTicketItemEntryEditPacket::blockPos,
            ByteBufCodecs.INT, PartialTicketItemEntryEditPacket::slot,
            ByteBufCodecs.optional(PartialTicketItemEntry.STREAM_CODEC), PartialTicketItemEntryEditPacket::newTicketEntry,
            ::PartialTicketItemEntryEditPacket
        )
        object ServerPayloadHandler {
            fun handlePacket(packet: PartialTicketItemEntryEditPacket, context: IPayloadContext) {
                val level = context.player().level()

                val blockEntity = level.getBlockEntity(packet.blockPos)
                if(blockEntity is TicketCrateBlockEntity) {
                    blockEntity.playerTryMakeEdit(context.player(), packet.slot, packet.newTicketEntry)
                }
            }
        }
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
