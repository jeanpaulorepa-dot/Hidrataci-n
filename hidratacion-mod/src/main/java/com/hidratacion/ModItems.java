package com.hidratacion;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HidratacionMod.MOD_ID);

    public static final Map<CanteenTier, RegistryObject<Item>> CANTEENS = new EnumMap<>(CanteenTier.class);
    public static final List<RegistryObject<Item>> DRINKS = new ArrayList<>();
    public static final List<Integer> DRINK_WEIGHTS = new ArrayList<>();

    public static final RegistryObject<Item> CUBO_AGUA_PURIFICADA = ITEMS.register("cubo_agua_purificada",
            () -> new PurifiedBucketItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PURIFICADORA = ITEMS.register("purificadora",
            () -> new BlockItem(ModBlocks.PURIFICADORA.get(), new Item.Properties()));

    static {
        for (CanteenTier tier : CanteenTier.values()) {
            CANTEENS.put(tier, ITEMS.register("cantimplora_" + tier.id, () -> new CanteenItem(tier)));
        }
    }

    // ---- bebidas (nombre, sed en puntos [2 = 1 gota], hidratacion, comida, saciedad, efectos, peso de botin) ----
    public static final RegistryObject<Item> BOTELLA_AGUA = drink("botella_agua", 6, 3.0F, 0, 0F, 20,
            () -> List.of());
    public static final RegistryObject<Item> COCA_COLA = drink("coca_cola", 4, 2.0F, 1, 0.3F, 14,
            () -> List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0)));
    public static final RegistryObject<Item> INCA_KOLA = drink("inca_kola", 4, 2.0F, 2, 0.3F, 14,
            () -> List.of(new MobEffectInstance(MobEffects.DIG_SPEED, 900, 0)));
    public static final RegistryObject<Item> PEPSI = drink("pepsi", 4, 2.0F, 1, 0.3F, 14,
            () -> List.of(new MobEffectInstance(MobEffects.JUMP, 600, 0)));
    public static final RegistryObject<Item> TE_HELADO = drink("te_helado", 5, 2.5F, 0, 0F, 12,
            () -> List.of(new MobEffectInstance(MobEffects.REGENERATION, 120, 0)));
    public static final RegistryObject<Item> MANZANILLA = drink("manzanilla", 5, 2.5F, 0, 0F, 10,
            () -> List.of(new MobEffectInstance(MobEffects.ABSORPTION, 600, 0),
                    new MobEffectInstance(MobEffects.REGENERATION, 80, 0)));
    public static final RegistryObject<Item> LIMONADA = drink("limonada", 6, 3.0F, 1, 0.2F, 12,
            () -> List.of(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0)));
    public static final RegistryObject<Item> CHICHA_MORADA = drink("chicha_morada", 5, 2.5F, 2, 0.4F, 10,
            () -> List.of(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 0)));
    public static final RegistryObject<Item> EMOLIENTE = drink("emoliente", 5, 3.0F, 0, 0F, 8,
            () -> List.of(new MobEffectInstance(MobEffects.REGENERATION, 80, 1)));
    public static final RegistryObject<Item> ENERGIZANTE = drink("energizante", 3, 1.0F, 0, 0F, 5,
            () -> List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 500, 1),
                    new MobEffectInstance(MobEffects.DIG_SPEED, 500, 0),
                    new MobEffectInstance(MobEffects.HUNGER, 300, 0)));

    private static RegistryObject<Item> drink(String name, int thirst, float hydration, int food, float saturation,
                                              int lootWeight, Supplier<List<MobEffectInstance>> effects) {
        RegistryObject<Item> ro = ITEMS.register(name,
                () -> new DrinkItem(new Item.Properties().stacksTo(16), thirst, hydration, food, saturation, effects));
        DRINKS.add(ro);
        DRINK_WEIGHTS.add(lootWeight);
        return ro;
    }
}
