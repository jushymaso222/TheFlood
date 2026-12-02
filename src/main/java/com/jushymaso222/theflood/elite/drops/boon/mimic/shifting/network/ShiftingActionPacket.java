package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.PlayerShiftingManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class ShiftingActionPacket {

    public ShiftingActionPacket() {
    }

    public static void encode(
            ShiftingActionPacket message,
            FriendlyByteBuf buffer
    ) {
    }

    public static ShiftingActionPacket decode(
            FriendlyByteBuf buffer
    ) {
        return new ShiftingActionPacket();
    }

    public static void handle(
            ShiftingActionPacket message,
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

            if (
                    PlayerMimicMutationData.getActiveMutation(player)
                            != PlayerMimicMutation.SHIFTING
            ) {
                return;
            }

            PlayerShiftingManager.tryShift(player);
        });

        context.setPacketHandled(true);
    }
}