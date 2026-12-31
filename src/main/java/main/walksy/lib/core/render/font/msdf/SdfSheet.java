package main.walksy.lib.core.render.font.msdf;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.Identifier;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SdfSheet {
    private static final int GLYPH_SIZE = 128;
    private static final int PADDING = 12;
    private static final int GUTTER = 2;
    private static final int SIZE = 2048;
    private static final byte ON_EDGE = (byte) 128;
    private static final float PIXEL_DIST = 255.0f / (2.0f * PADDING);
    static final float DISTANCE_RANGE = 255.0f / PIXEL_DIST;
    static final float ON_EDGE_VALUE = (ON_EDGE & 0xFF) / 255f;

    private SdfSheet() {
    }

    static MsdfFont.Sheet build(final MsdfFont.Outlines outlines, final int fontId) {
        final STBTTFontinfo info = outlines.info();
        final float scale = STBTruetype.stbtt_ScaleForPixelHeight(info, GLYPH_SIZE);
        final IntBuffer wb = BufferUtils.createIntBuffer(1);
        final IntBuffer hb = BufferUtils.createIntBuffer(1);
        final IntBuffer xb = BufferUtils.createIntBuffer(1);
        final IntBuffer yb = BufferUtils.createIntBuffer(1);
        record GlyphBitmap(int code, ByteBuffer pixels, int w, int h, int xoff, int yoff) {}
        final List<GlyphBitmap> bitmaps = new ArrayList<>(outlines.charset().length());
        for (int i = 0; i < outlines.charset().length(); i++) {
            final int cp = outlines.charset().charAt(i);
            final ByteBuffer bm = STBTruetype.stbtt_GetCodepointSDF(info, scale, cp, PADDING, ON_EDGE, PIXEL_DIST, wb, hb, xb, yb);
            if (bm != null && wb.get(0) > 0 && hb.get(0) > 0) {
                bitmaps.add(new GlyphBitmap(cp, bm, wb.get(0), hb.get(0), xb.get(0), yb.get(0)));
            }
        }
        final NativeImage img = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, true);
        img.fillRect(0, 0, SIZE, SIZE, 0);
        final Map<Integer, MsdfGlyph> glyphs = new HashMap<>();
        final IntBuffer advance = BufferUtils.createIntBuffer(1);
        final IntBuffer bearing = BufferUtils.createIntBuffer(1);
        int curX = 0;
        int curY = 0;
        int rowH = 0;
        for (final GlyphBitmap bm : bitmaps) {
            final int packedW = bm.w() + GUTTER * 2;
            final int packedH = bm.h() + GUTTER * 2;
            if (curX + packedW > SIZE) {
                curX = 0;
                curY += rowH + 1;
                rowH = 0;
            }
            if (curY + packedH <= SIZE) {
                final int u0 = curX + GUTTER;
                final int v0 = curY + GUTTER;
                AtlasGlyphWriter.writeGrayscaleGlyphWithGutter(img, bm.pixels(), u0, v0, bm.w(), bm.h(), GUTTER);
                STBTruetype.stbtt_GetCodepointHMetrics(info, bm.code(), advance, bearing);
                final float left = bm.xoff() / (float) GLYPH_SIZE;
                final float top = -bm.yoff() / (float) GLYPH_SIZE;
                final float right = left + bm.w() / (float) GLYPH_SIZE;
                final float bottom = top - bm.h() / (float) GLYPH_SIZE;
                glyphs.put(bm.code(), MsdfGlyph.fromRaw(bm.code(), advance.get(0) * scale / GLYPH_SIZE, left, top, right, bottom, u0, v0, u0 + bm.w(), v0 + bm.h(), SIZE, SIZE));
                rowH = Math.max(rowH, packedH);
                curX += packedW + 1;
            }
            STBTruetype.stbtt_FreeSDF(bm.pixels());
        }
        final Identifier texture = Identifier.fromNamespaceAndPath("walksylib", "msdf_atlas/" + fontId);
        return new MsdfFont.Sheet(FontTextures.upload(texture, img), glyphs, texture);
    }
}
