package com.expultra.client.module.visual;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class ChamsModule {
    public static final ChamsModule INSTANCE = new ChamsModule();

    private boolean enabled;
    private boolean players = true;
    private boolean mobs = true;
    private boolean highlight = true;
    private boolean showInvisible = false;
    private ColorPreset colorPreset = ColorPreset.CYAN;

    private ChamsModule() {}

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isPlayers() {
        return players;
    }

    public void setPlayers(boolean players) {
        this.players = players;
    }

    public boolean isMobs() {
        return mobs;
    }

    public void setMobs(boolean mobs) {
        this.mobs = mobs;
    }

    public boolean isHighlight() {
        return highlight;
    }

    public void setHighlight(boolean highlight) {
        this.highlight = highlight;
    }

    public boolean isShowInvisible() {
        return showInvisible;
    }

    public void setShowInvisible(boolean showInvisible) {
        this.showInvisible = showInvisible;
    }

    public ColorPreset getColorPreset() {
        return colorPreset;
    }

    public void cycleColorPreset() {
        ColorPreset[] presets = ColorPreset.values();
        int next = (colorPreset.ordinal() + 1) % presets.length;
        colorPreset = presets[next];
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
    }

    public boolean shouldApply(LivingEntity entity) {
        if (!enabled || !highlight) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return false;
        }
        if (!entity.isAlive() || entity.isRemoved() || entity == mc.player) {
            return false;
        }
        if (!showInvisible && entity.isInvisible()) {
            return false;
        }
        if (entity instanceof Player) {
            return players;
        }
        if (entity instanceof Mob) {
            return mobs;
        }
        return false;
    }

    public boolean shouldApply(EntityType<?> entityType, boolean invisible) {
        if (!enabled || !highlight) {
            return false;
        }
        if (!showInvisible && invisible) {
            return false;
        }
        if (entityType == EntityType.PLAYER) {
            return players;
        }
        return mobs;
    }

    public float visibleRed() { return colorPreset.red(); }
    public float visibleGreen() { return colorPreset.green(); }
    public float visibleBlue() { return colorPreset.blue(); }
    public float hiddenRed() { return 0.95F; }
    public float hiddenGreen() { return 0.28F; }
    public float hiddenBlue() { return 0.28F; }

    public enum ColorPreset {
        CYAN("Cyan", 0.09F, 0.88F, 0.86F, ChatFormatting.AQUA),
        RED("Red", 0.94F, 0.26F, 0.24F, ChatFormatting.RED),
        GREEN("Green", 0.20F, 0.86F, 0.44F, ChatFormatting.GREEN),
        GOLD("Gold", 0.95F, 0.76F, 0.18F, ChatFormatting.GOLD),
        PINK("Pink", 0.96F, 0.45F, 0.72F, ChatFormatting.LIGHT_PURPLE),
        WHITE("White", 0.92F, 0.92F, 0.92F, ChatFormatting.WHITE);

        private final String label;
        private final float red;
        private final float green;
        private final float blue;
        private final ChatFormatting chatColor;

        ColorPreset(String label, float red, float green, float blue, ChatFormatting chatColor) {
            this.label = label;
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.chatColor = chatColor;
        }

        public String label() {
            return label;
        }

        public float red() {
            return red;
        }

        public float green() {
            return green;
        }

        public float blue() {
            return blue;
        }

        public ChatFormatting chatColor() {
            return chatColor;
        }
    }
}
