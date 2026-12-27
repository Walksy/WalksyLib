package main.walksy.lib.core.gui.old;

import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.MinecraftSurface;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.HudScope;
import main.walksy.lib.core.render.glass.api.GlassStyle;

import java.util.function.Supplier;

public final class OldSurface {
    public static final int BACKDROP_LAYER = 0;
    private static final float SOLID_TINT = 1.25f;
    private static final float OPAQUE_TINT = 0.9f;
    private static final float COLORED_TINT = 0.45f;
    private static final float COLORED_SPREAD = 0.25f;
    private static final float BRIGHT_LUMINANCE = 0.6f;
    private static boolean hudPreview;

    private OldSurface() {
    }

    public static void hudPreview(final Runnable body) {
        final boolean outer = hudPreview;
        hudPreview = true;
        try {
            body.run();
        } finally {
            hudPreview = outer;
        }
    }

    public static <T> T asHud(final Supplier<T> body) {
        final boolean outer = hudPreview;
        hudPreview = true;
        try {
            return body.get();
        } finally {
            hudPreview = outer;
        }
    }

    public static boolean active() {
        return UiStyle.old() && !drawingHud();
    }

    public static boolean drawingHud() {
        return hudPreview || HudScope.active();
    }

    public static boolean applies(final GlassStyle style) {
        return active() && !style.isAppearanceExempt() && !style.hasBlurFalloff();
    }

    public static GlassStyle of(final GlassStyle authored, final GlassStyle restyled, final boolean highlighted) {
        final GlassStyle surface = MinecraftSurface.of(restyled, false).toneRange(0f, 0f).chroma(1f);
        final boolean recolored = restyled.getTintColor() != authored.getTintColor();
        if (restyled == authored && authored.getLayer() != BACKDROP_LAYER) {
            surface.blurRadius(0);
        }
        if (!recolored && !keepsTint(authored)) {
            final boolean panel = PopoverHost.isPanelLayer(authored.getLayer());
            final int fill = panel ? OldStyle.solidFill() : OldStyle.fill();
            final float strength = authored.getTintAlpha() > 0f ? restyled.getTintAlpha() / authored.getTintAlpha() : 1f;
            surface.tint(fill & 0xFFFFFF, Math.min(SOLID_TINT, (panel ? SOLID_TINT : Theme.tintAlpha((fill >>> 24) / 255f)) * strength));
        }
        final int line = OldStyle.innerLine(highlighted);
        final int outer = OldStyle.outerLine();
        return surface.outline(OldStyle.pixelDevice(), outer & 0xFFFFFF, (outer >>> 24) / 255f)
            .pixelFrame(OldStyle.pixelDevice(), (line >>> 24) / 255f);
    }

    private static boolean keepsTint(final GlassStyle style) {
        final int rgb = style.getTintColor();
        final int r = (rgb >> 16) & 0xFF;
        final int g = (rgb >> 8) & 0xFF;
        final int b = rgb & 0xFF;
        final float spread = (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) / 255f;
        if (spread > COLORED_SPREAD) {
            return style.getTintAlpha() >= COLORED_TINT;
        }
        final float luminance = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f;
        return luminance > BRIGHT_LUMINANCE && style.getTintAlpha() >= OPAQUE_TINT;
    }
}
