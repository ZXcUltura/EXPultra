package com.expultra.client.module.visual;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ViewportEvent;

public final class CustomWorldModule {
    public static final CustomWorldModule INSTANCE = new CustomWorldModule();
    private static boolean bootstrapped;

    private boolean enabled;
    private ColorPreset colorPreset = ColorPreset.CYAN;
    private TimePreset timePreset = TimePreset.OFF;
    private WeatherPreset weatherPreset = WeatherPreset.OFF;

    private CustomWorldModule() {}

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        ViewportEvent.ComputeFogColor.BUS.addListener(CustomWorldModule::onFogColor);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public ColorPreset getColorPreset() {
        return colorPreset;
    }

    public void cycleColorPreset() {
        ColorPreset[] values = ColorPreset.values();
        colorPreset = values[(colorPreset.ordinal() + 1) % values.length];
    }

    public TimePreset getTimePreset() {
        return timePreset;
    }

    public void cycleTimePreset() {
        TimePreset[] values = TimePreset.values();
        timePreset = values[(timePreset.ordinal() + 1) % values.length];
    }

    public WeatherPreset getWeatherPreset() {
        return weatherPreset;
    }

    public void cycleWeatherPreset() {
        WeatherPreset[] values = WeatherPreset.values();
        weatherPreset = values[(weatherPreset.ordinal() + 1) % values.length];
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.level == null) {
            return;
        }

        if (timePreset != TimePreset.OFF) {
            mc.level.setTimeFromServer(mc.level.getGameTime(), timePreset.dayTime(), false);
        }

        if (weatherPreset != WeatherPreset.OFF) {
            float rain = switch (weatherPreset) {
                case CLEAR -> 0.0F;
                case RAIN, THUNDER -> 1.0F;
                default -> mc.level.getRainLevel(1.0F);
            };
            float thunder = weatherPreset == WeatherPreset.THUNDER ? 1.0F : 0.0F;
            mc.level.setRainLevel(rain);
            mc.level.setThunderLevel(thunder);
        }
    }

    private static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!INSTANCE.enabled) {
            return;
        }
        // Soft tint keeps terrain readable while recoloring the world atmosphere.
        float mix = 0.45F;
        float r = event.getRed() * (1.0F - mix) + INSTANCE.colorPreset.red * mix;
        float g = event.getGreen() * (1.0F - mix) + INSTANCE.colorPreset.green * mix;
        float b = event.getBlue() * (1.0F - mix) + INSTANCE.colorPreset.blue * mix;

        float timeMul = switch (INSTANCE.timePreset) {
            case DAY -> 1.15F;
            case NOON -> 1.05F;
            case SUNSET -> 0.82F;
            case NIGHT -> 0.50F;
            case OFF -> 1.0F;
        };

        float weatherMul = switch (INSTANCE.weatherPreset) {
            case CLEAR -> 1.08F;
            case RAIN -> 0.78F;
            case THUNDER -> 0.58F;
            case OFF -> 1.0F;
        };

        float mul = timeMul * weatherMul;
        event.setRed(Math.min(1.0F, r * mul));
        event.setGreen(Math.min(1.0F, g * mul));
        event.setBlue(Math.min(1.0F, b * mul));
    }

    public enum ColorPreset {
        CYAN("Cyan", 0.18F, 0.90F, 0.90F),
        RED("Red", 0.95F, 0.35F, 0.35F),
        GREEN("Green", 0.33F, 0.95F, 0.52F),
        GOLD("Gold", 0.95F, 0.80F, 0.30F),
        PURPLE("Purple", 0.72F, 0.45F, 0.96F),
        WHITE("White", 0.95F, 0.95F, 0.95F);

        private final String label;
        private final float red;
        private final float green;
        private final float blue;

        ColorPreset(String label, float red, float green, float blue) {
            this.label = label;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public String label() {
            return label;
        }

    }

    public enum TimePreset {
        OFF("Off", -1L),
        DAY("Day", 1000L),
        NOON("Noon", 6000L),
        SUNSET("Sunset", 12000L),
        NIGHT("Night", 18000L);

        private final String label;
        private final long dayTime;

        TimePreset(String label, long dayTime) {
            this.label = label;
            this.dayTime = dayTime;
        }

        public String label() {
            return label;
        }

        public long dayTime() {
            return dayTime;
        }
    }

    public enum WeatherPreset {
        OFF("Off"),
        CLEAR("Clear"),
        RAIN("Rain"),
        THUNDER("Thunder");

        private final String label;

        WeatherPreset(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
