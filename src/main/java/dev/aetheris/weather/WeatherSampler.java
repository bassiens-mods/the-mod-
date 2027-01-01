package dev.aetheris.weather;

import java.util.List;

/** Evaluates combined storm/wind intensity at a world position from a set of storm cells. */
public final class WeatherSampler {
    private WeatherSampler() {}

    /** Smooth radial falloff: 1 at cell centre, 0 at the cell edge. */
    public static float cellFalloff(StormField.Cell cell, double px, double pz) {
        double dx = px - cell.x();
        double dz = pz - cell.z();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist >= cell.radius()) return 0.0f;
        float t = 1.0f - (float) (dist / cell.radius());
        return cell.intensity() * t * t * (3.0f - 2.0f * t); // smoothstep
    }

    /** Maximum single-cell intensity at a point, in [0, 1]. */
    public static float intensityAt(List<StormField.Cell> cells, double px, double pz) {
        float max = 0.0f;
        for (StormField.Cell cell : cells) {
            float v = cellFalloff(cell, px, pz);
            if (v > max) max = v;
        }
        return Math.min(1.0f, max);
    }

    /** Summed intensity, saturated at 1 — used for wind gusts and rain density. */
    public static float combinedIntensity(List<StormField.Cell> cells, double px, double pz) {
        float sum = 0.0f;
        for (StormField.Cell cell : cells) sum += cellFalloff(cell, px, pz);
        return Math.min(1.0f, sum);
    }

    /** Visual weather classification; purely presentational, never alters gameplay. */
    public enum Regime { CLEAR, BREEZE, OVERCAST, RAIN, STORM }

    public static Regime regime(float intensity) {
        if (intensity < 0.08f) return Regime.CLEAR;
        if (intensity < 0.28f) return Regime.BREEZE;
        if (intensity < 0.50f) return Regime.OVERCAST;
        if (intensity < 0.75f) return Regime.RAIN;
        return Regime.STORM;
    }
}
