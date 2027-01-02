package com.xeli.createmetalogistics.content.compiler

import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

data class SecurityPolicyEditPacket(
    val blockPos: net.minecraft.core.BlockPos,
    val newPolicy: SecurityPolicy
) {
    companion object {
        fun encode(msg: SecurityPolicyEditPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeEnum(msg.newPolicy)
        }

        fun decode(buf: FriendlyByteBuf): SecurityPolicyEditPacket =
            SecurityPolicyEditPacket(buf.readBlockPos(), buf.readEnum(SecurityPolicy::class.java))

        fun handle(msg: SecurityPolicyEditPacket, ctx: Supplier<NetworkEvent.Context>) {
            ctx.get().enqueueWork {
                val sender = ctx.get().sender ?: return@enqueueWork
                val level = sender.level()

                val blockEntity = level.getBlockEntity(msg.blockPos)
                if (blockEntity is StockManifestCompilerBlockEntity) {
                    blockEntity.playerTryMakeEdit(sender, msg.newPolicy)
                }
            }
            ctx.get().packetHandled = true
        }
    }
}
