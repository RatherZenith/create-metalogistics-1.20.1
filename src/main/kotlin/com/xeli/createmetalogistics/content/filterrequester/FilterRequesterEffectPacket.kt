package com.xeli.createmetalogistics.content.filterrequester

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadContext

data class FilterRequesterEffectPacket(
    val blockPos: BlockPos,
    val success: Boolean
) : CustomPacketPayload {
    companion object {
        val TYPE = CustomPacketPayload.Type<FilterRequesterEffectPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "filter_requester_effect")
        )
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FilterRequesterEffectPacket> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            FilterRequesterEffectPacket::blockPos,
            ByteBufCodecs.BOOL,
            FilterRequesterEffectPacket::success,
            ::FilterRequesterEffectPacket
        )

        object ClientPayloadHandler {
            fun handlePacket(packet: FilterRequesterEffectPacket, context: IPayloadContext) {
                val level = context.player().level()

                val blockEntity = level.getBlockEntity(packet.blockPos)
                if(blockEntity is FilterRequesterBlockEntity) {
                    blockEntity.playEffect(packet.success)
                }
            }
        }
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }

}