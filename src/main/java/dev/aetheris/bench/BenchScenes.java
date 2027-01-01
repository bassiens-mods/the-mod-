package dev.aetheris.bench;

import dev.aetheris.particle.EmissionProfile;

/** Named benchmark scenes from the QA checklist (Section 21). */
public enum BenchScenes {
    STORM_PLAINS("storm_plains", 0.85f, EmissionProfile.STORM_EMBERS),
    CAVES("caves", 0.10f, EmissionProfile.CAVE_DUST),
    CHERRY_GROVE("cherry_grove", 0.15f, EmissionProfile.CHERRY_PETALS),
    DEEP_DARK("deep_dark", 0.05f, EmissionProfile.CAVE_DUST),
    NETHER_BASALT("nether_basalt", 0.60f, EmissionProfile.STORM_EMBERS),
    OCEAN_STORM("ocean_storm", 0.90f, EmissionProfile.RAIN_SPLASH);

    private final String id;
    private final float stormIntensity;
    private final EmissionProfile profile;

    BenchScenes(String id, float stormIntensity, EmissionProfile profile) {
        this.id = id;
        this.stormIntensity = stormIntensity;
        this.profile = profile;
    }

    public String id() { return id; }
    public float stormIntensity() { return stormIntensity; }
    public EmissionProfile profile() { return profile; }

    public static BenchScenes fromId(String id) {
        if (id == null) return STORM_PLAINS;
        for (BenchScenes scene : values()) {
            if (scene.id.equalsIgnoreCase(id.trim())) return scene;
        }
        return STORM_PLAINS;
    }
}
