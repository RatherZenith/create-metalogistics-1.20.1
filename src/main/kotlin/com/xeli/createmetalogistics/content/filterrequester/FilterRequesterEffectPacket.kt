package com.xeli.createmetalogistics.content.filterrequester

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

data class FilterRequesterEffectPacket(
    val blockPos: BlockPos,
    val success: Boolean
) {
    companion object {
        fun encode(msg: FilterRequesterEffectPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeBoolean(msg.success)
        }

        fun decode(buf: FriendlyByteBuf): FilterRequesterEffectPacket =
            FilterRequesterEffectPacket(buf.readBlockPos(), buf.readBoolean())

        fun handle(msg: FilterRequesterEffectPacket, ctx: Supplier<NetworkEvent.Context>) {
            ctx.get().enqueueWork {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                    Runnable {
                        val level = Minecraft.getInstance().level ?: return@Runnable

                        val blockEntity = level.getBlockEntity(msg.blockPos)
                        if (blockEntity is FilterRequesterBlockEntity) {
                            blockEntity.playEffect(msg.success)
                        }
                    }
                }
            }
            ctx.get().packetHandled = true
        }
    }
}
