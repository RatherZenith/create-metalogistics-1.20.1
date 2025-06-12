package com.xeli.createmetalogistics.item

import com.simibubi.create.content.trains.station.StationBlock
import com.simibubi.create.content.trains.station.StationBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.StationChunkLoaderBlock
import com.xeli.createmetalogistics.blockentity.StationChunkLoaderBlockEntity
import com.xeli.createmetalogistics.component.ConnectedData
import com.xeli.createmetalogistics.component.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

class StationChunkLoaderBlockItem(block: Block, properties: Item.Properties) : BlockItem(block, properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val pos = context.clickedPos
        val level = context.level

        val be = level.getBlockEntity(pos)
        val blockState = level.getBlockState(pos)
        if(blockState.block is StationBlock) {
            context.itemInHand.set(ModDataComponents.CONNECTED, ConnectedData(pos, level.dimension()))
            return InteractionResult.sidedSuccess(level.isClientSide).also {
                context.player?.displayClientMessage(Component.literal("Linked block to this train station"), true)
            }
        }
        if(blockState.block is StationChunkLoaderBlock) {
            if(be is StationChunkLoaderBlockEntity) {
                val inferredOffset = pos.offset(be.targetRelativePos)
                val nextBlockState = level.getBlockState(inferredOffset)
                if(nextBlockState.block is StationBlock) {
                    context.itemInHand.set(ModDataComponents.CONNECTED, ConnectedData(inferredOffset, level.dimension()))
                    return InteractionResult.sidedSuccess(level.isClientSide).also {
                        context.player?.displayClientMessage(Component.literal("Linked block to this block's train station"), true)
                    }
                }
            }
        }
        return super.useOn(context)
    }

    override fun place(context: BlockPlaceContext): InteractionResult {
        val connectedData = context.itemInHand.get(ModDataComponents.CONNECTED)
        val originalItem = context.itemInHand.item

        if(connectedData == null) {
            return super.place(context).also {
                context.player?.displayClientMessage(Component.literal("Block not linked to a train station"), true)
            }
        } else {
            if(connectedData.dimension != context.level.dimension()) {
                context.itemInHand.set<ConnectedData>(ModDataComponents.CONNECTED, null)
                return super.place(context).also {
                    context.player?.displayClientMessage(Component.literal("Block not linked to a train station; wrong dimension"), true)
                }
            }

            // Same dimension, has connected data
            val offset = connectedData.blockPos.subtract(context.clickedPos)
            val (canLink, message) = StationChunkLoaderBlockEntity.isOffsetValid(context.level, context.clickedPos, offset)
            if(!canLink) {
                return super.place(context).also {
                    if(message.isPresent) {
                        context.player?.displayClientMessage(message.get(), true)
                    }
                }
            } else {
                context.itemInHand.set(
                    DataComponents.BLOCK_ENTITY_DATA,
                    StationChunkLoaderBlockEntity.helpSetCustomData(offset, context.level.registryAccess())
                )
                return super.place(context).also {
                    if(context.itemInHand.`is`(originalItem)) {
                        context.itemInHand.set<CustomData>(DataComponents.BLOCK_ENTITY_DATA, null)
                        context.player?.displayClientMessage(Component.literal("Block linked to a train station"), true)
                    }
                }
            }

        }
    }

    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(usedHand)
        if(player.isShiftKeyDown) {
            if(stack.has(ModDataComponents.CONNECTED)) {
                return InteractionResultHolder.sidedSuccess(
                    stack.also {
                        it.set<ConnectedData>(ModDataComponents.CONNECTED, null)
                        player.displayClientMessage(Component.literal("Link cleared"), true)
                    },
                    level.isClientSide
                )
            }
        }
        return InteractionResultHolder.pass(stack)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        if(tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(Component.literal("Can temporarily load chunks in a 3x3 area when connected to a train station (up to ${StationChunkLoaderBlockEntity.maxDistance} blocks away)"))
            tooltipComponents.add(Component.literal("Cannot force tick"))
        }
        val level = context.level()
        val connectedData = stack.get(ModDataComponents.CONNECTED)
        if(connectedData != null) {
            if(level?.dimension() == connectedData.dimension) {
                tooltipComponents.add(Component.literal("Linked to a train station; shift+use to clear").withStyle(ChatFormatting.GRAY))
            } else {
                tooltipComponents.add(Component.literal("Linked to a train station in another dimension; shift+use to clear").withStyle(ChatFormatting.GRAY))
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }
}