
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied;

import com.jushymaso222.theflood.TheFlood;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class FrenziedEvents {

    private FrenziedEvents() {
    }


    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(
            LivingDamageEvent event
    ) {
        if (event.getAmount() <= 0.0F) {
            return;
        }

        DamageSource source = event.getSource();

        /*
         * Player successfully damages a hostile mob.
         */
        if (source.getEntity() instanceof ServerPlayer attacker
                && PlayerFrenziedManager.isFrenziedActive(attacker)
                && PlayerFrenziedManager.isHostile(event.getEntity())) {

            PlayerFrenziedManager.markCombat(attacker);
        }

        /*
         * Player receives damage.
         */
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!PlayerFrenziedManager.isFrenziedActive(player)) {
            return;
        }

        if (isExcludedDamage(source)) {
            return;
        }

        boolean hostileAttacker =
                source.getEntity() instanceof LivingEntity attacker
                        && PlayerFrenziedManager.isHostile(attacker);

        if (hostileAttacker) {

            PlayerFrenziedManager.markCombat(player);
        }

        /*
         * Apply Frenzied's own damage mitigation after
         * vanilla armor and absorption calculations.
         */
        float mitigation =
                PlayerFrenziedManager.getDamageMitigation(player);

        float mitigatedDamage =
                event.getAmount() * (1.0F - mitigation);

        event.setAmount(mitigatedDamage);

        /*
         * Rage is based on health damage remaining
         * after Frenzied's mitigation.
         *
         * Only hostile combat generates rage.
         */
        if (hostileAttacker) {

            float healthLost =
                    Math.min(
                            player.getHealth(),
                            mitigatedDamage
                    );

            PlayerFrenziedManager.onHealthLost(
                    player,
                    healthLost
            );
        }
    }


    private static boolean isExcludedDamage(
            DamageSource source
    ) {
        return source.is(DamageTypes.STARVE)
                || source.is(DamageTypes.DROWN)
                || source.is(DamageTypes.FELL_OUT_OF_WORLD)
                || source.is(DamageTypes.GENERIC_KILL);
    }
}
