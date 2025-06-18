package com.xeli.createmetalogistics.block

import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StationChunkLoaderBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult


class StationChunkLoaderBlock(properties: Properties): Block(properties), IWrenchable, EntityBlock {
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return StationChunkLoaderBlockEntity(pos, state)
    }

    // TODO: Add a UI for the station chunk loader block item to be able to target a train station (by relative position)

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        val be = level.getBlockEntity(pos)
        if(be is StationChunkLoaderBlockEntity) {
            be.onRemove(state, level, pos, newState)
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        val be = level.getBlockEntity(pos)
        if(player != null) {
            val itemInHand = player.mainHandItem
            if(!itemInHand.isEmpty) {
                return InteractionResult.PASS
            }
        }
        if(be is StationChunkLoaderBlockEntity) {
            val target = be.target
            if(level.isClientSide) {
                player.swing(player.usedItemHand)
                return InteractionResult.sidedSuccess(level.isClientSide)
            }
            if(target != null && target.station != null) {
                val stationName = target.station!!.name
                val stationLoaders = (target.station as? GlobalStationHasChunkloaders)?.connectedLoaders?.size ?: 0
                player.displayClientMessage(Component.translatable("message.createmetalogistics.station_chunk_loader.connected_info", stationName, stationLoaders), true)
            } else {
                player.displayClientMessage(Component.translatable("message.createmetalogistics.place_station_chunk_loader4"), true)
            }
            return InteractionResult.sidedSuccess(level.isClientSide)
        }
        return InteractionResult.PASS
    }

    override fun <T : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        if (blockEntityType === ModBlockEntities.stationChunkLoaderBlockEntityType.get())
        {
            @Suppress("UNCHECKED_CAST")
            val ticker = StationChunkLoaderBlockEntity.ticker as BlockEntityTicker<T>
            return ticker
        } else {
            return null
        }
    }
}