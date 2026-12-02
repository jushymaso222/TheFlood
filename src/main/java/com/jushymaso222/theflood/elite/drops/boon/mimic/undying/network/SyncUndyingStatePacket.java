package com.jushymaso222.theflood.elite.drops.boon.mimic.undying.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.undying.client.ClientUndyingData;

import net.minecraft.network.FriendlyByteBuf;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SyncUndyingStatePacket {

    private final boolean downed;
    private final long remainingTicks;


    public SyncUndyingStatePacket(
            boolean downed,
            long remainingTicks
    ) {
        this.downed = downed;
        this.remainingTicks = remainingTicks;
    }


    public static void encode(
            SyncUndyingStatePacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeBoolean(
                packet.downed
        );

        buffer.writeLong(
                packet.remainingTicks
        );
    }


    public static SyncUndyingStatePacket decode(
            FriendlyByteBuf buffer
    ) {
        return new SyncUndyingStatePacket(
                buffer.readBoolean(),
                buffer.readLong()
        );
    }


    public static void handle(
            SyncUndyingStatePacket packet,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(
                () -> DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () ->
                                ClientUndyingData.setState(
                                        packet.downed,
                                        packet.remainingTicks
                                )
                )
        );

        context.setPacketHandled(true);
    }
}