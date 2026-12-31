package main.walksy.lib.core.render.glass;

public enum GlassLevel {
    FULL,
    SIMPLE,
    FLAT;

    private static final GlassLevel[] LEVELS = values();
    static final int EXHAUSTED = LEVELS.length;

    static GlassLevel of(final int steps) {
        return LEVELS[Math.min(Math.max(steps, 0), EXHAUSTED - 1)];
    }
}
