package dev.aetheris.core;

/**
 * Pure-Java config validation. Accessibility precedence (Pillar IX / F-1334) is enforced here
 * so no caller can bypass motion-comfort or photosensitivity constraints.
 */
public final class ConfigSanitizer {
    public static final int MAX_FLASHES_PER_SECOND = 3;
    public static final float MAX_CAMERA_BANK_DEGREES = 18.0f;
    public static final int MAX_PARTICLE_BUDGET = 64_000;

    private ConfigSanitizer() {}

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float cameraBankDegrees(float requested, boolean motionComfort) {
        if (motionComfort) return 0.0f;
        return clamp(Float.isFinite(requested) ? requested : 0.0f, 0.0f, MAX_CAMERA_BANK_DEGREES);
    }

    public static int particleBudget(int requested, Preset preset) {
        int value = clamp(requested, 0, MAX_PARTICLE_BUDGET);
        return Math.min(value, preset.particleCap());
    }

    public static int flashCapPerSecond(int requested, boolean photosensitivitySafeMode) {
        if (photosensitivitySafeMode) return MAX_FLASHES_PER_SECOND;
        return clamp(requested, 0, MAX_FLASHES_PER_SECOND);
    }

    public static String sanitizePreset(String requested) {
        return Preset.fromName(requested, Preset.BALANCED).name().toLowerCase(java.util.Locale.ROOT);
    }
}
