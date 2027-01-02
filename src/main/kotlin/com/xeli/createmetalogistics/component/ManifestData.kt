package com.xeli.createmetalogistics.component

import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.util.areEqualBigItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import java.util.*

data class ManifestData(
    val list: List<BigItemStack>,
    val sourceSize: Int = 0,
    val originNetworkId: Optional<UUID> = Optional.empty(),
    val originNetworkOwnerId: Optional<UUID> = Optional.empty(),
    val sourceRangeStart: Optional<Int> = Optional.empty(),
    val sourceRangeEnd: Optional<Int> = Optional.empty()
) {
    fun write(): CompoundTag {
        val tag = CompoundTag()
        tag.put("list", ModNbt.writeBigItemStackList(list))
        tag.putInt("total", sourceSize)
        ModNbt.writeOptionalUUID(tag, "originNetworkId", originNetworkId)
        ModNbt.writeOptionalUUID(tag, "originNetworkOwnerId", originNetworkOwnerId)
        ModNbt.writeOptionalInt(tag, "sourceRangeStart", sourceRangeStart)
        ModNbt.writeOptionalInt(tag, "sourceRangeEnd", sourceRangeEnd)
        return tag
    }

    companion object {
        fun read(tag: CompoundTag): ManifestData = ManifestData(
            ModNbt.readBigItemStackList(tag.getList("list", Tag.TAG_COMPOUND.toInt())),
            tag.getInt("total"),
            ModNbt.readOptionalUUID(tag, "originNetworkId"),
            ModNbt.readOptionalUUID(tag, "originNetworkOwnerId"),
            ModNbt.readOptionalInt(tag, "sourceRangeStart"),
            ModNbt.readOptionalInt(tag, "sourceRangeEnd")
        )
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
