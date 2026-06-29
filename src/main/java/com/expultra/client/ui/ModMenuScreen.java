package com.expultra.client.ui;

import com.expultra.client.module.combat.KillAuraModule;
import com.expultra.client.config.ConfigManager;
import com.expultra.client.module.movement.NoFallModule;
import com.expultra.client.module.movement.SpeedModule;
import com.expultra.client.module.movement.LongJumpModule;
import com.expultra.client.module.movement.FlyModule;
import com.expultra.client.module.movement.LegitStrafeModule;
import com.expultra.client.module.visual.ChamsModule;
import com.expultra.client.module.visual.CustomWorldModule;
import com.expultra.client.module.visual.NameTagsModule;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class ModMenuScreen extends Screen {
    private static final int OUTER_MARGIN = 16;
    private static final int WINDOW_W = 900;
    private static final int WINDOW_H = 540;
    private static final int HEADER_H = 34;
    private static final int SIDEBAR_W = 56;
    private static final int SIDEBAR_ICON_H = 58;
    private static final int SIDEBAR_GAP = 6;

    private static final int LEFT_PANEL_X = 72;
    private static final int PANEL_GAP = 14;
    private static final int SECTION_TITLE_H = 18;

    private static final Map<String, Boolean> PERSISTENT_MODULE_STATES = new LinkedHashMap<>();
    private static final Map<String, Integer> PERSISTENT_MODULE_BINDS = new LinkedHashMap<>();
    private static Category PERSISTENT_ACTIVE_CATEGORY = Category.AIMBOT;
    private static boolean HUD_SHOW_NICK = true;
    private static boolean HUD_SHOW_FPS = true;
    private static boolean HUD_SHOW_TPS = true;
    private static boolean HUD_SHOW_ARRAYLIST = true;
    private static boolean CHAMS_PLAYERS = true;
    private static boolean CHAMS_MOBS = true;
    private static boolean CHAMS_HIGHLIGHT = true;
    private static boolean LONGJUMP_AUTO_RESET = false;
    private static LongJumpModule.JumpSpeedMode LONGJUMP_JUMP_SPEED = LongJumpModule.JumpSpeedMode.DEFAULT;
    private static FlyModule.Mode FLY_MODE = FlyModule.Mode.DAMAGE_FLY;
    private static ChamsModule.ColorPreset CHAMS_COLOR = ChamsModule.ColorPreset.CYAN;
    private static CustomWorldModule.ColorPreset CUSTOM_WORLD_COLOR = CustomWorldModule.ColorPreset.CYAN;
    private static CustomWorldModule.TimePreset CUSTOM_WORLD_TIME = CustomWorldModule.TimePreset.OFF;
    private static CustomWorldModule.WeatherPreset CUSTOM_WORLD_WEATHER = CustomWorldModule.WeatherPreset.OFF;
    private static boolean CONFIG_LOADED = false;

    private int windowX;
    private int windowY;
    private boolean dragging;
    private boolean draggingKillAuraRange;
    private boolean draggingKillAuraCps;
    private String bindingModule;
    private int kaRangeBarX1 = -1;
    private int kaRangeBarX2 = -1;
    private int kaRangeBarY1 = -1;
    private int kaRangeBarY2 = -1;
    private int kaCpsBarX1 = -1;
    private int kaCpsBarX2 = -1;
    private int kaCpsBarY1 = -1;
    private int kaCpsBarY2 = -1;
    private boolean draggingKillAuraHitChance;
    private int kaHitChanceBarX1 = -1;
    private int kaHitChanceBarX2 = -1;
    private int kaHitChanceBarY1 = -1;
    private int kaHitChanceBarY2 = -1;
    private boolean draggingKillAuraCircleRadius;
    private boolean draggingKillAuraCircleSpeed;
    private boolean draggingKillAuraPrediction;
    private int kaCircleRadiusBarX1 = -1;
    private int kaCircleRadiusBarX2 = -1;
    private int kaCircleRadiusBarY1 = -1;
    private int kaCircleRadiusBarY2 = -1;
    private int kaCircleSpeedBarX1 = -1;
    private int kaCircleSpeedBarX2 = -1;
    private int kaCircleSpeedBarY1 = -1;
    private int kaCircleSpeedBarY2 = -1;
    private int kaPredictionBarX1 = -1;
    private int kaPredictionBarX2 = -1;
    private int kaPredictionBarY1 = -1;
    private int kaPredictionBarY2 = -1;
    private int kaAttackModeX1 = -1, kaAttackModeX2 = -1, kaAttackModeY1 = -1, kaAttackModeY2 = -1;
    private int kaAutoCpsX1 = -1, kaAutoCpsX2 = -1, kaAutoCpsY1 = -1, kaAutoCpsY2 = -1;
    private int kaFixedMoveX1 = -1, kaFixedMoveX2 = -1, kaFixedMoveY1 = -1, kaFixedMoveY2 = -1;
    private int kaCircleToggleX1 = -1, kaCircleToggleX2 = -1, kaCircleToggleY1 = -1, kaCircleToggleY2 = -1;
    private int kaCircleDirX1 = -1, kaCircleDirX2 = -1, kaCircleDirY1 = -1, kaCircleDirY2 = -1;
    private int kaHitboxX1 = -1, kaHitboxX2 = -1, kaHitboxY1 = -1, kaHitboxY2 = -1;
    private int kaRotationX1 = -1, kaRotationX2 = -1, kaRotationY1 = -1, kaRotationY2 = -1;
    private int kaTimingX1 = -1, kaTimingX2 = -1, kaTimingY1 = -1, kaTimingY2 = -1;
    private int chamsPlayersY = -1;
    private int chamsMobsY = -1;
    private int chamsHighlightY = -1;
    private int chamsColorY = -1;
    private int customWorldColorY = -1;
    private int customWorldTimeY = -1;
    private int customWorldWeatherY = -1;
    private int longJumpAutoResetY = -1;
    private int longJumpJumpSpeedY = -1;
    private int flyModeY = -1;
    private int dragOffsetX;
    private int dragOffsetY;
    private int cfgSaveX1 = -1, cfgSaveX2 = -1, cfgSaveY1 = -1, cfgSaveY2 = -1;
    private int cfgLoadX1 = -1, cfgLoadX2 = -1, cfgLoadY1 = -1, cfgLoadY2 = -1;

    private Category activeCategory = PERSISTENT_ACTIVE_CATEGORY;
    private final Map<Category, List<String>> modulesByCategory = new LinkedHashMap<>();
    private final Map<String, Boolean> moduleStates = new LinkedHashMap<>();
    private String openedModuleSettings;

    private final LinkedHashMap<String, Boolean> aimbotFlags = new LinkedHashMap<>();
    private final LinkedHashMap<String, Boolean> otherFlags = new LinkedHashMap<>();
    private final LinkedHashMap<String, Boolean> antiAimFlags = new LinkedHashMap<>();
    private final LinkedHashMap<String, Integer> sliders = new LinkedHashMap<>();

    public static boolean isHudEnabled() {
        return PERSISTENT_MODULE_STATES.getOrDefault("HUD", false);
    }
    public static boolean isKeyBordsEnabled() {
        return PERSISTENT_MODULE_STATES.getOrDefault("KeyBords", false);
    }

    public static Map<String, Integer> getModuleBinds() {
        return PERSISTENT_MODULE_BINDS;
    }

    public static boolean isHudShowNick() {
        return HUD_SHOW_NICK;
    }

    public static boolean isHudShowFps() {
        return HUD_SHOW_FPS;
    }

    public static boolean isHudShowTps() {
        return HUD_SHOW_TPS;
    }

    public static boolean isHudShowArrayList() {
        return HUD_SHOW_ARRAYLIST;
    }

    public static List<String> getEnabledModulesForHud() {
        return PERSISTENT_MODULE_STATES.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList();
    }

    public ModMenuScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        super.init();
        ensureConfigLoaded();
        int currentW = getWindowWidth();
        int currentH = getWindowHeight();
        windowX = (this.width - currentW) / 2;
        windowY = (this.height - currentH) / 2;

        modulesByCategory.clear();
        modulesByCategory.put(Category.AIMBOT, List.of("KillAura", "AutoClicker", "Reach", "AimAssist", "TriggerBot"));
        modulesByCategory.put(Category.VISUALS, List.of("ESP", "Tracers", "XRay", "Chams", "CustomWorld", "NameTags", "KeyBords"));
        modulesByCategory.put(Category.MOVEMENT, List.of("Fly", "Speed", "Step", "NoSlow", "NoFall", "LongJump", "LegitStrafe"));
        modulesByCategory.put(Category.MISC, List.of("AutoFish", "FullBright", "HUD", "ChestStealer", "FastPlace"));

        moduleStates.clear();
        modulesByCategory.values().stream().flatMap(List::stream).forEach(module -> {
            boolean defaultState = "NoFall".equals(module);
            boolean state = PERSISTENT_MODULE_STATES.getOrDefault(module, defaultState);
            moduleStates.put(module, state);
            PERSISTENT_MODULE_STATES.putIfAbsent(module, state);
            PERSISTENT_MODULE_BINDS.putIfAbsent(module, -1);
            if ("NoFall".equals(module)) {
                NoFallModule.INSTANCE.setEnabled(state);
            } else if ("LegitStrafe".equals(module)) {
                LegitStrafeModule.INSTANCE.setEnabled(state);
            } else if ("Fly".equals(module)) {
                FlyModule.INSTANCE.setEnabled(state);
                while (FlyModule.INSTANCE.getMode() != FLY_MODE) {
                    FlyModule.INSTANCE.cycleMode();
                }
            } else if ("Speed".equals(module)) {
                SpeedModule.INSTANCE.setEnabled(state);
            } else if ("LongJump".equals(module)) {
                LongJumpModule.INSTANCE.setEnabled(state);
                LongJumpModule.INSTANCE.setAutoReset(LONGJUMP_AUTO_RESET);
                while (LongJumpModule.INSTANCE.getJumpSpeedMode() != LONGJUMP_JUMP_SPEED) {
                    LongJumpModule.INSTANCE.cycleJumpSpeedMode();
                }
            } else if ("KillAura".equals(module)) {
                KillAuraModule.INSTANCE.setEnabled(state);
            } else if ("Chams".equals(module)) {
                ChamsModule.INSTANCE.setEnabled(state);
            } else if ("CustomWorld".equals(module)) {
                CustomWorldModule.INSTANCE.setEnabled(state);
            } else if ("NameTags".equals(module)) {
                NameTagsModule.INSTANCE.setEnabled(state);
            }
        });
        syncChamsToModule();
        syncCustomWorldToModule();

        seedUiState();
        activeCategory = PERSISTENT_ACTIVE_CATEGORY;
    }

    private void seedUiState() {
        if (!aimbotFlags.isEmpty()) {
            return;
        }

        aimbotFlags.put("Enabled", true);
        aimbotFlags.put("Minimum hit chance override", false);
        aimbotFlags.put("Minimum damage override", false);
        aimbotFlags.put("Prefer body aim", false);
        aimbotFlags.put("Force body aim", false);
        aimbotFlags.put("Quick stop", false);
        aimbotFlags.put("Auto scope", false);

        otherFlags.put("Automatic fire", true);
        otherFlags.put("Aim through walls", false);
        otherFlags.put("Silent aim", true);
        otherFlags.put("Remove recoil", false);
        otherFlags.put("Remove spread", false);
        otherFlags.put("Rapid fire", false);
        otherFlags.put("Quick peek assist", false);
        otherFlags.put("Duck peek assist", false);
        otherFlags.put("Limit aim step", false);

        antiAimFlags.put("Enabled", false);
        antiAimFlags.put("Yaw jitter", false);

        sliders.put("Target point", 100);
        sliders.put("Minimum hit chance", 46);
        sliders.put("Minimum damage", 29);
        sliders.put("Maximum FOV", 2);
        sliders.put("Yaw", 180);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackdrop(gfx);
        renderMainWindow(gfx, mouseX, mouseY);
        super.render(gfx, mouseX, mouseY, partialTick);
    }

    private void renderBackdrop(GuiGraphics gfx) {
        gfx.fillGradient(0, 0, this.width, this.height, 0xD0181B1F, 0xE20A0B0E);
        int glowW = Math.max(210, this.width / 3);
        int glowH = Math.max(150, this.height / 3);
        gfx.fillGradient(0, 0, glowW, glowH, 0x3418E0A5, 0x00000000);
        gfx.fillGradient(this.width - glowW, this.height - glowH, this.width, this.height, 0x00000000, 0x2418E0A5);
    }

    private void renderMainWindow(GuiGraphics gfx, int mouseX, int mouseY) {
        int currentW = getWindowWidth();
        int currentH = getWindowHeight();
        windowX = clamp(windowX, OUTER_MARGIN, Math.max(OUTER_MARGIN, this.width - currentW - OUTER_MARGIN));
        windowY = clamp(windowY, OUTER_MARGIN, Math.max(OUTER_MARGIN, this.height - currentH - OUTER_MARGIN));

        int x1 = windowX;
        int y1 = windowY;
        int x2 = x1 + currentW;
        int y2 = y1 + currentH;

        int bg = 0xEE111316;
        int panel = 0xEE171A1F;
        int softPanel = 0xEE1D2126;
        int border = 0xAA30353D;
        int accent = 0xFF18E0A5;
        int text = 0xFFDDE2EA;
        int dim = 0xFF8E95A1;

        gfx.fill(x1 - 2, y1 - 2, x2 + 2, y2 + 2, 0x72000000);
        gfx.fill(x1, y1, x2, y2, bg);
        gfx.fill(x1, y1, x2, y1 + HEADER_H, panel);
        gfx.fill(x1, y1 + HEADER_H, x2, y1 + HEADER_H + 1, border);

        int sidebarX2 = x1 + SIDEBAR_W;
        gfx.fill(x1, y1 + HEADER_H + 1, sidebarX2, y2, 0xEE0D0F12);
        gfx.fill(sidebarX2, y1 + HEADER_H, sidebarX2 + 1, y2, border);

        gfx.drawString(this.font, Component.literal("EXP Ultra"), x1 + 12, y1 + 12, text);
        gfx.drawString(this.font, Component.literal("Combat config UI"), x1 + 98, y1 + 12, dim);
        gfx.drawString(this.font, Component.literal("RSHIFT"), x2 - 52, y1 + 12, dim);

        renderSidebar(gfx, x1, y1, mouseX, mouseY, accent, text, dim);
        if (activeCategory == Category.CONFIGS) {
            renderConfigsPanel(gfx, x1, y1, x2, y2, panel, softPanel, border, accent, text, dim);
        } else {
            renderModuleList(gfx, x1, y1, x2, y2, mouseX, mouseY, panel, softPanel, border, accent, text, dim);
        }
    }

    private void renderConfigsPanel(GuiGraphics gfx, int x1, int y1, int x2, int y2, int panel, int softPanel, int border, int accent, int text, int dim) {
        int contentX1 = x1 + LEFT_PANEL_X;
        int contentY1 = y1 + HEADER_H + 10;
        int contentX2 = x2 - 12;
        int contentY2 = y2 - 10;
        renderSectionBox(gfx, contentX1, contentY1, contentX2, contentY2, "Configs", panel, border, text);

        gfx.drawString(this.font, Component.literal("Save/load modules, binds and module settings"), contentX1 + 10, contentY1 + 26, dim);

        int btnW = 150;
        int btnH = 22;
        int btnY = contentY1 + 58;
        cfgSaveX1 = contentX1 + 10;
        cfgSaveY1 = btnY;
        cfgSaveX2 = cfgSaveX1 + btnW;
        cfgSaveY2 = btnY + btnH;
        cfgLoadX1 = cfgSaveX2 + 10;
        cfgLoadY1 = btnY;
        cfgLoadX2 = cfgLoadX1 + btnW;
        cfgLoadY2 = btnY + btnH;

        gfx.fill(cfgSaveX1, cfgSaveY1, cfgSaveX2, cfgSaveY2, softPanel);
        gfx.fill(cfgSaveX1, cfgSaveY1, cfgSaveX2, cfgSaveY1 + 1, border);
        gfx.fill(cfgSaveX1, cfgSaveY2 - 1, cfgSaveX2, cfgSaveY2, border);
        gfx.fill(cfgSaveX1, cfgSaveY1, cfgSaveX1 + 2, cfgSaveY2, accent);
        gfx.drawCenteredString(this.font, Component.literal("Save config"), (cfgSaveX1 + cfgSaveX2) / 2, cfgSaveY1 + 7, text);

        gfx.fill(cfgLoadX1, cfgLoadY1, cfgLoadX2, cfgLoadY2, softPanel);
        gfx.fill(cfgLoadX1, cfgLoadY1, cfgLoadX2, cfgLoadY1 + 1, border);
        gfx.fill(cfgLoadX1, cfgLoadY2 - 1, cfgLoadX2, cfgLoadY2, border);
        gfx.fill(cfgLoadX1, cfgLoadY1, cfgLoadX1 + 2, cfgLoadY2, accent);
        gfx.drawCenteredString(this.font, Component.literal("Load config"), (cfgLoadX1 + cfgLoadX2) / 2, cfgLoadY1 + 7, text);

        gfx.drawString(this.font, Component.literal("File: " + ConfigManager.configPath()), contentX1 + 10, btnY + 36, dim);
        gfx.drawString(this.font, Component.literal("Auto-save: enabled"), contentX1 + 10, btnY + 50, dim);
    }

    private void renderSidebar(GuiGraphics gfx, int x1, int y1, int mouseX, int mouseY, int accent, int text, int dim) {
        int y = y1 + HEADER_H + 12;
        for (Category category : Category.values()) {
            int bx1 = x1 + 8;
            int bx2 = x1 + SIDEBAR_W - 8;
            int by2 = y + SIDEBAR_ICON_H;
            boolean active = category == activeCategory;
            boolean hover = isInside(mouseX, mouseY, bx1, y, bx2, by2);

            int bg = active ? 0xEE1D242A : (hover ? 0xEE15191E : 0xEE101317);
            gfx.fill(bx1, y, bx2, by2, bg);
            gfx.fill(bx1, y, bx1 + 2, by2, active ? accent : 0x5530353D);

            gfx.drawCenteredString(this.font, Component.literal(category.icon), (bx1 + bx2) / 2, y + 13, active ? text : dim);
            gfx.drawCenteredString(this.font, Component.literal(category.shortName), (bx1 + bx2) / 2, y + 34, active ? text : dim);

            y += SIDEBAR_ICON_H + SIDEBAR_GAP;
        }
    }

    private void renderAimbotLayout(GuiGraphics gfx, int x1, int y1, int x2, int y2, int mouseX, int mouseY,
                                    int panel, int softPanel, int border, int accent, int text, int dim) {
        int contentX1 = x1 + LEFT_PANEL_X;
        int contentY1 = y1 + HEADER_H + 10;
        int contentX2 = x2 - 12;
        int contentY2 = y2 - 10;

        int halfGap = PANEL_GAP / 2;
        int leftW = (contentX2 - contentX1 - PANEL_GAP) / 2;
        int leftX1 = contentX1;
        int leftX2 = leftX1 + leftW;
        int rightX1 = leftX2 + PANEL_GAP;
        int rightX2 = contentX2;

        int leftMainH = contentY2 - contentY1;
        renderSectionBox(gfx, leftX1, contentY1, leftX2, contentY1 + leftMainH, "Aimbot", panel, border, text);

        int rowY = contentY1 + SECTION_TITLE_H + 8;
        rowY = renderCheckRow(gfx, leftX1 + 10, leftX2 - 10, rowY, "Enabled", aimbotFlags.get("Enabled"), accent, text, dim, softPanel, border);
        rowY = renderDropdownRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 2, "Aim zone", "Head", text, dim, softPanel, border);
        rowY = renderDropdownRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 2, "Multi-point", "Head", text, dim, softPanel, border);
        rowY = renderSliderRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 3, "Target point", sliders.get("Target point"), 100, accent, text, dim, border);
        rowY = renderSliderRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 3, "Minimum hit chance", sliders.get("Minimum hit chance"), 100, accent, text, dim, border);
        rowY = renderSliderRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 3, "Minimum damage", sliders.get("Minimum damage"), 100, accent, text, dim, border);

        for (Map.Entry<String, Boolean> entry : aimbotFlags.entrySet()) {
            if ("Enabled".equals(entry.getKey())) {
                continue;
            }
            rowY = renderCheckRow(gfx, leftX1 + 10, leftX2 - 10, rowY + 2, entry.getKey(), entry.getValue(), accent, text, dim, softPanel, border);
            if (rowY > contentY2 - 26) {
                break;
            }
        }

        int topRightH = (contentY2 - contentY1 - halfGap) * 2 / 3;
        int topRightY2 = contentY1 + topRightH;
        renderSectionBox(gfx, rightX1, contentY1, rightX2, topRightY2, "Other", panel, border, text);

        int otherY = contentY1 + SECTION_TITLE_H + 8;
        otherY = renderDropdownRow(gfx, rightX1 + 10, rightX2 - 10, otherY, "Accuracy boost", "Maximum", text, dim, softPanel, border);
        for (Map.Entry<String, Boolean> entry : otherFlags.entrySet()) {
            otherY = renderCheckRow(gfx, rightX1 + 10, rightX2 - 10, otherY + 2, entry.getKey(), entry.getValue(), accent, text, dim, softPanel, border);
            if ("Limit aim step".equals(entry.getKey())) {
                otherY = renderSliderRow(gfx, rightX1 + 10, rightX2 - 10, otherY + 3, "Maximum FOV", sliders.get("Maximum FOV"), 15, accent, text, dim, border);
            }
            if (otherY > topRightY2 - 26) {
                break;
            }
        }

        int bottomY1 = topRightY2 + halfGap;
        renderSectionBox(gfx, rightX1, bottomY1, rightX2, contentY2, "Anti-aimbot angles", panel, border, text);

        int antiY = bottomY1 + SECTION_TITLE_H + 8;
        antiY = renderCheckRow(gfx, rightX1 + 10, rightX2 - 10, antiY, "Enabled", antiAimFlags.get("Enabled"), accent, text, dim, softPanel, border);
        antiY = renderDropdownRow(gfx, rightX1 + 10, rightX2 - 10, antiY + 2, "Pitch", "Down", text, dim, softPanel, border);
        antiY = renderDropdownRow(gfx, rightX1 + 10, rightX2 - 10, antiY + 2, "Yaw mode", "Local view", text, dim, softPanel, border);
        antiY = renderSliderRow(gfx, rightX1 + 10, rightX2 - 10, antiY + 3, "Yaw", sliders.get("Yaw"), 180, accent, text, dim, border);
        renderCheckRow(gfx, rightX1 + 10, rightX2 - 10, antiY + 2, "Yaw jitter", antiAimFlags.get("Yaw jitter"), accent, text, dim, softPanel, border);
    }

    private void renderModuleList(GuiGraphics gfx, int x1, int y1, int x2, int y2, int mouseX, int mouseY,
                                  int panel, int softPanel, int border, int accent, int text, int dim) {
        int contentX1 = x1 + LEFT_PANEL_X;
        int contentY1 = y1 + HEADER_H + 10;
        int contentX2 = x2 - 12;
        int listX2 = contentX2;
        if (openedModuleSettings != null) {
            listX2 = contentX1 + (contentX2 - contentX1) / 2 - 8;
        }

        renderSectionBox(gfx, contentX1, contentY1, listX2, y2 - 10, activeCategory.label + " Modules", panel, border, text);

        int rowY = contentY1 + SECTION_TITLE_H + 8;
        for (String module : modulesByCategory.getOrDefault(activeCategory, List.of())) {
            boolean enabled = moduleStates.getOrDefault(module, false);
            boolean hovered = isInside(mouseX, mouseY, contentX1 + 10, rowY, listX2 - 10, rowY + 28);
            int rowBg = hovered ? 0xEE242A31 : softPanel;
            gfx.fill(contentX1 + 10, rowY, listX2 - 10, rowY + 28, rowBg);
            gfx.fill(contentX1 + 10, rowY, contentX1 + 11, rowY + 28, enabled ? accent : border);

            gfx.drawString(this.font, Component.literal(module), contentX1 + 18, rowY + 10, text);
            int bindKey = PERSISTENT_MODULE_BINDS.getOrDefault(module, -1);
            String bindText = module.equals(bindingModule) ? "Bind: ..." : ("Bind: " + keyName(bindKey));
            gfx.drawString(this.font, Component.literal(bindText), contentX1 + 120, rowY + 10, dim);
            int settingsX1 = listX2 - 52;
            int settingsX2 = listX2 - 34;
            gfx.fill(settingsX1, rowY + 6, settingsX2, rowY + 22, 0xAA101317);
            gfx.drawCenteredString(this.font, Component.literal("..."), (settingsX1 + settingsX2) / 2, rowY + 10, dim);
            drawCheckbox(gfx, listX2 - 30, rowY + 8, enabled, accent, dim);
            rowY += 32;
            if (rowY > y2 - 40) {
                break;
            }
        }

        if (openedModuleSettings != null) {
            renderModuleSettingsPanel(gfx, listX2 + 12, contentY1, contentX2, y2 - 10, softPanel, border, accent, text, dim);
        }
    }

    private void renderModuleSettingsPanel(GuiGraphics gfx, int x1, int y1, int x2, int y2,
                                           int softPanel, int border, int accent, int text, int dim) {
        renderSectionBox(gfx, x1, y1, x2, y2, openedModuleSettings + " Settings", 0xEE171A1F, border, text);
        gfx.drawString(this.font, Component.literal("LMB to toggle options"), x1 + 10, y1 + 24, dim);

        if ("HUD".equals(openedModuleSettings)) {
            int rowY = y1 + 42;
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY, "Show Nick", HUD_SHOW_NICK, accent, text, dim, softPanel, border);
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Show FPS", HUD_SHOW_FPS, accent, text, dim, softPanel, border);
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Show TPS", HUD_SHOW_TPS, accent, text, dim, softPanel, border);
            renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Show ArrayList", HUD_SHOW_ARRAYLIST, accent, text, dim, softPanel, border);
            return;
        }
        if ("Chams".equals(openedModuleSettings)) {
            int rowY = y1 + 42;
            chamsPlayersY = rowY;
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY, "Players", CHAMS_PLAYERS, accent, text, dim, softPanel, border);
            chamsMobsY = rowY + 4;
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Mobs", CHAMS_MOBS, accent, text, dim, softPanel, border);
            chamsHighlightY = rowY + 4;
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Highlight (through walls)", CHAMS_HIGHLIGHT, accent, text, dim, softPanel, border);
            chamsColorY = rowY + 4;
            renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Color", CHAMS_COLOR.label(), text, dim, softPanel, border);
            return;
        }
        if ("CustomWorld".equals(openedModuleSettings)) {
            int rowY = y1 + 42;
            customWorldColorY = rowY;
            rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY, "World Color", CUSTOM_WORLD_COLOR.label(), text, dim, softPanel, border);
            customWorldTimeY = rowY + 4;
            rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Time", CUSTOM_WORLD_TIME.label(), text, dim, softPanel, border);
            customWorldWeatherY = rowY + 4;
            renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Weather", CUSTOM_WORLD_WEATHER.label(), text, dim, softPanel, border);
            return;
        }
        if ("LongJump".equals(openedModuleSettings)) {
            int rowY = y1 + 42;
            longJumpAutoResetY = rowY;
            rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY, "Auto reset (spam)", LONGJUMP_AUTO_RESET, accent, text, dim, softPanel, border);
            longJumpJumpSpeedY = rowY + 4;
            renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "JumpSpeed", LONGJUMP_JUMP_SPEED.label(), text, dim, softPanel, border);
            return;
        }
        if ("Fly".equals(openedModuleSettings)) {
            int rowY = y1 + 42;
            flyModeY = rowY;
            renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY, "Mode", FLY_MODE.label(), text, dim, softPanel, border);
            return;
        }

        if (!"KillAura".equals(openedModuleSettings)) {
            gfx.drawString(this.font, Component.literal("No extra settings"), x1 + 10, y1 + 46, dim);
            return;
        }

        var ka = KillAuraModule.INSTANCE;
        int rowY = y1 + 42;
        int boxY;
        rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY, "Attack mode", ka.getAttackMode().label(), text, dim, softPanel, border);
        boxY = (y1 + 42) + 11;
        kaAttackModeX1 = x1 + 10; kaAttackModeX2 = x2 - 10; kaAttackModeY1 = boxY; kaAttackModeY2 = boxY + 16;
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Distance", ka.getRange(), 2.0D, 6.0D, accent, text, dim, border, true);
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "CPS", ka.getCps(), 1.0D, 20.0D, accent, text, dim, border, false);
        int checkY = rowY + 4;
        rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Auto CPS (1.9 PvP)", ka.isAutoCpsByWeapon(), accent, text, dim, softPanel, border);
        kaAutoCpsX1 = x1 + 10; kaAutoCpsX2 = x2 - 10; kaAutoCpsY1 = checkY; kaAutoCpsY2 = checkY + 18;
        checkY = rowY + 4;
        rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Fixed movement", ka.isFixedMovement(), accent, text, dim, softPanel, border);
        kaFixedMoveX1 = x1 + 10; kaFixedMoveX2 = x2 - 10; kaFixedMoveY1 = checkY; kaFixedMoveY2 = checkY + 18;
        checkY = rowY + 4;
        rowY = renderCheckRow(gfx, x1 + 10, x2 - 10, rowY + 4, "CircleStrafe", ka.isCircleStrafe(), accent, text, dim, softPanel, border);
        kaCircleToggleX1 = x1 + 10; kaCircleToggleX2 = x2 - 10; kaCircleToggleY1 = checkY; kaCircleToggleY2 = checkY + 18;
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Circle radius", ka.getCircleRadius(), 1.2D, 5.0D, accent, text, dim, border, null);
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Circle speed", ka.getCircleSpeed() * 100.0D, 5.0D, 45.0D, accent, text, dim, border, null);
        boxY = (rowY + 4) + 11;
        rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Circle direction", ka.getCircleDirection() > 0 ? "Right" : "Left", text, dim, softPanel, border);
        kaCircleDirX1 = x1 + 10; kaCircleDirX2 = x2 - 10; kaCircleDirY1 = boxY; kaCircleDirY2 = boxY + 16;
        boxY = (rowY + 4) + 11;
        rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Hitbox", ka.getHitboxPart().label(), text, dim, softPanel, border);
        kaHitboxX1 = x1 + 10; kaHitboxX2 = x2 - 10; kaHitboxY1 = boxY; kaHitboxY2 = boxY + 16;
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Prediction ticks", ka.getPredictionTicks(), 0.0D, 6.0D, accent, text, dim, border, null);
        rowY = renderKillAuraSliderRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Hit chance", ka.getHitChance(), 1.0D, 100.0D, accent, text, dim, border, null);
        boxY = (rowY + 4) + 11;
        rowY = renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Rotation", ka.getRotationMode().label(), text, dim, softPanel, border);
        kaRotationX1 = x1 + 10; kaRotationX2 = x2 - 10; kaRotationY1 = boxY; kaRotationY2 = boxY + 16;
        boxY = (rowY + 4) + 11;
        renderDropdownRow(gfx, x1 + 10, x2 - 10, rowY + 4, "Hit timing", ka.getHitTiming().label(), text, dim, softPanel, border);
        kaTimingX1 = x1 + 10; kaTimingX2 = x2 - 10; kaTimingY1 = boxY; kaTimingY2 = boxY + 16;
    }

    private int renderKillAuraSliderRow(GuiGraphics gfx, int x1, int x2, int y, String label, double value,
                                        double min, double max, int accent, int text, int dim, int border, Boolean isRange) {
        double clampedValue = Math.max(min, Math.min(value, max));
        double t = (clampedValue - min) / Math.max(0.0001D, (max - min));

        gfx.drawString(this.font, Component.literal(label), x1, y + 2, dim);
        String shown = Boolean.TRUE.equals(isRange)
                ? String.format(java.util.Locale.ROOT, "%.1f", clampedValue)
                : ("Prediction ticks".equals(label)
                ? String.format(java.util.Locale.ROOT, "%.1f", clampedValue)
                : String.valueOf((int) Math.round(clampedValue)));
        gfx.drawString(this.font, Component.literal(shown), x2 - 24, y + 2, text);

        int barY = y + 13;
        gfx.fill(x1, barY, x2, barY + 5, border);
        int fillW = (int) ((x2 - x1) * t);
        gfx.fill(x1, barY, x1 + fillW, barY + 5, accent);

        int knobX = x1 + fillW;
        gfx.fill(knobX - 1, barY - 2, knobX + 1, barY + 7, 0xFFEAF8F3);

        if (Boolean.TRUE.equals(isRange)) {
            kaRangeBarX1 = x1;
            kaRangeBarX2 = x2;
            kaRangeBarY1 = barY;
            kaRangeBarY2 = barY + 5;
        } else if (Boolean.FALSE.equals(isRange)) {
            kaCpsBarX1 = x1;
            kaCpsBarX2 = x2;
            kaCpsBarY1 = barY;
            kaCpsBarY2 = barY + 5;
        } else if ("Hit chance".equals(label)) {
            kaHitChanceBarX1 = x1;
            kaHitChanceBarX2 = x2;
            kaHitChanceBarY1 = barY;
            kaHitChanceBarY2 = barY + 5;
        } else if ("Circle radius".equals(label)) {
            kaCircleRadiusBarX1 = x1;
            kaCircleRadiusBarX2 = x2;
            kaCircleRadiusBarY1 = barY;
            kaCircleRadiusBarY2 = barY + 5;
        } else if ("Circle speed".equals(label)) {
            kaCircleSpeedBarX1 = x1;
            kaCircleSpeedBarX2 = x2;
            kaCircleSpeedBarY1 = barY;
            kaCircleSpeedBarY2 = barY + 5;
        } else if ("Prediction ticks".equals(label)) {
            kaPredictionBarX1 = x1;
            kaPredictionBarX2 = x2;
            kaPredictionBarY1 = barY;
            kaPredictionBarY2 = barY + 5;
        }

        return barY + 7;
    }

    private void renderSectionBox(GuiGraphics gfx, int x1, int y1, int x2, int y2, String title, int panel, int border, int text) {
        gfx.fill(x1, y1, x2, y2, panel);
        gfx.fill(x1, y1, x2, y1 + 1, border);
        gfx.fill(x1, y2 - 1, x2, y2, border);
        gfx.fill(x1, y1, x1 + 1, y2, border);
        gfx.fill(x2 - 1, y1, x2, y2, border);
        gfx.drawString(this.font, Component.literal(title), x1 + 10, y1 + 5, text);
    }

    private int renderCheckRow(GuiGraphics gfx, int x1, int x2, int y, String label, boolean value,
                               int accent, int text, int dim, int softPanel, int border) {
        gfx.fill(x1, y, x2, y + 18, softPanel);
        gfx.fill(x1, y + 17, x2, y + 18, border);
        drawCheckbox(gfx, x1 + 4, y + 4, value, accent, dim);
        gfx.drawString(this.font, Component.literal(label), x1 + 20, y + 5, text);
        return y + 18;
    }

    private int renderDropdownRow(GuiGraphics gfx, int x1, int x2, int y, String label, String value,
                                  int text, int dim, int softPanel, int border) {
        gfx.drawString(this.font, Component.literal(label), x1, y + 2, dim);
        int boxY = y + 11;
        gfx.fill(x1, boxY, x2, boxY + 16, softPanel);
        gfx.fill(x1, boxY, x2, boxY + 1, border);
        gfx.fill(x1, boxY + 15, x2, boxY + 16, border);
        gfx.drawString(this.font, Component.literal(value), x1 + 6, boxY + 4, text);
        gfx.drawString(this.font, Component.literal("v"), x2 - 10, boxY + 4, dim);
        return boxY + 16;
    }

    private int renderSliderRow(GuiGraphics gfx, int x1, int x2, int y, String label, int value, int max,
                                int accent, int text, int dim, int border) {
        int safeMax = Math.max(max, 1);
        int clamped = clamp(value, 0, safeMax);
        gfx.drawString(this.font, Component.literal(label), x1, y + 2, dim);
        String suffix = "Maximum FOV".equals(label) ? "\u00B0" : "%";
        int shown = "Yaw".equals(label) ? clamped : (clamped * 100 / safeMax);
        gfx.drawString(this.font, Component.literal(shown + suffix), x2 - 24, y + 2, text);

        int barY = y + 13;
        gfx.fill(x1, barY, x2, barY + 5, border);
        int fillW = (int) ((x2 - x1) * (clamped / (float) safeMax));
        gfx.fill(x1, barY, x1 + fillW, barY + 5, accent);
        return barY + 7;
    }

    private void drawCheckbox(GuiGraphics gfx, int x, int y, boolean checked, int accent, int dim) {
        gfx.fill(x, y, x + 10, y + 10, 0xFF0C0D10);
        gfx.fill(x, y, x + 10, y + 1, 0xFF313741);
        gfx.fill(x, y + 9, x + 10, y + 10, 0xFF313741);
        gfx.fill(x, y, x + 1, y + 10, 0xFF313741);
        gfx.fill(x + 9, y, x + 10, y + 10, 0xFF313741);
        if (checked) {
            gfx.fill(x + 2, y + 2, x + 8, y + 8, accent);
        } else {
            gfx.fill(x + 2, y + 2, x + 8, y + 8, 0x661A1E23);
            gfx.fill(x + 4, y + 4, x + 6, y + 6, dim);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 || event.button() == 2) {
            int mouseX = (int) event.x();
            int mouseY = (int) event.y();

            if (tryClickCategory(mouseX, mouseY)) return true;
            if (tryClickConfigs(mouseX, mouseY)) return true;
            if (tryClickModule(mouseX, mouseY, event.button())) return true;
            if (tryClickAimbotUi(mouseX, mouseY)) return true;
            if (tryClickModuleSettings(mouseX, mouseY)) return true;

            if (isInDragZone(mouseX, mouseY)) {
                dragging = true;
                dragOffsetX = mouseX - windowX;
                dragOffsetY = mouseY - windowY;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean tryClickCategory(int mouseX, int mouseY) {
        int y = windowY + HEADER_H + 12;
        for (Category category : Category.values()) {
            int bx1 = windowX + 8;
            int bx2 = windowX + SIDEBAR_W - 8;
            int by2 = y + SIDEBAR_ICON_H;
            if (isInside(mouseX, mouseY, bx1, y, bx2, by2)) {
                activeCategory = category;
                PERSISTENT_ACTIVE_CATEGORY = category;
                openedModuleSettings = null;
                return true;
            }
            y += SIDEBAR_ICON_H + SIDEBAR_GAP;
        }
        return false;
    }

    private boolean tryClickModule(int mouseX, int mouseY, int mouseButton) {
        if (activeCategory == Category.CONFIGS) {
            return false;
        }
        int contentX1 = windowX + LEFT_PANEL_X;
        int contentY1 = windowY + HEADER_H + 10;
        int contentX2 = windowX + getWindowWidth() - 12;
        int listX2 = openedModuleSettings != null ? contentX1 + (contentX2 - contentX1) / 2 - 8 : contentX2;

        int rowY = contentY1 + SECTION_TITLE_H + 8;
        for (String module : modulesByCategory.getOrDefault(activeCategory, List.of())) {
            int settingsX1 = listX2 - 52;
            int settingsX2 = listX2 - 34;
            if (isInside(mouseX, mouseY, settingsX1, rowY + 6, settingsX2, rowY + 22)) {
                openedModuleSettings = module.equals(openedModuleSettings) ? null : module;
                return true;
            }
            if (isInside(mouseX, mouseY, contentX1 + 10, rowY, listX2 - 10, rowY + 28)) {
                if (mouseButton == 2) {
                    bindingModule = module;
                    return true;
                }
                boolean nextState = !moduleStates.getOrDefault(module, false);
                setModuleState(module, nextState);
                return true;
            }
            rowY += 32;
        }
        return false;
    }

    private boolean tryClickAimbotUi(int mouseX, int mouseY) {
        return false;
    }

    private boolean tryClickConfigs(int mouseX, int mouseY) {
        if (activeCategory != Category.CONFIGS) {
            return false;
        }
        if (isInside(mouseX, mouseY, cfgSaveX1, cfgSaveY1, cfgSaveX2, cfgSaveY2)) {
            saveConfig();
            return true;
        }
        if (isInside(mouseX, mouseY, cfgLoadX1, cfgLoadY1, cfgLoadX2, cfgLoadY2)) {
            loadConfig();
            moduleStates.clear();
            modulesByCategory.values().stream().flatMap(List::stream).forEach(module ->
                    moduleStates.put(module, PERSISTENT_MODULE_STATES.getOrDefault(module, false)));
            return true;
        }
        return false;
    }

    private static boolean hitCheckRow(int mouseX, int mouseY, int x1, int x2, int y) {
        return isInside(mouseX, mouseY, x1, y, x2, y + 18);
    }

    private boolean tryClickModuleSettings(int mouseX, int mouseY) {
        if (openedModuleSettings == null) {
            return false;
        }

        int contentX1 = windowX + LEFT_PANEL_X;
        int contentY1 = windowY + HEADER_H + 10;
        int contentX2 = windowX + getWindowWidth() - 12;
        int panelX1 = contentX1 + (contentX2 - contentX1) / 2 + 4;

        if ("HUD".equals(openedModuleSettings)) {
            int rowY = contentY1 + 42;
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, rowY)) {
                HUD_SHOW_NICK = !HUD_SHOW_NICK;
                saveConfig();
                return true;
            }
            rowY += 22;
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, rowY)) {
                HUD_SHOW_FPS = !HUD_SHOW_FPS;
                saveConfig();
                return true;
            }
            rowY += 22;
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, rowY)) {
                HUD_SHOW_TPS = !HUD_SHOW_TPS;
                saveConfig();
                return true;
            }
            rowY += 22;
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, rowY)) {
                HUD_SHOW_ARRAYLIST = !HUD_SHOW_ARRAYLIST;
                saveConfig();
                return true;
            }
            return false;
        }
        if ("Chams".equals(openedModuleSettings)) {
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, chamsPlayersY)) {
                CHAMS_PLAYERS = !CHAMS_PLAYERS;
                syncChamsToModule();
                saveConfig();
                return true;
            }
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, chamsMobsY)) {
                CHAMS_MOBS = !CHAMS_MOBS;
                syncChamsToModule();
                saveConfig();
                return true;
            }
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, chamsHighlightY)) {
                CHAMS_HIGHLIGHT = !CHAMS_HIGHLIGHT;
                syncChamsToModule();
                saveConfig();
                return true;
            }
            if (isInside(mouseX, mouseY, panelX1 + 10, chamsColorY + 11, contentX2 - 10, chamsColorY + 27)) {
                ChamsModule.ColorPreset[] presets = ChamsModule.ColorPreset.values();
                int next = (CHAMS_COLOR.ordinal() + 1) % presets.length;
                CHAMS_COLOR = presets[next];
                syncChamsToModule();
                saveConfig();
                return true;
            }
            return false;
        }
        if ("CustomWorld".equals(openedModuleSettings)) {
            if (isInside(mouseX, mouseY, panelX1 + 10, customWorldColorY + 11, contentX2 - 10, customWorldColorY + 27)) {
                CustomWorldModule.ColorPreset[] presets = CustomWorldModule.ColorPreset.values();
                int next = (CUSTOM_WORLD_COLOR.ordinal() + 1) % presets.length;
                CUSTOM_WORLD_COLOR = presets[next];
                syncCustomWorldToModule();
                saveConfig();
                return true;
            }
            if (isInside(mouseX, mouseY, panelX1 + 10, customWorldTimeY + 11, contentX2 - 10, customWorldTimeY + 27)) {
                CustomWorldModule.TimePreset[] presets = CustomWorldModule.TimePreset.values();
                int next = (CUSTOM_WORLD_TIME.ordinal() + 1) % presets.length;
                CUSTOM_WORLD_TIME = presets[next];
                syncCustomWorldToModule();
                saveConfig();
                return true;
            }
            if (isInside(mouseX, mouseY, panelX1 + 10, customWorldWeatherY + 11, contentX2 - 10, customWorldWeatherY + 27)) {
                CustomWorldModule.WeatherPreset[] presets = CustomWorldModule.WeatherPreset.values();
                int next = (CUSTOM_WORLD_WEATHER.ordinal() + 1) % presets.length;
                CUSTOM_WORLD_WEATHER = presets[next];
                syncCustomWorldToModule();
                saveConfig();
                return true;
            }
            return false;
        }
        if ("LongJump".equals(openedModuleSettings)) {
            if (hitCheckRow(mouseX, mouseY, panelX1 + 10, contentX2 - 10, longJumpAutoResetY)) {
                LONGJUMP_AUTO_RESET = !LONGJUMP_AUTO_RESET;
                LongJumpModule.INSTANCE.setAutoReset(LONGJUMP_AUTO_RESET);
                saveConfig();
                return true;
            }
            if (isInside(mouseX, mouseY, panelX1 + 10, longJumpJumpSpeedY + 11, contentX2 - 10, longJumpJumpSpeedY + 27)) {
                LongJumpModule.INSTANCE.cycleJumpSpeedMode();
                LONGJUMP_JUMP_SPEED = LongJumpModule.INSTANCE.getJumpSpeedMode();
                saveConfig();
                return true;
            }
            return false;
        }
        if ("Fly".equals(openedModuleSettings)) {
            if (isInside(mouseX, mouseY, panelX1 + 10, flyModeY + 11, contentX2 - 10, flyModeY + 27)) {
                FlyModule.INSTANCE.cycleMode();
                FLY_MODE = FlyModule.INSTANCE.getMode();
                saveConfig();
                return true;
            }
            return false;
        }

        if (!"KillAura".equals(openedModuleSettings)) {
            return false;
        }

        var ka = KillAuraModule.INSTANCE;
        if (isInside(mouseX, mouseY, kaAttackModeX1, kaAttackModeY1, kaAttackModeX2, kaAttackModeY2)) {
            ka.cycleAttackMode();
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaRangeBarX1, kaRangeBarY1, kaRangeBarX2, kaRangeBarY2)) {
            draggingKillAuraRange = true;
            updateKillAuraRangeFromMouse(mouseX, kaRangeBarX1, kaRangeBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaCpsBarX1, kaCpsBarY1, kaCpsBarX2, kaCpsBarY2)) {
            draggingKillAuraCps = true;
            updateKillAuraCpsFromMouse(mouseX, kaCpsBarX1, kaCpsBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaAutoCpsX1, kaAutoCpsY1, kaAutoCpsX2, kaAutoCpsY2)) {
            ka.setAutoCpsByWeapon(!ka.isAutoCpsByWeapon());
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaFixedMoveX1, kaFixedMoveY1, kaFixedMoveX2, kaFixedMoveY2)) {
            ka.setFixedMovement(!ka.isFixedMovement());
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaCircleToggleX1, kaCircleToggleY1, kaCircleToggleX2, kaCircleToggleY2)) {
            ka.setCircleStrafe(!ka.isCircleStrafe());
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaCircleRadiusBarX1, kaCircleRadiusBarY1, kaCircleRadiusBarX2, kaCircleRadiusBarY2)) {
            draggingKillAuraCircleRadius = true;
            updateKillAuraCircleRadiusFromMouse(mouseX, kaCircleRadiusBarX1, kaCircleRadiusBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaCircleSpeedBarX1, kaCircleSpeedBarY1, kaCircleSpeedBarX2, kaCircleSpeedBarY2)) {
            draggingKillAuraCircleSpeed = true;
            updateKillAuraCircleSpeedFromMouse(mouseX, kaCircleSpeedBarX1, kaCircleSpeedBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaCircleDirX1, kaCircleDirY1, kaCircleDirX2, kaCircleDirY2)) {
            ka.toggleCircleDirection();
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaHitboxX1, kaHitboxY1, kaHitboxX2, kaHitboxY2)) {
            ka.cycleHitboxPart();
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaPredictionBarX1, kaPredictionBarY1, kaPredictionBarX2, kaPredictionBarY2)) {
            draggingKillAuraPrediction = true;
            updateKillAuraPredictionFromMouse(mouseX, kaPredictionBarX1, kaPredictionBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaHitChanceBarX1, kaHitChanceBarY1, kaHitChanceBarX2, kaHitChanceBarY2)) {
            draggingKillAuraHitChance = true;
            updateKillAuraHitChanceFromMouse(mouseX, kaHitChanceBarX1, kaHitChanceBarX2);
            return true;
        }

        if (isInside(mouseX, mouseY, kaRotationX1, kaRotationY1, kaRotationX2, kaRotationY2)) {
            ka.cycleRotationMode();
            saveConfig();
            return true;
        }

        if (isInside(mouseX, mouseY, kaTimingX1, kaTimingY1, kaTimingX2, kaTimingY2)) {
            ka.cycleHitTiming();
            saveConfig();
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (event.button() == 0 && draggingKillAuraRange && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraRangeFromMouse((int) event.x(), kaRangeBarX1, kaRangeBarX2);
            return true;
        }
        if (event.button() == 0 && draggingKillAuraCps && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraCpsFromMouse((int) event.x(), kaCpsBarX1, kaCpsBarX2);
            return true;
        }
        if (event.button() == 0 && draggingKillAuraHitChance && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraHitChanceFromMouse((int) event.x(), kaHitChanceBarX1, kaHitChanceBarX2);
            return true;
        }
        if (event.button() == 0 && draggingKillAuraCircleRadius && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraCircleRadiusFromMouse((int) event.x(), kaCircleRadiusBarX1, kaCircleRadiusBarX2);
            return true;
        }
        if (event.button() == 0 && draggingKillAuraCircleSpeed && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraCircleSpeedFromMouse((int) event.x(), kaCircleSpeedBarX1, kaCircleSpeedBarX2);
            return true;
        }
        if (event.button() == 0 && draggingKillAuraPrediction && "KillAura".equals(openedModuleSettings)) {
            updateKillAuraPredictionFromMouse((int) event.x(), kaPredictionBarX1, kaPredictionBarX2);
            return true;
        }

        if (event.button() == 0 && dragging) {
            int mouseX = (int) event.x();
            int mouseY = (int) event.y();

            int currentW = getWindowWidth();
            int currentH = getWindowHeight();
            windowX = clamp(mouseX - dragOffsetX, OUTER_MARGIN, Math.max(OUTER_MARGIN, this.width - currentW - OUTER_MARGIN));
            windowY = clamp(mouseY - dragOffsetY, OUTER_MARGIN, Math.max(OUTER_MARGIN, this.height - currentH - OUTER_MARGIN));
            return true;
        }

        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) {
            dragging = false;
            draggingKillAuraRange = false;
            draggingKillAuraCps = false;
            draggingKillAuraHitChance = false;
            draggingKillAuraCircleRadius = false;
            draggingKillAuraCircleSpeed = false;
            draggingKillAuraPrediction = false;
        }
        return super.mouseReleased(event);
    }

    private void updateKillAuraRangeFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        // Range from 2.0 to 6.0
        double range = 2.0D + (4.0D * t);
        KillAuraModule.INSTANCE.setRange(range);
        saveConfig();
    }

    private void updateKillAuraCpsFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        // CPS from 1.0 to 20.0
        double cps = 1.0D + (19.0D * t);
        KillAuraModule.INSTANCE.setCps(cps);
        saveConfig();
    }

    private void updateKillAuraHitChanceFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        int chance = 1 + Math.round(99.0F * t);
        KillAuraModule.INSTANCE.setHitChance(chance);
        saveConfig();
    }

    private void updateKillAuraCircleRadiusFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        double radius = 1.2D + (3.8D * t);
        KillAuraModule.INSTANCE.setCircleRadius(radius);
        saveConfig();
    }

    private void updateKillAuraCircleSpeedFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        double speed = 0.05D + (0.40D * t);
        KillAuraModule.INSTANCE.setCircleSpeed(speed);
        saveConfig();
    }

    private void updateKillAuraPredictionFromMouse(int mouseX, int barX1, int barX2) {
        int width = Math.max(1, barX2 - barX1);
        float t = clamp(mouseX - barX1, 0, width) / (float) width;
        double prediction = 6.0D * t;
        KillAuraModule.INSTANCE.setPredictionTicks(prediction);
        saveConfig();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean isInDragZone(int mouseX, int mouseY) {
        return isInside(mouseX, mouseY, windowX, windowY, windowX + getWindowWidth(), windowY + HEADER_H);
    }

    private static boolean isInside(int mouseX, int mouseY, int x1, int y1, int x2, int y2) {
        return mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String keyName(int keyCode) {
        if (keyCode < 0) return "None";
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSHIFT";
        if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSHIFT";
        if (keyCode == GLFW.GLFW_KEY_LEFT_CONTROL) return "LCTRL";
        if (keyCode == GLFW.GLFW_KEY_RIGHT_CONTROL) return "RCTRL";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null && !name.isEmpty()) return name.toUpperCase();
        return "KEY_" + keyCode;
    }

    public static void toggleModuleByName(String module) {
        boolean next = !PERSISTENT_MODULE_STATES.getOrDefault(module, false);
        PERSISTENT_MODULE_STATES.put(module, next);
        if ("NoFall".equals(module)) {
            NoFallModule.INSTANCE.setEnabled(next);
        } else if ("LegitStrafe".equals(module)) {
            LegitStrafeModule.INSTANCE.setEnabled(next);
        } else if ("Fly".equals(module)) {
            FlyModule.INSTANCE.setEnabled(next);
            while (FlyModule.INSTANCE.getMode() != FLY_MODE) {
                FlyModule.INSTANCE.cycleMode();
            }
        } else if ("Speed".equals(module)) {
            SpeedModule.INSTANCE.setEnabled(next);
        } else if ("LongJump".equals(module)) {
            LongJumpModule.INSTANCE.setEnabled(next);
            LongJumpModule.INSTANCE.setAutoReset(LONGJUMP_AUTO_RESET);
            while (LongJumpModule.INSTANCE.getJumpSpeedMode() != LONGJUMP_JUMP_SPEED) {
                LongJumpModule.INSTANCE.cycleJumpSpeedMode();
            }
        } else if ("KillAura".equals(module)) {
            KillAuraModule.INSTANCE.setEnabled(next);
        } else if ("Chams".equals(module)) {
            ChamsModule.INSTANCE.setEnabled(next);
            syncChamsToModule();
        } else if ("CustomWorld".equals(module)) {
            CustomWorldModule.INSTANCE.setEnabled(next);
            syncCustomWorldToModule();
        } else if ("NameTags".equals(module)) {
            NameTagsModule.INSTANCE.setEnabled(next);
        }
        saveConfig();
    }

    private void setModuleState(String module, boolean state) {
        moduleStates.put(module, state);
        PERSISTENT_MODULE_STATES.put(module, state);
        if ("NoFall".equals(module)) {
            NoFallModule.INSTANCE.setEnabled(state);
        } else if ("LegitStrafe".equals(module)) {
            LegitStrafeModule.INSTANCE.setEnabled(state);
        } else if ("Fly".equals(module)) {
            FlyModule.INSTANCE.setEnabled(state);
            while (FlyModule.INSTANCE.getMode() != FLY_MODE) {
                FlyModule.INSTANCE.cycleMode();
            }
        } else if ("Speed".equals(module)) {
            SpeedModule.INSTANCE.setEnabled(state);
        } else if ("LongJump".equals(module)) {
            LongJumpModule.INSTANCE.setEnabled(state);
            LongJumpModule.INSTANCE.setAutoReset(LONGJUMP_AUTO_RESET);
            while (LongJumpModule.INSTANCE.getJumpSpeedMode() != LONGJUMP_JUMP_SPEED) {
                LongJumpModule.INSTANCE.cycleJumpSpeedMode();
            }
        } else if ("KillAura".equals(module)) {
            KillAuraModule.INSTANCE.setEnabled(state);
        } else if ("Chams".equals(module)) {
            ChamsModule.INSTANCE.setEnabled(state);
            syncChamsToModule();
        } else if ("CustomWorld".equals(module)) {
            CustomWorldModule.INSTANCE.setEnabled(state);
            syncCustomWorldToModule();
        } else if ("NameTags".equals(module)) {
            NameTagsModule.INSTANCE.setEnabled(state);
        }
        saveConfig();
    }

    private static void syncChamsToModule() {
        var chams = ChamsModule.INSTANCE;
        chams.setPlayers(CHAMS_PLAYERS);
        chams.setMobs(CHAMS_MOBS);
        chams.setHighlight(CHAMS_HIGHLIGHT);
        while (chams.getColorPreset() != CHAMS_COLOR) {
            chams.cycleColorPreset();
        }
    }

    private static void syncCustomWorldToModule() {
        var customWorld = CustomWorldModule.INSTANCE;
        while (customWorld.getColorPreset() != CUSTOM_WORLD_COLOR) {
            customWorld.cycleColorPreset();
        }
        while (customWorld.getTimePreset() != CUSTOM_WORLD_TIME) {
            customWorld.cycleTimePreset();
        }
        while (customWorld.getWeatherPreset() != CUSTOM_WORLD_WEATHER) {
            customWorld.cycleWeatherPreset();
        }
    }

    public boolean keyPressed(KeyEvent event) {
        if (bindingModule != null) {
            int keyCode = event.key();
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                PERSISTENT_MODULE_BINDS.put(bindingModule, -1);
            } else {
                PERSISTENT_MODULE_BINDS.put(bindingModule, keyCode);
            }
            bindingModule = null;
            saveConfig();
            return true;
        }
        return super.keyPressed(event);
    }

    public static void ensureConfigLoaded() {
        if (CONFIG_LOADED) {
            return;
        }
        CONFIG_LOADED = true;
        loadConfig();
    }

    public static void persistConfig() {
        saveConfig();
    }

    private static void loadConfig() {
        Properties props = ConfigManager.load();
        PERSISTENT_ACTIVE_CATEGORY = parseCategory(props.getProperty("ui.activeCategory"), Category.AIMBOT);
        HUD_SHOW_NICK = parseBoolean(props.getProperty("hud.showNick"), HUD_SHOW_NICK);
        HUD_SHOW_FPS = parseBoolean(props.getProperty("hud.showFps"), HUD_SHOW_FPS);
        HUD_SHOW_TPS = parseBoolean(props.getProperty("hud.showTps"), HUD_SHOW_TPS);
        HUD_SHOW_ARRAYLIST = parseBoolean(props.getProperty("hud.showArrayList"), HUD_SHOW_ARRAYLIST);
        CHAMS_PLAYERS = parseBoolean(props.getProperty("chams.players"), CHAMS_PLAYERS);
        CHAMS_MOBS = parseBoolean(props.getProperty("chams.mobs"), CHAMS_MOBS);
        CHAMS_HIGHLIGHT = parseBoolean(props.getProperty("chams.highlight"), CHAMS_HIGHLIGHT);
        CHAMS_COLOR = parseColor(props.getProperty("chams.color"), CHAMS_COLOR);
        CUSTOM_WORLD_COLOR = parseCustomWorldColor(props.getProperty("customWorld.color"), CUSTOM_WORLD_COLOR);
        CUSTOM_WORLD_TIME = parseCustomWorldTime(props.getProperty("customWorld.time"), CUSTOM_WORLD_TIME);
        CUSTOM_WORLD_WEATHER = parseCustomWorldWeather(props.getProperty("customWorld.weather"), CUSTOM_WORLD_WEATHER);
        LONGJUMP_AUTO_RESET = parseBoolean(props.getProperty("longJump.autoReset"), LONGJUMP_AUTO_RESET);
        LONGJUMP_JUMP_SPEED = parseLongJumpJumpSpeed(props.getProperty("longJump.jumpSpeed"), LONGJUMP_JUMP_SPEED);
        FLY_MODE = parseFlyMode(props.getProperty("fly.mode"), FLY_MODE);
        LongJumpModule.INSTANCE.setAutoReset(LONGJUMP_AUTO_RESET);
        while (LongJumpModule.INSTANCE.getJumpSpeedMode() != LONGJUMP_JUMP_SPEED) {
            LongJumpModule.INSTANCE.cycleJumpSpeedMode();
        }
        while (FlyModule.INSTANCE.getMode() != FLY_MODE) {
            FlyModule.INSTANCE.cycleMode();
        }
        int hudX = parseInt(props.getProperty("hud.x"), ClientHudOverlay.getHudX());
        int hudY = parseInt(props.getProperty("hud.y"), ClientHudOverlay.getHudY());
        int targetX = parseInt(props.getProperty("targetHud.x"), ClientHudOverlay.getTargetHudX());
        int targetY = parseInt(props.getProperty("targetHud.y"), ClientHudOverlay.getTargetHudY());
        int keyBordsX = parseInt(props.getProperty("keybords.x"), ClientHudOverlay.getKeyBordsX());
        int keyBordsY = parseInt(props.getProperty("keybords.y"), ClientHudOverlay.getKeyBordsY());
        int arrayListX = parseInt(props.getProperty("arrayList.x"), ClientHudOverlay.getArrayListX());
        int arrayListY = parseInt(props.getProperty("arrayList.y"), ClientHudOverlay.getArrayListY());
        ClientHudOverlay.setHudPosition(hudX, hudY);
        ClientHudOverlay.setTargetHudPosition(targetX, targetY);
        ClientHudOverlay.setKeyBordsPosition(keyBordsX, keyBordsY);
        ClientHudOverlay.setArrayListPosition(arrayListX, arrayListY);

        for (String module : List.of("KillAura", "AutoClicker", "Reach", "AimAssist", "TriggerBot", "ESP", "Tracers", "XRay", "Chams", "CustomWorld", "NameTags", "KeyBords", "Fly", "Speed", "Step", "NoSlow", "NoFall", "LongJump", "LegitStrafe", "AutoFish", "FullBright", "HUD", "ChestStealer", "FastPlace")) {
            String stateKey = "module." + module + ".enabled";
            String bindKey = "module." + module + ".bind";
            if (props.containsKey(stateKey)) {
                PERSISTENT_MODULE_STATES.put(module, parseBoolean(props.getProperty(stateKey), false));
            }
            if (props.containsKey(bindKey)) {
                PERSISTENT_MODULE_BINDS.put(module, parseInt(props.getProperty(bindKey), -1));
            }
        }

        var ka = KillAuraModule.INSTANCE;
        ka.setRange(parseDouble(props.getProperty("ka.range"), ka.getRange(), 2.0D, 6.0D));
        ka.setCps(parseDouble(props.getProperty("ka.cps"), ka.getCps(), 1.0D, 20.0D));
        ka.setAutoCpsByWeapon(parseBoolean(props.getProperty("ka.autoCps"), ka.isAutoCpsByWeapon()));
        ka.setFixedMovement(parseBoolean(props.getProperty("ka.fixedMove"), ka.isFixedMovement()));
        ka.setCircleStrafe(parseBoolean(props.getProperty("ka.circle"), ka.isCircleStrafe()));
        ka.setCircleRadius(parseDouble(props.getProperty("ka.circleRadius"), ka.getCircleRadius(), 1.2D, 5.0D));
        ka.setCircleSpeed(parseDouble(props.getProperty("ka.circleSpeed"), ka.getCircleSpeed(), 0.05D, 0.45D));
        ka.setPredictionTicks(parseDouble(props.getProperty("ka.prediction"), ka.getPredictionTicks(), 0.0D, 6.0D));
        ka.setHitChance(parseInt(props.getProperty("ka.hitChance"), ka.getHitChance()));

        String attackMode = props.getProperty("ka.attackMode");
        if (attackMode != null) {
            for (int i = 0; i < KillAuraModule.AttackMode.values().length && !ka.getAttackMode().name().equals(attackMode); i++) {
                ka.cycleAttackMode();
            }
        }
        String rotMode = props.getProperty("ka.rotationMode");
        if (rotMode != null) {
            for (int i = 0; i < KillAuraModule.RotationMode.values().length && !ka.getRotationMode().name().equals(rotMode); i++) {
                ka.cycleRotationMode();
            }
        }
        String timing = props.getProperty("ka.hitTiming");
        if (timing != null) {
            for (int i = 0; i < KillAuraModule.HitTiming.values().length && !ka.getHitTiming().name().equals(timing); i++) {
                ka.cycleHitTiming();
            }
        }
        String hitbox = props.getProperty("ka.hitbox");
        if (hitbox != null) {
            for (int i = 0; i < KillAuraModule.HitboxPart.values().length && !ka.getHitboxPart().name().equals(hitbox); i++) {
                ka.cycleHitboxPart();
            }
        }
    }

    private static void saveConfig() {
        Properties props = new Properties();
        props.setProperty("ui.activeCategory", PERSISTENT_ACTIVE_CATEGORY.name());
        props.setProperty("hud.showNick", String.valueOf(HUD_SHOW_NICK));
        props.setProperty("hud.showFps", String.valueOf(HUD_SHOW_FPS));
        props.setProperty("hud.showTps", String.valueOf(HUD_SHOW_TPS));
        props.setProperty("hud.showArrayList", String.valueOf(HUD_SHOW_ARRAYLIST));
        props.setProperty("chams.players", String.valueOf(CHAMS_PLAYERS));
        props.setProperty("chams.mobs", String.valueOf(CHAMS_MOBS));
        props.setProperty("chams.highlight", String.valueOf(CHAMS_HIGHLIGHT));
        props.setProperty("chams.color", CHAMS_COLOR.name());
        props.setProperty("customWorld.color", CUSTOM_WORLD_COLOR.name());
        props.setProperty("customWorld.time", CUSTOM_WORLD_TIME.name());
        props.setProperty("customWorld.weather", CUSTOM_WORLD_WEATHER.name());
        props.setProperty("longJump.autoReset", String.valueOf(LONGJUMP_AUTO_RESET));
        props.setProperty("longJump.jumpSpeed", LONGJUMP_JUMP_SPEED.name());
        props.setProperty("fly.mode", FLY_MODE.name());
        props.setProperty("hud.x", String.valueOf(ClientHudOverlay.getHudX()));
        props.setProperty("hud.y", String.valueOf(ClientHudOverlay.getHudY()));
        props.setProperty("targetHud.x", String.valueOf(ClientHudOverlay.getTargetHudX()));
        props.setProperty("targetHud.y", String.valueOf(ClientHudOverlay.getTargetHudY()));
        props.setProperty("keybords.x", String.valueOf(ClientHudOverlay.getKeyBordsX()));
        props.setProperty("keybords.y", String.valueOf(ClientHudOverlay.getKeyBordsY()));
        props.setProperty("arrayList.x", String.valueOf(ClientHudOverlay.getArrayListX()));
        props.setProperty("arrayList.y", String.valueOf(ClientHudOverlay.getArrayListY()));

        for (Map.Entry<String, Boolean> entry : PERSISTENT_MODULE_STATES.entrySet()) {
            props.setProperty("module." + entry.getKey() + ".enabled", String.valueOf(entry.getValue()));
        }
        for (Map.Entry<String, Integer> entry : PERSISTENT_MODULE_BINDS.entrySet()) {
            props.setProperty("module." + entry.getKey() + ".bind", String.valueOf(entry.getValue()));
        }

        var ka = KillAuraModule.INSTANCE;
        props.setProperty("ka.range", String.valueOf(ka.getRange()));
        props.setProperty("ka.cps", String.valueOf(ka.getCps()));
        props.setProperty("ka.autoCps", String.valueOf(ka.isAutoCpsByWeapon()));
        props.setProperty("ka.fixedMove", String.valueOf(ka.isFixedMovement()));
        props.setProperty("ka.circle", String.valueOf(ka.isCircleStrafe()));
        props.setProperty("ka.circleRadius", String.valueOf(ka.getCircleRadius()));
        props.setProperty("ka.circleSpeed", String.valueOf(ka.getCircleSpeed()));
        props.setProperty("ka.prediction", String.valueOf(ka.getPredictionTicks()));
        props.setProperty("ka.hitChance", String.valueOf(ka.getHitChance()));
        props.setProperty("ka.attackMode", ka.getAttackMode().name());
        props.setProperty("ka.rotationMode", ka.getRotationMode().name());
        props.setProperty("ka.hitTiming", ka.getHitTiming().name());
        props.setProperty("ka.hitbox", ka.getHitboxPart().name());

        ConfigManager.save(props);
    }

    private static boolean parseBoolean(String raw, boolean def) {
        return raw == null ? def : Boolean.parseBoolean(raw);
    }

    private static int parseInt(String raw, int def) {
        try {
            return raw == null ? def : Integer.parseInt(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static double parseDouble(String raw, double def, double min, double max) {
        try {
            double value = raw == null ? def : Double.parseDouble(raw);
            return Math.max(min, Math.min(max, value));
        } catch (Exception ignored) {
            return def;
        }
    }

    private static ChamsModule.ColorPreset parseColor(String raw, ChamsModule.ColorPreset def) {
        if (raw == null) return def;
        try {
            return ChamsModule.ColorPreset.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static CustomWorldModule.ColorPreset parseCustomWorldColor(String raw, CustomWorldModule.ColorPreset def) {
        if (raw == null) return def;
        try {
            return CustomWorldModule.ColorPreset.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static CustomWorldModule.TimePreset parseCustomWorldTime(String raw, CustomWorldModule.TimePreset def) {
        if (raw == null) return def;
        try {
            return CustomWorldModule.TimePreset.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static CustomWorldModule.WeatherPreset parseCustomWorldWeather(String raw, CustomWorldModule.WeatherPreset def) {
        if (raw == null) return def;
        try {
            return CustomWorldModule.WeatherPreset.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static LongJumpModule.JumpSpeedMode parseLongJumpJumpSpeed(String raw, LongJumpModule.JumpSpeedMode def) {
        if (raw == null) return def;
        try {
            return LongJumpModule.JumpSpeedMode.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static FlyModule.Mode parseFlyMode(String raw, FlyModule.Mode def) {
        if (raw == null) return def;
        try {
            return FlyModule.Mode.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private static Category parseCategory(String raw, Category def) {
        if (raw == null) return def;
        try {
            return Category.valueOf(raw);
        } catch (Exception ignored) {
            return def;
        }
    }

    private int getWindowWidth() {
        return Math.min(WINDOW_W, Math.max(700, this.width - OUTER_MARGIN * 2));
    }

    private int getWindowHeight() {
        return Math.min(WINDOW_H, Math.max(420, this.height - OUTER_MARGIN * 2));
    }

    private enum Category {
        AIMBOT("Aimbot", "A", "COMBAT"),
        VISUALS("Visuals", "V", "VIS"),
        MOVEMENT("Movement", "M", "MOVE"),
        MISC("Misc", "*", "MISC"),
        CONFIGS("Configs", "C", "CFG");

        private final String label;
        private final String icon;
        private final String shortName;

        Category(String label, String icon, String shortName) {
            this.label = label;
            this.icon = icon;
            this.shortName = shortName;
        }
    }
}
