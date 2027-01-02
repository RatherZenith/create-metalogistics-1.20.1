package com.xeli.createmetalogistics.component

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.item.ItemStack

/**
 * 1.20.1 has no data component system, so the mod's "components" are stored as sub compounds
 * inside the item stack's NBT tag instead.
 */
class NbtComponentType<T>(
    val name: String,
    private val writer: (T) -> CompoundTag,
    private val reader: (CompoundTag) -> T
) {
    fun write(value: T): CompoundTag = writer(value)
    fun read(tag: CompoundTag): T = reader(tag)
}

object ModDataComponents {
    val MANIFEST: NbtComponentType<ManifestData> =
        NbtComponentType("createmetalogistics:manifest", ManifestData::write, ManifestData::read)

    val TICKET: NbtComponentType<TicketData> =
        NbtComponentType("createmetalogistics:ticket", TicketData::write, TicketData::read)

    val CONNECTED: NbtComponentType<ConnectedData> =
        NbtComponentType("createmetalogistics:connected", ConnectedData::write, ConnectedData::read)
}

fun <T> ItemStack.get(type: NbtComponentType<T>): T? {
    val tag = this.tag ?: return null
    if (!tag.contains(type.name, Tag.TAG_COMPOUND.toInt())) return null
    return type.read(tag.getCompound(type.name))
}

fun <T> ItemStack.set(type: NbtComponentType<T>, value: T?) {
    if (value == null) {
        this.tag?.remove(type.name)
        return
    }
    this.orCreateTag.put(type.name, type.write(value))
}

fun <T> ItemStack.has(type: NbtComponentType<T>): Boolean =
    this.tag?.contains(type.name, Tag.TAG_COMPOUND.toInt()) == true

fun ItemStack.remove(type: NbtComponentType<*>) {
    this.tag?.remove(type.name)
}
