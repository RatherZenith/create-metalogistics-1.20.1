package com.xeli.createmetalogistics.content.stations

import com.simibubi.create.content.trains.station.StationBlockEntity
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders

fun StationBlockEntity.removeChunkLoader(be: StationChunkLoaderBlockEntity) {
    val station = this@removeChunkLoader.station as? GlobalStationHasChunkloaders ?: return

    station.connectedLoaders.remove(be.blockPos)
    // LogisticsMod.LOGGER.info("Station chunk loader was removed from station $station")
}