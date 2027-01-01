package com.xeli.createmetalogistics.content.ticketcrate

import com.mojang.serialization.MapCodec
import com.simibubi.create.AllTags
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem
import com.simibubi.create.content.logistics.crate.CrateBlock
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.common.Tags
import java.util.*

// LogisticallyLinkedBlockItem expects the item's block to implement IBE<_>
// See also:
//  com.simibubi.create.content.logistics.crate.CrateBlock,
//  com.simibubi.create.content.logistics.crate.BottomlessItemHandler
//  and related

class TicketCrateBlock(properties: Properties) : CrateBlock(properties),
    IBE<TicketCrateBlockEntity> {
    override fun codec(): MapCodec<out DirectionalBlock> = CODEC

    // Block entity stuff
    override fun getBlockEntityClass(): Class<TicketCrateBlockEntity> {
        return TicketCrateBlockEntity::class.java
    }

    override fun getBlockEntityType(): BlockEntityType<out TicketCrateBlockEntity> {
        return ModBlockEntities.ticketCrateBlockEntityType.get()
    }

    private val shape: VoxelShape

    init {
        val cube = Shapes.block()
        val pit = Shapes.box(2.0, 16.0 - 3.0, 2.0, 16.0 - 2.0, 16.0, 16.0 - 2.0)
        shape = Shapes.join(cube, pit, BooleanOp.ONLY_FIRST)
    }

    override fun getVisualShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape {
        return shape
    }

    override fun getShape(
        state: BlockState,
        worldIn: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape {
        return shape
    }

    override fun getCollisionShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape {
        return shape
    }

    override fun getOcclusionShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape {
        return shape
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
            level.getBlockEntity(pos, blockEntityType).ifPresent {
                it.drops()
                level.updateNeighbourForOutputSignal(pos, this)
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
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

        val be = getBlockEntity(level, pos)
        when {
            itemInHand.item is LogisticallyLinkedBlockItem -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            itemInHand.`is`(Tags.Items.TOOLS_WRENCH) -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        if (be != null) {
            if (!level.isClientSide && player is ServerPlayer) {
                if (be.behaviour.mayInteractMessage(player)) {
                    if(itemInHand.item is ClipboardBlockItem) {
                        be.transferTicketToPlayer(itemInHand, player, hand, hitResult)
                        player.swing(hand)
                        return ItemInteractionResult.sidedSuccess(level.isClientSide)
                    }
                    // Open Ticket Crate menu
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
        val CODEC: MapCodec<TicketCrateBlock> = simpleCodec(::TicketCrateBlock)
    }
}