package com.xeli.createmetalogistics.item.attribute

import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import java.util.*

class OriginNetworkAttribute(var uuid: UUID) : ItemAttribute {
    companion object {
        private fun extractOriginNetwork(stack: ItemStack): UUID? {
            stack.get(ModDataComponents.MANIFEST)?.let {
                if (it.originNetworkId.isPresent) {
                    return it.originNetworkId.get()
                }
            }
            stack.get(ModDataComponents.TICKET)?.let {
                if (it.originNetworkId.isPresent) {
                    return it.originNetworkId.get()
                }
            }
            return null
        }
    }

    override fun appliesTo(stack: ItemStack, world: Level): Boolean {
        return extractOriginNetwork(stack) == uuid
    }

    override fun getType(): ItemAttributeType {
        return Type
    }

    override fun save(nbt: CompoundTag) {
        nbt.putUUID("value", uuid)
    }

    override fun load(nbt: CompoundTag) {
        uuid = if (nbt.hasUUID("value")) nbt.getUUID("value") else UUID(0L, 0L)
    }

    override fun getTranslationKey(): String {
        return "origin_network"
    }

    override fun getTranslationParameters(): Array<Any> {
        return arrayOf(uuid.toString())
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OriginNetworkAttribute
        return uuid == other.uuid
    }

    override fun hashCode(): Int = uuid.hashCode()

    override fun toString(): String = "OriginNetworkAttribute($uuid)"

    object Type : ItemAttributeType {
        override fun createAttribute(): ItemAttribute {
            return OriginNetworkAttribute(UUID(0L, 0L))
        }

        override fun getAllAttributes(stack: ItemStack, level: Level): List<ItemAttribute> {
            val list: MutableList<ItemAttribute> = ArrayList()

            val networkId = extractOriginNetwork(stack)
            if (networkId != null) {
                list.add(OriginNetworkAttribute(networkId))
            }

            return list
        }
    }
}
