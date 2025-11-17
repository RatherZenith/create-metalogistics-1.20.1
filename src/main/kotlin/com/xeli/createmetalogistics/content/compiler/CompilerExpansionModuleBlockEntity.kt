package com.xeli.createmetalogistics.content.compiler

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.xeli.createmetalogistics.ModBlockEntities
import com.xeli.createmetalogistics.MyConfig
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.ExpansionModuleMenu
import com.xeli.createmetalogistics.util.EncoderContext.Companion.nbtCtx
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.ItemStackHandler
import java.util.*
import kotlin.math.absoluteValue
import kotlin.math.max
import net.minecraft.world.entity.player.Inventory as PlayerInventory

class CompilerExpansionModuleBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
    ModBlockEntities.compilerExpansionModuleBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    var targetRelativePos: Vec3i = Vec3i.ZERO
    val inventory: ItemStackHandler = Inventory()

    val behaviourOfParent: LogisticallyLinkedBehaviour?
        get() {
            return findCompilerBlockEntity()?.behaviour
        }

    // Block entity methods
    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        registries.nbtCtx {
            tag.get("TargetPos").runIfPresent(Vec3i.CODEC, ::targetRelativePos::set)

            inventory.deserializeNBT(registries, tag.getCompound("inventory"))
        }
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        registries.nbtCtx {
            tag.store("TargetPos", Vec3i.CODEC, targetRelativePos)

            tag.put("inventory", inventory.serializeNBT(registries))
        }
    }

    // Related methods
    fun drops() {
        val inv = SimpleContainer(inventory.slots)
        for (i in 0 until inventory.slots) {
            inv.setItem(i, inventory.getStackInSlot(i))
        }

        Containers.dropContents(level!!, worldPosition, inv)
    }

    fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState) {
        if (!level.isClientSide) {
            findCompilerBlockEntity()?.attachModule(this)
        }
    }

    fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState) {
        if (!level.isClientSide) {
            findCompilerBlockEntity()?.removeModule(this)
        }
    }

    // Menu provider methods
    override fun createMenu(i: Int, inventory: PlayerInventory, player: Player): AbstractContainerMenu {
        val target = findCompilerBlockEntity()
        return ExpansionModuleMenu(
            i,
            inventory,
            this,
            target != null,
            target?.validExpansionModules()?.indexOf(this) ?: -1
        )
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.expansion_module")
    }


    fun acceptManifestTrigger(itemStack: ItemStack) {
        inventory.setStackInSlot(0, itemStack)
        playGenerateManifestSound()
        setChanged()
    }
    fun playGenerateManifestSound() {
        level?.playSound(null, blockPos, SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.BLOCKS, 1.0f, 1.5f + level!!.random.nextFloat() * 0.5f)
    }

    fun findCompilerBlockEntity(): StockManifestCompilerBlockEntity? {
        val targetPos = blockPos.offset(targetRelativePos)
        return level?.getBlockEntity(targetPos) as? StockManifestCompilerBlockEntity
    }

    fun maxEntries(): Int = MyConfig.manifestMaxBytes

    companion object {
        fun registerCapabilities(event: RegisterCapabilitiesEvent) {
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.compilerExpansionModuleBlockEntityType.get(),
                { be, d ->
                    be.inventory
                }
            )
        }

        val maxDistance: Int
            get() = MyConfig.expansionModuleMaxDistance

        fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<ExpansionModuleBlockItem.InteractionMessageContext>> {
            val thisDistance = max(offset.x.absoluteValue, max(offset.y.absoluteValue, offset.z.absoluteValue))
            if (thisDistance > maxDistance) {
                return Pair(
                    false,
                    Optional.of(ExpansionModuleBlockItem.InteractionMessageContext(
                        maxDistance = maxDistance,
                        thisDistance = thisDistance
                    ))
                )
            }
            return Pair(true, Optional.empty())
        }

        val cooldownModifier: Double
            get() = MyConfig.expansionModuleCooldownModifier
    }

    private inner class Inventory : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate).also {
                if (!simulate) {
                    onContentsChanged(0)
                }
            }
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            if (slot == 0) {
                return stack.`is`(ModItems.manifestItem)
            }
            return stack.`is`(ModItems.ticketItem)
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (stack.isEmpty) return ItemStack.EMPTY
            if (!isItemValid(slot, stack)) return stack
            if (slot != 1) return stack
            if(level!!.isClientSide) {
                // cannot fully simulate the block's stock network (or behaviour) on the client,
                // but we want tickets to be accepted in the screen
                if(!simulate) {
                    onContentsChanged(slot)
                }
                return stack.copyWithCount(stack.count - 1)
            }
            val target = findCompilerBlockEntity()
            return target?.acceptancePolicy?.processTicketWith(
                stack = stack,
                behaviour = target.behaviour,
                sendRequest = {
                        ticketData ->
                    // To make a request from the stock network
                    if (!simulate) {
                        target.makeRequest(ticketData)
                    }
                },
                placeInOutput = {
                        ticketData ->
                    // To store a ticket in the ticket slot
                    // (using super)
                    if(!simulate) {
                        super.setStackInSlot(1, stack.copy().also {
                            it.set(ModDataComponents.TICKET, ticketData)
                        })
                        onContentsChanged(slot)
                    }
                }
            ) ?: super.insertItem(slot, stack, simulate)
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            if (slot == 1) {
                val target = findCompilerBlockEntity()
                if (stack.`is`(ModItems.ticketItem) && target != null) {
                    target.makeRequest(stack.get(ModDataComponents.TICKET)!!)
                }
            } else if (slot == 0) {
                super.setStackInSlot(slot, stack)
            }
        }

        override fun onContentsChanged(slot: Int) {
            setChanged()
            if (!level!!.isClientSide()) {

                val blockState = level!!.getBlockState(blockPos)
                val block = blockState.block
                if (block is CompilerExpansionModuleBlock) {
                    level!!.setBlockAndUpdate(
                        blockPos,
                        block.updateStateBasedOnDetectedStates(
                            blockState,
                            level!!,
                            this@CompilerExpansionModuleBlockEntity,
                            blockPos
                        )
                    )
                }
            }
        }
    }
}

