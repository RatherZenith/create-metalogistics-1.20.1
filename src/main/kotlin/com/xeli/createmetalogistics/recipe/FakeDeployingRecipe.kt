package com.xeli.createmetalogistics.recipe

import com.simibubi.create.AllBlocks
import com.simibubi.create.AllItems
import com.simibubi.create.AllTags.AllItemTags
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.LogisticsMod.Companion.translation
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

class FakeDeployingRecipe(
    val heldItem: Ingredient,
    val targetItem: Ingredient,

    val mainOutput: Ingredient,
    val sideOutput: List<Ingredient> = emptyList(),

    val description: List<Component> = emptyList()
) {
    companion object {
        private val RECIPES = DeferredRegister.create(LogisticsMod.FAKE_DEPLOYING_RECIPE_REGISTRY, LogisticsMod.MODID)

        val TICKET_WITH_FILTER_AND_STOCK_LINK = RECIPES.register("ticket_1", Supplier {
            FakeDeployingRecipe(
                heldItem = Ingredient.of(AllItems.FILTER),
                targetItem = Ingredient.of(ModItems.ticketItem),
                mainOutput = Ingredient.of(ModItems.ticketItem),
                sideOutput = listOf(Ingredient.of(ModItems.ticketItem.toStack())),
                description = listOf(translation("jei.deploying.ticket_with_filter_and_stock_link"))
            )
        })
        val TICKET_FROM_MANIFEST = RECIPES.register("ticket_from_manifest", Supplier {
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
            FakeDeployingRecipe(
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
                FakeDeployingRecipe(
                    heldItem = Ingredient.of(AllItems.FILTER, AllItems.ATTRIBUTE_FILTER, AllItems.PACKAGE_FILTER),
                    targetItem = Ingredient.of(itemLike),
                    mainOutput = Ingredient.of(itemLike),
                    sideOutput = listOf(Ingredient.of(itemLike)),
                    description = listOf(translation("jei.deploying.filters"))
                )
            })
            val DEPLOYING_WITH_FUNNEL = RECIPES.register("${itemName}_andesite_funnel", Supplier {
                FakeDeployingRecipe(
                    heldItem = Ingredient.of(AllBlocks.ANDESITE_FUNNEL),
                    targetItem = Ingredient.of(itemLike),
                    mainOutput = Ingredient.of(itemLike),
                    sideOutput = listOf(Ingredient.of(itemLike)),
                    description = listOf(translation("jei.deploying.andesite_funnel"))
                )
            })
            val DEPLOYING_WITH_FUNNEL_2 = RECIPES.register("${itemName}_brass_funnel", Supplier {
                FakeDeployingRecipe(
                    heldItem = Ingredient.of(AllBlocks.BRASS_FUNNEL),
                    targetItem = Ingredient.of(itemLike),
                    mainOutput = Ingredient.of(itemLike),
                    sideOutput = listOf(Ingredient.of(itemLike)),
                    description = listOf(translation("jei.deploying.brass_funnel"))
                )
            })
            val DEPLOYING_WITH_TUNNEL = RECIPES.register("${itemName}_brass_tunnel", Supplier {
                FakeDeployingRecipe(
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
            FakeDeployingRecipe(
                heldItem = Ingredient.of(Items.NAME_TAG),
                targetItem = Ingredient.of(AllItemTags.PACKAGES.tag),
                mainOutput = Ingredient.of(AllItemTags.PACKAGES.tag),
                description = listOf(translation("jei.deploying.name_tag"))
            )
        })

        val TICKET_CRATE_WITH_CLIPBOARD = RECIPES.register("ticket_crate_on_clipboard", Supplier {
            FakeDeployingRecipe(
                heldItem = Ingredient.of(ModItems.ticketCrateBlockItem),
                targetItem = Ingredient.of(AllBlocks.CLIPBOARD.asItem()),
                mainOutput = Ingredient.of(AllBlocks.CLIPBOARD.asItem()),
                sideOutput = listOf(Ingredient.of(ModItems.ticketItem.asItem())),
                description = listOf(translation("jei.deploying.ticket_crate_on_clipboard"))
            )
        })

        fun register(bus: IEventBus) {
            RECIPES.register(bus)
        }
    }

    override fun toString(): String {
        return "FakeDeployingRecipe(heldItem=$heldItem, targetItem=$targetItem, mainOutput=$mainOutput, sideOutput=$sideOutput, description=$description)"
    }
}