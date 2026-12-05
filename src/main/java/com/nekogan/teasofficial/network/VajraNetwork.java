package com.nekogan.teasofficial.network;

import com.nekogan.teasofficial.client.VajraClientPacketHandler;
import com.nekogan.teasofficial.Main;
import com.nekogan.teasofficial.settings.VajraClientSettings;
import com.nekogan.teasofficial.settings.VajraPlayerData;
import com.nekogan.teasofficial.settings.VajraSettings;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class VajraNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Main.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private VajraNetwork() {
    }

    public static void register() {
        int packetId = 0;
        CHANNEL.messageBuilder(UpdateSettingsPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpdateSettingsPacket::encode)
                .decoder(UpdateSettingsPacket::decode)
                .consumerMainThread(UpdateSettingsPacket::handle)
                .add();
        CHANNEL.messageBuilder(SyncSettingsPacket.class, packetId, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncSettingsPacket::encode)
                .decoder(SyncSettingsPacket::decode)
                .consumerMainThread(SyncSettingsPacket::handle)
                .add();
    }

    public static void sendUpdate() {
        CHANNEL.sendToServer(new UpdateSettingsPacket(
                VajraClientSettings.miningSpeedMultiplier(),
                VajraClientSettings.rightClickActions(),
                VajraClientSettings.detailedTooltips()
        ));
    }

    public static void sendToPlayer(ServerPlayer player) {
        VajraSettings settings = VajraPlayerData.get(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSettingsPacket(
                settings.getMiningSpeedMultiplier(),
                settings.hasRightClickActions(),
                settings.hasDetailedTooltips()
        ));
    }

    private record UpdateSettingsPacket(double miningSpeed, boolean rightClickActions, boolean detailedTooltips) {
        private static void encode(UpdateSettingsPacket packet, FriendlyByteBuf buffer) {
            buffer.writeDouble(packet.miningSpeed);
            buffer.writeBoolean(packet.rightClickActions);
            buffer.writeBoolean(packet.detailedTooltips);
        }

        private static UpdateSettingsPacket decode(FriendlyByteBuf buffer) {
            return new UpdateSettingsPacket(buffer.readDouble(), buffer.readBoolean(), buffer.readBoolean());
        }

        private static void handle(UpdateSettingsPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            ServerPlayer player = context.getSender();
            if (player != null) {
                VajraSettings settings = VajraPlayerData.get(player);
                settings.setMiningSpeedMultiplier(packet.miningSpeed);
                settings.setRightClickActions(packet.rightClickActions);
                settings.setDetailedTooltips(packet.detailedTooltips);
                sendToPlayer(player);
            }
            context.setPacketHandled(true);
        }
    }

    private record SyncSettingsPacket(double miningSpeed, boolean rightClickActions, boolean detailedTooltips) {
        private static void encode(SyncSettingsPacket packet, FriendlyByteBuf buffer) {
            buffer.writeDouble(packet.miningSpeed);
            buffer.writeBoolean(packet.rightClickActions);
            buffer.writeBoolean(packet.detailedTooltips);
        }

        private static SyncSettingsPacket decode(FriendlyByteBuf buffer) {
            return new SyncSettingsPacket(buffer.readDouble(), buffer.readBoolean(), buffer.readBoolean());
        }

        private static void handle(SyncSettingsPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            VajraClientPacketHandler.handleSync(
                    packet.miningSpeed,
                    packet.rightClickActions,
                    packet.detailedTooltips
            );
            contextSupplier.get().setPacketHandled(true);
        }
    }
}
