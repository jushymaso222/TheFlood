package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client.ClientShiftingData;

import net.minecraft.network.FriendlyByteBuf;

import net.minecraftforge.network.NetworkEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class SyncBackstabTargetsPacket {

    private final Set<Integer> entityIds;

    public SyncBackstabTargetsPacket(
            Set<Integer> entityIds
    ) {
        this.entityIds = entityIds;
    }

    public static void encode(
            SyncBackstabTargetsPacket packet,
            FriendlyByteBuf buffer
    ) {
        buffer.writeVarInt(
                packet.entityIds.size()
        );

        for (int entityId : packet.entityIds) {
            buffer.writeVarInt(entityId);
        }
    }

    public static SyncBackstabTargetsPacket decode(
            FriendlyByteBuf buffer
    ) {
        int count =
                buffer.readVarInt();

        Set<Integer> entityIds =
                new HashSet<>();

        for (int i = 0; i < count; i++) {
            entityIds.add(
                    buffer.readVarInt()
            );
        }

        return new SyncBackstabTargetsPacket(
                entityIds
        );
    }

    public static void handle(
            SyncBackstabTargetsPacket packet,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context =
                contextSupplier.get();

        context.enqueueWork(() ->
                ClientShiftingData.setFloodBackstabTargets(
                        packet.entityIds
                )
        );

        context.setPacketHandled(true);
    }
}