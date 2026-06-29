package com.expultra.client;

import com.expultra.ExpUltra;
import com.expultra.client.module.combat.KillAuraModule;
import com.expultra.client.module.movement.FlyModule;
import com.expultra.client.module.movement.LongJumpModule;
import com.expultra.client.module.visual.ChamsModule;
import com.expultra.client.module.visual.CustomWorldModule;
import com.expultra.client.module.visual.NameTagsModule;
import com.expultra.client.ui.ClientHudOverlay;
import com.expultra.client.ui.ModMenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ExpUltra.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModKeyMappings {
    static {
        ClientHudOverlay.bootstrap();
        NameTagsModule.bootstrap();
        CustomWorldModule.bootstrap();
    }

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.MISC;

    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.expultra.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            CATEGORY
    );
    private static final Map<Integer, Boolean> PREV_KEY_STATE = new HashMap<>();

    private ModKeyMappings() {}

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ModMenuScreen.ensureConfigLoaded();
        KillAuraModule.INSTANCE.tick();
        FlyModule.INSTANCE.tick();
        LongJumpModule.INSTANCE.tick();
        ChamsModule.INSTANCE.tick();
        CustomWorldModule.INSTANCE.tick();
        ClientHudOverlay.handleDragTick(mc);
        processModuleBinds(mc);

        while (OPEN_MENU.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new ModMenuScreen(Component.literal("ZxcUltura")));
            }
        }
    }

    private static void processModuleBinds(Minecraft mc) {
        for (Map.Entry<String, Integer> bind : ModMenuScreen.getModuleBinds().entrySet()) {
            int key = bind.getValue();
            if (key < 0 || key == GLFW.GLFW_KEY_UNKNOWN) continue;
            boolean down = InputConstants.isKeyDown(mc.getWindow(), key);
            boolean prevDown = PREV_KEY_STATE.getOrDefault(key, false);
            if (down && !prevDown) {
                ModMenuScreen.toggleModuleByName(bind.getKey());
            }
            PREV_KEY_STATE.put(key, down);
        }
    }
}
