package main.walksy.lib.core.render.font.msdf;

import com.mojang.blaze3d.platform.NativeImage;
import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.old.OldSurface;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;

final class PixelFont {
    private static final Identifier SOURCE = Identifier.withDefaultNamespace("textures/font/ascii.png");
    private static final Identifier ATLAS = Identifier.fromNamespaceAndPath("walksylib", "pixel_font/ascii");
    private static final int GRID = 16;
    private static final int BASE_CELL = 8;
    private static final int ASCENT = 7;
    private static final int LINE = 9;
    private static final int FIRST = 32;
    private static final int LAST = 126;
    private static final int SPACE_WIDTH = 3;
    private static final float ROW_SIZE = Type.SUBHEADLINE.size();
    private static final float REFERENCE_UNIT = WLScreen.REFERENCE_UNIT_PIXELS;
    private static BitmapFontAtlas atlas;
    private static BitmapFontAtlas shadowAtlas;
    private static DynamicTexture texture;
    private static int textureWidth;
    private static int textureHeight;
    private static int[] widths;
    private static int cell = BASE_CELL;
    private static int shadow = 1;
    private static boolean failed;

    private PixelFont() {
    }

    private static int pixelScale(final float size) {
        final float perLogical = DevicePixels.perLogicalY();
        if (OldSurface.drawingHud()) {
            return Math.max(1, Math.round(size * perLogical / Fonts.PIXEL_SIZE_PER_PIXEL));
        }
        final float uiScale = WLScreen.uiScaleFactor();
        final int design = designPixels(size / uiScale);
        final float exact = (UiStyle.old() ? Math.max(design, designPixels(ROW_SIZE)) : design) * uiScale * perLogical / REFERENCE_UNIT;
        return Math.max(1, Math.round(exact));
    }

    private static int designPixels(final float designSize) {
        return Math.max(1, Math.round(designSize * REFERENCE_UNIT / Fonts.PIXEL_SIZE_PER_PIXEL));
    }

    static @Nullable BitmapFontAtlas atlas() {
        if (!load()) {
            return null;
        }
        if (atlas == null) {
            atlas = BitmapFontAtlas.pixel(texture, textureWidth, textureHeight, widths, cell, stride(), ASCENT * cell / BASE_CELL, shadow);
            shadowAtlas = BitmapFontAtlas.pixelShadow(atlas, textureWidth, textureHeight, widths, cell, stride(), ASCENT * cell / BASE_CELL, shadow, textureHeight / 2);
        }
        return atlas;
    }

    static BitmapFontAtlas shadowAtlas() {
        return shadowAtlas;
    }

    private static int stride() {
        return cell + shadow + 2;
    }

    private static int alphaAt(final NativeImage source, final int cellX, final int cellY, final int x, final int y) {
        if (x < 0 || y < 0 || x >= cell || y >= cell) {
            return 0;
        }
        return (source.getPixel(cellX + x, cellY + y) >>> 24) & 0xFF;
    }

    private static int coverage(final int alpha) {
        return 0xFF000000 | (alpha << 16) | (alpha << 8) | alpha;
    }

    static float layoutScale(final float size) {
        return pixelScale(size) * (float) BASE_CELL / cell;
    }

    static float width(final BitmapFontAtlas atlas, final String text, final float size) {
        return atlas.width(normalize(text)) * layoutScale(size);
    }

    static float unit(final float size) {
        return pixelScale(size) / DevicePixels.perLogicalY();
    }

    static float height(final float size) {
        return LINE * unit(size);
    }

    static float ascent(final float size) {
        return ASCENT * unit(size);
    }

    static int shadowColor(final int color) {
        return (color & 0xFF000000) | ((color >> 2) & 0x003F3F3F);
    }

    static String normalize(final String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) > LAST) {
                return text.replace("…", "...").replace('·', '-').replace('—', '-').replace('–', '-').replace('×', 'x').replace('’', '\'').replace("→", "->");
            }
        }
        return text;
    }

    private static boolean load() {
        if (texture != null) {
            return true;
        }
        if (failed) {
            return false;
        }
        try (final InputStream stream = Minecraft.getInstance().getResourceManager().open(SOURCE)) {
            final NativeImage source = NativeImage.read(stream);
            final int w = source.getWidth();
            final int h = source.getHeight();
            cell = Math.max(1, w / GRID);
            shadow = Math.max(1, Math.round(cell / (float) BASE_CELL));
            final int stride = stride();
            final int rows = h / cell;
            final NativeImage out = new NativeImage(NativeImage.Format.RGBA, GRID * stride, rows * stride * 2, true);
            for (int code = 0; code < GRID * rows; code++) {
                final int cellX = (code % GRID) * cell;
                final int cellY = (code / GRID) * cell;
                final int outX = (code % GRID) * stride + 1;
                final int outY = (code / GRID) * stride + 1;
                for (int y = 0; y < cell + shadow; y++) {
                    for (int x = 0; x < cell + shadow; x++) {
                        final int glyph = alphaAt(source, cellX, cellY, x, y);
                        final int cast = alphaAt(source, cellX, cellY, x - shadow, y - shadow);
                        out.setPixel(outX + x, outY + y, coverage(glyph));
                        out.setPixel(outX + x, rows * stride + outY + y, coverage(cast * (255 - glyph) / 255));
                    }
                }
            }
            final int[] measured = new int[LAST + 1];
            for (int code = 0; code <= LAST; code++) {
                measured[code] = code < FIRST ? -1 : code == ' ' ? SPACE_WIDTH * cell / BASE_CELL : columnWidth(source, code, w, h);
            }
            source.close();
            textureWidth = out.getWidth();
            textureHeight = out.getHeight();
            widths = measured;
            texture = new DynamicTexture(out::toString, out);
            Minecraft.getInstance().getTextureManager().register(ATLAS, texture);
            return true;
        } catch (final Exception e) {
            failed = true;
            WalksyLib.getLogger().err("Could not load the Minecraft font for the pixelated UI styles: " + e.getMessage());
            return false;
        }
    }

    private static int columnWidth(final NativeImage source, final int code, final int w, final int h) {
        final int cellX = (code % GRID) * cell;
        final int cellY = (code / GRID) * cell;
        if (cellX + cell > w || cellY + cell > h) {
            return -1;
        }
        for (int col = cell - 1; col >= 0; col--) {
            for (int row = 0; row < cell; row++) {
                if (((source.getPixel(cellX + col, cellY + row) >>> 24) & 0xFF) != 0) {
                    return col + 1;
                }
            }
        }
        return 0;
    }
}
