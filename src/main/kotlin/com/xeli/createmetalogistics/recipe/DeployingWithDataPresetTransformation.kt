package com.xeli.createmetalogistics.recipe

import com.simibubi.create.Create
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.box.PackageItem
import com.simibubi.create.content.logistics.filter.FilterItemStack
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.component.ModDataComponents.MANIFEST as MANIFEST_DATA
import com.xeli.createmetalogistics.component.ModDataComponents.TICKET as TICKET_DATA
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.content.filterrequester.FilterPolicy
import com.xeli.createmetalogistics.integration.CreateAdditionalLogisticsRegex
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.util.clearRequestedItemsFromClipboard
import com.xeli.createmetalogistics.util.requestedItemsFromClipboard
import io.netty.buffer.ByteBuf
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack
import java.util.*
import java.util.function.IntFunction

enum class DeployingWithDataPresetTransformation: StringRepresentable {
    FILTER_HAS_IN_NETWORK {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val network = inputs.stockNetwork
            val summary = LogisticsManager.getSummaryOfNetwork(network, true)
            return onBothManifestsAndTicketData(inputs.realInputStack) {
                list ->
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
                return@onBothManifestsAndTicketData itemsCanBeTaken to remainder
            }
        }
    },
    FILTER {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val filter = FilterItemStack.of(inputs.realItemInHand)!!
            return onBothManifestsAndTicketData(inputs.realInputStack) {
                list ->
                list.partition{ filter.test(inputs.targetDeployer.level, it.stack) }
            }
        }
    },

    TAKE_ONE_ITEM {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> = onBothManifestsAndTicketData(inputs.realInputStack) {
            list ->
            return@onBothManifestsAndTicketData when {
                list.isEmpty() -> list to listOf()
                list[0].count == 1 -> {
                    list.drop(1) to list.take(1)
                }

                else -> Pair(
                    list.toMutableList().also {
                        it[0] = BigItemStack(it[0].stack, it[0].count - 1)
                    },
                    listOf(BigItemStack(list[0].stack, 1))
                )
            }
        }
    },
    TAKE_ONE_ITEM_STACK {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> = onBothManifestsAndTicketData(inputs.realInputStack) {
                list ->
            val firstStackSize = (list[0].stack.get(DataComponents.MAX_STACK_SIZE) ?: 64)
            return@onBothManifestsAndTicketData when {
                list.isEmpty() -> list to listOf()
                list[0].count <= firstStackSize -> {
                    list.drop(1) to list.take(1)
                }

                else -> Pair(
                    list.toMutableList().also {
                        it[0] = BigItemStack(it[0].stack, it[0].count - firstStackSize)
                    },
                    listOf(BigItemStack(list[0].stack, firstStackSize))
                )
            }
        }
    },
    TAKE_ONE_ITEM_TYPE {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> = onBothManifestsAndTicketData(inputs.realInputStack) {
            list -> list.drop(1) to list.take(1)
        }
    },

    CONVERT_TO_TICKET {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val network = inputs.heldNetwork
            val ownerId = if (network != null) {
                Create.LOGISTICS.logisticsNetworks[network]?.owner
            } else {
                null
            }
            val signContents = inputs.contextSign.get().invoke() ?: ""

            val manifestData = inputs.realInputStack.get(MANIFEST_DATA)
            return ItemStack(ModItems.ticketItem.asItem(), 1).also {
                it.set(
                    TICKET_DATA,
                    TicketData(
                        manifestData!!.list,
                        signContents,
                        manifestData.originNetworkId,
                        Optional.ofNullable(ownerId)
                    )
                )
            } to listOf()
        }
    },
    EDIT_TICKET_ADDRESS {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val network = inputs.stockNetwork
            val ownerId = if (network != null) {
                Create.LOGISTICS.logisticsNetworks[network]?.owner
            } else {
                null
            }
            val originalTicketData = inputs.realInputStack.get(TICKET_DATA) ?: return inputs.realInputStack to listOf()
            val newOwnerId: Optional<UUID>
            val newOriginId: Optional<UUID>
            if(originalTicketData.requestNetworkOwnerId == Optional.ofNullable(ownerId)) {
                newOwnerId = originalTicketData.requestNetworkOwnerId
                newOriginId = originalTicketData.originNetworkId
            } else {
                newOwnerId = Optional.empty()
                newOriginId = Optional.empty()
            }
            val newAddress = try {
                CreateAdditionalLogisticsRegex().run {
                    inputs.targetDeployer.replaceString(originalTicketData.packageAddress)
                }
            } catch (e: ClassNotFoundException) {
                val exception = IllegalStateException("Create: Additional Logistics Mod could not be loaded", e)
                LogisticsMod.LOGGER.warn("$exception")
                "[ERROR EDITING ADDRESS]"
            } catch (e: Exception) {
                val exception = RuntimeException("Error replacing string", e)
                LogisticsMod.LOGGER.warn("$exception")
                "[ERROR EDITING ADDRESS]"
            }

            return inputs.realInputStack.copy().also {
                it.set(
                    TICKET_DATA,
                    originalTicketData.copy(
                        packageAddress = newAddress,
                        requestNetworkOwnerId = newOwnerId,
                        originNetworkId = newOriginId
                    )
                )
            } to listOf()
        }
    },

    RENAME_PACKAGE {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val customName = inputs.realItemInHand.get(DataComponents.CUSTOM_NAME)?.string ?: ""
            return inputs.realInputStack.copy().also {
                PackageItem.addAddress(it, customName)
            } to listOf()
        }
    },
    TRANSFER_CLIPBOARD_CONTENTS {
        override fun bothOutputs(
            inputs: PresetCustomDeployerRecipe.MyRecipeInput,
            recipe: PresetCustomDeployerRecipe,
            provider: Provider
        ): Pair<ItemStack, List<ItemStack>> {
            val network = inputs.heldNetwork
            val ownerId = if (network != null) {
                Create.LOGISTICS.logisticsNetworks[network]?.owner
            } else {
                null
            }

            val items = requestedItemsFromClipboard(inputs.realInputStack)
            val modifiedClipboard = inputs.realInputStack.copy()
            clearRequestedItemsFromClipboard(modifiedClipboard)
            if(items.isNotEmpty()) {
                val ticket = recipe.getPossibleSideOutputs().first().first().copy()
                ticket.set(
                    TICKET_DATA,
                    TicketData(
                        items,
                        inputs.signContentsOrBlank,
                        Optional.empty(),
                        Optional.ofNullable(ownerId)
                    )
                )

                return modifiedClipboard to listOf(ticket)
            } else {
                return modifiedClipboard to listOf()
            }
        }
    }
    ;

    abstract fun bothOutputs(
        inputs: PresetCustomDeployerRecipe.MyRecipeInput,
        recipe: PresetCustomDeployerRecipe,
        provider: Provider
    ): Pair<ItemStack, List<ItemStack>>

    override fun getSerializedName(): String = this.name.lowercase()

    companion object {
        inline fun onTicketData(
            stack: ItemStack,
            crossinline action: (List<BigItemStack>) -> Pair<List<BigItemStack>, List<BigItemStack>>
        ): Pair<ItemStack, List<ItemStack>> {
            val data = stack.get(TICKET_DATA)!!
            val (keepMainOutput, keepSideOutput) = action(data.list)
            return Pair(
                if(keepMainOutput.isNotEmpty()) {
                    stack.copy().also {
                        val copyData = data.copy(list = keepMainOutput)
                        it.set(TICKET_DATA, copyData)
                    }
                } else ItemStack.EMPTY,
                if(keepSideOutput.isNotEmpty()) {
                    listOf(stack.copy().also {
                        val copyData = data.copy(list = keepSideOutput)
                        it.set(TICKET_DATA, copyData)
                    })
                } else listOf()
            )
        }

        inline fun onManifestData(
            stack: ItemStack,
            crossinline action: (List<BigItemStack>) -> Pair<List<BigItemStack>, List<BigItemStack>>
        ): Pair<ItemStack, List<ItemStack>> {
            val data = stack.get(MANIFEST_DATA)!!
            val (keepMainOutput, keepSideOutput) = action(data.list)
            return Pair(
                if(keepMainOutput.isNotEmpty()) {
                    stack.copy().also {
                        val copyData = data.copy(list = keepMainOutput)
                        it.set(MANIFEST_DATA, copyData)
                    }
                } else ItemStack.EMPTY,
                if(keepSideOutput.isNotEmpty()) {
                    listOf(stack.copy().also {
                        val copyData = data.copy(list = keepSideOutput)
                        it.set(MANIFEST_DATA, copyData)
                    })
                } else listOf()
            )
        }

        inline fun onBothManifestsAndTicketData(
            stack: ItemStack,
            crossinline action: (List<BigItemStack>) -> Pair<List<BigItemStack>, List<BigItemStack>>
        ): Pair<ItemStack, List<ItemStack>> {
            if(stack.has(TICKET_DATA)) return onTicketData(stack, action)
            if(stack.has(MANIFEST_DATA)) return onManifestData(stack, action)
            return Pair(stack, listOf())
        }

        val PresetCustomDeployerRecipe.MyRecipeInput.heldNetwork: UUID?
            get() = LogisticallyLinkedBlockItem.networkFromStack(realItemInHand)
        val PresetCustomDeployerRecipe.MyRecipeInput.stockNetwork: UUID?
            get() = contextStockLink.get().invoke()?.behaviour?.freqId
        val PresetCustomDeployerRecipe.MyRecipeInput.signContentsOrBlank: String
            get() = contextSign.get().invoke() ?: ""

        val BY_ID: IntFunction<DeployingWithDataPresetTransformation> = ByIdMap.continuous(
            DeployingWithDataPresetTransformation::ordinal,
            DeployingWithDataPresetTransformation.entries.toTypedArray(),
            ByIdMap.OutOfBoundsStrategy.ZERO
        )

        val ID_STREAM_CODEC: StreamCodec<ByteBuf, DeployingWithDataPresetTransformation> = ByteBufCodecs.idMapper(
            BY_ID, DeployingWithDataPresetTransformation::ordinal
        )
    }
}