package com.expultra.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec2;

public final class MoveUtils {
    private static final Minecraft mc = Minecraft.getInstance();

    private MoveUtils() {
    }

    public static boolean isMoving() {
        if (mc.player == null) {
            return false;
        }
        Vec2 move = mc.player.input.getMoveVector();
        return move.x != 0.0F || move.y != 0.0F;
    }

    public static double getBaseSpeed() {
        double base = 0.2873D;
        if (mc.player != null && mc.player.hasEffect(MobEffects.SPEED)) {
            var effect = mc.player.getEffect(MobEffects.SPEED);
            if (effect != null) {
                int amplifier = effect.getAmplifier();
                base *= 1.0D + 0.2D * (amplifier + 1);
            }
        }
        if (mc.player != null && mc.player.hasEffect(MobEffects.SLOWNESS)) {
            var effect = mc.player.getEffect(MobEffects.SLOWNESS);
            if (effect != null) {
                int amplifier = effect.getAmplifier();
                base /= 1.0D + 0.15D * (amplifier + 1);
            }
        }
        return base;
    }

    public static void setMotion(double speed) {
        if (mc.player == null) {
            return;
        }

        Vec2 move = mc.player.input.getMoveVector();
        float forward = move.y;
        float strafe = move.x;
        float yaw = RotationManager.INSTANCE.isRotating() ? RotationManager.INSTANCE.getYaw() : mc.player.getYRot();

        if (forward == 0.0F && strafe == 0.0F) {
            mc.player.setDeltaMovement(0.0D, mc.player.getDeltaMovement().y, 0.0D);
            return;
        }

        if (forward != 0.0F) {
            if (strafe > 0.0F) {
                yaw += (forward > 0.0F ? -45.0F : 45.0F);
            } else if (strafe < 0.0F) {
                yaw += (forward > 0.0F ? 45.0F : -45.0F);
            }
            strafe = 0.0F;
            if (forward > 0.0F) {
                forward = 1.0F;
            } else if (forward < 0.0F) {
                forward = -1.0F;
            }
        }

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        double motionX = (double) forward * speed * -sin + (double) strafe * speed * cos;
        double motionZ = (double) forward * speed * cos - (double) strafe * speed * -sin;
        mc.player.setDeltaMovement(motionX, mc.player.getDeltaMovement().y, motionZ);
    }
}
