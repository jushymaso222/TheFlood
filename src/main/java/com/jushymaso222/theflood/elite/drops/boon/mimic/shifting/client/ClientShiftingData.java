package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client;

import net.minecraft.world.phys.Vec3;
import java.util.HashSet;
import java.util.Set;

public final class ClientShiftingData {

    private static boolean shiftModeActive = false;

    private static Vec3 previewDestination = null;

    private static long shiftCooldownRemainingTicks = 0L;

    private static long backstabCooldownRemainingTicks = 0L;

    private static boolean backstabModeActive = false;
    private static int backstabTargetEntityId = -1;

    private static final Set<Integer> floodBackstabTargets =
        new HashSet<>();


    private ClientShiftingData() {
    }

    public static void setFloodBackstabTargets(
            Set<Integer> entityIds
    ) {
        floodBackstabTargets.clear();
        floodBackstabTargets.addAll(entityIds);
    }

    public static boolean isFloodBackstabTarget(
            int entityId
    ) {
        return floodBackstabTargets.contains(entityId);
    }

    public static void clearFloodBackstabTargets() {
        floodBackstabTargets.clear();
    }

    public static boolean isShiftModeActive() {
        return shiftModeActive;
    }

    public static void setShiftModeActive(boolean active) {
        shiftModeActive = active;

        if (active) {
            backstabModeActive = false;
            backstabTargetEntityId = -1;
        }

        if (!active) {
            previewDestination = null;
        }
    }

    public static void toggleShiftMode() {
        setShiftModeActive(!shiftModeActive);
    }


    public static Vec3 getPreviewDestination() {
        return previewDestination;
    }

    public static void setPreviewDestination(Vec3 destination) {
        previewDestination = destination;
    }

    public static void clearPreviewDestination() {
        previewDestination = null;
    }


    public static long getShiftCooldownRemainingTicks() {
        return shiftCooldownRemainingTicks;
    }

    public static void setShiftCooldownRemainingTicks(long ticks) {
        shiftCooldownRemainingTicks =
                Math.max(0L, ticks);
    }


    public static long getBackstabCooldownRemainingTicks() {
        return backstabCooldownRemainingTicks;
    }

    public static void setBackstabCooldownRemainingTicks(long ticks) {
        backstabCooldownRemainingTicks =
                Math.max(0L, ticks);
    }

    public static boolean isBackstabModeActive() {
        return backstabModeActive;
    }

    public static void setBackstabModeActive(boolean active) {
        backstabModeActive = active;

        if (active) {
            shiftModeActive = false;
        } else {
            backstabTargetEntityId = -1;
        }
    }

    public static void toggleBackstabMode() {
        setBackstabModeActive(!backstabModeActive);
    }

    public static int getBackstabTargetEntityId() {
        return backstabTargetEntityId;
    }

    public static void setBackstabTargetEntityId(int entityId) {
        backstabTargetEntityId = entityId;
    }


    public static void tick() {
        if (shiftCooldownRemainingTicks > 0L) {
            shiftCooldownRemainingTicks--;
        }

        if (backstabCooldownRemainingTicks > 0L) {
            backstabCooldownRemainingTicks--;
        }
    }


    public static void clear() {
        shiftModeActive = false;
        backstabModeActive = false;

        previewDestination = null;
        backstabTargetEntityId = -1;

        shiftCooldownRemainingTicks = 0L;
        backstabCooldownRemainingTicks = 0L;
        floodBackstabTargets.clear();
    }
}