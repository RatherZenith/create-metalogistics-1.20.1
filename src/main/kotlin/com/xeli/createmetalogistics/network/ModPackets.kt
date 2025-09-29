package com.xeli.createmetalogistics.network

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
    }

}