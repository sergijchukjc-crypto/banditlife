package com.banditlife.network;

import com.banditlife.BanditLifeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class PacketHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BanditLifeMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;
    private static int id() { return packetId++; }

    public static void register() {
        INSTANCE.messageBuilder(SyncDataPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncDataPacket::new)
                .encoder(SyncDataPacket::toBytes)
                .consumerMainThread(SyncDataPacket::handle)
                .add();

        INSTANCE.messageBuilder(ActionPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ActionPacket::new)
                .encoder(ActionPacket::toBytes)
                .consumerMainThread(ActionPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
