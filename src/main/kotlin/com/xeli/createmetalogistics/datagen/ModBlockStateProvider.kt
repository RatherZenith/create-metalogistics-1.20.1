package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.Direction
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper

class ModBlockStateProvider(output: PackOutput, fileHelper: ExistingFileHelper) : BlockStateProvider(output, LogisticsMod.MODID, fileHelper) {
    private fun blockResourceLocation(name: String) = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, name)

    fun Direction.Rotation(): Int = when (this) {
        Direction.DOWN -> throw IllegalArgumentException()
        Direction.UP -> throw IllegalArgumentException()
        Direction.NORTH -> 0
        Direction.EAST -> 90
        Direction.SOUTH -> 180
        Direction.WEST -> 270
    }

    override fun registerStatesAndModels() {

    }
}