package com.xeli.createmetalogistics.recipe

import net.minecraft.advancements.Criterion
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.conditions.ICondition
import java.util.*
import kotlin.collections.LinkedHashMap


class PresetCustomDeployerRecipeBuilder: RecipeBuilder {
    private var targetItem: Ingredient? = null
    private var targetHeld: Ingredient? = null
    private var mainOutput: List<ItemStack>? = null
    private val sideOutputs = mutableListOf<List<ItemStack>>()
    private val description = mutableListOf<String>()
    private var preset: DeployingWithDataPresetTransformation? = null
    private var requiresStockLink: Boolean? = null
    private var canUseConnectedSign: Boolean? = null
    private var conditions: MutableList<ICondition> = mutableListOf()

    fun target(ingredient: Ingredient): PresetCustomDeployerRecipeBuilder {
        targetItem = ingredient
        return this
    }
    fun heldInput(ingredient: Ingredient): PresetCustomDeployerRecipeBuilder {
        targetHeld = ingredient
        return this
    }
    fun mainOutputs(ingredient: Ingredient): PresetCustomDeployerRecipeBuilder {
        mainOutput = ingredient.items.toList()
        return this
    }
    fun addSideOutput(ingredient: Ingredient): PresetCustomDeployerRecipeBuilder {
        sideOutputs.add(ingredient.items.toList())
        return this
    }
    fun addDescription(add: List<String>): PresetCustomDeployerRecipeBuilder {
        description.addAll(add)
        return this
    }
    fun setPreset(newPreset: DeployingWithDataPresetTransformation): PresetCustomDeployerRecipeBuilder {
        preset = newPreset
        return this
    }
    fun canUseStockLink(): PresetCustomDeployerRecipeBuilder {
        requiresStockLink = true
        return this
    }
    fun canUseSign(): PresetCustomDeployerRecipeBuilder {
        canUseConnectedSign = true
        return this
    }
    fun withCondition(condition: ICondition): PresetCustomDeployerRecipeBuilder {
        conditions.add(condition)
        return this
    }

    // Make the fields protected so our subclasses can use them.
    protected val criteria: MutableMap<String, Criterion<*>> = LinkedHashMap()

    protected var group: String? = null

    // It is common for constructors to accept the result item stack.

    // This method adds a criterion for the recipe advancement.
    override fun unlockedBy(name: String, criterion: Criterion<*>): PresetCustomDeployerRecipeBuilder {
        criteria[name] = criterion
        return this
    }

    // This method adds a recipe book group. If you do not want to use recipe book groups,
    // remove the this.group field and make this method no-op (i.e. return this).
    override fun group(group: String?): PresetCustomDeployerRecipeBuilder {
        return this
    }

    // Vanilla wants an Item here, not an ItemStack. You still can and should use the ItemStack
    // for serializing the recipes.
    override fun getResult(): Item {
        return mainOutput!!.first().item
    }
    fun deployingRecipeName(suffix: String? = null): String {
        val heldName = if(targetHeld!!.isSimple) {
            itemName(targetHeld!!.items.first().item)
        } else {
            "ingredient"
        }
        val targetName = if(targetItem!!.isSimple) {
            itemName(targetItem!!.items.first().item)
        } else {
            "ingredient"
        }
        if(suffix != null) {
            return "${heldName}_on_${targetName}_$suffix"
        } else {
            return "${heldName}_on_${targetName}"
        }
    }

    override fun save(output: RecipeOutput, id: ResourceLocation) {
        val recipe = PresetCustomDeployerRecipe(
            targetHeld!!,
            targetItem!!,
            mainOutput!!,
            sideOutputs,
            if (description.isNotEmpty()) {
                Optional.of(description)
            } else {
                Optional.empty()
            },
            transformation = preset!!,
            requiresStockLinkOpt = if(requiresStockLink != null) {
                Optional.of(requiresStockLink!!)
            } else {
                Optional.empty()
            },
            canUseConnectedSignOpt = if(canUseConnectedSign != null) {
                Optional.of(canUseConnectedSign!!)
            } else {
                Optional.empty()
            }
        )
        output.accept(id, recipe, null, *conditions.toTypedArray())
    }
    companion object {
        private fun itemName(itemLike: ItemLike) = BuiltInRegistries.ITEM.getKey(itemLike.asItem()).getPath()
    }
}