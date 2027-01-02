package com.xeli.createmetalogistics.recipe

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.TagParser
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.GsonHelper
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import java.util.Optional

class PresetCustomDeployerRecipeSerializer: RecipeSerializer<PresetCustomDeployerRecipe> {
    override fun fromJson(id: ResourceLocation, json: JsonObject): PresetCustomDeployerRecipe {
        val heldItem = Ingredient.fromJson(GsonHelper.getNonNull(json, "heldItem"))
        val targetItem = Ingredient.fromJson(GsonHelper.getNonNull(json, "targetItem"))

        val mainOutput = readItemStackList(GsonHelper.getAsJsonArray(json, "mainOutput"))
        val sideOutputs = GsonHelper.getAsJsonArray(json, "sideOutputs").map { element ->
            readItemStackList(element.asJsonArray)
        }

        val descriptionAsKeys = if (json.has("descriptionAsKeys")) {
            Optional.of(GsonHelper.getAsJsonArray(json, "descriptionAsKeys").map { it.asString })
        } else {
            Optional.empty()
        }

        val transformation = DeployingWithDataPresetTransformation.valueOf(
            GsonHelper.getAsString(json, "transformation").uppercase()
        )

        val requiresStockLink = if (json.has("requiresStockLink")) {
            Optional.of(GsonHelper.getAsBoolean(json, "requiresStockLink"))
        } else {
            Optional.empty()
        }
        val canUseConnectedSign = if (json.has("canUseConnectedSign")) {
            Optional.of(GsonHelper.getAsBoolean(json, "canUseConnectedSign"))
        } else {
            Optional.empty()
        }

        return PresetCustomDeployerRecipe(
            id,
            heldItem,
            targetItem,
            mainOutput,
            sideOutputs,
            descriptionAsKeys,
            transformation,
            requiresStockLink,
            canUseConnectedSign
        )
    }

    override fun fromNetwork(id: ResourceLocation, buf: FriendlyByteBuf): PresetCustomDeployerRecipe {
        val heldItem = Ingredient.fromNetwork(buf)
        val targetItem = Ingredient.fromNetwork(buf)

        val mainOutput = readItemStackList(buf)
        val sideOutputs = List(buf.readVarInt()) { readItemStackList(buf) }

        val descriptionAsKeys = if (buf.readBoolean()) {
            Optional.of(List(buf.readVarInt()) { buf.readUtf() })
        } else {
            Optional.empty()
        }

        val transformation = DeployingWithDataPresetTransformation.values()[buf.readVarInt()]

        val requiresStockLink = if (buf.readBoolean()) Optional.of(buf.readBoolean()) else Optional.empty()
        val canUseConnectedSign = if (buf.readBoolean()) Optional.of(buf.readBoolean()) else Optional.empty()

        return PresetCustomDeployerRecipe(
            id,
            heldItem,
            targetItem,
            mainOutput,
            sideOutputs,
            descriptionAsKeys,
            transformation,
            requiresStockLink,
            canUseConnectedSign
        )
    }

    override fun toNetwork(buf: FriendlyByteBuf, recipe: PresetCustomDeployerRecipe) {
        recipe.heldItem.toNetwork(buf)
        recipe.targetItem.toNetwork(buf)

        writeItemStackList(buf, recipe.mainOutput)
        buf.writeVarInt(recipe.sideOutputs.size)
        for (sideOutput in recipe.sideOutputs) {
            writeItemStackList(buf, sideOutput)
        }

        val description = recipe.descriptionAsKeys
        buf.writeBoolean(description.isPresent)
        if (description.isPresent) {
            buf.writeVarInt(description.get().size)
            for (key in description.get()) {
                buf.writeUtf(key)
            }
        }

        buf.writeVarInt(recipe.transformation.ordinal)

        buf.writeBoolean(recipe.requiresStockLinkOpt.isPresent)
        if (recipe.requiresStockLinkOpt.isPresent) {
            buf.writeBoolean(recipe.requiresStockLinkOpt.get())
        }
        buf.writeBoolean(recipe.canUseConnectedSignOpt.isPresent)
        if (recipe.canUseConnectedSignOpt.isPresent) {
            buf.writeBoolean(recipe.canUseConnectedSignOpt.get())
        }
    }

    companion object {
        private fun readItemStackList(array: JsonArray): List<ItemStack> =
            array.map { readItemStack(it) }

        private fun readItemStack(element: JsonElement): ItemStack {
            if (element.isJsonPrimitive) {
                return ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation(element.asString)))
            }
            val obj = element.asJsonObject
            val item = BuiltInRegistries.ITEM.get(ResourceLocation(GsonHelper.getAsString(obj, "item")))
            val stack = ItemStack(item, GsonHelper.getAsInt(obj, "count", 1))
            if (obj.has("nbt")) {
                stack.tag = TagParser.parseTag(GsonHelper.getAsString(obj, "nbt"))
            }
            return stack
        }

        private fun readItemStackList(buf: FriendlyByteBuf): List<ItemStack> =
            List(buf.readVarInt()) { buf.readItem() }

        private fun writeItemStackList(buf: FriendlyByteBuf, stacks: List<ItemStack>) {
            buf.writeVarInt(stacks.size)
            for (stack in stacks) {
                buf.writeItem(stack)
            }
        }
    }
}
