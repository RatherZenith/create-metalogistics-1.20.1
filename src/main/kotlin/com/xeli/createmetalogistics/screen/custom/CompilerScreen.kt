package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.systems.RenderSystem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.compiler.AcceptancePolicy
import com.xeli.createmetalogistics.content.compiler.SecurityPolicy
import com.xeli.createmetalogistics.util.playUiSound
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
class CompilerScreen(menu: CompilerMenu, playerInventory: Inventory, title: Component) :
    AbstractContainerScreen<CompilerMenu>(
        menu,
        playerInventory, title
    ) {
    companion object {
        val GUI_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "textures/gui/compiler/menu.png")
    }

    val securityPolicyCycleButton: CycleButton<SecurityPolicy> = CycleButton.builder {
        policy: SecurityPolicy -> policy.getName()
    }
        .withValues(SecurityPolicy.entries)
        .withInitialValue(menu.initialMode)
        .create(
            0, 0, 80, 20,
            Component.translatable("menu.createmetalogistics.stock_manifest_compiler.security_button"),
            CycleButton.OnValueChange { button, newValue ->
                menu.editMode(newValue)
                playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f)
            }
        )
    val acceptancePolicyCycleButton: CycleButton<AcceptancePolicy> = CycleButton.builder {
        policy: AcceptancePolicy -> policy.getName()
    }
        .withValues(AcceptancePolicy.entries)
        .withInitialValue(menu.initialAcceptanceMode)
        .create(
            0, 0, 80, 20,
            Component.translatable("menu.createmetalogistics.stock_manifest_compiler.acceptance_button"),
            CycleButton.OnValueChange { button, newValue ->
                menu.editMode(newValue)
                playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f)
            }
        )

    val text: MutableComponent = Component.translatable(
        when {
            menu.connectedCount == 1 -> "menu.createmetalogistics.stock_manifest_compiler.module_configuration"
            else -> "menu.createmetalogistics.stock_manifest_compiler.module_configuration_1"
        }, menu.connectedCount
    )
        .withStyle(ChatFormatting.DARK_GRAY)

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
        if (isHovering(securityPolicyCycleButton, mouseX, mouseY)) {
            if (click == 0) {
                securityPolicyCycleButton.onPress()
                return true
            }
        }
        if (isHovering(acceptancePolicyCycleButton, mouseX, mouseY)) {
            if (click == 0) {
                acceptancePolicyCycleButton.onPress()
                return true
            }
        }
        return false
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (action(null, mouseX, mouseY, button)) {
            return true
        }
        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun renderTooltip(guiGraphics: GuiGraphics, x: Int, y: Int) {
        if (isHovering(securityPolicyCycleButton, x, y)) {
            guiGraphics.renderTooltip(this.font, securityPolicyCycleButton.value.getDescription(), x, y)
        } else if(isHovering(acceptancePolicyCycleButton, x, y)) {
            guiGraphics.renderTooltip(this.font, acceptancePolicyCycleButton.value.getDescription(), x, y)
        } else {
            if (isHovering(menu.inputSlot, x, y) && menu.inputSlot.item.isEmpty) {
                guiGraphics.renderTooltip(this.font, menu.inputSlotDescription, x, y)
                return
            }
            if (isHovering(menu.outputSlot, x, y) && menu.outputSlot.item.isEmpty) {
                guiGraphics.renderTooltip(this.font, menu.outputSlotDescription, x, y)
                return
            }
            super.renderTooltip(guiGraphics, x, y)
        }
    }

    private fun isHovering(slot: Slot, mouseX: Int, mouseY: Int) =
        isHovering(slot.x, slot.y, 16, 16, mouseX.toDouble(), mouseY.toDouble())

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        securityPolicyCycleButton.setX(leftPos + 7)
        securityPolicyCycleButton.setY(topPos + 43)
        securityPolicyCycleButton.render(guiGraphics, mouseX, mouseY, partialTick)

        acceptancePolicyCycleButton.setX(leftPos + 7 + 82)
        acceptancePolicyCycleButton.setY(topPos + 43)
        acceptancePolicyCycleButton.render(guiGraphics, mouseX, mouseY, partialTick)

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

    private fun isHovering(button: AbstractButton, mouseX: Int, mouseY: Int) =
        (
            mouseX >= button.x
            && mouseX < button.width + button.x
            && mouseY >= button.y
            && mouseY < button.height + button.y
        )

    private fun isHovering(button: AbstractButton, mouseX: Double, mouseY: Double) =
        (
            mouseX >= button.x
            && mouseX < button.width + button.x
            && mouseY >= button.y
            && mouseY < button.height + button.y
        )
}