package dev.aetheris.particle;

/** Biome x time x weather emission profile (Section 5.2). Presentational only. */
public enum EmissionProfile {
    CLEAR_DAY(0.20f, 0.35f),
    DUSK_FIREFLIES(0.45f, 0.80f),
    CHERRY_PETALS(0.75f, 0.55f),
    FOREST_MIST(0.35f, 0.25f),
    RAIN_SPLASH(0.90f, 0.40f),
    STORM_EMBERS(1.00f, 0.95f),
    CAVE_DUST(0.18f, 0.15f);

    private final float rate;
    private final float turbulence;

    EmissionProfile(float rate, float turbulence) {
        this.rate = rate;
        this.turbulence = turbulence;
    }

    public float rate() { return rate; }
    public float turbulence() { return turbulence; }

    /** Select a profile from a deterministic biome tag and visual weather intensity. */
    public static EmissionProfile select(String biomeId, float stormIntensity, boolean night) {
        String b = biomeId == null ? "" : biomeId.toLowerCase(java.util.Locale.ROOT);
        if (stormIntensity > 0.65f) return STORM_EMBERS;
        if (stormIntensity > 0.35f) return RAIN_SPLASH;
        if (b.contains("cherry")) return CHERRY_PETALS;
        if (b.contains("cave") || b.contains("deep_dark")) return CAVE_DUST;
        if (night) return DUSK_FIREFLIES;
        if (b.contains("forest") || b.contains("taiga")) return FOREST_MIST;
        return CLEAR_DAY;
    }
}
