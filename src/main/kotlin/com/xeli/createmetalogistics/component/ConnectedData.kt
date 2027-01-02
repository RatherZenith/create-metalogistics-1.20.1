package com.xeli.createmetalogistics.component

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level

data class ConnectedData(
    override val blockPos: BlockPos,
    override val dimension: ResourceKey<Level>
) : IConnectedData {
    fun write(): CompoundTag {
        val tag = CompoundTag()
        tag.put("blockPos", NbtUtils.writeBlockPos(blockPos))
        tag.putString("dimension", dimension.location().toString())
        return tag
    }

    companion object {
        fun read(tag: CompoundTag): ConnectedData = ConnectedData(
            NbtUtils.readBlockPos(tag.getCompound("blockPos")),
            ResourceKey.create(Registries.DIMENSION, ResourceLocation(tag.getString("dimension")))
        )
    }
}
