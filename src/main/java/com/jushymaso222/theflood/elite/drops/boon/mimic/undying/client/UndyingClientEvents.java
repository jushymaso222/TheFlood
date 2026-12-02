package com.jushymaso222.theflood.elite.drops.boon.mimic.undying.client;

import com.jushymaso222.theflood.TheFlood;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class UndyingClientEvents {

    private static final float DOWNED_DURATION = 200.0F;

    private static final int HEARTBEAT_SLOW_INTERVAL = 18;
    private static final int HEARTBEAT_FAST_INTERVAL = 8;

    private static final float HEARTBEAT_VOLUME = 0.8F;

    private static int heartbeatTicks = 0;
    private static int ticksSinceHeartbeat = 0;

    private static boolean wasDowned = false;


    private UndyingClientEvents() {
    }


    @SubscribeEvent
    public static void onClientTick(
            TickEvent.ClientTickEvent event
    ) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || minecraft.level == null) {

            ClientUndyingData.clear();
            resetEffects();

            return;
        }

        if (minecraft.isPaused()) {
            return;
        }

        ClientUndyingData.clientTick();

        if (!ClientUndyingData.isDowned()
                || !minecraft.player.isAlive()) {

            resetEffects();

            return;
        }

        /*
         * Play the first heartbeat immediately
         * upon entering the downed state.
         */
        if (!wasDowned) {

            wasDowned = true;

            heartbeatTicks = 0;
            ticksSinceHeartbeat = 0;
        }

        tickHeartbeat(minecraft);
    }


    private static void tickHeartbeat(
            Minecraft minecraft
    ) {
        float urgency = getUrgency();

        ticksSinceHeartbeat++;

        if (heartbeatTicks > 0) {

            heartbeatTicks--;

            return;
        }

        /*
         * Gradually accelerate the heartbeat
         * as the player approaches death.
         */
        int interval = Math.round(
                Mth.lerp(
                        urgency,
                        HEARTBEAT_SLOW_INTERVAL,
                        HEARTBEAT_FAST_INTERVAL
                )
        );

        float pitch = Mth.lerp(
                urgency,
                0.90F,
                1.20F
        );

        minecraft.getSoundManager().play(
                SimpleSoundInstance.forUI(
                        SoundEvents.WARDEN_HEARTBEAT,
                        pitch,
                        HEARTBEAT_VOLUME
                )
        );

        heartbeatTicks = interval - 1;
        ticksSinceHeartbeat = 0;
    }


    @SubscribeEvent
    public static void onRenderOverlay(
            RenderGuiOverlayEvent.Pre event
    ) {
        /*
         * Render once per frame, before the hotbar.
         *
         * This keeps the vignette behind the HUD.
         */
        if (!event.getOverlay().id().equals(
                VanillaGuiOverlay.HOTBAR.id()
        )) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || !minecraft.player.isAlive()
                || !ClientUndyingData.isDowned()) {

            return;
        }

        renderVignette(
                event.getGuiGraphics(),
                minecraft,
                event.getPartialTick()
        );
    }


    private static void renderVignette(
            GuiGraphics graphics,
            Minecraft minecraft,
            float partialTick
    ) {
        int width = minecraft.getWindow()
                .getGuiScaledWidth();

        int height = minecraft.getWindow()
                .getGuiScaledHeight();

        float urgency = getUrgency();

        /*
         * Each heartbeat produces a short pulse.
         */
        float pulse = Mth.clamp(
                1.0F - (
                        (ticksSinceHeartbeat + partialTick)
                        / 6.0F
                ),
                0.0F,
                1.0F
        );

        pulse *= pulse;

        /*
         * Increase the baseline intensity
         * as the countdown approaches zero.
         */
        float baseIntensity = Mth.lerp(
                urgency,
                0.20F,
                0.55F
        );

        float intensity = Mth.clamp(
                baseIntensity + pulse * 0.25F,
                0.0F,
                0.85F
        );

        /*
         * The red edges gradually creep inward.
         */
        float edgeFraction = Mth.lerp(
                urgency,
                0.16F,
                0.25F
        );

        int edgeWidth = Math.max(
                1,
                (int) (width * edgeFraction)
        );

        int edgeHeight = Math.max(
                1,
                (int) (height * edgeFraction)
        );

        renderVignetteEdges(
                graphics,
                width,
                height,
                edgeWidth,
                edgeHeight,
                intensity
        );
    }


    private static void renderVignetteEdges(
            GuiGraphics graphics,
            int width,
            int height,
            int edgeWidth,
            int edgeHeight,
            float intensity
    ) {
        /*
         * Render horizontal gradients along
         * the top and bottom edges.
         */
        for (int i = 0; i < edgeHeight; i++) {

            float progress =
                    1.0F - i / (float) edgeHeight;

            float opacity =
                    progress * progress * intensity;

            int color = getVignetteColor(opacity);

            // Top
            graphics.fill(
                    0,
                    i,
                    width,
                    i + 1,
                    color
            );

            // Bottom
            graphics.fill(
                    0,
                    height - i - 1,
                    width,
                    height - i,
                    color
            );
        }

        /*
         * Render vertical gradients along
         * the left and right edges.
         */
        for (int i = 0; i < edgeWidth; i++) {

            float progress =
                    1.0F - i / (float) edgeWidth;

            float opacity =
                    progress * progress * intensity;

            int color = getVignetteColor(opacity);

            // Left
            graphics.fill(
                    i,
                    0,
                    i + 1,
                    height,
                    color
            );

            // Right
            graphics.fill(
                    width - i - 1,
                    0,
                    width - i,
                    height,
                    color
            );
        }
    }


    private static int getVignetteColor(
            float opacity
    ) {
        int alpha = (int) (
                Mth.clamp(opacity, 0.0F, 1.0F)
                        * 255.0F
        );

        return (alpha << 24) | 0x990000;
    }


    private static float getUrgency() {

        float remaining = Mth.clamp(
                ClientUndyingData.getRemainingTicks()
                        / DOWNED_DURATION,
                0.0F,
                1.0F
        );

        return 1.0F - remaining;
    }


    private static void resetEffects() {

        wasDowned = false;

        heartbeatTicks = 0;
        ticksSinceHeartbeat = 0;
    }
}