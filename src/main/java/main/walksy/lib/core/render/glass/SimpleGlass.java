package main.walksy.lib.core.render.glass;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.utils.EnumLabel;
import org.lwjgl.opengl.GL;

import java.util.Locale;

public final class SimpleGlass {
    private static volatile Mode mode = Mode.AUTO;
    private static GlassLevel startingLevel;
    private static Boolean openGl;

    public enum Mode implements EnumLabel {
        AUTO("Auto"),
        ON("On"),
        OFF("Off");

        private final String label;
        private final String openGlKey;
        private final String otherKey;

        Mode(final String label) {
            this.label = label;
            this.openGlKey = "opengl." + this.name().toLowerCase(Locale.ROOT);
            this.otherKey = "vulkan." + this.name().toLowerCase(Locale.ROOT);
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    private SimpleGlass() {
    }

    public static void mode(final Mode value) {
        mode = value == null ? Mode.AUTO : value;
    }

    public static GlassLevel level() {
        return GlassLevel.of(steps());
    }

    public static boolean active() {
        return level() != GlassLevel.FULL;
    }

    public static boolean flat() {
        return level() == GlassLevel.FLAT;
    }

    public static boolean canWarmUp() {
        return steps() < GlassLevel.EXHAUSTED;
    }

    public static void starting() {
        GlassGuard.arm(key(), steps());
    }

    public static void frame() {
        GlassGuard.frame();
    }

    static boolean stepDown(final Object reason) {
        final GlassLevel level = level();
        if (level == GlassLevel.FLAT) {
            return false;
        }
        GlassGuard.failed(key(), level.ordinal());
        WalksyLib.getLogger().warn(level + " glass does not work on this graphics driver, using " + level() + " glass: " + reason);
        return true;
    }

    private static int steps() {
        final int wanted = switch (mode) {
            case ON -> GlassLevel.SIMPLE.ordinal();
            case OFF -> GlassLevel.FULL.ordinal();
            case AUTO -> startingLevel().ordinal();
        };
        return Math.max(wanted, GlassGuard.steps(key()));
    }

    private static String key() {
        return openGl() ? mode.openGlKey : mode.otherKey;
    }

    private static GlassLevel startingLevel() {
        if (startingLevel == null) {
            final String gpu = WLRenderSystem.deviceName();
            startingLevel = GlassSupport.startingLevel(gpu, System.getProperty("os.name", ""), openGl());
            WalksyLib.getLogger().info("Glass level " + startingLevel + " for " + (gpu.isBlank() ? "an unnamed graphics card" : gpu));
        }
        return startingLevel;
    }

    private static boolean openGl() {
        if (openGl == null) {
            openGl = hasOpenGl();
        }
        return openGl;
    }

    private static boolean hasOpenGl() {
        try {
            GL.getCapabilities();
            return true;
        } catch (final IllegalStateException noOpenGl) {
            return false;
        }
    }
}
