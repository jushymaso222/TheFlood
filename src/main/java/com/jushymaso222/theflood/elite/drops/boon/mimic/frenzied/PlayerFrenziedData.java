
package com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public final class PlayerFrenziedData {

    private static final String ROOT_TAG = "theflood_frenzied";

    private static final String RAGE = "rage";
    private static final String IN_COMBAT = "in_combat";
    private static final String LAST_COMBAT_TIME = "last_combat_time";
    private static final String BERSERK_ACTIVE = "berserk_active";
    private static final String BERSERK_EXPIRES_AT = "berserk_expires_at";

    private PlayerFrenziedData() {
    }

    private static CompoundTag getData(ServerPlayer player) {

        CompoundTag persistent = player.getPersistentData();

        if (!persistent.contains(ROOT_TAG)) {
            persistent.put(ROOT_TAG, new CompoundTag());
        }

        return persistent.getCompound(ROOT_TAG);
    }


    // =========================
    // Rage
    // =========================

    public static float getRage(ServerPlayer player) {
        return getData(player).getFloat(RAGE);
    }

    public static void setRage(ServerPlayer player, float rage) {

        getData(player).putFloat(
                RAGE,
                Mth.clamp(rage, 0.0F, 100.0F)
        );
    }

    public static void addRage(ServerPlayer player, float amount) {
        setRage(player, getRage(player) + amount);
    }

    public static void removeRage(ServerPlayer player, float amount) {
        setRage(player, getRage(player) - amount);
    }

    public static boolean hasFullRage(ServerPlayer player) {
        return getRage(player) >= 100.0F;
    }


    // =========================
    // Combat state
    // =========================

    public static boolean isInCombat(ServerPlayer player) {
        return getData(player).getBoolean(IN_COMBAT);
    }

    public static void setInCombat(
            ServerPlayer player,
            boolean inCombat
    ) {
        getData(player).putBoolean(IN_COMBAT, inCombat);
    }

    public static long getLastCombatTime(ServerPlayer player) {
        return getData(player).getLong(LAST_COMBAT_TIME);
    }

    public static void setLastCombatTime(
            ServerPlayer player,
            long gameTime
    ) {
        getData(player).putLong(LAST_COMBAT_TIME, gameTime);
    }


    // =========================
    // Berserk state
    // =========================

    public static boolean isBerserkActive(ServerPlayer player) {
        return getData(player).getBoolean(BERSERK_ACTIVE);
    }

    public static void setBerserkActive(
            ServerPlayer player,
            boolean active
    ) {
        getData(player).putBoolean(BERSERK_ACTIVE, active);
    }

    public static long getBerserkExpiresAt(ServerPlayer player) {
        return getData(player).getLong(BERSERK_EXPIRES_AT);
    }

    public static void setBerserkExpiresAt(
            ServerPlayer player,
            long expiresAt
    ) {
        getData(player).putLong(BERSERK_EXPIRES_AT, expiresAt);
    }


    // =========================
    // Cleanup
    // =========================

    public static void clear(ServerPlayer player) {
        player.getPersistentData().remove(ROOT_TAG);
    }
}
