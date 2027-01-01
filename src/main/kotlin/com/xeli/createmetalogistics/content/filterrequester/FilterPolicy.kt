package com.xeli.createmetalogistics.content.filterrequester

import com.xeli.createmetalogistics.LogisticsMod
import io.netty.buffer.ByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import java.util.function.IntFunction

enum class FilterPolicy {
    ANY_TYPE,
    ONE_TYPE;

    open fun getDescription(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.filter_requester.${this.name.lowercase()}.description")

    open fun getName(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.filter_requester.${this.name.lowercase()}")

    companion object {
        val BY_ID: IntFunction<FilterPolicy> = ByIdMap.continuous(
            FilterPolicy::ordinal,
            FilterPolicy.entries.toTypedArray(),
            ByIdMap.OutOfBoundsStrategy.ZERO
        )

        val ID_STREAM_CODEC: StreamCodec<ByteBuf, FilterPolicy> = ByteBufCodecs.idMapper(
            BY_ID, FilterPolicy::ordinal
        )
    }
}