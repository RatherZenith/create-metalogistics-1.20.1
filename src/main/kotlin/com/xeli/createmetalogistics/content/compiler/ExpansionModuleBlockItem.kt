package com.xeli.createmetalogistics.content.compiler

import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.item.SimpleConnectedBlockItem
import com.xeli.createmetalogistics.util.locked
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.*

class ExpansionModuleBlockItem(block: Block, properties: Properties) : SimpleConnectedBlockItem<ExpansionModuleBlockItem.InteractionMessageContext>(block, properties) {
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

    override fun useOn(context: UseOnContext): InteractionResult {
        val pos = context.clickedPos
        val level = context.level

        // Additional criteria for the block to pass:
        // its logistics network must allow the player to interact
        // (if it doesn't, then this will return without calling super, otherwise it will call super.useOn)

        val blockState = level.getBlockState(pos)
        if (matchesPrimaryConnectionCriterion(level, pos, blockState)) {
            val be = level.getBlockEntity(pos)
            if (be is StockManifestCompilerBlockEntity && !level.isClientSide) {
                if (be.behaviour.locked == true) {
                    return InteractionResult.sidedSuccess(level.isClientSide).also {
                        if(context.player != null) {
                            if (!be.behaviour.mayInteractMessage(context.player)) {
                                return InteractionResult.sidedSuccess(level.isClientSide)
                            }
                        }
                    }
                }
            }
        }

        val (matchesSecond, offsetGetter) = matchesSecondaryConnectionCriterion(level, pos, blockState)
        if (matchesSecond) {
            offsetGetter(level, pos)?.let { targetRelativePos ->
                val inferredOffset = pos.offset(targetRelativePos)
                val nextBlockState = level.getBlockState(inferredOffset)
                if (matchesPrimaryConnectionCriterion(level, inferredOffset, nextBlockState)) {
                    val be = level.getBlockEntity(pos)
                    if (be is StockManifestCompilerBlockEntity && !level.isClientSide) {
                        if (be.behaviour.locked == true) {
                            return InteractionResult.sidedSuccess(level.isClientSide).also {
                                if(context.player != null) {
                                    if (!be.behaviour.mayInteractMessage(context.player)) {
                                        return InteractionResult.sidedSuccess(level.isClientSide)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return super.useOn(context)
    }

    override fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<InteractionMessageContext>> {
        return CompilerExpansionModuleBlockEntity.isOffsetValid(level, blockPos, offset)
    }

    override fun displayInteractionMessage(
        player: Player,
        message: InteractionMessage,
        context: InteractionMessageContext?
    ) {
        infix fun Player.actionBar(key: String) = this.displayClientMessage(Component.translatable(key), true)
        infix fun Player.actionBar(component: Component) = this.displayClientMessage(component, true)
        when (message) {
            InteractionMessage.LINKED -> player actionBar "message.createmetalogistics.expansion_module.use_link"
            InteractionMessage.LINKED_SECONDARY -> player actionBar "message.createmetalogistics.expansion_module.use_link_indirect"
            InteractionMessage.NOT_LINKED -> player actionBar "message.createmetalogistics.expansion_module.not_linked"
            InteractionMessage.PLACE_LINK_SUCCESS -> player actionBar "message.createmetalogistics.expansion_module.place_link_success"
            InteractionMessage.PLACE_LINK_FAILED -> player actionBar "message.createmetalogistics.expansion_module.place_link_failed"
            InteractionMessage.PLACE_LINK_FAILED_WRONG_DIMENSION -> player actionBar "message.createmetalogistics.expansion_module.place_link_failed_wrong_dimension"
            InteractionMessage.PLACE_LINK_FAILED_INVALID_OFFSET -> {
                if (context != null) {
                    player actionBar Component.translatable(
                        "message.createmetalogistics.expansion_module.place_link_failed_distance",
                        context.maxDistance,
                        context.thisDistance
                    )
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
        if (tooltipFlag.hasShiftDown()) {
            tooltipComponents.add(
                Component.translatable(
                    "block.createmetalogistics.expansion_module.tooltip1",
                    CompilerExpansionModuleBlockEntity.maxDistance
                )
            )
            tooltipComponents.add(Component.translatable("block.createmetalogistics.expansion_module.tooltip2"))
        }
        val displayMessage = getTooltipState(stack, context)
        when (displayMessage) {
            TooltipMessage.LINKED -> {
                tooltipComponents.add(
                    Component.translatable("block.createmetalogistics.expansion_module.tooltip.linked").withStyle(
                        ChatFormatting.GRAY
                    )
                )
            }

            TooltipMessage.LINKED_OTHER_DIMENSION -> {
                tooltipComponents.add(
                    Component.translatable("block.createmetalogistics.expansion_module.tooltip.linked_dimension")
                        .withStyle(
                            ChatFormatting.GRAY
                        )
                )
            }

            null -> {
                // do nothing
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }

    class InteractionMessageContext(val maxDistance: Int, val thisDistance: Int)
}