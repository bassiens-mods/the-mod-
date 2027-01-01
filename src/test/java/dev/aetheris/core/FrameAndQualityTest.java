package dev.aetheris.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrameAndQualityTest {
    @Test
    void frameBudgetPercentilesAndEma() {
        FrameBudget budget = new FrameBudget(16);
        for (int i = 1; i <= 16; i++) budget.record(i * 1_000_000L); // 1..16 ms
        assertEquals(8.0, budget.p50Millis(), 1e-6);
        assertEquals(16.0, budget.p95Millis(), 1e-6);
        assertEquals(16.0, budget.peakMillis(), 1e-6);
        assertTrue(budget.emaMillis() > 0 && budget.emaMillis() < 16.0);
        budget.record(-5L);
        assertEquals(16, budget.sampleCount());
        budget.reset();
        assertEquals(0, budget.sampleCount());
        assertEquals(0.0, budget.p95Millis(), 1e-6);
    }

    @Test
    void gpuDetectionFallsBackSafely() {
        assertEquals(Preset.POTATO, QualityManager.detectPreset("llvmpipe (LLVM 15)"));
        assertEquals(Preset.LOW, QualityManager.detectPreset("Intel(R) UHD Graphics 770"));
        assertEquals(Preset.HIGH, QualityManager.detectPreset("NVIDIA GeForce RTX 4080"));
        assertEquals(Preset.BALANCED, QualityManager.detectPreset("Unknown Vendor GPU"));
        assertEquals(Preset.BALANCED, QualityManager.detectPreset(null));
    }

    @Test
    void presetLadderStaysInBounds() {
        assertEquals(Preset.POTATO, Preset.POTATO.degrade());
        assertEquals(Preset.CINEMATIC, Preset.CINEMATIC.upgrade());
        assertEquals(Preset.LOW, Preset.BALANCED.degrade());
        assertEquals(Preset.HIGH, Preset.BALANCED.upgrade());
        assertEquals(Preset.BALANCED, Preset.fromName("balanced", Preset.POTATO));
        assertEquals(Preset.POTATO, Preset.fromName("nonsense", Preset.POTATO));
    }

    @Test
    void configSanitizerEnforcesAccessibilityPrecedence() {
        assertEquals(0f, ConfigSanitizer.cameraBankDegrees(12f, true));
        assertEquals(12f, ConfigSanitizer.cameraBankDegrees(12f, false));
        assertEquals(18f, ConfigSanitizer.cameraBankDegrees(99f, false)); // clamped to 18
        assertEquals(3, ConfigSanitizer.flashCapPerSecond(30, true));
        assertEquals(3, ConfigSanitizer.flashCapPerSecond(30, false));
        assertEquals(8_000, ConfigSanitizer.particleBudget(100_000, Preset.LOW));
        assertEquals("balanced", ConfigSanitizer.sanitizePreset("garbage"));
    }
}
