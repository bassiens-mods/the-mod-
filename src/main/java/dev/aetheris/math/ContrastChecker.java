package dev.aetheris.math;

/** WCAG 2.1 contrast checker for theme validation (Section 113), pure Java. */
public final class ContrastChecker {
    private ContrastChecker() {}

    public static float relativeLuminance(int argb) {
        float r = srgb(((argb >> 16) & 0xFF) / 255f);
        float g = srgb(((argb >> 8) & 0xFF) / 255f);
        float b = srgb((argb & 0xFF) / 255f);
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    private static float srgb(float c) {
        return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static float contrastRatio(int argbA, int argbB) {
        float l1 = relativeLuminance(argbA);
        float l2 = relativeLuminance(argbB);
        float bright = Math.max(l1, l2);
        float dark = Math.min(l1, l2);
        return (bright + 0.05f) / (dark + 0.05f);
    }

    public static boolean passesAA(int text, int background) {
        return contrastRatio(text, background) >= 4.5f;
    }
}
