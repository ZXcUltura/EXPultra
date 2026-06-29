package com.expultra.client.module.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.common.util.Result;

public final class NameTagsModule {
    public static final NameTagsModule INSTANCE = new NameTagsModule();
    private static boolean bootstrapped;

    private boolean enabled;

    private NameTagsModule() {}

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        RenderNameTagEvent.BUS.addListener(NameTagsModule::onRenderNameTag);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    private static void onRenderNameTag(RenderNameTagEvent event) {
        if (!INSTANCE.enabled) {
            return;
        }
        // World-anchored nametags for players only.
        String rendererName = event.getEntityRenderer().getClass().getName().toLowerCase(java.util.Locale.ROOT);
        if (!rendererName.contains("player")) {
            event.setResult(Result.DENY);
            return;
        }

        Component base = event.getOriginalContent() == null ? event.getContent() : event.getOriginalContent();
        event.setContent(base);
        event.setResult(Result.ALLOW);
    }
}
