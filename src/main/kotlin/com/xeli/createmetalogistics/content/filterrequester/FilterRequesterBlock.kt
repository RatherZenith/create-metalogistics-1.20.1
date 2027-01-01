package com.xeli.createmetalogistics.content.filterrequester

import com.mojang.serialization.MapCodec
import com.simibubi.create.AllTags
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.SignalGetter
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.BlockHitResult
import net.neoforged.neoforge.common.Tags

class FilterRequesterBlock(properties: Properties) : DirectionalBlock(properties), IBE<FilterRequesterBlockEntity>, IWrenchable {
    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(AXIS, Direction.Axis.X)
                .setValue(POWERED, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            AXIS,
            POWERED
        )
    }

    override fun codec(): MapCodec<out DirectionalBlock> = CODEC

    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType): Boolean {
        return false
    }
    override fun rotate(pState: BlockState, pRotation: Rotation): BlockState {
        return pState.setValue(
            AXIS,
            pRotation.rotate(
                Direction.get(
                    Direction.AxisDirection.POSITIVE,
                    pState.getValue(AXIS)
                )
            ).axis
        )
    }

    // Block entity stuff
    override fun getBlockEntityClass(): Class<FilterRequesterBlockEntity> {
        return FilterRequesterBlockEntity::class.java
    }

    override fun getBlockEntityType(): BlockEntityType<out FilterRequesterBlockEntity> {
        return ModBlockEntities.filterRequesterBlockEntity.get()
    }

    // Block functionality
    override fun getStateForPlacement(pContext: BlockPlaceContext): BlockState? {
        val stateForPlacement = super.getStateForPlacement(pContext) ?: return null
        return stateForPlacement.setValue(
            AXIS,
            pContext.horizontalDirection.axis
        )
            .setValue(
                POWERED,
                pContext.level.hasNeighborSignal(pContext.clickedPos)
            )
    }
    override fun shouldCheckWeakPower(state: BlockState, level: SignalGetter, pos: BlockPos, side: Direction): Boolean {
        return false
    }

    override fun hasAnalogOutputSignal(pState: BlockState): Boolean {
        return true
    }

    override fun getAnalogOutputSignal(pBlockState: BlockState, pLevel: Level, pPos: BlockPos): Int {
        val req: FilterRequesterBlockEntity = getBlockEntity(pLevel, pPos) ?: return 0
        if(req.lastRequestSucceeded) {
            return 15
        } else {
            return 0
        }
    }
    override fun neighborChanged(
        pState: BlockState,
        pLevel: Level,
        pPos: BlockPos,
        pNeighborBlock: Block,
        pNeighborPos: BlockPos,
        pMovedByPiston: Boolean
    ) {
        if (pLevel.isClientSide()) return
        pLevel.setBlockAndUpdate(pPos, pState.setValue(RedstoneRequesterBlock.POWERED, pLevel.hasNeighborSignal(pPos)))
        withBlockEntityDo(
            pLevel, pPos,
            FilterRequesterBlockEntity::onRedstonePowerChanged
        )
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        val itemInHand = player.getItemInHand(hand)

        when {
            itemInHand.item is LogisticallyLinkedBlockItem -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            itemInHand.`is`(Tags.Items.TOOLS_WRENCH) -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        val be = getBlockEntity(level, pos)
        if (be != null) {
            if (!level.isClientSide && player is ServerPlayer) {
                if (be.behaviour.mayInteractMessage(player)) {
                    player.openMenu(SimpleMenuProvider(be, be.displayName)) {
                        it.writeBlockPos(pos)
                    }
                }
                player.swing(hand)
                return ItemInteractionResult.sidedSuccess(level.isClientSide)
            } else {
                player.swing(hand)
                return ItemInteractionResult.sidedSuccess(level.isClientSide)
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
    }

    companion object {
        val POWERED: BooleanProperty = BlockStateProperties.POWERED
        val AXIS: EnumProperty<Direction.Axis> = BlockStateProperties.HORIZONTAL_AXIS

        val CODEC: MapCodec<FilterRequesterBlock> = simpleCodec(::FilterRequesterBlock)
    }
}