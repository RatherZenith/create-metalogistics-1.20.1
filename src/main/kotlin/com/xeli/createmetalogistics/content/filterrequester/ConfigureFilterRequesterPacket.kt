package com.xeli.createmetalogistics.content.filterrequester

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.network.handling.IPayloadContext

data class ConfigureFilterRequesterPacket(
    val blockPos: BlockPos,
    val filterItemStack: ItemStack,
    val amountToRequest: Int,
    val encodedTargetAddress: String,
    val allowPartialRequests: Boolean,
    val filterPolicy: FilterPolicy
) : CustomPacketPayload {
    companion object {
        val TYPE = CustomPacketPayload.Type<ConfigureFilterRequesterPacket>(
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "configure_filter_requester")
        )
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ConfigureFilterRequesterPacket> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ConfigureFilterRequesterPacket::blockPos,
            ItemStack.OPTIONAL_STREAM_CODEC,
            ConfigureFilterRequesterPacket::filterItemStack,
            ByteBufCodecs.INT,
            ConfigureFilterRequesterPacket::amountToRequest,
            ByteBufCodecs.STRING_UTF8,
            ConfigureFilterRequesterPacket::encodedTargetAddress,
            ByteBufCodecs.BOOL,
            ConfigureFilterRequesterPacket::allowPartialRequests,
            FilterPolicy.ID_STREAM_CODEC,
            ConfigureFilterRequesterPacket::filterPolicy,
            ::ConfigureFilterRequesterPacket
        )

        object ServerPayloadHandler {
            fun handlePacket(packet: ConfigureFilterRequesterPacket, context: IPayloadContext) {
                val level = context.player().level()

                val blockEntity = level.getBlockEntity(packet.blockPos)
                if(blockEntity is FilterRequesterBlockEntity) {
                    blockEntity.playerTryConfigure(
                        context.player(),
                        packet.filterItemStack,
                        packet.amountToRequest,
                        packet.encodedTargetAddress,
                        packet.allowPartialRequests,
                        packet.filterPolicy,
                    )
                }
            }
        }
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }

}