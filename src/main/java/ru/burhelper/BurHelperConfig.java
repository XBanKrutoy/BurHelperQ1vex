package ru.burhelper;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class BurHelperConfig {
    public static boolean enabled = true;
    public static boolean fillEnabled = true;
    public static int transparency = 58; // percent
    public static int colorIndex = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("burhelper.properties");
    private static final int[][] COLORS = {
            {35, 185, 255},   // cyan
            {165, 90, 255},   // purple
            {55, 235, 105},   // green
            {255, 155, 45}    // orange
    };
    private static final String[] COLOR_NAMES = {"Голубой", "Фиолетовый", "Зелёный", "Оранжевый"};

    private BurHelperConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            fillEnabled = Boolean.parseBoolean(p.getProperty("fill", "true"));
            transparency = clamp(parseInt(p.getProperty("transparency"), 58), 0, 95);
            colorIndex = Math.floorMod(parseInt(p.getProperty("color"), 0), COLORS.length);
        } catch (IOException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("fill", Boolean.toString(fillEnabled));
        p.setProperty("transparency", Integer.toString(transparency));
        p.setProperty("color", Integer.toString(colorIndex));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "BurHelper settings");
            }
        } catch (IOException ignored) { }
    }

    public static int red() { return COLORS[colorIndex][0]; }
    public static int green() { return COLORS[colorIndex][1]; }
    public static int blue() { return COLORS[colorIndex][2]; }
    public static String colorName() { return COLOR_NAMES[colorIndex]; }
    public static void nextColor() { colorIndex = (colorIndex + 1) % COLORS.length; save(); }
    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (Exception ignored) { return fallback; }
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
}
