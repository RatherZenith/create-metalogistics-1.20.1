package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import net.minecraft.core.Direction
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.neoforged.neoforge.client.model.generators.ConfiguredModel
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder
import net.neoforged.neoforge.common.data.ExistingFileHelper

class ModBlockStateProvider(output: PackOutput, fileHelper: ExistingFileHelper) : BlockStateProvider(output, LogisticsMod.MODID, fileHelper) {
    private fun blockResourceLocation(name: String) = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, name)

    fun Direction.Rotation(): Int = when (this) {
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
                    builder.rotationY(facing.Rotation())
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

    fun VariantBlockStateBuilder.forProperties(mapper: java.util.function.Function<BlockState, Array<out ConfiguredModel>>, vararg properties: Property<*>): VariantBlockStateBuilder {
        val allProperties = this.owner.stateDefinition.possibleStates.first().properties
        val propertiesToExclude = allProperties - properties
        return this.forAllStatesExcept(mapper, *(propertiesToExclude.toTypedArray()))
    }

    override fun registerStatesAndModels() {
        createRotatableBlock(
            ModBlocks.stockManifestReaderBlock.get(),
            model = blockResourceLocation("block/stock_manifest_reader")
        )
        itemModels().simpleBlockItem(ModBlocks.stockManifestReaderBlock.get())
        createRotatableBlock(
            ModBlocks.stockManifestCompilerBlock.get(),
            model = blockResourceLocation("block/stock_manifest_compiler")
        )
        itemModels().simpleBlockItem(ModBlocks.stockManifestCompilerBlock.get())
        simpleBlock(ModBlocks.stationChunkLoader.get())
        itemModels().simpleBlockItem(ModBlocks.stationChunkLoader.get())
    }
}