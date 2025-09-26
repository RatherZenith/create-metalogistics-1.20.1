package com.xeli.createmetalogistics.content.compiler

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.util.ownerOptional
import io.netty.buffer.ByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import java.util.function.IntFunction
import kotlin.jvm.optionals.getOrNull

enum class SecurityPolicy(val requiresOwner: Boolean = false, val requiresOrigin: Boolean = false) {
    // For security, players can set 1 of 4 modes;
    // SAME_OWNER means that if the compiler is on a locked network, the ticket must come from a network that's locked
    // and has the same owner
    // SAME_ORIGIN means that the ticket must come from a manifest created by a compiler from this network
    // (i.e. it can't be spoofed by a ticket made by somebody else, and it can't be substituted)

    ANY(),
    SAME_OWNER(requiresOwner = true),
    SAME_ORIGIN(requiresOrigin = true),
    SAME_OWNER_SAME_ORIGIN(requiresOwner = true, requiresOrigin = true);

    fun canTicketMakeRequest(compiler: StockManifestCompilerBlockEntity, ticketData: TicketData): Boolean {
        if (requiresOwner) {
            val owner = compiler.behaviour.ownerOptional
            if (owner.isPresent && owner != ticketData.requestNetworkOwnerId) {
                return false
            }
        }
        if (requiresOrigin) {
            val originFrequencyId = compiler.behaviour.freqId
            if (originFrequencyId != ticketData.originNetworkId.getOrNull()) {
                return false
            }
        }
        return true
    }

    open fun getDescription(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}.description")

    open fun getName(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.stock_manifest_compiler.${this.name.lowercase()}")

    companion object {
        val default = SAME_ORIGIN
        val BY_ID: IntFunction<SecurityPolicy> = ByIdMap.continuous(
            SecurityPolicy::ordinal,
            entries.toTypedArray(),
            ByIdMap.OutOfBoundsStrategy.ZERO
        )

        val ID_STREAM_CODEC: StreamCodec<ByteBuf, SecurityPolicy> = ByteBufCodecs.idMapper(
            BY_ID, SecurityPolicy::ordinal
        )
    }
}