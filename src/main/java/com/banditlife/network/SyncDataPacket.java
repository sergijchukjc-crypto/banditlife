package com.banditlife.network;

import com.banditlife.capability.PlayerData;
import com.banditlife.capability.PlayerDataProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncDataPacket {
    private final CompoundTag nbt;

    public SyncDataPacket(PlayerData data) {
        this.nbt = new CompoundTag();
        data.saveNBTData(this.nbt);
    }

    public SyncDataPacket(FriendlyByteBuf buf) {
        this.nbt = buf.readNbt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeNbt(this.nbt);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().player != null && this.nbt != null) {
                Minecraft.getInstance().player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(data -> {
                    data.loadNBTData(this.nbt);
                });
            }
        });
        return true;
    }
}
