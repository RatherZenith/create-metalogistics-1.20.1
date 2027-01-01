package com.xeli.createmetalogistics.recipe

import com.simibubi.create.AllBlockEntityTypes
import com.simibubi.create.AllRecipeTypes
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import net.createmod.catnip.data.Iterate
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import java.util.*

@EventBusSubscriber
object CustomDeployerRecipeEventListener {
    @SubscribeEvent
    fun onSearchEvent(event: DeployerRecipeSearchEvent) {
        val itemTarget = event.inventory.getItem(0)
        val heldItem = event.inventory.getItem(1)
        fun DeployerRecipeSearchEvent.addOutput(priority: Int = 55, inWorldAction: () -> ItemStack) =
            addOutput(itemTarget, heldItem, priority, inWorldAction)

        // build context for the custom deployer recipes
        val deployer = event.blockEntity
        val level = deployer.level ?: return
        val recipeManager = level.recipeManager
        val input = PresetCustomDeployerRecipe.MyRecipeInput(
            itemTarget,
            heldItem,
            event.blockEntity,
            contextStockLink = Optional.of {
                deployer.connectedStockLink()
            },
            contextSign = Optional.of {
                deployer.connectedSign()
            }
        )

        // add recipe transformations as deployer recipes by using item application recipe as a wrapper
        val possibleRecipes = recipeManager.getRecipesFor(ModRecipeTypes.DEPLOYING_WITH_DATA.get(), input, level)
        for(recipe in possibleRecipes) {
            val priority = 55 +
                (if(recipe.value.requiresStockLink) 5 else 0) +
                (if(recipe.value.canUseConnectedSign) 5 else 0)
            event.addOutput(priority = priority) {
                try {
                    val (craft, sideOutputs) = recipe.value.transformation.bothOutputs(input, recipe.value, level.registryAccess())

                    for(item in sideOutputs) {
                        deployer.player.inventory.add(item)
                    }
                    return@addOutput craft
                } catch(e: Exception) {
                    LogisticsMod.LOGGER.warn(e.toString())
                    return@addOutput itemTarget
                }
            }
        }
    }

    fun DeployerRecipeSearchEvent.addOutput(
        itemTarget: ItemStack,
        heldItem: ItemStack,
        priority: Int,
        craftAndPerformInWorldAction: () -> ItemStack
    ) {
        val id = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "custom_data")
        val wrapper = ItemApplicationRecipe.Builder({ params ->
            object : ItemApplicationRecipe(AllRecipeTypes.DEPLOYING, params) {
                override fun shouldKeepHeldItem(): Boolean = true
            }
        }, id)
            .require(Ingredient.of(itemTarget))
            .require(Ingredient.of(heldItem))
            .output(Items.BARRIER)
            .build()

        // enforceNextResult required(?) for the output of the processing recipe to have components at all?
        wrapper.enforceNextResult(craftAndPerformInWorldAction)
        val holder: RecipeHolder<out Recipe<out RecipeInput>> = RecipeHolder(id, wrapper)
        this.addRecipe(
            {
                Optional.of(holder) // (recipe)
            },
            priority // (priority)
            // Sequenced assembly: 100
            // Create's recipes: 50
        )
    }

    // helper functions
    private fun BlockEntity.connectedStockLink(): PackagerLinkBlockEntity? {
        loop@ for (direction in Direction.entries) {
            val targetPos = blockPos.offset(direction.normal)
            val targetBlockState = level?.getBlockState(targetPos) ?: continue@loop
            val block = targetBlockState.block as? PackagerLinkBlock
            if (block != null) {
                val connectedDirection = PackagerLinkBlock.getConnectedDirection(targetBlockState)
                if (connectedDirection == direction) {
                    val be = AllBlockEntityTypes.PACKAGER_LINK.get(level ?: continue@loop, targetPos)
                    if (be.isEmpty) {
                        continue@loop
                    } else {
                        return be.get()
                    }
                }
            }
        }
        return null
    }

    private fun BlockEntity.connectedSign(): String? {
        loop@ for (direction in Direction.entries) {
            val blockEntity = level!!.getBlockEntity(blockPos.relative(direction)) as? SignBlockEntity ?: continue@loop
            for (front in Iterate.trueAndFalse) {
                val text = blockEntity.getText(front)
                var address = ""
                for (component in text.getMessages(false)) {
                    val string = component.string
                    if (!string.isBlank()) address += string.trim { it <= ' ' } + " "
                }
                if (!address.isBlank()) return address.trim { it <= ' ' }
            }
        }

        return null
    }
}