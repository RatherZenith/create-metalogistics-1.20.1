package com.xeli.createmetalogistics.item.attribute

import com.simibubi.create.content.logistics.box.PackageItem
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

class ForwardingAddressAttribute(var address: String) : ItemAttribute {
    companion object {
        private fun extractForwardingAddress(stack: ItemStack): String? {
            stack.get(ModDataComponents.TICKET)?.let {
                return it.packageAddress
            }
            return null
        }
    }

    override fun appliesTo(stack: ItemStack, world: Level): Boolean {
        val targetAddress = extractForwardingAddress(stack) ?: return false
        return PackageItem.matchAddress(targetAddress, address)
        // return extractForwardingAddress(stack) == address
    }

    override fun getType(): ItemAttributeType {
        return Type
    }

    override fun save(nbt: CompoundTag) {
        nbt.putString("value", address)
    }

    override fun load(nbt: CompoundTag) {
        address = nbt.getString("value")
    }

    override fun getTranslationKey(): String {
        return "forwarding_address"
    }

    override fun getTranslationParameters(): Array<Any> {
        return arrayOf(address)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ForwardingAddressAttribute
        return address == other.address
    }

    override fun hashCode(): Int = address.hashCode()

    override fun toString(): String = "ForwardingAddressAttribute($address)"

    object Type : ItemAttributeType {
        override fun createAttribute(): ItemAttribute {
            return ForwardingAddressAttribute("")
        }

        override fun getAllAttributes(stack: ItemStack, level: Level): List<ItemAttribute> {
            val list: MutableList<ItemAttribute> = ArrayList()

            val networkId = extractForwardingAddress(stack)
            if (networkId != null) {
                list.add(ForwardingAddressAttribute(networkId))
            }

            return list
        }
    }
}
