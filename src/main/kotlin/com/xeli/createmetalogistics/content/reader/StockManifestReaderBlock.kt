package com.xeli.createmetalogistics.content.reader

import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import com.simibubi.create.AllTags
import net.minecraftforge.network.NetworkHooks

class StockManifestReaderBlock(properties: Properties) : DirectionalBlock(properties),
    IBE<StockManifestReaderBlockEntity>, IWrenchable {
    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            FACING
        )
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    }

    override fun getOcclusionShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape {
        val shape = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
        return shape
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        return defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)
    }

    // Block entity stuff
    override fun getBlockEntityClass(): Class<StockManifestReaderBlockEntity> {
        return StockManifestReaderBlockEntity::class.java
    }

    override fun getBlockEntityType(): BlockEntityType<out StockManifestReaderBlockEntity> {
        return ModBlockEntities.stockManifestReaderBlockEntityType.get()
    }

    // Block behavior
    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if (state.block != newState.block) {
            level.getBlockEntity(pos, ModBlockEntities.stockManifestReaderBlockEntityType.get()).ifPresent {
                it.drops()
                level.updateNeighbourForOutputSignal(pos, this)
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun use(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): InteractionResult {
        val itemInHand = player.getItemInHand(hand)

        when {
            itemInHand.item is LogisticallyLinkedBlockItem -> return InteractionResult.PASS
            AllTags.AllItemTags.WRENCH.matches(itemInHand) -> return InteractionResult.PASS
        }

        val be = getBlockEntity(level, pos)
        if (be != null) {
            if (!level.isClientSide && player is ServerPlayer) {
                if (be.behaviour.mayInteractMessage(player)) {
                    NetworkHooks.openScreen(player, SimpleMenuProvider(be, be.displayName)) {
                        it.writeBlockPos(pos)
                    }
                }
                player.swing(hand)
                return InteractionResult.sidedSuccess(level.isClientSide)
            } else {
                player.swing(hand)
                return InteractionResult.sidedSuccess(level.isClientSide)
            }
        }
        return super.use(state, level, pos, player, hand, hitResult)
    }
}
