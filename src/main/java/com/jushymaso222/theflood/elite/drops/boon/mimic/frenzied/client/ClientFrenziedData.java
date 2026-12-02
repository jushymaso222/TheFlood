
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.client;

import net.minecraft.util.Mth;

public final class ClientFrenziedData {

    private static float rage = 0.0F;
    private static boolean inCombat = false;
    private static int graceTicks = 0;
    private static boolean berserkActive = false;
    private static int berserkTicks = 0;

    private ClientFrenziedData() {
    }

    public static void setState(
            float newRage,
            boolean newInCombat,
            int newGraceTicks,
            boolean newBerserkActive,
            int newBerserkTicks
    ) {
        rage = Mth.clamp(newRage, 0.0F, 100.0F);
        inCombat = newInCombat;
        graceTicks = Math.max(0, newGraceTicks);
        berserkActive = newBerserkActive;
        berserkTicks = Math.max(0, newBerserkTicks);
    }

    public static float getRage() {
        return rage;
    }

    public static boolean hasFullRage() {
        return rage >= 100.0F;
    }

    public static boolean isInCombat() {
        return inCombat;
    }

    public static int getGraceTicks() {
        return graceTicks;
    }

    public static boolean isBerserkActive() {
        return berserkActive;
    }

    public static int getBerserkTicks() {
        return berserkTicks;
    }

    public static void clear() {
        setState(0.0F, false, 0, false, 0);
    }
}
