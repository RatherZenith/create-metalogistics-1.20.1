package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.systems.RenderSystem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.network.StockManifestCompilerEditPacket
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.StringWidget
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
class CompilerScreen(menu: CompilerMenu, playerInventory: Inventory, title: Component) : AbstractContainerScreen<CompilerMenu>(menu,
    playerInventory, title
) {
    companion object {
        val GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "textures/gui/compiler/menu.png")
    }

    val button = CycleButton.builder<StockManifestCompilerBlockEntity.SecurityPolicy> {
        it.getName()
    }.withValues(
        StockManifestCompilerBlockEntity.SecurityPolicy.entries
    ).withInitialValue(
        menu.initialMode
    ).create(
        Component.translatable("menu.createmetalogistics.stock_manifest_compiler.button")
    ) { button, newValue ->
        menu.editMode(newValue)
        playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f)
    }.also {
        it.setSize(162, 20)
    } // sideSecurityButton(10, 10, Component.literal("Any"), Component.literal(""))

    val text = Component.translatable(when {
        menu.connectedCount == 1 -> "menu.createmetalogistics.stock_manifest_compiler.module_configuration"
        else -> "menu.createmetalogistics.stock_manifest_compiler.module_configuration_1"
    }, menu.connectedCount)
        .withStyle(ChatFormatting.DARK_GRAY)

    protected fun playUiSound(sound: SoundEvent, volume: Float, pitch: Float) {
        Minecraft.getInstance().soundManager.play(
            SimpleSoundInstance.forUI(sound, pitch, volume * 0.25f)
        )
    }

    override fun renderBg(guiGraphics: GuiGraphics, partialTick: Float, mouseX: Int, mouseY: Int) {
        RenderSystem.setShader { GameRenderer.getPositionTexShader() }
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f)
        RenderSystem.setShaderTexture(0, GUI_TEXTURE)

        val x = (width - imageWidth) / 2
        val y = (height - imageHeight) / 2

        guiGraphics.blit(GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight)
    }

    fun action(guiGraphics: GuiGraphics?, mouseX: Double, mouseY: Double, click: Int): Boolean {
        // if(mouseX < leftPos || mouseX >= leftPos + imageWidth || mouseY < topPos || mouseY >= )
        if(mouseX >= button.x && mouseX < button.x + button.width && mouseY >= button.y && mouseY < button.y + button.height) {
            if(click == 0) {
                button.onPress()
                return true
            }
        }
        return false
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if(action(null, mouseX, mouseY, button)) {
            return true
        }
        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun renderTooltip(guiGraphics: GuiGraphics, x: Int, y: Int) {
        if(x >= button.x && x < button.width + button.x && y >= button.y && y < button.height + button.y) {
            guiGraphics.renderTooltip(this.font, button.value.getDescription(), x, y)
        } else {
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
    }

    private fun isHovering(slot: Slot, mouseX: Int, mouseY: Int) = isHovering(slot.x, slot.y, 16, 16, mouseX.toDouble(), mouseY.toDouble())

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        button.setPosition(leftPos + 7, topPos + 43)
        button.render(guiGraphics, mouseX, mouseY, partialTick)

        guiGraphics.drawWordWrap(
            font,
            text,
            leftPos + 44,
            topPos + 17,
            125,
            25
        )

        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }
}