package com.xeli.createmetalogistics

import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.config.ModConfigEvent
import net.neoforged.neoforge.common.ModConfigSpec

@EventBusSubscriber(modid = LogisticsMod.MODID)
object MyConfig {
    private val BUILDER: ModConfigSpec.Builder = ModConfigSpec.Builder()

    private val TRAIN_STATION_MAX_DISTANCE: ModConfigSpec.IntValue =
        BUILDER.comment("How far away chunkloaders can be linked to their train stations")
            .comment("(in chebyshev distance, in blocks)")
            .comment("note: Chunkloaders can have issues linking to stations that are outside of the view distance")
            .defineInRange("trainStationMaxDistance", 96, 0, Int.MAX_VALUE)
    private val TRAIN_STATION_MAX_LOADERS: ModConfigSpec.IntValue =
        BUILDER.comment("How many train station chunkloader blocks can be connected to a single train station")
            .comment("(does not give a warning when placing down chunkloaders above the count, you have to check after placing it)")
            .defineInRange("chunkloaderMaxCount", 500, 0, Int.MAX_VALUE)


    private val COMPILER_COOLDOWN: ModConfigSpec.IntValue =
        BUILDER.comment("Cooldown (in ticks) that a compiler needs before it can produce another manifest")
            .defineInRange("compilerCooldown", 80, 1, 1000)
    private val MANIFEST_MAX_BYTES: ModConfigSpec.IntValue =
        BUILDER.comment("Maximum number of bytes (of item data) that can be encoded in a single manifest")
            .comment("(Lower bytes = more difficult to exceed the byte limit for a chunk, and sending a full inventory will require using more readers on the other end)")
            .comment("Recommended value - 80,000 bytes or less (roughly equivalent to 1 full minecraft book), or slightly more")
            .comment("to be able to list books inside of manifests.")
            .defineInRange("manifestMaxBytes", 1600000, 256, 10000000)


    private val EXPANSION_MODULE_COOLDOWN_MODIFIER: ModConfigSpec.DoubleValue =
        BUILDER.comment("How much the compiler cooldown is increased when a connected extension module is used (per module)")
            .comment("(This modifier is not incurred if the extension module prints a blank manifest, only if it prints a manifest with items)")
            .defineInRange("expansionModuleCooldownModifier", 0.0, 0.0, 1000.0)
    private val EXPANSION_MODULE_MAX_DISTANCE: ModConfigSpec.IntValue =
        BUILDER.comment("How far away expansion module blocks can be linked to their compilers")
            .comment("(in chebyshev distance, in blocks)")
            .comment("note: can have issues linking outside of the view distance (see above)")
            .defineInRange("expansionModuleMaxDistance", 30, 0, 1000)
    private val EXPANSION_MODULE_MAX_COUNT: ModConfigSpec.IntValue =
        BUILDER.comment("How many expansion module blocks can be connected to a single compiler block")
            .comment("(does not give a warning when placing down module blocks above the count, you have to check after placing it)")
            .defineInRange("expansionModuleMaxCount", 500, 0, 100000)

    // TODO
    /*private val FILTER_REQUESTER_COOLDOWN: ModConfigSpec.IntValue =
        BUILDER.comment("Cooldown (in ticks) that a filter requester needs in between requests")
            .comment("Will ignore redstone inputs during cooldown")
            .defineInRange("filterRequesterCooldown", 1, 1, 1000)
    private val FILTER_REQUESTER_MAX_ENTRIES: ModConfigSpec.IntValue =
        BUILDER.comment("Maximum number of entries (unique types of items, including item stacks with differing NBT data) that a filter requester can process with a filter before failing to make a request")
            .comment("(-1 -> no limit, X >= 0 -> at most X entries may be searched)")
            .defineInRange("filterRequesterMaxEntries", -1, -1, Int.MAX_VALUE)*/

    val SPEC: ModConfigSpec = BUILDER.build()

    var trainStationMaxDistance: Int = TRAIN_STATION_MAX_DISTANCE.default
        private set
    var trainStationMaxLoaders: Int = TRAIN_STATION_MAX_LOADERS.default
        private set

    var compilerCooldown: Int = COMPILER_COOLDOWN.default
        private set
    var manifestMaxBytes: Int = MANIFEST_MAX_BYTES.default
        private set

    var expansionModuleMaxDistance: Int = EXPANSION_MODULE_MAX_DISTANCE.default
        private set
    var expansionModuleMaxCount: Int = EXPANSION_MODULE_MAX_COUNT.default
        private set
    var expansionModuleCooldownModifier: Double = EXPANSION_MODULE_COOLDOWN_MODIFIER.default
        private set

    @SubscribeEvent
    fun onLoad(event: ModConfigEvent.Loading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
        trainStationMaxLoaders = TRAIN_STATION_MAX_LOADERS.get()

        compilerCooldown = COMPILER_COOLDOWN.get()
        manifestMaxBytes = MANIFEST_MAX_BYTES.get()

        expansionModuleMaxDistance = EXPANSION_MODULE_MAX_DISTANCE.get()
        expansionModuleMaxCount = EXPANSION_MODULE_MAX_COUNT.get()
        expansionModuleCooldownModifier = EXPANSION_MODULE_COOLDOWN_MODIFIER.get()
    }

    @SubscribeEvent
    fun onReload(event: ModConfigEvent.Reloading) {
        trainStationMaxDistance = TRAIN_STATION_MAX_DISTANCE.get()
        trainStationMaxLoaders = TRAIN_STATION_MAX_LOADERS.get()

        compilerCooldown = COMPILER_COOLDOWN.get()
        manifestMaxBytes = MANIFEST_MAX_BYTES.get()

        expansionModuleMaxDistance = EXPANSION_MODULE_MAX_DISTANCE.get()
        expansionModuleMaxCount = EXPANSION_MODULE_MAX_COUNT.get()
        expansionModuleCooldownModifier = EXPANSION_MODULE_COOLDOWN_MODIFIER.get()
    }
}