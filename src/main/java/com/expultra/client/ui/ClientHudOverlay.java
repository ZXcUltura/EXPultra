package com.expultra.client.ui;

import com.expultra.client.module.combat.KillAuraModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public final class ClientHudOverlay {
    private static final Identifier HUD_LAYER = createId("expultra", "hud");
    private static boolean bootstrapped;
    private static int hudX = 8;
    private static int hudY = 8;
    private static int targetHudX = Integer.MIN_VALUE;
    private static int targetHudY = Integer.MIN_VALUE;
    private static int keyBordsX = Integer.MIN_VALUE;
    private static int keyBordsY = Integer.MIN_VALUE;
    private static int arrayListX = Integer.MIN_VALUE;
    private static int arrayListY = Integer.MIN_VALUE;
    private static final int HUD_W = 360;
    private static final int HUD_H = 20;
    private static final int TARGET_W = 220;
    private static final int TARGET_H = 42;
    private static final int KEYBORDS_CELL = 16;
    private static final int KEYBORDS_GAP = 3;
    private static final int KEYBORDS_W = KEYBORDS_CELL * 3 + KEYBORDS_GAP * 2;
    private static final int KEYBORDS_H = KEYBORDS_CELL * 2 + KEYBORDS_GAP;
    private static boolean draggingHud;
    private static boolean draggingTargetHud;
    private static boolean draggingKeyBords;
    private static boolean draggingArrayList;
    private static int dragOffsetX;
    private static int dragOffsetY;
    private static boolean prevDragDown;

    private ClientHudOverlay() {}

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        AddGuiOverlayLayersEvent.BUS.addListener(ClientHudOverlay::onAddLayers);
    }

    private static void onAddLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK, HUD_LAYER, ForgeLayeredDraw.CROSSHAIR, ClientHudOverlay::renderHud);
    }

    private static Identifier createId(String namespace, String path) {
        try {
            Constructor<Identifier> ctor = Identifier.class.getDeclaredConstructor(String.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(namespace, path);
        } catch (ReflectiveOperationException ignored) {
        }

        try {
            Method parser = Identifier.class.getMethod("parse", String.class);
            Object raw = parser.invoke(null, namespace + ":" + path);
            if (raw instanceof Identifier id) {
                return id;
            }
        } catch (ReflectiveOperationException ignored) {
        }

        throw new IllegalStateException("Unable to create HUD overlay Identifier");
    }

    private static void renderHud(GuiGraphics gfx, net.minecraft.client.DeltaTracker ignored) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        int panel = 0xD614171B;
        int border = 0xAA313841;
        int accent = 0xFF18E0A5;
        int text = 0xFFDDE3EB;
        int dim = 0xFF9AA2AE;

        if (ModMenuScreen.isHudEnabled()) {
            int x = hudX;
            int y = hudY;
            int w = HUD_W;
            int h = HUD_H;

            gfx.fill(x, y, x + w, y + h, panel);
            gfx.fill(x, y, x + w, y + 1, border);
            gfx.fill(x, y + h - 1, x + w, y + h, border);
            gfx.fill(x, y, x + 1, y + h, border);
            gfx.fill(x + w - 1, y, x + w, y + h, border);
            gfx.fill(x + 1, y + 1, x + 3, y + h - 1, accent);

            String nick = mc.player.getName().getString();
            int ping = readPing(mc);
            double tps = readTps(mc);

            StringBuilder line = new StringBuilder("EXPultra Premium");
            if (ModMenuScreen.isHudShowNick()) {
                line.append(" | User: ").append(nick);
            }
            if (ModMenuScreen.isHudShowFps()) {
                line.append(" | Ping: ").append(ping).append("ms");
            }
            if (ModMenuScreen.isHudShowTps()) {
                line.append(" | TPS: ").append(String.format(Locale.ROOT, "%.1f", tps));
            }
            gfx.drawString(mc.font, line.toString(), x + 8, y + 6, text, false);
        }

        renderKeyBords(gfx, mc, panel, border, accent, text, dim);
        renderTargetHud(gfx, mc, panel, border, accent, text, dim);
        renderArrayList(gfx, mc, panel, border, accent, text, dim);
    }

    private static void renderArrayList(GuiGraphics gfx, Minecraft mc, int panel, int border, int accent, int text, int dim) {
        if (!ModMenuScreen.isHudEnabled() || !ModMenuScreen.isHudShowArrayList()) {
            return;
        }

        var modules = new ArrayList<>(ModMenuScreen.getEnabledModulesForHud());
        modules.removeIf("HUD"::equals);
        if (modules.isEmpty()) {
            return;
        }
        modules.sort(Comparator.comparingInt((String s) -> mc.font.width(s)).reversed());

        int screenW = mc.getWindow().getGuiScaledWidth();
        int wMax = 0;
        for (String module : modules) {
            wMax = Math.max(wMax, mc.font.width(module) + 12);
        }
        int hTotal = modules.size() * 14 + Math.max(0, modules.size() - 1) * 3;
        if (arrayListX == Integer.MIN_VALUE || arrayListY == Integer.MIN_VALUE) {
            arrayListX = screenW - wMax - 8;
            arrayListY = 8;
        }

        int y = arrayListY;
        for (String module : modules) {
            int textW = mc.font.width(module);
            int w = textW + 12;
            int h = 14;
            int x = Math.max(0, arrayListX + (wMax - w));

            gfx.fill(x, y, x + w, y + h, panel);
            gfx.fill(x, y, x + w, y + 1, border);
            gfx.fill(x, y + h - 1, x + w, y + h, border);
            gfx.fill(x, y, x + 1, y + h, border);
            gfx.fill(x + w - 1, y, x + w, y + h, border);
            gfx.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, accent);

            gfx.drawString(mc.font, module, x + 6, y + 3, text, false);
            y += h + 3;
        }
    }

    private static void renderKeyBords(GuiGraphics gfx, Minecraft mc, int panel, int border, int accent, int text, int dim) {
        if (!ModMenuScreen.isKeyBordsEnabled()) {
            return;
        }

        int cell = KEYBORDS_CELL;
        int gap = KEYBORDS_GAP;
        int screenH = mc.getWindow().getGuiScaledHeight();
        if (keyBordsX == Integer.MIN_VALUE || keyBordsY == Integer.MIN_VALUE) {
            keyBordsX = 8;
            keyBordsY = screenH - (KEYBORDS_H + 28);
        }
        int x = keyBordsX;
        int y = keyBordsY;

        drawKeyCell(gfx, x + cell + gap, y, cell, "W", mc.options.keyUp.isDown(), panel, border, accent, text, dim);
        drawKeyCell(gfx, x, y + cell + gap, cell, "A", mc.options.keyLeft.isDown(), panel, border, accent, text, dim);
        drawKeyCell(gfx, x + cell + gap, y + cell + gap, cell, "S", mc.options.keyDown.isDown(), panel, border, accent, text, dim);
        drawKeyCell(gfx, x + (cell + gap) * 2, y + cell + gap, cell, "D", mc.options.keyRight.isDown(), panel, border, accent, text, dim);
    }

    private static void drawKeyCell(GuiGraphics gfx, int x, int y, int size, String label, boolean pressed,
                                    int panel, int border, int accent, int text, int dim) {
        int bg = pressed ? 0xEE1D242A : panel;
        gfx.fill(x, y, x + size, y + size, bg);
        gfx.fill(x, y, x + size, y + 1, border);
        gfx.fill(x, y + size - 1, x + size, y + size, border);
        gfx.fill(x, y, x + 1, y + size, border);
        gfx.fill(x + size - 1, y, x + size, y + size, border);
        if (pressed) {
            gfx.fill(x + 1, y + 1, x + 3, y + size - 1, accent);
        }
        gfx.drawCenteredString(Minecraft.getInstance().font, label, x + size / 2, y + 4, pressed ? text : dim);
    }

    private static void renderTargetHud(GuiGraphics gfx, Minecraft mc, int panel, int border, int accent, int text, int dim) {
        var ka = KillAuraModule.INSTANCE;
        LivingEntity target = ka.getCurrentTarget();
        if (!ka.isEnabled() || target == null || !target.isAlive()) {
            return;
        }

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        if (targetHudX == Integer.MIN_VALUE || targetHudY == Integer.MIN_VALUE) {
            int hotbarTopY = screenH - 22;
            targetHudX = (screenW - TARGET_W) / 2;
            targetHudY = hotbarTopY - TARGET_H - 10;
        }
        int w = TARGET_W;
        int h = TARGET_H;
        int x = targetHudX;
        int y = targetHudY;

        gfx.fill(x, y, x + w, y + h, panel);
        gfx.fill(x, y, x + w, y + 1, border);
        gfx.fill(x, y + h - 1, x + w, y + h, border);
        gfx.fill(x, y, x + 1, y + h, border);
        gfx.fill(x + w - 1, y, x + w, y + h, border);
        gfx.fill(x + 1, y + 1, x + 4, y + h - 1, accent);

        String name = target.getName().getString();
        float hp = Math.max(0.0F, target.getHealth());
        float maxHp = Math.max(1.0F, target.getMaxHealth());
        int hpPercent = Math.round((hp / maxHp) * 100.0F);
        double distance = mc.player.distanceTo(target);

        gfx.drawString(mc.font, "Target: " + name, x + 10, y + 7, text, false);
        gfx.drawString(mc.font, String.format(Locale.ROOT, "HP: %.1f / %.1f (%d%%)", hp, maxHp, hpPercent), x + 10, y + 18, dim, false);
        gfx.drawString(mc.font, String.format(Locale.ROOT, "Dist: %.1fm", distance), x + w - 64, y + 7, dim, false);

        int barX1 = x + 10;
        int barX2 = x + w - 10;
        int barY1 = y + h - 10;
        int barY2 = y + h - 6;
        gfx.fill(barX1, barY1, barX2, barY2, border);
        int fillW = (int) ((barX2 - barX1) * (hp / maxHp));
        gfx.fill(barX1, barY1, barX1 + fillW, barY2, accent);
    }

    public static void handleDragTick(Minecraft mc) {
        boolean draggingAllowedScreen = mc.screen == null || mc.screen instanceof ChatScreen;
        if (mc.player == null || !draggingAllowedScreen) {
            draggingHud = false;
            draggingTargetHud = false;
            draggingKeyBords = false;
            draggingArrayList = false;
            prevDragDown = false;
            return;
        }

        boolean dragDown = mc.options.keyAttack.isDown() && mc.options.keyShift.isDown();
        int scale = Math.max(1, (int) Math.round(mc.getWindow().getGuiScale()));
        int mouseX = (int) (mc.mouseHandler.xpos() / scale);
        int mouseY = (int) (mc.mouseHandler.ypos() / scale);

        if (dragDown && !prevDragDown) {
            if (isInside(mouseX, mouseY, hudX, hudY, hudX + HUD_W, hudY + HUD_H)) {
                draggingHud = true;
                dragOffsetX = mouseX - hudX;
                dragOffsetY = mouseY - hudY;
            } else if (isInside(mouseX, mouseY, targetHudX, targetHudY, targetHudX + TARGET_W, targetHudY + TARGET_H)) {
                draggingTargetHud = true;
                dragOffsetX = mouseX - targetHudX;
                dragOffsetY = mouseY - targetHudY;
            } else if (ModMenuScreen.isKeyBordsEnabled() && isInside(mouseX, mouseY, keyBordsX, keyBordsY, keyBordsX + KEYBORDS_W, keyBordsY + KEYBORDS_H)) {
                draggingKeyBords = true;
                dragOffsetX = mouseX - keyBordsX;
                dragOffsetY = mouseY - keyBordsY;
            } else if (ModMenuScreen.isHudEnabled() && ModMenuScreen.isHudShowArrayList()) {
                int arrayW = getArrayListWidth(mc);
                int arrayH = getArrayListHeight(mc);
                if (isInside(mouseX, mouseY, arrayListX, arrayListY, arrayListX + arrayW, arrayListY + arrayH)) {
                    draggingArrayList = true;
                    dragOffsetX = mouseX - arrayListX;
                    dragOffsetY = mouseY - arrayListY;
                }
            }
        }

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        if (draggingHud && dragDown) {
            hudX = clamp(mouseX - dragOffsetX, 0, Math.max(0, screenW - HUD_W));
            hudY = clamp(mouseY - dragOffsetY, 0, Math.max(0, screenH - HUD_H));
        }
        if (draggingTargetHud && dragDown) {
            targetHudX = clamp(mouseX - dragOffsetX, 0, Math.max(0, screenW - TARGET_W));
            targetHudY = clamp(mouseY - dragOffsetY, 0, Math.max(0, screenH - TARGET_H));
        }
        if (draggingKeyBords && dragDown) {
            keyBordsX = clamp(mouseX - dragOffsetX, 0, Math.max(0, screenW - KEYBORDS_W));
            keyBordsY = clamp(mouseY - dragOffsetY, 0, Math.max(0, screenH - KEYBORDS_H));
        }
        if (draggingArrayList && dragDown) {
            int arrayW = getArrayListWidth(mc);
            int arrayH = getArrayListHeight(mc);
            arrayListX = clamp(mouseX - dragOffsetX, 0, Math.max(0, screenW - arrayW));
            arrayListY = clamp(mouseY - dragOffsetY, 0, Math.max(0, screenH - arrayH));
        }

        if (!dragDown && prevDragDown) {
            draggingHud = false;
            draggingTargetHud = false;
            draggingKeyBords = false;
            draggingArrayList = false;
            ModMenuScreen.persistConfig();
        }

        prevDragDown = dragDown;
    }

    public static int getHudX() { return hudX; }
    public static int getHudY() { return hudY; }
    public static int getTargetHudX() { return targetHudX; }
    public static int getTargetHudY() { return targetHudY; }
    public static int getKeyBordsX() { return keyBordsX; }
    public static int getKeyBordsY() { return keyBordsY; }
    public static int getArrayListX() { return arrayListX; }
    public static int getArrayListY() { return arrayListY; }
    public static void setHudPosition(int x, int y) { hudX = x; hudY = y; }
    public static void setTargetHudPosition(int x, int y) { targetHudX = x; targetHudY = y; }
    public static void setKeyBordsPosition(int x, int y) { keyBordsX = x; keyBordsY = y; }
    public static void setArrayListPosition(int x, int y) { arrayListX = x; arrayListY = y; }

    private static boolean isInside(int mouseX, int mouseY, int x1, int y1, int x2, int y2) {
        return mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int getArrayListWidth(Minecraft mc) {
        if (!ModMenuScreen.isHudEnabled() || !ModMenuScreen.isHudShowArrayList()) {
            return 0;
        }
        int max = 0;
        for (String module : ModMenuScreen.getEnabledModulesForHud()) {
            if ("HUD".equals(module)) continue;
            max = Math.max(max, mc.font.width(module) + 12);
        }
        return max;
    }

    private static int getArrayListHeight(Minecraft mc) {
        if (!ModMenuScreen.isHudEnabled() || !ModMenuScreen.isHudShowArrayList()) {
            return 0;
        }
        int count = 0;
        for (String module : ModMenuScreen.getEnabledModulesForHud()) {
            if (!"HUD".equals(module)) count++;
        }
        if (count <= 0) {
            return 0;
        }
        return count * 14 + (count - 1) * 3;
    }

    private static int readPing(Minecraft mc) {
        try {
            if (mc.getConnection() != null && mc.player != null) {
                var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    return Math.max(0, info.getLatency());
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static double readTps(Minecraft mc) {
        IntegratedServer integrated = mc.getSingleplayerServer();
        if (integrated != null) {
            Double tps = callTpsFromServer(integrated);
            if (tps != null) {
                return tps;
            }
        }

        ClientPacketListener connection = mc.getConnection();
        if (connection != null) {
            return 20.0;
        }

        return 0.0;
    }

    private static Double callTpsFromServer(IntegratedServer server) {
        String[] msptMethods = new String[] {
                "getAverageTickTime",
                "getAverageTickTimeMillis",
                "getCurrentSmoothedTickTime"
        };

        for (String methodName : msptMethods) {
            try {
                Method m = server.getClass().getMethod(methodName);
                Object raw = m.invoke(server);
                if (raw instanceof Number num) {
                    double mspt = num.doubleValue();
                    if (mspt > 0.0) {
                        return Math.max(0.0, Math.min(20.0, 1000.0 / mspt));
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }

        String[] nanosMethods = new String[] {
                "getAverageTickTimeNanos"
        };

        for (String methodName : nanosMethods) {
            try {
                Method m = server.getClass().getMethod(methodName);
                Object raw = m.invoke(server);
                if (raw instanceof Number num) {
                    double nanos = num.doubleValue();
                    if (nanos > 0.0) {
                        double mspt = nanos / 1_000_000.0;
                        return Math.max(0.0, Math.min(20.0, 1000.0 / mspt));
                    }
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }

        return 20.0;
    }
}
