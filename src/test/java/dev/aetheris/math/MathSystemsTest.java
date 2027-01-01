package dev.aetheris.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MathSystemsTest {
    private static float len3(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    @Test
    void curlNoiseIsDeterministicAndNearDivergenceFree() {
        CurlNoise noise = new CurlNoise(1234L);
        float[] a = new float[3];
        float[] b = new float[3];
        noise.curl(1.3f, 2.7f, -4.2f, a);
        noise.curl(1.3f, 2.7f, -4.2f, b);
        assertArrayEquals(a, b);
        assertTrue(Float.isFinite(a[0]) && Float.isFinite(a[1]) && Float.isFinite(a[2]));

        // Numerical divergence of curl(P) should be ~0.
        float h = 0.01f;
        float[] tmp = new float[3];
        noise.curl(1.3f + h, 2.7f, -4.2f, tmp); float dx = tmp[0];
        noise.curl(1.3f - h, 2.7f, -4.2f, tmp); float mx = tmp[0];
        noise.curl(1.3f, 2.7f + h, -4.2f, tmp); float dy = tmp[1];
        noise.curl(1.3f, 2.7f - h, -4.2f, tmp); float my = tmp[1];
        noise.curl(1.3f, 2.7f, -4.2f + h, tmp); float dz = tmp[2];
        noise.curl(1.3f, 2.7f, -4.2f - h, tmp); float mz = tmp[2];
        float divergence = (dx - mx + dy - my + dz - mz) / (2 * h);
        assertTrue(Math.abs(divergence) < 0.15f, "curl divergence too large: " + divergence);
    }

    @Test
    void springDamperIsStableAndConverges() {
        SpringDamper spring = new SpringDamper(0f, 180f, 22f);
        for (int i = 0; i < 600; i++) {
            float v = spring.step(1f, 1f / 60f);
            assertTrue(Float.isFinite(v));
        }
        assertEquals(1f, spring.value(), 0.01f);
        spring.reset(-3f);
        assertEquals(-3f, spring.value());
        assertEquals(0f, spring.velocity());
    }

    @Test
    void verletClothKeepsTopPinnedAndConstraintsSatisfied() {
        VerletCloth cloth = new VerletCloth(4, 5, 0.25f, 0.3f);
        float topX0 = cloth.x(0), topY0 = cloth.y(0);
        for (int i = 0; i < 120; i++) cloth.step(1f / 60f, 1.5f, 0f, 0.2f, 0.98f, 4);
        assertEquals(topX0, cloth.x(0), 1e-6f);
        assertEquals(topY0, cloth.y(0), 1e-6f);
        assertEquals(20, cloth.size());
        // Vertical structural edge length stays close to restY.
        float dist = (float) Math.hypot(cloth.x(4) - cloth.x(0), cloth.y(4) - cloth.y(0));
        assertEquals(0.3f, dist, 0.03f);
    }

    @Test
    void twoBoneIkRespectsBoneLengthsAndReachClamp() {
        float[] root = {0f, 0f, 0f};
        float[] target = {3f, -1f, 0f};
        float[] pole = {0f, 0f, 1f};
        float[] out = new float[6];
        TwoBoneIk.solve(root, target, 2f, 2f, pole, out);
        assertEquals(2f, len3(out[0] - root[0], out[1] - root[1], out[2] - root[2]), 0.01f);
        assertEquals(2f, len3(out[3] - out[0], out[4] - out[1], out[5] - out[2]), 0.01f);

        // Unreachable target clamps exactly to maxReach.
        TwoBoneIk.solve(root, new float[]{99f, 0f, 0f}, 2f, 2f, pole, out);
        assertEquals(4f, out[3], 0.01f);
    }

    @Test
    void anchorMathAndContrastChecker() {
        int[] pos = AnchorMath.resolve(1920, 1080, 200, 50,
                AnchorMath.Horizontal.RIGHT, AnchorMath.Vertical.BOTTOM, 10, 20);
        assertArrayEquals(new int[]{1710, 1010}, pos);
        assertEquals(16, AnchorMath.snap(13, 8));
        assertArrayEquals(new int[]{5, 5}, AnchorMath.clampToViewport(-50, -50, 100, 100, 800, 600, 5));

        assertEquals(21f, ContrastChecker.contrastRatio(0xFFFFFFFF, 0xFF000000), 0.01f);
        assertTrue(ContrastChecker.passesAA(0xFF000000, 0xFFFFFFFF));
        assertFalse(ContrastChecker.passesAA(0xFF777777, 0xFFFFFFFF));
    }
}
