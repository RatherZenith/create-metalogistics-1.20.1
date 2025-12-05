package com.xeli.createmetalogistics.recipe

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer

class MyDeployingRecipePreset(
    heldItem: Ingredient,
    targetItem: Ingredient,
    mainOutput: ItemStack,
    val transformation: DeployingWithDataPresetTransformation
) : DeployingRecipeWithData(heldItem,
    targetItem, mainOutput
) {
    override fun getSerializer(): RecipeSerializer<*> {
        TODO("Not yet implemented")
    }

    override fun assemble(inputs: MyRecipeInput, provider: HolderLookup.Provider): ItemStack
        = transformation.mainOutput(inputs, provider)

    override fun produceSideItems(inputs: MyRecipeInput, provider: HolderLookup.Provider): List<ItemStack>
        = transformation.secondaryOutput(inputs, provider)
}