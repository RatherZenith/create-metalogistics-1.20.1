package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.util.areEqualBigItemStack
import net.minecraft.core.UUIDUtil
import java.util.*

data class TicketData(
    val list: List<BigItemStack>,
    val packageAddress: String = "",
    val originNetworkId: Optional<UUID> = Optional.empty(),
    val requestNetworkOwnerId: Optional<UUID> = Optional.empty()
) {
    companion object {
        val CODEC: Codec<TicketData> = RecordCodecBuilder.create { instance ->
            instance.group(
                BigItemStack.CODEC.listOf().fieldOf("list").forGetter(TicketData::list),
                Codec.STRING.fieldOf("packageAddress").forGetter(TicketData::packageAddress),
                UUIDUtil.STRING_CODEC.optionalFieldOf("originNetworkId").forGetter(TicketData::originNetworkId),
                UUIDUtil.STRING_CODEC.optionalFieldOf("requestNetworkOwnerId")
                    .forGetter(TicketData::requestNetworkOwnerId)
            ).apply(instance, ::TicketData)
        }

        fun fromManifestDataWithNetwork(
            data: ManifestData,
            packageAddress: String = "",
            originNetworkId: Optional<UUID> = Optional.empty(),
            requestNetworkOwnerId: Optional<UUID> = Optional.empty()
        ) = TicketData(data.list)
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

