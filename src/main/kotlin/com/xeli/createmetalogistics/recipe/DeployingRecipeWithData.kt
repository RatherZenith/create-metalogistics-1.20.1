package com.xeli.createmetalogistics.recipe

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.NonNullList
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

abstract class DeployingRecipeWithData(
    val heldItem: Ingredient,
    val targetItem: Ingredient,
    val mainOutput: ItemStack,

    val description: List<Component> = emptyList()
): Recipe<DeployingRecipeWithData.MyRecipeInput> {

    override fun canCraftInDimensions(p0: Int, p1: Int): Boolean = false

    override fun getResultItem(provider: Provider): ItemStack {
        return mainOutput
    }

    override fun matches(inputs: MyRecipeInput, level: Level): Boolean {
        return targetItem.test(inputs.realInputStack) && heldItem.test(inputs.realItemInHand)
    }

    // assemble is intended for the main deployer output,
    // produceSideItems is intended for the deployer's drops (additional items) inventory
    override fun assemble(inputs: MyRecipeInput, provider: Provider): ItemStack {
        return mainOutput
    }
    open fun produceSideItems(inputs: MyRecipeInput, provider: Provider): List<ItemStack> {
        return listOf()
    }

    fun getPossibleSideItems(): List<Ingredient> = listOf()
    fun getPossibleResultItems(): Ingredient = Ingredient.of(mainOutput)

    override fun getType(): RecipeType<*> {
        return ModRecipeTypes.DEPLOYING_WITH_DATA.get()
    }

    override fun isSpecial() = true

    class MyRecipeInput(
        val realInputStack: ItemStack,
        val realItemInHand: ItemStack,
        val targetDeployer: DeployerBlockEntity
    ): RecipeInput {
        override fun getItem(index: Int): ItemStack {
            return when(index) {
                0 -> realInputStack
                1 -> realItemInHand
                else -> throw IndexOutOfBoundsException()
            }
        }
        override fun size(): Int {
            TODO("Not yet implemented")
        }
    }
}

object ModRecipeTypes {
    val RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, LogisticsMod.MODID)

    val DEPLOYING_WITH_DATA = RECIPE_TYPES.register("deploying_with_data", Supplier {
        RecipeType.simple<DeployingRecipeWithData>(ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "deploying_with_data"))
    })
}