package com.expultra.client.module.movement;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class NoFallModule {
    public static final NoFallModule INSTANCE = new NoFallModule();

    private boolean enabled = false;

    private NoFallModule() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    // Module is kept for UI/config compatibility, but logic is intentionally disabled.
    public void handlePacket(ServerboundMovePlayerPacket packet) {
    }
}
