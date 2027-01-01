package dev.aetheris.math;

/** Resolution-independent HUD anchor math (Section 114) — pure, unit-testable. */
public final class AnchorMath {
    public enum Horizontal { LEFT, CENTER, RIGHT }
    public enum Vertical { TOP, CENTER, BOTTOM }

    private AnchorMath() {}

    /** Returns top-left (x, y) of a widget with given size and anchor inside a viewport. */
    public static int[] resolve(int viewportW, int viewportH, int widgetW, int widgetH,
                                Horizontal h, Vertical v, int offsetX, int offsetY) {
        int x = switch (h) {
            case LEFT -> offsetX;
            case CENTER -> (viewportW - widgetW) / 2 + offsetX;
            case RIGHT -> viewportW - widgetW - offsetX;
        };
        int y = switch (v) {
            case TOP -> offsetY;
            case CENTER -> (viewportH - widgetH) / 2 + offsetY;
            case BOTTOM -> viewportH - widgetH - offsetY;
        };
        return new int[]{x, y};
    }

    /** Snap a coordinate to the nearest grid step (edit mode). */
    public static int snap(int value, int step) {
        if (step <= 1) return value;
        return Math.round((float) value / step) * step;
    }

    /** Clamp widget inside viewport with margin. */
    public static int[] clampToViewport(int x, int y, int w, int h, int vw, int vh, int margin) {
        return new int[]{
            Math.max(margin, Math.min(x, vw - w - margin)),
            Math.max(margin, Math.min(y, vh - h - margin))
        };
    }
}
