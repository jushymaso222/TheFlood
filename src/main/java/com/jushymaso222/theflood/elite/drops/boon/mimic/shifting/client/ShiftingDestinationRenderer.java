package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.client.ClientMimicMutationData;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = TheFlood.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public final class ShiftingDestinationRenderer {

    private ShiftingDestinationRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(
            RenderLevelStageEvent event
    ) {
        if (
                event.getStage()
                        != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS
        ) {
            return;
        }

        Minecraft minecraft =
                Minecraft.getInstance();

        if (
                minecraft.player == null
                || minecraft.level == null
        ) {
            return;
        }

        if (
                ClientMimicMutationData.getActiveMutation()
                        != PlayerMimicMutation.SHIFTING
                || !ClientShiftingData.isShiftModeActive()
        ) {
            return;
        }

        Vec3 destination =
                ClientShiftingData.getPreviewDestination();

        if (destination == null) {
            return;
        }

        Camera camera =
                minecraft.gameRenderer.getMainCamera();

        Vec3 cameraPosition =
                camera.getPosition();

        PoseStack poseStack =
                event.getPoseStack();

        poseStack.pushPose();

        poseStack.translate(
                destination.x - cameraPosition.x,
                destination.y - cameraPosition.y,
                destination.z - cameraPosition.z
        );

        /*
         * Face the same direction as the player.
         */
        poseStack.mulPose(
                Axis.YP.rotationDegrees(
                        -minecraft.player.getYRot()
                )
        );

        VertexConsumer consumer =
                minecraft.renderBuffers()
                        .bufferSource()
                        .getBuffer(
                                RenderType.lines()
                        );

        /*
         * Minecraft player dimensions are roughly:
         *
         * width  = 0.6
         * height = 1.8
         *
         * Build a simple humanoid silhouette from boxes.
         */

        renderBox(
                poseStack,
                consumer,

                // Body
                -0.20D,
                0.60D,
                -0.10D,

                0.20D,
                1.40D,
                0.10D
        );

        renderBox(
                poseStack,
                consumer,

                // Head
                -0.20D,
                1.40D,
                -0.20D,

                0.20D,
                1.80D,
                0.20D
        );

        renderBox(
                poseStack,
                consumer,

                // Left leg
                -0.19D,
                0.00D,
                -0.10D,

                -0.01D,
                0.60D,
                0.10D
        );

        renderBox(
                poseStack,
                consumer,

                // Right leg
                0.01D,
                0.00D,
                -0.10D,

                0.19D,
                0.60D,
                0.10D
        );

        renderBox(
                poseStack,
                consumer,

                // Left arm
                -0.32D,
                0.60D,
                -0.09D,

                -0.20D,
                1.38D,
                0.09D
        );

        renderBox(
                poseStack,
                consumer,

                // Right arm
                0.20D,
                0.60D,
                -0.09D,

                0.32D,
                1.38D,
                0.09D
        );

        poseStack.popPose();

        /*
         * Flush line rendering immediately.
         */
        minecraft.renderBuffers()
                .bufferSource()
                .endBatch(
                        RenderType.lines()
                );
    }


    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ
    ) {
        AABB box =
                new AABB(
                        minX,
                        minY,
                        minZ,
                        maxX,
                        maxY,
                        maxZ
                );

        LevelRenderer.renderLineBox(
                poseStack,
                consumer,
                box,

                1.0F,
                0.45F,
                0.10F,
                0.85F
        );
    }
}