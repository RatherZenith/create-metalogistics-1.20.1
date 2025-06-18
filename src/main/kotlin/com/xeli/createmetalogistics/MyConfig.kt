package com.xeli.createmetalogistics

import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.config.ModConfigEvent
import net.neoforged.neoforge.common.ModConfigSpec

@EventBusSubscriber(modid = LogisticsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
object MyConfig {
    private val BUILDER: ModConfigSpec.Builder = ModConfigSpec.Builder()

    private val TRAIN_STATION_MAX_DISTANCE: ModConfigSpec.IntValue =
        BUILDER.comment("How far away chunkloaders can be linked to their train stations")
            .comment("(in manhattan distance, in blocks)")
            .comment("note: Chunkloaders can have issues linking to stations that are outside of the view distance")
            .defineInRange("trainStationMaxDistance", 96, 0, 1000)

    val SPEC: ModConfigSpec = BUILDER.build()

    var trainStationMaxDistance: Int = 96

    @SubscribeEvent
    fun onLoad(event: ModConfigEvent.Loading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
    }

    @SubscribeEvent
    fun onReload(event: ModConfigEvent.Reloading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
    }
}