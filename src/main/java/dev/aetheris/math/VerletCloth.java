package dev.aetheris.math;

/**
 * Fixed-size Verlet cape/cloak solver (Section 27.2). Preallocated arrays: zero allocations per
 * tick. Grid is pinned along the top row and relaxed with structural constraints + gravity + wind.
 */
public final class VerletCloth {
    private final int cols;
    private final int rows;
    private final float restX;
    private final float restY;
    private final float[] px;
    private final float[] py;
    private final float[] pz;
    private final float[] ox;
    private final float[] oy;
    private final float[] oz;

    public VerletCloth(int cols, int rows, float restX, float restY) {
        if (cols < 2 || rows < 2) throw new IllegalArgumentException("grid must be at least 2x2");
        this.cols = cols;
        this.rows = rows;
        this.restX = restX;
        this.restY = restY;
        int n = cols * rows;
        this.px = new float[n];
        this.py = new float[n];
        this.pz = new float[n];
        this.ox = new float[n];
        this.oy = new float[n];
        this.oz = new float[n];
        reset(0f, 0f, 0f);
    }

    public int size() { return px.length; }
    public float x(int i) { return px[i]; }
    public float y(int i) { return py[i]; }
    public float z(int i) { return pz[i]; }

    public void reset(float originX, float originY, float originZ) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int i = r * cols + c;
                px[i] = ox[i] = originX + (c - (cols - 1) * 0.5f) * restX;
                py[i] = oy[i] = originY - r * restY;
                pz[i] = oz[i] = originZ;
            }
        }
    }

    /** Advance one fixed sub-step (recommended 1/60 s). */
    public void step(float dt, float windX, float windY, float windZ, float damping, int iterations) {
        float dt2 = dt * dt;
        for (int r = 1; r < rows; r++) { // top row pinned
            for (int c = 0; c < cols; c++) {
                int i = r * cols + c;
                float vx = (px[i] - ox[i]) * damping;
                float vy = (py[i] - oy[i]) * damping;
                float vz = (pz[i] - oz[i]) * damping;
                ox[i] = px[i]; oy[i] = py[i]; oz[i] = pz[i];
                px[i] += vx + windX * dt2;
                py[i] += vy + (-9.81f + windY) * dt2;
                pz[i] += vz + windZ * dt2;
            }
        }
        for (int it = 0; it < iterations; it++) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (c + 1 < cols) relax(r * cols + c, r * cols + c + 1, restX);
                    if (r + 1 < rows) relax(r * cols + c, (r + 1) * cols + c, restY);
                }
            }
        }
    }

    private void relax(int a, int b, float rest) {
        float dx = px[b] - px[a];
        float dy = py[b] - py[a];
        float dz = pz[b] - pz[a];
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1e-6f) return;
        float diff = (dist - rest) / dist;
        boolean aPinned = a < cols;
        boolean bPinned = b < cols;
        if (aPinned && bPinned) return;
        float wa = aPinned ? 0f : (bPinned ? 1f : 0.5f);
        float wb = bPinned ? 0f : (aPinned ? 1f : 0.5f);
        px[a] += dx * diff * wa; py[a] += dy * diff * wa; pz[a] += dz * diff * wa;
        px[b] -= dx * diff * wb; py[b] -= dy * diff * wb; pz[b] -= dz * diff * wb;
    }
}
