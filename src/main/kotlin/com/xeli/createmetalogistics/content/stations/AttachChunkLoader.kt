package com.xeli.createmetalogistics.content.stations

import com.simibubi.create.content.trains.station.GlobalStation
import com.simibubi.create.content.trains.station.StationBlockEntity
import com.xeli.createmetalogistics.ChunkLoader
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders
import com.xeli.createmetalogistics.MyConfig
import java.lang.ref.WeakReference

fun StationBlockEntity.attachChunkLoader(be: StationChunkLoaderBlockEntity) {
    val station = this@attachChunkLoader.station
    if (station == null || level!!.isClientSide) return
    val stationChunkloaders = station as GlobalStationHasChunkloaders

    if (stationChunkloaders.connectedLoaders.size < MyConfig.expansionModuleMaxCount) {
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
}