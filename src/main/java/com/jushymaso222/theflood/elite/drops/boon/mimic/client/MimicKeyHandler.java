package com.jushymaso222.theflood.elite.drops.boon.mimic.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.client.ClientMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client.ClientSpikedData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.network.SpikedActionPacket;
import com.jushymaso222.theflood.network.FloodNetwork;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client.ClientShiftingData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network.RequestBackstabTargetsPacket;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.client.ClientFrenziedData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.network.ActivateBerserkPacket;
import net.minecraft.client.Minecraft;

@Mod.EventBusSubscriber(
    modid = TheFlood.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
)
public final class MimicKeyHandler {

    private MimicKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        ClientSpikedData.tick();
        ClientShiftingData.tick();

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.level == null) {
            ClientFrenziedData.clear();
            return;
        }

        while (MimicKeyMappings.EFFECT_PRIMARY.consumeClick()) {
            PlayerMimicMutation mutation =
                    ClientMimicMutationData.getActiveMutation();

            if (mutation == null) {
                return;
            }

            switch (mutation) {
                case SPIKED -> FloodNetwork.CHANNEL.sendToServer(
                        new SpikedActionPacket()
                    );

                case SHIFTING -> {
                    if (
                            ClientShiftingData
                                    .getShiftCooldownRemainingTicks()
                                    <= 0L
                    ) {
                        ClientShiftingData.toggleShiftMode();
                    }
                }
                case FRENZIED -> {

                    if (ClientFrenziedData.hasFullRage()
                            && !ClientFrenziedData.isBerserkActive()) {

                        FloodNetwork.CHANNEL.sendToServer(
                                new ActivateBerserkPacket()
                        );
                    }
                }
            }
        }

        while (MimicKeyMappings.EFFECT_SECONDARY.consumeClick()) {
            PlayerMimicMutation mutation =
                    ClientMimicMutationData.getActiveMutation();

            if (mutation == null) {
                return;
            }

            switch (mutation) {
                case SHIFTING -> {
                    if (
                            ClientShiftingData
                                    .getBackstabCooldownRemainingTicks()
                                    <= 0L
                    ) {
                        ClientShiftingData.toggleBackstabMode();

                        if (ClientShiftingData.isBackstabModeActive()) {

                            ClientShiftingData
                                    .clearFloodBackstabTargets();

                            FloodNetwork.CHANNEL.sendToServer(
                                    new RequestBackstabTargetsPacket()
                            );
                        }
                    }
                }

                default -> {
                }
            }
        }
    }

}