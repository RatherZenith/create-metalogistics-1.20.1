package com.xeli.createmetalogistics.util

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraftforge.common.ForgeMod

/**
 * 1.20.1 has no Player#canInteractWithBlock (added in 1.21), so this mirrors the vanilla
 * implementation using Forge's block reach attribute.
 */
fun Player.canInteractWithBlock(pos: BlockPos, distance: Double): Boolean {
    val reach = this.getAttributeValue(ForgeMod.BLOCK_REACH.get()) + distance
    return AABB(pos).distanceToSqr(this.eyePosition) < reach * reach
}
