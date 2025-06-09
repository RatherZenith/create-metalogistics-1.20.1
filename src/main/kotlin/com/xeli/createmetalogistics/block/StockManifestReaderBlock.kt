package com.xeli.createmetalogistics.block

import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.blockentity.StockManifestReaderBlockEntity
import net.minecraft.core.Direction
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition

class StockManifestReaderBlock(properties: Properties): DirectionalPeripheralBlock(properties), IBE<StockManifestReaderBlockEntity>, IWrenchable {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
        )
    }
    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            FACING
        )
    }
    override fun getBlockEntityClass(): Class<StockManifestReaderBlockEntity> {
        return StockManifestReaderBlockEntity::class.java
    }
    override fun getBlockEntityType(): BlockEntityType<out StockManifestReaderBlockEntity> {
        return ModBlockEntities.stockManifestReaderBlockEntityType.get()
    }
}