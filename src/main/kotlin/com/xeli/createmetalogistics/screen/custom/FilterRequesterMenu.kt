package com.xeli.createmetalogistics.screen.custom

import com.simibubi.create.content.logistics.filter.FilterItemStack
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.filterrequester.ConfigureFilterRequesterPacket
import com.xeli.createmetalogistics.content.filterrequester.FilterPolicy
import com.xeli.createmetalogistics.content.filterrequester.FilterRequesterBlockEntity
import com.xeli.createmetalogistics.screen.ModMenuTypes
import com.xeli.createmetalogistics.util.playUiSound
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.component.DataComponents
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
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
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.items.SlotItemHandler
import net.neoforged.neoforge.network.PacketDistributor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

// see also:
//  com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemMenu
//  com.simibubi.create.foundation.gui.menu.GhostItemMenu

class FilterRequesterMenu(containerId: Int, inv: Inventory, blockEntity: BlockEntity) :
    AbstractContainerMenu(ModMenuTypes.FILTER_REQUESTER_MENU.get(), containerId) {
    val blockEntity: FilterRequesterBlockEntity = blockEntity as FilterRequesterBlockEntity
    private val level: Level = inv.player.level()

    constructor(containerId: Int, inv: Inventory, extraData: FriendlyByteBuf) : this(
        containerId,
        inv,
        inv.player.level().getBlockEntity(extraData.readBlockPos())!!
    )

    val ghostSlotDescription: MutableComponent = Component.translatable(
        "menu.createmetalogistics.filter_requester.input_slot"
    )

    init {
        addPlayerInventory(inv)
        addPlayerHotbar(inv)
    }

    val ghostInventory = ItemStackHandler(1)

    init {
        val filter = this.blockEntity.filterItemStack
        val fakeItemStack = if(filter == null) {
            ItemStack.EMPTY
        } else {
            filter.item()
        }
        ghostInventory.setStackInSlot(0, fakeItemStack)
    }

    val ghostSlots: List<SlotItemHandler> = buildList {
        val slotItemHandler = SlotItemHandler(ghostInventory, 0, 8, 18)
        add(slotItemHandler)
        this@FilterRequesterMenu.addSlot(slotItemHandler)
    }

    fun configureOnClose() {
        PacketDistributor.sendToServer(
            ConfigureFilterRequesterPacket(
                blockEntity.blockPos,
                filterItemStack = blockEntity.filterItemStack?.item() ?: ItemStack.EMPTY,
                amountToRequest = blockEntity.amountToRequest,
                encodedTargetAddress = blockEntity.encodedTargetAddress,
                allowPartialRequests = blockEntity.allowPartialRequests,
                filterPolicy = blockEntity.filterPolicy
            )
        )
    }

    fun scrollOnSlot(slot: SlotItemHandler, scrollX: Double, scrollY: Double): Boolean {
        val remove = scrollY < 0
        val transfer = Mth.ceil(abs(scrollY)) * (if (Screen.hasControlDown()) 10 else 1)
        if (blockEntity.filterItemStack != null) {
            val oldCount = blockEntity.amountToRequest

            val minStackSize = 1
            val maxStackSize = 256 // item.getOrDefault(DataComponents.MAX_STACK_SIZE, 64)

            val newCount = max(
                    minStackSize,
                    min(maxStackSize, if (remove) (oldCount - transfer) else (oldCount + transfer))
                )

            playUiSound(SoundEvents.WOOL_STEP, 0.75f, 1.2f)
            playUiSound(SoundEvents.BAMBOO_WOOD_STEP, 0.75f, 0.8f)

            blockEntity.amountToRequest = newCount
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
        if (clickType == ClickType.THROW) {
            return
        }
        val carriedStack = carried
        if (clickType == ClickType.CLONE) {
            if (player.isCreative && carriedStack.isEmpty) {
                val entry = blockEntity.filterItemStack
                val stackInSlot: ItemStack = (if (entry != null) entry.item() else ItemStack.EMPTY)
                    .copy()
                stackInSlot.count = stackInSlot.getOrDefault(DataComponents.MAX_STACK_SIZE, 64)
                carried = stackInSlot
                return
            }
            return
        }

        if(canUseAsFilterItem(carriedStack) || carriedStack.isEmpty) {
            val insert = if (carriedStack.isEmpty) {
                ItemStack.EMPTY
            } else {
                carriedStack.copy()
            }

            slot.set(insert.copyWithCount(1))
            blockEntity.filterItemStack = FilterItemStack.of(insert.copyWithCount(1))
        }

    }

    fun filterItemChanged(stack: ItemStack) {
        val filterItemStack = FilterItemStack.of(stack.copyWithCount(1))
        if(filterItemStack.isFilterItem) {
            blockEntity.filterItemStack = filterItemStack
        }
    }

    fun canUseAsFilterItem(stack: ItemStack): Boolean = blockEntity.canUseAsFilterItem(stack)

    fun addressChanged(newAddress: String) {
        blockEntity.encodedTargetAddress = newAddress
    }
    fun allowPartialChanged(newMode: Boolean) {
        blockEntity.allowPartialRequests = newMode
    }
    fun filterPolicyChanged(newMode: FilterPolicy) {
        blockEntity.filterPolicy = newMode
    }

    override fun clicked(slotId: Int, button: Int, clickType: ClickType, player: Player) {
        for (slot in ghostSlots) {
            val newIndex = slot.slotIndex + TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT
            if (slotId == newIndex) {
                performGhostAction(slot, slotId, button, clickType, player)
                return
            }
        }
        super.clicked(slotId, button, clickType, player)
    }

    override fun removed(player: Player) {
        super.removed(player)
        if(level.isClientSide) {
            configureOnClose()
        }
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
        private const val TE_INVENTORY_SLOT_COUNT: Int = 0 // must be the number of slots you have!
    }

    override fun quickMoveStack(playerIn: Player, pIndex: Int): ItemStack {
        // Filter requester has no "real" slots
        return ItemStack.EMPTY
        /*val sourceSlot = slots[pIndex]
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY //EMPTY_ITEM

        val sourceStack = sourceSlot.item
        val copyOfSourceStack = sourceStack.copy()

        // Check if the slot clicked is one of the vanilla container slots
        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {
            if(canUseAsFilterItem(copyOfSourceStack)) {
                ghostSlots[0].set(copyOfSourceStack)
                filterItemChanged(copyOfSourceStack)

                return ItemStack.EMPTY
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
            LogisticsMod.LOGGER.warn("Invalid slotIndex:$pIndex")
            return ItemStack.EMPTY
        }
        // If stack size == 0 (the entire stack was moved) set slot contents to null
        if (sourceStack.count == 0) {
            sourceSlot.set(ItemStack.EMPTY)
        } else {
            sourceSlot.setChanged()
        }
        sourceSlot.onTake(playerIn, sourceStack)
        return copyOfSourceStack*/
    }

    override fun stillValid(player: Player): Boolean {
        return stillValid(
            ContainerLevelAccess.create(level, blockEntity.blockPos),
            player, ModBlocks.filterRequesterBlock.get()
        )
    }

    private fun addPlayerInventory(playerInventory: Inventory) {
        val imageHeight = 178
        val inventoryMarginTop = imageHeight - 82 // normally 84
        for (i in 0..2) {
            for (l in 0..8) {
                this.addSlot(Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, inventoryMarginTop + i * 18))
            }
        }
    }

    private fun addPlayerHotbar(playerInventory: Inventory) {
        val imageHeight = 178
        val inventoryMarginTop = imageHeight - 82 // normally 84
        for (i in 0..8) {
            this.addSlot(Slot(playerInventory, i, 8 + i * 18, inventoryMarginTop + 58))
        }
    }
}