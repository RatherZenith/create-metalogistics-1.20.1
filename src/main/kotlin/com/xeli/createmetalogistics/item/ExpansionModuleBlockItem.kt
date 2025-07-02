package com.xeli.createmetalogistics.item

import com.simibubi.create.content.trains.station.StationBlock
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.block.StationChunkLoaderBlock
import com.xeli.createmetalogistics.block.StockManifestCompilerBlock
import com.xeli.createmetalogistics.blockentity.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StationChunkLoaderBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.*

class ExpansionModuleBlockItem(block: Block, properties: Properties) : SimpleConnectedBlockItem(block, properties) {
    override fun matchesPrimaryConnectionCriterion(level: Level, pos: BlockPos, blockState: BlockState): Boolean {
        return blockState.block is StockManifestCompilerBlock
    }

    override fun matchesSecondaryConnectionCriterion(
        level: Level,
        pos: BlockPos,
        blockState: BlockState
    ): Pair<Boolean, (Level, BlockPos) -> Vec3i?> {
        return Pair(
            blockState.block is CompilerExpansionModuleBlock
        ) { thisLevel, blockPos ->
            //
            val be = thisLevel.getBlockEntity(blockPos, ModBlockEntities.compilerExpansionModuleBlockEntityType.get())
            if (be.isEmpty) {
                null
            } else {
                be.get().targetRelativePos
            }
        }
    }

    override fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<*>> {
        return CompilerExpansionModuleBlockEntity.isOffsetValid(level, blockPos, offset)
    }

    override fun displayInteractionMessage(player: Player, message: InteractionMessage, context: Any?) {
        infix fun Player.actionBar(key: String) = this.displayClientMessage(Component.translatable(key), true)
        infix fun Player.actionBar(component: Component) = this.displayClientMessage(component, true)
        when(message) {
            InteractionMessage.LINKED -> player actionBar Component.literal("Linked block to this compiler")
            InteractionMessage.LINKED_SECONDARY -> player actionBar Component.literal("Linked block to this block's compiler")
            InteractionMessage.NOT_LINKED -> player actionBar Component.literal("Block not linked")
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

}