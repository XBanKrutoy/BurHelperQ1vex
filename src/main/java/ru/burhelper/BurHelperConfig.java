package ru.burhelper;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class BurHelperConfig {
    public static boolean enabled = true;
    public static boolean fillEnabled = true;
    /** 0 = opaque, 100 = fully transparent. */
    public static int transparency = 62;
    public static int colorIndex = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("burhelper.properties");
    private static final int[][] COLORS = {
            {48, 190, 255},
            {166, 105, 255},
            {75, 235, 135},
            {255, 166, 70},
            {255, 92, 125}
    };
    private static final String[] COLOR_NAMES = {
            "Голубой", "Фиолетовый", "Зелёный", "Оранжевый", "Красный"
    };

    private BurHelperConfig() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            fillEnabled = Boolean.parseBoolean(properties.getProperty("fillEnabled", "true"));
            transparency = clamp(parseInt(properties.getProperty("transparency"), 62), 0, 100);
            colorIndex = Math.floorMod(parseInt(properties.getProperty("colorIndex"), 0), COLORS.length);
        } catch (IOException exception) {
            System.err.println("[BurHelper] Не удалось прочитать настройки: " + exception.getMessage());
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("fillEnabled", Boolean.toString(fillEnabled));
        properties.setProperty("transparency", Integer.toString(clamp(transparency, 0, 100)));
        properties.setProperty("colorIndex", Integer.toString(Math.floorMod(colorIndex, COLORS.length)));

        Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "BurHelper 2.0 settings");
            }
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveNotSupported) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[BurHelper] Не удалось сохранить настройки: " + exception.getMessage());
        }
    }

    public static int red() { return COLORS[colorIndex][0]; }
    public static int green() { return COLORS[colorIndex][1]; }
    public static int blue() { return COLORS[colorIndex][2]; }
    public static String colorName() { return COLOR_NAMES[colorIndex]; }

    public static int fillArgb() {
        int alpha = Math.round((100 - clamp(transparency, 0, 100)) * 255.0f / 100.0f);
        return (alpha << 24) | (red() << 16) | (green() << 8) | blue();
    }

    public static int strokeArgb() {
        return 0xFF000000 | (red() << 16) | (green() << 8) | blue();
    }

    public static void nextColor() {
        colorIndex = (colorIndex + 1) % COLORS.length;
        save();
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); }
        catch (RuntimeException ignored) { return fallback; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
