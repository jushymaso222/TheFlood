package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.SpikedShieldMode;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client.ClientSpikedData;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client.ClientSpikedVisualData;
import net.minecraft.client.Minecraft;

import java.util.UUID;

public final class SyncSpikedStatePacket {

    private final float shield;
    private final float maxShield;
    private final SpikedShieldMode shieldMode;
    private final long switchCooldownRemainingTicks;
    private final UUID playerId;

    public SyncSpikedStatePacket(
        UUID playerId,
        float shield,
        float maxShield,
        SpikedShieldMode shieldMode,
        long switchCooldownRemainingTicks
    ) {
        this.playerId = playerId;
        this.shield = shield;
        this.maxShield = maxShield;
        this.shieldMode = shieldMode;
        this.switchCooldownRemainingTicks = switchCooldownRemainingTicks;
    }

    public static void encode(
        SyncSpikedStatePacket message,
        FriendlyByteBuf buffer
    ) {
        buffer.writeUUID(message.playerId);
        buffer.writeFloat(message.shield);
        buffer.writeFloat(message.maxShield);
        buffer.writeEnum(message.shieldMode);
        buffer.writeLong(message.switchCooldownRemainingTicks);
    }

    public static SyncSpikedStatePacket decode(
        FriendlyByteBuf buffer
    ) {
        return new SyncSpikedStatePacket(
                buffer.readUUID(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readEnum(SpikedShieldMode.class),
                buffer.readLong()
        );
    }

    public static void handle(
        SyncSpikedStatePacket message,
        Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(
            () -> {
                ClientSpikedVisualData.set(
                    message.playerId,
                    message.shield,
                    message.maxShield,
                    message.shieldMode
                );

                Minecraft minecraft = Minecraft.getInstance();

                if (
                    minecraft.player != null
                    && minecraft.player.getUUID().equals(message.playerId)
                ) {
                    ClientSpikedData.set(
                        message.shield,
                        message.maxShield,
                        message.shieldMode,
                        message.switchCooldownRemainingTicks
                    );
                }
            }
        );

        context.setPacketHandled(true);
    }

}