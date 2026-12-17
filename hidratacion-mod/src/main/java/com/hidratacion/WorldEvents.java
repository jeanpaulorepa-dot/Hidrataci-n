package com.hidratacion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HidratacionMod.MOD_ID)
public class WorldEvents {
    private static final String K_TRADER = "HidratacionDrink";
    /** Probabilidad de que un cofre generado traiga bebidas (25%). */
    private static final float CHEST_CHANCE = 0.25F;

    // Bebidas en cualquier cofre generado por el mundo (vagonetas, tesoros, templos, aldeas...).
    @SubscribeEvent
    public static void onLootTable(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (!name.getNamespace().equals("minecraft") || !name.getPath().startsWith("chests/")) {
            return;
        }
        LootPool.Builder pool = LootPool.lootPool()
                .name("hidratacion_drinks")
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(CHEST_CHANCE));
        for (int i = 0; i < ModItems.DRINKS.size(); i++) {
            pool.add(LootItem.lootTableItem(ModItems.DRINKS.get(i).get())
                    .setWeight(ModItems.DRINK_WEIGHTS.get(i))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))));
        }
        event.getTable().addPool(pool.build());
    }

    // Cada comerciante ambulante vende SIEMPRE una bebida, y distinta cada vez (al azar). Nunca cantimploras.
    @SubscribeEvent
    public static void onTraderJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WanderingTrader trader)) {
            return;
        }
        CompoundTag data = trader.getPersistentData();
        if (data.getBoolean(K_TRADER)) {
            return;
        }
        data.putBoolean(K_TRADER, true);
        RandomSource random = trader.getRandom();
        Item drink = ModItems.DRINKS.get(random.nextInt(ModItems.DRINKS.size())).get();
        trader.getOffers().add(new MerchantOffer(new ItemStack(Items.EMERALD, 1 + random.nextInt(3)),
                new ItemStack(drink, 1), 4 + random.nextInt(4), 2, 0.05F));
    }
}
