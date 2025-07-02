package com.xeli.createmetalogistics.block

import com.mojang.serialization.MapCodec
import com.simibubi.create.AllTags
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.content.logistics.packager.PackagerBlock
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.blockentity.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import kotlin.jvm.optionals.getOrNull

class CompilerExpansionModuleBlock(properties: Properties): DirectionalBlock(properties), EntityBlock, IWrenchable {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, PoweredState.OFF)
        )
    }
    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            FACING,
            POWERED
        )
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    }

    override fun codec(): MapCodec<out DirectionalBlock> = CODEC

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if(state.block != newState.block) {
            level.getBlockEntity(pos, ModBlockEntities.compilerExpansionModuleBlockEntityType.get()).ifPresent {
                it.drops()
                it.onRemove(state, level, pos, newState)
                level.updateNeighbourForOutputSignal(pos, this)
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        level.getBlockEntity(pos, ModBlockEntities.compilerExpansionModuleBlockEntityType.get()).ifPresent {
            it.onPlace(state, level, pos, oldState)
            level.setBlockAndUpdate(
                pos,
                updateStateBasedOnDetectedStates(
                    state,
                    level,
                    it,
                    pos
                )
            )
        }
        super.onPlace(state, level, pos, oldState, movedByPiston)
    }

    fun updateStateBasedOnDetectedStates(
        state: BlockState,
        level: Level,
        blockEntity: BlockEntity?,
        pos: BlockPos): BlockState {
        blockEntity as CompilerExpansionModuleBlockEntity
        if(!blockEntity.inventory.getStackInSlot(0).isEmpty) {
            return state.setValue(POWERED, PoweredState.FULL)
        }
        if(blockEntity.findCompilerBlockEntity() != null) {
            return state.setValue(POWERED, PoweredState.ON)
        } else {
            return state.setValue(POWERED, PoweredState.OFF)
        }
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
            AllTags.AllItemTags.WRENCH.matches(itemInHand) -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        val be = level.getBlockEntity(pos, ModBlockEntities.compilerExpansionModuleBlockEntityType.get()).getOrNull()
        LogisticsMod.LOGGER.info("Compiler expansion module was used; BE: $be")
        if(be != null) {
            if(!level.isClientSide && player is ServerPlayer) {
                val behaviourOfParent = be.behaviourOfParent
                if(behaviourOfParent == null || behaviourOfParent.mayInteractMessage(player)) {
                    val target = be.findCompilerBlockEntity()
                    LogisticsMod.LOGGER.info("Opening menu for compiler expansion module $be at $pos with parent $target")
                    player.openMenu(SimpleMenuProvider(be as CompilerExpansionModuleBlockEntity, be.displayName)) {
                        it.writeBlockPos(pos)
                        it.writeBoolean(target != null)
                        it.writeInt(target?.validExpansionModules()?.indexOf(be) ?: -1)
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

    enum class PoweredState: StringRepresentable {
        FULL {
            override fun getSerializedName() = "full"
        },
        ON {
            override fun getSerializedName() = "on"
        },
        OFF {
            override fun getSerializedName() = "off"
        };
    }

    companion object {
        val POWERED = EnumProperty.create("powered_state", PoweredState::class.java)
        val CODEC: MapCodec<CompilerExpansionModuleBlock> = simpleCodec(::CompilerExpansionModuleBlock)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return CompilerExpansionModuleBlockEntity(pos, state)
    }
}