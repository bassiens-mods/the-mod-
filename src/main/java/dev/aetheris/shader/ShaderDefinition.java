package dev.aetheris.shader;

import java.util.Map;

/**
 * Data-driven definition for one of the 20 Shader Forge built-ins (Part 16).
 * Shaders are configurable through JSON tweaks; no GLSL required for creators (F-3762).
 */
public record ShaderDefinition(
        String id,
        String title,
        String family,
        float costMs,
        boolean defaultEnabled,
        String safeMode,
        Map<String, Float> uniforms,
        String glslFile,
        String notes
) {
    public static final String SAFE_OFF = "off";
    public static final String SAFE_STATIC = "static";
    public static final String SAFE_REDUCED = "reduced";

    public ShaderDefinition {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("shader id is required");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("shader title is required");
        if (costMs < 0f) throw new IllegalArgumentException("costMs must be non-negative");
        if (!SAFE_OFF.equals(safeMode) && !SAFE_STATIC.equals(safeMode) && !SAFE_REDUCED.equals(safeMode)) {
            throw new IllegalArgumentException("invalid safeMode: " + safeMode);
        }
        uniforms = uniforms == null ? Map.of() : Map.copyOf(uniforms);
        notes = notes == null ? "" : notes;
    }

    /** Effective cost when photosensitivity safe mode is active. */
    public float effectiveCostMs(boolean photosensitivitySafeMode) {
        if (!photosensitivitySafeMode) return costMs;
        return switch (safeMode) {
            case SAFE_OFF -> 0f;
            case SAFE_STATIC -> costMs * 0.5f;
            case SAFE_REDUCED -> costMs * 0.8f;
            default -> costMs;
        };
    }

    public boolean enabledInSafeMode(boolean photosensitivitySafeMode) {
        return !photosensitivitySafeMode || !SAFE_OFF.equals(safeMode);
    }
}
