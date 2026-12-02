package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.client.ClientMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.PlayerShiftingManager;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network.ShiftingActionPacket;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network.BackstabActionPacket;
import com.jushymaso222.theflood.network.FloodNetwork;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ShiftingInputHandler {

    private ShiftingInputHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(
            TickEvent.ClientTickEvent event
    ) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft =
                Minecraft.getInstance();

        /*
         * No player/world:
         * clear any temporary targeting state.
         */
        if (
                minecraft.player == null
                || minecraft.level == null
        ) {
            ClientShiftingData.setShiftModeActive(false);
            ClientShiftingData.setBackstabModeActive(false);
            ClientShiftingData.clearPreviewDestination();
            ClientShiftingData.setBackstabTargetEntityId(-1);
            return;
        }

        /*
         * If Shifting is no longer the active mutation,
         * immediately kill both targeting modes.
         */
        PlayerMimicMutation mutation =
                ClientMimicMutationData.getActiveMutation();

        if (mutation != PlayerMimicMutation.SHIFTING) {
            ClientShiftingData.setShiftModeActive(false);
            ClientShiftingData.setBackstabModeActive(false);
            ClientShiftingData.clearPreviewDestination();
            ClientShiftingData.setBackstabTargetEntityId(-1);
            return;
        }

        /*
         * =========================
         * SHIFT MODE
         * =========================
         */
        if (ClientShiftingData.isShiftModeActive()) {

            Vec3 destination =
                    PlayerShiftingManager
                            .findSafeShiftDestination(
                                    minecraft.player
                            );

            ClientShiftingData.setPreviewDestination(
                    destination
            );

        } else {
            ClientShiftingData.clearPreviewDestination();
        }

        /*
         * =========================
         * BACKSTAB MODE
         * =========================
         */
        if (ClientShiftingData.isBackstabModeActive()) {
            updateBackstabTarget(minecraft);
        } else {
            ClientShiftingData.setBackstabTargetEntityId(-1);
        }
    }

    private static void updateBackstabTarget(
        Minecraft minecraft
) {
    if (
            minecraft.player == null
            || minecraft.level == null
    ) {
        ClientShiftingData.setBackstabTargetEntityId(-1);
        return;
    }

    Player player =
            minecraft.player;

    Vec3 eyePosition =
            player.getEyePosition();

    Vec3 lookDirection =
            player.getViewVector(1.0F);

    Vec3 rayEnd =
            eyePosition.add(
                    lookDirection.scale(
                            PlayerShiftingManager
                                    .BACKSTAB_MAX_DISTANCE
                    )
            );

    AABB searchBox =
            player.getBoundingBox()
                    .expandTowards(
                            lookDirection.scale(
                                    PlayerShiftingManager
                                            .BACKSTAB_MAX_DISTANCE
                            )
                    )
                    .inflate(1.0D);

    EntityHitResult hit =
            ProjectileUtil.getEntityHitResult(
                    player,
                    eyePosition,
                    rayEnd,
                    searchBox,
                    entity ->
                            entity instanceof LivingEntity
                                    && entity != player
                                    && entity.isAlive(),
                    PlayerShiftingManager
                            .BACKSTAB_MAX_DISTANCE
                            * PlayerShiftingManager
                                    .BACKSTAB_MAX_DISTANCE
            );

    if (
            hit == null
            || !(hit.getEntity() instanceof LivingEntity target)
    ) {
        ClientShiftingData.setBackstabTargetEntityId(-1);
        return;
    }

    /*
     * The server-supplied Flood target set controls
     * which entities may be selected client-side.
     */
    if (
            !ClientShiftingData.isFloodBackstabTarget(
                    target.getId()
            )
    ) {
        ClientShiftingData.setBackstabTargetEntityId(-1);
        return;
    }

    /*
     * Shared basic checks: alive, range, etc.
     */
    if (
            !PlayerShiftingManager.isValidBackstabTarget(
                    player,
                    target
            )
    ) {
        ClientShiftingData.setBackstabTargetEntityId(-1);
        return;
    }

    ClientShiftingData.setBackstabTargetEntityId(
            target.getId()
    );
}

    @SubscribeEvent
    public static void onMouseButton(
            InputEvent.MouseButton.Pre event
    ) {
        /*
         * Nothing to intercept unless one of our
         * targeting modes is active.
         */
        if (
                !ClientShiftingData.isShiftModeActive()
                && !ClientShiftingData.isBackstabModeActive()
        ) {
            return;
        }

        /*
         * Mutation disappeared while targeting.
         */
        if (
                ClientMimicMutationData.getActiveMutation()
                        != PlayerMimicMutation.SHIFTING
        ) {
            ClientShiftingData.setShiftModeActive(false);
            ClientShiftingData.setBackstabModeActive(false);
            return;
        }

        Minecraft minecraft =
                Minecraft.getInstance();

        if (
                minecraft.player == null
                || minecraft.level == null
                || minecraft.screen != null
        ) {
            return;
        }

        /*
         * Only react to initial mouse press.
         */
        if (event.getAction() != 1) {
            return;
        }

        /*
         * =========================
         * SHIFT MODE INPUT
         * =========================
         */
        if (ClientShiftingData.isShiftModeActive()) {

            /*
             * LMB = confirm Shift
             */
            if (event.getButton() == 0) {

                if (
                        ClientShiftingData
                                .getPreviewDestination()
                                != null
                ) {
                    FloodNetwork.CHANNEL.sendToServer(
                            new ShiftingActionPacket()
                    );

                    ClientShiftingData
                            .setShiftCooldownRemainingTicks(
                                    PlayerShiftingManager
                                            .SHIFT_COOLDOWN_TICKS
                            );

                    ClientShiftingData
                            .setShiftModeActive(false);
                }

                event.setCanceled(true);
                return;
            }

            /*
             * RMB = cancel Shift
             */
            if (event.getButton() == 1) {
                ClientShiftingData
                        .setShiftModeActive(false);

                event.setCanceled(true);
                return;
            }
        }

        /*
         * =========================
         * BACKSTAB MODE INPUT
         * =========================
         */
        if (ClientShiftingData.isBackstabModeActive()) {

            /*
             * LMB will execute Backstab.
             *
             * We intentionally don't send anything
             * yet because the Backstab packet will
             * need the selected entity ID.
             */
            if (event.getButton() == 0) {

                int targetEntityId =
                        ClientShiftingData
                                .getBackstabTargetEntityId();

                if (targetEntityId != -1) {

                    FloodNetwork.CHANNEL.sendToServer(
                            new BackstabActionPacket(
                                    targetEntityId
                            )
                    );

                    ClientShiftingData
                            .setBackstabCooldownRemainingTicks(
                                    PlayerShiftingManager
                                            .BACKSTAB_COOLDOWN_TICKS
                            );

                    ClientShiftingData
                            .setBackstabModeActive(false);
                }

                event.setCanceled(true);
                return;
            }

            /*
             * RMB = cancel Backstab
             */
            if (event.getButton() == 1) {
                ClientShiftingData
                        .setBackstabModeActive(false);

                event.setCanceled(true);
            }
        }
    }
}