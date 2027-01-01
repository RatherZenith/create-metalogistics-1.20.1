package com.xeli.createmetalogistics.network

import com.xeli.createmetalogistics.content.compiler.AcceptancePolicyEditPacket
import com.xeli.createmetalogistics.content.compiler.SecurityPolicyEditPacket
import com.xeli.createmetalogistics.content.filterrequester.ConfigureFilterRequesterPacket
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterEffectPacket
import com.xeli.createmetalogistics.content.ticketcrate.AddressEditPacket
import com.xeli.createmetalogistics.content.ticketcrate.PartialTicketItemEntryEditPacket
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object ModPackets {
    fun register(event: RegisterPayloadHandlersEvent) {
        val registrar = event.registrar("1")
        registrar.playToServer(
            SecurityPolicyEditPacket.TYPE,
            SecurityPolicyEditPacket.STREAM_CODEC,
            SecurityPolicyEditPacket.Companion.ServerPayloadHandler::handlePacket
        )
        registrar.playToServer(
            AcceptancePolicyEditPacket.TYPE,
            AcceptancePolicyEditPacket.STREAM_CODEC,
            AcceptancePolicyEditPacket.Companion.ServerPayloadHandler::handlePacket
        )
        registrar.playToServer(
            PartialTicketItemEntryEditPacket.TYPE,
            PartialTicketItemEntryEditPacket.STREAM_CODEC,
            PartialTicketItemEntryEditPacket.Companion.ServerPayloadHandler::handlePacket
        )
        registrar.playToServer(
            AddressEditPacket.TYPE,
            AddressEditPacket.STREAM_CODEC,
            AddressEditPacket.Companion.ServerPayloadHandler::handlePacket
        )
        registrar.playToServer(
            ConfigureFilterRequesterPacket.TYPE,
            ConfigureFilterRequesterPacket.STREAM_CODEC,
            ConfigureFilterRequesterPacket.Companion.ServerPayloadHandler::handlePacket
        )
        registrar.playToClient(
            FilterRequesterEffectPacket.TYPE,
            FilterRequesterEffectPacket.STREAM_CODEC,
            FilterRequesterEffectPacket.Companion.ClientPayloadHandler::handlePacket
        )
    }

}