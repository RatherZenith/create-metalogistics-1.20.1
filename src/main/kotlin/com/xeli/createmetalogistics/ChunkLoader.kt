package com.xeli.createmetalogistics

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.TickTask
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent
import net.neoforged.neoforge.common.world.chunk.TicketController

class ChunkLoader {
    companion object {
        private inline fun MinecraftServer.task(durationInTicks: Int, noinline callback: () -> Unit) = doRunTask(TickTask(durationInTicks, callback))
        fun onStationChunkloaderLoaded(level: ServerLevel, pos: BlockPos, durationInTicks: Int = 20 * 60 * 5) {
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
    }
}