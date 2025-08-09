package com.xeli.createmetalogistics.block

import com.mojang.serialization.MapCodec
import com.simibubi.create.AllShapes
import com.simibubi.create.AllTags
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.content.logistics.packager.PackagerBlock
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.foundation.block.IBE
import com.xeli.createmetalogistics.blockentity.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Vec3i
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

// LogisticallyLinkedBlockItem expects the item's block to implement IBE<whatever>
class StockManifestCompilerBlock(properties: Properties) : DirectionalBlock(properties),
    IBE<StockManifestCompilerBlockEntity>, IWrenchable {
    init {
        this.registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(
            FACING,
            POWERED
        )
    }

    override fun codec(): MapCodec<out DirectionalBlock> = CODEC
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    }

    override fun getOcclusionShape(state: BlockState, level: BlockGetter, pos: BlockPos): VoxelShape {
        val shape = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
        val shape2 = Block.box(1.0, 12.0, 1.0, 15.0, 16.0, 15.0)
        return Shapes.or(shape, shape2)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        return defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)
    }

    // Block entity stuff
    override fun getBlockEntityClass(): Class<StockManifestCompilerBlockEntity> {
        return StockManifestCompilerBlockEntity::class.java
    }

    override fun getBlockEntityType(): BlockEntityType<out StockManifestCompilerBlockEntity> {
        return ModBlockEntities.stockManifestCompilerBlockEntityType.get()
    }

    // Block behavior
    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if (state.block != newState.block) {
            level.getBlockEntity(pos, ModBlockEntities.stockManifestCompilerBlockEntityType.get()).ifPresent {
                val positions = it.connectedModules.toList()
                val server = level.server
                for (modulePos in positions) {
                    val moduleState = level.getBlockState(modulePos)
                    val block = moduleState.block
                    val be = level.getBlockEntity(modulePos)
                    if (be is CompilerExpansionModuleBlockEntity) {
                        be.targetRelativePos = Vec3i.ZERO
                    }
                    if (block is CompilerExpansionModuleBlock) {
                        val moduleNewState = block.updateStateBasedOnDetectedStates(moduleState, level, be, modulePos)
                        level.setBlockAndUpdate(modulePos, moduleNewState)
                    }
                }
                /*server?.tell(
                    TickTask(server.tickCount + 1) {

                    }
                )*/
                it.drops()
                level.updateNeighbourForOutputSignal(pos, this)
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        val itemInHand = player.getItemInHand(hand)

        when {
            itemInHand.item is LogisticallyLinkedBlockItem -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            AllTags.AllItemTags.WRENCH.matches(itemInHand) -> return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        val be = getBlockEntity(level, pos)
        if (be != null) {
            if (!level.isClientSide && player is ServerPlayer) {
                if (be.behaviour.mayInteractMessage(player)) {
                    player.openMenu(SimpleMenuProvider(be, be.displayName)) {
                        it.writeBlockPos(pos)
                        it.writeEnum(be.securityPolicy)
                        it.writeInt(be.validExpansionModules().size)
                    }
                }
                player.swing(hand)
                return ItemInteractionResult.sidedSuccess(level.isClientSide)
            } else {
                player.swing(hand)
                return ItemInteractionResult.sidedSuccess(level.isClientSide)
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
    }

    fun triggerManifest(state: BlockState, level: Level, pos: BlockPos) {
        val blockEntityOptional = level.getBlockEntity(pos, ModBlockEntities.stockManifestCompilerBlockEntityType.get())
        if (blockEntityOptional.isPresent) {
            val be = blockEntityOptional.get()
            be.generateManifest(be.accurateSummary.stacksByCount)
        }
    }

    public override fun neighborChanged(
        state: BlockState, level: Level, pos: BlockPos, block: Block, fromPos: BlockPos,
        isMoving: Boolean
    ) {
        val previouslyPowered = state.getValue(PackagerBlock.POWERED)
        if (previouslyPowered == level.hasNeighborSignal(pos)) return
        level.setBlock(pos, state.cycle(PackagerBlock.POWERED), 2)
        if (!previouslyPowered) {
            triggerManifest(state, level, pos)
        }
    }

    companion object {
        private val POWERED = BlockStateProperties.POWERED

        val CODEC: MapCodec<StockManifestReaderBlock> = simpleCodec(::StockManifestReaderBlock)
    }
}