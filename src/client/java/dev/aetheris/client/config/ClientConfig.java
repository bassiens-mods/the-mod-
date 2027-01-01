package dev.aetheris.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.aetheris.Aetheris;
import dev.aetheris.core.ConfigSanitizer;
import dev.aetheris.core.Preset;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/** Client visual/accessibility config with atomic writes and sanitized ranges (F-1332..F-1334). */
public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetheris.json");
    private static Data data = new Data();

    public static final class Data {
        public int schemaVersion = 1;
        public String preset = "balanced";
        public boolean autoQuality = true;
        public boolean photosensitivitySafeMode = false;
        public boolean motionComfort = false;
        public float cameraBankDegrees = 6.0f;
        public int particleBudget = 16_000;
        public boolean stormVisuals = true;
        public boolean showHudOverlay = false;
        public Map<String, Boolean> shaderOverrides = new HashMap<>();
    }

    public static Data get() { return data; }
    public static Preset preset() { return Preset.fromName(data.preset, Preset.BALANCED); }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
                if (loaded != null) data = sanitize(loaded);
            }
            save();
        } catch (IOException | RuntimeException e) {
            Aetheris.LOG.warn("Aetheris config unreadable; using safe defaults", e);
            data = new Data();
        }
    }

    public static void save() {
        data = sanitize(data);
        try {
            Path tmp = FILE.resolveSibling("aetheris.json.tmp");
            Files.writeString(tmp, GSON.toJson(data));
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Aetheris.LOG.warn("Failed to save Aetheris config", e);
        }
    }

    /** Pure-visible sanitization shared with unit tests via ConfigSanitizer. */
    public static Data sanitize(Data d) {
        if (d.shaderOverrides == null) d.shaderOverrides = new HashMap<>();
        d.preset = ConfigSanitizer.sanitizePreset(d.preset);
        Preset preset = Preset.fromName(d.preset, Preset.BALANCED);
        d.cameraBankDegrees = ConfigSanitizer.cameraBankDegrees(d.cameraBankDegrees, d.motionComfort);
        d.particleBudget = ConfigSanitizer.particleBudget(d.particleBudget, preset);
        return d;
    }
}
