package main.walksy.lib.core.gui.old;

import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

public final class OldStyle {
    public static final int BLOCKED_LINE = 0xB4DC3C3C;
    private static final Identifier RESET = Identifier.fromNamespaceAndPath(WalksyLibConstants.NAMESPACE, "gui/icon/old/reset.png");
    private static final Identifier ARROW = Identifier.fromNamespaceAndPath(WalksyLibConstants.NAMESPACE, "gui/icon/old/arrow.png");
    private static final int ARROW_CELL = 8;
    private static final int RESET_CELL = 16;
    private static final int THUMB_LIT = 0xFFE4E4E4;
    private static final int THUMB_DIM = 0xFF9B9B9B;
    private static final int THUMB_SHINE = 0x78FFFFFF;
    private static final int THUMB_SHADE = 0x46000000;
    private static final float CAP_HEIGHT_RATIO = 0.59043f;
    private static final float FILL_ALPHA = 0.75f;
    private static final float SLIDER_TRACK_H = 4f;
    private static final float SLIDER_THUMB_W = 6f;
    private static final float SLIDER_THUMB_H = 11f;
    private static final int PICKER_THUMB_CELL = 4;
    private static final float CONTROL_CLEARANCE = 8f;

    private OldStyle() {
    }

    public static int pixelDevice() {
        return Math.max(1, Math.round(WLScreen.uiScaleFactor() * DevicePixels.perLogicalY()));
    }

    public static float pixel() {
        return pixelDevice() / DevicePixels.perLogicalY();
    }

    public static float controlHeight(final float wanted, final float rowHeight) {
        return UiStyle.old() ? Math.min(wanted, rowHeight - CONTROL_CLEARANCE * pixel()) : wanted;
    }

    public static int fill() {
        return Theme.get().isDark() ? 0x64000000 : 0x8CFFFFFF;
    }

    public static int solidFill() {
        return Theme.get().isDark() ? 0xFF0E0E10 : 0xFFECECF0;
    }

    public static int trackFill() {
        return Theme.get().isDark() ? 0x28FFFFFF : 0x28000000;
    }

    public static int outerLine() {
        return Theme.get().isDark() ? 0xBF000000 : 0x78000000;
    }

    public static int innerLine(final boolean highlighted) {
        if (Theme.get().isDark()) {
            return highlighted ? 0xB4FFFFFF : 0x33FFFFFF;
        }
        return highlighted ? 0xF0FFFFFF : 0x96FFFFFF;
    }

    public static int buttonText(final boolean highlighted, final boolean active) {
        if (!active) {
            return Theme.get().tertiaryLabel();
        }
        return highlighted ? Theme.get().label() : ColorUtils.lerpColor(Theme.get().secondaryLabel(), Theme.get().label(), 0.5f);
    }

    public static void panel(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final int fill, final int line, final float alpha) {
        final Matrix3x2f pose = graphics.pose();
        final float p = pixel();
        final float left = DevicePixels.snapX(x0, pose);
        final float top = DevicePixels.snapY(y0, pose);
        final float right = DevicePixels.snapX(x1, pose);
        final float bottom = DevicePixels.snapY(y1, pose);
        if (right - left <= p * 4f || bottom - top <= p * 4f) {
            return;
        }
        graphics.fill(left + p, top + p, right - p, bottom - p, ColorUtils.withAlpha(fill, alpha), null);
        ring(graphics, left, top, right, bottom, p, ColorUtils.withAlpha(outerLine(), alpha));
        ring(graphics, left + p, top + p, right - p, bottom - p, p, ColorUtils.withAlpha(line, alpha));
    }

    public static void track(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final int fill, final float alpha) {
        final Matrix3x2f pose = graphics.pose();
        final float p = pixel();
        final float left = DevicePixels.snapX(x0, pose);
        final float top = DevicePixels.snapY(y0, pose);
        final float right = DevicePixels.snapX(x1, pose);
        final float bottom = DevicePixels.snapY(y1, pose);
        graphics.fill(left, top, right, bottom, ColorUtils.withAlpha(fill, alpha), null);
        ring(graphics, left - p, top - p, right + p, bottom + p, p, ColorUtils.withAlpha(outerLine(), alpha));
    }

    public static void thumb(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final boolean lit, final float alpha) {
        final Matrix3x2f pose = graphics.pose();
        final float p = pixel();
        final float left = DevicePixels.snapX(x0, pose);
        final float top = DevicePixels.snapY(y0, pose);
        final float right = DevicePixels.snapX(x1, pose);
        final float bottom = DevicePixels.snapY(y1, pose);
        graphics.fill(left, top, right, bottom, ColorUtils.withAlpha(lit ? THUMB_LIT : THUMB_DIM, alpha), null);
        graphics.fill(left, top, right, top + p, ColorUtils.withAlpha(THUMB_SHINE, alpha), null);
        graphics.fill(left, top + p, left + p, bottom, ColorUtils.withAlpha(THUMB_SHINE, alpha), null);
        graphics.fill(left + p, bottom - p, right, bottom, ColorUtils.withAlpha(THUMB_SHADE, alpha), null);
        graphics.fill(right - p, top + p, right, bottom - p, ColorUtils.withAlpha(THUMB_SHADE, alpha), null);
        ring(graphics, left - p, top - p, right + p, bottom + p, p, ColorUtils.withAlpha(outerLine(), alpha));
    }

    public static float sliderInset(final float scale) {
        return SLIDER_THUMB_W * scale / 2f;
    }

    public static void slider(final WLGraphics2D graphics, final float x0, final float x1, final float centerY, final float thumbX, final float scale, final boolean lit, final float available, final float alpha) {
        final float halfTrack = SLIDER_TRACK_H * scale / 2f;
        final float halfThumbW = SLIDER_THUMB_W * scale / 2f;
        final float halfThumbH = SLIDER_THUMB_H * scale / 2f;
        track(graphics, x0, centerY - halfTrack, x1, centerY + halfTrack, trackFill(), alpha);
        graphics.fill(x0, centerY - halfTrack, thumbX, centerY + halfTrack, ColorUtils.withAlpha(Theme.alpha(Theme.get().accent(), FILL_ALPHA * available), alpha), null);
        thumb(graphics, thumbX - halfThumbW, centerY - halfThumbH, thumbX + halfThumbW, centerY + halfThumbH, lit, alpha);
    }

    public static void pickerThumb(final WLGraphics2D graphics, final float centerX, final float centerY, final float alpha) {
        final float size = PICKER_THUMB_CELL * pixel();
        final float x = DevicePixels.snapX(centerX - size / 2f, graphics.pose());
        final float y = DevicePixels.snapY(centerY - size / 2f, graphics.pose());
        thumb(graphics, x, y, x + size, y + size, true, alpha);
    }

    public static void swatchFrame(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final float alpha) {
        final Matrix3x2f pose = graphics.pose();
        final int line = Theme.get().isDark() ? 0x66FFFFFF : 0x66000000;
        ring(graphics, DevicePixels.snapX(x0, pose), DevicePixels.snapY(y0, pose), DevicePixels.snapX(x1, pose), DevicePixels.snapY(y1, pose), pixel(), ColorUtils.withAlpha(line, alpha));
    }

    private static void ring(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final float p, final int color) {
        graphics.fill(x0, y0, x1, y0 + p, color, null);
        graphics.fill(x0, y1 - p, x1, y1, color, null);
        graphics.fill(x0, y0 + p, x0 + p, y1 - p, color, null);
        graphics.fill(x1 - p, y0 + p, x1, y1 - p, color, null);
    }

    public static void line(final WLGraphics2D graphics, final float x0, final float x1, final float y, final int color) {
        final Matrix3x2f pose = graphics.pose();
        final float top = DevicePixels.snapY(y, pose);
        graphics.fill(DevicePixels.snapX(x0, pose), top, DevicePixels.snapX(x1, pose), top + pixel(), color, null);
    }

    public static void centeredText(final WLGraphics2D graphics, final String text, final float centerX, final float centerY, final float size, final int color) {
        final float x = Fonts.SFPRO_DISPLAY.pixelated(size) ? Fonts.SFPRO_DISPLAY.leftForPixelCenter(centerX, text, size) : centerX - Fonts.SFPRO_DISPLAY.width(text, size) / 2f;
        Fonts.SFPRO_DISPLAY.extract(graphics, text, x, textTop(centerY, size), size, color);
    }

    public static float textTop(final float centerY, final float size) {
        if (Fonts.SFPRO_DISPLAY.pixelated(size)) {
            return Fonts.SFPRO_DISPLAY.topForPixelCenter(centerY, size);
        }
        return Fonts.SFPRO_DISPLAY.topForBaseline(centerY + size * CAP_HEIGHT_RATIO * 0.5f, size);
    }

    public static void arrow(final WLGraphics2D graphics, final float centerX, final float centerY, final boolean right, final int color) {
        final float size = ARROW_CELL * pixel();
        final float x = DevicePixels.snapX(centerX - size / 2f, graphics.pose());
        final float y = DevicePixels.snapY(centerY - size / 2f, graphics.pose());
        graphics.blitUv(ARROW, x, y, size, size, 0f, right ? 0f : 0.5f, 1f, right ? 0.5f : 1f, color);
    }

    public static void resetIcon(final WLGraphics2D graphics, final float centerX, final float centerY, final float room, final int color) {
        final float size = Math.max(1f, (float) Math.floor(room / (RESET_CELL * pixel()))) * RESET_CELL * pixel();
        final float x = DevicePixels.snapX(centerX - size / 2f, graphics.pose());
        final float y = DevicePixels.snapY(centerY - size / 2f, graphics.pose());
        graphics.blitUv(RESET, x, y, size, size, 0f, 0f, 1f, 1f, color);
    }

    public static void miniArrow(final WLGraphics2D graphics, final float centerX, final float centerY, final Direction direction, final int color) {
        final float p = pixel();
        final float cx = DevicePixels.snapX(centerX, graphics.pose());
        final float cy = DevicePixels.snapY(centerY, graphics.pose());
        for (int step = 0; step < 3; step++) {
            final float reach = (3 - step) * p;
            final float near = (step - 1) * p;
            switch (direction) {
                case DOWN -> graphics.fill(cx - reach, cy + near, cx + reach, cy + near + p, color, null);
                case RIGHT -> graphics.fill(cx + near, cy - reach, cx + near + p, cy + reach, color, null);
                case LEFT -> graphics.fill(cx - near - p, cy - reach, cx - near, cy + reach, color, null);
            }
        }
    }

    public enum Direction {
        DOWN,
        LEFT,
        RIGHT
    }
}
