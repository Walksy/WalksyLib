package main.walksy.lib.core.gui.widget;

import org.jetbrains.annotations.Nullable;

public final class PressGate {
    @Nullable
    private Target target;
    @Nullable
    private Runnable action;

    @FunctionalInterface
    public interface Target {
        boolean contains(double x, double y);
    }

    public boolean arm(final Target target, final Runnable action) {
        this.target = target;
        this.action = action;
        return true;
    }

    public boolean isArmed() {
        return this.action != null;
    }

    public void cancel() {
        this.target = null;
        this.action = null;
    }

    public boolean release(final double x, final double y) {
        final Runnable armed = this.action;
        final Target over = this.target;
        this.cancel();
        if (armed == null) {
            return false;
        }
        if (over != null && over.contains(x, y)) {
            armed.run();
        }
        return true;
    }
}
