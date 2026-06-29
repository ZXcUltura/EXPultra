package com.expultra.client.util;

public final class RotationManager {
    public static final RotationManager INSTANCE = new RotationManager();

    private float serverYaw;
    private float serverPitch;
    private float prevServerYaw;
    private float prevServerPitch;
    private boolean isRotating;

    private RotationManager() {}

    public void setRotations(float yaw, float pitch) {
        if (!this.isRotating) {
            this.prevServerYaw = yaw;
            this.prevServerPitch = pitch;
        } else {
            this.prevServerYaw = this.serverYaw;
            this.prevServerPitch = this.serverPitch;
        }
        this.serverYaw = yaw;
        this.serverPitch = pitch;
        this.isRotating = true;
    }

    public void reset() {
        this.isRotating = false;
    }

    public boolean isRotating() {
        return isRotating;
    }

    public float getYaw() {
        return serverYaw;
    }

    public float getPitch() {
        return serverPitch;
    }

    public float getPrevYaw() {
        return prevServerYaw;
    }

    public float getPrevPitch() {
        return prevServerPitch;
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
