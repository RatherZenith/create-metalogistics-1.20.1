package com.xeli.createmetalogistics.screen.custom

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.network.AcceptancePolicyEditPacket
import com.xeli.createmetalogistics.network.SecurityPolicyEditPacket
import com.xeli.createmetalogistics.screen.ModMenuTypes
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.neoforge.items.SlotItemHandler
import net.neoforged.neoforge.network.PacketDistributor


class CompilerMenu(
    containerId: Int,
    inv: Inventory,
    blockEntity: BlockEntity,
    val initialMode: StockManifestCompilerBlockEntity.SecurityPolicy,
    val initialAcceptanceMode: StockManifestCompilerBlockEntity.AcceptancePolicy,
    val connectedCount: Int
) :
    AbstractContainerMenu(ModMenuTypes.COMPILER_MENU.get(), containerId) {
    val blockEntity: StockManifestCompilerBlockEntity = blockEntity as StockManifestCompilerBlockEntity
    private val level: Level = inv.player.level()

    constructor(containerId: Int, inv: Inventory, extraData: FriendlyByteBuf) : this(
        containerId,
        inv,
        inv.player.level().getBlockEntity(extraData.readBlockPos())!!,
        extraData.readEnum(StockManifestCompilerBlockEntity.SecurityPolicy::class.java),
        extraData.readEnum(StockManifestCompilerBlockEntity.AcceptancePolicy::class.java),
        extraData.readInt()
    )

    fun editMode(newMode: StockManifestCompilerBlockEntity.SecurityPolicy) {
        PacketDistributor.sendToServer(SecurityPolicyEditPacket(blockEntity.blockPos, newMode))
    }
    fun editMode(newMode: StockManifestCompilerBlockEntity.AcceptancePolicy) {
        PacketDistributor.sendToServer(AcceptancePolicyEditPacket(blockEntity.blockPos, newMode))
    }

    val inputSlot: SlotItemHandler
    val inputSlotDescription: MutableComponent = Component.translatable("menu.createmetalogistics.stock_manifest_compiler.input_slot")
    val outputSlot: SlotItemHandler
    val outputSlotDescription: MutableComponent = Component.translatable("menu.createmetalogistics.stock_manifest_compiler.output_slot")

    init {
        addPlayerInventory(inv)
        addPlayerHotbar(inv)

        this.addSlot(
            SlotItemHandler(this.blockEntity.inventory, 0, 8, 18)
                .also { outputSlot = it })
        this.addSlot(
            SlotItemHandler(this.blockEntity.inventory, 1, 26, 18)
                .also { inputSlot = it })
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
        private const val TE_INVENTORY_SLOT_COUNT: Int = 2 // must be the number of slots you have!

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
            player, ModBlocks.stockManifestCompilerBlock.get()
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