package com.xeli.createmetalogistics

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.server.MinecraftServer
import net.minecraft.server.TickTask
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.TicketType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.tick.ServerTickEvent

@EventBusSubscriber(modid = LogisticsMod.MODID, bus = EventBusSubscriber.Bus.GAME)
object ChunkLoader {
    private fun MinecraftServer.task(durationInTicks: Int, callback: () -> Unit) = doRunTask(TickTask(durationInTicks, callback))
    /*fun onStationChunkloaderLoaded(level: ServerLevel, pos: BlockPos, durationInTicks: Int = 20 * 60 * 5) {
        val chunkPos = ChunkPos(pos)
        MY_TICKET_CONTROLLER.forceChunk(level, pos, chunkPos.x, chunkPos.z, true, false)
        level.server.task(durationInTicks) {
            MY_TICKET_CONTROLLER.forceChunk(level, pos, chunkPos.x, chunkPos.z, false, false)
        }
        LogisticsMod.LOGGER.info("Loading a chunk at " + pos + " in dimension " + level.dimension().location())
    }
    val MY_TICKET_CONTROLLER: TicketController = TicketController(
        ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "ticket_controller")
    )

    fun register(event: RegisterTicketControllersEvent) {
        event.register(MY_TICKET_CONTROLLER)
    }
     */
    fun addServerLevelAndTicket(serverLevel: ServerLevel, chunkPos: ChunkPos, distance: Int, pos: BlockPos) {
        // Load chunk
        serverLevel.chunkSource.addRegionTicket(MY_TICKET, ChunkPos(pos), 3, pos)
        // Required to load chunks in a dimension with no players
        serverLevel.resetEmptyTime()
        resetEmptyTimeTasksInLevels.getOrPut(serverLevel, ::mutableSetOf)
            .also {
                set ->
                val myTask = TimeTask(time = timeToKeepLoaded, level = serverLevel)
                set.removeIf {it.time < myTask.time}
                set.add(myTask)
            }

    }
    private class TimeTask(var time: Int, val level: ServerLevel) {
        fun tick() {
            time--
            level.resetEmptyTime()
        }
        fun shouldRemove() = time <= 0
    }
    private val resetEmptyTimeTasksInLevels: MutableMap<ServerLevel, MutableSet<TimeTask>> = mutableMapOf()

    @SubscribeEvent
    fun onServerTick(event: ServerTickEvent.Post) {
        for((level, levelSet) in resetEmptyTimeTasksInLevels) {
            val wasRemoved = levelSet.removeIf {
                    task ->
                task.tick()
                return@removeIf task.shouldRemove()
            }
            if(wasRemoved) {
                LogisticsMod.LOGGER.info("Last TimeTask was removed from dimension ${level.dimension().location()}")
            }
        }
    }
    var timeToKeepLoaded = 20 * 60 * 5
    private val MY_TICKET: TicketType<BlockPos> = TicketType.create(
        "station_keep_loaded", Vec3i::compareTo, timeToKeepLoaded
    )

    class GlobalChunkLoader() {
        constructor(chunkLoader: BlockEntity): this()
    }
}