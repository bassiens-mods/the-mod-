package dev.aetheris.particle;

import dev.aetheris.core.Rng;
import dev.aetheris.math.CurlNoise;

/**
 * Structure-of-arrays AEROS particle pool (Section 5 / Section 25.2 CPU fallback).
 * Hard capacity: overflow overwrites the oldest particle, never allocates on the hot path.
 */
public final class AerosPool {
    public static final int KIND_MOTE = 0;
    public static final int KIND_PETAL = 1;
    public static final int KIND_STEAM = 2;
    public static final int KIND_EMBER = 3;

    private final int capacity;
    private final float[] x, y, z;
    private final float[] vx, vy, vz;
    private final float[] life, maxLife, size;
    private final byte[] kind;
    private final CurlNoise noise;
    private final long seed;
    private final float[] scratch = new float[3];
    private int cursor;
    private int alive;
    private long spawnCounter;

    public AerosPool(int capacity, long seed) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
        this.x = new float[capacity];
        this.y = new float[capacity];
        this.z = new float[capacity];
        this.vx = new float[capacity];
        this.vy = new float[capacity];
        this.vz = new float[capacity];
        this.life = new float[capacity];
        this.maxLife = new float[capacity];
        this.size = new float[capacity];
        this.kind = new byte[capacity];
        this.noise = new CurlNoise(seed);
        this.seed = seed;
    }

    public int capacity() { return capacity; }
    public int alive() { return alive; }
    public float x(int i) { return x[i]; }
    public float y(int i) { return y[i]; }
    public float z(int i) { return z[i]; }
    public byte kind(int i) { return kind[i]; }

    /** Spawn one particle; deterministic from spawn index and position. */
    public void spawn(float px, float py, float pz, float lifespan, float particleSize, int kindId) {
        int i = cursor;
        cursor = (cursor + 1) % capacity;
        if (life[i] <= 0f) alive++;
        long h = Rng.mix(spawnCounter++ * 0x9E3779B97F4A7C15L ^ Rng.hash3(seed, (int) px, (int) py, (int) pz));
        x[i] = px; y[i] = py; z[i] = pz;
        vx[i] = (Rng.unit(h) - 0.5f) * 0.6f;
        vy[i] = Rng.unit(Rng.mix(h)) * 0.5f;
        vz[i] = (Rng.unit(Rng.mix(h + 1)) - 0.5f) * 0.6f;
        life[i] = maxLife[i] = Math.max(0.05f, lifespan);
        size[i] = Math.max(0.01f, particleSize);
        kind[i] = (byte) kindId;
    }

    /**
     * Advance simulation by dt seconds. Zero allocations.
     * Rain motes that touch ground convert to steam (Section 5.1 rain->steam).
     */
    public void tick(float dt, float windX, float windZ, float turbulence, float groundY) {
        if (dt <= 0f || !Float.isFinite(dt)) return;
        float step = Math.min(dt, 0.1f);
        for (int i = 0; i < capacity; i++) {
            if (life[i] <= 0f) continue;
            life[i] -= step;
            if (life[i] <= 0f) { alive--; continue; }

            noise.curl(x[i] * 0.05f, y[i] * 0.05f, z[i] * 0.05f, scratch);
            float k = kind[i];
            float buoyancy = k == KIND_STEAM ? 0.9f : (k == KIND_EMBER ? 0.45f : (k == KIND_PETAL ? -0.35f : -0.12f));
            float drag = k == KIND_PETAL ? 0.92f : 0.98f;
            float turb = turbulence * (k == KIND_STEAM ? 0.4f : 1.0f);

            vx[i] = vx[i] * drag + (windX - vx[i]) * (1f - drag) + scratch[0] * turb * step;
            vy[i] = vy[i] * drag + (buoyancy + scratch[1] * turb) * step;
            vz[i] = vz[i] * drag + (windZ - vz[i]) * (1f - drag) + scratch[2] * turb * step;

            x[i] += vx[i] * step;
            y[i] += vy[i] * step;
            z[i] += vz[i] * step;

            if (k == KIND_MOTE && y[i] <= groundY) {
                kind[i] = KIND_STEAM;
                vy[i] = 0.8f;
                life[i] = Math.min(life[i], 1.2f);
            }
        }
    }

    public void clear() {
        java.util.Arrays.fill(life, 0f);
        alive = 0;
        cursor = 0;
        spawnCounter = 0;
    }
}
