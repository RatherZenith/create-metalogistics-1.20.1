package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.component.ConnectedData
import com.xeli.createmetalogistics.component.IConnectedData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.Vec3i
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import java.util.*

abstract class SimpleConnectedBlockItem<MessageCtx>(block: Block, properties: Properties) : BlockItem(block, properties) {
    abstract fun matchesPrimaryConnectionCriterion(level: Level, pos: BlockPos, blockState: BlockState): Boolean
    abstract fun matchesSecondaryConnectionCriterion(
        level: Level,
        pos: BlockPos,
        blockState: BlockState
    ): ConnectionValidCriterion

    abstract class ConnectionValidCriterion(val canConnect: Boolean) {
        abstract fun getRelativePos(level: Level, pos: BlockPos): Vec3i?
    }

    protected inline fun<BE : BlockEntity> connectIndirect(
        blockEntityType: BlockEntityType<BE>,
        level: Level,
        pos: BlockPos,
        blockState: BlockState,
        crossinline relativePos: BE.() -> Vec3i
    ) = object: ConnectionValidCriterion(blockState.block in blockEntityType.validBlocks) {
        override fun getRelativePos(level: Level, pos: BlockPos): Vec3i? {
            val be = level.getBlockEntity(pos, blockEntityType)
            if(be.isEmpty) {
                return null
            } else {
                return be.get().relativePos()
            }
        }
    }

    // isOffsetValid
    /*
    returns Pair<
        Boolean (whether or not the given offset is valid i.e. return false if too far away)
        Optional<MessageCtx>
    >
    if a message should be sent for an invalid offset (i.e. tell the person who's placing the block that it's too far away)
    then return non-empty optional;
    if a message should not be sent, then return an empty optional
     */
    abstract fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<MessageCtx>>

    open fun createCustomData(itemStack: ItemStack, offset: Vec3i, registries: Provider): CustomData {
        val tag = CompoundTag()
        registries.nbtCtx {
            tag.store("TargetPos", Vec3i.CODEC, offset)
        }
        return CustomData.of(tag)
    }

    open fun clearCustomData(itemStack: ItemStack, registries: Provider) {
        itemStack.set<CustomData>(DataComponents.BLOCK_ENTITY_DATA, null)
    }

    enum class InteractionMessage {
        LINKED, // when connected - by right clicking a "primary" block

        // i.e. one that matches the primary connection criterion
        LINKED_SECONDARY, // when connected indirectly - by right clicking a "secondary" block
        NOT_LINKED, // when e.g. right clicking on a block that could be indirectly connected, but doesn't have a valid connection
        PLACE_LINK_SUCCESS, // when placed down
        PLACE_LINK_FAILED, // when placed down but not linked first
        PLACE_LINK_FAILED_WRONG_DIMENSION, // when placed down and attempted to link to another dimension
        PLACE_LINK_FAILED_INVALID_OFFSET, // when isOffsetValid fails
    }

    enum class TooltipMessage {
        LINKED,
        LINKED_OTHER_DIMENSION
    }

    abstract fun displayInteractionMessage(player: Player, message: InteractionMessage, context: MessageCtx? = null)

    protected infix fun Player?.send(message: InteractionMessage) {
        if (this != null) {
            displayInteractionMessage(this, message)
        }
    }

    // stack: assume it is a stack of this item and is valid to write data to
    // the default data to write is the ConnectedData component
    open fun linkItem(stack: ItemStack, level: Level, pos: BlockPos, dimension: ResourceKey<Level>) {
        stack.set(ModDataComponents.CONNECTED, ConnectedData(pos, dimension))
    }

    open fun unlinkItem(stack: ItemStack) {
        stack.set<ConnectedData>(ModDataComponents.CONNECTED, null)
    }

    open fun getItemLink(stack: ItemStack): IConnectedData? {
        return stack.get(ModDataComponents.CONNECTED)
    }

    open fun getTooltipState(stack: ItemStack, context: TooltipContext): TooltipMessage? {
        val level = context.level()
        val connectedData = stack.get(ModDataComponents.CONNECTED)
        if (connectedData != null) {
            if (level?.dimension() == connectedData.dimension) {
                return TooltipMessage.LINKED
            } else {
                return TooltipMessage.LINKED_OTHER_DIMENSION
            }
        }
        return null
    }


    override fun useOn(context: UseOnContext): InteractionResult {
        val pos = context.clickedPos
        val level = context.level

        val blockState = level.getBlockState(pos)
        if (matchesPrimaryConnectionCriterion(level, pos, blockState)) {
            linkItem(context.itemInHand, level, pos, level.dimension())
            return InteractionResult.sidedSuccess(level.isClientSide).also {
                context.player send InteractionMessage.LINKED
                // context.player?.displayClientMessage(Component.translatable("message.createmetalogistics.place_station_chunk_loader1"), true)
            }
        }

        with(matchesSecondaryConnectionCriterion(level, pos, blockState)) {
            if(canConnect) {
                val targetRelativePos = getRelativePos(level, pos)
                var linkedSuccess = false
                if(targetRelativePos != null) {
                    val inferredOffset = pos.offset(targetRelativePos)
                    val nextBlockState = level.getBlockState(inferredOffset)
                    if (matchesPrimaryConnectionCriterion(level, inferredOffset, nextBlockState)) {
                        linkItem(context.itemInHand, level, inferredOffset, level.dimension())
                        linkedSuccess = true
                    }
                }
                if (linkedSuccess) {
                    context.player send InteractionMessage.LINKED_SECONDARY
                    // context.player?.displayClientMessage(Component.translatable("message.createmetalogistics.place_station_chunk_loader2"), true)
                } else {
                    if (!level.isClientSide) {
                        context.player send InteractionMessage.NOT_LINKED
                        // context.player?.displayClientMessage(Component.translatable("message.createmetalogistics.station_chunk_loader.not_linked"), true)
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide)
            }

        }
        return super.useOn(context)
    }

    override fun place(context: BlockPlaceContext): InteractionResult {
        val connectedData = getItemLink(context.itemInHand) // context.itemInHand.get(ModDataComponents.CONNECTED)
        val originalItem = context.itemInHand.item

        if (connectedData != null) {
            if (connectedData.dimension != context.level.dimension()) {
                unlinkItem(context.itemInHand)
                return super.place(context).also {
                    context.player send InteractionMessage.PLACE_LINK_FAILED_WRONG_DIMENSION
                }
            }

            // Same dimension, has connected data
            val offset = connectedData.blockPos.subtract(context.clickedPos)
            val (canLink, message) = isOffsetValid(context.level, context.clickedPos, offset)
            if (!canLink) {
                return super.place(context).also {
                    val player = context.player
                    if (message.isPresent && player != null) {
                        displayInteractionMessage(
                            player,
                            InteractionMessage.PLACE_LINK_FAILED_INVALID_OFFSET,
                            message.get()
                        )
                    }
                }
            } else {
                context.itemInHand.set(
                    DataComponents.BLOCK_ENTITY_DATA,
                    createCustomData(context.itemInHand, offset, context.level.registryAccess())
                )
                return super.place(context).also {
                    if (context.itemInHand.`is`(originalItem)) {
                        clearCustomData(context.itemInHand, context.level.registryAccess())
                        // context.itemInHand.set<CustomData>(DataComponents.BLOCK_ENTITY_DATA, null)
                        context.player send InteractionMessage.PLACE_LINK_SUCCESS
                        // context.player?.displayClientMessage(Component.translatable("message.createmetalogistics.station_chunk_loader.place_link_success"), true)
                    }
                }
            }
        }

        return super.place(context).also {
            context.player send InteractionMessage.PLACE_LINK_FAILED
            // context.player?.displayClientMessage(Component.translatable("message.createmetalogistics.station_chunk_loader.place_link_failed"), true)
        }
    }

    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(usedHand)
        if (player.isShiftKeyDown) {
            if (stack.has(ModDataComponents.CONNECTED)) {
                return InteractionResultHolder.sidedSuccess(
                    stack.also {
                        it.set<ConnectedData>(ModDataComponents.CONNECTED, null)
                        player.displayClientMessage(
                            Component.translatable("message.createmetalogistics.block.clear"),
                            true
                        )
                    },
                    level.isClientSide
                )
            }
        }
        return InteractionResultHolder.pass(stack)
    }
}
