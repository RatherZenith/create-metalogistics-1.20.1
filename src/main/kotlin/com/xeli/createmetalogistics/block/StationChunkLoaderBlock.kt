package com.xeli.createmetalogistics.block

import com.simibubi.create.content.equipment.wrench.IWrenchable
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour

class StationChunkLoaderBlock(properties: BlockBehaviour.Properties): Block(properties), IWrenchable {

    // TODO: Add a block entity for the chunk loader block
    // and a UI for its block item to be able to target a train station (by relative position)
    // and a mixin for stations to be able to store an entry for chunkloader blocks and their positions
    // (same as post boxes)
}