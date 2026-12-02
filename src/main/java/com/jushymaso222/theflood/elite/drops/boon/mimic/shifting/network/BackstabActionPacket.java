package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.PlayerShiftingManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BackstabActionPacket {

    private final int targetEntityId;

    public BackstabActionPacket(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }

    public static void encode(
            BackstabActionPacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeInt(packet.targetEntityId);
    }

    public static BackstabActionPacket decode(
            FriendlyByteBuf buffer
    ) {
        return new BackstabActionPacket(
                buffer.readInt()
        );
    }

    public static void handle(
            BackstabActionPacket packet,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player =
                    context.getSender();

            if (player == null) {
                return;
            }

            PlayerShiftingManager.tryBackstab(
                    player,
                    packet.targetEntityId
            );
        });

        context.setPacketHandled(true);
    }
}