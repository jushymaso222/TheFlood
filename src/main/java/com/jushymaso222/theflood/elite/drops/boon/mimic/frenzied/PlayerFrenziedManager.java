
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.network.SyncFrenziedStatePacket;
import com.jushymaso222.theflood.network.FloodNetwork;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

public final class PlayerFrenziedManager {

    // =========================
    // Rage
    // =========================

    public static final float MAX_RAGE = 100.0F;
    public static final float RAGE_HEALTH_THRESHOLD = 0.90F;
    public static final float RAGE_DECAY_PER_SECOND = 5.0F;

    // =========================
    // Combat detection
    // =========================

    public static final int COMBAT_GRACE_TICKS = 100;
    public static final int COMBAT_SCAN_INTERVAL_TICKS = 10;
    public static final double COMBAT_RADIUS = 32.0D;

    // =========================
    // Passive bonuses
    // =========================

    public static final float BASE_DAMAGE_MITIGATION = 0.20F;
    public static final float MAX_DAMAGE_MITIGATION = 0.40F;
    public static final float MAX_ATTACK_BONUS = 0.50F;
    public static final float MAX_SPEED_BONUS = 0.25F;

    // =========================
    // Berserk
    // =========================

    public static final int BERSERK_DURATION_TICKS = 200;
    public static final float BERSERK_DAMAGE_MITIGATION = 0.60F;
    public static final float BERSERK_ATTACK_BONUS = 1.00F;
    public static final float BERSERK_SPEED_BONUS = 0.50F;
    public static final float BERSERK_HEAL_AMOUNT = 6.0F;

    // =========================
    // Berserk audio
    // =========================

    public static final float BERSERK_ROAR_VOLUME = 1.50F;
    public static final float BERSERK_ROAR_PITCH = 0.85F;


    public static final int SYNC_INTERVAL_TICKS = 2;
    // =========================
    // Attribute modifiers
    // =========================

    private static final UUID ATTACK_MODIFIER_UUID =
            UUID.fromString(
                    "bb293d9a-934e-4f86-a28a-0bd4a26cf021"
            );

    private static final UUID SPEED_MODIFIER_UUID =
            UUID.fromString(
                    "c77c25d3-46cb-4774-bb36-945a7ab2d102"
            );


    private PlayerFrenziedManager() {
    }


    // =========================
    // Mutation lifecycle
    // =========================

    public static boolean isFrenziedActive(
            ServerPlayer player
    ) {
        return PlayerMimicMutationData
                .getActiveMutation(player)
                == PlayerMimicMutation.FRENZIED;
    }

    public static void sync(ServerPlayer player) {

        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),

                new SyncFrenziedStatePacket(
                        PlayerFrenziedData.getRage(player),
                        PlayerFrenziedData.isInCombat(player),
                        getRemainingGraceTicks(player),
                        PlayerFrenziedData.isBerserkActive(player),
                        getRemainingBerserkTicks(player)
                )
        );
    }


    public static void initialize(ServerPlayer player) {

        PlayerFrenziedData.clear(player);

        removeModifiers(player);
        updateModifiers(player);

        sync(player);
    }


    public static void restore(ServerPlayer player) {

        if (!isFrenziedActive(player)) {
            return;
        }

        if (PlayerFrenziedData.isBerserkActive(player)) {
            tickBerserk(player);
        }

        updateModifiers(player);
        sync(player);
    }


    public static void clear(ServerPlayer player) {

        PlayerFrenziedData.clear(player);
        removeModifiers(player);

        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncFrenziedStatePacket(
                        0.0F,
                        false,
                        0,
                        false,
                        0
                )
        );
    }


    // =========================
    // Rage and damage mitigation
    // =========================

    public static float getRageProgress(
            ServerPlayer player
    ) {
        return Mth.clamp(
                PlayerFrenziedData.getRage(player)
                        / MAX_RAGE,
                0.0F,
                1.0F
        );
    }


    public static float getDamageMitigation(
            ServerPlayer player
    ) {
        if (!isFrenziedActive(player)) {
            return 0.0F;
        }

        if (PlayerFrenziedData.isBerserkActive(player)) {
            return BERSERK_DAMAGE_MITIGATION;
        }

        return Mth.lerp(
                getRageProgress(player),
                BASE_DAMAGE_MITIGATION,
                MAX_DAMAGE_MITIGATION
        );
    }


    public static void onHealthLost(
            ServerPlayer player,
            float healthLost
    ) {
        if (!isFrenziedActive(player)
                || healthLost <= 0.0F
                || PlayerFrenziedData.isBerserkActive(player)) {
            return;
        }

        float requiredHealthLoss =
                player.getMaxHealth()
                        * RAGE_HEALTH_THRESHOLD;

        if (requiredHealthLoss <= 0.0F) {
            return;
        }

        float rageGained =
                (healthLost / requiredHealthLoss)
                        * MAX_RAGE;

        PlayerFrenziedData.addRage(
                player,
                rageGained
        );

        // Avoid floating-point rounding preventing activation.
        if (PlayerFrenziedData.getRage(player) >= 99.999F) {
            PlayerFrenziedData.setRage(player, MAX_RAGE);
        }

        updateModifiers(player);
        sync(player);
    }


    // =========================
    // Combat detection
    // =========================

    public static boolean isHostile(
            LivingEntity entity
    ) {
        return entity != null
                && !entity.getType()
                        .getCategory()
                        .isFriendly();
    }


    public static void markCombat(
            ServerPlayer player
    ) {
        if (!isFrenziedActive(player)) {
            return;
        }

        long gameTime =
                player.serverLevel().getGameTime();

        PlayerFrenziedData.setInCombat(
                player,
                true
        );

        PlayerFrenziedData.setLastCombatTime(
                player,
                gameTime
        );
    }


    private static boolean hasNearbyAggro(
            ServerPlayer player
    ) {
        return !player.serverLevel()
                .getEntitiesOfClass(
                        Mob.class,
                        player.getBoundingBox()
                                .inflate(COMBAT_RADIUS),
                        mob -> mob.isAlive()
                                && mob.getTarget() == player
                                && mob.distanceToSqr(player)
                                    <= COMBAT_RADIUS * COMBAT_RADIUS
                )
                .isEmpty();
    }


    private static void updateCombatState(
            ServerPlayer player,
            long gameTime
    ) {
        if (hasNearbyAggro(player)) {

            markCombat(player);

        } else {

            boolean wasInCombat =
                    PlayerFrenziedData.isInCombat(player);

            PlayerFrenziedData.setInCombat(
                    player,
                    false
            );

            /*
             * Start the grace period when combat ends,
             * rather than when the last hit occurred.
             */
            if (wasInCombat) {
                PlayerFrenziedData.setLastCombatTime(
                        player,
                        gameTime
                );
            }
        }
    }


    public static int getRemainingGraceTicks(
            ServerPlayer player
    ) {
        if (PlayerFrenziedData.isInCombat(player)) {
            return COMBAT_GRACE_TICKS;
        }

        long lastCombatTime =
                PlayerFrenziedData.getLastCombatTime(player);

        if (lastCombatTime <= 0L) {
            return 0;
        }

        long gameTime =
                player.serverLevel().getGameTime();

        long elapsed = gameTime - lastCombatTime;

        return (int) Math.max(
                0L,
                Math.min(
                        COMBAT_GRACE_TICKS,
                        COMBAT_GRACE_TICKS - elapsed
                )
        );
    }


    private static void tickRageDecay(
            ServerPlayer player
    ) {
        if (PlayerFrenziedData.isInCombat(player)) {
            return;
        }

        if (getRemainingGraceTicks(player) > 0) {
            return;
        }

        if (PlayerFrenziedData.getRage(player) <= 0.0F) {
            return;
        }

        float decayPerTick =
                RAGE_DECAY_PER_SECOND / 20.0F;

        PlayerFrenziedData.removeRage(
                player,
                decayPerTick
        );
    }


    // =========================
    // Berserk
    // =========================

    public static boolean tryActivateBerserk(
            ServerPlayer player
    ) {
        if (!isFrenziedActive(player)
                || !player.isAlive()) {
            return false;
        }

        if (PlayerFrenziedData.isBerserkActive(player)) {
            return false;
        }

        if (!PlayerFrenziedData.hasFullRage(player)) {
            return false;
        }

        long gameTime =
                player.serverLevel().getGameTime();

        PlayerFrenziedData.setBerserkActive(
                player,
                true
        );

        PlayerFrenziedData.setBerserkExpiresAt(
                player,
                gameTime + BERSERK_DURATION_TICKS
        );

        updateModifiers(player);

        player.serverLevel().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.RAVAGER_ROAR,
                SoundSource.PLAYERS,
                BERSERK_ROAR_VOLUME,
                BERSERK_ROAR_PITCH
        );

        sync(player);
        return true;
    }


    public static int getRemainingBerserkTicks(
            ServerPlayer player
    ) {
        if (!PlayerFrenziedData.isBerserkActive(player)) {
            return 0;
        }

        long remaining =
                PlayerFrenziedData.getBerserkExpiresAt(player)
                        - player.serverLevel().getGameTime();

        return (int) Math.max(
                0L,
                Math.min(
                        BERSERK_DURATION_TICKS,
                        remaining
                )
        );
    }


    private static void tickBerserk(
            ServerPlayer player
    ) {
        int remainingTicks =
                getRemainingBerserkTicks(player);

        if (remainingTicks <= 0) {

            finishBerserk(player);

            return;
        }

        /*
         * Rage doubles as the Berserk duration meter.
         */
        float progress =
                remainingTicks
                        / (float) BERSERK_DURATION_TICKS;

        PlayerFrenziedData.setRage(
                player,
                progress * MAX_RAGE
        );
    }


    private static void finishBerserk(
            ServerPlayer player
    ) {
        PlayerFrenziedData.setBerserkActive(
                player,
                false
        );

        PlayerFrenziedData.setBerserkExpiresAt(
                player,
                0L
        );

        PlayerFrenziedData.setRage(
                player,
                0.0F
        );

        updateModifiers(player);

        if (player.isAlive()) {
            player.heal(BERSERK_HEAL_AMOUNT);
        }
        sync(player);
    }


    // =========================
    // Attribute modifiers
    // =========================

    private static void updateModifiers(
            ServerPlayer player
    ) {
        if (!isFrenziedActive(player)) {

            removeModifiers(player);

            return;
        }

        float attackBonus;
        float speedBonus;

        if (PlayerFrenziedData.isBerserkActive(player)) {

            attackBonus = BERSERK_ATTACK_BONUS;
            speedBonus = BERSERK_SPEED_BONUS;

        } else {

            float progress = getRageProgress(player);

            attackBonus = progress * MAX_ATTACK_BONUS;
            speedBonus = progress * MAX_SPEED_BONUS;
        }

        updateModifier(
                player,
                Attributes.ATTACK_DAMAGE,
                ATTACK_MODIFIER_UUID,
                "The Flood Frenzied attack bonus",
                attackBonus
        );

        updateModifier(
                player,
                Attributes.MOVEMENT_SPEED,
                SPEED_MODIFIER_UUID,
                "The Flood Frenzied speed bonus",
                speedBonus
        );
    }


    private static void updateModifier(
            ServerPlayer player,
            Attribute attribute,
            UUID uuid,
            String name,
            double amount
    ) {
        AttributeInstance instance =
                player.getAttribute(attribute);

        if (instance == null) {
            return;
        }

        AttributeModifier existing =
                instance.getModifier(uuid);

        if (existing != null
                && amount > 0.0D
                && Math.abs(existing.getAmount() - amount)
                        < 0.00001D) {
            return;
        }

        if (existing != null) {
            instance.removeModifier(uuid);
        }

        if (amount <= 0.0D) {
            return;
        }

        instance.addTransientModifier(
                new AttributeModifier(
                        uuid,
                        name,
                        amount,
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                )
        );
    }


    private static void removeModifiers(
            ServerPlayer player
    ) {
        AttributeInstance attack =
                player.getAttribute(
                        Attributes.ATTACK_DAMAGE
                );

        AttributeInstance speed =
                player.getAttribute(
                        Attributes.MOVEMENT_SPEED
                );

        if (attack != null) {
            attack.removeModifier(ATTACK_MODIFIER_UUID);
        }

        if (speed != null) {
            speed.removeModifier(SPEED_MODIFIER_UUID);
        }
    }


    // =========================
    // Server tick
    // =========================

    public static void tick(ServerPlayer player) {

        if (!isFrenziedActive(player)
                || !player.isAlive()) {
            return;
        }

        long gameTime =
                player.serverLevel().getGameTime();

        if (gameTime % COMBAT_SCAN_INTERVAL_TICKS == 0L) {

            updateCombatState(
                    player,
                    gameTime
            );
        }

        if (PlayerFrenziedData.isBerserkActive(player)) {

            tickBerserk(player);

        } else {

            tickRageDecay(player);
        }

        updateModifiers(player);

        if (gameTime % SYNC_INTERVAL_TICKS == 0L) {
            sync(player);
        }
    }
}
