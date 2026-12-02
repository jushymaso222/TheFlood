package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting;

import com.jushymaso222.theflood.TheFlood;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class BackstabEvents {

    private BackstabEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(
            TickEvent.ServerTickEvent event
    ) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        PlayerShiftingManager.tickBackstabs(
                event.getServer()
        );
    }

    @SubscribeEvent
    public static void onLivingHurt(
            LivingHurtEvent event
    ) {
        Entity attacker =
                event.getSource().getEntity();

        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        PlayerShiftingManager.handleBackstabHit(
                player,
                event
        );
    }
}