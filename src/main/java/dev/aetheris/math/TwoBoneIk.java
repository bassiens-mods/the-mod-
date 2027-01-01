package dev.aetheris.math;

/**
 * Analytical two-bone IK (Section 27.3) for foot grounding / ledge visual poses.
 * Pure geometry, no Minecraft entity writes — visual layer only (F-2704 / F-2707).
 */
public final class TwoBoneIk {
    private TwoBoneIk() {}

    /** Result: joint position (3) + end position (3) written to out[0..5]. */
    public static void solve(float[] root, float[] target, float upper, float lower,
                             float[] pole, float[] out) {
        float dx = target[0] - root[0];
        float dy = target[1] - root[1];
        float dz = target[2] - root[2];
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float maxReach = upper + lower - 1e-4f;
        float minReach = Math.abs(upper - lower) + 1e-4f;
        float d = Math.max(minReach, Math.min(maxReach, dist));
        float inv = dist > 1e-6f ? d / dist : 0f;
        float ex = root[0] + dx * inv;
        float ey = root[1] + dy * inv;
        float ez = root[2] + dz * inv;

        float a = (upper * upper - lower * lower + d * d) / (2f * d);
        float h = (float) Math.sqrt(Math.max(0f, upper * upper - a * a));

        // Unit direction root->end (inv already scaled delta to clamped length d for the end point).
        float invDist = dist > 1e-6f ? 1f / dist : 0f;
        float ux = dx * invDist, uy = dy * invDist, uz = dz * invDist;
        float px = pole[0] - root[0], py = pole[1] - root[1], pz = pole[2] - root[2];
        float dot = px * ux + py * uy + pz * uz;
        px -= dot * ux; py -= dot * uy; pz -= dot * uz;
        float plen = (float) Math.sqrt(px * px + py * py + pz * pz);
        if (plen > 1e-6f) { px /= plen; py /= plen; pz /= plen; }
        else { px = 0f; py = 0f; pz = 1f; }

        out[0] = root[0] + ux * a + px * h;
        out[1] = root[1] + uy * a + py * h;
        out[2] = root[2] + uz * a + pz * h;
        out[3] = ex;
        out[4] = ey;
        out[5] = ez;
    }
}
