package com.expultra.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class RotationUtil {
    private static final Minecraft mc = Minecraft.getInstance();

    private RotationUtil() {
    }

    public static float[] getSmoothRotations(Entity target, float currentYaw, float currentPitch, float speed) {
        if (target == null || mc.player == null) {
            return new float[]{currentYaw, currentPitch};
        }

        Vec3 targetVec = target.position().add(0.0D, target.getEyeHeight() * 0.75D, 0.0D);
        Vec3 playerVec = mc.player.getEyePosition(1.0F);

        double diffX = targetVec.x - playerVec.x;
        double diffY = targetVec.y - playerVec.y;
        double diffZ = targetVec.z - playerVec.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0D);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(diffY, diffXZ)));

        float deltaYaw = Mth.wrapDegrees(targetYaw - currentYaw);
        float deltaPitch = targetPitch - currentPitch;
        deltaYaw = Mth.clamp(deltaYaw, -speed, speed);
        deltaPitch = Mth.clamp(deltaPitch, -speed, speed);

        float finalYaw = currentYaw + deltaYaw;
        float finalPitch = Mth.clamp(currentPitch + deltaPitch, -90.0F, 90.0F);
        return applySensitivityFix(finalYaw, finalPitch, currentYaw, currentPitch);
    }

    private static float[] applySensitivityFix(float yaw, float pitch, float lastYaw, float lastPitch) {
        double sensitivity = mc.options.sensitivity().get();
        double f = sensitivity * 0.6D + 0.2D;
        double f1 = f * f * f * 8.0D;
        double gcd = f1 * 0.15D;

        int deltaX = (int) Math.round((yaw - lastYaw) / gcd);
        int deltaY = (int) Math.round((pitch - lastPitch) / gcd);

        float fixedYaw = (float) (lastYaw + deltaX * gcd);
        float fixedPitch = (float) (lastPitch + deltaY * gcd);
        return new float[]{fixedYaw, fixedPitch};
    }
}
