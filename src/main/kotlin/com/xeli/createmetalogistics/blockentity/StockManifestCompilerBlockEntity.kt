package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.AllBlockEntityTypes
import com.simibubi.create.AllBlocks
import com.simibubi.create.content.logistics.packager.PackagerBlock
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity
import com.simibubi.create.content.logistics.packager.PackagingRequest
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent

class StockManifestCompilerBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
    pos,
    state
) {


}
