package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.compiler.SecurityPolicy
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadContext

data class SecurityPolicyEditPacket(
    val blockPos: BlockPos,
    val newPolicy: SecurityPolicy
) : CustomPacketPayload {
    companion object {
        val TYPE = CustomPacketPayload.Type<SecurityPolicyEditPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "stock_manifest_compiler_security_edit")
        )
        val STREAM_CODEC: StreamCodec<ByteBuf, SecurityPolicyEditPacket> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            SecurityPolicyEditPacket::blockPos,
            SecurityPolicy.ID_STREAM_CODEC,
            SecurityPolicyEditPacket::newPolicy,
            ::SecurityPolicyEditPacket
        )

        object ServerPayloadHandler {
            fun handlePacket(packet: SecurityPolicyEditPacket, context: IPayloadContext) {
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