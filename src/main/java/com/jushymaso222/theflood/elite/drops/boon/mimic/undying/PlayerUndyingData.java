package com.jushymaso222.theflood.elite.drops.boon.mimic.undying;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerUndyingData {

    private static final String ROOT =
            "theflood_undying";

    private static final String DOWNED =
            "downed";

    private static final String DOWNED_EXPIRES_AT =
            "downed_expires_at";


    private PlayerUndyingData() {
    }


    private static CompoundTag getData(
            ServerPlayer player
    ) {
        CompoundTag persistentData =
                player.getPersistentData();

        if (!persistentData.contains(ROOT)) {
            persistentData.put(
                    ROOT,
                    new CompoundTag()
            );
        }

        return persistentData.getCompound(ROOT);
    }


    public static boolean isDowned(
            ServerPlayer player
    ) {
        return getData(player)
                .getBoolean(DOWNED);
    }


    public static void setDowned(
            ServerPlayer player,
            boolean downed
    ) {
        getData(player)
                .putBoolean(
                        DOWNED,
                        downed
                );
    }


    public static long getDownedExpiresAt(
            ServerPlayer player
    ) {
        return getData(player)
                .getLong(DOWNED_EXPIRES_AT);
    }


    public static void setDownedExpiresAt(
            ServerPlayer player,
            long gameTime
    ) {
        getData(player)
                .putLong(
                        DOWNED_EXPIRES_AT,
                        gameTime
                );
    }


    public static void clear(
            ServerPlayer player
    ) {
        player.getPersistentData()
                .remove(ROOT);
    }
}