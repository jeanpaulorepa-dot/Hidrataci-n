package com.hidratacion;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Mejora de cantimplora conservando el agua:
 *  - cuero->hierro->oro->diamante->netherite: cantimplora al centro rodeada de 8 lingotes/gemas del siguiente material.
 *  - netherite->definitiva: cantimplora + 1 bloque de diamante + 1 de oro + 2 de hierro, en cualquier forma.
 */
public class CanteenUpgradeRecipe extends CustomRecipe {
    public CanteenUpgradeRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static Item ringMaterial(CanteenTier tier) {
        switch (tier) {
            case CUERO:
                return Items.IRON_INGOT;
            case HIERRO:
                return Items.GOLD_INGOT;
            case ORO:
                return Items.DIAMOND;
            case DIAMANTE:
                return Items.NETHERITE_INGOT;
            default:
                return null;
        }
    }

    private static ItemStack upgraded(ItemStack old, CanteenTier target) {
        ItemStack out = new ItemStack(ModItems.CANTEENS.get(target).get());
        CanteenItem.setWater(out, Math.min(CanteenItem.getWater(old), target.capacity));
        return out;
    }

    private static ItemStack compute(CraftingContainer c) {
        if (c.getWidth() == 3 && c.getHeight() == 3) {
            ItemStack center = c.getItem(4);
            if (center.getItem() instanceof CanteenItem canteen) {
                Item material = ringMaterial(canteen.tier());
                if (material != null) {
                    boolean ok = true;
                    for (int i = 0; i < 9; i++) {
                        if (i != 4 && !c.getItem(i).is(material)) {
                            ok = false;
                            break;
                        }
                    }
                    if (ok) {
                        return upgraded(center, canteen.tier().next());
                    }
                }
            }
        }
        ItemStack found = ItemStack.EMPTY;
        int diamond = 0;
        int gold = 0;
        int iron = 0;
        int other = 0;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            if (s.getItem() instanceof CanteenItem ci && ci.tier() == CanteenTier.NETHERITE && found.isEmpty()) {
                found = s;
            } else if (s.is(Items.DIAMOND_BLOCK)) {
                diamond++;
            } else if (s.is(Items.GOLD_BLOCK)) {
                gold++;
            } else if (s.is(Items.IRON_BLOCK)) {
                iron++;
            } else {
                other++;
            }
        }
        if (!found.isEmpty() && diamond == 1 && gold == 1 && iron == 2 && other == 0) {
            return upgraded(found, CanteenTier.DEFINITIVA);
        }
        return null;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return compute(container) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        ItemStack result = compute(container);
        return result == null ? ItemStack.EMPTY : result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 5;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.UPGRADE.get();
    }
}
