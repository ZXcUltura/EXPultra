package com.expultra.client.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class FlyModule {
    public static final FlyModule INSTANCE = new FlyModule();

    private boolean enabled;
    private Mode mode = Mode.DAMAGE_FLY;
    private boolean gotDamage;
    private int flyTicks;
    private boolean wasHurt;

    private static final double FLY_SPEED = 1.5D;
    private static final double MOTION_Y = 0.42D;
    private static final int MAX_FLY_TICKS = 20;

    private FlyModule() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            gotDamage = false;
            flyTicks = 0;
            wasHurt = false;
        }
    }

    public Mode getMode() {
        return mode;
    }

    public void cycleMode() {
        Mode[] values = Mode.values();
        mode = values[(mode.ordinal() + 1) % values.length];
    }

    public void tick() {
        if (!enabled) {
            return;
        }
        if (mode == Mode.DAMAGE_FLY) {
            tickDamageFly();
        }
    }

    private void tickDamageFly() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        boolean hurtNow = mc.player.hurtTime > 0;
        if (hurtNow && !wasHurt) {
            gotDamage = true;
            flyTicks = 0;
            Vec3 current = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(current.x, MOTION_Y, current.z);
        }
        wasHurt = hurtNow;

        if (!gotDamage) {
            return;
        }

        if (flyTicks >= MAX_FLY_TICKS) {
            gotDamage = false;
            flyTicks = 0;
            return;
        }

        float yaw = mc.player.getYRot();
        double radians = Math.toRadians(yaw);
        Vec2 move = mc.player.input.getMoveVector();
        double motionX = 0.0D;
        double motionZ = 0.0D;

        if (move.x != 0.0F || move.y != 0.0F) {
            motionX = -Math.sin(radians) * FLY_SPEED;
            motionZ = Math.cos(radians) * FLY_SPEED;
        }

        double y = mc.player.getDeltaMovement().y;
        if (y < 0.0D) {
            y = -0.01D;
        }

        mc.player.setDeltaMovement(motionX, y, motionZ);
        flyTicks++;
    }

    public enum Mode {
        DAMAGE_FLY("DamageFly");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
