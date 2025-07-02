package com.xeli.createmetalogistics.item

import com.simibubi.create.foundation.mixin.accessor.NbtAccounterAccessor
import com.xeli.createmetalogistics.component.ModDataComponents
import io.netty.buffer.Unpooled
import net.minecraft.ChatFormatting
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import kotlin.math.min

class ManifestItem(settings: Properties): Item(settings) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        stack.get(ModDataComponents.MANIFEST)?.let {
            manifestData ->
            if(manifestData.sourceRangeStart.isPresent && manifestData.sourceRangeEnd.isPresent && (manifestData.sourceRangeStart.get() != 0 || manifestData.sourceRangeEnd.get() != manifestData.sourceSize)) {
                    tooltipComponents.add(Component.translatable(
                        "item.createmetalogistics.manifest.tooltip1_slice",
                        manifestData.list.size,
                        manifestData.sourceSize,
                        manifestData.sourceRangeStart.get() + 1,
                        manifestData.sourceRangeEnd.get()
                        ))
            } else {
                tooltipComponents.add(Component.translatable("item.createmetalogistics.manifest.tooltip1", manifestData.list.size, manifestData.sourceSize))
            }

            if(tooltipFlag.hasAltDown()) {
                tooltipComponents.add(Component.translatable("item.createmetalogistics.manifest.tooltip2", manifestData.originNetworkId.forTooltip()))
            }

            val maxItems = if(tooltipFlag.hasShiftDown()) 10 else 1
            val itemRange = min(maxItems, manifestData.list.size)
            for(i in 0 until itemRange) {
                val bigItemStack = manifestData.list[i]
                tooltipComponents.add(Component.literal("  ").append(bigItemStack.stack.hoverName).append(" x${bigItemStack.count}").withStyle(ChatFormatting.DARK_GRAY))
            }
            if(manifestData.list.size > maxItems) {
                tooltipComponents.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY))
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
    }

    companion object {
        fun nbtSize(data: Tag): Long {
            val test = FriendlyByteBuf(Unpooled.buffer())
            test.writeNbt(data)
            val sizeTracker = NbtAccounter.unlimitedHeap()
            test.readNbt(sizeTracker)
            val size = (sizeTracker as NbtAccounterAccessor).`create$getUsage`()
            test.release()
            return size
        }

        fun<T> takeFromSourceUntil(list: ListIterator<T>, amount: Int, counter: (T) -> Int) = buildList {
            var remaining = amount
            for(element in list) {
                if(counter(element) > remaining) return@buildList
                add(element)
                remaining -= counter(element)
            }
        }
    }
}