package com.xeli.createmetalogistics.content.filterrequester

import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.item.ItemStack
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

data class ConfigureFilterRequesterPacket(
    val blockPos: BlockPos,
    val filterItemStack: ItemStack,
    val amountToRequest: Int,
    val encodedTargetAddress: String,
    val allowPartialRequests: Boolean,
    val filterPolicy: FilterPolicy
) {
    companion object {
        fun encode(msg: ConfigureFilterRequesterPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeItem(msg.filterItemStack)
            buf.writeInt(msg.amountToRequest)
            buf.writeUtf(msg.encodedTargetAddress)
            buf.writeBoolean(msg.allowPartialRequests)
            buf.writeEnum(msg.filterPolicy)
        }

        fun decode(buf: FriendlyByteBuf): ConfigureFilterRequesterPacket = ConfigureFilterRequesterPacket(
            buf.readBlockPos(),
            buf.readItem(),
            buf.readInt(),
            buf.readUtf(),
            buf.readBoolean(),
            buf.readEnum(FilterPolicy::class.java)
        )

        fun handle(msg: ConfigureFilterRequesterPacket, ctx: Supplier<NetworkEvent.Context>) {
            ctx.get().enqueueWork {
                val sender = ctx.get().sender ?: return@enqueueWork
                val level = sender.level()

                val blockEntity = level.getBlockEntity(msg.blockPos)
                if (blockEntity is FilterRequesterBlockEntity) {
                    blockEntity.playerTryConfigure(
                        sender,
                        msg.filterItemStack,
                        msg.amountToRequest,
                        msg.encodedTargetAddress,
                        msg.allowPartialRequests,
                        msg.filterPolicy,
                    )
                }
            }
            ctx.get().packetHandled = true
        }
    }
}
