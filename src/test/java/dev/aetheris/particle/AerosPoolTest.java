package dev.aetheris.particle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AerosPoolTest {
    @Test
    void hardCapacityNeverExceededAndDeterministic() {
        AerosPool a = new AerosPool(32, 7L);
        AerosPool b = new AerosPool(32, 7L);
        for (int i = 0; i < 100; i++) {
            a.spawn(i * 0.1f, 1f, 0f, 10f, 0.1f, AerosPool.KIND_MOTE);
            b.spawn(i * 0.1f, 1f, 0f, 10f, 0.1f, AerosPool.KIND_MOTE);
        }
        assertEquals(32, a.alive());
        assertEquals(a.x(0), b.x(0));
        a.tick(0.05f, 1f, 0f, 0.5f, -10f);
        b.tick(0.05f, 1f, 0f, 0.5f, -10f);
        assertEquals(a.x(0), b.x(0));
    }

    @Test
    void particlesExpireAndRainConvertsToSteam() {
        AerosPool pool = new AerosPool(16, 3L);
        pool.spawn(0f, 0.1f, 0f, 2f, 0.1f, AerosPool.KIND_MOTE);
        assertEquals(AerosPool.KIND_MOTE, pool.kind(0));
        pool.tick(0.05f, 1f, 0f, 0.2f, 0.2f); // ground at y=0.2: spawned mote (y=0.1) settles onto it -> steam
        assertEquals(AerosPool.KIND_STEAM, pool.kind(0));
        pool.clear();
        assertEquals(0, pool.alive());
        for (int i = 0; i < 100; i++) pool.tick(0.05f, 0f, 0f, 0f, 0f);
        assertEquals(0, pool.alive());
    }

    @Test
    void emissionProfileSelection() {
        assertEquals(EmissionProfile.STORM_EMBERS, EmissionProfile.select("plains", 0.9f, false));
        assertEquals(EmissionProfile.CHERRY_PETALS, EmissionProfile.select("cherry_grove", 0.1f, false));
        assertEquals(EmissionProfile.CAVE_DUST, EmissionProfile.select("deep_dark", 0.0f, true));
    }
}
