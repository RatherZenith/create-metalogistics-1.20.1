package com.xeli.createmetalogistics.recipe

import com.simibubi.create.*
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.filter.FilterItem
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.items.wrapper.RecipeWrapper
import java.util.*

// Provides interactions for the deployer when the deployer is holding a filter, and facing a ticket/manifest.
// (One of the major "meta-logistics" features - being able to manipulate and transfer item information through factory automation processes)
/*
    Planned:

    Empty Filter (+ deployer has a stock link) on ticket -> Subtract non-available items from ticket and insert those into a side ticket
    Filter (or Attribute filter, or Package filter) on ticket -> Keep whitelisted items, move the rest of the items into a side ticket
    Filter (or Attribute filter, or Package filter) on manifest -> Keep whitelisted items, move the rest into a side manifest (which can be discarded)

    For consideration:

    Logistically Linked Block (stock ticker, link, compiler, reader, etc) on manifest -> Convert the whole contents of the manifest into a ticket;
        if the block (item) is linked to a network, then the requestNetworkOwnerId will be derived from that network
    Andesite tunnel on ticket/manifest -> Subtract one item from ticket and insert into a side ticket
    Brass tunnel on ticket/manifest -> Subtract one type of item from ticket and insert into a side ticket
    Manifest on manifest -> Remove entries from the held manifest and insert into the target manifest up to the byte limit;
        combine entries where possible;
*/

object CustomDataDeployerRecipes {
    fun BlockEntity.connectedStockLink(): PackagerLinkBlockEntity? {
        loop@ for (direction in Direction.entries) {
            val targetPos = blockPos.offset(direction.normal)
            val targetBlockState = level?.getBlockState(targetPos) ?: continue@loop
            val block = targetBlockState.block as? PackagerLinkBlock
            if(block != null) {
                val connectedDirection = PackagerLinkBlock.getConnectedDirection(targetBlockState)
                if(connectedDirection == direction.opposite) {
                    val be = AllBlockEntityTypes.PACKAGER_LINK.get(level ?: continue@loop, targetPos)
                    if(be.isEmpty) {
                        continue@loop
                    } else {
                        return be.get()
                    }
                }
            }
        }
        return null
    }

    fun TicketData.filter(filterItem: ItemStack): Pair<List<BigItemStack>, List<BigItemStack>> = list.partition {
        FilterItem.testDirect(filterItem, it.stack, false)
    }
    fun ManifestData.filter(filterItem: ItemStack): Pair<List<BigItemStack>, List<BigItemStack>> = list.partition {
        FilterItem.testDirect(filterItem, it.stack, false)
    }

    fun TicketData.filterHasInNetwork(network: LogisticallyLinkedBehaviour): Pair<List<BigItemStack>, List<BigItemStack>> {
        val summary = LogisticsManager.getSummaryOfNetwork(network.freqId, true)
        val itemsCanBeTaken = mutableListOf<BigItemStack>()
        val remainder = mutableListOf<BigItemStack>()
        for(item in list) {
            val count = summary.getCountOf(item.stack)
            if(count >= item.count) {
                itemsCanBeTaken.add(item)
            } else if(count > 0) {
                itemsCanBeTaken.add(BigItemStack(item.stack, count))
                remainder.add(BigItemStack(item.stack, item.count - count))
            } else {
                remainder.add(item)
            }
        }
        return Pair(itemsCanBeTaken, remainder)
    }


    @SubscribeEvent
    fun onSearchEvent(event: DeployerRecipeSearchEvent) {
        val itemTarget = event.inventory.getItem(0)
        val heldItem = event.inventory.getItem(1)
        fun DeployerRecipeSearchEvent.addOutput(inWorldAction: () -> ItemStack) = addOutput(itemTarget, heldItem, itemTarget, inWorldAction)
        fun split(): () -> ItemStack = {
            TODO()
        }

        if(itemTarget.has(ModDataComponents.TICKET)) {
            when {
                heldItem.`is`(AllItems.FILTER) && !heldItem.has(AllDataComponents.FILTER_ITEMS) -> {
                    val packagerLink = event.blockEntity.connectedStockLink() ?: return
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(ModDataComponents.TICKET)!!.filterHasInNetwork(packagerLink.behaviour)
                    })
                }
                heldItem.`is`(AllItems.FILTER) || heldItem.`is`(AllItems.ATTRIBUTE_FILTER) || heldItem.`is`(AllItems.PACKAGE_FILTER) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(ModDataComponents.TICKET)!!.filter(heldItem)
                    })
                }
            }
        }

        if(itemTarget.has(ModDataComponents.MANIFEST)) {
            when {
                heldItem.`is`(AllItems.FILTER) || heldItem.`is`(AllItems.ATTRIBUTE_FILTER) || heldItem.`is`(AllItems.PACKAGE_FILTER) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitManifest) {
                        it.get(ModDataComponents.MANIFEST)!!.filter(heldItem)
                    })
                }
            }
        }
    }

    fun DeployerRecipeSearchEvent.addOutput(itemTarget: ItemStack, heldItem: ItemStack, outputItemPlaceholder: ItemStack, inWorldAction: () -> ItemStack) {
        // Optional<out RecipeHolder<out Recipe<out RecipeInput>>>
        val recipe = ProcessingRecipeBuilder({ params -> object : ItemApplicationRecipe(AllRecipeTypes.DEPLOYING, params) {
            override fun assemble(t: RecipeWrapper, provider: HolderLookup.Provider): ItemStack {
                return inWorldAction()
            }
        } }, ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "custom_data"))
            .require(Ingredient.of(itemTarget))
            .require(Ingredient.of(heldItem))
            .output(outputItemPlaceholder)
            .build()
        val holder: RecipeHolder<out Recipe<out RecipeInput>> = RecipeHolder(recipe.id, recipe)
        this.addRecipe({
            Optional.of(holder)
        }, 55)
    }
}