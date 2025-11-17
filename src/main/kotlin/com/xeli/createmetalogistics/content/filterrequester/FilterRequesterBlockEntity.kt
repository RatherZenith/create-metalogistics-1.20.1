package com.xeli.createmetalogistics.content.filterrequester

import com.simibubi.create.AllSoundEvents
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.filter.FilterItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.packagerLink.WiFiParticle
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.screen.custom.FilterRequesterMenu
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import net.createmod.catnip.platform.CatnipServices
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import ru.zznty.create_factory_abstractions.generic.support.GenericOrder
import ru.zznty.create_factory_abstractions.generic.support.GenericLogisticsManager

// writing a new class that behaves similarly to redstone requester block entity
// (see: com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity)
// however - instead of a programmed request, it uses a filter, internally, and requests up to
// X of the filter programmed item
class FilterRequesterBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.filterRequesterBlockEntity.get(),
    pos,
    state
), MenuProvider {
    // configurable block state
    var filterItemStack: FilterItemStack? = null
    var filterPolicy: FilterPolicy = FilterPolicy.ANY_TYPE
    var amountToRequest: Int = 1
    var allowPartialRequests: Boolean = false
    var encodedTargetAddress: String = ""

    // other block state
    var lastRequestSucceeded: Boolean = false
    protected var redstonePowered: Boolean = false


    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)
        registries.nbtCtx {
            tag.get("filterItemStack").runIfPresent(ItemStack.OPTIONAL_CODEC) {
                if(!it.isEmpty) {
                    filterItemStack = FilterItemStack.of(it)
                } else {
                    filterItemStack = null
                }
            }
            filterPolicy = FilterPolicy.entries[tag.getInt("filterPolicy")]
            amountToRequest = tag.getInt("amountToRequest")
            allowPartialRequests = tag.getBoolean("allowPartialRequests")
            encodedTargetAddress = tag.getString("encodedTargetAddress")

            lastRequestSucceeded = tag.getBoolean("lastRequestSucceeded")
            redstonePowered = tag.getBoolean("redstonePowered")
        }
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)
        registries.nbtCtx {
            tag.store("filterItemStack", ItemStack.OPTIONAL_CODEC, filterItemStack?.item() ?: ItemStack.EMPTY)
            tag.putInt("filterPolicy", filterPolicy.ordinal)
            tag.putInt("amountToRequest", amountToRequest)
            tag.putBoolean("allowPartialRequests", allowPartialRequests)
            tag.putString("encodedTargetAddress", encodedTargetAddress)

            tag.putBoolean("lastRequestSucceeded", lastRequestSucceeded)
            tag.putBoolean("redstonePowered", redstonePowered)
        }
    }

    // Block functionality
    fun onRedstonePowerChanged() {
        val hasNeighborSignal = level!!.hasNeighborSignal(worldPosition)
        if (redstonePowered == hasNeighborSignal) return

        lastRequestSucceeded = false
        if (hasNeighborSignal) triggerRequest()

        redstonePowered = hasNeighborSignal
        notifyUpdate()
    }

    fun triggerRequest() {
        if(filterItemStack == null || filterItemStack?.isEmpty == true || amountToRequest <= 0) {
            return failRequest()
        }
        val filter = filterItemStack as FilterItemStack

        val summary = accurateSummary
        val matchEntire = summary.getStacksMatching {
            filter.test(level, it)
        }.firstOrNull {
            it.count >= amountToRequest
        }
        if (matchEntire != null) {
            return tryRequest(listOf(
                BigItemStack(matchEntire.stack, amountToRequest)
            ))
        }
        when (filterPolicy) {
            FilterPolicy.ANY_TYPE -> {
                var itemCount = 0
                val stacksToOrder = mutableListOf<BigItemStack>()

                // build a list of (multiple) item stacks that match, up to the count requested
                loop@ for (stack in summary.getStacksMatching {filter.test(level, it)} ) {
                    val remaining = amountToRequest - itemCount
                    val amountToAdd = if(stack.count > remaining) {
                        remaining
                    } else {
                        stack.count
                    }
                    stacksToOrder.add(BigItemStack(stack.stack, amountToAdd))
                    itemCount += amountToAdd
                    if(itemCount >= amountToRequest) {
                        break@loop
                    }
                }
                when {
                    itemCount == 0 -> failRequest()
                    !allowPartialRequests
                        && itemCount < amountToRequest -> failRequest()
                    else -> {
                        tryRequest(stacksToOrder)
                    }
                }
            }
            FilterPolicy.ONE_TYPE -> {
                if(allowPartialRequests) {
                    // get the first item stack that matches
                    val matchAny = summary.getStacksMatching {
                        filter.test(level, it)
                    }.firstOrNull() ?: return failRequest()

                    tryRequest(listOf(
                        BigItemStack(matchAny.stack, amountToRequest)
                    ))
                }
            }
        }
    }

    private fun tryRequest(stacks: List<BigItemStack>) {
        // filter requesters can't perform recipes anyways, so there's no reason
        // to bother with recipes
        LogisticsMod.LOGGER.info("Filter Requester ordering $stacks")
        val order = GenericOrder.of(PackageOrderWithCrafts.simple(stacks))
        GenericLogisticsManager.broadcastPackageRequest(
            this.behaviour.freqId,
            LogisticallyLinkedBehaviour.RequestType.REDSTONE,
            order,
            null,
            encodedTargetAddress
        )
        if (level is ServerLevel) {
            CatnipServices.NETWORK.sendToClientsAround(
                level as ServerLevel,
                worldPosition,
                32.0,
                FilterRequesterEffectPacket(worldPosition, true)
            )
        }
    }

    private fun failRequest() {
        if (level is ServerLevel) {
            CatnipServices.NETWORK.sendToClientsAround(
                level as ServerLevel,
                worldPosition,
                32.0,
                FilterRequesterEffectPacket(worldPosition, false)
            )
        }
    }

    private inline fun InventorySummary.getStacksMatching(crossinline filter: (ItemStack) -> Boolean): Sequence<BigItemStack> =
        sequence {
            for (stack in this@getStacksMatching.stacks) {
                if (filter(stack.stack)) {
                    yield(stack)
                }
            }
        }

    // Menu provider methods
    override fun createMenu(i: Int, inventory: Inventory, player: Player): AbstractContainerMenu {
        return FilterRequesterMenu(
            i,
            inventory,
            this
        )
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.filter_requester")
    }

    // Related methods
    fun playerTryConfigure(
        player: Player,
        filterItemStack: ItemStack,
        amountToRequest: Int,
        encodedTargetAddress: String,
        allowPartialRequests: Boolean,
        filterPolicy: FilterPolicy
    ) {
        if(player.canInteractWithBlock(blockPos, 4.0)) {
            if(behaviour.mayInteractMessage(player)) {
                this.filterItemStack = FilterItemStack.of(filterItemStack)
                this.amountToRequest = amountToRequest
                this.encodedTargetAddress = encodedTargetAddress
                this.allowPartialRequests = allowPartialRequests
                this.filterPolicy = filterPolicy
                setChanged()
            }
        }
    }

    fun canUseAsFilterItem(stack: ItemStack): Boolean {
        return FilterItemStack.of(stack).isFilterItem
    }

    fun playEffect(success: Boolean) {
        val vec3 = Vec3.atCenterOf(worldPosition)
        if (success) {
            AllSoundEvents.CONFIRM.playAt(level, worldPosition, 0.5f, 1.5f, false)
            AllSoundEvents.STOCK_LINK.playAt(level, worldPosition, 1.0f, 1.0f, false)
            level!!.addParticle(WiFiParticle.Data(), vec3.x, vec3.y, vec3.z, 1.0, 1.0, 1.0)
        } else {
            AllSoundEvents.DENY.playAt(level, worldPosition, 0.5f, 1f, false)
            level!!.addParticle(ParticleTypes.ENCHANTED_HIT, vec3.x, vec3.y + 1, vec3.z, 0.0, 0.0, 0.0)
        }
    }
}