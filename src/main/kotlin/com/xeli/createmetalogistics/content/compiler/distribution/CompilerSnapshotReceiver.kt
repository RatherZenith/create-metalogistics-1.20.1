package com.xeli.createmetalogistics.content.compiler.distribution

import com.simibubi.create.content.logistics.BigItemStack
import com.xeli.createmetalogistics.component.ManifestData
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.set
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.world.item.ItemStack
import java.util.*

class CompilerSnapshotReceiver(
    val be: StockManifestCompilerBlockEntity,
    val sizeOfFun: (BigItemStack) -> Int,
    override val capacity: Int,
    val originFrequency: UUID,
    val originOwnerId: Optional<UUID>
) : SnapshotReceiver<BigItemStack> {
    override val BigItemStack.sizeOf: Int
        get() = sizeOfFun(this)

    override fun consumeItems(
        items: List<BigItemStack>,
        startIndex: Int,
        stopIndex: Int
    ): SnapshotReceiver.ConsumptionResult<BigItemStack> {
        val (data, result) = generateSingleManifest(items, startIndex, stopIndex)

        val itemStack = ItemStack(ModItems.manifestItem.get())
        itemStack.set(
            ModDataComponents.MANIFEST,
            ManifestData(
                list = data.list,
                sourceSize = data.sourceSize,
                originNetworkId = Optional.of(originFrequency),
                sourceRangeStart = Optional.of(data.slice.first),
                sourceRangeEnd = Optional.of(data.slice.second),
                originNetworkOwnerId = originOwnerId
            )
        )
        be.level?.server?.execute {
            be.inventory.setStackInSlot(0, itemStack)
            be.playGenerateManifestSound()
        }
        be.setChanged()

        return result
    }
}
