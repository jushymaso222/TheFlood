package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerShiftingData {

    private PlayerShiftingData() {
    }

    private static final String SHIFT_LAST_USE_KEY =
            "theflood_shifting_last_shift";

    private static final String BACKSTAB_LAST_USE_KEY =
            "theflood_shifting_last_backstab";

    public static long getLastShiftTime(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getLong(SHIFT_LAST_USE_KEY);
    }

    public static void setLastShiftTime(
            ServerPlayer player,
            long gameTime
    ) {
        player.getPersistentData().putLong(
            SHIFT_LAST_USE_KEY,
            gameTime
        );
    }

    public static long getLastBackstabTime(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        return data.getLong(BACKSTAB_LAST_USE_KEY);
    }

    public static void setLastBackstabTime(
            ServerPlayer player,
            long gameTime
    ) {
        player.getPersistentData().putLong(
            BACKSTAB_LAST_USE_KEY,
            gameTime
        );
    }

    public static void clear(ServerPlayer player) {
        CompoundTag data =
                player.getPersistentData();

        data.remove(SHIFT_LAST_USE_KEY);
        data.remove(BACKSTAB_LAST_USE_KEY);
    }
}