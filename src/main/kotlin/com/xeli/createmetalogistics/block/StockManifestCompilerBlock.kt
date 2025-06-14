package com.xeli.createmetalogistics.block

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.ListCodec
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.content.logistics.packager.PackagerBlock
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

// LogisticallyLinkedBlockItem expects the item's block to implement IBE<whatever>
class StockManifestCompilerBlock(properties: Properties): DirectionalBlock(properties), IBE<StockManifestCompilerBlockEntity>, IWrenchable {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
        )
    }
    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            FACING,
            POWERED
        )
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0).also {
            LogisticsMod.LOGGER.info("Compiler block shape: $it (empty: ${it.isEmpty})")
        }
    }

    val CODEC = simpleCodec(::StockManifestReaderBlock)
    override fun codec(): MapCodec<out DirectionalBlock> = CODEC

    override fun getBlockEntityClass(): Class<StockManifestCompilerBlockEntity> {
        return StockManifestCompilerBlockEntity::class.java
    }
    override fun getBlockEntityType(): BlockEntityType<out StockManifestCompilerBlockEntity> {
        return ModBlockEntities.stockManifestCompilerBlockEntityType.get()
    }

    fun triggerManifest(state: BlockState, level: Level, pos: BlockPos) {
        val blockEntityOptional = level.getBlockEntity(pos, ModBlockEntities.stockManifestCompilerBlockEntityType.get())
        if(blockEntityOptional.isPresent) {
            val be = blockEntityOptional.get()
            be.generateManifest(be.accurateSummary.stacksByCount)
            /*// pretend to serialize the
            LogisticsMod.LOGGER.info("Stock manifest compiler at $pos")
            LogisticsMod.LOGGER.info("Network: ${be.behaviour.freqId}")
            // top 5 items in the inventory
            for(item in be.accurateSummary.stacksByCount) {
                LogisticsMod.LOGGER.info("Item: ${item.stack.displayName.getString()}x${item.count}")
            }*/
        }
    }

    public override fun neighborChanged(
        state: BlockState, level: Level, pos: BlockPos, block: Block, fromPos: BlockPos,
        isMoving: Boolean
    ) {
        val previouslyPowered = state.getValue(PackagerBlock.POWERED)
        if (previouslyPowered == level.hasNeighborSignal(pos)) return
        level.setBlock(pos, state.cycle(PackagerBlock.POWERED), 2)
        if (!previouslyPowered) {
            triggerManifest(state, level, pos)
        }
    }

    companion object {
        private val POWERED = BlockStateProperties.POWERED
    }
}