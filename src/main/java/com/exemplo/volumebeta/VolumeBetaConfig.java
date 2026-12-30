package com.exemplo.volumebeta;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VolumeBetaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("volumebeta.json");

    private static ConfigData data = new ConfigData();

    private VolumeBetaConfig() {}

    public static boolean isAutoPlayEnabled() {
        return data.autoPlayEnabled;
    }

    public static void setAutoPlayEnabled(boolean enabled) {
        data.autoPlayEnabled = enabled;
        save();
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String json = Files.readString(CONFIG_PATH);
            ConfigData loaded = GSON.fromJson(json, ConfigData.class);
            if (loaded != null) {
                data = loaded;
            }
        } catch (IOException ignored) {
            data = new ConfigData();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException ignored) {
        }
    }

    private static class ConfigData {
        boolean autoPlayEnabled = true;
    }
}