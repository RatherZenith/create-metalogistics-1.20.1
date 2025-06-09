package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Tick

class TicketData(val list: List<BigItemStack>, val packageAddress: String = "") {
    companion object {
        val CODEC = RecordCodecBuilder.create {
            instance ->
            instance.group(
                BigItemStack.CODEC.listOf().fieldOf("list").forGetter(TicketData::list),
                Codec.STRING.fieldOf("packageAddress").forGetter(TicketData::packageAddress)
            ).apply(instance, ::TicketData)
        }
    }

    override fun equals(other: Any?): Boolean {
        if(other !is TicketData) return false
        if(other.packageAddress != this.packageAddress) return false
        if(other.list.size != list.size) return false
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