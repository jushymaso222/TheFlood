package com.jushymaso222.theflood.elite.drops.boon.mimic.undying.client;

public final class ClientUndyingData {

    private static boolean downed = false;
    private static long remainingTicks = 0L;


    private ClientUndyingData() {
    }


    public static boolean isDowned() {
        return downed;
    }


    public static long getRemainingTicks() {
        return remainingTicks;
    }


    public static float getRemainingSeconds() {
        return remainingTicks / 20.0F;
    }


    public static void setState(
            boolean isDowned,
            long ticks
    ) {
        downed = isDowned;
        remainingTicks =
                Math.max(0L, ticks);
    }


    public static void clientTick() {
        if (
                downed
                && remainingTicks > 0L
        ) {
            remainingTicks--;
        }
    }


    public static void clear() {
        downed = false;
        remainingTicks = 0L;
    }
}