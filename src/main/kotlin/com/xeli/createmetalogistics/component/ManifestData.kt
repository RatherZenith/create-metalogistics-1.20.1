package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.core.UUIDUtil
import net.minecraft.world.item.ItemStack
import java.util.*

data class ManifestData(
    val list: List<BigItemStack>,
    val sourceSize: Int = 0,
    val originNetworkId: Optional<UUID> = Optional.empty()
) {
    companion object {
        val CODEC: Codec<ManifestData> = RecordCodecBuilder.create {
            instance ->
            instance.group(
                BigItemStack.CODEC.listOf().fieldOf("list").forGetter(ManifestData::list),
                Codec.INT.fieldOf("total").forGetter(ManifestData::sourceSize),
                UUIDUtil.STRING_CODEC.optionalFieldOf("originNetworkId").forGetter(ManifestData::originNetworkId)
            ).apply(instance, ::ManifestData)
        }
    }

    override fun equals(other: Any?): Boolean {
        if(other !is ManifestData) return false
        if(other.list.size != list.size) return false
        if(other.sourceSize != sourceSize) return false
        if(other.originNetworkId != originNetworkId) return false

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
}