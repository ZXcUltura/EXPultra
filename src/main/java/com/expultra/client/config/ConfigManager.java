package com.expultra.client.config;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigManager {
    private static final String FILE_NAME = "expultra-client.properties";

    private ConfigManager() {}

    public static Path configPath() {
        Path gameDir = Minecraft.getInstance().gameDirectory.toPath();
        return gameDir.resolve("config").resolve(FILE_NAME);
    }

    public static Properties load() {
        Properties props = new Properties();
        Path path = configPath();
        if (!Files.exists(path)) {
            return props;
        }

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException ignored) {
        }
        return props;
    }

    public static void save(Properties props) {
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                props.store(writer, "EXPultra client config");
            }
        } catch (IOException ignored) {
        }
    }
}
