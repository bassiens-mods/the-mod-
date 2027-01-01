package dev.aetheris.weather;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StormFieldTest {
    @Test
    void sameSeedSameCells() {
        var a = new StormField(42L).cellsNear(100, -250, 123_456L);
        var b = new StormField(42L).cellsNear(100, -250, 123_456L);
        assertEquals(a, b);
    }

    @Test
    void differentSeedsDiffer() {
        var a = new StormField(1L).cellsNear(0, 0, 50_000L);
        var b = new StormField(2L).cellsNear(0, 0, 50_000L);
        assertNotEquals(a, b);
    }

    @Test
    void intensityStaysInRangeAndVanishesAtEpochEdges() {
        StormField field = new StormField(7L);
        long epoch = 3L;
        assertEquals(0.0, epoch * StormField.EPOCH_TICKS, 1e-6);
        for (var c : field.cellsNear(0, 0, epoch * StormField.EPOCH_TICKS + 6_000L)) {
            assertTrue(c.intensity() >= 0f && c.intensity() <= 1f);
        }
        for (var c : field.cellsNear(0, 0, epoch * StormField.EPOCH_TICKS)) {
            assertEquals(0f, c.intensity(), 1e-6f, "cells must form smoothly at epoch start");
        }
        for (var c : field.cellsNear(0, 0, (epoch + 1) * StormField.EPOCH_TICKS - 1L)) {
            assertTrue(c.intensity() < 0.001f, "cells must dissipate before epoch end");
        }
    }

    @Test
    void velocityVectorIsFiniteAndStormAcceleratesWind() {
        WindField wind = new WindField(99L);
        float[] calm = wind.sample(10, 10, 1000L, java.util.List.of());
        float[] storm = wind.sample(10, 10, 1000L,
                java.util.List.of(new StormField.Cell(1L, 10, 10, 300f, 1f)));
        assertTrue(Float.isFinite(calm[0]) && Float.isFinite(calm[1]));
        assertTrue(Math.hypot(storm[0], storm[1]) > Math.hypot(calm[0], calm[1]));
        assertEquals(1f, storm[2], 1e-5f);
    }

    @Test
    void samplingFalloffAndRegimes() {
        var cell = new StormField.Cell(1L, 0, 0, 100f, 0.8f);
        assertEquals(0.8f, WeatherSampler.intensityAt(java.util.List.of(cell), 0, 0), 1e-5f);
        assertEquals(0f, WeatherSampler.intensityAt(java.util.List.of(cell), 100, 0), 1e-5f);
        assertEquals(WeatherSampler.Regime.STORM, WeatherSampler.regime(0.9f));
        assertEquals(WeatherSampler.Regime.CLEAR, WeatherSampler.regime(0.0f));
    }
}
