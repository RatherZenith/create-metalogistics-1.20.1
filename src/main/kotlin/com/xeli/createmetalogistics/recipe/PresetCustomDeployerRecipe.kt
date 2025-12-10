package com.xeli.createmetalogistics.recipe

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity
import com.xeli.createmetalogistics.integration.CustomDeployerRecipeCanBeDisplayed
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

open class PresetCustomDeployerRecipe(
    override val heldItem: Ingredient,
    override val targetItem: Ingredient,
    val mainOutput: List<ItemStack>,
    val sideOutputs: List<List<ItemStack>>,

    val descriptionAsKeys: Optional<List<String>>,
    val transformation: DeployingWithDataPresetTransformation,
    val requiresStockLinkOpt: Optional<Boolean>,
    val canUseConnectedSignOpt: Optional<Boolean>
): Recipe<PresetCustomDeployerRecipe.MyRecipeInput>, CustomDeployerRecipeCanBeDisplayed {
    val requiresStockLink = requiresStockLinkOpt.getOrNull() ?: false
    val canUseConnectedSign = canUseConnectedSignOpt.getOrNull() ?: false

    // Currently unused (recipe will not show up in recipe book, can only be crafted through the recipe's transformer function)
    override fun canCraftInDimensions(p0: Int, p1: Int): Boolean = true
    override fun getResultItem(provider: Provider): ItemStack = mainOutput.firstOrNull() ?: ItemStack.EMPTY
    override fun assemble(inputs: MyRecipeInput, provider: Provider): ItemStack = TODO()
    override fun isSpecial() = true

    // Related to recipe functionality
    override fun getType(): RecipeType<*> {
        return ModRecipeTypes.DEPLOYING_WITH_DATA.get()
    }

    override fun getSerializer(): RecipeSerializer<*> = ModRecipeTypes.PRESET_CUSTOM_DEPLOYER_SERIALIZER.get()

    override fun matches(inputs: MyRecipeInput, level: Level): Boolean {
        if(requiresStockLink && inputs.contextStockLink.isPresent) {
            if(inputs.contextStockLink.get().invoke() == null) return false
        }
        return targetItem.test(inputs.realInputStack) && heldItem.test(inputs.realItemInHand)
    }

    // assemble is intended for the main deployer output,
    // produceSideItems is intended for the deployer's drops (additional items) inventory
    open fun produceSideItems(inputs: MyRecipeInput, provider: Provider): List<ItemStack> {
        return listOf()
    }

    override fun getPossibleResultItems(): List<ItemStack> = mainOutput
    override fun getPossibleSideOutputs(): List<List<ItemStack>> = sideOutputs
    override val description: List<Component>
        get() = descriptionAsKeys.getOrNull()?.map {
            Component.translatable(it)
        } ?: super.description


    class MyRecipeInput(
        val realInputStack: ItemStack,
        val realItemInHand: ItemStack,
        val targetDeployer: DeployerBlockEntity,
        val contextStockLink: Optional<() -> PackagerLinkBlockEntity?>,
        val contextSign: Optional<() -> String?>
    ): RecipeInput {
        override fun getItem(index: Int): ItemStack {
            return when(index) {
                0 -> realInputStack
                1 -> realItemInHand
                else -> throw IndexOutOfBoundsException()
            }
        }
        override fun size(): Int = 1
    }
}

