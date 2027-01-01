package dev.aetheris.math;

import dev.aetheris.core.Rng;

/**
 * Deterministic 3-D curl noise for the CPU fallback of the AEROS particle engine (Section 26 /
 * Section 5). The curl of a vector potential is divergence-free, so particles swirl without
 * clumping. Finite-difference gradient is used to stay driver-independent and testable.
 */
public final class CurlNoise {
    private final long seed;
    private final float epsilon = 0.05f;

    public CurlNoise(long seed) { this.seed = seed; }

    /** Divergence-free velocity in [-2, 2]^3 written into out[0..2]. */
    public void curl(float x, float y, float z, float[] out) {
        float e = epsilon;
        // Potential P = (n1, n2, n3), each an independent offset of the same scalar field.
        float dP3dy = (n(3, x, y + e, z) - n(3, x, y - e, z)) / (2 * e);
        float dP2dz = (n(2, x, y, z + e) - n(2, x, y, z - e)) / (2 * e);
        float dP1dz = (n(1, x, y, z + e) - n(1, x, y, z - e)) / (2 * e);
        float dP3dx = (n(3, x + e, y, z) - n(3, x - e, y, z)) / (2 * e);
        float dP2dx = (n(2, x + e, y, z) - n(2, x - e, y, z)) / (2 * e);
        float dP1dy = (n(1, x, y + e, z) - n(1, x, y - e, z)) / (2 * e);

        out[0] = dP3dy - dP2dz;
        out[1] = dP1dz - dP3dx;
        out[2] = dP2dx - dP1dy;
    }

    /** Smooth 3-D value noise in [-1, 1]. */
    public float n(int channel, float x, float y, float z) {
        int xi = floor(x), yi = floor(y), zi = floor(z);
        float xf = x - xi, yf = y - yi, zf = z - zi;
        float u = fade(xf), v = fade(yf), w = fade(zf);

        float c000 = lattice(channel, xi, yi, zi);
        float c100 = lattice(channel, xi + 1, yi, zi);
        float c010 = lattice(channel, xi, yi + 1, zi);
        float c110 = lattice(channel, xi + 1, yi + 1, zi);
        float c001 = lattice(channel, xi, yi, zi + 1);
        float c101 = lattice(channel, xi + 1, yi, zi + 1);
        float c011 = lattice(channel, xi, yi + 1, zi + 1);
        float c111 = lattice(channel, xi + 1, yi + 1, zi + 1);

        float x00 = c000 + u * (c100 - c000);
        float x10 = c010 + u * (c110 - c010);
        float x01 = c001 + u * (c101 - c001);
        float x11 = c011 + u * (c111 - c011);
        float y0 = x00 + v * (x10 - x00);
        float y1 = x01 + v * (x11 - x01);
        return y0 + w * (y1 - y0);
    }

    private float lattice(int channel, int x, int y, int z) {
        long h = Rng.hash3(seed, x + channel * 1013, y - channel * 557, z + channel * 7919);
        return Rng.unit(h) * 2.0f - 1.0f;
    }

    private static float fade(float t) { return t * t * t * (t * (t * 6 - 15) + 10); }
    private static int floor(float v) { return (int) Math.floor(v); }
}
