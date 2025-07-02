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

    private val TRAIN_STATION_MAX_LOADERS: ModConfigSpec.IntValue =
        BUILDER.comment("How many train station chunkloader blocks can be connected to a single train station")
            .comment("(does not give a warning when placing down chunkloaders above the count, you have to check after placing it)")
            .defineInRange("expansionModuleMaxCount", 500, 0, 100000)

    private val EXPANSION_MODULE_MAX_DISTANCE: ModConfigSpec.IntValue =
        BUILDER.comment("How far away expansion module blocks can be linked to their compilers")
            .comment("(in manhattan distance, in blocks)")
            .comment("note: can have issues linking outside of the view distance (see above)")
            .defineInRange("trainStationMaxDistance", 96, 0, 1000)

    private val EXPANSION_MODULE_MAX_COUNT: ModConfigSpec.IntValue =
        BUILDER.comment("How many expansion module blocks can be connected to a single compiler block")
            .comment("(does not give a warning when placing down module blocks above the count, you have to check after placing it)")
            .defineInRange("expansionModuleMaxCount", 500, 0, 100000)

    val SPEC: ModConfigSpec = BUILDER.build()

    var trainStationMaxDistance: Int = TRAIN_STATION_MAX_DISTANCE.default
    var trainStationMaxLoaders: Int = TRAIN_STATION_MAX_LOADERS.default

    var expansionModuleMaxDistance: Int = EXPANSION_MODULE_MAX_DISTANCE.default
    var expansionModuleMaxCount: Int = EXPANSION_MODULE_MAX_COUNT.default

    @SubscribeEvent
    fun onLoad(event: ModConfigEvent.Loading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
        trainStationMaxLoaders = TRAIN_STATION_MAX_DISTANCE.get()

        expansionModuleMaxDistance = EXPANSION_MODULE_MAX_DISTANCE.get()
        expansionModuleMaxCount = EXPANSION_MODULE_MAX_COUNT.get()
    }

    @SubscribeEvent
    fun onReload(event: ModConfigEvent.Reloading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
        trainStationMaxLoaders = TRAIN_STATION_MAX_DISTANCE.get()

        expansionModuleMaxDistance = EXPANSION_MODULE_MAX_DISTANCE.get()
        expansionModuleMaxCount = EXPANSION_MODULE_MAX_COUNT.get()
    }
}