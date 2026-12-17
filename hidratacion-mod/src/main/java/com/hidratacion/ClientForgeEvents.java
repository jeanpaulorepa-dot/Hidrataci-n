package com.hidratacion;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Igual que el hambre: con la sed en 6 o menos (3 gotas) no puedes correr. */
@Mod.EventBusSubscriber(modid = HidratacionMod.MOD_ID, value = Dist.CLIENT)
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!event.side.isClient()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (event.player != mc.player || ClientThirstData.thirst > 6 || event.player.getAbilities().mayfly) {
            return;
        }
        if (event.phase == TickEvent.Phase.START) {
            mc.options.keySprint.setDown(false);
        }
        if (event.player.isSprinting()) {
            event.player.setSprinting(false);
        }
    }
}
