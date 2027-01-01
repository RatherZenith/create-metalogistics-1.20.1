package com.xeli.createmetalogistics.recipe

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer

class PresetCustomDeployerRecipeSerializer: RecipeSerializer<PresetCustomDeployerRecipe> {
    val CODEC = RecordCodecBuilder.mapCodec {
        it.group(
            Ingredient.CODEC
                .fieldOf("heldItem")
                .forGetter(PresetCustomDeployerRecipe::heldItem),
            Ingredient.CODEC
                .fieldOf("targetItem")
                .forGetter(PresetCustomDeployerRecipe::targetItem),
            ItemStack.SIMPLE_ITEM_CODEC
                .listOf()
                .fieldOf("mainOutput")
                .forGetter(PresetCustomDeployerRecipe::mainOutput),
            ItemStack.SIMPLE_ITEM_CODEC
                .listOf()
                .listOf()
                .fieldOf("sideOutputs")
                .forGetter(PresetCustomDeployerRecipe::sideOutputs),
            Codec.STRING
                .listOf()
                .optionalFieldOf("descriptionAsKeys")
                .forGetter(PresetCustomDeployerRecipe::descriptionAsKeys),
            StringRepresentable.fromEnum { DeployingWithDataPresetTransformation.entries.toTypedArray() }
                .fieldOf("transformation")
                .forGetter(PresetCustomDeployerRecipe::transformation),
            Codec.BOOL
                .optionalFieldOf("requiresStockLink")
                .forGetter(PresetCustomDeployerRecipe::requiresStockLinkOpt),
            Codec.BOOL
                .optionalFieldOf("canUseConnectedSign")
                .forGetter(PresetCustomDeployerRecipe::canUseConnectedSignOpt)
        ).apply(it, ::PresetCustomDeployerRecipe)
    }


    val OPTIONAL_LIST_STRING_STREAM_CODEC // : StreamCodec<out ByteBuf, Optional<java.util.List<String>>>
     = ByteBufCodecs.optional(ByteBufCodecs.fromCodec(Codec.STRING).apply(ByteBufCodecs.list()))


    val STREAM_CODEC = object : StreamCodec<RegistryFriendlyByteBuf, PresetCustomDeployerRecipe> {
        private val OPTIONAL_BOOL_KOTLIN
            = ByteBufCodecs.optional(ByteBufCodecs.BOOL)
        private val LIST_LIST_ITEM_STACK
            = ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list())
        override fun decode(buf: RegistryFriendlyByteBuf): PresetCustomDeployerRecipe {
            return PresetCustomDeployerRecipe(
                Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                ItemStack.LIST_STREAM_CODEC.decode(buf),
                LIST_LIST_ITEM_STACK.decode(buf),
                OPTIONAL_LIST_STRING_STREAM_CODEC.decode(buf),
                DeployingWithDataPresetTransformation.ID_STREAM_CODEC.decode(buf),
                OPTIONAL_BOOL_KOTLIN.decode(buf),
                OPTIONAL_BOOL_KOTLIN.decode(buf)
            )
        }

        override fun encode(buf: RegistryFriendlyByteBuf, recipe: PresetCustomDeployerRecipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.heldItem)
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.targetItem)
            ItemStack.LIST_STREAM_CODEC.encode(buf, recipe.mainOutput)
            LIST_LIST_ITEM_STACK.encode(buf, recipe.sideOutputs)
            OPTIONAL_LIST_STRING_STREAM_CODEC.encode(buf, recipe.descriptionAsKeys)
            DeployingWithDataPresetTransformation.ID_STREAM_CODEC.encode(buf, recipe.transformation)
            OPTIONAL_BOOL_KOTLIN.encode(buf, recipe.requiresStockLinkOpt)
            OPTIONAL_BOOL_KOTLIN.encode(buf, recipe.canUseConnectedSignOpt)
        }

    }

    override fun codec(): MapCodec<PresetCustomDeployerRecipe> = CODEC

    override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, PresetCustomDeployerRecipe> = STREAM_CODEC
}