package com.xeli.createmetalogistics.recipe

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity
import com.xeli.createmetalogistics.integration.CustomDeployerRecipeCanBeDisplayed
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.Level
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

open class PresetCustomDeployerRecipe(
    private val recipeId: ResourceLocation,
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

    // 1.20.1's Recipe declares getId() as a plain Java method
    override fun getId(): ResourceLocation = recipeId

    // Currently unused (recipe will not show up in recipe book, can only be crafted through the recipe's transformer function)
    override fun canCraftInDimensions(p0: Int, p1: Int): Boolean = true
    override fun getResultItem(registryAccess: RegistryAccess): ItemStack = mainOutput.firstOrNull() ?: ItemStack.EMPTY
    override fun assemble(inputs: MyRecipeInput, registryAccess: RegistryAccess): ItemStack =
        transformation.bothOutputs(inputs, this, registryAccess).first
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
    open fun produceSideItems(inputs: MyRecipeInput, registryAccess: RegistryAccess): List<ItemStack> {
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
    ): Container {
        override fun getItem(index: Int): ItemStack {
            return when(index) {
                0 -> realInputStack
                1 -> realItemInHand
                else -> throw IndexOutOfBoundsException()
            }
        }

        override fun getContainerSize(): Int = 2

        override fun isEmpty(): Boolean = realInputStack.isEmpty && realItemInHand.isEmpty

        override fun removeItem(index: Int, count: Int): ItemStack = ItemStack.EMPTY

        override fun removeItemNoUpdate(index: Int): ItemStack = ItemStack.EMPTY

        override fun setItem(index: Int, stack: ItemStack) {
            // read only input
        }

        override fun setChanged() {
            // read only input
        }

        override fun stillValid(player: Player): Boolean = true

        override fun clearContent() {
            // read only input
        }
    }
}
