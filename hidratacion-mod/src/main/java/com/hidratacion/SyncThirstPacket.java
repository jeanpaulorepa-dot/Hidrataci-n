package com.hidratacion;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class SyncThirstPacket {
    private final int thirst;
    private final float hydration;

    public SyncThirstPacket(int thirst, float hydration) {
        this.thirst = thirst;
        this.hydration = hydration;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(thirst);
        buf.writeFloat(hydration);
    }

    public static SyncThirstPacket decode(FriendlyByteBuf buf) {
        return new SyncThirstPacket(buf.readInt(), buf.readFloat());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> ClientThirstData.set(thirst, hydration));
        context.get().setPacketHandled(true);
    }
}
