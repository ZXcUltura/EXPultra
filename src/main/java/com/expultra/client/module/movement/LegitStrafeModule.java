package com.expultra.client.module.movement;

import net.minecraft.world.phys.Vec2;

public final class LegitStrafeModule {
    public static final LegitStrafeModule INSTANCE = new LegitStrafeModule();

    private boolean enabled;

    private LegitStrafeModule() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Vec2 apply(float forward, float strafe, float yaw) {
        if (!enabled) {
            return new Vec2(strafe, forward);
        }

        if (forward == 0.0F && strafe == 0.0F) {
            return new Vec2(strafe, forward);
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

        return new Vec2(strafe, forward);
    }
}
