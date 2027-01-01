package dev.aetheris.core;

/** Deterministic integer hashing shared by weather, wind and particle systems. */
public final class Rng {
    private Rng() {}

    /** SplitMix64 finalizer. */
    public static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static long hash(long seed, long a, long b, long c) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = mix(h ^ a);
        h = mix(h ^ b);
        return mix(h ^ c);
    }

    /** Stable hash for a 3-D integer lattice coordinate. */
    public static long hash3(long seed, int x, int y, int z) {
        return hash(seed, x, y, z);
    }

    /** Unit float in [0, 1) from a 64-bit hash. */
    public static float unit(long h) {
        return ((h >>> 40) & 0xFFFFFFL) / (float) (1L << 24);
    }
}
