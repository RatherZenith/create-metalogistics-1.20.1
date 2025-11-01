package com.xeli.createmetalogistics.recipe

import com.simibubi.create.*
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.box.PackageItem
import com.simibubi.create.content.logistics.filter.FilterItemStack
import com.simibubi.create.content.logistics.packagerLink.*
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.util.*
import net.createmod.catnip.data.Iterate
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import java.util.*
import com.xeli.createmetalogistics.component.ModDataComponents.MANIFEST as MANIFEST_DATA
import com.xeli.createmetalogistics.component.ModDataComponents.TICKET as TICKET_DATA

// Provides interactions for the deployer when the deployer is holding a filter, and facing a ticket/manifest.
// (One of the major "meta-logistics" features - being able to manipulate and transfer item information through factory automation processes)
/*
    Planned:

    Empty Filter (+ deployer has a stock link) on ticket -> Subtract non-available items from ticket and insert those into a side ticket
    Filter (or Attribute filter, or Package filter) on ticket ->  
    Filter (or Attribute filter, or Package filter) on manifest -> Keep whitelisted items, move the rest into a side manifest (which can be discarded)

    Logistically Linked Block (stock ticker, link, compiler, reader, etc) on manifest -> Convert the whole contents of the manifest into a ticket;
        if the block (item) is linked to a network, then the requestNetworkOwnerId will be derived from that network
    Andesite funnel on ticket/manifest -> Subtract one item from ticket and insert into a side ticket
    Brass funnel -> Subtract one stack (up to 64) of an item and insert into a side ticket
    Brass tunnel on ticket/manifest -> Subtract one type of item from ticket and insert into a side ticket

    For consideration:
    Manifest on manifest -> Remove entries from the held manifest and insert into the target manifest up to the byte limit;
        combine entries where possible;
    Ticket on ticket -> Combine entries of the tickets (up to a limit of 9x items);
        combine entries where possible
    Clipboard/Book with materials checklist on Ticket -> Replace contents of the ticket with any missing items in the checklist
*/

@EventBusSubscriber
object CustomDeployerRecipeEventListener {
    fun BlockEntity.connectedStockLink(): PackagerLinkBlockEntity? {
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

    fun BlockEntity.connectedSign(): String? {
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

    fun List<BigItemStack>.filter(
        level: Level,
        filterItem: FilterItemStack
    ): Pair<List<BigItemStack>, List<BigItemStack>> = partition {
        filterItem.test(level, it.stack)
    }

    fun List<BigItemStack>.takeOne(): Pair<List<BigItemStack>, List<BigItemStack>> = when {
        isEmpty() -> this to listOf()
        this[0].count == 1 -> {
            drop(1) to take(1)
        }

        else -> Pair(
            toMutableList().also {
                it[0] = BigItemStack(it[0].stack, it[0].count - 1)
            },
            listOf(BigItemStack(this[0].stack, 1))
        )
    }

    fun List<BigItemStack>.takeOneStack(): Pair<List<BigItemStack>, List<BigItemStack>> {
        val firstStackSize = (this[0].stack.get(DataComponents.MAX_STACK_SIZE) ?: 64)
        return when {
            isEmpty() -> this to listOf()
            this[0].count <= firstStackSize -> {
                drop(1) to take(1)
            }

            else -> Pair(
                toMutableList().also {
                    it[0] = BigItemStack(it[0].stack, it[0].count - firstStackSize)
                },
                listOf(BigItemStack(this[0].stack, firstStackSize))
            )
        }
    }

    fun List<BigItemStack>.takeOneType(): Pair<List<BigItemStack>, List<BigItemStack>> = drop(1) to take(1)

    fun TicketData.filterHasInNetwork(network: LogisticallyLinkedBehaviour): Pair<List<BigItemStack>, List<BigItemStack>> {
        val summary = LogisticsManager.getSummaryOfNetwork(network.freqId, true)
        val itemsCanBeTaken = mutableListOf<BigItemStack>()
        val remainder = mutableListOf<BigItemStack>()
        for (item in list) {
            val count = summary.getCountOf(item.stack)
            if (count >= item.count) {
                itemsCanBeTaken.add(item)
            } else if (count > 0) {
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
        fun DeployerRecipeSearchEvent.addOutput(inWorldAction: () -> ItemStack) =
            addOutput(itemTarget, heldItem, itemTarget, inWorldAction)

        if (itemTarget.has(TICKET_DATA)) {
            val packagerLink = event.blockEntity.connectedStockLink()
            when {
                heldItem.`is`(AllItems.FILTER) && packagerLink != null -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(TICKET_DATA)!!.filterHasInNetwork(packagerLink.behaviour)
                    })
                }

                heldItem.`is`(AllItems.FILTER) || heldItem.`is`(AllItems.ATTRIBUTE_FILTER) || heldItem.`is`(AllItems.PACKAGE_FILTER) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(TICKET_DATA)!!.list.filter(event.blockEntity.level!!, FilterItemStack.of(heldItem))
                    })
                }

                heldItem.`is`(AllBlocks.ANDESITE_FUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(TICKET_DATA)!!.list.takeOne()
                    })
                }

                heldItem.`is`(AllBlocks.BRASS_FUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(TICKET_DATA)!!.list.takeOneStack()
                    })
                }

                heldItem.`is`(AllBlocks.BRASS_TUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitTicket) {
                        it.get(TICKET_DATA)!!.list.takeOneType()
                    })
                }
            }
        }

        if (PackageItem.isPackage(itemTarget)) {
            when {
                heldItem.`is`(Items.NAME_TAG) -> {
                    val customName = heldItem.get(DataComponents.CUSTOM_NAME)?.string ?: ""
                    event.addOutput {
                        heldItem.copy().also {
                            PackageItem.addAddress(it, customName)
                        }
                    }
                }
            }
        }

        if (itemTarget.has(MANIFEST_DATA)) {
            when {
                heldItem.`is`(AllItems.FILTER) || heldItem.`is`(AllItems.ATTRIBUTE_FILTER) || heldItem.`is`(AllItems.PACKAGE_FILTER) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitManifest) {
                        it.get(MANIFEST_DATA)!!.list.filter(event.blockEntity.level!!, FilterItemStack.of(heldItem))
                    })
                }

                heldItem.`is`(AllBlocks.ANDESITE_FUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitManifest) {
                        it.get(MANIFEST_DATA)!!.list.takeOne()
                    })
                }

                heldItem.`is`(AllBlocks.BRASS_FUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitManifest) {
                        it.get(MANIFEST_DATA)!!.list.takeOneStack()
                    })
                }

                heldItem.`is`(AllBlocks.BRASS_TUNNEL.asItem()) -> {
                    event.addOutput(bySplitting(event.blockEntity, itemTarget, ::splitManifest) {
                        it.get(MANIFEST_DATA)!!.list.takeOneType()
                    })
                }

                heldItem.item is LogisticallyLinkedBlockItem -> {
                    val network = LogisticallyLinkedBlockItem.networkFromStack(heldItem)
                    val ownerId = if (network != null) {
                        Create.LOGISTICS.logisticsNetworks[network]?.owner
                    } else {
                        null
                    }
                    val signContents = event.blockEntity.connectedSign() ?: ""
                    event.addOutput {
                        val manifestData = itemTarget.get(MANIFEST_DATA)
                        ItemStack(ModItems.ticketItem.asItem(), 1).also {
                            it.set(
                                TICKET_DATA,
                                TicketData(
                                    manifestData!!.list,
                                    signContents,
                                    manifestData.originNetworkId,
                                    Optional.ofNullable(ownerId)
                                )
                            )
                        }
                    }
                }
            }
        }

        if (itemTarget.has(AllDataComponents.CLIPBOARD_CONTENT)) {
            if(heldItem.`is`(ModItems.ticketCrateBlockItem)) {
                val network = LogisticallyLinkedBlockItem.networkFromStack(heldItem)
                val ownerId = if (network != null) {
                    Create.LOGISTICS.logisticsNetworks[network]?.owner
                } else {
                    null
                }
                val signContents = event.blockEntity.connectedSign() ?: ""
                event.addOutput {
                    val items = requestedItemsFromClipboard(itemTarget)
                    val modifiedClipboard = itemTarget.copy()
                    clearRequestedItemsFromClipboard(modifiedClipboard)
                    if(items.isNotEmpty()) {
                        val ticket = ItemStack(ModItems.ticketItem.asItem(), 1).also {
                            it.set(
                                TICKET_DATA,
                                TicketData(
                                    items,
                                    signContents,
                                    Optional.empty(),
                                    Optional.ofNullable(ownerId)
                                )
                            )
                        }

                        event.blockEntity.player.inventory.add(ticket)
                    }
                    return@addOutput modifiedClipboard
                }
            }
        }
    }

    fun DeployerRecipeSearchEvent.addOutput(
        itemTarget: ItemStack,
        heldItem: ItemStack,
        outputItemPlaceholder: ItemStack,
        craftAndPerformInWorldAction: () -> ItemStack
    ) {
        // Optional<out RecipeHolder<out Recipe<out RecipeInput>>>
        val id = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "custom_data")
        val recipe = ItemApplicationRecipe.Builder({ params ->
            object : ItemApplicationRecipe(AllRecipeTypes.DEPLOYING, params) {
                /*
                doesn't work
                override fun getRollableResults(): MutableList<ProcessingOutput> {
                    val returnItemStack = craftAndPerformInWorldAction()
                    return mutableListOf(ProcessingOutput(returnItemStack, 1.0f))
                }

                override fun getResultItem(provider: HolderLookup.Provider): ItemStack {
                    return craftAndPerformInWorldAction()
                }
                override fun assemble(t: RecipeWrapper, provider: HolderLookup.Provider): ItemStack {
                    return craftAndPerformInWorldAction()
                }*/
                override fun shouldKeepHeldItem(): Boolean = true
            }
        }, id)
            .require(Ingredient.of(itemTarget))
            .require(Ingredient.of(heldItem))
            .output(Items.BARRIER)
            .build()

        // enforceNextResult required(?) for the output of the processing recipe to have components at all?
        recipe.enforceNextResult(craftAndPerformInWorldAction)
        val holder: RecipeHolder<out Recipe<out RecipeInput>> = RecipeHolder(id, recipe)
        this.addRecipe(
            {
                Optional.of(holder) // (recipe)
            },
            55 // (priority)
            // Sequenced assembly: 100
            // Create's recipes: 50
        )
    }
}