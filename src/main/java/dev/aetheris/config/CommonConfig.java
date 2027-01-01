package dev.aetheris.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.aetheris.Aetheris;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Server-side enhancement config: whether to broadcast deterministic storm cells to clients. */
public final class CommonConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aetheris-common.json");
    private static Data data = new Data();

    public static final class Data {
        public int schemaVersion = 1;
        public boolean broadcastStorms = false;
        public int broadcastIntervalTicks = 100;
    }

    public static Data get() { return data; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
                if (loaded != null) {
                    loaded.broadcastIntervalTicks = Math.max(20, Math.min(1200, loaded.broadcastIntervalTicks));
                    data = loaded;
                }
            }
            save();
        } catch (IOException | RuntimeException e) {
            Aetheris.LOG.warn("Aetheris common config unreadable; using safe defaults", e);
            data = new Data();
        }
    }

    public static void save() {
        try {
            Path tmp = FILE.resolveSibling("aetheris-common.json.tmp");
            Files.writeString(tmp, GSON.toJson(data));
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Aetheris.LOG.warn("Failed to save Aetheris common config", e);
        }
    }
}
