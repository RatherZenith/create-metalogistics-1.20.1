package com.xeli.createmetalogistics.item.attribute

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.simibubi.create.content.logistics.box.PackageItem
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.component.ModDataComponents
import io.netty.buffer.ByteBuf
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import java.util.*

@JvmRecord
data class ForwardingAddressAttribute(val address: String) : ItemAttribute {
    companion object {
        val CODEC: MapCodec<ForwardingAddressAttribute> = Codec.STRING
            .xmap(::ForwardingAddressAttribute, ForwardingAddressAttribute::address)
            .fieldOf("value")
        val STREAM_CODEC: StreamCodec<ByteBuf, ForwardingAddressAttribute> = ByteBufCodecs.STRING_UTF8
            .map(::ForwardingAddressAttribute, ForwardingAddressAttribute::address)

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

    override fun getTranslationKey(): String {
        return "forwarding_address"
    }

    override fun getTranslationParameters(): Array<Any> {
        return arrayOf(address)
    }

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

        override fun codec(): MapCodec<out ItemAttribute> {
            return CODEC
        }

        override fun streamCodec(): StreamCodec<in RegistryFriendlyByteBuf, out ItemAttribute> {
            return STREAM_CODEC
        }

    }
}