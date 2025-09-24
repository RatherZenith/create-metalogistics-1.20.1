package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.systems.RenderSystem
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.CommonButtons
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.lwjgl.glfw.GLFW

// ...
// this is hard ok

@OnlyIn(Dist.CLIENT)
class TicketCrateScreen(menu: TicketCrateMenu, playerInventory: Inventory, title: Component) : AbstractContainerScreen<TicketCrateMenu>(menu,
    playerInventory, title
) {
    companion object {
        val GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "textures/gui/ticket_crate/menu.png")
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
        for(ghostSlot in menu.ghostSlots) {
            if(isHovering(ghostSlot, x, y) && ghostSlot.item.isEmpty) {
                guiGraphics.renderTooltip(this.font, menu.ghostSlotDescription, x, y)
                return
            }
        }
        super.renderTooltip(guiGraphics, x, y)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        for(ghostSlot in menu.ghostSlots) {
            if(isHovering(ghostSlot, mouseX.toInt(), mouseY.toInt())) {
                if(menu.scrollOnSlot(ghostSlot, scrollX, scrollY)) return true
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        // render buttons to edit individual forwarding addresses (probably going to be a pain)
        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }

    private fun isHovering(slot: Slot, mouseX: Int, mouseY: Int) = isHovering(slot.x, slot.y, 16, 16, mouseX.toDouble(), mouseY.toDouble())
}