package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client.ClientShiftingData;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncShiftingStatePacket {

    private final long shiftCooldownRemainingTicks;
    private final long backstabCooldownRemainingTicks;


    public SyncShiftingStatePacket(
            long shiftCooldownRemainingTicks,
            long backstabCooldownRemainingTicks
    ) {
        this.shiftCooldownRemainingTicks =
                shiftCooldownRemainingTicks;

        this.backstabCooldownRemainingTicks =
                backstabCooldownRemainingTicks;
    }


    public static void encode(
            SyncShiftingStatePacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeLong(
                packet.shiftCooldownRemainingTicks
        );

        buffer.writeLong(
                packet.backstabCooldownRemainingTicks
        );
    }


    public static SyncShiftingStatePacket decode(
            FriendlyByteBuf buffer
    ) {
        return new SyncShiftingStatePacket(
                buffer.readLong(),
                buffer.readLong()
        );
    }


    public static void handle(
            SyncShiftingStatePacket packet,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(() -> {
            ClientShiftingData.setShiftCooldownRemainingTicks(
                    packet.shiftCooldownRemainingTicks
            );

            ClientShiftingData.setBackstabCooldownRemainingTicks(
                    packet.backstabCooldownRemainingTicks
            );
        });

        context.setPacketHandled(true);
    }
}