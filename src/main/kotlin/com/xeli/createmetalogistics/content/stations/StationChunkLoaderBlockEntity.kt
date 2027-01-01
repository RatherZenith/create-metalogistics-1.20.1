package com.xeli.createmetalogistics.content.stations

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation
import com.simibubi.create.content.trains.station.GlobalStation
import com.simibubi.create.content.trains.station.StationBlockEntity
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.MyConfig
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import net.createmod.catnip.lang.LangBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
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
), IHaveGoggleInformation {
    var trackedGlobalStation: WeakReference<GlobalStation> = WeakReference(null)
    var timeSinceLastCheck: Int = 0

    var targetRelativePos: Vec3i = Vec3i.ZERO
    var target: StationBlockEntity? = null

    // Block entity methods
    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        registries.nbtCtx {
            tag.get("TargetPos").runIfPresent(Vec3i.CODEC, ::targetRelativePos::set)
        }
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        registries.nbtCtx {
            tag.store("TargetPos", Vec3i.CODEC, targetRelativePos)
        }
    }

    private fun checkStationAttachedState() {
        val station = findTrainStationBlockEntity()
        if (station != null) {
            if(target != station) {
                target = station
                station.attachChunkLoader(this)
            }
        } else {
            // Not needed: getting a block entity (as in findTrainStationBlockEntity) will
            //  typically behave as desired, regardless of the state of the chunk an entity is in
            /* val targetPos = blockPos.offset(targetRelativePos)
            val canTargetPositionBeLoaded = level?.isLoaded(targetPos) ?: false */


            if (target != null) {
                target!!.removeChunkLoader(this)
                target = null
            }
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag {
        val tag = CompoundTag()
        registries.nbtCtx {
            tag.store("TargetPos", BlockPos.CODEC, blockPos.offset(targetRelativePos))
            tag.putBoolean("Connected", target != null)
            target?.station?.name?.let {
                tag.putString("TargetName", it)
            }
            (target?.station as? GlobalStationHasChunkloaders)?.connectedLoaders?.size?.let {
                tag.putInt("TargetConnectedLoaderCount", it)
            }
        }
        return tag
    }
    override fun getUpdatePacket(): Packet<ClientGamePacketListener> {
        return ClientboundBlockEntityDataPacket.create(this)
    }

    fun updateHoverInformationForClients() {
        val serverLevel = level ?: return
        val state = serverLevel.getBlockState(blockPos)
        serverLevel.sendBlockUpdated(blockPos, state, state, 3)
    }

    override fun handleUpdateTag(tag: CompoundTag, registries: HolderLookup.Provider) {
        registries.nbtCtx {
            tag.get("TargetPos").runIfPresent(BlockPos.CODEC, ::clientTargetPos::set)
            clientIsConnected = tag.getBoolean("Connected")
            clientStationName = tag.getString("TargetName")
            clientConnectedLoaderCount = tag.getInt("TargetConnectedLoaderCount")
        }
    }

    override fun onDataPacket(
        net: Connection,
        pkt: ClientboundBlockEntityDataPacket,
        registries: HolderLookup.Provider
    ) {
        val tag = pkt.tag
        registries.nbtCtx {
            tag.get("TargetPos").runIfPresent(BlockPos.CODEC, ::clientTargetPos::set)
            clientIsConnected = tag.getBoolean("Connected")
            clientStationName = tag.getString("TargetName")
            clientConnectedLoaderCount = tag.getInt("TargetConnectedLoaderCount")
        }
    }

    // Goggle information
    private var clientTargetPos: BlockPos? = null
    private var clientIsConnected: Boolean = false
    private var clientStationName: String? = null
    private var clientConnectedLoaderCount: Int? = null

    override fun addToGoggleTooltip(tooltip: MutableList<Component>, isPlayerSneaking: Boolean): Boolean {
        if (clientIsConnected) {
            // Will not succeed because the target information (as well as the target relative pos) are not
            // available on the client
            val stationName = clientStationName ?: ""
            val stationLoaders = clientConnectedLoaderCount ?: 0
            LangBuilder(LogisticsMod.MODID)
                .add(
                    Component.translatable(
                        "message.createmetalogistics.station_chunk_loader.connected_info",
                        stationName,
                        stationLoaders
                    )
                )
                .forGoggles(tooltip)
            LangBuilder(LogisticsMod.MODID)
                .add(Component.translatable(
                    "message.createmetalogistics.station_chunk_loader.connected_info2",
                    clientTargetPos?.toShortString() ?: ""
                ))
                .forGoggles(tooltip)
            return true
        } else {
            LangBuilder(LogisticsMod.MODID)
                .add(
                    Component.translatable("message.createmetalogistics.station_chunk_loader.place_link_failed")
                )
                .forGoggles(tooltip)
            return true
        }
    }


    fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState) {
        target?.removeChunkLoader(this)
    }

    fun findTrainStationBlockEntity(): StationBlockEntity? {
        val targetPos = blockPos.offset(targetRelativePos)
        return level?.getBlockEntity(targetPos) as? StationBlockEntity
    }

    companion object {
        // Ticker is used because we don't want to hold a reference to a destroyed station block entity in our block
        // (and because using a mixin would be inconvenient)
        val ticker =
            BlockEntityTicker { level: Level, blockPos: BlockPos, blockState: BlockState, be: StationChunkLoaderBlockEntity ->
                with(be) {
                    if (timeSinceLastCheck == 0) {
                        checkStationAttachedState()
                        if(!level.isClientSide && level.hasNearbyAlivePlayer(blockPos.x.toDouble(), blockPos.y.toDouble(), blockPos.z.toDouble(), 6.0)) {
                            updateHoverInformationForClients()
                        }
                        timeSinceLastCheck = 200
                    } else {
                        timeSinceLastCheck--
                    }
                }
            }

        val maxDistance: Int
            get() = MyConfig.trainStationMaxDistance

        fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<StationChunkLoaderBlockItem.InteractionMessageContext>> {
            val thisDistance = max(offset.x.absoluteValue, max(offset.y.absoluteValue, offset.z.absoluteValue))
            if (thisDistance > maxDistance) {
                return Pair(
                    false,
                    Optional.of(StationChunkLoaderBlockItem.InteractionMessageContext(
                        maxDistance = maxDistance,
                        thisDistance = thisDistance
                    ))
                )
            }
            return Pair(true, Optional.empty())
        }
    }
}
