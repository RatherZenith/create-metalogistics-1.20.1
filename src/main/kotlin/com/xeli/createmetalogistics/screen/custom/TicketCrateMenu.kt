package com.xeli.createmetalogistics.screen.custom

import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.ticketcrate.PartialTicketItemEntry
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockEntity
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.network.PartialTicketItemEntryEditPacket
import com.xeli.createmetalogistics.screen.ModMenuTypes
import com.xeli.createmetalogistics.util.playUiSound
import mezz.jei.api.gui.handlers.IGhostIngredientHandler
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.component.DataComponents
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ClickType
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.IItemHandlerModifiable
import net.neoforged.neoforge.items.SlotItemHandler
import net.neoforged.neoforge.network.PacketDistributor
import java.util.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

// see also:
//  com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemMenu
//  com.simibubi.create.foundation.gui.menu.GhostItemMenu

class TicketCrateMenu(containerId: Int, inv: Inventory, blockEntity: BlockEntity) :
    AbstractContainerMenu(ModMenuTypes.TICKET_CRATE_MENU.get(), containerId)
{
    val blockEntity: TicketCrateBlockEntity = blockEntity as TicketCrateBlockEntity
    val localTicketListCopy: MutableList<Optional<PartialTicketItemEntry>> = this.blockEntity.getStoredTickets().toMutableList()
    private val level: Level = inv.player.level()

    constructor(containerId: Int, inv: Inventory, extraData: FriendlyByteBuf): this(
        containerId,
        inv,
        inv.player.level().getBlockEntity(extraData.readBlockPos())!!
    )

    val ghostSlotDescription = Component.translatable("menu.createmetalogistics.ticket_crate.input_slot")

    init {
        addPlayerInventory(inv)
        addPlayerHotbar(inv)
    }

    val outputSlots: List<SlotItemHandler> = buildList {
        for(i in 0 until 9) {
            val slotItemHandler = SlotItemHandler(this@TicketCrateMenu.blockEntity.inventory, i, 8 + 18 * i, 18 + 18 * 2)
            add(slotItemHandler)
            this@TicketCrateMenu.addSlot(slotItemHandler)
        }
    }

    val ghostInventory: IItemHandlerModifiable = object: IItemHandlerModifiable {
        override fun getSlots(): Int = 9

        override fun getStackInSlot(slot: Int): ItemStack {
            val entry = localTicketListCopy[slot]
            if(entry.isPresent) {
                return entry.get().item.stack
            } else {
                return ItemStack.EMPTY
            }
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if(!simulate) {

            }
            return stack
        }

        override fun extractItem(slot: Int, p1: Int, simulate: Boolean): ItemStack {
            return ItemStack.EMPTY
        }

        override fun getSlotLimit(slot: Int): Int = 64

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            return !stack.`is`(ModItems.ticketItem) && !stack.`is`(ModItems.manifestItem)
        }
        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            localTicketListCopy[slot]

        }
    }

    val ghostSlots: List<SlotItemHandler> = buildList {
        for(i in 0 until 9) {
            val slotItemHandler = SlotItemHandler(ghostInventory, i, 8 + 18 * i, 18)
            add(slotItemHandler)
            this@TicketCrateMenu.addSlot(slotItemHandler)
        }
    }

    fun editSlot(slot: Int, entry: Optional<PartialTicketItemEntry>) {
        PacketDistributor.sendToServer(PartialTicketItemEntryEditPacket(blockEntity.blockPos, slot, entry))
    }
    fun editSlot(slot: Int, newItemStack: ItemStack) {
        if(newItemStack.isEmpty) {
            return editSlot(slot, Optional.empty())
        }
        val entry = blockEntity.getStoredTickets()[slot]
        val newAddress = if(entry.isPresent) {
            entry.get().packageAddress
        } else {
            Optional.empty()
        }
        return editSlot(slot, Optional.of(PartialTicketItemEntry(BigItemStack(newItemStack), newAddress)))
    }
    fun scrollOnSlot(slot: SlotItemHandler, scrollX: Double, scrollY: Double): Boolean {
        val index = ghostSlots.indexOf(slot)
        val entryOptional = blockEntity.getStoredTickets()[index]

        val remove = scrollY < 0
        val transfer = Mth.ceil(abs(scrollY)) * (if (Screen.hasControlDown()) 10 else 1)
        if(entryOptional.isPresent) {
            val entry = entryOptional.get()
            val item = entry.item

            val minStackSize = 1
            val maxStackSize = 1000 // item.getOrDefault(DataComponents.MAX_STACK_SIZE, 64)

            val newCount = BigItemStack(
                item.stack,
                max(
                    minStackSize,
                    min(maxStackSize, if(remove) (item.count - transfer) else (item.count + transfer))
                )
            )

            playUiSound(SoundEvents.WOOL_STEP, 0.75f, 1.2f)
            playUiSound(SoundEvents.BAMBOO_WOOD_STEP, 0.75f, 0.8f)

            val newEntry = entry.copy(item = newCount)
            editSlot(index, Optional.of(newEntry))
            return true
        }
        return false
    }

    private fun performGhostAction(
        slot: SlotItemHandler,
        slotId: Int,
        button: Int,
        clickType: ClickType,
        player: Player
    ) {
        if(clickType == ClickType.THROW) {
            return
        }
        val carriedStack = carried
        val ghostSlotIndex = ghostSlots.indexOf(slot)
        LogisticsMod.LOGGER.info("Player $player clicked in ghost slot $ghostSlotIndex with item $carriedStack")
        if(clickType == ClickType.CLONE) {
            if (player.isCreative && carriedStack.isEmpty()) {
                val entry = blockEntity.getStoredTickets()[ghostSlotIndex]
                val stackInSlot: ItemStack = (if(entry.isPresent) entry.get().item.stack else ItemStack.EMPTY)
                    .copy()
                stackInSlot.count = stackInSlot.getOrDefault(DataComponents.MAX_STACK_SIZE, 64)
                carried = stackInSlot
                return
            }
            return
        }

        val insert = if(carriedStack.isEmpty) {
            ItemStack.EMPTY
        } else {
            carriedStack.copy()
        }

        slot.set(insert)
        LogisticsMod.LOGGER.info("Player setting stack $ghostSlotIndex in ticket crate to $insert")
        editSlot(ghostSlotIndex, insert)
    }

    override fun clicked(slotId: Int, button: Int, clickType: ClickType, player: Player) {
        LogisticsMod.LOGGER.info("Player $player clicked on slot $slotId")
        for(slot in ghostSlots) {
            val newIndex = slot.slotIndex + TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT
            if(slotId == newIndex) {
                performGhostAction(slot, slotId, button, clickType, player)
                return
            }
        }
        super.clicked(slotId, button, clickType, player)
    }


    companion object {
        private const val HOTBAR_SLOT_COUNT: Int = 9
        private const val PLAYER_INVENTORY_ROW_COUNT: Int = 3
        private const val PLAYER_INVENTORY_COLUMN_COUNT: Int = 9
        private val PLAYER_INVENTORY_SLOT_COUNT: Int = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT
        private val VANILLA_SLOT_COUNT: Int = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT
        private const val VANILLA_FIRST_SLOT_INDEX: Int = 0
        private val TE_INVENTORY_FIRST_SLOT_INDEX: Int = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT

        // THIS YOU HAVE TO DEFINE!
        private const val TE_INVENTORY_SLOT_COUNT: Int = 9 // must be the number of slots you have!
    }
    override fun quickMoveStack(playerIn: Player, pIndex: Int): ItemStack {
        val sourceSlot = slots[pIndex]
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY //EMPTY_ITEM

        val sourceStack = sourceSlot.item
        val copyOfSourceStack = sourceStack.copy()

        // Check if the slot clicked is one of the vanilla container slots
        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {
            // This is a vanilla container slot so merge the stack into the tile inventory
            if (!moveItemStackTo(
                    sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_FIRST_SLOT_INDEX
                            + TE_INVENTORY_SLOT_COUNT, false
                )
            ) {
                return ItemStack.EMPTY // EMPTY_ITEM
            }
        } else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
            // This is a TE slot so merge the stack into the players inventory
            if (!moveItemStackTo(
                    sourceStack,
                    VANILLA_FIRST_SLOT_INDEX,
                    VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT,
                    false
                )
            ) {
                return ItemStack.EMPTY
            }
        } else {
            LogisticsMod.LOGGER.info("Invalid slotIndex:$pIndex")
            return ItemStack.EMPTY
        }
        // If stack size == 0 (the entire stack was moved) set slot contents to null
        if (sourceStack.count == 0) {
            sourceSlot.set(ItemStack.EMPTY)
        } else {
            sourceSlot.setChanged()
        }
        sourceSlot.onTake(playerIn, sourceStack)
        return copyOfSourceStack
    }

    override fun stillValid(player: Player): Boolean {
        return stillValid(
            ContainerLevelAccess.create(level, blockEntity.blockPos),
            player, ModBlocks.ticketCrateBlock.get()
        )
    }

    private fun addPlayerInventory(playerInventory: Inventory) {
        for (i in 0..2) {
            for (l in 0..8) {
                this.addSlot(Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18))
            }
        }
    }

    private fun addPlayerHotbar(playerInventory: Inventory) {
        for (i in 0..8) {
            this.addSlot(Slot(playerInventory, i, 8 + i * 18, 142))
        }
    }

}