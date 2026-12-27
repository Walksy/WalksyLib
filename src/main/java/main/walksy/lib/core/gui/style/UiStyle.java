package main.walksy.lib.core.gui.style;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.gui.old.OldSurface;
import main.walksy.lib.core.utils.EnumLabel;

public enum UiStyle implements EnumLabel {
    MODERN("Liquid Glass", "Rounded, see-through glass with smooth text"),
    MINECRAFT("Pixelated Glass", "Square, see-through panels with Minecraft's font"),
    OLD("Classic Minecraft", "Flat boxes and buttons, like Minecraft's own menus");

    private final String label;
    private final String description;

    UiStyle(final String label, final String description) {
        this.label = label;
        this.description = description;
    }

    @Override
    public String label() {
        return this.label;
    }

    public String description() {
        return this.description;
    }

    public static UiStyle current() {
        if (OldSurface.drawingHud()) {
            return MODERN;
        }
        final WalksyLib lib = WalksyLib.getInstance();
        if (lib == null || lib.getAppearancePage() == null) {
            return OLD;
        }
        return lib.getAppearancePage().style();
    }

    public static boolean minecraft() {
        return current().pixelated();
    }

    public static boolean old() {
        return current() == OLD;
    }

    public boolean pixelated() {
        return this != MODERN;
    }
}
