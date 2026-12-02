package com.jushymaso222.theflood.event;

import com.jushymaso222.theflood.TheFlood;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.ChatFormatting;

import com.jushymaso222.theflood.progression.PlayerFloodData;
import com.jushymaso222.theflood.progression.HeatManager;
import com.jushymaso222.theflood.team.TeamManager;

import com.jushymaso222.theflood.config.ServerSettingsSnapshot;
import com.jushymaso222.theflood.network.FloodNetwork;
import com.jushymaso222.theflood.guide.network.SyncServerSettingsPacket;

import com.jushymaso222.theflood.milestone.network.SyncMilestoneSnapshotPacket;
import com.jushymaso222.theflood.progression.milestone.MilestoneManager;
import com.jushymaso222.theflood.progression.milestone.MilestoneSnapshot;

import com.jushymaso222.theflood.elite.drops.boon.BoonData;

import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(
    modid = TheFlood.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class PlayerJoinEvents {
    private static final String PROGRESS_HINT_SHOWN = "theflood_progress_hint_shown";

    private PlayerJoinEvents() {}

    @SubscribeEvent
    public static void onPlayerLoggedIn(
            PlayerEvent.PlayerLoggedInEvent event
    ) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        /*
        * Restore/sync persistent player state.
        */
        TeamManager.syncPlayerTeamReference(
                player
        );

        HeatManager.syncHeatToPlayer(
                player
        );

        syncMilestones(player);

        /*
        * Only show this message once.
        */
        if (
                !player.getPersistentData()
                        .getBoolean(
                                PROGRESS_HINT_SHOWN
                        )
        ) {
            sendProgressHint(
                    player
            );

            player.getPersistentData()
                    .putBoolean(
                            PROGRESS_HINT_SHOWN,
                            true
                    );
        }
    }

    private static void syncMilestones(
                ServerPlayer player
        ) {
        MilestoneSnapshot snapshot =
                MilestoneManager.getSnapshot(
                        player
                );

        FloodNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(
                        () -> player
                ),
                new SyncMilestoneSnapshotPacket(
                        snapshot.progressionValue(),
                        snapshot.achieved(),
                        snapshot.completionHistory()
                )
        );
        }

    private static void sendProgressHint(ServerPlayer player) {
        Component prefix = Component.literal("[The Flood] ")
            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
        
        Component message = Component.literal("Hold TAB to view the current danger level, enemy unlocks, health, and damage.")
            .withStyle(ChatFormatting.GRAY);

        player.sendSystemMessage(
            Component.empty().append(prefix).append(message)
        );
    }

    @SubscribeEvent
    public static void onPlayerRespawn(
            PlayerEvent.PlayerRespawnEvent event
    ) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        TeamManager.syncPlayerTeamReference(player);

        HeatManager.syncHeatToPlayer(player);

        syncMilestones(player);
    }

    @SubscribeEvent
    public static void onPlayerClone(
            PlayerEvent.Clone event
    ) {
        if (
                !(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement)
        ) {
            return;
        }

        /*
        * Preserve Flood progression when Minecraft replaces
        * the ServerPlayer instance, such as after death.
        */
        PlayerFloodData.copy(
                original,
                replacement
        );

        HeatManager.copyMobUnlockAnnouncementState(
                original,
                replacement
        );

        BoonData.copyFrom(
                original,
                replacement
        );

        /*
        * Preserve the one-time progress hint flag.
        */
        boolean hintWasShown =
                original.getPersistentData()
                        .getBoolean(PROGRESS_HINT_SHOWN);

        if (hintWasShown) {
            replacement.getPersistentData()
                    .putBoolean(
                            PROGRESS_HINT_SHOWN,
                            true
                    );
        }
    }
}