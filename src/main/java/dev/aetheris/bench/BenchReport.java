package dev.aetheris.bench;

import java.util.Locale;

/** Single-line benchmark summary logged by /aetheris bench. */
public record BenchReport(String scene, int frames, double p50Ms, double p95Ms,
                          double p99Ms, double peakMs, double emaMs, int particles, String preset) {
    public String format() {
        return String.format(Locale.ROOT,
                "[Aetheris bench] scene=%s frames=%d preset=%s p50=%.2fms p95=%.2fms p99=%.2fms peak=%.2fms ema=%.2fms particles=%d",
                scene, frames, preset, p50Ms, p95Ms, p99Ms, peakMs, emaMs, particles);
    }
}
