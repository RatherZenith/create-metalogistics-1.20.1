package com.xeli.createmetalogistics.block

import net.minecraft.core.Direction
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.EnumProperty

abstract class DirectionalPeripheralBlock(properties: Properties) : Block(properties) {
    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        return this.defaultBlockState().setValue(FACING, context.nearestLookingDirection.opposite)
    }

    companion object {
        val FACING: EnumProperty<Direction> = EnumProperty.create("facing", Direction::class.java)
    }
}