package dev.aetheris.weather;

import dev.aetheris.core.Rng;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * Deterministic moving weather fronts (F-085 / F-383 / F-656). Pure Java: client and server
 * evaluate identical cells for the same seed, position and game time.
 * Each cell forms, matures and dissipates across one in-game day via a sine envelope.
 */
public final class StormField {
    public record Cell(long id, double x, double z, float radius, float intensity) {}

    public static final int REGION = 1024;         // blocks per region side
    public static final long EPOCH_TICKS = 24_000L; // one lifecycle per in-game day
    private static final double STORM_PROBABILITY = 0.35;
    private static final double DRIFT_DISTANCE = 600.0;

    private final long seed;

    public StormField(long seed) { this.seed = seed; }
    public long seed() { return seed; }

    /** Active cells in the 3x3 regions around (px, pz). */
    public List<Cell> cellsNear(double px, double pz, long gameTime) {
        List<Cell> out = new ArrayList<>(9);
        long epoch = Math.floorDiv(gameTime, EPOCH_TICKS);
        double phase = (double) Math.floorMod(gameTime, EPOCH_TICKS) / EPOCH_TICKS;
        int rx0 = Math.floorDiv((int) Math.floor(px), REGION);
        int rz0 = Math.floorDiv((int) Math.floor(pz), REGION);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int rx = rx0 + dx;
                int rz = rz0 + dz;
                long id = Rng.hash(seed, rx, rz, epoch);
                SplittableRandom rng = new SplittableRandom(id);
                if (rng.nextDouble() > STORM_PROBABILITY) continue;

                double startX = (rx + rng.nextDouble()) * REGION;
                double startZ = (rz + rng.nextDouble()) * REGION;
                double windAngle = rng.nextDouble() * Math.PI * 2.0;
                double travel = DRIFT_DISTANCE * phase;

                double x = startX + Math.cos(windAngle) * travel;
                double z = startZ + Math.sin(windAngle) * travel;
                float radius = (float) (120.0 + rng.nextDouble() * 260.0);
                float peak = (float) (0.3 + rng.nextDouble() * 0.7);
                float intensity = (float) (peak * Math.sin(Math.PI * phase));

                out.add(new Cell(id, x, z, radius, intensity));
            }
        }
        return out;
    }
}
