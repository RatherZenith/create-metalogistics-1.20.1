package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.core.UUIDUtil
import net.minecraft.world.item.ItemStack
import java.util.*

data class TicketData(
    val list: List<BigItemStack>,
    val packageAddress: String = "",
    val originNetworkId: Optional<UUID> = Optional.empty(),
    val requestNetworkOwnerId: Optional<UUID> = Optional.empty()
) {
    companion object {
        val CODEC: Codec<TicketData> = RecordCodecBuilder.create {
            instance ->
            instance.group(
                BigItemStack.CODEC.listOf().fieldOf("list").forGetter(TicketData::list),
                Codec.STRING.fieldOf("packageAddress").forGetter(TicketData::packageAddress),
                UUIDUtil.STRING_CODEC.optionalFieldOf("originNetworkId").forGetter(TicketData::originNetworkId),
                UUIDUtil.STRING_CODEC.optionalFieldOf("requestNetworkOwnerId").forGetter(TicketData::requestNetworkOwnerId)
            ).apply(instance, ::TicketData)
        }
    }

    override fun equals(other: Any?): Boolean {
        if(other !is TicketData) return false
        if(other.packageAddress != this.packageAddress) return false
        if(other.list.size != list.size) return false
        if(other.originNetworkId != originNetworkId) return false
        if(other.requestNetworkOwnerId != requestNetworkOwnerId) return false
        for(i in list.indices) {
            if(!ItemStack.isSameItemSameComponents(list[i].stack, other.list[i].stack)) {
                return false
            }
            if(list[i].count != other.list[i].count) {
                return false
            }
        }
        return true
    }

    override fun hashCode(): Int = list.hashCode()

    // fun copy(newList: List<BigItemStack>) = TicketData(newList, this.packageAddress, this.originNetworkId, this.requestNetworkOwnerId)
}