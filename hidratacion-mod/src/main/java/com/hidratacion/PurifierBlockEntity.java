package com.hidratacion;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Purificadora: toma agua del bloque de arriba (1 por segundo), guarda hasta 200 aguas,
 * y llena un cubo o cantimplora de la entrada cada 5 segundos, mandandolo a la salida.
 */
public class PurifierBlockEntity extends BlockEntity implements MenuProvider {
    public static final int TANK_MAX = 200;
    public static final int WORK_TICKS = 100;

    public final ItemStackHandler input = new ItemStackHandler(16) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PurifierBlockEntity.isFillable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final ItemStackHandler output = new ItemStackHandler(16) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final LazyOptional<IItemHandler> inputLazy = LazyOptional.of(() -> input);
    private final LazyOptional<IItemHandler> outputLazy = LazyOptional.of(() -> output);

    private int water;
    private int progress;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            switch (index) {
                case 0:
                    return water;
                case 1:
                    return progress;
                case 2:
                    return WORK_TICKS;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public PurifierBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PURIFIER.get(), pos, state);
    }

    public static boolean isFillable(ItemStack stack) {
        if (stack.is(Items.BUCKET)) {
            return true;
        }
        return stack.getItem() instanceof CanteenItem canteen
                && CanteenItem.getWater(stack) < canteen.tier().capacity;
    }

    public boolean addWater(int amount) {
        if (water + amount > TANK_MAX) {
            return false;
        }
        water += amount;
        setChanged();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PurifierBlockEntity be) {
        be.serverTick(level, pos);
    }

    private void serverTick(Level level, BlockPos pos) {
        // entrada de agua: 1 por segundo mientras haya agua (fuente o corriente) encima
        if (level.getGameTime() % 20 == 0 && water < TANK_MAX && level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            water++;
            setChanged();
        }
        if (water <= 0) {
            progress = 0;
            return;
        }
        int work = findWorkSlot();
        int free = findFreeOutput();
        if (work < 0 || free < 0) {
            progress = 0;
            return;
        }
        progress++;
        if (progress >= WORK_TICKS) {
            progress = 0;
            finishWork(work, free);
            setChanged();
        }
    }

    private int findWorkSlot() {
        for (int i = 0; i < input.getSlots(); i++) {
            ItemStack s = input.getStackInSlot(i);
            if (!s.isEmpty() && isFillable(s)) {
                return i;
            }
        }
        return -1;
    }

    private int findFreeOutput() {
        for (int i = 0; i < output.getSlots(); i++) {
            if (output.getStackInSlot(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private void finishWork(int slot, int freeOutput) {
        ItemStack taken = input.extractItem(slot, 1, false);
        if (taken.isEmpty()) {
            return;
        }
        ItemStack result;
        if (taken.is(Items.BUCKET)) {
            result = new ItemStack(ModItems.CUBO_AGUA_PURIFICADA.get());
            water -= 1;
        } else {
            CanteenItem canteen = (CanteenItem) taken.getItem();
            int current = CanteenItem.getWater(taken);
            int add = Math.min(canteen.tier().capacity - current, water);
            result = taken.copy();
            CanteenItem.setWater(result, current + add);
            water -= add;
        }
        output.setStackInSlot(freeOutput, result);
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < input.getSlots(); i++) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), input.getStackInSlot(i));
        }
        for (int i = 0; i < output.getSlots(); i++) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), output.getStackInSlot(i));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Input", input.serializeNBT());
        tag.put("Output", output.serializeNBT());
        tag.putInt("Water", water);
        tag.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        input.deserializeNBT(tag.getCompound("Input"));
        output.deserializeNBT(tag.getCompound("Output"));
        water = tag.getInt("Water");
        progress = tag.getInt("Progress");
    }

    // Tolvas y tuberias: por abajo sacan de la salida; por los demas lados meten en la entrada.
    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return (side == Direction.DOWN ? outputLazy : inputLazy).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inputLazy.invalidate();
        outputLazy.invalidate();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.hidratacion.purificadora");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PurifierMenu(id, inventory, this, data);
    }
}
