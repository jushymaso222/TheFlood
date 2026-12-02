package com.jushymaso222.theflood.elite.drops.boon.mimic.undying;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import com.jushymaso222.theflood.elite.drops.boon.mimic.undying.network.SyncUndyingStatePacket;
import com.jushymaso222.theflood.network.FloodNetwork;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

import net.minecraftforge.network.PacketDistributor;

public final class PlayerUndyingManager {

    public static final long DOWNED_DURATION_TICKS =
            20L * 10L;

    private static final long REGEN_INTERVAL_TICKS =
            20L * 2L;

    private static final float REGEN_AMOUNT =
            1.0F;

    private static final float REVIVE_HEALTH_PERCENT =
            0.50F;

    private static final UUID DOWNED_SPEED_MODIFIER_UUID =
            UUID.fromString(
                    "63b17fb6-4314-4e13-9b6a-b25731e44b81"
            );

    private static final AttributeModifier DOWNED_SPEED_MODIFIER =
            new AttributeModifier(
                    DOWNED_SPEED_MODIFIER_UUID,
                    "The Flood Undying downed slowdown",
                    -0.65D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            );


    private PlayerUndyingManager() {
    }

    private static void applyDownedSlowdown(
            ServerPlayer player
    ) {
        AttributeInstance movementSpeed =
                player.getAttribute(
                        Attributes.MOVEMENT_SPEED
                );

        if (movementSpeed == null) {
            return;
        }

        if (
                movementSpeed.getModifier(
                        DOWNED_SPEED_MODIFIER_UUID
                ) == null
        ) {
            movementSpeed.addTransientModifier(
                    DOWNED_SPEED_MODIFIER
            );
        }
    }


    private static void removeDownedSlowdown(
            ServerPlayer player
    ) {
        AttributeInstance movementSpeed =
                player.getAttribute(
                        Attributes.MOVEMENT_SPEED
                );

        if (movementSpeed == null) {
            return;
        }

        movementSpeed.removeModifier(
                DOWNED_SPEED_MODIFIER_UUID
        );
    }


    public static void initialize(
            ServerPlayer player
    ) {
        PlayerUndyingData.clear(player);
    }


    public static void clear(
            ServerPlayer player
    ) {
        PlayerUndyingData.clear(player);
        removeDownedSlowdown(player);
        sync(player);
    }

    public static void restore(
            ServerPlayer player
    ) {
        sync(player);
    }


    public static boolean isUndyingActive(
            ServerPlayer player
    ) {
        return PlayerMimicMutationData
                .getActiveMutation(player)
                == PlayerMimicMutation.UNDYING;
    }


    public static boolean isDowned(
            ServerPlayer player
    ) {
        return isUndyingActive(player)
                && PlayerUndyingData.isDowned(player);
    }


    public static void enterDownedState(
            ServerPlayer player
    ) {
        if (!isUndyingActive(player)) {
            return;
        }

        if (PlayerUndyingData.isDowned(player)) {
            return;
        }

        long gameTime =
                player.serverLevel()
                        .getGameTime();

        PlayerUndyingData.setDowned(
                player,
                true
        );

        PlayerUndyingData.setDownedExpiresAt(
                player,
                gameTime + DOWNED_DURATION_TICKS
        );

        /*
         * The player has technically survived the lethal
         * hit, but only barely.
         */
        player.setHealth(1.0F);
        applyDownedSlowdown(player);

        sync(player);
    }


    public static void revive(
            ServerPlayer player
    ) {
        if (!PlayerUndyingData.isDowned(player)) {
            return;
        }

        PlayerUndyingData.clear(player);

        float reviveHealth =
                player.getMaxHealth()
                        * REVIVE_HEALTH_PERCENT;

        player.setHealth(
                Math.max(
                        1.0F,
                        reviveHealth
                )
        );

        removeDownedSlowdown(player);
        sync(player);
    }


    public static void onMobKilled(
            ServerPlayer player,
            LivingEntity killedEntity
    ) {
        if (!isDowned(player)) {
            return;
        }

        /*
         * For now any hostile mob qualifies.
         *
         * We can tighten this later if necessary.
         */
        if (
                killedEntity.getType()
                        .getCategory()
                        .isFriendly()
        ) {
            return;
        }

        revive(player);
    }


    public static void tick(
            ServerPlayer player
    ) {
        if (!isUndyingActive(player)) {
            return;
        }

        long gameTime =
                player.serverLevel()
                        .getGameTime();

        if (PlayerUndyingData.isDowned(player)) {

            /*
             * Keep the player hanging on at 1 HP.
             */
            if (player.getHealth() < 1.0F) {
                player.setHealth(1.0F);
            }
            applyDownedSlowdown(player);

            long expiresAt =
                    PlayerUndyingData
                            .getDownedExpiresAt(player);

            if (gameTime >= expiresAt) {
                expireDownedState(player);
            }

            return;
        }

        /*
         * Moderate passive regeneration.
         */
        if (
                gameTime % REGEN_INTERVAL_TICKS == 0L
                && player.getHealth() > 0.0F
                && player.getHealth() < player.getMaxHealth()
        ) {
            player.heal(REGEN_AMOUNT);
        }
    }


    private static void expireDownedState(
            ServerPlayer player
    ) {
        /*
         * Clear the state BEFORE killing the player.
         *
         * Otherwise our damage interception would simply
         * save them again.
         */
        removeDownedSlowdown(player);
        PlayerUndyingData.clear(player);
        sync(player);
        /*
         * Removing the mutation here prevents the lethal
         * timeout from immediately triggering Undying again.
         *
         * Normal Mimic death cleanup will finish the job.
         */
        PlayerMimicMutationData.clear(player);

        player.hurt(
                player.damageSources().genericKill(),
                Float.MAX_VALUE
        );
    }

    public static void sync(
            ServerPlayer player
    ) {
        boolean downed =
                PlayerUndyingData.isDowned(player);

        long remainingTicks = 0L;

        if (downed) {
            long gameTime =
                    player.serverLevel()
                            .getGameTime();

            remainingTicks =
                    Math.max(
                            0L,
                            PlayerUndyingData
                                    .getDownedExpiresAt(player)
                                    - gameTime
                    );
        }

        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(
                        () -> player
                ),
                new SyncUndyingStatePacket(
                        downed,
                        remainingTicks
                )
        );
    }
}