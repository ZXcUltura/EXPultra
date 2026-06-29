package com.expultra.client.module.movement;

import com.expultra.client.util.MoveUtils;
import com.expultra.client.util.TimerManager;
import net.minecraft.client.Minecraft;

public final class SpeedModule {
    public static final SpeedModule INSTANCE = new SpeedModule();

    private boolean enabled;

    private SpeedModule() {}

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            TimerManager.INSTANCE.reset();
        }
    }

    public void tick() {
        onUpdate();
    }

    public void onUpdate() {
        if (!enabled) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (!MoveUtils.isMoving()) {
            TimerManager.INSTANCE.reset();
            return;
        }

        mc.player.setSprinting(true);
        double baseSpeed = MoveUtils.getBaseSpeed();

        if (mc.player.onGround()) {
            mc.player.jumpFromGround();
            MoveUtils.setMotion(baseSpeed * 1.35D);
            TimerManager.INSTANCE.setSpeed(1.22F);
            return;
        }

        if (mc.player.getDeltaMovement().y > 0.0D) {
            MoveUtils.setMotion(baseSpeed * 1.18D);
            TimerManager.INSTANCE.setSpeed(0.82F);
        } else {
            MoveUtils.setMotion(baseSpeed * 1.08D);
            TimerManager.INSTANCE.setSpeed(1.0F);
        }
    }
}
