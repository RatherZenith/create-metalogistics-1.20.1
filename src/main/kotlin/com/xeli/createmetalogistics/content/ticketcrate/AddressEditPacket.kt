package com.xeli.createmetalogistics.content.ticketcrate

import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

data class AddressEditPacket(
    val blockPos: BlockPos,
    val newAddress: String
) {
    companion object {
        fun encode(msg: AddressEditPacket, buf: FriendlyByteBuf) {
            buf.writeBlockPos(msg.blockPos)
            buf.writeUtf(msg.newAddress)
        }

        fun decode(buf: FriendlyByteBuf): AddressEditPacket =
            AddressEditPacket(buf.readBlockPos(), buf.readUtf())

        fun handle(msg: AddressEditPacket, ctx: Supplier<NetworkEvent.Context>) {
            ctx.get().enqueueWork {
                val sender = ctx.get().sender ?: return@enqueueWork
                val level = sender.level()

                val blockEntity = level.getBlockEntity(msg.blockPos)
                if (blockEntity is TicketCrateBlockEntity) {
                    blockEntity.playerTrySetAddress(sender, msg.newAddress)
                }
            }
            ctx.get().packetHandled = true
        }
    }
}
