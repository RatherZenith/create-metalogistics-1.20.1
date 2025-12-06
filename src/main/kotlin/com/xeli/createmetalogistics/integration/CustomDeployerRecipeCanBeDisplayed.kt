package com.xeli.createmetalogistics.integration

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient

interface CustomDeployerRecipeCanBeDisplayed {
    val targetItem: Ingredient
    val heldItem: Ingredient

    fun getPossibleResultItems(): List<ItemStack>
    fun getPossibleSideOutputs(): List<List<ItemStack>>
    val description: List<Component>
        get() = listOf()
}