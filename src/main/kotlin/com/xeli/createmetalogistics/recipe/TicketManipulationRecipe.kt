package com.xeli.createmetalogistics.recipe

import com.simibubi.create.content.processing.recipe.ProcessingRecipe
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo
import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level

class TicketManipulationRecipe(typeInfo: IRecipeTypeInfo) : ProcessingRecipe<SingleRecipeInput>(
    typeInfo
) {
    override fun matches(p0: SingleRecipeInput, p1: Level): Boolean {
        TODO("Not yet implemented")
    }

    override fun getMaxInputCount(): Int {
        TODO("Not yet implemented")
    }

    override fun getMaxOutputCount(): Int {
        TODO("Not yet implemented")
    }

    override fun assemble(t: SingleRecipeInput, provider: HolderLookup.Provider): ItemStack {
        return super.assemble(t, provider)
    }
}