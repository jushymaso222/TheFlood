package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.PlayerSpikedManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SpikedActionPacket {

    public static void encode(
        SpikedActionPacket message,
        FriendlyByteBuf buffer
    ) {
    }

    public static SpikedActionPacket decode(
        FriendlyByteBuf buffer
    ) {
        return new SpikedActionPacket();
    }

    public static void handle(
        SpikedActionPacket message,
        Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(
            () -> {
                ServerPlayer player =
                        context.getSender();

                if (player == null) {
                    return;
                }

                if (
                        PlayerMimicMutationData.getActiveMutation(player)
                                != PlayerMimicMutation.SPIKED
                ) {
                    return;
                }

                PlayerSpikedManager.switchMode(player);
            }
        );

        context.setPacketHandled(true);
    }
}
    