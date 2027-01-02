package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.compiler.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterBlock
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.core.Direction
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Property
import net.minecraftforge.client.model.generators.BlockStateProvider
import net.minecraftforge.client.model.generators.ConfiguredModel
import net.minecraftforge.client.model.generators.VariantBlockStateBuilder
import net.minecraftforge.common.data.ExistingFileHelper
import net.minecraftforge.registries.ForgeRegistries

class ModBlockStateProvider(output: PackOutput, fileHelper: ExistingFileHelper) :
    BlockStateProvider(output, LogisticsMod.MODID, fileHelper) {
    private fun blockResourceLocation(name: String) = ResourceLocation(LogisticsMod.MODID, name)

    fun Direction.rotation(): Int = when (this) {
        Direction.DOWN -> throw IllegalArgumentException()
        Direction.UP -> throw IllegalArgumentException()
        Direction.NORTH -> 0
        Direction.EAST -> 90
        Direction.SOUTH -> 180
        Direction.WEST -> 270
    }

    private fun createRotatableBlock(block: Block, model: ResourceLocation): VariantBlockStateBuilder {
        fun propertyHandler(blockState: BlockState): Array<out ConfiguredModel> {
            val facing = blockState.getValue(DirectionalBlock.FACING)
            val modelFile = models().getExistingFile(model)
            val builder = ConfiguredModel.builder()
                .modelFile(modelFile)
            when {
                facing.axis != Direction.Axis.Y -> {
                    builder.rotationY(facing.rotation())
                }

                facing == Direction.UP -> {
                    builder.rotationX(270)
                }

                facing == Direction.DOWN -> {
                    builder.rotationX(90)
                }
            }

            return builder.build()
        }
        return getVariantBuilder(block)
            .forProperties(::propertyHandler, DirectionalBlock.FACING)
    }

    // ?
    private fun createStaticRotatableBlock(block: Block, model: ResourceLocation): VariantBlockStateBuilder {
        fun propertyHandler(blockState: BlockState): Array<out ConfiguredModel> {
            val modelFile = models().getExistingFile(model)
            val builder = ConfiguredModel.builder()
                .modelFile(modelFile)

            return builder.build()
        }
        return getVariantBuilder(block)
            .forProperties(::propertyHandler, DirectionalBlock.FACING)
    }

    private fun createCompilerBlock(
        block: Block,
        modelOff: ResourceLocation,
        modelOn: ResourceLocation
    ): VariantBlockStateBuilder {
        fun propertyHandler(blockState: BlockState): Array<out ConfiguredModel> {
            val facing = blockState.getValue(DirectionalBlock.FACING)
            val modelFile = if (blockState.getValue(BlockStateProperties.POWERED)) {
                models().getExistingFile(modelOn)
            } else {
                models().getExistingFile(modelOff)
            }
            val builder = ConfiguredModel.builder()
                .modelFile(modelFile)
            when {
                facing.axis != Direction.Axis.Y -> {
                    builder.rotationY(facing.rotation())
                }

                facing == Direction.UP -> {
                    builder.rotationX(270)
                }

                facing == Direction.DOWN -> {
                    builder.rotationX(90)
                }
            }

            return builder.build()
        }
        return getVariantBuilder(block)
            .forProperties(::propertyHandler, DirectionalBlock.FACING, BlockStateProperties.POWERED)
    }

    private fun createRequesterBlock(
        block: Block,
        modelOff: ResourceLocation,
        modelOn: ResourceLocation
    ): VariantBlockStateBuilder {
        fun propertyHandler(blockState: BlockState): Array<out ConfiguredModel> {
            val facing = blockState.getValue(FilterRequesterBlock.AXIS)
            val modelFile = if (blockState.getValue(BlockStateProperties.POWERED)) {
                models().getExistingFile(modelOn)
            } else {
                models().getExistingFile(modelOff)
            }
            val builder = ConfiguredModel.builder()
                .modelFile(modelFile)
                .rotationY(Direction.entries.first { it.axis == facing }.rotation())

            return builder.build()
        }
        return getVariantBuilder(block)
            .forProperties(::propertyHandler, FilterRequesterBlock.AXIS, BlockStateProperties.POWERED)
    }

    private fun createExpansionModuleBlock(
        block: Block,
        modelOff: ResourceLocation,
        modelOn: ResourceLocation,
        modelFull: ResourceLocation
    ): VariantBlockStateBuilder {
        fun propertyHandler(blockState: BlockState): Array<out ConfiguredModel> {
            val facing = blockState.getValue(DirectionalBlock.FACING)
            val location = when (blockState.getValue(CompilerExpansionModuleBlock.POWERED)) {
                CompilerExpansionModuleBlock.PoweredState.FULL -> modelFull
                CompilerExpansionModuleBlock.PoweredState.ON -> modelOn
                CompilerExpansionModuleBlock.PoweredState.OFF -> modelOff
                null -> throw NullPointerException()
            }
            val modelFile = models().getExistingFile(location)

            val builder = ConfiguredModel.builder()
                .modelFile(modelFile)
            when {
                facing.axis != Direction.Axis.Y -> {
                    builder.rotationY(facing.rotation())
                }

                facing == Direction.UP -> {
                    builder.rotationX(270)
                }

                facing == Direction.DOWN -> {
                    builder.rotationX(90)
                }
            }

            return builder.build()
        }
        return getVariantBuilder(block)
            .forProperties(::propertyHandler, DirectionalBlock.FACING, CompilerExpansionModuleBlock.POWERED)
    }

    fun VariantBlockStateBuilder.forProperties(
        mapper: java.util.function.Function<BlockState, Array<out ConfiguredModel>>,
        vararg properties: Property<*>
    ): VariantBlockStateBuilder {
        val allProperties = this.owner.stateDefinition.possibleStates.first().properties
        val propertiesToExclude = allProperties - properties
        return this.forAllStatesExcept(mapper, *(propertiesToExclude.toTypedArray()))
    }

    // 1.20.1's ItemModelProvider has no simpleBlockItem, so write the block-item model by hand
    private fun blockItemModel(block: Block, model: ResourceLocation) {
        itemModels().withExistingParent(
            ForgeRegistries.BLOCKS.getKey(block).toString(),
            model
        )
    }

    override fun registerStatesAndModels() {
        createRotatableBlock(
            ModBlocks.stockManifestReaderBlock.get(),
            model = blockResourceLocation("block/stock_manifest_reader")
        )
        blockItemModel(
            ModBlocks.stockManifestReaderBlock.get(),
            blockResourceLocation("block/stock_manifest_reader")
        )
        createCompilerBlock(
            ModBlocks.stockManifestCompilerBlock.get(),
            modelOff = blockResourceLocation("block/stock_manifest_compiler"),
            modelOn = blockResourceLocation("block/stock_manifest_compiler_active")
        )
        blockItemModel(
            ModBlocks.stockManifestCompilerBlock.get(),
            blockResourceLocation("block/stock_manifest_compiler")
        )
        simpleBlock(
            ModBlocks.stationChunkLoaderBlock.get(),
            models().getExistingFile(blockResourceLocation("block/station_chunk_loader"))
        )
        blockItemModel(
            ModBlocks.stationChunkLoaderBlock.get(),
            blockResourceLocation("block/station_chunk_loader")
        )

        createExpansionModuleBlock(
            ModBlocks.compilerExpansionModuleBlock.get(),
            modelFull = blockResourceLocation("block/expansion_module_full"),
            modelOn = blockResourceLocation("block/expansion_module_on"),
            modelOff = blockResourceLocation("block/expansion_module")
        )
        blockItemModel(
            ModBlocks.compilerExpansionModuleBlock.get(),
            blockResourceLocation("block/expansion_module")
        )

        createStaticRotatableBlock(
            ModBlocks.ticketCrateBlock.get(), model =
                blockResourceLocation("block/ticket_crate")
        )
        // see: BuilderTransformers.crate
        //      and ModelGen.customItemModel
        itemModels().withExistingParent(ModItems.ticketCrateBlockItem.id.toString(), modLoc("block/ticket_crate"))

        createRequesterBlock(ModBlocks.filterRequesterBlock.get(),
            modelOff = blockResourceLocation("block/filter_requester"),
            modelOn = blockResourceLocation("block/filter_requester_powered")
        )

        blockItemModel(
            ModBlocks.filterRequesterBlock.get(),
            blockResourceLocation("block/filter_requester")
        )
    }
}
