package com.hidratacion;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, HidratacionMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<CanteenFillRecipe>> FILL = SERIALIZERS.register(
            "canteen_fill", () -> new SimpleCraftingRecipeSerializer<>(CanteenFillRecipe::new));

    public static final RegistryObject<RecipeSerializer<CanteenUpgradeRecipe>> UPGRADE = SERIALIZERS.register(
            "canteen_upgrade", () -> new SimpleCraftingRecipeSerializer<>(CanteenUpgradeRecipe::new));
}
