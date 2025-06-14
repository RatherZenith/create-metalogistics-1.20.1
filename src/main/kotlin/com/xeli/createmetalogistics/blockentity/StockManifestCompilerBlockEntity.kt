package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.AllSoundEvents
import com.simibubi.create.Create
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.packagerLink.GlobalLogisticsManager
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.block.ModBlocks
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.item.ManifestItem
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.ownerOptional
import net.minecraft.client.resources.sounds.Sound
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.core.UUIDUtil
import net.minecraft.core.component.DataComponentType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

class StockManifestCompilerBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
    pos,
    state
) {
    private var summary: InventorySummary = InventorySummary()
    private var storedTickets: MutableList<TicketData> = mutableListOf()
    private var inventory: ItemStackHandler = object : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate)
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (slot != 1) return stack
            if (!stack.`is`(ModItems.ticketItem)) return stack
            if (!simulate) {
                LogisticsMod.LOGGER.info("Accepting ticket")
                makeRequest(stack.get(ModDataComponents.TICKET)!!)
            }
            return stack.copyWithCount(stack.count - 1)
            // return super.insertItem(slot, stack, simulate)
        }

        override fun onContentsChanged(slot: Int) {
            setChanged()
            if (!level!!.isClientSide()) {
                level!!.sendBlockUpdated(blockPos, blockState, blockState, 3)
            }
        }
    }

    override fun read(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.read(tag, registries, clientPacket)

        securityPolicy = SecurityPolicy.entries[tag.getInt("SecurityPolicy")]
        inventory.deserializeNBT(registries, tag)
        cooldown = tag.getInt("cooldown")
    }

    override fun write(tag: CompoundTag, registries: HolderLookup.Provider, clientPacket: Boolean) {
        super.write(tag, registries, clientPacket)

        // registries.createSerializationContext(NbtOps.INSTANCE)
        tag.putInt("SecurityPolicy", securityPolicy.ordinal)
        tag.put("inventory", inventory.serializeNBT(registries))
        tag.putInt("cooldown", cooldown)
    }

    private var cooldown: Int = 0
    // TODO: Add a way to configure security policy to the compiler's menu screen
    private var securityPolicy = SecurityPolicy.SAME_ORIGIN

    override fun tick() {
        super.tick()
        if(cooldown > 10 && cooldown <= 30) {
            level?.playSound(null, blockPos, SoundEvent.createFixedRangeEvent(
                AllSoundEvents.SCROLL_VALUE.id,
                12.0f
            ), SoundSource.BLOCKS, 0.2f, level!!.random.nextFloat() * 1f + 0.5f)
            level?.playSound(null, blockPos, SoundEvent.createFixedRangeEvent(
                SoundEvents.CALCITE_HIT.location,
                12.0f
            ), SoundSource.BLOCKS, 0.15f, level!!.random.nextFloat() * 1.95f)
        }
        if(cooldown == 1) {
            level?.playSound(null, blockPos, SoundEvent.createFixedRangeEvent(
                AllSoundEvents.DESK_BELL_USE.id,
                8.0f
            ), SoundSource.BLOCKS, 0.6f, 1.0f)
        }
        if(cooldown <= 0) {
            return
        }
        cooldown--
    }


    private fun numberOfConnectedExpanderBlocks(): Int {
        // search for connected expander blocks
        val searchQueue = mutableSetOf<BlockPos>(blockPos)
        val exclude = mutableSetOf<BlockPos>(blockPos)
        while (searchQueue.size > 0) {
            val current = searchQueue.first()
            searchQueue.remove(current)
            for (direction in Direction.entries) {
                val next = current.offset(direction.normal)
                if (next !in exclude && level!!.getBlockState(next).`is`(ModBlocks.compilerExpanderBlock)) {
                    searchQueue.add(next)
                    exclude.add(next)
                }
            }
        }
        return exclude.size
    }

    private fun <T> ItemStack.erase(holder: DeferredHolder<DataComponentType<*>, DataComponentType<T>>): ItemStack =
        copy().also {
            it.set<T>(holder, null)
        }
    private fun removeMetadata(stack: BigItemStack): BigItemStack = when {
        // remove metadata from items when necessary - i.e. from tickets and manifests, to avoid
        // including their data inside manifests when they're stored in a network
        stack.stack.get(ModDataComponents.TICKET) != null -> {
            BigItemStack(
                stack.stack.erase(ModDataComponents.TICKET),
                stack.count
            )
        }
        stack.stack.get(ModDataComponents.MANIFEST) != null -> {
            BigItemStack(
                stack.stack.erase(ModDataComponents.MANIFEST),
                stack.count
            )
        }

        else -> stack
    }

    fun maxEntries() = 8000 // min(100 + numberOfConnectedExpanderBlocks() * 100, 8000)

    public fun generateManifest(summary: List<BigItemStack>): Boolean {
        if(cooldown > 0) {
            return false
        }

        val limitedRequests = summary.take(maxEntries())
            .also {
                LogisticsMod.LOGGER.info("Compiler entries: $it")
            }
            .map (::removeMetadata)
            .let {
                ManifestItem.takeFromSourceUntil(it, maxEntries()) {
                    max(ManifestItem.nbtSize(it.stack.save(level!!.registryAccess())).toDouble() / 128, 1.0).toInt()
                }
            }

        val itemStack = ItemStack(ModItems.manifestItem.get())
        itemStack.set(
            ModDataComponents.MANIFEST, ManifestData(
                list = limitedRequests,
                sourceSize = summary.size,
                originNetworkId = Optional.of(behaviour.freqId)
            )
        )

        inventory.setStackInSlot(0, itemStack)
        cooldown = 80

        return true
    }

    enum class SecurityPolicy(val requiresOwner: Boolean = false, val requiresOrigin: Boolean = false) {
        // For security, players can set 1 of 4 modes;
        // SAME_OWNER means that if the compiler is on a locked network, the ticket must come from a network that's locked
        // and has the same owner
        // SAME_ORIGIN means that the ticket must come from a manifest created by a compiler from this network
        // (i.e. it can't be spoofed by a ticket made by somebody else, and it can't be substituted)

        ANY(),
        SAME_OWNER(requiresOwner = true),
        SAME_ORIGIN(requiresOrigin = true),
        SAME_OWNER_SAME_ORIGIN(requiresOwner = true, requiresOrigin = true);

        fun canTicketMakeRequest(compiler: StockManifestCompilerBlockEntity, ticketData: TicketData): Boolean {
            if(requiresOwner) {
                val owner = compiler.behaviour.ownerOptional
                if(owner.isPresent && owner != ticketData.requestNetworkOwnerId) {
                    return false
                }
            }
            if(requiresOrigin) {
                val originFrequencyId = compiler.behaviour.freqId
                if(originFrequencyId != ticketData.originNetworkId.getOrNull()) {
                    return false
                }
            }
            return true
        }
        open fun getDescription(): Component = TODO("Not yet implemented")
        open fun getName(): Component = TODO("Not yet implemented")
    }

    fun makeRequest(ticketData: TicketData) {
        if(!securityPolicy.canTicketMakeRequest(this, ticketData)) {
            // Make failure sound
            level?.playSound(null, blockPos, com.simibubi.create.AllSoundEvents.DENY.mainEvent, SoundSource.BLOCKS, 0.5f, 1.0f)
            // com.simibubi.create.AllSoundEvents.DENY.playAt(level, worldPosition, 0.5f, 1.0f, false)
            return
        }
        val order = PackageOrderWithCrafts.simple(ticketData.list)
        this.broadcastPackageRequest(
            LogisticallyLinkedBehaviour.RequestType.REDSTONE,
            order,
            null,
            ticketData.packageAddress
        )
        // Make success sound
        level?.playSound(null, blockPos, com.simibubi.create.AllSoundEvents.STOCK_LINK.mainEvent, SoundSource.BLOCKS, 1.0f, 1.0f)
        // com.simibubi.create.AllSoundEvents.STOCK_LINK.playAt(level, worldPosition, 1.0f, 1.0f, false);
        // Make success particles
        // ...
    }

    companion object {
        fun registerCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
                { be, d ->
                    be.inventory
                }
            )
        }
    }
}
