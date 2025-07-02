package com.xeli.createmetalogistics.blockentity

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour
import com.xeli.createmetalogistics.MyConfig
import com.xeli.createmetalogistics.block.CompilerExpansionModuleBlock
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.screen.custom.ExpansionModuleMenu
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.world.Containers
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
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

class CompilerExpansionModuleBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
    ModBlockEntities.compilerExpansionModuleBlockEntityType.get(),
    pos,
    state
), MenuProvider {
    var targetRelativePos: Vec3i = Vec3i.ZERO
    public val inventory: ItemStackHandler = object : ItemStackHandler(2) {
        override fun extractItem(slot: Int, amount: Int, simulate: Boolean): ItemStack {
            if (slot != 0) return ItemStack.EMPTY
            return super.extractItem(slot, amount, simulate).also {
                if(!simulate) {
                    onContentsChanged(0)
                }
            }
        }

        override fun isItemValid(slot: Int, stack: ItemStack): Boolean {
            if(slot == 0) {
                return stack.`is`(ModItems.manifestItem)
            }
            return stack.`is`(ModItems.ticketItem)
        }

        override fun insertItem(slot: Int, stack: ItemStack, simulate: Boolean): ItemStack {
            if (stack.isEmpty) return ItemStack.EMPTY
            if (!isItemValid(slot, stack)) return stack
            if(slot != 1) return stack
            val target = findCompilerBlockEntity()
            if (!simulate && target != null) {
                // accept items
                if(stack.`is`(ModItems.ticketItem)) {
                    target.makeRequest(stack.get(ModDataComponents.TICKET)!!)
                }
                onContentsChanged(slot)

            }
            return stack.copyWithCount(stack.count - 1)
        }

        override fun setStackInSlot(slot: Int, stack: ItemStack) {
            if(slot == 1) {
                val target = findCompilerBlockEntity()
                if(stack.`is`(ModItems.ticketItem) && target != null) {
                    target.makeRequest(stack.get(ModDataComponents.TICKET)!!)
                }
            } else if(slot == 0) {
                super.setStackInSlot(slot, stack)
            }
        }

        override fun onContentsChanged(slot: Int) {
            setChanged()
            if (!level!!.isClientSide()) {

                val blockState = level!!.getBlockState(pos)
                val block = blockState.block
                if(block is CompilerExpansionModuleBlock) {
                    level!!.setBlockAndUpdate(
                        pos,
                        block.updateStateBasedOnDetectedStates(
                            blockState,
                            level!!,
                            this@CompilerExpansionModuleBlockEntity,
                            pos
                        )
                    )
                }
            }
        }
    }

    fun drops() {
        val inv = SimpleContainer(inventory.slots)
        for (i in 0 until inventory.slots) {
            inv.setItem(i, inventory.getStackInSlot(i))
        }

        Containers.dropContents(level!!, worldPosition, inv)
    }

    fun acceptManifestTrigger(itemStack: ItemStack) {
        inventory.setStackInSlot(0, itemStack)
    }

    fun findCompilerBlockEntity(): StockManifestCompilerBlockEntity? {
        val targetPos = blockPos.offset(targetRelativePos)
        return level?.getBlockEntity(targetPos) as? StockManifestCompilerBlockEntity
    }
    val behaviourOfParent: LogisticallyLinkedBehaviour?
        get() {
            return findCompilerBlockEntity()?.behaviour
        }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.get("TargetPos").runIfPresent(Vec3i.CODEC, ::targetRelativePos::set)

            inventory.deserializeNBT(registries, tag)
        }
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        with(EncoderContext(registries.createSerializationContext(NbtOps.INSTANCE))) {
            tag.store("TargetPos", Vec3i.CODEC, targetRelativePos)

            tag.put("inventory", inventory.serializeNBT(registries))
        }
    }

    fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState) {
        if(!level.isClientSide) {
            findCompilerBlockEntity()?.attachModule(this)
        }
    }
    fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState) {
        if(!level.isClientSide) {
            findCompilerBlockEntity()?.removeModule(this)
        }
    }


    override fun createMenu(i: Int, inventory: Inventory, player: Player): AbstractContainerMenu {
        val target = findCompilerBlockEntity()
        return ExpansionModuleMenu(i, inventory, this, target != null, target?.validExpansionModules()?.indexOf(this) ?: -1)
        // return CompilerMenu(i, inventory, this)
    }

    override fun getDisplayName(): Component {
        return Component.translatable("container.createmetalogistics.expansion_module")
    }

    fun maxEntries(): Int = 8000 // 8000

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
            get() = MyConfig.expansionModuleMaxDistance // MyConfig.trainStationMaxDistance
        fun isOffsetValid(level: Level, blockPos: BlockPos, offset: Vec3i): Pair<Boolean, Optional<Pair<Int, Int>>> {
            val thisDistance = max(offset.x.absoluteValue, max(offset.y.absoluteValue, offset.z.absoluteValue))
            if(thisDistance > StationChunkLoaderBlockEntity.maxDistance) {
                return Pair(
                    false,
                    Optional.of(StationChunkLoaderBlockEntity.maxDistance to thisDistance)
                )
            }
            return Pair(true, Optional.empty())
        }
    }
}

// Attachment behavior doesn't have to be perfect, it just has to behave as expected in most cases
fun StockManifestCompilerBlockEntity.attachModule(be: CompilerExpansionModuleBlockEntity) {
    if(this.connectedModules.size < MyConfig.expansionModuleMaxCount && (be.blockPos !in this.connectedModules)) {
        this.connectedModules.add(be.blockPos)
    }
}

fun StockManifestCompilerBlockEntity.removeModule(be: CompilerExpansionModuleBlockEntity) {
    this.connectedModules.remove(be.blockPos)
}