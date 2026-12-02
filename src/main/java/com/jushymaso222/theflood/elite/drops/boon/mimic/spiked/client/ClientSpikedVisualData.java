package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client;

import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.SpikedShieldMode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientSpikedVisualData {

    private ClientSpikedVisualData() {
    }

    private static final Map<UUID, SpikedVisualState> STATES =
            new HashMap<>();

    public record SpikedVisualState(
        SpikedShieldMode mode,
        float shield,
        float maxShield
    ) {}

    public static void set(
        UUID playerId,
        float shield,
        float maxShield,
        SpikedShieldMode mode
    ) {
        SpikedShieldMode shieldMode =
                mode != null
                    ? mode
                    : SpikedShieldMode.RANGED;

        STATES.put(
            playerId,
            new SpikedVisualState(
                shieldMode,
                shield,
                maxShield
            )
        );
    }

    public static SpikedVisualState get(UUID playerId) {
        return STATES.get(playerId);
    }

    public static void remove(UUID playerId) {
        STATES.remove(playerId);
    }

    public static void clear() {
        STATES.clear();
    }
}