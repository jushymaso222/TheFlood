package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerSpikedData {

    private PlayerSpikedData() {
    }

    private static final String SPIKED_SHIELD_KEY = "theflood_spiked_shield";
    private static final String SPIKED_MAX_SHIELD_KEY = "theflood_spiked_max_shield";
    private static final String SPIKED_MODE_KEY = "theflood_spiked_mode";
    private static final String SPIKED_LAST_DAMAGE_KEY = "theflood_spiked_damage";
    private static final String SPIKED_LAST_SWITCH_KEY = "theflood_spiked_last_switch";

    public static float getShield(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getFloat(
                SPIKED_SHIELD_KEY
        );
    }

    public static void setShield(
        ServerPlayer player,
        float amount
    ) {
        player.getPersistentData()
                .putFloat(
                    SPIKED_SHIELD_KEY,
                    amount
                );
    }

    public static float getMaxShield(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getFloat(
                SPIKED_MAX_SHIELD_KEY
        );
    }

    public static void setMaxShield(
        ServerPlayer player,
        float amount
    ) {
        player.getPersistentData()
                .putFloat(
                    SPIKED_MAX_SHIELD_KEY,
                    amount
                );
    }

    public static SpikedShieldMode getShieldMode(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        String modeName = data.getString(
                SPIKED_MODE_KEY
        );

        try {
            return SpikedShieldMode.valueOf(modeName);
        } catch (IllegalArgumentException ignored) {
            return SpikedShieldMode.RANGED;
        }
    }

    public static void setShieldMode(
        ServerPlayer player,
        SpikedShieldMode mode
    ) {
        player.getPersistentData()
                .putString(
                    SPIKED_MODE_KEY,
                    mode.name()
                );
    }

    public static long getLastDamageTime(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getLong(
                SPIKED_LAST_DAMAGE_KEY
        );
    }

    public static void setLastDamageTime(
        ServerPlayer player,
        long gameTime
    ) {
        player.getPersistentData()
                .putLong(
                    SPIKED_LAST_DAMAGE_KEY,
                    gameTime
                );
    }

    public static long getLastSwitchTime(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getLong(
                SPIKED_LAST_SWITCH_KEY
        );
    }

    public static void setLastSwitchTime(
        ServerPlayer player,
        long gameTime
    ) {
        player.getPersistentData()
                .putLong(
                    SPIKED_LAST_SWITCH_KEY,
                    gameTime
                );
    }

    public static void clear(ServerPlayer player) {
        CompoundTag data = 
                player.getPersistentData();

        data.remove(SPIKED_SHIELD_KEY);
        data.remove(SPIKED_MAX_SHIELD_KEY);
        data.remove(SPIKED_MODE_KEY);
        data.remove(SPIKED_LAST_DAMAGE_KEY);
        data.remove(SPIKED_LAST_SWITCH_KEY);
    }
}