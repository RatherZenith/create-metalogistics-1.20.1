package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.world.item.ItemStack

class ManifestData(val list: List<BigItemStack>, val total: Int = 0) {
    companion object {
        val CODEC = RecordCodecBuilder.create {
            instance ->
            instance.group(
                BigItemStack.CODEC.listOf().fieldOf("list").forGetter(ManifestData::list),
                Codec.INT.fieldOf("total").forGetter(ManifestData::total)
            ).apply(instance, ::ManifestData)
        }
    }

    override fun equals(other: Any?): Boolean {
        if(other !is ManifestData) return false
        if(other.list.size != list.size) return false
        if(other.total != total) return false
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