package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.util.areEqualBigItemStack
import net.minecraft.core.UUIDUtil
import java.util.*

data class ManifestData(
    val list: List<BigItemStack>,
    val sourceSize: Int = 0,
    val originNetworkId: Optional<UUID> = Optional.empty(),
    val originNetworkOwnerId: Optional<UUID> = Optional.empty(),
    val sourceRangeStart: Optional<Int> = Optional.empty(),
    val sourceRangeEnd: Optional<Int> = Optional.empty()
) {
    companion object {
        val CODEC: Codec<ManifestData> = RecordCodecBuilder.create { instance ->
            instance.group(
                BigItemStack.CODEC
                    .listOf()
                    .fieldOf("list")
                    .forGetter(ManifestData::list),
                Codec.INT
                    .fieldOf("total")
                    .forGetter(ManifestData::sourceSize),
                UUIDUtil.STRING_CODEC
                    .optionalFieldOf("originNetworkId")
                    .forGetter(ManifestData::originNetworkId),
                UUIDUtil.STRING_CODEC
                    .optionalFieldOf("originNetworkOwnerId")
                    .forGetter(ManifestData::originNetworkOwnerId),
                Codec.INT
                    .optionalFieldOf("sourceRangeStart")
                    .forGetter(ManifestData::sourceRangeStart),
                Codec.INT
                    .optionalFieldOf("sourceRangeEnd")
                    .forGetter(ManifestData::sourceRangeEnd)
            ).apply(instance, ::ManifestData)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ManifestData

        if (sourceSize != other.sourceSize) return false

        if (!areEqualBigItemStack(list, other.list)) return false

        if (originNetworkId != other.originNetworkId) return false
        if (originNetworkOwnerId != other.originNetworkOwnerId) return false
        if (sourceRangeStart != other.sourceRangeStart) return false
        if (sourceRangeEnd != other.sourceRangeEnd) return false

        return true
    }

    override fun hashCode(): Int {
        var result = sourceSize
        result = 31 * result + list.hashCode()
        result = 31 * result + originNetworkId.hashCode()
        result = 31 * result + originNetworkOwnerId.hashCode()
        result = 31 * result + sourceRangeStart.hashCode()
        result = 31 * result + sourceRangeEnd.hashCode()
        return result
    }
}