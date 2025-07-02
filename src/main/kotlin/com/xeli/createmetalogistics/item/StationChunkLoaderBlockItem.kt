package com.xeli.createmetalogistics.item

import com.simibubi.create.content.trains.station.StationBlock
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.StationChunkLoaderBlock
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StationChunkLoaderBlockEntity
import com.xeli.createmetalogistics.component.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.*

class StationChunkLoaderBlockItem(block: Block, properties: Properties) : SimpleConnectedBlockItem(block, properties) {
    override fun matchesPrimaryConnectionCriterion(level: Level, pos: BlockPos, blockState: BlockState): Boolean {
        return blockState.block is StationBlock
    }

    override fun matchesSecondaryConnectionCriterion(
        level: Level,
        pos: BlockPos,
        blockState: BlockState
    ): Pair<Boolean, (Level, BlockPos) -> Vec3i?> {
        return Pair(
            blockState.block is StationChunkLoaderBlock
        ) { thisLevel, blockPos ->
            val be = thisLevel.getBlockEntity(blockPos, ModBlockEntities.stationChunkLoaderBlockEntityType.get())
            if (be.isEmpty) {
                null
            } else {
                be.get().targetRelativePos
            }
        }
    }

    override fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<*>> {
        return StationChunkLoaderBlockEntity.isOffsetValid(level, blockPos, offset)
        /*
        Component.translatable(
                        "message.createmetalogistics.station_chunk_loader.not_placed",
                        maxDistance,
                        thisDistance
                    )
         */
    }

    override fun displayInteractionMessage(player: Player, message: InteractionMessage, context: Any?) {
        infix fun Player.actionBar(key: String) = this.displayClientMessage(Component.translatable(key), true)
        infix fun Player.actionBar(component: Component) = this.displayClientMessage(component, true)
        when(message) {
            InteractionMessage.LINKED -> player actionBar "message.createmetalogistics.place_station_chunk_loader1"
            InteractionMessage.LINKED_SECONDARY -> player actionBar "message.createmetalogistics.place_station_chunk_loader2"
            InteractionMessage.NOT_LINKED -> player actionBar "message.createmetalogistics.place_station_chunk_loader3"
            InteractionMessage.PLACE_LINK_SUCCESS -> player actionBar "message.createmetalogistics.place_station_chunk_loader6"
            InteractionMessage.PLACE_LINK_FAILED -> player actionBar "message.createmetalogistics.place_station_chunk_loader4"
            InteractionMessage.PLACE_LINK_FAILED_WRONG_DIMENSION -> player actionBar "message.createmetalogistics.place_station_chunk_loader5"
            InteractionMessage.PLACE_LINK_FAILED_INVALID_OFFSET -> {
                if(context is Pair<*, *>) {
                    if(context.first is Int && context.second is Int) {
                        player actionBar Component.translatable(
                            "message.createmetalogistics.station_chunk_loader.connected_info",
                            context.first,
                            context.second
                        )
                    } else {
                        LogisticsMod.LOGGER.warn("Invalid context (pair) for displayInteractionMessage: $context")
                    }
                } else {
                    LogisticsMod.LOGGER.warn("Invalid context for displayInteractionMessage: $context")
                }
            }
        }
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        if(tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(Component.translatable("block.createmetalogistics.station_chunk_loader.tooltip1", StationChunkLoaderBlockEntity.maxDistance))
            tooltipComponents.add(Component.translatable("block.createmetalogistics.station_chunk_loader.tooltip2"))
        }
        val level = context.level()
        val displayMessage = getTooltipState(stack, context)
        when(displayMessage) {
            TooltipMessage.LINKED -> {
                tooltipComponents.add(Component.translatable("block.createmetalogistics.station_chunk_loader.tooltip3").withStyle(
                    ChatFormatting.GRAY))
            }
            TooltipMessage.LINKED_OTHER_DIMENSION -> {
                tooltipComponents.add(Component.translatable("block.createmetalogistics.station_chunk_loader.tooltip4").withStyle(
                    ChatFormatting.GRAY))
            }
            null -> {
                // do nothing
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }
}