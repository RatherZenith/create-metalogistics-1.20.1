package com.xeli.createmetalogistics.component

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level

interface IConnectedData {
    val blockPos: BlockPos
    val dimension: ResourceKey<Level>
}