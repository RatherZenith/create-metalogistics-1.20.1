package com.xeli.createmetalogistics.component

import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.util.areEqualBigItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import java.util.*

data class TicketData(
    val list: List<BigItemStack>,
    val packageAddress: String = "",
    val originNetworkId: Optional<UUID> = Optional.empty(),
    val requestNetworkOwnerId: Optional<UUID> = Optional.empty()
) {
    fun write(): CompoundTag {
        val tag = CompoundTag()
        tag.put("list", ModNbt.writeBigItemStackList(list))
        tag.putString("packageAddress", packageAddress)
        ModNbt.writeOptionalUUID(tag, "originNetworkId", originNetworkId)
        ModNbt.writeOptionalUUID(tag, "requestNetworkOwnerId", requestNetworkOwnerId)
        return tag
    }

    companion object {
        fun read(tag: CompoundTag): TicketData = TicketData(
            ModNbt.readBigItemStackList(tag.getList("list", Tag.TAG_COMPOUND.toInt())),
            tag.getString("packageAddress"),
            ModNbt.readOptionalUUID(tag, "originNetworkId"),
            ModNbt.readOptionalUUID(tag, "requestNetworkOwnerId")
        )

        fun writeList(list: List<TicketData>): ListTag {
            val listTag = ListTag()
            for (data in list) {
                listTag.add(data.write())
            }
            return listTag
        }

        fun readList(tag: ListTag): List<TicketData> {
            val list = mutableListOf<TicketData>()
            for (i in 0 until tag.size) {
                list.add(read(tag.getCompound(i)))
            }
            return list
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TicketData

        if (!areEqualBigItemStack(list, other.list)) return false

        if (packageAddress != other.packageAddress) return false
        if (originNetworkId != other.originNetworkId) return false
        if (requestNetworkOwnerId != other.requestNetworkOwnerId) return false

        return true
    }

    override fun hashCode(): Int {
        var result = list.hashCode()
        result = 31 * result + packageAddress.hashCode()
        result = 31 * result + originNetworkId.hashCode()
        result = 31 * result + requestNetworkOwnerId.hashCode()
        return result
    }
}
