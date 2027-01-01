package dev.aetheris.math;

/**
 * Second-order spring-damper (Section 27.1) for procedural lean, accessories, camera and armor
 * plates. Semi-implicit Euler with a clamped sub-step for unconditional stability.
 */
public final class SpringDamper {
    private float value;
    private float velocity;
    private float stiffness;
    private float damping;

    public SpringDamper(float initial, float stiffness, float damping) {
        this.value = initial;
        this.stiffness = stiffness;
        this.damping = damping;
    }

    public float value() { return value; }
    public float velocity() { return velocity; }
    public void setStiffness(float k) { this.stiffness = Math.max(0f, k); }
    public void setDamping(float c) { this.damping = Math.max(0f, c); }

    /** Advance by dt seconds toward target, using sub-steps <= 1/120 s. */
    public float step(float target, float dt) {
        if (dt <= 0f || !Float.isFinite(dt)) return value;
        float clamped = Math.min(dt, 0.25f);
        int steps = Math.max(1, (int) Math.ceil(clamped * 120f));
        float h = clamped / steps;
        for (int i = 0; i < steps; i++) {
            float accel = stiffness * (target - value) - damping * velocity;
            velocity += accel * h;
            value += velocity * h;
        }
        return value;
    }

    public void reset(float v) {
        this.value = v;
        this.velocity = 0f;
    }
}
