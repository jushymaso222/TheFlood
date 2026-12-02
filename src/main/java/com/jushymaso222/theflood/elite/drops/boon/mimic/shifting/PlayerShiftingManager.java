package com.jushymaso222.theflood.elite.drops.boon.mimic.shifting;

import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutation;
import com.jushymaso222.theflood.elite.drops.boon.mimic.PlayerMimicMutationData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.jushymaso222.theflood.elite.drops.boon.mimic.shifting.network.SyncShiftingStatePacket;
import com.jushymaso222.theflood.spawning.SpawnDirector;
import com.jushymaso222.theflood.network.FloodNetwork;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.player.Player;

public final class PlayerShiftingManager {

    private PlayerShiftingManager() {
    }

    public static final long SHIFT_COOLDOWN_TICKS =
            20L * 7L;

    public static final long BACKSTAB_COOLDOWN_TICKS =
            20L * 8L;

    public static final long BACKSTAB_WINDOW_TICKS =
            20L * 2L;

    public static final double SHIFT_MAX_DISTANCE =
            16.0D;

    public static final double BACKSTAB_MAX_DISTANCE =
            16.0D;

    private static final Map<UUID, BackstabSession>
            ACTIVE_BACKSTABS = new HashMap<>();

    public static final double BACKSTAB_DAMAGE_MULTIPLIER = 2.0D;

    public static final int SHIFT_MAX_DROP_SEARCH = 3;

    public static void initialize(ServerPlayer player) {
        long gameTime =
                player.serverLevel().getGameTime();

        PlayerShiftingData.setLastShiftTime(
                player,
                gameTime - SHIFT_COOLDOWN_TICKS
        );

        PlayerShiftingData.setLastBackstabTime(
                player,
                gameTime - BACKSTAB_COOLDOWN_TICKS
        );

        syncTo(player);
    }

    public static void clear(ServerPlayer player) {
        PlayerShiftingData.clear(player);
    }

    public static boolean isValidBackstabTarget(
        Player player,
        LivingEntity target
) {
    if (target == player) return false;
    if (!target.isAlive()) return false;

    return target.distanceTo(player)
            <= BACKSTAB_MAX_DISTANCE;
}

        public static boolean isValidServerBackstabTarget(
        ServerPlayer player,
        LivingEntity target
) {
    if (target == player) {
        return false;
    }

    if (!target.isAlive()) {
        return false;
    }

    if (target.distanceTo(player) > BACKSTAB_MAX_DISTANCE) {
        return false;
    }

    return target.getPersistentData().getBoolean(
            SpawnDirector.FLOOD_CONTROLLED_TAG
    );
}

        public static void handleBackstabHit(
        ServerPlayer player,
        LivingHurtEvent event
) {
    BackstabSession session =
            ACTIVE_BACKSTABS.get(
                    player.getUUID()
            );

    if (session == null) {
        return;
    }

    if (
            event.getEntity().getId()
                    != session.getTargetEntityId()
    ) {
        return;
    }

    /*
     * Empower this hit.
     */
    event.setAmount(
            (float) (
                    event.getAmount()
                            * BACKSTAB_DAMAGE_MULTIPLIER
            )
    );

    /*
     * Successful stab immediately ends the session
     * and returns the player.
     */
    finishBackstab(player);
}

    public static boolean tryBackstab(
        ServerPlayer player,
        int targetEntityId
) {
    if (
            PlayerMimicMutationData.getActiveMutation(player)
                    != PlayerMimicMutation.SHIFTING
    ) {
        return false;
    }

    if (ACTIVE_BACKSTABS.containsKey(player.getUUID())) {
        return false;
    }

    long gameTime =
            player.serverLevel().getGameTime();

    long elapsed =
            gameTime
                    - PlayerShiftingData
                            .getLastBackstabTime(player);

    if (elapsed < BACKSTAB_COOLDOWN_TICKS) {
        syncTo(player);
        return false;
    }

    Entity entity =
            player.serverLevel()
                    .getEntity(targetEntityId);

    if (!(entity instanceof LivingEntity target)) {
        return false;
    }

    if (!isValidServerBackstabTarget(player, target)) {
        return false;
        }

    Vec3 destination =
            findBackstabDestination(
                    player,
                    target
            );

    if (destination == null) {
        return false;
    }

    /*
     * Save where the player started.
     */
    BackstabSession session =
            new BackstabSession(
                    target.getId(),
                    player.position(),
                    player.getYRot(),
                    player.getXRot(),
                    player.level().dimension(),
                    gameTime + BACKSTAB_WINDOW_TICKS
            );

    ACTIVE_BACKSTABS.put(
            player.getUUID(),
            session
    );

    /*
     * Start cooldown.
     */
    PlayerShiftingData.setLastBackstabTime(
            player,
            gameTime
    );

    /*
     * Teleport behind the target.
     */
    /*
 * Calculate the camera rotation from the
 * destination toward the Backstab target.
 */
Vec3 difference =
        target.getEyePosition()
                .subtract(
                        destination.add(
                                0.0D,
                                player.getEyeHeight(),
                                0.0D
                        )
                );

double horizontalDistance =
        Math.sqrt(
                difference.x * difference.x
                        + difference.z * difference.z
        );

float targetYaw =
        (float) (
                Math.toDegrees(
                        Math.atan2(
                                difference.z,
                                difference.x
                        )
                )
                        - 90.0D
        );

float targetPitch =
        (float) (
                -Math.toDegrees(
                        Math.atan2(
                                difference.y,
                                horizontalDistance
                        )
                )
        );

        /*
        * Teleport behind the target AND rotate the
        * player toward it in the same server teleport.
        *
        * Because the rotation is part of the teleport,
        * the local client's camera receives it too.
        */
        player.teleportTo(
                player.serverLevel(),
                destination.x,
                destination.y,
                destination.z,
                targetYaw,
                targetPitch
        );

        player.setYHeadRot(targetYaw);
        player.setYBodyRot(targetYaw);

    /*
     * Freeze the target.
     *
     * We'll enforce this every server tick rather
     * than permanently modifying its AI.
     */
    if (target instanceof Mob mob) {
        mob.getNavigation().stop();
        mob.setDeltaMovement(Vec3.ZERO);
    }

    syncTo(player);

    return true;
}

        private static Vec3 findBackstabDestination(
        ServerPlayer player,
        LivingEntity target
) {
    /*
     * Target's facing direction projected onto
     * the horizontal plane.
     */
    Vec3 facing =
            target.getLookAngle();

    Vec3 horizontalFacing =
            new Vec3(
                    facing.x,
                    0.0D,
                    facing.z
            );

    if (horizontalFacing.lengthSqr() < 0.0001D) {
        horizontalFacing =
                new Vec3(0.0D, 0.0D, 1.0D);
    }

    horizontalFacing =
            horizontalFacing.normalize();

    /*
     * Behind = opposite target's facing direction.
     *
     * Keep enough separation that the player's
     * bounding box doesn't overlap the mob.
     */
    double distance =
            Math.max(
                    1.0D,
                    target.getBbWidth() / 2.0D
                            + player.getBbWidth() / 2.0D
                            + 0.35D
            );

    Vec3 desired =
            target.position()
                    .subtract(
                            horizontalFacing.scale(distance)
                    );

    /*
     * Find solid ground around the desired Y.
     */
    BlockPos samplePos =
            BlockPos.containing(
                    desired.x,
                    target.getY(),
                    desired.z
            );

    /*
     * Check roughly around the target's feet,
     * including slightly above/below.
     */
    for (int offset = 2; offset >= -3; offset--) {

        BlockPos floorPos =
                samplePos.offset(
                        0,
                        offset - 1,
                        0
                );

        Vec3 destination =
                tryStandingOnBlock(
                        player,
                        floorPos,
                        desired.x,
                        desired.z
                );

        if (destination != null) {
            return destination;
        }
    }

    return null;
}

        private static float[] getRotationToTarget(
        ServerPlayer player,
        LivingEntity target
) {
    Vec3 difference =
            target.getEyePosition()
                    .subtract(
                            player.getEyePosition()
                    );

    double horizontalDistance =
            Math.sqrt(
                    difference.x * difference.x
                            + difference.z * difference.z
            );

    float yaw =
            (float) (
                    Math.toDegrees(
                            Math.atan2(
                                    difference.z,
                                    difference.x
                            )
                    )
                            - 90.0D
            );

    float pitch =
            (float) (
                    -Math.toDegrees(
                            Math.atan2(
                                    difference.y,
                                    horizontalDistance
                            )
                    )
            );

    return new float[] {
            yaw,
            pitch
    };
}
        public static void tickBackstabs(
        MinecraftServer server
) {
    for (
            UUID playerId :
            ACTIVE_BACKSTABS.keySet().toArray(UUID[]::new)
    ) {
        ServerPlayer player =
                server.getPlayerList()
                        .getPlayer(playerId);

        if (player == null) {
            ACTIVE_BACKSTABS.remove(playerId);
            continue;
        }

        BackstabSession session =
                ACTIVE_BACKSTABS.get(playerId);

        /*
         * Mutation disappeared while Backstabbing.
         */
        if (
                PlayerMimicMutationData
                        .getActiveMutation(player)
                        != PlayerMimicMutation.SHIFTING
        ) {
            finishBackstab(player);
            continue;
        }

        /*
         * Don't allow dimension shenanigans.
         */
        if (
                player.level().dimension()
                        != session.getReturnDimension()
        ) {
            ACTIVE_BACKSTABS.remove(playerId);
            continue;
        }

        Entity entity =
                player.serverLevel()
                        .getEntity(
                                session.getTargetEntityId()
                        );

        if (entity instanceof LivingEntity target) {

            /*
             * Keep target effectively stunned.
             */
            target.setDeltaMovement(Vec3.ZERO);

            if (target instanceof Mob mob) {
                mob.getNavigation().stop();

                mob.setYRot(mob.yRotO);
                mob.setXRot(mob.xRotO);
            }
        }

        long now =
                player.serverLevel()
                        .getGameTime();

        if (now >= session.getExpiresAt()) {
            finishBackstab(player);
        }
    }
}

        public static void finishBackstab(
        ServerPlayer player
) {
    BackstabSession session =
            ACTIVE_BACKSTABS.remove(
                    player.getUUID()
            );

    if (session == null) {
        return;
    }

    MinecraftServer server =
            player.getServer();

    if (server == null) {
        return;
    }

    ServerLevel returnLevel =
            server.getLevel(
                    session.getReturnDimension()
            );

    if (returnLevel == null) {
        return;
    }

    Vec3 position =
            session.getReturnPosition();

    player.teleportTo(
            returnLevel,
            position.x,
            position.y,
            position.z,
            session.getReturnYRot(),
            session.getReturnXRot()
    );
}

    public static boolean tryShift(ServerPlayer player) {
        if (
            PlayerMimicMutationData.getActiveMutation(player)
                != PlayerMimicMutation.SHIFTING
        ) {
            return false;
        }

        long gameTime =
                player.serverLevel().getGameTime();

        long elapsed =
                gameTime - PlayerShiftingData.getLastShiftTime(player);
            
        if (elapsed < SHIFT_COOLDOWN_TICKS) {
            return false;
        }

        Vec3 safeDestination =
                findSafeShiftDestination(
                        player
                );

        if (safeDestination == null) {
            return false;
        }

        player.teleportTo(
                player.serverLevel(),
                safeDestination.x,
                safeDestination.y,
                safeDestination.z,
                player.getYRot(),
                player.getXRot()
        );

        PlayerShiftingData.setLastShiftTime(
            player,
            gameTime
        );

        syncTo(player);

        return true;
    }

    public static Vec3 findSafeShiftDestination(
        Player player
) {
    Vec3 eyePosition =
            player.getEyePosition();

    Vec3 look =
            player.getLookAngle();

    Vec3 rayEnd =
            eyePosition.add(
                    look.scale(SHIFT_MAX_DISTANCE)
            );

    BlockHitResult hit =
            player.level().clip(
                    new ClipContext(
                            eyePosition,
                            rayEnd,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,
                            player
                    )
            );

    double legalDistance =
            SHIFT_MAX_DISTANCE;

    if (hit.getType() == HitResult.Type.BLOCK) {
        legalDistance =
                eyePosition.distanceTo(
                        hit.getLocation()
                );
    }

        Vec3 bestDestination = null;

    for (
            double distance = 1.0D;
            distance <= legalDistance;
            distance += 0.25D
    ) {
        Vec3 sample =
                eyePosition.add(
                        look.scale(distance)
                );

        Vec3 destination =
                findGroundBelowSample(
                        player,
                        sample
                );

        if (destination != null) {
            bestDestination = destination;
        }
    }

    return bestDestination;
}

        private static Vec3 findGroundBelowSample(
        Player player,
        Vec3 sample
) {
    BlockPos samplePos =
            BlockPos.containing(sample);

    for (
            int drop = 0;
            drop <= SHIFT_MAX_DROP_SEARCH;
            drop++
    ) {
        BlockPos floorPos =
                samplePos.below(drop + 1);

        Vec3 destination =
                tryStandingOnBlock(
                        player,
                        floorPos,
                        sample.x,
                        sample.z
                );

        if (destination != null) {
            return destination;
        }
    }

    return null;
}

        public static void syncTo(
        ServerPlayer player
) {
    long gameTime =
            player.serverLevel().getGameTime();

    long shiftElapsed =
            gameTime
                    - PlayerShiftingData
                            .getLastShiftTime(player);

    long backstabElapsed =
            gameTime
                    - PlayerShiftingData
                            .getLastBackstabTime(player);

    long shiftRemaining =
            Math.max(
                    0L,
                    SHIFT_COOLDOWN_TICKS
                            - shiftElapsed
            );

    long backstabRemaining =
            Math.max(
                    0L,
                    BACKSTAB_COOLDOWN_TICKS
                            - backstabElapsed
            );

    FloodNetwork.CHANNEL.send(
            PacketDistributor.PLAYER.with(
                    () -> player
            ),
            new SyncShiftingStatePacket(
                    shiftRemaining,
                    backstabRemaining
            )
    );
}

    private static Vec3 tryStandingOnBlock(
                Player player,
                BlockPos floorPos,
                double x,
                double z
        ) {
        var state =
                player.level()
                        .getBlockState(floorPos);

        var shape =
                state.getCollisionShape(
                        player.level(),
                        floorPos
                );

        if (shape.isEmpty()) {
                return null;
        }

        double floorHeight =
                shape.max(
                        Direction.Axis.Y
                );

        double standingY =
                floorPos.getY()
                        + floorHeight;

        Vec3 destination =
                new Vec3(
                        x,
                        standingY,
                        z
                );

        AABB destinationBox =
                player.getBoundingBox().move(
                        destination.x - player.getX(),
                        destination.y - player.getY(),
                        destination.z - player.getZ()
                );

        if (
                !player.level().noCollision(
                        player,
                        destinationBox
                )
        ) {
                return null;
        }

        return destination;
        }

}