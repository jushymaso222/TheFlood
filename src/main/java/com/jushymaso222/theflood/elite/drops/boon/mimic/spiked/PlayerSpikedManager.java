package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked;

import net.minecraft.server.level.ServerPlayer;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;

import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.network.SyncSpikedStatePacket;
import com.jushymaso222.theflood.network.FloodNetwork;
import net.minecraftforge.network.PacketDistributor;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;

import com.jushymaso222.theflood.TheFlood;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)

public final class PlayerSpikedManager {

    private PlayerSpikedManager() {
    }

    private static final float MAX_SHIELD =
            60.0F;

    private static final long RECHARGE_DELAY_TICKS =
            20L * 5L;

    private static final float RECHARGE_PER_TICK =
            0.1F;

    private static final long SWITCH_COOLDOWN_TICKS =
            20L * 10L;

    private static final float REFLECTION_MULTIPLIER =
            0.35F;

    public static void initialize(ServerPlayer player) {
        PlayerSpikedData.setMaxShield(player, MAX_SHIELD);
        PlayerSpikedData.setShield(player, MAX_SHIELD);
        PlayerSpikedData.setShieldMode(player, SpikedShieldMode.RANGED);

        long gameTime =
                player.level()
                    .getGameTime();

        long lastSwitchTime = 
                gameTime - SWITCH_COOLDOWN_TICKS;

        PlayerSpikedData.setLastDamageTime(player, gameTime);
        PlayerSpikedData.setLastSwitchTime(player, lastSwitchTime);

        sync(player);
    }

    public static void clear(ServerPlayer player) {
        PlayerSpikedData.clear(player);
        sync(player);
    }

    public static boolean switchMode(ServerPlayer player) {
        long gameTime =
                player.level()
                    .getGameTime();

        long lastSwitchTime =
                PlayerSpikedData.getLastSwitchTime(player);

        long ticksBetweenSwitch =
                gameTime - lastSwitchTime;

        if (ticksBetweenSwitch >= SWITCH_COOLDOWN_TICKS) {
            SpikedShieldMode currentMode =
                PlayerSpikedData.getShieldMode(player);

            SpikedShieldMode newMode =
                    currentMode == SpikedShieldMode.RANGED
                        ? SpikedShieldMode.MELEE
                        : SpikedShieldMode.RANGED;

            PlayerSpikedData.setShieldMode(player, newMode);
            PlayerSpikedData.setLastSwitchTime(player, gameTime);

            sync(player);
            
            return true;
        }

        return false;
    }

    public static void tick(ServerPlayer player) {
        float shield = PlayerSpikedData.getShield(player);
        float maxShield = PlayerSpikedData.getMaxShield(player);

        if (shield >= maxShield) {
            return;
        }

        long gameTime =
                player.level()
                    .getGameTime();

        long lastDamageTime =
                PlayerSpikedData.getLastDamageTime(player);

        long ticksBetweenDamage =
                gameTime - lastDamageTime;

        if (ticksBetweenDamage < RECHARGE_DELAY_TICKS) {
            return;
        }

        float newShield =
                Math.min(
                    shield + RECHARGE_PER_TICK,
                    maxShield
                );

        PlayerSpikedData.setShield(player, newShield);
        if (gameTime % 5L == 0L || newShield >= maxShield) {
            sync(player);
        }
    }

    @SubscribeEvent
        public static void onStartTracking(PlayerEvent.StartTracking event) {

        if (!(event.getEntity() instanceof ServerPlayer trackingPlayer)) {
                return;
        }

        if (!(event.getTarget() instanceof ServerPlayer targetPlayer)) {
                return;
        }

        // Only sync if the player being tracked actually has Spiked active.
        if (
                PlayerMimicMutationData.getActiveMutation(targetPlayer)
                != PlayerMimicMutation.SPIKED
        ) {
                return;
        }

        syncTo(
                targetPlayer,
                trackingPlayer
        );
        }

        private static SyncSpikedStatePacket createSyncPacket(
        ServerPlayer player
) {
    float shield =
            PlayerSpikedData.getShield(player);

    float maxShield =
            PlayerSpikedData.getMaxShield(player);

    SpikedShieldMode mode =
            PlayerSpikedData.getShieldMode(player);

    long gameTime =
            player.serverLevel().getGameTime();

    long elapsedTicks =
            gameTime
                    - PlayerSpikedData.getLastSwitchTime(player);

    long cooldownRemainingTicks =
            Math.max(
                    0L,
                    SWITCH_COOLDOWN_TICKS - elapsedTicks
            );

    return new SyncSpikedStatePacket(
            player.getUUID(),
            shield,
            maxShield,
            mode,
            cooldownRemainingTicks
    );
}

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if(
            PlayerMimicMutationData.getActiveMutation(player)
                != PlayerMimicMutation.SPIKED
        ) {
            return;
        }

        DamageSource source =
                event.getSource();

        float amount =
                event.getAmount();

        Entity entity =
                source.getEntity();

        Entity directEntity=
                source.getDirectEntity();

        boolean isRanged =
                source.is(
                    DamageTypeTags.IS_PROJECTILE
                );

        if (!(entity instanceof Mob attacker)) {
            return;
        }

        boolean isMelee =
            !isRanged
            && directEntity == attacker;

        SpikedShieldMode shieldMode =
                PlayerSpikedData.getShieldMode(player);

        boolean blocksAttack =
                (shieldMode == SpikedShieldMode.RANGED && isRanged)
                || (shieldMode == SpikedShieldMode.MELEE && isMelee);

        if (!blocksAttack) {
            return;
        }

        float shield =
                PlayerSpikedData.getShield(player);

        if (shield <= 0.0F) {
            return;
        }

        float absorbedDamage =
                Math.min(
                    shield,
                    amount
                );

        float remainingDamage =
                amount - absorbedDamage;

        float newShield = 
                shield - absorbedDamage;

        long gameTime =
                player.level()
                    .getGameTime();

        PlayerSpikedData.setShield(player, newShield);
        PlayerSpikedData.setLastDamageTime(player, gameTime);

        sync(player);

        event.setAmount(remainingDamage);

        float reflectedDamage = absorbedDamage * REFLECTION_MULTIPLIER;

        if (reflectedDamage > 0) {
            attacker.hurt(
                    player.damageSources()
                        .playerAttack(player),
                    reflectedDamage
            );
        }
    }

    public static void sync(ServerPlayer player) {
        SyncSpikedStatePacket packet =
                createSyncPacket(player);

        FloodNetwork.CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                packet
        );
    }

    private static void syncTo(
                ServerPlayer sourcePlayer,
                ServerPlayer receivingPlayer
        ) {
        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(
                        () -> receivingPlayer
                ),
                createSyncPacket(sourcePlayer)
        );
        }
}