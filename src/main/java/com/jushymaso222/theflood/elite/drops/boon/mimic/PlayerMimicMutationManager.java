package com.jushymaso222.theflood.elite.drops.boon.mimic;

import com.jushymaso222.theflood.elite.drops.boon.BoonData;
import com.jushymaso222.theflood.elite.drops.boon.BoonManager;
import com.jushymaso222.theflood.elite.drops.boon.BoonType;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.PlayerSpikedManager;
import com.jushymaso222.theflood.elite.drops.boon.mimic.network.SyncMimicMutationPacket;
import com.jushymaso222.theflood.network.FloodNetwork;
import com.jushymaso222.theflood.TheFlood;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import com.jushymaso222.theflood.elite.drops.boon.effect.BoonEffects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.jushymaso222.theflood.elite.drops.boon.mimic.undying.PlayerUndyingManager;
import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.PlayerFrenziedManager;


@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)

public final class PlayerMimicMutationManager {

    private PlayerMimicMutationManager() {
    }

        private static MobEffect getStatusEffect(
        PlayerMimicMutation mutation
) {
    if (mutation == null) {
        return null;
    }

    return switch (mutation) {
        case SPIKED ->
                BoonEffects.BOON_MIMIC_SPIKED.get();

        case SHIFTING ->
                BoonEffects.BOON_MIMIC_SHIFTING.get();

        case UNDYING ->
                BoonEffects.BOON_MIMIC_UNDYING.get();

        case FRENZIED ->
                BoonEffects.BOON_MIMIC_FRENZIED.get();

        case COMMANDER ->
                BoonEffects.BOON_MIMIC_COMMANDER.get();
    };
}

        public static void restore(
        ServerPlayer player
) {
    if (player == null) {
        return;
    }

    PlayerMimicMutation mutation =
            PlayerMimicMutationData.getActiveMutation(
                    player
            );

    if (mutation == null) {
        return;
    }

    applyStatusEffect(
            player,
            mutation
    );

    switch (mutation) {
        case SPIKED -> {
            PlayerSpikedManager.sync(player);
        }
        case UNDYING -> {
            PlayerUndyingManager.restore(player);
        }
        case FRENZIED ->
            PlayerFrenziedManager.restore(player);
    }

    sync(player);
}

        private static void applyStatusEffect(
        ServerPlayer player,
        PlayerMimicMutation mutation
) {
    MobEffect effect =
            getStatusEffect(
                    mutation
            );

    if (effect == null) {
        return;
    }

    long remainingTicks =
            BoonData.getRemainingTicks(
                    player
            );

    if (remainingTicks <= 0L) {
        return;
    }

    player.addEffect(
            new MobEffectInstance(
                    effect,
                    (int) Math.min(
                            Integer.MAX_VALUE,
                            remainingTicks
                    ),
                    0,
                    false,
                    false,
                    true
            )
    );
}


    public static boolean activate(
                ServerPlayer player,
                PlayerMimicMutation mutation
        ) {
        if (
                player == null
                || mutation == null
        ) {
                return false;
        }


        /*
        * Another non-Mimic Boon is already active.
        *
        * Mimic is not allowed to replace normal Boons.
        */
        if (
                BoonData.hasActiveBoon(player)
                && !BoonData.hasBoon(
                        player,
                        BoonType.MIMIC
                )
        ) {
                return false;
        }


        /*
        * Mimic is already active.
        *
        * Clean up the previous mutation, then replace it
        * and restart the Mimic timer.
        */
        if (
                BoonData.hasBoon(
                        player,
                        BoonType.MIMIC
                )
        ) {
                deactivate(
                        player
                );

                long endTime =
                        player.level()
                                .getGameTime()
                                + BoonType.MIMIC.durationTicks();

                BoonData.setActiveBoon(
                        player,
                        BoonType.MIMIC,
                        endTime
                );

                PlayerMimicMutationData.setActiveMutation(
                        player,
                        mutation
                );

                applyStatusEffect(
                        player,
                        mutation
                );

                if (mutation != null) {
                        switch (mutation) {
                            case SPIKED ->
                                PlayerSpikedManager.initialize(player);

                            case UNDYING ->
                                PlayerUndyingManager.initialize(player);

                            case FRENZIED ->
                                PlayerFrenziedManager.initialize(player);
                        }
                }

                sync(
                        player
                );

                return true;
        }


        /*
        * No Boon active.
        *
        * Normal first-time Mimic activation.
        */
        boolean activated =
                BoonManager.tryActivate(
                        player,
                        BoonType.MIMIC
                );

        if (!activated) {
                return false;
        }

        PlayerMimicMutationData.setActiveMutation(
                player,
                mutation
        );

        applyStatusEffect(
                player,
                mutation
        );

        switch (mutation) {
                case SPIKED ->
                        PlayerSpikedManager.initialize(player);

                case UNDYING ->
                        PlayerUndyingManager.initialize(player);

                case FRENZIED ->
                        PlayerFrenziedManager.initialize(player);
        }

        sync(
                player
        );

        return true;
        }

    private static void sync(
            ServerPlayer player
    ) {
        PlayerMimicMutation mutation =
                PlayerMimicMutationData.getActiveMutation(
                        player
                );

        long remainingTicks =
                BoonData.getRemainingTicks(
                        player
                );

        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(
                        () -> player
                ),
                new SyncMimicMutationPacket(
                        mutation,
                        remainingTicks
                )
        );
    }


    public static void deactivate(
                ServerPlayer player
        ) {
        if (player == null) {
                return;
        }

        PlayerMimicMutation mutation =
                PlayerMimicMutationData.getActiveMutation(
                        player
                );

        MobEffect effect =
                getStatusEffect(
                        mutation
                );

        if (effect != null) {
                player.removeEffect(
                        effect
                );
        }

        if (mutation != null) {
                switch (mutation) {
                        case SPIKED ->
                                PlayerSpikedManager.clear(player);
                        case UNDYING -> 
                                PlayerUndyingManager.clear(player);
                        case FRENZIED ->
                                PlayerFrenziedManager.clear(player);
                }
        }

        PlayerMimicMutationData.clear(
                player
        );

        sync(
                player
        );
        }

        public static void onPlayerDeath(
        ServerPlayer player
) {
    if (player == null) {
        return;
    }

    PlayerMimicMutation mutation =
            PlayerMimicMutationData.getActiveMutation(
                    player
            );

    if (mutation == null) {
        return;
    }

    /*
     * Mutation-specific cleanup will eventually happen here.
     *
     * Commander releases mobs, Spiked clears shield state,
     * Undying clears downed state, etc.
     */

        switch (mutation) {
                case SPIKED ->
                        PlayerSpikedManager.clear(player);
                case UNDYING ->
                        PlayerUndyingManager.clear(player);
                case FRENZIED ->
                        PlayerFrenziedManager.clear(player);
        }

    PlayerMimicMutationData.clear(
            player
    );

    sync(
            player
    );
}

        @SubscribeEvent
    public static void onPlayerDeath(
            LivingDeathEvent event
    ) {
        if (
                event.getEntity() instanceof ServerPlayer player
                && BoonData.hasBoon(
                        player,
                        BoonType.MIMIC
                )
        ) {
                PlayerMimicMutationManager.onPlayerDeath(
                        player
                );
        }
    }


    public static void tick(
            ServerPlayer player
    ) {
        if (
                player == null
                || !BoonData.hasBoon(
                        player,
                        BoonType.MIMIC
                )
        ) {
            return;
        }

        PlayerMimicMutation mutation =
                PlayerMimicMutationData.getActiveMutation(
                        player
                );

        if (mutation == null) {
            return;
        }

        switch (mutation) {
                case SPIKED ->
                        PlayerSpikedManager.tick(player);
                case UNDYING ->
                        PlayerUndyingManager.tick(player);
                case FRENZIED ->
                        PlayerFrenziedManager.tick(player);
        }

        /*
         * Later:
         *
         * switch (mutation) {
         *     case SPIKED -> tick Spiked
         *     case SHIFTING -> tick Shifting
         *     case UNDYING -> tick Undying
         *     case FRENZIED -> tick Frenzied
         *     case COMMANDER -> tick Commander
         * }
         */
    }
}