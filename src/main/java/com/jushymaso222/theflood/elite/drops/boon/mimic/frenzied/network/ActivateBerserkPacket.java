
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.PlayerFrenziedManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class ActivateBerserkPacket {

    public ActivateBerserkPacket() {
    }

    public static void encode(
            ActivateBerserkPacket packet,
            FriendlyByteBuf buffer
    ) {
    }

    public static ActivateBerserkPacket decode(
            FriendlyByteBuf buffer
    ) {
        return new ActivateBerserkPacket();
    }

    public static void handle(
            ActivateBerserkPacket packet,
            Supplier<NetworkEvent.Context> supplier
    ) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {

            ServerPlayer player = context.getSender();

            if (player == null) {
                return;
            }

            PlayerFrenziedManager.tryActivateBerserk(player);
        });

        context.setPacketHandled(true);
    }
}
