package com.xeli.createmetalogistics.item.attribute

import com.mojang.serialization.MapCodec
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.item.attribute.NetworkOwnerAttribute.Companion
import io.netty.buffer.ByteBuf
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import java.util.*

@JvmRecord
data class OriginNetworkAttribute(val uuid: UUID): ItemAttribute {
    companion object {
        val CODEC: MapCodec<OriginNetworkAttribute> = UUIDUtil.CODEC
            .xmap(::OriginNetworkAttribute, OriginNetworkAttribute::uuid)
            .fieldOf("value")
        val STREAM_CODEC: StreamCodec<ByteBuf, OriginNetworkAttribute> = UUIDUtil.STREAM_CODEC
            .map(::OriginNetworkAttribute, OriginNetworkAttribute::uuid)
        private fun extractOriginNetwork(stack: ItemStack): UUID? {
            stack.get(ModDataComponents.MANIFEST)?.let {
                if(it.originNetworkId.isPresent) {
                    return it.originNetworkId.get()
                }
            }
            stack.get(ModDataComponents.TICKET)?.let {
                if(it.originNetworkId.isPresent) {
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
    override fun getTranslationKey(): String {
        return "origin_network"
    }
    override fun getTranslationParameters(): Array<Any> {
        return arrayOf(uuid.toString())
    }

    object Type: ItemAttributeType {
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

        override fun codec(): MapCodec<out ItemAttribute> {
            return CODEC
        }
        override fun streamCodec(): StreamCodec<in RegistryFriendlyByteBuf, out ItemAttribute> {
            return STREAM_CODEC
        }

    }
}