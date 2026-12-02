package com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.client;

import com.jushymaso222.theflood.TheFlood;
import com.jushymaso222.theflood.elite.drops.boon.mimic.spiked.SpikedShieldMode;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(
    modid = TheFlood.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
)

public final class SpikedShieldRenderer {

    private static final ResourceLocation WHITE_TEXTURE =
            new ResourceLocation(
                TheFlood.MOD_ID,
                "textures/entity/elite_glow.png"
            );

    private static final int LATITUDE_SEGMENTS = 20;
    private static final int LONGITUDE_SEGMENTS = 32;

    private static final float BASE_ALPHA = 0.10F;
    private static final float PULSE_ALPHA = 0.04F;

    private static final float PULSE_SPEED = 0.06F;
    private static final float PULSE_SCALE = 0.015F;

    private SpikedShieldRenderer() {
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {

        ClientSpikedVisualData.SpikedVisualState state =
                ClientSpikedVisualData.get(
                        event.getEntity().getUUID()
                );

        if (state == null) {
            return;
        }

        if (state.shield() <= 0.0F) {
            return;
        }

        SpikedShieldMode mode =
                state.mode();

        int shieldColor =
            mode == SpikedShieldMode.RANGED
                ? 0xFF58A6FF
                : 0xFFFFA24C;

        float strength =
            state.maxShield() > 0.0F
                    ? state.shield() / state.maxShield()
                    : 0.0F;

        float red =
                ((shieldColor >> 16) & 0xFF) / 255.0F;

        float green =
                ((shieldColor >> 8) & 0xFF) / 255.0F;

        float blue =
                (shieldColor & 0xFF) / 255.0F;

        float ageInTicks =
            event.getEntity().tickCount
                + event.getPartialTick();

        float rawPulse =
        (float) Math.sin(
                ageInTicks * PULSE_SPEED
        );

        float normalizedPulse =
                (rawPulse + 1.0F) * 0.5F;

        float alpha =
                BASE_ALPHA
                        + normalizedPulse * PULSE_ALPHA;

        float strengthAlpha =
                0.65F + 0.35F * strength;

        alpha *= strengthAlpha;

        float pulseScale =
                1.0F
                        + rawPulse * PULSE_SCALE;

        float radiusX = 0.80F * pulseScale;
        float radiusY = 1.15F * pulseScale;
        float radiusZ = 0.80F * pulseScale;

        VertexConsumer buffer =
                event.getMultiBufferSource().getBuffer(
                        RenderType.entityTranslucentEmissive(
                                WHITE_TEXTURE
                        )
                );

        PoseStack poseStack =
                event.getPoseStack();


        poseStack.pushPose();

        poseStack.translate(
                0.0D,
                0.9D,
                0.0D
        );

        renderEllipsoid(
                poseStack,
                buffer,
                radiusX,
                radiusY,
                radiusZ,
                red,
                green,
                blue,
                alpha,
                event.getPackedLight()
        );
       
        poseStack.popPose();
    }

    private static void renderEllipsoid(
            PoseStack poseStack,
            VertexConsumer buffer,
            float radiusX,
            float radiusY,
            float radiusZ,
            float red,
            float green,
            float blue,
            float alpha,
            int packedLight
    ) {
        PoseStack.Pose pose =
                poseStack.last();

        Matrix4f matrix =
                pose.pose();

        Matrix3f normalMatrix =
                pose.normal();


        for (
                int latitude = 0;
                latitude < LATITUDE_SEGMENTS;
                latitude++
        ) {
            float theta1 =
                    (float) Math.PI
                            * latitude
                            / LATITUDE_SEGMENTS;

            float theta2 =
                    (float) Math.PI
                            * (latitude + 1)
                            / LATITUDE_SEGMENTS;


            for (
                    int longitude = 0;
                    longitude < LONGITUDE_SEGMENTS;
                    longitude++
            ) {
                float phi1 =
                        (float) (
                                Math.PI
                                        * 2.0D
                                        * longitude
                                        / LONGITUDE_SEGMENTS
                        );

                float phi2 =
                        (float) (
                                Math.PI
                                        * 2.0D
                                        * (longitude + 1)
                                        / LONGITUDE_SEGMENTS
                        );


                /*
                 * Four corners of one sphere quad.
                 */
                emitVertex(
                        buffer,
                        matrix,
                        normalMatrix,
                        theta1,
                        phi1,
                        radiusX,
                        radiusY,
                        radiusZ,
                        red,
                        green,
                        blue,
                        alpha,
                        packedLight
                );

                emitVertex(
                        buffer,
                        matrix,
                        normalMatrix,
                        theta2,
                        phi1,
                        radiusX,
                        radiusY,
                        radiusZ,
                        red,
                        green,
                        blue,
                        alpha,
                        packedLight
                );

                emitVertex(
                        buffer,
                        matrix,
                        normalMatrix,
                        theta2,
                        phi2,
                        radiusX,
                        radiusY,
                        radiusZ,
                        red,
                        green,
                        blue,
                        alpha,
                        packedLight
                );

                emitVertex(
                        buffer,
                        matrix,
                        normalMatrix,
                        theta1,
                        phi2,
                        radiusX,
                        radiusY,
                        radiusZ,
                        red,
                        green,
                        blue,
                        alpha,
                        packedLight
                );
            }
        }
    }


    private static void emitVertex(
            VertexConsumer buffer,
            Matrix4f matrix,
            Matrix3f normalMatrix,
            float theta,
            float phi,
            float radiusX,
            float radiusY,
            float radiusZ,
            float red,
            float green,
            float blue,
            float alpha,
            int packedLight
    ) {
        float sinTheta =
                (float) Math.sin(
                        theta
                );

        float cosTheta =
                (float) Math.cos(
                        theta
                );

        float cosPhi =
                (float) Math.cos(
                        phi
                );

        float sinPhi =
                (float) Math.sin(
                        phi
                );


        float normalX =
                sinTheta
                        * cosPhi;

        float normalY =
                cosTheta;

        float normalZ =
                sinTheta
                        * sinPhi;


        float x =
                normalX
                        * radiusX;

        float y =
                normalY
                        * radiusY;

        float z =
                normalZ
                        * radiusZ;


        /*
         * Basic spherical UV projection.
         *
         * Since we're using a solid white texture,
         * the actual UV values barely matter.
         */
        float u =
                phi
                        / (
                        (float) Math.PI
                                * 2.0F
                );

        float v =
                theta
                        / (float) Math.PI;


        buffer.vertex(
                        matrix,
                        x,
                        y,
                        z
                )
                .color(
                        red,
                        green,
                        blue,
                        alpha
                )
                .uv(
                        u,
                        v
                )
                .overlayCoords(
                        0
                )
                .uv2(
                        packedLight
                )
                .normal(
                        normalMatrix,
                        normalX,
                        normalY,
                        normalZ
                )
                .endVertex();
    }
}