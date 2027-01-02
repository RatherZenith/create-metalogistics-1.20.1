package com.xeli.createmetalogistics

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.server.MinecraftServer
import net.minecraft.server.TickTask
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.TicketType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent

object ChunkLoader {
    private fun MinecraftServer.task(durationInTicks: Int, callback: () -> Unit) =
        doRunTask(TickTask(durationInTicks, callback))

    fun addServerLevelAndTicket(serverLevel: ServerLevel, chunkPos: ChunkPos, distance: Int, pos: BlockPos) {
        // Load chunk
        serverLevel.chunkSource.addRegionTicket(MY_TICKET, chunkPos, distance, pos)
        // Required to load chunks in a dimension with no players
        serverLevel.resetEmptyTime()
        resetEmptyTimeTasksInLevels.getOrPut(serverLevel, ::mutableSetOf)
            .also { set ->
                val myTask = TimeTask(time = timeToKeepLoaded, level = serverLevel)
                set.removeIf { it.time < myTask.time }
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
    fun onServerTick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val iterator = resetEmptyTimeTasksInLevels.entries.iterator()
        while (iterator.hasNext()) {
            val (level, levelSet) = iterator.next()
            levelSet.removeIf { task ->
                task.tick()
                task.shouldRemove()
            }
            if (levelSet.isEmpty()) iterator.remove()
        }
    }

    var timeToKeepLoaded = 20 * 60 * 5
    private val MY_TICKET: TicketType<BlockPos> = TicketType.create(
        "station_keep_loaded", Comparator<BlockPos> { a, b -> a.compareTo(b) }, timeToKeepLoaded
    )

    class GlobalChunkLoader() {
        constructor(chunkLoader: BlockEntity) : this()
    }
}
