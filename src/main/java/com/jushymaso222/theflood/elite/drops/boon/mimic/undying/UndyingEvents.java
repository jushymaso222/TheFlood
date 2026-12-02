package com.jushymaso222.theflood.elite.drops.boon.mimic.undying;

import com.jushymaso222.theflood.TheFlood;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class UndyingEvents {

    private UndyingEvents() {
    }


    @SubscribeEvent
    public static void onLivingDamage(
            LivingDamageEvent event
    ) {
        if (
                !(event.getEntity()
                        instanceof ServerPlayer player)
        ) {
            return;
        }

        if (
                !PlayerUndyingManager
                        .isUndyingActive(player)
        ) {
            return;
        }

        /*
         * Already downed:
         *
         * Incoming damage can still happen, but it cannot
         * reduce the player below their final 1 HP.
         */
        if (
                PlayerUndyingManager
                        .isDowned(player)
        ) {
            float maximumAllowedDamage =
                    Math.max(
                            0.0F,
                            player.getHealth() - 1.0F
                    );

            if (
                    event.getAmount()
                            > maximumAllowedDamage
            ) {
                event.setAmount(
                        maximumAllowedDamage
                );
            }

            return;
        }

        /*
         * Would this hit be lethal?
         */
        if (
                event.getAmount()
                        < player.getHealth()
        ) {
            return;
        }

        /*
         * Prevent the lethal damage entirely.
         */
        event.setAmount(0.0F);

        PlayerUndyingManager
                .enterDownedState(player);
    }


    @SubscribeEvent
    public static void onLivingDeath(
            LivingDeathEvent event
    ) {
        if (
                !(event.getSource()
                        .getEntity()
                        instanceof ServerPlayer player)
        ) {
            return;
        }

        LivingEntity killedEntity =
                event.getEntity();

        if (killedEntity == player) {
            return;
        }

        PlayerUndyingManager.onMobKilled(
                player,
                killedEntity
        );
    }
}