package com.xeli.createmetalogistics.component

import com.simibubi.create.content.logistics.BigItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.world.item.ItemStack
import java.util.*

/**
 * NBT helpers replacing the codecs that were used on 1.21.1.
 */
object ModNbt {
    fun writeBigItemStackList(list: List<BigItemStack>): ListTag {
        val listTag = ListTag()
        for (bigItemStack in list) {
            listTag.add(bigItemStack.write())
        }
        return listTag
    }

    fun readBigItemStackList(tag: ListTag): List<BigItemStack> {
        val list = mutableListOf<BigItemStack>()
        for (i in 0 until tag.size) {
            list.add(BigItemStack.read(tag.getCompound(i)))
        }
        return list
    }

    fun writeOptionalUUID(tag: CompoundTag, key: String, value: Optional<UUID>) {
        if (value.isPresent) {
            tag.putUUID(key, value.get())
        }
    }

    fun readOptionalUUID(tag: CompoundTag, key: String): Optional<UUID> =
        if (tag.hasUUID(key)) Optional.of(tag.getUUID(key)) else Optional.empty()

    fun writeOptionalInt(tag: CompoundTag, key: String, value: Optional<Int>) {
        if (value.isPresent) {
            tag.putInt(key, value.get())
        }
    }

    fun readOptionalInt(tag: CompoundTag, key: String): Optional<Int> =
        if (tag.contains(key, Tag.TAG_INT.toInt())) Optional.of(tag.getInt(key)) else Optional.empty()

    fun writeOptionalString(tag: CompoundTag, key: String, value: Optional<String>) {
        if (value.isPresent) {
            tag.putString(key, value.get())
        }
    }

    fun readOptionalString(tag: CompoundTag, key: String): Optional<String> =
        if (tag.contains(key, Tag.TAG_STRING.toInt())) Optional.of(tag.getString(key)) else Optional.empty()

    fun writeItemStack(stack: ItemStack): CompoundTag = stack.save(CompoundTag())

    fun readItemStack(tag: CompoundTag): ItemStack = ItemStack.of(tag)
}
