package com.shieldmace.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ShieldMaceConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("shieldmace.json");

    private static ShieldMaceConfig instance;

    public enum SwapMode {
        KEYBIND_WITH_HOTBAR_FALLBACK("Keybind + Hotbar Fallback"),
        KEYBIND_ONLY("Keybind Only"),
        HOTBAR_AUTO("Hotbar Auto-Find");

        private final String displayName;

        SwapMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public SwapMode next() {
            SwapMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    public boolean enabled = true;
    public double minFallDistance = 5.0;
    public boolean requireActiveBlocking = true;

    public boolean triggerOnSword = true;
    public boolean triggerOnAxe = true;
    public boolean triggerOnSpear = true;

    // Delays in milliseconds
    public int axeAttackDelayMs = 0;       // 0 = instant shield break, 0-100 ms
    public int axeToMaceDelayMs = 0;       // 0 = instant swap to mace after shield break, 0-100 ms
    public int maceAttackDelayMs = 75;     // 1-100 ms (default 75 ms)
    public boolean returnToOriginalSlot = false;
    public int returnSlotDelayMs = 25;     // 1-100 ms

    public SwapMode swapMode = SwapMode.KEYBIND_WITH_HOTBAR_FALLBACK;

    public static ShieldMaceConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ShieldMaceConfig loaded = GSON.fromJson(reader, ShieldMaceConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    instance = loaded;
                    return;
                }
            } catch (IOException ignored) {
            }
        }
        instance = new ShieldMaceConfig();
        save();
    }

    public static void save() {
        if (instance == null) {
            instance = new ShieldMaceConfig();
        }
        instance.clamp();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public void resetDefaults() {
        enabled = true;
        minFallDistance = 5.0;
        requireActiveBlocking = true;
        triggerOnSword = true;
        triggerOnAxe = true;
        triggerOnSpear = true;
        axeAttackDelayMs = 0;
        axeToMaceDelayMs = 0;
        maceAttackDelayMs = 75;
        returnToOriginalSlot = false;
        returnSlotDelayMs = 25;
        swapMode = SwapMode.KEYBIND_WITH_HOTBAR_FALLBACK;
        save();
    }

    public void clamp() {
        if (minFallDistance < 1.0) minFallDistance = 1.0;
        if (minFallDistance > 20.0) minFallDistance = 20.0;
        axeAttackDelayMs = Math.max(0, Math.min(100, axeAttackDelayMs));
        axeToMaceDelayMs = Math.max(0, Math.min(100, axeToMaceDelayMs));
        maceAttackDelayMs = Math.max(1, Math.min(100, maceAttackDelayMs));
        returnSlotDelayMs = Math.max(1, Math.min(100, returnSlotDelayMs));
        if (swapMode == null) {
            swapMode = SwapMode.KEYBIND_WITH_HOTBAR_FALLBACK;
        }
    }
}
