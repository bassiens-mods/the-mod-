package dev.aetheris.shader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads and validates the 20 shader definitions from data/aetheris/shaders/shaders.json. */
public final class ShaderRegistry {
    private final Map<String, ShaderDefinition> definitions = new LinkedHashMap<>();

    public void load(Reader reader) {
        JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
        Map<String, ShaderDefinition> parsed = new LinkedHashMap<>();
        for (JsonElement element : array) {
            JsonObject o = element.getAsJsonObject();
            Map<String, Float> uniforms = new LinkedHashMap<>();
            JsonObject u = o.has("uniforms") ? o.getAsJsonObject("uniforms") : new JsonObject();
            for (Map.Entry<String, JsonElement> e : u.entrySet()) {
                uniforms.put(e.getKey(), e.getValue().getAsFloat());
            }
            ShaderDefinition def = new ShaderDefinition(
                    requireString(o, "id"),
                    requireString(o, "title"),
                    requireString(o, "family"),
                    o.has("costMs") ? o.get("costMs").getAsFloat() : 0f,
                    !o.has("defaultEnabled") || o.get("defaultEnabled").getAsBoolean(),
                    o.has("safeMode") ? o.get("safeMode").getAsString() : ShaderDefinition.SAFE_REDUCED,
                    uniforms,
                    optString(o, "glslFile"),
                    optString(o, "notes") != null ? optString(o, "notes") : ""
            );
            if (parsed.putIfAbsent(def.id(), def) != null) {
                throw new IllegalArgumentException("duplicate shader id: " + def.id());
            }
        }
        definitions.clear();
        definitions.putAll(parsed);
    }

    public ShaderDefinition get(String id) { return definitions.get(id); }
    public int size() { return definitions.size(); }
    public List<ShaderDefinition> all() { return Collections.unmodifiableList(new ArrayList<>(definitions.values())); }

    /** F-3770 combined budget for all enabled shader traits at Balanced. */
    public float combinedCostMs(boolean photosensitivitySafeMode) {
        float sum = 0f;
        for (ShaderDefinition d : definitions.values()) {
            if (d.defaultEnabled() && d.enabledInSafeMode(photosensitivitySafeMode)) {
                sum += d.effectiveCostMs(photosensitivitySafeMode);
            }
        }
        return sum;
    }

    private static String requireString(JsonObject o, String key) {
        if (!o.has(key) || o.get(key).isJsonNull()) throw new IllegalArgumentException("missing field: " + key);
        return o.get(key).getAsString();
    }

    private static String optString(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : null;
    }
}
