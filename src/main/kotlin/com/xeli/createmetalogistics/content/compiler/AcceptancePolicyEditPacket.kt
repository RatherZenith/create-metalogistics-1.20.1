package com.xeli.createmetalogistics.content.compiler

import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

data class AcceptancePolicyEditPacket(
    val blockPos: BlockPos,
    val newPolicy: AcceptancePolicy
) {
    companion object {
        fun encode(msg: AcceptancePolicyEditPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeEnum(msg.newPolicy)
        }

        fun decode(buf: FriendlyByteBuf): AcceptancePolicyEditPacket =
            AcceptancePolicyEditPacket(buf.readBlockPos(), buf.readEnum(AcceptancePolicy::class.java))

        fun handle(msg: AcceptancePolicyEditPacket, ctx: Supplier<NetworkEvent.Context>) {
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
