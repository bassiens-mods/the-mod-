package dev.aetheris.core;

/**
 * Quality presets (POTATO .. CINEMATIC) from Section 4 of the master brief.
 * Each preset declares hard per-subsystem budgets and a degradation rank.
 */
public enum Preset {
    POTATO(0, 0, 2_000, 16, 1.0f),
    LOW(1, 1, 8_000, 32, 1.0f),
    BALANCED(2, 2, 16_000, 64, 0.75f),
    HIGH(3, 3, 32_000, 128, 0.5f),
    CINEMATIC(4, 4, 64_000, 256, 0.25f);

    private final int rank;
    private final int cloudSteps;
    private final int particleCap;
    private final int lightClusters;
    private final float temporalBlend;

    Preset(int rank, int cloudSteps, int particleCap, int lightClusters, float temporalBlend) {
        this.rank = rank;
        this.cloudSteps = cloudSteps;
        this.particleCap = particleCap;
        this.lightClusters = lightClusters;
        this.temporalBlend = temporalBlend;
    }

    public int rank() { return rank; }
    public int cloudSteps() { return cloudSteps; }
    public int particleCap() { return particleCap; }
    public int lightClusters() { return lightClusters; }
    public float temporalBlend() { return temporalBlend; }

    public Preset degrade() {
        return values()[Math.max(0, rank - 1)];
    }

    public Preset upgrade() {
        return values()[Math.min(values().length - 1, rank + 1)];
    }

    public static Preset fromName(String name, Preset fallback) {
        if (name == null) return fallback;
        for (Preset p : values()) {
            if (p.name().equalsIgnoreCase(name.trim())) return p;
        }
        return fallback;
    }
}
