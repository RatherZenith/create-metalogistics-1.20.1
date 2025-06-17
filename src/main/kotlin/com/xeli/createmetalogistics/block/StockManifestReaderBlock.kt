package com.xeli.createmetalogistics.block

import com.mojang.serialization.MapCodec
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestReaderBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class StockManifestReaderBlock(properties: Properties): DirectionalBlock(properties), IBE<StockManifestReaderBlockEntity>, IWrenchable {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
        )
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    }

    val CODEC: MapCodec<StockManifestReaderBlock> = simpleCodec(::StockManifestReaderBlock)
    override fun codec(): MapCodec<out DirectionalBlock> = CODEC

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if(state.block != newState.block) {
            level.getBlockEntity(pos, ModBlockEntities.stockManifestReaderBlockEntityType.get()).ifPresent {
                it.drops()
                level.updateNeighbourForOutputSignal(pos, this)
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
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