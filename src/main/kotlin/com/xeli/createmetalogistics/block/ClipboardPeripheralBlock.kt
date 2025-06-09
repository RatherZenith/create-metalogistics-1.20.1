package com.xeli.createmetalogistics.block

import net.minecraft.core.Direction

class ClipboardPeripheralBlock(properties: Properties): DirectionalPeripheralBlock(properties) {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
        )
    }
}