package com.xeli.createmetalogistics.content.stations

import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders
import com.xeli.createmetalogistics.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape


class StationChunkLoaderBlock(properties: Properties) : Block(properties), IWrenchable, EntityBlock {
    // Block entity stuff
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
        return StationChunkLoaderBlockEntity(pos, state)
    }

    override fun <T : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        if (blockEntityType === ModBlockEntities.stationChunkLoaderBlockEntityType.get()) {
            @Suppress("UNCHECKED_CAST")
            val ticker = StationChunkLoaderBlockEntity.ticker as BlockEntityTicker<T>
            return ticker
        } else {
            return null
        }
    }

    override fun getOcclusionShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape {
        val shape = box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0)
        val shape2 = box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0)
        return Shapes.or(shape, shape2)
    }

    // Block behavior
    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        val be = level.getBlockEntity(pos)
        if (be is StationChunkLoaderBlockEntity) {
            be.onRemove(state, level, pos, newState)
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    /*override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        val be = level.getBlockEntity(pos)
        val itemInHand = player.mainHandItem
        if (!itemInHand.isEmpty) {
            return InteractionResult.PASS
        }
        if (be is StationChunkLoaderBlockEntity) {
            val target = be.target
            if (level.isClientSide) {
                player.swing(player.usedItemHand)
                return InteractionResult.sidedSuccess(level.isClientSide)
            }
            if (target != null && target.station != null) {
                val stationName = target.station!!.name
                val stationLoaders = (target.station as? GlobalStationHasChunkloaders)?.connectedLoaders?.size ?: 0
                player.displayClientMessage(
                    Component.translatable(
                        "message.createmetalogistics.station_chunk_loader.connected_info",
                        stationName,
                        stationLoaders
                    ), true
                )
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.station_chunk_loader.place_link_failed"),
                    true
                )
            }
            return InteractionResult.sidedSuccess(level.isClientSide)
        }
        return InteractionResult.PASS
    }*/
}