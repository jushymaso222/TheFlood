package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client;

import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.SpikedShieldMode;

public final class ClientSpikedData {

    private ClientSpikedData() {
    }

    private static float shield = 0.0F;
    private static float maxShield = 0.0F;

    private static SpikedShieldMode shieldMode =
            SpikedShieldMode.RANGED;

    private static long switchCooldownRemainingTicks = 0L;

    public static float getShield() {
        return shield;
    }

    public static float getMaxShield() {
        return maxShield;
    }

    public static SpikedShieldMode getShieldMode() {
        return shieldMode;
    }

    public static long getSwitchCooldownRemainingTicks() {
        return switchCooldownRemainingTicks;
    }

    public static void set(
            float shield,
            float maxShield,
            SpikedShieldMode shieldMode,
            long switchCooldownRemainingTicks
    ) {
        ClientSpikedData.shield = shield;
        ClientSpikedData.maxShield = maxShield;
        ClientSpikedData.switchCooldownRemainingTicks = switchCooldownRemainingTicks;

        ClientSpikedData.shieldMode =
                shieldMode != null
                    ? shieldMode
                    : SpikedShieldMode.RANGED;
    }

    public static void tick() {
        if (switchCooldownRemainingTicks > 0L) {
            switchCooldownRemainingTicks--;
        }
    }

    public static void clear() {
        ClientSpikedData.set(
                0.0F,
                0.0F,
                SpikedShieldMode.RANGED,
                0L
            );
    }
}