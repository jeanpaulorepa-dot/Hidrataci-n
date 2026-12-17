package com.hidratacion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;

/**
 * Sed: copia exacta de la logica del hambre (FoodData).
 * thirst = nivel (0-20, 10 gotas), hydration = "saturacion", exhaustion = el mismo cansancio que gasta el hambre.
 * Con la sed en 0 te vas muriendo igual que con hambre en 0 (segun la dificultad).
 */
public final class ThirstManager {
    public static final int MAX = 20;
    public static final String K_THIRST = "HidratacionThirst";
    public static final String K_HYD = "HidratacionHydration";
    private static final Map<UUID, State> STATES = new HashMap<>();

    public static final class State {
        int thirst = MAX;
        float hydration = 5.0F;
        float exhaustion;
        int timer;
        float lastFoodExhaustion;
        int lastSentThirst = -1;
        float lastSentHydration = -1.0F;
    }

    private ThirstManager() {
    }

    public static State get(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> load(player));
    }

    private static State load(ServerPlayer player) {
        State s = new State();
        CompoundTag data = player.getPersistentData();
        if (data.contains(K_THIRST)) {
            s.thirst = data.getInt(K_THIRST);
            s.hydration = data.getFloat(K_HYD);
        }
        s.lastFoodExhaustion = player.getFoodData().getExhaustionLevel();
        return s;
    }

    private static void save(ServerPlayer player, State s) {
        CompoundTag data = player.getPersistentData();
        data.putInt(K_THIRST, s.thirst);
        data.putFloat(K_HYD, s.hydration);
    }

    public static void remove(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    public static int getThirst(ServerPlayer player) {
        return get(player).thirst;
    }

    public static void forceSync(ServerPlayer player) {
        State s = get(player);
        ModNetwork.sync(player, s.thirst, s.hydration);
        s.lastSentThirst = s.thirst;
        s.lastSentHydration = s.hydration;
    }

    public static void reset(ServerPlayer player) {
        State s = get(player);
        s.thirst = MAX;
        s.hydration = 5.0F;
        s.exhaustion = 0.0F;
        s.timer = 0;
        save(player, s);
        forceSync(player);
    }

    /** Beber: igual que comer. Sube la sed y la hidratacion (que nunca pasa del nivel de sed). */
    public static void drink(ServerPlayer player, int points, float hydration) {
        State s = get(player);
        s.thirst = Math.min(MAX, s.thirst + points);
        s.hydration = Math.min((float) s.thirst, s.hydration + hydration);
        save(player, s);
        forceSync(player);
    }

    public static void tick(ServerPlayer player) {
        State s = get(player);
        float foodExhaustion = player.getFoodData().getExhaustionLevel();
        float delta = foodExhaustion - s.lastFoodExhaustion;
        if (delta < 0.0F) {
            delta += 4.0F;
        }
        s.lastFoodExhaustion = foodExhaustion;

        if (!player.isCreative() && !player.isSpectator()) {
            Difficulty difficulty = player.level().getDifficulty();
            boolean changed = false;

            if (delta > 0.0F) {
                s.exhaustion += delta;
            }
            if (s.exhaustion > 4.0F) {
                s.exhaustion -= 4.0F;
                if (s.hydration > 0.0F) {
                    s.hydration = Math.max(s.hydration - 1.0F, 0.0F);
                    changed = true;
                } else if (difficulty != Difficulty.PEACEFUL) {
                    s.thirst = Math.max(s.thirst - 1, 0);
                    changed = true;
                }
            }

            // En pacifico la sed se recupera sola, como el hambre
            if (difficulty == Difficulty.PEACEFUL && s.thirst < MAX && player.tickCount % 10 == 0
                    && player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) {
                s.thirst++;
                changed = true;
            }

            // Sed en 0: te vas muriendo (misma regla que la inanicion)
            if (s.thirst <= 0) {
                s.timer++;
                if (s.timer >= 80) {
                    float health = player.getHealth();
                    if (health > 10.0F || difficulty == Difficulty.HARD
                            || (health > 1.0F && difficulty == Difficulty.NORMAL)) {
                        player.hurt(player.damageSources().starve(), 1.0F);
                    }
                    s.timer = 0;
                }
            } else {
                s.timer = 0;
            }

            if (changed) {
                save(player, s);
            }
        }

        if (s.thirst != s.lastSentThirst || s.hydration != s.lastSentHydration) {
            forceSync(player);
        }
    }
}
