package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.PlayerShiftingManager;
import com.jushymaso222.theflood.network.FloodNetwork;
import com.jushymaso222.theflood.spawning.SpawnDirector;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class RequestBackstabTargetsPacket {

    public RequestBackstabTargetsPacket() {
    }

    public static void encode(
            RequestBackstabTargetsPacket packet,
            FriendlyByteBuf buffer
    ) {
    }

    public static RequestBackstabTargetsPacket decode(
            FriendlyByteBuf buffer
    ) {
        return new RequestBackstabTargetsPacket();
    }

    public static void handle(
            RequestBackstabTargetsPacket packet,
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

            AABB searchBox =
                    player.getBoundingBox().inflate(
                            PlayerShiftingManager
                                    .BACKSTAB_MAX_DISTANCE
                    );

            Set<Integer> targets =
                    new HashSet<>();

            for (
                    LivingEntity target :
                    player.serverLevel().getEntitiesOfClass(
                            LivingEntity.class,
                            searchBox
                    )
            ) {
                if (target == player) {
                    continue;
                }

                if (!target.isAlive()) {
                    continue;
                }

                if (
                        !target.getPersistentData().getBoolean(
                                SpawnDirector.FLOOD_CONTROLLED_TAG
                        )
                ) {
                    continue;
                }

                targets.add(target.getId());
            }

            FloodNetwork.CHANNEL.send(
                    PacketDistributor.PLAYER.with(
                            () -> player
                    ),
                    new SyncBackstabTargetsPacket(
                            targets
                    )
            );
        });

        context.setPacketHandled(true);
    }
}