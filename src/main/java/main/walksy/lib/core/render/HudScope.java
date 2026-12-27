package main.walksy.lib.core.render;

public final class HudScope {
    private static int depth;

    private HudScope() {
    }

    static void enter() {
        depth++;
    }

    static boolean exit() {
        depth = Math.max(0, depth - 1);
        return depth == 0;
    }

    public static boolean active() {
        return depth > 0;
    }
}
