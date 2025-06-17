package com.xeli.createmetalogistics.mixin;

import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.xeli.createmetalogistics.ChunkLoader;
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders;
import com.xeli.createmetalogistics.LogisticsMod;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(GlobalStation.class)
public abstract class GlobalStationMixin implements GlobalStationHasChunkloaders {
    public Map<BlockPos, ChunkLoader.GlobalChunkLoader> connectedLoaders;
    @Override
    public Map<BlockPos, ChunkLoader.GlobalChunkLoader> getConnectedLoaders() {
        return connectedLoaders;
    }

    @Inject(method = "<init>", at = @At(value = "TAIL"))
    public void modifyConstructor(CallbackInfo ci) {
        connectedLoaders = new HashMap<>();
    }

    @Inject(method = "read", at = @At(value = "TAIL"))
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean migration, DimensionPalette dimensions, CallbackInfo CI) {
        ListTag loaderList = nbt.getList("MetaLoaders", net.minecraft.nbt.Tag.TAG_COMPOUND);
        NBTHelper.iterateCompoundList(loaderList, c -> {
            ChunkLoader.GlobalChunkLoader loader = new ChunkLoader.GlobalChunkLoader();
            connectedLoaders.put(NBTHelper.readBlockPos(c, "Pos"), loader);
        });
    }

    @Inject(method = "write", at = @At(value = "TAIL"))
    public void write(CompoundTag nbt, HolderLookup.Provider registries, DimensionPalette dimensions, CallbackInfo CI) {
        nbt.put("MetaLoaders", NBTHelper.writeCompoundList(connectedLoaders.entrySet(), e -> {
            CompoundTag c = new CompoundTag();
            c.put("Pos", NbtUtils.writeBlockPos(e.getKey()));
            return c;
        }));
    }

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

        LogisticsMod.Companion.getLOGGER().info("Mail transfer mixin running. Connected mail ports: {}", station.connectedPorts.size());
        LogisticsMod.Companion.getLOGGER().info("Connected loaders: {}", this.connectedLoaders.size());

        if(level instanceof ServerLevel serverLevel) {
            for (Map.Entry<BlockPos, ChunkLoader.GlobalChunkLoader> entry : this.connectedLoaders.entrySet()) {
                BlockPos pos = entry.getKey();

                ChunkLoader.INSTANCE.addServerLevelAndTicket(serverLevel, new ChunkPos(pos), 3, pos);
            }
        } else {
            LogisticsMod.Companion.getLOGGER().info("Serverlevel not found, not adding chunkloading tickets");
            if(level == null) {
                LogisticsMod.Companion.getLOGGER().info("Level null");
            } else {
                LogisticsMod.Companion.getLOGGER().info("...{}", level.isClientSide());
            }
        }
    }


}
