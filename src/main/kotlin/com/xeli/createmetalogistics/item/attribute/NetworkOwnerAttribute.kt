package com.xeli.createmetalogistics.item.attribute

import com.mojang.serialization.MapCodec
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.item.attribute.OriginNetworkAttribute.Type
import io.netty.buffer.ByteBuf
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import java.util.*

@JvmRecord
data class NetworkOwnerAttribute(val uuid: UUID): ItemAttribute {
    companion object {
        val CODEC: MapCodec<NetworkOwnerAttribute> = UUIDUtil.CODEC
            .xmap(::NetworkOwnerAttribute, NetworkOwnerAttribute::uuid)
            .fieldOf("value")
        val STREAM_CODEC: StreamCodec<ByteBuf, NetworkOwnerAttribute> = UUIDUtil.STREAM_CODEC
            .map(::NetworkOwnerAttribute, NetworkOwnerAttribute::uuid)
        private fun extractOwnerId(stack: ItemStack): UUID? {
            stack.get(ModDataComponents.MANIFEST)?.let {
                if(it.originNetworkOwnerId.isPresent) {
                    return it.originNetworkOwnerId.get()
                }
            }
            stack.get(ModDataComponents.TICKET)?.let {
                if(it.requestNetworkOwnerId.isPresent) {
                    return it.requestNetworkOwnerId.get()
                }
            }
            return null
        }
    }

    override fun appliesTo(stack: ItemStack, world: Level): Boolean {
        return extractOwnerId(stack) == uuid
    }
    override fun getType(): ItemAttributeType {
        return Type
    }
    override fun getTranslationKey(): String {
        return "network_owner"
    }
    override fun getTranslationParameters(): Array<Any> {
        return arrayOf(uuid.toString())
    }

    object Type: ItemAttributeType {
        override fun createAttribute(): ItemAttribute {
            return NetworkOwnerAttribute(UUID(0L, 0L))
        }

        override fun getAllAttributes(stack: ItemStack, level: Level): List<ItemAttribute> {
            val list: MutableList<ItemAttribute> = ArrayList()

            val ownerId = extractOwnerId(stack)
            if (ownerId != null) {
                list.add(NetworkOwnerAttribute(ownerId))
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