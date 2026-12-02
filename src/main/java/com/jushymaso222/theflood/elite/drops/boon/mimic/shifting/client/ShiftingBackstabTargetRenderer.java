package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.client.ClientMimicMutationData;
import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.PlayerShiftingManager;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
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
public final class ShiftingBackstabTargetRenderer {

    private ShiftingBackstabTargetRenderer() {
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
                || !ClientShiftingData.isBackstabModeActive()
                || ClientMimicMutationData.getActiveMutation()
                        != PlayerMimicMutation.SHIFTING
        ) {
            return;
        }

        Camera camera =
                minecraft.gameRenderer.getMainCamera();

        Vec3 cameraPos =
                camera.getPosition();

        PoseStack poseStack =
                event.getPoseStack();

        VertexConsumer consumer =
                minecraft.renderBuffers()
                        .bufferSource()
                        .getBuffer(RenderType.lines());

        AABB searchBox =
                minecraft.player
                        .getBoundingBox()
                        .inflate(
                                PlayerShiftingManager
                                        .BACKSTAB_MAX_DISTANCE
                        );

        int selectedId =
                ClientShiftingData
                        .getBackstabTargetEntityId();

        for (
                LivingEntity target :
                minecraft.level.getEntitiesOfClass(
                        LivingEntity.class,
                        searchBox
                )
        ) {
            if (
                    !PlayerShiftingManager
                            .isValidBackstabTarget(
                                    minecraft.player,
                                    target
                            )
            ) {
                continue;
            }

            AABB box =
                    target.getBoundingBox()
                            .move(
                                    -cameraPos.x,
                                    -cameraPos.y,
                                    -cameraPos.z
                            )
                            .inflate(0.04D);

            boolean selected =
                    target.getId() == selectedId;

            if (selected) {
                LevelRenderer.renderLineBox(
                        poseStack,
                        consumer,
                        box,
                        1.0F,
                        0.75F,
                        0.15F,
                        1.0F
                );
            } else {
                LevelRenderer.renderLineBox(
                        poseStack,
                        consumer,
                        box,
                        1.0F,
                        0.25F,
                        0.10F,
                        0.65F
                );
            }
        }

        minecraft.renderBuffers()
                .bufferSource()
                .endBatch(RenderType.lines());
    }
}