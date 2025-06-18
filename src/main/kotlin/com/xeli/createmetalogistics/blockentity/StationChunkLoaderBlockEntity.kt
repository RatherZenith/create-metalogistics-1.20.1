package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.content.trains.station.GlobalStation
import com.simibubi.create.content.trains.station.StationBlockEntity
import com.xeli.createmetalogistics.ChunkLoader
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders
import com.xeli.createmetalogistics.MyConfig
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.state.BlockState
import java.lang.ref.WeakReference
import java.util.*
import kotlin.math.absoluteValue
import kotlin.math.max

class StationChunkLoaderBlockEntity(
    pos: BlockPos,
    blockState: BlockState
) : BlockEntity(
    ModBlockEntities.stationChunkLoaderBlockEntityType.get(),
    pos,
    blockState
) {
    var trackedGlobalStation: WeakReference<GlobalStation> = WeakReference(null)
    var timeSinceLastCheck: Int = 0

    var targetRelativePos: Vec3i = Vec3i.ZERO
    var target: StationBlockEntity? = null

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.get("TargetPos").runIfPresent(Vec3i.CODEC, ::targetRelativePos::set)
        }
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.store("TargetPos", Vec3i.CODEC, targetRelativePos)
        }
    }

    // not needed - no action to perform on unloaded
    /*override fun onChunkUnloaded() {
        if(level == null || level!!.isClientSide) return
        val station = (trackedGlobalStation.get() ?: return)
        val stationHasChunkloaders = station as GlobalStationHasChunkloaders

        val globalChunkLoader = stationHasChunkloaders.connectedLoaders.get(worldPosition) ?: return

        super.onChunkUnloaded()
    }*/

    fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState) {
        target?.removeChunkLoader(this)
    }
    fun findTrainStationBlockEntity(): StationBlockEntity? {
        val targetPos = blockPos.offset(targetRelativePos)
        return level?.getBlockEntity(targetPos) as? StationBlockEntity
    }
    fun deregister() {

    }
    fun register() {
    }
    companion object {
        val ticker = BlockEntityTicker {
            level: Level, blockPos: BlockPos, blockState: BlockState, be: StationChunkLoaderBlockEntity ->
            with(be) {
                if(timeSinceLastCheck == 0) {
                    val station = findTrainStationBlockEntity()
                    if(station != null) {
                        target = station
                        station.attachChunkLoader(this)
                    } else {
                        if(target != null) {
                            target!!.removeChunkLoader(this)
                            target = null
                        }
                    }
                    timeSinceLastCheck = 200
                } else {
                    timeSinceLastCheck--
                }
            }
        }

        fun helpSetCustomData(offset: Vec3i, registries: HolderLookup.Provider): CustomData {
            val tag = CompoundTag()
            with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
                tag.store("TargetPos", Vec3i.CODEC, offset)
            }
            return CustomData.of(tag)
        }
        val maxDistance: Int
            get() = MyConfig.trainStationMaxDistance
        fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<Component>> {
            val thisDistance = max(offset.x.absoluteValue, max(offset.y.absoluteValue, offset.z.absoluteValue))
            if(thisDistance > maxDistance) {
                return Pair(
                    false,
                    Optional.of(Component.translatable(
                        "message.createmetalogistics.station_chunk_loader.not_placed",
                        maxDistance,
                        thisDistance
                    ))
                )
            }
            return Pair(true, Optional.empty())
        }
    }


}

fun StationBlockEntity.attachChunkLoader(be: StationChunkLoaderBlockEntity) {
    val station = station
    if (station == null || level!!.isClientSide) return
    val stationChunkloaders = station as GlobalStationHasChunkloaders

    be.trackedGlobalStation = WeakReference<GlobalStation>(station)

    // not needed - no cargo to move on chunk loaders
    /*if (station.connectedPorts.containsKey(ppbe.getBlockPos())) restoreOfflineBuffer(
        ppbe,
        station.connectedPorts[ppbe.getBlockPos()]
    )*/

    val globalChunkLoader = ChunkLoader.GlobalChunkLoader(be)
    // globalPackagePort.address = ppbe.addressFilter
    stationChunkloaders.connectedLoaders[be.blockPos] = globalChunkLoader
    // LogisticsMod.LOGGER.info("Station chunk loader was attached to station $stationChunkloaders")
}

fun StationBlockEntity.removeChunkLoader(be: StationChunkLoaderBlockEntity) {
    val station = station as? GlobalStationHasChunkloaders ?: return

    station.connectedLoaders.remove(be.blockPos)
    // LogisticsMod.LOGGER.info("Station chunk loader was removed from station $station")
}