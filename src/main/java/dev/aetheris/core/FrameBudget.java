package dev.aetheris.core;

import java.util.Arrays;

/**
 * Preallocated ring buffer of frame times in nanoseconds. The hot path ({@link #record})
 * performs zero allocations; sorting happens only when statistics are queried.
 * Feeds the adaptive quality ladder and the {@code /aetheris bench} command.
 */
public final class FrameBudget {
    private final long[] samples;
    private int index;
    private int count;
    private double emaMillis = 16.67;
    private long peakNanos;

    public FrameBudget(int capacity) {
        if (capacity < 16) throw new IllegalArgumentException("capacity must be >= 16");
        this.samples = new long[capacity];
    }

    public void record(long nanos) {
        if (nanos <= 0) return;
        samples[index] = nanos;
        index = (index + 1) % samples.length;
        if (count < samples.length) count++;
        if (nanos > peakNanos) peakNanos = nanos;
        double ms = nanos / 1_000_000.0;
        emaMillis += 0.1 * (ms - emaMillis); // frame-time EMA
    }

    public void reset() {
        Arrays.fill(samples, 0L);
        index = 0;
        count = 0;
        emaMillis = 16.67;
        peakNanos = 0L;
    }

    public int sampleCount() { return count; }
    public double emaMillis() { return emaMillis; }
    public double peakMillis() { return peakNanos / 1_000_000.0; }

    private long[] sortedCopy() {
        long[] copy = Arrays.copyOf(samples, count);
        Arrays.sort(copy);
        return copy;
    }

    public double percentileMillis(double p) {
        if (count == 0) return 0.0;
        long[] sorted = sortedCopy();
        int i = (int) Math.min(sorted.length - 1, Math.max(0, Math.ceil(p * sorted.length) - 1));
        return sorted[i] / 1_000_000.0;
    }

    public double p50Millis() { return percentileMillis(0.50); }
    public double p95Millis() { return percentileMillis(0.95); }
    public double p99Millis() { return percentileMillis(0.99); }
}
