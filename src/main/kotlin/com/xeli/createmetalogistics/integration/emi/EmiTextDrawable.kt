package com.xeli.createmetalogistics.integration.emi

import dev.emi.emi.api.widget.DrawableWidget.DrawableWidgetConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

class EmiTextDrawable(
    val lines: List<Component>,
    val width: Int,
    val height: Int
) : DrawableWidgetConsumer {
    val font: Font = Minecraft.getInstance().font
    val heights = lines.map { font.wordWrapHeight(it, width) }
    val totalHeight = heights.sum()

    // Draw bottom aligned text
    override fun render(draw: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        var lineHeight = totalHeight
        for ((i, line) in lines.withIndex().reversed()) {
            // do word wrapping
            draw.drawWordWrap(font, line, 0, height - lineHeight, width, 25)
            lineHeight -= heights[i]
        }
    }
}