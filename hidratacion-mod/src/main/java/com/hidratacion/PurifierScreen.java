package com.hidratacion;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class PurifierScreen extends AbstractContainerScreen<PurifierMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HidratacionMod.MOD_ID, "textures/gui/purificadora.png");

    public PurifierScreen(PurifierMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 198;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        graphics.blit(TEXTURE, leftPos + 80, topPos + 49, 176, 0, menu.getScaledProgress(), 14);
        int w = menu.getScaledWater(160);
        graphics.fill(leftPos + 8, topPos + 96, leftPos + 8 + w, topPos + 104, 0xFF3F76E4);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "Entrada", 8, 9, 0x404040, false);
        graphics.drawString(font, "Salida", 96, 9, 0x404040, false);
        String text = "Agua: " + menu.getWater() + "/" + PurifierBlockEntity.TANK_MAX;
        graphics.drawString(font, text, (imageWidth - font.width(text)) / 2, 96, 0xFFFFFF, true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
