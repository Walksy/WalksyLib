package main.walksy.lib.core.render.font.msdf;

import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.perf.UiProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public final class MinecraftFont {
    private static final String ELLIPSIS = "...";

    private MinecraftFont() {
    }

    public static boolean available() {
        return PixelFont.atlas() != null;
    }

    public static float width(final String text, final float size) {
        final BitmapFontAtlas atlas = PixelFont.atlas();
        return atlas == null ? 0f : PixelFont.width(atlas, text, size);
    }

    public static float height(final float size) {
        return PixelFont.height(size);
    }

    public static float ascent(final float size) {
        return PixelFont.ascent(size);
    }

    public static float unit(final float size) {
        return PixelFont.unit(size);
    }

    public static String truncate(final String text, final float size, final float maxWidth) {
        if (text == null) {
            return "";
        }
        if (width(text, size) <= maxWidth) {
            return text;
        }
        final float room = maxWidth - width(ELLIPSIS, size);
        if (room <= 0f) {
            return ELLIPSIS;
        }
        int end = text.length();
        while (end > 0 && width(text.substring(0, end), size) > room) {
            end--;
        }
        return text.substring(0, end).stripTrailing() + ELLIPSIS;
    }

    public static boolean draw(final WLGraphics2D graphics, final String raw, final float x, final float y, final float size, final int color, final boolean shadow) {
        final BitmapFontAtlas atlas = PixelFont.atlas();
        if (atlas == null) {
            return false;
        }
        if (WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.TEXT)) {
            return true;
        }
        final String text = PixelFont.normalize(raw);
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final WLRect scissor = graphics.scissor();
        final float layoutScale = PixelFont.layoutScale(size);
        if (shadow) {
            final boolean opaque = (color >>> 24) == 0xFF;
            final float offset = opaque ? PixelFont.unit(size) : 0f;
            final BitmapFontAtlas shadowAtlas = opaque ? atlas : PixelFont.shadowAtlas();
            BitmapTextRenderQueue.enqueueShadowed(graphics, atlas, shadowAtlas, layoutScale, text, pose, x, y, color, offset, offset, PixelFont.shadowColor(color), scissor);
            return true;
        }
        BitmapTextRenderQueue.enqueue(graphics, atlas, layoutScale, text, pose, x, y, color, scissor);
        return true;
    }
}
