package com.hidratacion;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Cantimplora + cubos de agua purificada = cantimplora con mas agua. Los cubos vuelven vacios (como la leche en el pastel). */
public class CanteenFillRecipe extends CustomRecipe {
    public CanteenFillRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    /** Devuelve {slotCantimplora, cantidadDeCubos} o null si la receta no aplica. */
    private static int[] analyze(CraftingContainer c) {
        int canteenSlot = -1;
        int buckets = 0;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            if (s.getItem() instanceof CanteenItem && canteenSlot < 0) {
                canteenSlot = i;
            } else if (s.is(ModItems.CUBO_AGUA_PURIFICADA.get())) {
                buckets++;
            } else {
                return null;
            }
        }
        if (canteenSlot < 0 || buckets == 0) {
            return null;
        }
        ItemStack canteen = c.getItem(canteenSlot);
        CanteenItem item = (CanteenItem) canteen.getItem();
        if (CanteenItem.getWater(canteen) >= item.tier().capacity) {
            return null;
        }
        return new int[]{canteenSlot, buckets};
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return analyze(container) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess access) {
        int[] a = analyze(container);
        if (a == null) {
            return ItemStack.EMPTY;
        }
        ItemStack canteen = container.getItem(a[0]);
        CanteenItem item = (CanteenItem) canteen.getItem();
        int current = CanteenItem.getWater(canteen);
        int add = Math.min(a[1], item.tier().capacity - current);
        ItemStack out = canteen.copy();
        out.setCount(1);
        CanteenItem.setWater(out, current + add);
        return out;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> list = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        int[] a = analyze(container);
        if (a == null) {
            return list;
        }
        ItemStack canteen = container.getItem(a[0]);
        CanteenItem item = (CanteenItem) canteen.getItem();
        int toUse = Math.min(a[1], item.tier().capacity - CanteenItem.getWater(canteen));
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack s = container.getItem(i);
            if (s.is(ModItems.CUBO_AGUA_PURIFICADA.get())) {
                if (toUse > 0) {
                    list.set(i, new ItemStack(Items.BUCKET));
                    toUse--;
                } else {
                    list.set(i, s.copy());
                }
            }
        }
        return list;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FILL.get();
    }
}
