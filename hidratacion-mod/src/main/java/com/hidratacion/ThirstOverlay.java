package com.hidratacion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Barra de sed: justo encima de la barra de comida, con el mismo tamano, orden y temblor que el hambre. */
public class ThirstOverlay implements IGuiOverlay {
    private static final ResourceLocation ICONS =
            new ResourceLocation(HidratacionMod.MOD_ID, "textures/gui/thirst_icons.png");

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()
                || !(mc.getCameraEntity() instanceof Player)) {
            return;
        }
        int thirst = ClientThirstData.thirst;
        float hydration = ClientThirstData.hydration;
        int left = screenWidth / 2 + 91;
        int top = screenHeight - gui.rightHeight;
        gui.rightHeight += 10;
        int ticks = gui.getGuiTicks();
        for (int i = 0; i < 10; i++) {
            int x = left - i * 8 - 9;
            int y = top;
            if (hydration <= 0.0F && ticks % (thirst * 3 + 1) == 0) {
                y += (int) ((ticks / (thirst * 3 + 1)) % 3) - 1;
            }
            graphics.blit(ICONS, x, y, 0, 0, 9, 9);
            int idx = i * 2 + 1;
            if (idx < thirst) {
                graphics.blit(ICONS, x, y, 9, 0, 9, 9);
            } else if (idx == thirst) {
                graphics.blit(ICONS, x, y, 18, 0, 9, 9);
            }
        }
    }
}
