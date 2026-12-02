package com.jushymaso222.theflood.elite.drops.boon.mimic.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.SpikedShieldMode;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client.ClientSpikedData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client.ClientShiftingData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.undying.client.ClientUndyingData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.jushymaso222.theflood.elite.drops.boon.mimic.frenzied.client.ClientFrenziedData;
import net.minecraft.util.Mth;
import java.util.Locale;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        value = Dist.CLIENT
)
public final class MimicMutationHud {

    private static final int BAR_WIDTH =
            90;

    private static final int HUD_WIDTH =
                182;

        private static final int BAR_HEIGHT =
                7;

    private static final int SPIKED_RANGED_COLOR =
            0xFF58A6FF;

    private static final int SPIKED_MELEE_COLOR =
            0xFFFFA24C;

    private static final int SHIFTING_COLOR =
            0xFFFFA24C;

    private static final int UNDYING_COLOR =
            0xFF62D68B;

    private static final int FRENZIED_COLOR =
                0xFFD95032;

        private static final int FRENZIED_BACKGROUND =
                0xDD351919;

        private static final int FRENZIED_COMBAT_COLOR =
                0xFFFF5555;

        private static final int FRENZIED_CALMING_COLOR =
                0xFFFFAA33;

        private static final int FRENZIED_IDLE_COLOR =
                0xFFAAAAAA;

        private static final int FRENZIED_BERSERK_COLOR =
                0xFFFF3333;

    private static final int COMMANDER_COLOR =
            0xFFB06CFF;


    private MimicMutationHud() {
    }


    @SubscribeEvent
    public static void onRenderGui(
            RenderGuiOverlayEvent.Post event
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.options.keyPlayerList.isDown()) {
                return;
        }

        if (
                !ClientMimicMutationData.hasActiveMutation()
        ) {
            return;
        }

        if (
                minecraft.player == null
                || minecraft.options.hideGui
        ) {
            return;
        }

        GuiGraphics graphics =
                event.getGuiGraphics();

        PlayerMimicMutation mutation =
                ClientMimicMutationData.getActiveMutation();

        int screenWidth =
                minecraft.getWindow()
                        .getGuiScaledWidth();

        int screenHeight =
                minecraft.getWindow()
                        .getGuiScaledHeight();


        /*
         * Vanilla hotbar is 22 pixels tall.
         *
         * Anchor the mutation HUD immediately above it.
         */

        int centerX =
                screenWidth / 2;

        int hotbarTop =
                screenHeight - 22;

        int barX =
                centerX - 91;

        int barY =
                hotbarTop - 50;

        int hudLeft =
                centerX - 91;

        int hudRight =
                hudLeft + HUD_WIDTH;


        boolean isUndyingDowned =
                mutation == PlayerMimicMutation.UNDYING
                && ClientUndyingData.isDowned();

        if (!isUndyingDowned) {
        renderMutationName(
                graphics,
                minecraft,
                mutation,
                barX,
                barY
        );
        }

        if (mutation == PlayerMimicMutation.SPIKED) {

                renderSpikedBar(
                        graphics,
                        hudLeft,
                        barY + 10
                );

                long switchCooldownRemainingSeconds =
                        (ClientSpikedData.getSwitchCooldownRemainingTicks() + 19L) / 20L;

                Component modeName =
                        Component.literal(
                                ClientSpikedData.getShieldMode()
                                        == SpikedShieldMode.RANGED
                                        ? "Ranged"
                                        : "Melee"
                        );

                if (switchCooldownRemainingSeconds > 0L) {
                        modeName =
                                modeName.copy()
                                        .append(
                                                " "
                                                        + switchCooldownRemainingSeconds
                                                        + "s"
                                        );
                }

                renderRightAlignedText(
                        graphics,
                        minecraft,
                        modeName,
                        hudRight,
                        barY + 10,
                        0xFFFFFFFF
                );

                Component primaryKey =
                        MimicKeyMappings.EFFECT_PRIMARY
                                .getTranslatedKeyMessage();

                Component primaryText =
                        Component.literal("[")
                                .append(primaryKey)
                                .append("] Switch Mode");

                renderRightAlignedText(
                        graphics,
                        minecraft,
                        primaryText,
                        hudRight,
                        barY,
                        0xFFFFFFFF
                );

                } else if (mutation == PlayerMimicMutation.SHIFTING) {

                        renderShiftingHud(
                                graphics,
                                minecraft,
                                hudLeft,
                                hudRight,
                                barY
                        );

                } else if (mutation == PlayerMimicMutation.UNDYING) {

                        renderUndyingHud(
                                graphics,
                                minecraft,
                                hudLeft,
                                hudRight,
                                barY
                        );
                } else if (mutation == PlayerMimicMutation.FRENZIED) {

                        renderFrenziedHud(
                                graphics,
                                minecraft,
                                hudLeft,
                                hudRight,
                                barY
                        );

                } else {

                        renderPlaceholderBar(
                                graphics,
                                mutation,
                                hudLeft,
                                barY + 10
                        );
                }
    }


private static void renderFrenziedHud(
        GuiGraphics graphics,
        Minecraft minecraft,
        int hudLeft,
        int hudRight,
        int y
) {
    float rage =
            ClientFrenziedData.getRage();

    boolean berserk =
            ClientFrenziedData.isBerserkActive();

    boolean inCombat =
            ClientFrenziedData.isInCombat();

    int graceTicks =
            ClientFrenziedData.getGraceTicks();

    int berserkTicks =
            ClientFrenziedData.getBerserkTicks();


    // =========================
    // Combat status
    // =========================

    Component status;
    int statusColor;

    if (berserk) {

        status = Component.literal(
                "BERSERK ACTIVE"
        );

        statusColor = FRENZIED_BERSERK_COLOR;

    } else if (inCombat) {

        status = Component.literal(
                "IN COMBAT"
        );

        statusColor = FRENZIED_COMBAT_COLOR;

    } else if (graceTicks > 0) {

        status = Component.literal(
                String.format(
                        Locale.ROOT,
                        "CALMING DOWN (%.1fs)",
                        graceTicks / 20.0F
                )
        );

        statusColor = FRENZIED_CALMING_COLOR;

    } else {

        status = Component.literal(
                "OUT OF COMBAT"
        );

        statusColor = FRENZIED_IDLE_COLOR;
    }

    /*
     * Fit the combat status into the available
     * space beside the mutation name.
     */
    int mutationNameWidth =
            minecraft.font.width("Mutation: Frenzied");

    int availableWidth =
            hudRight - hudLeft - mutationNameWidth - 4;

    int statusWidth =
            minecraft.font.width(status);

    float statusScale =
            statusWidth > availableWidth
                    ? Math.max(
                            0.1F,
                            availableWidth / (float) statusWidth
                    )
                    : 1.0F;

    graphics.pose().pushPose();

    graphics.pose().translate(
            hudRight,
            y + (9.0F * (1.0F - statusScale)) / 2.0F,
            0.0F
    );

    graphics.pose().scale(
            statusScale,
            statusScale,
            1.0F
    );

    graphics.drawString(
            minecraft.font,
            status,
            -statusWidth,
            0,
            statusColor,
            true
    );

    graphics.pose().popPose();


    // =========================
    // Rage / Berserk bar
    // =========================

    float progress =
            Mth.clamp(
                    rage / 100.0F,
                    0.0F,
                    1.0F
            );

    renderFrenziedBar(
            graphics,
            hudLeft,
            y + 10,
            hudRight - hudLeft,
            progress,
            berserk
    );


    // =========================
    // Bottom-left ability text
    // =========================

    Component abilityText;
    int abilityColor;

    if (berserk) {

        abilityText = Component.literal(
                "Berserk"
        );

        abilityColor = FRENZIED_BERSERK_COLOR;

    } else if (ClientFrenziedData.hasFullRage()) {

        Component primaryKey =
                MimicKeyMappings.EFFECT_PRIMARY
                        .getTranslatedKeyMessage();

        abilityText =
                Component.literal("[")
                        .append(primaryKey)
                        .append("] Activate Berserk");

        abilityColor = FRENZIED_CALMING_COLOR;

    } else {

        abilityText = Component.literal(
                "Rage"
        );

        abilityColor = 0xFFFFFFFF;
    }

    graphics.drawString(
            minecraft.font,
            abilityText,
            hudLeft,
            y + 20,
            abilityColor,
            true
    );


    // =========================
    // Bottom-right value
    // =========================

    Component valueText;

    if (berserk) {

        valueText = Component.literal(
                String.format(
                        Locale.ROOT,
                        "%.1fs",
                        berserkTicks / 20.0F
                )
        );

    } else {

        valueText = Component.literal(
                (int) Math.floor(rage) + "%"
        );
    }

    renderRightAlignedText(
            graphics,
            minecraft,
            valueText,
            hudRight,
            y + 20,
            0xFFFFFFFF
    );
}

        private static void renderFrenziedBar(
        GuiGraphics graphics,
        int x,
        int y,
        int width,
        float progress,
        boolean berserk
) {
    progress = Mth.clamp(
            progress,
            0.0F,
            1.0F
    );

    graphics.fill(
            x,
            y,
            x + width,
            y + BAR_HEIGHT,
            FRENZIED_BACKGROUND
    );

    int innerWidth = width - 2;

    int fillWidth = Math.round(
            innerWidth * progress
    );

    int color =
            berserk
                    ? FRENZIED_BERSERK_COLOR
                    : FRENZIED_COLOR;

    if (fillWidth > 0) {

        graphics.fill(
                x + 1,
                y + 1,
                x + 1 + fillWidth,
                y + BAR_HEIGHT - 1,
                color
        );
    }

    renderBarBorder(
            graphics,
            x,
            y,
            width
    );
}

    private static void renderUndyingHud(
        GuiGraphics graphics,
        Minecraft minecraft,
        int hudLeft,
        int hudRight,
        int y
) {
    /*
     * =========================
     * NORMAL / READY
     * =========================
     */

    if (!ClientUndyingData.isDowned()) {

        Component status =
                Component.literal("Regenerating");

        renderRightAlignedText(
                graphics,
                minecraft,
                status,
                hudRight,
                y,
                UNDYING_COLOR
        );

        /*
         * Passive-state bar.
         *
         * Full green bar communicates that Undying is
         * currently available without inventing a cooldown.
         */
        // renderUndyingBar(
        //         graphics,
        //         hudLeft,
        //         y + 10,
        //         1.0F,
        //         UNDYING_COLOR
        // );

        return;
    }


    /*
     * =========================
     * DOWNED
     * =========================
     */

    long remainingTicks =
            ClientUndyingData.getRemainingTicks();

    double seconds =
            remainingTicks / 20.0D;

    float progress =
            Math.max(
                    0.0F,
                    Math.min(
                            1.0F,
                            remainingTicks / 200.0F
                    )
            );


    /*
     * During the first portion of the state, tell the
     * player what they actually need to do.
     *
     * Once time gets low, the countdown itself becomes
     * the important information.
     */
    Component instruction;

    if (remainingTicks > 60L) {
        instruction =
                Component.literal(
                        "KILL TO REVIVE"
                );
    } else {
        instruction =
                Component.literal(
                        "DON'T DIE"
                );
    }

    graphics.drawString(
            minecraft.font,
            instruction,
            hudLeft,
            y,
            0xFFFF5555,
            true
    );


    Component timer =
            Component.literal(
                    String.format(
                            "%.1f",
                            seconds
                    )
            );

    int timerColor;

    if (remainingTicks <= 60L) {
        timerColor =
                0xFFFF3333;
    } else if (remainingTicks <= 120L) {
        timerColor =
                0xFFFF7777;
    } else {
        timerColor =
                0xFFFFFFFF;
    }

    renderRightAlignedText(
            graphics,
            minecraft,
            timer,
            hudRight,
            y,
            timerColor
    );


    /*
     * Full 182px countdown bar.
     *
     * Unlike the normal 90px mutation bars, this deliberately
     * occupies the entire Mimic HUD width because there are no
     * primary/secondary actions competing for this space.
     */
    renderUndyingCountdownBar(
            graphics,
            hudLeft,
            y + 10,
            progress,
            hudRight - hudLeft
    );
}

        private static void renderUndyingBar(
        GuiGraphics graphics,
        int x,
        int y,
        float progress,
        int color
) {
    progress =
            Math.max(
                    0.0F,
                    Math.min(
                            1.0F,
                            progress
                    )
            );

    graphics.fill(
            x,
            y,
            x + BAR_WIDTH,
            y + BAR_HEIGHT,
            0xCC111318
    );

    int fillWidth =
            (int) (
                    BAR_WIDTH * progress
            );

    if (fillWidth > 0) {
        graphics.fill(
                x + 1,
                y + 1,
                x + Math.max(
                        1,
                        fillWidth - 1
                ),
                y + BAR_HEIGHT - 1,
                color
        );
    }

    renderBarBorder(
            graphics,
            x,
            y,
            BAR_WIDTH
    );
}


private static void renderUndyingCountdownBar(
        GuiGraphics graphics,
        int x,
        int y,
        float progress,
        int width
) {
    progress =
            Math.max(
                    0.0F,
                    Math.min(
                            1.0F,
                            progress
                    )
            );

    graphics.fill(
            x,
            y,
            x + width,
            y + BAR_HEIGHT,
            0xDD110A0A
    );

    int fillWidth =
            (int) (
                    width * progress
            );

    /*
     * Gradually transition from the normal Undying green
     * into danger red as the clock disappears.
     */
    int color;

    if (progress > 0.60F) {
        color = UNDYING_COLOR;
    } else if (progress > 0.30F) {
        color = 0xFFFFA23A;
    } else {
        color = 0xFFFF3333;
    }

    if (fillWidth > 0) {
        graphics.fill(
                x + 1,
                y + 1,
                x + Math.max(
                        1,
                        fillWidth - 1
                ),
                y + BAR_HEIGHT - 1,
                color
        );
    }

    renderBarBorder(
            graphics,
            x,
            y,
            width
    );
}


private static void renderBarBorder(
        GuiGraphics graphics,
        int x,
        int y,
        int width
) {
    graphics.fill(
            x,
            y,
            x + width,
            y + 1,
            0xFF777777
    );

    graphics.fill(
            x,
            y + BAR_HEIGHT - 1,
            x + width,
            y + BAR_HEIGHT,
            0xFF777777
    );

    graphics.fill(
            x,
            y,
            x + 1,
            y + BAR_HEIGHT,
            0xFF777777
    );

    graphics.fill(
            x + width - 1,
            y,
            x + width,
            y + BAR_HEIGHT,
            0xFF777777
    );
}

    private static void renderShiftingHud(
        GuiGraphics graphics,
        Minecraft minecraft,
        int hudLeft,
        int hudRight,
        int y
) {
    /*
     * =========================
     * SHIFT MODE
     * =========================
     */
    if (ClientShiftingData.isShiftModeActive()) {

        Component confirmText =
                Component.literal("[LMB] Shift");

        Component cancelText =
                Component.literal("[RMB] Cancel");

        graphics.drawString(
                minecraft.font,
                confirmText,
                hudLeft,
                y + 10,
                0xFFFFFFFF,
                true
        );

        renderRightAlignedText(
                graphics,
                minecraft,
                cancelText,
                hudRight,
                y + 10,
                0xFFFFFFFF
        );

        return;
    }

    /*
     * =========================
     * BACKSTAB MODE
     * =========================
     */
    if (ClientShiftingData.isBackstabModeActive()) {

        int targetId =
                ClientShiftingData
                        .getBackstabTargetEntityId();

        /*
         * Only show Backstab as confirmable when
         * we actually have a selected target.
         */
        Component confirmText;

        if (targetId != -1) {
            confirmText =
                    Component.literal("[LMB] Backstab");
        } else {
            confirmText =
                    Component.literal("Select Target");
        }

        Component cancelText =
                Component.literal("[RMB] Cancel");

        graphics.drawString(
                minecraft.font,
                confirmText,
                hudLeft,
                y + 10,
                0xFFFFFFFF,
                true
        );

        renderRightAlignedText(
                graphics,
                minecraft,
                cancelText,
                hudRight,
                y + 10,
                0xFFFFFFFF
        );

        return;
    }

    /*
     * =========================
     * NORMAL SHIFTING HUD
     * =========================
     */

    Component primaryKey =
            MimicKeyMappings.EFFECT_PRIMARY
                    .getTranslatedKeyMessage();

    Component secondaryKey =
            MimicKeyMappings.EFFECT_SECONDARY
                    .getTranslatedKeyMessage();

    long shiftCooldownTicks =
            ClientShiftingData
                    .getShiftCooldownRemainingTicks();

    long backstabCooldownTicks =
            ClientShiftingData
                    .getBackstabCooldownRemainingTicks();

    /*
     * SHIFT
     */
    Component shiftText;

    if (shiftCooldownTicks > 0L) {

        double seconds =
                shiftCooldownTicks / 20.0D;

        shiftText =
                Component.literal(
                        String.format(
                                "Shift: %.1fs",
                                seconds
                        )
                );

    } else {

        shiftText =
                Component.literal("[")
                        .append(primaryKey)
                        .append("] Shift");
    }

    /*
     * BACKSTAB
     */
    Component backstabText;

    if (backstabCooldownTicks > 0L) {

        double seconds =
                backstabCooldownTicks / 20.0D;

        backstabText =
                Component.literal(
                        String.format(
                                "Backstab: %.1fs",
                                seconds
                        )
                );

    } else {

        backstabText =
                Component.literal("[")
                        .append(secondaryKey)
                        .append("] Backstab");
    }

    /*
     * Backstab = left
     * Shift     = right
     */
    graphics.drawString(
            minecraft.font,
            backstabText,
            hudLeft,
            y + 10,
            0xFFFFFFFF,
            true
    );

    renderRightAlignedText(
            graphics,
            minecraft,
            shiftText,
            hudRight,
            y + 10,
            0xFFFFFFFF
    );
}

    private static void renderSpikedBar(
        GuiGraphics graphics,
        int x,
        int y
) {
    float shield =
            ClientSpikedData.getShield();

    float maxShield =
            ClientSpikedData.getMaxShield();

    float progress =
            maxShield > 0.0F
                    ? shield / maxShield
                    : 0.0F;

    progress =
            Math.max(
                    0.0F,
                    Math.min(
                            1.0F,
                            progress
                    )
            );

    graphics.fill(
            x,
            y,
            x + BAR_WIDTH,
            y + BAR_HEIGHT,
            0xCC111318
    );

    int fillWidth =
            (int) (
                    BAR_WIDTH * progress
            );

    int shieldColor =
                ClientSpikedData.getShieldMode() == SpikedShieldMode.RANGED
                        ? SPIKED_RANGED_COLOR
                        : SPIKED_MELEE_COLOR;

    if (fillWidth > 0) {
        graphics.fill(
                x + 1,
                y + 1,
                x + fillWidth - 1,
                y + BAR_HEIGHT - 1,
                shieldColor
        );
    }

    graphics.fill(
            x,
            y,
            x + BAR_WIDTH,
            y + 1,
            0xFF777777
    );

    graphics.fill(
            x,
            y + BAR_HEIGHT - 1,
            x + BAR_WIDTH,
            y + BAR_HEIGHT,
            0xFF777777
    );

    graphics.fill(
            x,
            y,
            x + 1,
            y + BAR_HEIGHT,
            0xFF777777
    );

    graphics.fill(
            x + BAR_WIDTH - 1,
            y,
            x + BAR_WIDTH,
            y + BAR_HEIGHT,
            0xFF777777
    );
}

    private static void renderRightAlignedText(
                GuiGraphics graphics,
                Minecraft minecraft,
                Component text,
                int rightX,
                int y,
                int color
        ) {
        int textWidth =
                minecraft.font.width(
                        text
                );

        graphics.drawString(
                minecraft.font,
                text,
                rightX - textWidth,
                y,
                color,
                true
        );
        }


    private static void renderMutationName(
            GuiGraphics graphics,
            Minecraft minecraft,
            PlayerMimicMutation mutation,
            int x,
            int y
    ) {
        graphics.drawString(
                minecraft.font,
                "Mutation: " + mutation.displayName(),
                x,
                y,
                0xFFFFFFFF,
                true
        );
    }


    private static void renderPlaceholderBar(
            GuiGraphics graphics,
            PlayerMimicMutation mutation,
            int x,
            int y
    ) {
        int color =
                getMutationColor(
                        mutation
                );

        /*
         * Dark backing.
         */
        graphics.fill(
                x,
                y,
                x + BAR_WIDTH,
                y + BAR_HEIGHT,
                0xCC111318
        );


        /*
         * Temporary 75% fill so we can design the HUD
         * before real mutation state exists.
         */
        int fillWidth =
                (int) (
                        BAR_WIDTH * 0.75F
                );

        graphics.fill(
                x + 1,
                y + 1,
                x + fillWidth - 1,
                y + BAR_HEIGHT - 1,
                color
        );


        /*
         * Simple border.
         */
        graphics.fill(
                x,
                y,
                x + BAR_WIDTH,
                y + 1,
                0xFF777777
        );

        graphics.fill(
                x,
                y + BAR_HEIGHT - 1,
                x + BAR_WIDTH,
                y + BAR_HEIGHT,
                0xFF777777
        );

        graphics.fill(
                x,
                y,
                x + 1,
                y + BAR_HEIGHT,
                0xFF777777
        );

        graphics.fill(
                x + BAR_WIDTH - 1,
                y,
                x + BAR_WIDTH,
                y + BAR_HEIGHT,
                0xFF777777
        );
    }


    private static int getMutationColor(
            PlayerMimicMutation mutation
    ) {
        return switch (mutation) {
            case SPIKED ->
                    SPIKED_RANGED_COLOR;

            case SHIFTING ->
                    SHIFTING_COLOR;

            case UNDYING ->
                    UNDYING_COLOR;

            case FRENZIED ->
                    FRENZIED_COLOR;

            case COMMANDER ->
                    COMMANDER_COLOR;
        };
    }
}