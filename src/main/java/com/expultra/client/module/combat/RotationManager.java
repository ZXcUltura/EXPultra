package com.expultra.client.module.combat;

import com.expultra.mixin.ServerboundMovePlayerPacketAccessor;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

public final class RotationManager {
    private float targetYaw;
    private float targetPitch;
    private float spoofYaw;
    private float spoofPitch;
    private boolean isSpoofing;
    private float serverYaw;
    private float serverPitch;
    private boolean hasServerAngles;

    public void clear() {
        isSpoofing = false;
        hasServerAngles = false;
    }

    public void reset() {
        isSpoofing = false;
    }

    public boolean isSpoofing() {
        return isSpoofing;
    }

    public boolean hasSpoofRotation(boolean moduleEnabled) {
        return moduleEnabled && isSpoofing;
    }

    public float getTargetYaw() {
        return targetYaw;
    }

    public float getTargetPitch() {
        return targetPitch;
    }

    public float getSpoofYaw() {
        return spoofYaw;
    }

    public float getSpoofPitch() {
        return spoofPitch;
    }

    public void updateForTarget(LivingEntity player, LivingEntity target, KillAuraModule.HitboxPart part, double predictionTicks, Vec3 hitboxOffset, KillAuraModule.RotationMode rotationMode, boolean fixedMovement) {
        float[] rotations = calculateAimRotations(player, target, part, predictionTicks, hitboxOffset);
        targetYaw = rotations[0];
        targetPitch = rotations[1];
        applyLimitedRotations(player.getYRot(), player.getXRot(), player, target, rotationMode, fixedMovement);
        isSpoofing = true;
    }

    public void applyToMovePacket(ServerboundMovePlayerPacket packet) {
        if (!isSpoofing) {
            return;
        }
        ServerboundMovePlayerPacketAccessor accessor = (ServerboundMovePlayerPacketAccessor) packet;
        accessor.setYRot(spoofYaw);
        accessor.setXRot(spoofPitch);
        accessor.setHasRot(true);
        serverYaw = spoofYaw;
        serverPitch = spoofPitch;
        hasServerAngles = true;
    }

    public void setRotations(float yaw, float pitch) {
        targetYaw = yaw;
        targetPitch = pitch;
        spoofYaw = yaw;
        spoofPitch = pitch;
        isSpoofing = true;
    }

    public float getServerYaw() {
        return hasServerAngles ? serverYaw : spoofYaw;
    }

    public float getServerPitch() {
        return hasServerAngles ? serverPitch : spoofPitch;
    }

    public boolean isWithinAngleToTarget(float maxYawDiff, float maxPitchDiff) {
        float yawDiff = Math.abs(Mth.wrapDegrees(targetYaw - spoofYaw));
        float pitchDiff = Math.abs(targetPitch - spoofPitch);
        return yawDiff <= maxYawDiff && pitchDiff <= maxPitchDiff;
    }

    private void applyLimitedRotations(float playerYaw, float playerPitch, LivingEntity player, LivingEntity target, KillAuraModule.RotationMode rotationMode, boolean fixedMovement) {
        float currentYaw = hasServerAngles ? serverYaw : (isSpoofing ? spoofYaw : playerYaw);
        float currentPitch = hasServerAngles ? serverPitch : (isSpoofing ? spoofPitch : playerPitch);
        float deltaYaw = Mth.wrapDegrees(targetYaw - currentYaw);
        float deltaPitch = targetPitch - currentPitch;

        float yawSpeed = fixedMovement ? 1.0F : (float) ThreadLocalRandom.current().nextDouble(0.8D, 1.3D);
        float pitchSpeed = fixedMovement ? 1.0F : (float) ThreadLocalRandom.current().nextDouble(0.8D, 1.3D);
        float distanceFactor = Mth.clamp((float) target.distanceTo(player) / 3.0F, 0.6F, 1.25F);
        float baseStep = rotationMode == KillAuraModule.RotationMode.SMOOTH ? 15.0F : 30.0F;
        float maxStep = baseStep * distanceFactor;
        if (Math.abs(deltaYaw) < 12.0F) {
            maxStep *= 0.55F;
        }
        if (Math.abs(deltaPitch) < 10.0F) {
            maxStep *= 0.70F;
        }

        float stepYaw = Mth.clamp(deltaYaw, -maxStep * yawSpeed, maxStep * yawSpeed);
        float stepPitch = Mth.clamp(deltaPitch, -maxStep * pitchSpeed, maxStep * pitchSpeed);

        spoofYaw = Mth.wrapDegrees(currentYaw + stepYaw);
        spoofPitch = Mth.clamp(currentPitch + stepPitch, -90.0F, 90.0F);
    }

    public static float[] calculateAimRotations(LivingEntity player, LivingEntity target, KillAuraModule.HitboxPart part, double predictTicks, Vec3 dynamicOffset) {
        Vec3 eyes = player.getEyePosition();
        AABB box = target.getBoundingBox();
        Vec3 center = box.getCenter();
        double targetY = resolveHitboxY(box, part);
        Vec3 predicted = center.add(target.getDeltaMovement().scale(Math.max(0.0D, predictTicks)));
        Vec3 point = new Vec3(
                predicted.x + dynamicOffset.x,
                targetY + (target.getDeltaMovement().y * Math.max(0.0D, predictTicks) * 0.35D) + dynamicOffset.y,
                predicted.z + dynamicOffset.z
        );

        double diffX = point.x - eyes.x;
        double diffZ = point.z - eyes.z;
        double diffY = point.y - eyes.y;

        double horizontalDistance = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) (-(Math.atan2(diffY, horizontalDistance) * 180.0D / Math.PI));

        return new float[]{
                Mth.wrapDegrees(yaw),
                Mth.clamp(pitch, -90.0F, 90.0F)
        };
    }

    private static double resolveHitboxY(AABB box, KillAuraModule.HitboxPart part) {
        double minY = box.minY;
        double maxY = box.maxY;
        double height = maxY - minY;
        return switch (part) {
            case HEAD -> maxY - Math.max(0.08D, height * 0.08D);
            case CHEST -> minY + height * 0.62D;
            case LEGS -> minY + height * 0.28D;
            case CENTER -> (minY + maxY) * 0.5D;
        };
    }

    public static float[] updateRotations(float currentYaw, float currentPitch, float targetYaw, float targetPitch, float baseSpeed) {
        float deltaYaw = Mth.wrapDegrees(targetYaw - currentYaw);
        float deltaPitch = targetPitch - currentPitch;

        float dynamicSpeed = Math.max(baseSpeed, Math.abs(deltaYaw) * 0.4F);

        if (Math.abs(deltaYaw) > dynamicSpeed) {
            currentYaw += Math.copySign(dynamicSpeed, deltaYaw);
        } else {
            currentYaw = targetYaw;
        }

        if (Math.abs(deltaPitch) > dynamicSpeed) {
            currentPitch += Math.copySign(dynamicSpeed, deltaPitch);
        } else {
            currentPitch = targetPitch;
        }

        return new float[]{currentYaw, currentPitch};
    }

    public static float[] getMovementCorrected(float moveForward, float moveStrafe, float currentYaw, float targetYaw) {
        float diff = (currentYaw - targetYaw) * (float) Math.PI / 180.0F;

        float cos = (float) Math.cos(diff);
        float sin = (float) Math.sin(diff);

        float correctedForward = moveForward * cos - moveStrafe * sin;
        float correctedStrafe = moveStrafe * cos + moveForward * sin;

        return new float[]{correctedForward, correctedStrafe};
    }

    public static boolean[] getCorrectedKeyFlags(float forwardImpulse, float leftImpulse, float currentYaw, float targetYaw) {
        float diff = (currentYaw - targetYaw) * (float) Math.PI / 180.0F;
        float cos = (float) Math.cos(diff);
        float sin = (float) Math.sin(diff);

        float correctedForward = forwardImpulse * cos - leftImpulse * sin;
        float correctedStrafe = leftImpulse * cos + forwardImpulse * sin;

        boolean pressW = correctedForward > 0.0F;
        boolean pressS = correctedForward < 0.0F;
        boolean pressA = correctedStrafe > 0.0F;
        boolean pressD = correctedStrafe < 0.0F;

        return new boolean[]{pressW, pressS, pressA, pressD};
    }
}
