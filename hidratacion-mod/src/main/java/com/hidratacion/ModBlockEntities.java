package com.hidratacion;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, HidratacionMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<PurifierBlockEntity>> PURIFIER = BLOCK_ENTITIES.register(
            "purificadora", () -> BlockEntityType.Builder.of(PurifierBlockEntity::new, ModBlocks.PURIFICADORA.get()).build(null));
}
