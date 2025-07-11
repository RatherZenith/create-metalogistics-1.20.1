package com.xeli.createmetalogistics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level

data class ConnectedData(
    override val blockPos: BlockPos,
    override val dimension: ResourceKey<Level>
): IConnectedData {
    companion object {
        val CODEC: Codec<ConnectedData> = RecordCodecBuilder.create {
            instance ->
            instance.group(
                BlockPos.CODEC.fieldOf("blockPos").forGetter(ConnectedData::blockPos),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(ConnectedData::dimension)
            ).apply(instance, ::ConnectedData)
        }
    }
}