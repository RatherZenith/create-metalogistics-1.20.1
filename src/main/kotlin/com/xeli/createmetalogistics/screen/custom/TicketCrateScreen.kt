package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.systems.RenderSystem
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions

// ...
// this is hard ok

@OnlyIn(Dist.CLIENT)
class TicketCrateScreen(menu: TicketCrateMenu, playerInventory: Inventory, title: Component) :
    AbstractContainerScreen<TicketCrateMenu>(
        menu,
        playerInventory, title
    ) {
    companion object {
        val GUI_TEXTURE: ResourceLocation =
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, "textures/gui/ticket_crate/menu.png")
    }

    init {
        imageHeight = 114 + (18 * 3) + 22
        this.inventoryLabelY = this.imageHeight - 94

    }

    var addressBox: EditBox? = null
    override fun init() {
        super.init()
        val x = guiLeft
        val y = guiTop
        addressBox = EditBox(
            font,
            x + 7,
            y + 74,
            162,
            20,
            Component.translatable("menu.createmetalogistics.ticket_crate.address")
        )
        addressBox!!.value = menu.blockEntity.defaultAddress
        // addressBox!!.setTextColor(0x555555)
        addressBox!!.setMaxLength(25)
        addressBox!!.isFocused = false
        addressBox!!.setResponder { menu.editAddress(it) }
        addRenderableWidget(addressBox!!)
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
        for (ghostSlot in menu.ghostSlots) {
            if (isHovering(ghostSlot, x, y) && ghostSlot.item.isEmpty) {
                guiGraphics.renderTooltip(this.font, menu.ghostSlotDescription, x, y)
                return
            }
        }
        addressBox?.let {
            if (it.isHovered) {
                guiGraphics.renderTooltip(
                    this.font,
                    Component.translatable("menu.createmetalogistics.ticket_crate.address_hint"),
                    x,
                    y
                )
            }
        }
        super.renderTooltip(guiGraphics, x, y)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        for (ghostSlot in menu.ghostSlots) {
            if (isHovering(ghostSlot, mouseX.toInt(), mouseY.toInt())) {
                if (menu.scrollOnSlot(ghostSlot, scrollX, scrollY)) return true
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        for ((i, slot) in menu.ghostSlots.withIndex()) {
            val bigItemStack = menu.blockEntity.storedTickets[i].map { it.item }
            if (bigItemStack.isPresent && !slot.item.isEmpty) {
                renderItemStackText(
                    guiGraphics,
                    slot.item,
                    guiLeft + slot.x,
                    guiTop + slot.y,
                    bigItemStack.get().count.toString(10)
                )
            }
        }
        // TODO: render buttons to edit individual forwarding addresses (probably going to be a pain)


        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }

    override fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
        val hitEnter = focused is EditBox
                && (pKeyCode == InputConstants.KEY_RETURN || pKeyCode == InputConstants.KEY_NUMPADENTER)

        if (hitEnter && addressBox!!.isFocused) {
            addressBox!!.isFocused = false
            return true
        }

        if (pKeyCode == 256) {
            this.minecraft?.player?.closeContainer()
            return true
        }
        if (addressBox!!.isFocused) {
            if (!addressBox!!.keyPressed(pKeyCode, pScanCode, pModifiers)) {
                if (!addressBox!!.canConsumeInput()) {
                    return super.keyPressed(pKeyCode, pScanCode, pModifiers)
                }
            }

            return false
        }
        return super.keyPressed(pKeyCode, pScanCode, pModifiers)
    }

    private fun renderItemStackText(guiGraphics: GuiGraphics, stack: ItemStack, x: Int, y: Int, text: String) {
        // not the best way to render our items (it can cause the text to appear above the foreground i.e.
        // on top of dragged items instead of below)
        // might want to use AbstractSimiContainerScreen instead
        guiGraphics.pose().pushPose()
        guiGraphics.pose().translate(0.0f, 0.0f, 232.0f)
        guiGraphics.pose().pushPose()
        guiGraphics.pose().translate(0.0f, 0.0f, 200.0f)
        val font = IClientItemExtensions.of(stack).getFont(stack, IClientItemExtensions.FontContext.ITEM_COUNT)
            ?: getMinecraft().font
        guiGraphics.drawString(font, text, x + 19 - 2 - font.width(text), y + 6 + 3, 16777215, true)
        guiGraphics.pose().popPose()
        guiGraphics.pose().popPose()
    }

    private fun isHovering(slot: Slot, mouseX: Int, mouseY: Int) =
        isHovering(slot.x, slot.y, 16, 16, mouseX.toDouble(), mouseY.toDouble())
}