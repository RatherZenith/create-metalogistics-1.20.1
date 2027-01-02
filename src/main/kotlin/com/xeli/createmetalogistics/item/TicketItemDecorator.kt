package com.xeli.createmetalogistics.item

import com.mojang.blaze3d.platform.Lighting
import com.xeli.createmetalogistics.component.ModDataComponents.TICKET
import com.xeli.createmetalogistics.component.get
import net.minecraft.CrashReport
import net.minecraft.ReportedException
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraftforge.client.IItemDecorator

class TicketItemDecorator: IItemDecorator {
    private val minecraft = Minecraft.getInstance()
    private val DEFAULT_ITEM_RENDER_OFFSET = 150

    // Based on the implementation of renderItem in GuiGraphics
    private fun renderSmallItem(graphics: GuiGraphics, font: Font, stack: ItemStack, x: Int, y: Int, area: RenderArea = RenderArea.TOP_RIGHT) {
        val bakedmodel: BakedModel = minecraft.itemRenderer.getModel(stack, minecraft.level, minecraft.player, 0)
        graphics.pose().pushPose()
        graphics.pose().translate(
            (x + 8 + area.x).toDouble(),
            (y + 8 + area.y).toDouble(),
            DEFAULT_ITEM_RENDER_OFFSET + 25.0
        )

        try {
            graphics.pose().scale(12.0f, -12.0f, 12.0f)
            val flag = !bakedmodel.usesBlockLight()
            if (flag) {
                Lighting.setupForFlatItems()
            }

            this.minecraft
                .itemRenderer
                .render(
                    stack, ItemDisplayContext.GUI, false,
                    graphics.pose(),
                    graphics.bufferSource(), 15728880, OverlayTexture.NO_OVERLAY, bakedmodel
                )
            graphics.flush()
            if (flag) {
                Lighting.setupFor3DItems()
            }
        } catch (throwable: Throwable) {
            val crashreport = CrashReport.forThrowable(throwable, "Rendering small item")
            val crashreportcategory = crashreport.addCategory("Item being rendered")
            crashreportcategory.setDetail("Item Type") { stack.item.toString() }
            crashreportcategory.setDetail("Item NBT") { stack.tag.toString() }
            crashreportcategory.setDetail("Item Foil") { stack.hasFoil().toString() }
            throw ReportedException(crashreport)
        }

        graphics.pose().popPose()
    }

    private fun renderItemText(graphics: GuiGraphics, font: Font, x: Int, y: Int, text: String, scale: Float, area: RenderArea = RenderArea.TOP_RIGHT) {
        when(area) {
            RenderArea.TOP_LEFT -> {
                graphics.pose().pushPose()
                graphics.pose().translate(0.0f, 0.0f, 200.0f)
                graphics.pose().translate(x + 2.0, y.toDouble(), 0.0)
                graphics.pose().scale(scale, scale, scale)
                graphics.drawString(font, text, 0, 0, 16777215, true)
                graphics.pose().popPose()
            }
            RenderArea.TOP_RIGHT -> {
                graphics.pose().pushPose()
                graphics.pose().translate(0.0f, 0.0f, 200.0f)
                graphics.pose().translate(x + 19.0 - 2.0, y.toDouble(), 0.0)
                graphics.pose().scale(scale, scale, scale)
                graphics.drawString(font, text, -font.width(text), 0, 16777215, true)
                graphics.pose().popPose()
            }
        }
    }
    enum class RenderArea(val x: Int, val y: Int) {
        TOP_LEFT(-3, -3),
        TOP_RIGHT(3, -3);
    }


    override fun render(graphics: GuiGraphics, font: Font, stack: ItemStack, x: Int, y: Int): Boolean {
        if(Screen.hasShiftDown()) {
            val ticketData = stack.get(TICKET)
            // if more than one itemstack, render a * on the bottom right corner
            // otherwise, render an item icon on the bottom right & an item count on the bottom left
            if(ticketData?.list?.size == 1) {
                val item = ticketData.list.first()
                val subItem = item.stack
                val count = item.count

                renderSmallItem(graphics, font, subItem, x, y, area = RenderArea.TOP_LEFT)
                renderItemText(graphics, font, x, y, count.toString(), scale = 0.65f, area = RenderArea.TOP_RIGHT)
            } else {
                val count = ticketData?.list?.sumOf { it.count } ?: 0
                renderItemText(graphics, font, x, y, "*", scale = 1.0f, area = RenderArea.TOP_LEFT)
                renderItemText(graphics, font, x, y, count.toString(), scale = 0.65f, area = RenderArea.TOP_RIGHT)
            }

            return true
        }

        return false
    }
}
