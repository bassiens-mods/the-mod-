package dev.aetheris.weather;

import dev.aetheris.core.Rng;

import java.util.List;

/**
 * Coherent world wind shared by clouds, particles, flora bend and cape sway.
 * Pure deterministic function of world position and game time, so all systems describe
 * the same world (Section 24 final master instruction).
 */
public final class WindField {
    private final long seed;

    public WindField(long seed) { this.seed = seed; }

    /** Returns wind vector (vx, vz) in blocks/second at (x, z, gameTime). */
    public float[] sample(double x, double z, long gameTime, List<StormField.Cell> cells) {
        double t = gameTime / 20.0; // seconds
        float macroAngle = (float) (Math.sin(t * 0.017 + Rng.unit(Rng.hash(seed, 0, 0, 1)) * 6.283) * 1.2 + 0.6);
        float baseSpeed = 0.9f + 0.35f * (float) Math.sin(t * 0.031);

        // Slow spatial variation so nearby particles move coherently.
        float spatial = (float) (Math.sin(x * 0.0025 + t * 0.09) * Math.cos(z * 0.0021 - t * 0.07));
        float speed = baseSpeed * (1.0f + 0.25f * spatial);

        // Storm cells rotate and accelerate local wind.
        float storm = WeatherSampler.combinedIntensity(cells, x, z);
        float angle = macroAngle + storm * 0.8f + spatial * 0.25f;
        speed *= 1.0f + 2.2f * storm;

        float gust = 1.0f + 0.18f * (float) Math.sin(t * 1.7 + x * 0.01 + z * 0.013);
        speed *= gust;

        return new float[]{(float) Math.cos(angle) * speed, (float) Math.sin(angle) * speed, storm};
    }
}
