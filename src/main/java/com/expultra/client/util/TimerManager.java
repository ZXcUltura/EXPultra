package com.expultra.client.util;

public final class TimerManager {
    public static final TimerManager INSTANCE = new TimerManager();

    private float currentSpeed = 1.0F;

    private TimerManager() {}

    public float getCurrentSpeed() {
        return currentSpeed;
    }

    public float getSpeed() {
        return currentSpeed;
    }

    public void setSpeed(float speed) {
        this.currentSpeed = clampSpeed(speed);
    }

    public void reset() {
        this.currentSpeed = 1.0F;
    }

    private float clampSpeed(float speed) {
        return Math.max(0.1F, Math.min(speed, 3.0F));
    }
}
