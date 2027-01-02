package com.xeli.createmetalogistics.mixin;

import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.xeli.createmetalogistics.ChunkLoader;
import com.xeli.createmetalogistics.GlobalStationHasChunkloaders;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.server.ServerLifecycleHooks;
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

    @Inject(
            method = "read(Lnet/minecraft/nbt/CompoundTag;ZLcom/simibubi/create/content/trains/graph/DimensionPalette;)V",
            at = @At(value = "TAIL"),
            remap = false
    )
    public void read(CompoundTag nbt, boolean migration, DimensionPalette dimensions, CallbackInfo CI) {
        ListTag loaderList = nbt.getList("MetaLoaders", net.minecraft.nbt.Tag.TAG_COMPOUND);
        NBTHelper.iterateCompoundList(loaderList, c -> {
            ChunkLoader.GlobalChunkLoader loader = new ChunkLoader.GlobalChunkLoader();
            connectedLoaders.put(NbtUtils.readBlockPos(c.getCompound("Pos")), loader);
        });
    }

    @Inject(
            method = "write(Lnet/minecraft/nbt/CompoundTag;Lcom/simibubi/create/content/trains/graph/DimensionPalette;)V",
            at = @At(value = "TAIL"),
            remap = false
    )
    public void write(CompoundTag nbt, DimensionPalette dimensions, CallbackInfo CI) {
        nbt.put("MetaLoaders", NBTHelper.writeCompoundList(connectedLoaders.entrySet(), e -> {
            CompoundTag c = new CompoundTag();
            c.put("Pos", NbtUtils.writeBlockPos(e.getKey()));
            return c;
        }));
    }

    // add a chunk loading ticket for each connected loader found
    @Inject(method = "runMailTransfer", at = @At(value = "HEAD"), remap = false)
    public void runMailTransfer(CallbackInfo ci) {
        @SuppressWarnings("DataFlowIssue")
        var station = (GlobalStation) (Object) this;
        var train = station.getPresentTrain();
        // when runMailTransfer is being called, train.navigation.destination will
        // only be non-null when the train arrives, and become null the rest of the time
        if(train == null || train.navigation.destination == null) return;

        Level level = null;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if(server != null) {
            level = server.getLevel(station.getBlockEntityDimension());
            if(level == null || level.isClientSide()) return;
        }

        if(level instanceof ServerLevel serverLevel) {
            for (Map.Entry<BlockPos, ChunkLoader.GlobalChunkLoader> entry : this.connectedLoaders.entrySet()) {
                BlockPos pos = entry.getKey();

                ChunkLoader.INSTANCE.addServerLevelAndTicket(serverLevel, new ChunkPos(pos), 3, pos);
            }
        }
    }


}
