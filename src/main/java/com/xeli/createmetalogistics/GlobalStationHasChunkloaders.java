package com.xeli.createmetalogistics;

import net.minecraft.core.BlockPos;

import java.util.Map;

public interface GlobalStationHasChunkloaders {
    public Map<BlockPos, ChunkLoader.GlobalChunkLoader> getConnectedLoaders();
}
