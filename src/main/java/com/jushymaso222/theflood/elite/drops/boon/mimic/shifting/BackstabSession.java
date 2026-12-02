package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class BackstabSession {

    private final int targetEntityId;

    private final Vec3 returnPosition;
    private final float returnYRot;
    private final float returnXRot;

    private final ResourceKey<Level> returnDimension;

    private final long expiresAt;


    public BackstabSession(
            int targetEntityId,
            Vec3 returnPosition,
            float returnYRot,
            float returnXRot,
            ResourceKey<Level> returnDimension,
            long expiresAt
    ) {
        this.targetEntityId = targetEntityId;
        this.returnPosition = returnPosition;
        this.returnYRot = returnYRot;
        this.returnXRot = returnXRot;
        this.returnDimension = returnDimension;
        this.expiresAt = expiresAt;
    }

    public int getTargetEntityId() {
        return targetEntityId;
    }

    public Vec3 getReturnPosition() {
        return returnPosition;
    }

    public float getReturnYRot() {
        return returnYRot;
    }

    public float getReturnXRot() {
        return returnXRot;
    }

    public ResourceKey<Level> getReturnDimension() {
        return returnDimension;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}