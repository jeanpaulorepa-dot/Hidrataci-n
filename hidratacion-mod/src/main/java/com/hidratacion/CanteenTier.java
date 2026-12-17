package com.hidratacion;

import net.minecraft.world.item.Rarity;

public enum CanteenTier {
    CUERO("cuero", 2, Rarity.COMMON),
    HIERRO("hierro", 5, Rarity.COMMON),
    ORO("oro", 10, Rarity.UNCOMMON),
    DIAMANTE("diamante", 20, Rarity.RARE),
    NETHERITE("netherite", 50, Rarity.RARE),
    DEFINITIVA("definitiva", 100, Rarity.EPIC);

    public final String id;
    public final int capacity;
    public final Rarity rarity;

    CanteenTier(String id, int capacity, Rarity rarity) {
        this.id = id;
        this.capacity = capacity;
        this.rarity = rarity;
    }

    public CanteenTier next() {
        CanteenTier[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : this;
    }
}
