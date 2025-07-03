package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.block.StockManifestCompilerBlock
import com.xeli.createmetalogistics.blockentity.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StationChunkLoaderBlockEntity
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.*

class ExpansionModuleBlockItem(block: Block, properties: Properties) : SimpleConnectedBlockItem(block, properties) {
    // SimpleConnectedBlock behavior
    override fun matchesPrimaryConnectionCriterion(level: Level, pos: BlockPos, blockState: BlockState): Boolean {
        return blockState.block is StockManifestCompilerBlock
    }

    override fun matchesSecondaryConnectionCriterion(
        level: Level,
        pos: BlockPos,
        blockState: BlockState
    ): Pair<Boolean, (Level, BlockPos) -> Vec3i?> {
        return Pair(
            blockState.block is CompilerExpansionModuleBlock
        ) { thisLevel, blockPos ->
            //
            val be = thisLevel.getBlockEntity(blockPos, ModBlockEntities.compilerExpansionModuleBlockEntityType.get())
            if (be.isEmpty) {
                null
            } else {
                be.get().targetRelativePos
            }
        }
    }

    override fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<*>> {
        return CompilerExpansionModuleBlockEntity.isOffsetValid(level, blockPos, offset)
    }

    override fun displayInteractionMessage(player: Player, message: InteractionMessage, context: Any?) {
        infix fun Player.actionBar(key: String) = this.displayClientMessage(Component.translatable(key), true)
        infix fun Player.actionBar(component: Component) = this.displayClientMessage(component, true)
        when(message) {
            InteractionMessage.LINKED -> player actionBar Component.literal("Linked block to this compiler")
            InteractionMessage.LINKED_SECONDARY -> player actionBar Component.literal("Linked block to this block's compiler")
            InteractionMessage.NOT_LINKED -> player actionBar Component.literal("Block not linked")
            InteractionMessage.PLACE_LINK_SUCCESS -> player actionBar Component.literal("Block linked to a compiler")
            InteractionMessage.PLACE_LINK_FAILED -> player actionBar Component.literal("Block not linked to a compiler")
            InteractionMessage.PLACE_LINK_FAILED_WRONG_DIMENSION -> player actionBar Component.literal("Block not linked to a compiler; wrong dimension")
            InteractionMessage.PLACE_LINK_FAILED_INVALID_OFFSET -> {
                if(context is Pair<*, *>) {
                    val first = context.first
                    val second = context.second
                    if(first !is Int || second !is Int) {
                        LogisticsMod.LOGGER.warn("Invalid context (pair) for displayInteractionMessage: $context")
                        return
                    }
                    player actionBar Component.translatable(
                        "message.createmetalogistics.station_chunk_loader.not_placed",
                        first,
                        second
                    )
                } else {
                    LogisticsMod.LOGGER.warn("Invalid context for displayInteractionMessage: $context")
                }
            }
        }
    }

    // Item behavior
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        if(tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(Component.literal("Connects to compiler blocks (up to ${CompilerExpansionModuleBlockEntity.maxDistance} blocks away) to allow larger inventories to be encoded"))
            tooltipComponents.add(Component.literal("Additional items are listed in manifests generated in each expansion module and can be distributed to readers as normal"))
        }
        val displayMessage = getTooltipState(stack, context)
        when(displayMessage) {
            TooltipMessage.LINKED -> {
                tooltipComponents.add(Component.translatable("Linked to a compiler; shift+use to clear").withStyle(
                    ChatFormatting.GRAY))
            }
            TooltipMessage.LINKED_OTHER_DIMENSION -> {
                tooltipComponents.add(Component.translatable("Linked to a compiler in another dimension; shift+use to clear").withStyle(
                    ChatFormatting.GRAY))
            }
            null -> {
                // do nothing
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }
}