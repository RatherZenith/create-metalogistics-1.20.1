package com.xeli.createmetalogistics.datagen

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.AllTags
import com.simibubi.create.content.logistics.box.PackageItem
import com.simibubi.create.content.logistics.box.PackageStyles
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.recipe.DeployingWithDataPresetTransformation
import com.xeli.createmetalogistics.recipe.PresetCustomDeployerRecipeBuilder
import dev.khloeleclair.create.additionallogistics.common.registries.CALBlocks
import dev.khloeleclair.create.additionallogistics.common.registries.CALItems
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.conditions.ModLoadedCondition

object ModCustomDeployingRecipes {
    fun buildRecipes(output: RecipeOutput) {
        val ticketOrManifest = Ingredient.of(ModItems.ticketItem, ModItems.manifestItem)
        withBuilder(output, "filter_and_stock_link_on_ingredient") {
            heldInput(Ingredient.of(AllItems.FILTER))
            canUseStockLink()
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addDescription(listOf(
                description("ticket_with_filter_and_stock_link")
            ))
            setPreset(DeployingWithDataPresetTransformation.FILTER_HAS_IN_NETWORK)
        }

        withBuilder(output, "ticket_from_manifest") {
            val heldItems: List<ItemLike> = (
                listOf(
                    AllBlocks.STOCK_LINK,
                    AllBlocks.STOCK_TICKER,
                    AllBlocks.REDSTONE_REQUESTER,
                    AllBlocks.FACTORY_GAUGE,
                    ModItems.stockManifestCompilerBlockItem,
                    ModItems.stockManifestReaderBlockItem
                )
                    /*+ AllBlocks.TABLE_CLOTHS
                    + AllBlocks.ANDESITE_TABLE_CLOTH
                    + AllBlocks.BRASS_TABLE_CLOTH
                    + AllBlocks.COPPER_TABLE_CLOTH*/
                    + AllBlocks.TABLE_CLOTHS
            )
            heldInput(Ingredient.of(
                heldItems.map {
                    ItemStack(it)
                }.stream()
            ))
            canUseSign()
            target(Ingredient.of(ModItems.manifestItem))
            mainOutputs(Ingredient.of(ModItems.ticketItem))
            addDescription(listOf(
                description("ticket_from_manifest")
            ))
            setPreset(DeployingWithDataPresetTransformation.CONVERT_TO_TICKET)
        }
        withBuilder(output, "filters_on_ingredient") {
            val filters = Ingredient.of(AllItems.FILTER, AllItems.ATTRIBUTE_FILTER, AllItems.PACKAGE_FILTER)
            heldInput(filters)
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("filters")
            ))
            setPreset(DeployingWithDataPresetTransformation.FILTER)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.ANDESITE_FUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("andesite_funnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.BRASS_FUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("brass_funnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM_STACK)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(AllBlocks.BRASS_TUNNEL))
            target(ticketOrManifest)
            mainOutputs(ticketOrManifest)
            addSideOutput(ticketOrManifest)
            addDescription(listOf(
                description("brass_tunnel")
            ))
            setPreset(DeployingWithDataPresetTransformation.TAKE_ONE_ITEM_TYPE)
        }

        withBuilder(output) {
            val packages = Ingredient.of(
                PackageStyles.ALL_BOXES.map{ItemStack(it)}.stream()
            )
            heldInput(Ingredient.of(Items.NAME_TAG))
            target(Ingredient.of(AllTags.AllItemTags.PACKAGES.tag))
            mainOutputs(packages)
            addDescription(listOf(
                description("name_tag")
            ))
            setPreset(DeployingWithDataPresetTransformation.RENAME_PACKAGE)
        }
        withBuilder(output) {
            heldInput(Ingredient.of(ModItems.ticketCrateBlockItem))
            target(Ingredient.of(AllBlocks.CLIPBOARD))
            mainOutputs(Ingredient.of(AllBlocks.CLIPBOARD))
            canUseSign()
            addSideOutput(Ingredient.of(ModItems.ticketItem))
            addDescription(listOf(
                description("ticket_crate_on_clipboard")
            ))
            setPreset(DeployingWithDataPresetTransformation.TRANSFER_CLIPBOARD_CONTENTS)
        }

        withBuilder(output) {
            heldInput(Ingredient.of(CALBlocks.PACKAGE_EDITOR))
            target(Ingredient.of(ModItems.ticketItem))
            mainOutputs(Ingredient.of(ModItems.ticketItem))
            canUseSign()
            withCondition(
                ModLoadedCondition("createadditionallogistics")
            )
            addDescription(listOf(
                description("package_editor_on_ticket")
            ))
            setPreset(DeployingWithDataPresetTransformation.EDIT_TICKET_ADDRESS)
        }
    }
    fun description(string: String) = modId("jei.deploying.$string")
    fun modId(string: String) = "${LogisticsMod.MODID}.$string"
    private inline fun withBuilder(output: RecipeOutput, crossinline action: PresetCustomDeployerRecipeBuilder.() -> Unit) {
        val builder = PresetCustomDeployerRecipeBuilder()
        builder.action()
        val name = builder.deployingRecipeName()
        builder.save(output, name)
    }
    private inline fun withBuilder(output: RecipeOutput, id: String, crossinline action: PresetCustomDeployerRecipeBuilder.() -> Unit) {
        val builder = PresetCustomDeployerRecipeBuilder()
        builder.action()
        builder.save(output, id)
    }
    // private val RECIPES = DeferredRegister.create(LogisticsMod.FAKE_DEPLOYING_RECIPE_REGISTRY, LogisticsMod.MODID)

    /*val TICKET_WITH_FILTER_AND_STOCK_LINK = RECIPES.register("ticket_1", Supplier {
        MyPresetCustomDeployerRecipe(
            heldItem = Ingredient.of(AllItems.FILTER),
            targetItem = Ingredient.of(ModItems.ticketItem),
            mainOutput = Ingredient.of(ModItems.ticketItem),
            sideOutput = listOf(Ingredient.of(ModItems.ticketItem.toStack())),
            description = listOf(translation("jei.deploying.ticket_with_filter_and_stock_link"))
        )
    })
    val TICKET_FROM_MANIFEST = RECIPES.register("ticket_from_manifest", Supplier {
        val heldItems
        MyPresetCustomDeployerRecipe(
            heldItem = Ingredient.of(
                heldItems.map { ItemStack(it) }.stream()
            ),
            targetItem = Ingredient.of(ModItems.manifestItem),
            mainOutput = Ingredient.of(ModItems.ticketItem),
            description = listOf(translation("jei.deploying.ticket_from_manifest"))
        )
    })

    private fun filteringRecipes(itemLike: ItemLike, itemName: String) {
        val DEPLOYING_WITH_FILTERS = RECIPES.register("${itemName}_with_filters", Supplier {
            MyPresetCustomDeployerRecipe(
                heldItem = Ingredient.of(AllItems.FILTER, AllItems.ATTRIBUTE_FILTER, AllItems.PACKAGE_FILTER),
                targetItem = Ingredient.of(itemLike),
                mainOutput = Ingredient.of(itemLike),
                sideOutput = listOf(Ingredient.of(itemLike)),
                description = listOf(translation("jei.deploying.filters"))
            )
        })
        val DEPLOYING_WITH_FUNNEL = RECIPES.register("${itemName}_andesite_funnel", Supplier {
            MyPresetCustomDeployerRecipe(
                heldItem = Ingredient.of(AllBlocks.ANDESITE_FUNNEL),
                targetItem = Ingredient.of(itemLike),
                mainOutput = Ingredient.of(itemLike),
                sideOutput = listOf(Ingredient.of(itemLike)),
                description = listOf(translation("jei.deploying.andesite_funnel"))
            )
        })
        val DEPLOYING_WITH_FUNNEL_2 = RECIPES.register("${itemName}_brass_funnel", Supplier {
            MyPresetCustomDeployerRecipe(
                heldItem = Ingredient.of(AllBlocks.BRASS_FUNNEL),
                targetItem = Ingredient.of(itemLike),
                mainOutput = Ingredient.of(itemLike),
                sideOutput = listOf(Ingredient.of(itemLike)),
                description = listOf(translation("jei.deploying.brass_funnel"))
            )
        })
        val DEPLOYING_WITH_TUNNEL = RECIPES.register("${itemName}_brass_tunnel", Supplier {
            MyPresetCustomDeployerRecipe(
                heldItem = Ingredient.of(AllBlocks.BRASS_TUNNEL),
                targetItem = Ingredient.of(itemLike),
                mainOutput = Ingredient.of(itemLike),
                sideOutput = listOf(Ingredient.of(itemLike)),
                description = listOf(translation("jei.deploying.brass_tunnel"))
            )
        })
    }

    init {
        filteringRecipes(ModItems.ticketItem, "ticket")
        filteringRecipes(ModItems.manifestItem, "manifest")
    }

    val PACKAGE_RENAMING = RECIPES.register("package_rename", Supplier {
        MyPresetCustomDeployerRecipe(
            heldItem = Ingredient.of(Items.NAME_TAG),
            targetItem = Ingredient.of(AllItemTags.PACKAGES.tag),
            mainOutput = Ingredient.of(AllItemTags.PACKAGES.tag),
            description = listOf(translation("jei.deploying.name_tag"))
        )
    })

    val TICKET_CRATE_WITH_CLIPBOARD = RECIPES.register("ticket_crate_on_clipboard", Supplier {
        MyPresetCustomDeployerRecipe(
            heldItem = Ingredient.of(ModItems.ticketCrateBlockItem),
            targetItem = Ingredient.of(AllBlocks.CLIPBOARD.asItem()),
            mainOutput = Ingredient.of(AllBlocks.CLIPBOARD.asItem()),
            sideOutput = listOf(Ingredient.of(ModItems.ticketItem.asItem())),
            description = listOf(translation("jei.deploying.ticket_crate_on_clipboard"))
        )
    })

    fun register(bus: IEventBus) {
        RECIPES.register(bus)
    }*/
}