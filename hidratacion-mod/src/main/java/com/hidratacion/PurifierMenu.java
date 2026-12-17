package com.hidratacion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class PurifierMenu extends AbstractContainerMenu {
    private final PurifierBlockEntity blockEntity;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    // Cliente
    public PurifierMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, (PurifierBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(3));
    }

    // Servidor
    public PurifierMenu(int id, Inventory inventory, PurifierBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.PURIFIER.get(), id);
        this.blockEntity = blockEntity;
        this.data = data;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                addSlot(new SlotItemHandler(blockEntity.input, r * 4 + c, 8 + c * 18, 20 + r * 18));
                addSlot(new OutputSlot(blockEntity.output, r * 4 + c, 96 + c * 18, 20 + r * 18));
            }
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(inventory, 9 + r * 9 + c, 8 + c * 18, 114 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(inventory, c, 8 + c * 18, 172));
        }
        addDataSlots(data);
    }

    public int getWater() {
        return data.get(0);
    }

    public int getScaledProgress() {
        int max = data.get(2);
        return max == 0 ? 0 : data.get(1) * 16 / max;
    }

    public int getScaledWater(int pixels) {
        return data.get(0) * pixels / PurifierBlockEntity.TANK_MAX;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.PURIFICADORA.get());
    }

    // Las ranuras de la maquina son las primeras 32 (entrada y salida intercaladas); el resto es el inventario del jugador.
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 32) {
            if (!moveItemStackTo(stack, 32, 68, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < 32 && !moved; i += 2) {
                moved = moveItemStackTo(stack, i, i + 1, false);
            }
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}
