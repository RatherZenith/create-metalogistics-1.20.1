package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.compiler.AcceptancePolicyEditPacket
import com.xeli.createmetalogistics.content.compiler.SecurityPolicyEditPacket
import com.xeli.createmetalogistics.content.filterrequester.ConfigureFilterRequesterPacket
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterEffectPacket
import com.xeli.createmetalogistics.content.ticketcrate.AddressEditPacket
import com.xeli.createmetalogistics.content.ticketcrate.PartialTicketItemEntryEditPacket
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor
import net.minecraftforge.network.simple.SimpleChannel

object ModPackets {
    private const val PROTOCOL_VERSION = "1"

    val CHANNEL: SimpleChannel = NetworkRegistry.ChannelBuilder
        .named(ResourceLocation(LogisticsMod.MODID, "main"))
        .networkProtocolVersion { PROTOCOL_VERSION }
        .clientAcceptedVersions { PROTOCOL_VERSION == it }
        .serverAcceptedVersions { PROTOCOL_VERSION == it }
        .simpleChannel()

    fun register() {
        var index = 0

        CHANNEL.messageBuilder(SecurityPolicyEditPacket::class.java, index++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SecurityPolicyEditPacket::encode)
            .decoder(SecurityPolicyEditPacket::decode)
            .consumerMainThread(SecurityPolicyEditPacket::handle)
            .add()

        CHANNEL.messageBuilder(AcceptancePolicyEditPacket::class.java, index++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(AcceptancePolicyEditPacket::encode)
            .decoder(AcceptancePolicyEditPacket::decode)
            .consumerMainThread(AcceptancePolicyEditPacket::handle)
            .add()

        CHANNEL.messageBuilder(PartialTicketItemEntryEditPacket::class.java, index++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(PartialTicketItemEntryEditPacket::encode)
            .decoder(PartialTicketItemEntryEditPacket::decode)
            .consumerMainThread(PartialTicketItemEntryEditPacket::handle)
            .add()

        CHANNEL.messageBuilder(AddressEditPacket::class.java, index++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(AddressEditPacket::encode)
            .decoder(AddressEditPacket::decode)
            .consumerMainThread(AddressEditPacket::handle)
            .add()

        CHANNEL.messageBuilder(ConfigureFilterRequesterPacket::class.java, index++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(ConfigureFilterRequesterPacket::encode)
            .decoder(ConfigureFilterRequesterPacket::decode)
            .consumerMainThread(ConfigureFilterRequesterPacket::handle)
            .add()

        CHANNEL.messageBuilder(FilterRequesterEffectPacket::class.java, index, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(FilterRequesterEffectPacket::encode)
            .decoder(FilterRequesterEffectPacket::decode)
            .consumerMainThread(FilterRequesterEffectPacket::handle)
            .add()
    }

    fun sendToServer(message: Any) {
        CHANNEL.sendToServer(message)
    }

    fun sendToClientsAround(level: ServerLevel, pos: BlockPos, radius: Double, message: Any) {
        CHANNEL.send(
            PacketDistributor.NEAR.with {
                PacketDistributor.TargetPoint(
                    pos.x + 0.5, pos.y + 0.5, pos.z + 0.5, radius, level.dimension()
                )
            },
            message
        )
    }
}
