package com.xeli.createmetalogistics.screen.custom

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.systems.RenderSystem
import com.simibubi.create.foundation.gui.widget.ScrollInput
import com.simibubi.create.foundation.utility.CreateLang
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.content.filterrequester.FilterPolicy
import com.xeli.createmetalogistics.util.playUiSound
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Checkbox
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions

// ...
// this is hard ok

@OnlyIn(Dist.CLIENT)
class FilterRequesterScreen(menu: FilterRequesterMenu, playerInventory: Inventory, title: Component) :
    AbstractContainerScreen<FilterRequesterMenu>(
        menu,
        playerInventory, title
    ) {
    companion object {
        val GUI_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
            LogisticsMod.MODID,
            "textures/gui/filter_requester/menu.png"
        )
    }

    init {
        imageHeight = 178
        this.inventoryLabelY = this.imageHeight - 94
    }

    private lateinit var addressBox: EditBox
    private lateinit var filterPolicyCycleButton: CycleButton<FilterPolicy>
    private lateinit var allowPartialCheckbox: Checkbox
    override fun init() {
        super.init()
        val x = guiLeft
        val y = guiTop
        addressBox = EditBox(
            font,
            x + 7,
            y + 61,
            162,
            18,
            Component.translatable("menu.createmetalogistics.filter_requester.address")
        )
        filterPolicyCycleButton = CycleButton.builder {
                policy: FilterPolicy -> policy.getName()
        }
            .withValues(FilterPolicy.entries)
            .withInitialValue(menu.blockEntity.filterPolicy)
            .create(
                Component.translatable("menu.createmetalogistics.filter_requester.filter_button"),
                CycleButton.OnValueChange{ button, newValue ->
                    menu.filterPolicyChanged(newValue)
                    playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f)
                }
            )
            .also {
                it.setSize(141, 18)
                it.setPosition(leftPos + 28, topPos + 17)
            }
        allowPartialCheckbox = Checkbox.builder (
            Component.translatable("menu.createmetalogistics.filter_requester.allow_partial_checkbox"),
            font
        )
            .onValueChange { checkbox: Checkbox, newValue: Boolean ->
                menu.allowPartialChanged(newValue)
                playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f)
            }
            .selected(menu.blockEntity.allowPartialRequests)
            .build()
            .also {
                it.setSize(162, 18)
                it.setPosition(leftPos + 7, topPos + 38)
            }
        addressBox.value = menu.blockEntity.encodedTargetAddress
        // addressBox!!.setTextColor(0x555555)
        addressBox.setMaxLength(25)
        addressBox.isFocused = false
        addressBox.setResponder { menu.addressChanged(it) }
        addRenderableWidget(addressBox)
        addRenderableWidget(filterPolicyCycleButton)
        addRenderableWidget(allowPartialCheckbox)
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
        addressBox.let {
            if (it.isHovered) {
                if(it.value.isBlank()) {
                    guiGraphics.renderComponentTooltip(font,
                        listOf(
                            CreateLang.translate("gui.redstone_requester.requester_address")
                                .color(ScrollInput.HEADER_RGB)
                                .component(),
                            CreateLang.translate("gui.redstone_requester.requester_address_tip")
                                .style(ChatFormatting.GRAY)
                                .component(),
                            CreateLang.translate("gui.redstone_requester.requester_address_tip_1")
                                .style(ChatFormatting.GRAY)
                                .component(),
                            CreateLang.translate("gui.schedule.lmb_edit")
                                .style(ChatFormatting.DARK_GRAY)
                                .style(ChatFormatting.ITALIC)
                                .component()),
                        x, y)
                } else {
                    guiGraphics.renderComponentTooltip(
                        font,
                        listOf(
                            CreateLang.translate("gui.redstone_requester.requester_address_given")
                                .color(ScrollInput.HEADER_RGB)
                                .component(),
                            CreateLang.text("'" + addressBox.value + "'")
                                .style(ChatFormatting.GRAY)
                                .component()
                        ),
                        x, y
                    )
                }

                return
            }
        }
        if(isHovering(filterPolicyCycleButton, x, y)) {
            guiGraphics.renderTooltip(font, filterPolicyCycleButton.value.getDescription(), x, y)
        } else if(isHovering(allowPartialCheckbox, x, y)) {
            if(allowPartialCheckbox.selected()) {
                guiGraphics.renderTooltip(font, CreateLang.translate("gui.redstone_requester.allow_partial").component(), x, y)
            } else {
                guiGraphics.renderTooltip(font, CreateLang.translate("gui.redstone_requester.dont_allow_partial").component(), x, y)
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
            val itemStack = menu.blockEntity.filterItemStack?.item() ?: ItemStack.EMPTY
            val count = menu.blockEntity.amountToRequest
            if(!itemStack.isEmpty) {
                renderItemStackText(
                    guiGraphics,
                    slot.item,
                    guiLeft + slot.x,
                    guiTop + slot.y,
                    count.toString(10)
                )
            }
        }
        this.renderTooltip(guiGraphics, mouseX, mouseY)
    }

    override fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
        val hitEnter = focused is EditBox
                && (pKeyCode == InputConstants.KEY_RETURN || pKeyCode == InputConstants.KEY_NUMPADENTER)

        if (hitEnter && addressBox.isFocused) {
            addressBox.isFocused = false
            return true
        }

        if (pKeyCode == 256) {
            this.minecraft?.player?.closeContainer()
            return true
        }
        if (addressBox.isFocused) {
            if (!addressBox.keyPressed(pKeyCode, pScanCode, pModifiers)) {
                if (!addressBox.canConsumeInput()) {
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

    private fun isHovering(button: AbstractWidget, mouseX: Int, mouseY: Int) =
        (
            mouseX >= button.x
            && mouseX < button.width + button.x
            && mouseY >= button.y
            && mouseY < button.height + button.y
        )

    private fun isHovering(button: AbstractWidget, mouseX: Double, mouseY: Double) =
        (
            mouseX >= button.x
            && mouseX < button.width + button.x
            && mouseY >= button.y
            && mouseY < button.height + button.y
        )
}