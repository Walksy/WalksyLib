package main.walksy.lib.core.render.font;

import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.font.msdf.MsdfFont;
import net.minecraft.resources.Identifier;

public final class Fonts {
    public static final float PIXEL_SIZE_PER_PIXEL = 12f;
    public static MsdfFont REGULAR;
    public static MsdfFont MEDIUM;
    public static MsdfFont BOLD;
    @Deprecated
    public static MsdfFont SFPRO_DISPLAY;
    @Deprecated
    public static MsdfFont SFPRO_DISPLAY_MEDIUM;
    @Deprecated
    public static MsdfFont SFPRO_DISPLAY_BOLD;

    private Fonts() {
    }

    public static void load() {
        REGULAR = load(REGULAR, "inter_display");
        MEDIUM = load(MEDIUM, "inter_display_medium");
        BOLD = load(BOLD, "inter_display_bold");
        SFPRO_DISPLAY = REGULAR;
        SFPRO_DISPLAY_MEDIUM = MEDIUM;
        SFPRO_DISPLAY_BOLD = BOLD;
    }

    public static void prepareMenuText(final UiStyle style, final boolean animated) {
        if (REGULAR == null || style.pixelated()) {
            return;
        }
        final float uiScale = WLScreen.uiScaleFactor();
        for (final Type type : Type.values()) {
            final float size = type.size() * uiScale;
            REGULAR.prepareInBackground(size);
            MEDIUM.prepareInBackground(size);
            BOLD.prepareInBackground(size);
        }
        if (!animated) {
            return;
        }
        for (final Type type : Type.values()) {
            final float size = type.size() * uiScale;
            REGULAR.prepareOversampledInBackground(size);
            MEDIUM.prepareOversampledInBackground(size);
            BOLD.prepareOversampledInBackground(size);
        }
    }

    public static void finishReadyAtlas() {
        if (REGULAR == null) {
            return;
        }
        if (REGULAR.finishOneReady() || MEDIUM.finishOneReady()) {
            return;
        }
        BOLD.finishOneReady();
    }

    private static MsdfFont load(final MsdfFont current, final String font) {
        return MsdfFont.builder().ttf(Identifier.fromNamespaceAndPath(WalksyLibConstants.NAMESPACE, "fonts/" + font + ".ttf")).replacing(current).build();
    }
}
