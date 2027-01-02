package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.util.altDown
import com.xeli.createmetalogistics.util.shiftDown
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.component.get
import io.netty.buffer.Unpooled
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import kotlin.math.min

class ManifestItem(settings: Properties) : Item(settings) {
    override fun appendHoverText(
        stack: ItemStack,
        level: Level?,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        stack.get(ModDataComponents.MANIFEST)?.let { manifestData ->
            // Number of items encoded
            if (manifestData.sourceRangeStart.isPresent && manifestData.sourceRangeEnd.isPresent && (manifestData.sourceRangeStart.get() != 0 || manifestData.sourceRangeEnd.get() != manifestData.sourceSize)) {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.manifest.tooltip1_slice",
                        manifestData.list.size,
                        manifestData.sourceSize,
                        manifestData.sourceRangeStart.get() + 1,
                        manifestData.sourceRangeEnd.get()
                    )
                )
            } else {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.manifest.tooltip1",
                        manifestData.list.size,
                        manifestData.sourceSize
                    )
                )
            }

            // Origin ID & owner (if applicable)
            if (altDown()) {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.manifest.tooltip2",
                        manifestData.originNetworkId.forTooltipLong()
                    )
                )
            }
            /*if(manifestData.originNetworkOwnerId.isPresent) {
                val onlineAuthor = level?.getPlayerByUUID(manifestData.originNetworkOwnerId.get())
                if()
            }*/
            if (altDown()) {
                tooltipComponents.add(
                    Component.translatable(
                        "item.createmetalogistics.manifest.tooltip3",
                        manifestData.originNetworkOwnerId.forTooltipLong()
                    )
                )
            }

            val maxItems = if (shiftDown()) 10 else 1
            val itemRange = min(maxItems, manifestData.list.size)
            for (i in 0 until itemRange) {
                val bigItemStack = manifestData.list[i]
                tooltipComponents.add(
                    Component.literal("  ").append(bigItemStack.stack.hoverName).append(" x${bigItemStack.count}")
                        .withStyle(ChatFormatting.DARK_GRAY)
                )
            }
            if (manifestData.list.size > maxItems) {
                tooltipComponents.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY))
            }
        }
        super.appendHoverText(stack, level, tooltipComponents, tooltipFlag)
    }

    companion object {
        fun nbtSize(data: CompoundTag): Long {
            val test = FriendlyByteBuf(Unpooled.buffer())
            test.writeNbt(data)
            val sizeTracker = NbtAccounter(Long.MAX_VALUE)
            test.readNbt(sizeTracker)
            val size = sizeTracker.usage
            test.release()
            return size
        }
    }
}
