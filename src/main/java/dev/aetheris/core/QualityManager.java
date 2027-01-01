package dev.aetheris.core;

/**
 * GPU-aware initial preset selection plus a runtime frame-time EMA degradation ladder (Section 4 /
 * Phase 1). Never allocates in {@link #update}; degrades at most once per cooling window.
 */
public final class QualityManager {
    private static final long COOLDOWN_NANOS = 5_000_000_000L; // 5s between steps
    private static final double DEGRADE_EMA_MS = 26.0;
    private static final double UPGRADE_EMA_MS = 13.0;

    private final FrameBudget budget;
    private boolean autoQuality;
    private Preset preset;
    private long lastChangeNanos = Long.MIN_VALUE;

    public QualityManager(FrameBudget budget, Preset initial, boolean autoQuality) {
        this.budget = budget;
        this.preset = initial;
        this.autoQuality = autoQuality;
    }

    /** Coarse GPU-string autodetect; unknown GPUs land on BALANCED, never on CINEMATIC. */
    public static Preset detectPreset(String gpuName) {
        if (gpuName == null || gpuName.isBlank()) return Preset.BALANCED;
        String g = gpuName.toLowerCase(java.util.Locale.ROOT);
        if (g.contains("llvmpipe") || g.contains("softpipe") || g.contains("swiftshader") || g.contains("software")) {
            return Preset.POTATO;
        }
        if (g.contains("intel") && (g.contains("uhd") || g.contains("hd graphics") || g.contains("iris xe"))) {
            return Preset.LOW;
        }
        if (g.contains("rtx") || g.contains("radeon rx 7") || g.contains("radeon rx 9") || g.contains("apple m")) {
            return Preset.HIGH;
        }
        return Preset.BALANCED;
    }

    public Preset preset() { return preset; }
    public boolean autoQuality() { return autoQuality; }
    public void setPreset(Preset p) {
        this.preset = p;
        this.lastChangeNanos = System.nanoTime();
    }
    public void setAutoQuality(boolean auto) { this.autoQuality = auto; }

    /** Called once per rendered frame. Returns true if the preset changed. */
    public boolean update(long nowNanos) {
        if (!autoQuality || budget.sampleCount() < 120) return false;
        if (nowNanos - lastChangeNanos < COOLDOWN_NANOS) return false;
        double ema = budget.emaMillis();
        if (ema > DEGRADE_EMA_MS && preset.rank() > 0) {
            preset = preset.degrade();
            lastChangeNanos = nowNanos;
            return true;
        }
        if (ema < UPGRADE_EMA_MS && preset.rank() < Preset.CINEMATIC.rank()) {
            preset = preset.upgrade();
            lastChangeNanos = nowNanos;
            return true;
        }
        return false;
    }
}
