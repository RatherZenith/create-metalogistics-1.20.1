package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.systems.RenderSystem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.network.StockManifestCompilerEditPacket
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.SlotItemHandler
import net.neoforged.neoforge.network.PacketDistributor

@OnlyIn(Dist.CLIENT)
class ReaderScreen(menu: ReaderMenu, playerInventory: Inventory, title: Component) : AbstractContainerScreen<ReaderMenu>(menu,
    playerInventory, title
) {
    companion object {
        val GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "textures/gui/reader/menu.png")
    }

    override fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        RenderSystem.setShader { GameRenderer.getPositionTexShader() }
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f)
        RenderSystem.setShaderTexture(0, GUI_TEXTURE)

        val x = (width - imageWidth) / 2
        val y = (height - imageHeight) / 2

        guiGraphics.blit(GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight)
    }

    override fun renderTooltip(guiGraphics: GuiGraphics, x: Int, y: Int) {
        if(isHovering(menu.inputSlot, x, y) && menu.inputSlot.item.isEmpty) {
            guiGraphics.renderTooltip(this.font, menu.inputSlotDescription, x, y)
            return
        }
        if(isHovering(menu.outputSlot, x, y) && menu.outputSlot.item.isEmpty) {
            guiGraphics.renderTooltip(this.font, menu.outputSlotDescription, x, y)
            return
        }
        super.renderTooltip(guiGraphics, x, y)
    }

    private fun isHovering(slot: Slot, mouseX: Int, mouseY: Int) = isHovering(slot.x, slot.y, 16, 16, mouseX.toDouble(), mouseY.toDouble())

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }
}