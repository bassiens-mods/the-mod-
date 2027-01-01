package dev.aetheris.client;

import dev.aetheris.core.FrameBudget;

/** Static bridge between the isolated GameRenderer mixin and the quality manager. */
public final class FrameClock {
    public static final FrameBudget BUDGET = new FrameBudget(240);
    private static long startNanos;

    private FrameClock() {}

    public static void begin() { startNanos = System.nanoTime(); }

    public static void end() {
        long now = System.nanoTime();
        if (startNanos != 0L) BUDGET.record(now - startNanos);
        startNanos = 0L;
    }
}
