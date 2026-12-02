
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.client.ClientFrenziedData;

import net.minecraft.network.FriendlyByteBuf;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SyncFrenziedStatePacket {

    private final float rage;
    private final boolean inCombat;
    private final int graceTicks;
    private final boolean berserkActive;
    private final int berserkTicks;

    public SyncFrenziedStatePacket(
            float rage,
            boolean inCombat,
            int graceTicks,
            boolean berserkActive,
            int berserkTicks
    ) {
        this.rage = rage;
        this.inCombat = inCombat;
        this.graceTicks = graceTicks;
        this.berserkActive = berserkActive;
        this.berserkTicks = berserkTicks;
    }

    public static void encode(
            SyncFrenziedStatePacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeFloat(packet.rage);
        buffer.writeBoolean(packet.inCombat);
        buffer.writeVarInt(packet.graceTicks);
        buffer.writeBoolean(packet.berserkActive);
        buffer.writeVarInt(packet.berserkTicks);
    }

    public static SyncFrenziedStatePacket decode(
            FriendlyByteBuf buffer
    ) {
        return new SyncFrenziedStatePacket(
                buffer.readFloat(),
                buffer.readBoolean(),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readVarInt()
        );
    }

    public static void handle(
            SyncFrenziedStatePacket packet,
            Supplier<NetworkEvent.Context> supplier
    ) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT,
                        () -> () -> ClientFrenziedData.setState(
                                packet.rage,
                                packet.inCombat,
                                packet.graceTicks,
                                packet.berserkActive,
                                packet.berserkTicks
                        )
                )
        );

        context.setPacketHandled(true);
    }
}
