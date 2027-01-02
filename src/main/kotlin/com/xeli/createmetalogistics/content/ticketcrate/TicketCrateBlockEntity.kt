package com.xeli.createmetalogistics.content.ticketcrate

import com.xeli.createmetalogistics.util.canInteractWithBlock
import com.simibubi.create.content.logistics.BigItemStack
import com.simibubi.create.content.logistics.packager.InventorySummary
import com.simibubi.create.content.logistics.stockTicker.StockCheckingBlockEntity
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.TicketData
import com.xeli.createmetalogistics.component.set
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.TicketCrateMenu
import com.xeli.createmetalogistics.util.clearRequestedItemsFromClipboard
import com.xeli.createmetalogistics.util.hasClipboardContent
import com.xeli.createmetalogistics.util.ownerOptional
import com.xeli.createmetalogistics.util.requestedItemsFromClipboard
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.Containers
import net.minecraft.world.InteractionHand
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraftforge.common.capabilities.Capability
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.util.LazyOptional
import net.minecraftforge.items.IItemHandler
import net.minecraftforge.items.ItemStackHandler
import ru.zznty.create_factory_abstractions.api.generic.AbstractionsCapabilities
import ru.zznty.create_factory_abstractions.api.generic.capability.GenericInventory
import java.util.*

// Ticket crate BE:
/*
    Store 9 types of items, associated quantities, (up to) 9 forwarding addresses (strings)
    Items are represented by "ghost" slots, ticket slots are real but for all intents and purposes should
        behave as infinite ticket sources
    Empty slots may accept a ticket (similar to how a creative crate can accept items), which does nothing
 */

class TicketCrateBlockEntity(pos: BlockPos, state: BlockState) : StockCheckingBlockEntity(
    ModBlockEntities.ticketCrateBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    private val size = 9
    var storedTickets: MutableList<Optional<PartialTicketItemEntry>> =
        MutableList(size) {
            Optional.empty<PartialTicketItemEntry>()
        }

    var defaultAddress = ""
    var inventory: ItemStackHandler = BottomlessTicketItemHandler()

    private val inventoryCap: LazyOptional<IItemHandler> = LazyOptional.of { inventory }
    private val genericInventoryCap: LazyOptional<GenericInventory> = LazyOptional.of { inventory as GenericInventory }

    // (Smart) Block entity methods
    override fun read(tag: CompoundTag, clientPacket: Boolean) {
        super.read(tag, clientPacket)

        if (tag.contains("StoredTickets", Tag.TAG_LIST.toInt())) {
            val listTag = tag.getList("StoredTickets", Tag.TAG_COMPOUND.toInt())
            storedTickets = listTag.map { element ->
                val compound = element as CompoundTag
                if (compound.contains("entry")) {
                    Optional.of(PartialTicketItemEntry.read(compound.getCompound("entry")))
                } else {
                    Optional.empty<PartialTicketItemEntry>()
                }
            }.toMutableList()
        }
        if (tag.contains("DefaultAddress")) {
            defaultAddress = tag.getString("DefaultAddress")
        }
    }

    override fun write(tag: CompoundTag, clientPacket: Boolean) {
        super.write(tag, clientPacket)

        val listTag = ListTag()
        for (entry in storedTickets) {
            val compound = CompoundTag()
            if (entry.isPresent) {
                compound.put("entry", entry.get().write())
            }
            listTag.add(compound)
        }
        tag.put("StoredTickets", listTag)
        tag.putString("DefaultAddress", defaultAddress)
    }

    override fun invalidate() {
        super.invalidate()
        invalidateCaps()
    }

    override fun <T> getCapability(cap: Capability<T>, side: Direction?): LazyOptional<T> {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return inventoryCap.cast()
        }
        if (cap == AbstractionsCapabilities.GENERIC_INVENTORY) {
            return genericInventoryCap.cast()
        }
        return super.getCapability(cap, side)
    }

    // Related methods
    fun drops() {
        val inv = SimpleContainer(inventory.slots)
        for (i in 0 until inventory.slots) {
            inv.setItem(i, inventory.getStackInSlot(i))
        }
        Containers.dropContents(level!!, worldPosition, inv)
    }

    // Menu provider methods
    override fun createMenu(i: Int, inventory: Inventory, player: Player): AbstractContainerMenu {
        return TicketCrateMenu(i, inventory, this)
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.ticket_crate")
    }

    // Related methods
    fun playerTrySetEntry(player: Player, slot: Int, entry: Optional<PartialTicketItemEntry>) {
        if (player.canInteractWithBlock(blockPos, 4.0)) {
            if (behaviour.mayAdministrate(player)) {
                this.storedTickets[slot] = entry
                setChanged()
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.ticket_crate.access_denied"),
                    false
                )
            }
        }
    }

    fun playerTrySetAddress(player: Player, newAddress: String) {
        if (player.canInteractWithBlock(blockPos, 4.0)) {
            if (behaviour.mayAdministrate(player)) {
                this.defaultAddress = newAddress
                setChanged()
            } else {
                player.displayClientMessage(
                    Component.translatable("message.createmetalogistics.ticket_crate.access_denied"),
                    false
                )
            }
        }
    }

    fun transferTicketToPlayer(itemInHand: ItemStack, player: Player, hand: InteractionHand, hitResult: BlockHitResult) {
        if(hasClipboardContent(itemInHand)) {

            val owner: Optional<UUID> = Optional.of(behaviour.ownerOptional)
                .orElse(Optional.of(player.uuid))

            val items = requestedItemsFromClipboard(itemInHand)
            val modifiedClipboard = itemInHand.copy().also {
                clearRequestedItemsFromClipboard(it)
            }
            if(items.isNotEmpty()) {
                val ticket = ItemStack(ModItems.ticketItem.get(), 1).also {
                    it.set(
                        ModDataComponents.TICKET,
                        TicketData(
                            items,
                            defaultAddress,
                            Optional.empty(),
                            owner
                        )
                    )
                }
                player.inventory.add(ticket)
                player.level().playSound(
                    player,
                    player.x, player.y, player.z,
                    SoundEvents.VILLAGER_WORK_LIBRARIAN,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
                )
                player.setItemInHand(hand, modifiedClipboard)
            }
            player.displayClientMessage(Component.translatable(
                "message.createmetalogistics.ticket_crate.transfer",
                items.size,
                items.sumOf { it.count }
            ), true)
        }
    }

    private inner class BottomlessTicketItemHandler : ItemStackHandler(size), InventoryHasCustomAvailableItems {
        // See also:
        //  com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity,
        //  com.simibubi.create.content.logistics.crate.BottomlessItemHandler
        private fun ticketOfSlot(slot: Int): ItemStack {
            val entry = storedTickets[slot]
            if (entry.isPresent) {
                return entry.get().toTicketItemWithNetwork(
                    behaviour,
                    defaultAddress
                )
            } else {
                return ItemStack.EMPTY
            }
        }

        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            return ticketOfSlot(slot)
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            return stack.`is`(ModItems.ticketItem.get())
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            return ItemStack.EMPTY
        }

        override fun getStackInSlot(slot: Int): ItemStack {
            return ticketOfSlot(slot)
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {

        }

        override fun transferAvailableItems(mutable: InventorySummary) {
            for(slot in 0 until size) {
                if(storedTickets[slot].isPresent) {
                    mutable.add(ticketOfSlot(slot), BigItemStack.INF)
                }
            }
        }
    }
}
