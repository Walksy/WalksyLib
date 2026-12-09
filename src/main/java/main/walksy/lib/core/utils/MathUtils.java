package main.walksy.lib.core.utils;

import main.walksy.lib.core.gui.style.UiStyle;

public final class MathUtils {
    private MathUtils() {
    }

    public static int clamp(final int value, final int min, final int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(final long value, final long min, final long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(final float value, final float min, final float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(final double value, final double min, final double max) {
        return value < min ? min : Math.min(value, max);
    }

    public static float approach(final float current, final float target, final float speed, final float dt) {
        if (UiStyle.minecraft()) {
            return target;
        }
        if (dt <= 0f || !Float.isFinite(dt)) {
            return current;
        }
        final float k = 1f - (float) Math.exp(-speed * dt);
        return current + (target - current) * k;
    }
}
