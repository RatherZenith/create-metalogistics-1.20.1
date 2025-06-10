package com.xeli.createmetalogistics.mixin;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.xeli.createmetalogistics.ChunkLoader;
import com.xeli.createmetalogistics.LogisticsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(GlobalStation.class)
public abstract class GlobalStationMixin {
    // add a chunk loading ticket for each postbox found
    @Inject(method = "runMailTransfer", at = @At(value = "HEAD"))
    public void runMailTransfer(CallbackInfo ci) {

        // TODO: Target station chunkloaders (station.connectedLoaders)
        // instead of postboxes (station.connectedPorts)
        // once they're done
        @SuppressWarnings("DataFlowIssue")
        var station = (GlobalStation) (Object) this;
        var train = station.getPresentTrain();
        if(train == null || train.navigation.destination == null) return;
        // if(train == null) return;
        Level level = null;
        // MinecraftServer server = null;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        // MinecraftServer server = ServerGetter.server;
        if(server != null) {
            level = server.getLevel(station.getBlockEntityDimension());
            if(level == null || level.isClientSide()) return;
        }

        LogisticsMod.Companion.getLOGGER().info("Mail transfer mixin running. Connected mail ports: " + station.connectedPorts.size());

        if(level instanceof ServerLevel serverLevel) {
            for (Map.Entry<BlockPos, GlobalStation.GlobalPackagePort> entry : station.connectedPorts.entrySet()) {
                BlockPos pos = entry.getKey();
                // ChunkLoader.Companion.onStationChunkloaderLoaded(serverLevel, pos, 20 * 60 * 5);
                // Load chunk
                serverLevel.getChunkSource().addRegionTicket(MY_TICKET, new ChunkPos(pos), 3, pos);
                // Required to load chunks in a dimension with no players
                serverLevel.resetEmptyTime();
                // TODO: Create a class that resets empty time on each dimensions every server tick
                // while there is an active ticket

                
                // ForcedChunkManager.writeModForcedChunks();
                // Create.RAILWAYS.markTracksDirty();
            }
        } else {
            LogisticsMod.Companion.getLOGGER().info("Serverlevel not found, not adding chunkloading tickets");
            if(level == null) {
                LogisticsMod.Companion.getLOGGER().info("Level null");
            } else {
                LogisticsMod.Companion.getLOGGER().info("..." + level.isClientSide());
            }
        }
    }

    private static final TicketType<BlockPos> MY_TICKET = TicketType.create("postbox", Vec3i::compareTo, 20 * 60 * 5);

}
