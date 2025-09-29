package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.compiler.AcceptancePolicy
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadContext

data class AcceptancePolicyEditPacket(
    val blockPos: BlockPos,
    val newPolicy: AcceptancePolicy
) : CustomPacketPayload {
    companion object {
        val TYPE = CustomPacketPayload.Type<AcceptancePolicyEditPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "stock_manifest_compiler_acceptance_edit")
        )
        val STREAM_CODEC: StreamCodec<ByteBuf, AcceptancePolicyEditPacket> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            AcceptancePolicyEditPacket::blockPos,
            AcceptancePolicy.ID_STREAM_CODEC,
            AcceptancePolicyEditPacket::newPolicy,
            ::AcceptancePolicyEditPacket
        )

        object ServerPayloadHandler {
            fun handlePacket(packet: AcceptancePolicyEditPacket, context: IPayloadContext) {
                val level = context.player().level()

                val blockEntity = level.getBlockEntity(packet.blockPos)
                if (blockEntity is StockManifestCompilerBlockEntity) {
                    blockEntity.playerTryMakeEdit(context.player(), packet.newPolicy)
                }
            }
        }
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}