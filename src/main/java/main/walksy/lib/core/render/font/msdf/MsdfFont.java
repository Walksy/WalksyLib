package main.walksy.lib.core.render.font.msdf;

import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.WLRenderSystem;
import com.google.gson.Gson;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.gpu.Std140Size;
import main.walksy.lib.core.render.gpu.WLMapping;
import main.walksy.lib.core.render.gpu.WLUniformBuffer;
import main.walksy.lib.core.render.font.msdf.FontData.GlyphData;
import main.walksy.lib.core.render.font.msdf.FontData.KerningData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import main.walksy.lib.core.render.ContentStretch;
import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.render.perf.UiProfiler;
import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.render.OverlayBounds;
import main.walksy.lib.core.render.WLGraphics2D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Environment(EnvType.CLIENT)
public final class MsdfFont {
    static final int UBO_SIZE;
    public static final String ASCII_PRINTABLE;
    private static final String ELLIPSIS = "...";
    private static final int BITMAP_MAX_DEVICE_PX = 160;
    private final BitmapFontAtlas[] atlasBySize = new BitmapFontAtlas[BITMAP_MAX_DEVICE_PX + 1];
    private static final int STRETCH_OVERSAMPLE = 3;
    private static final int MOTION_OVERSAMPLE = 2;
    private static final ExecutorService ATLAS_WORKER = Executors.newSingleThreadExecutor(task -> {
        final Thread thread = new Thread(task, "WalksyLib font atlas");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static int nextFontId;
    private final int id = nextFontId++;
    private final Metrics metrics;
    private @Nullable Sheet sheet;
    private final float onEdge;
    private final float distanceRange;
    private final boolean isMsdf;
    private final @Nullable Outlines outlines;
    private final Map<BitmapAtlasKey, BitmapFontAtlas> bitmapAtlases;
    private final Map<BitmapAtlasKey, CompletableFuture<BitmapFontAtlas.Prepared>> pendingAtlases = new ConcurrentHashMap<>();
    private float thickness = 0.0f;
    private float smoothness = 0.5f;
    private boolean outline = false;
    private int outlineColor = 0xFF000000;
    private float outlineThickness = 0.0f;
    final WLUniformBuffer paramsUbo;

    static {
        final Std140Size c = new Std140Size();
        c.putVec4();
        c.putVec4();
        c.putVec4();
        UBO_SIZE = c.get();
    }

    static {
        final StringBuilder sb = new StringBuilder(96);
        for (int i = 32; i < 127; i++) {
            sb.append((char) i);
        }
        ASCII_PRINTABLE = sb.toString();
    }

    private record BitmapAtlasKey(int physicalSize) {}

    private record Metrics(float lineHeight, float descender, Map<Integer, Float> advances, Set<Integer> renderable, Map<Integer, Map<Integer, Float>> kernings) {}

    record Outlines(ByteBuffer data, STBTTFontinfo info, String charset, Map<Integer, Map<Integer, Integer>> kernings) {}

    record Sheet(AbstractTexture texture, Map<Integer, MsdfGlyph> glyphs, @Nullable Identifier ownedTexture) {}

    private MsdfFont(final Metrics metrics, @Nullable final Sheet sheet, final float onEdge, final float distanceRange, final boolean isMsdf, @Nullable final Outlines outlines) {
        this.metrics = metrics;
        this.sheet = sheet;
        this.onEdge = onEdge;
        this.distanceRange = distanceRange;
        this.isMsdf = isMsdf;
        this.outlines = outlines;
        this.bitmapAtlases = outlines != null ? new ConcurrentHashMap<>() : Map.of();
        this.paramsUbo = WLRenderSystem.uniformBuffer("walksylib msdf params", UBO_SIZE);
        this.uploadParams();
    }

    public MsdfFont thickness(final float v) {
        this.thickness = v;
        this.uploadParams();
        return this;
    }

    public MsdfFont smoothness(final float v) {
        this.smoothness = v;
        this.uploadParams();
        return this;
    }

    public MsdfFont outline(final int color, final float thick) {
        this.outline = thick > 0f;
        this.outlineColor = color;
        this.outlineThickness = thick;
        this.uploadParams();
        return this;
    }

    public MsdfFont noOutline() {
        return this.outline(0, 0f);
    }

    public void extract(final WLGraphics2D graphics, final String text, final float x, final float y, final float size, final int color) {
        this.extract(graphics, text, x, y, size, color, Theme.get().isDark());
    }

    public void extractUnshadowed(final WLGraphics2D graphics, final String text, final float x, final float y, final float size, final int color) {
        this.extract(graphics, text, x, y, size, color, false);
    }

    private void extract(final WLGraphics2D graphics, final String text, final float x, final float y, final float size, final int color, final boolean pixelShadow) {
        if (this.countRenderable(text) == 0) {
            return;
        }
        if (UiStyle.minecraft() && MinecraftFont.draw(graphics, text, x, y, size, color, pixelShadow)) {
            return;
        }
        if (WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.TEXT)) {
            return;
        }
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final WLRect scissor = graphics.scissor();
        final BitmapChoice bitmap = this.bitmapFor(size, pose);
        if (WLRenderSystem.contentDefocus().isActive()) {
            for (int i = 0; i < WLRenderSystem.contentDefocus().tapCount(); i++) {
                final int c = WLRenderSystem.contentDefocus().tapColor(color, i);
                if ((c >>> 24) == 0) {
                    continue;
                }
                final float tx = x + WLRenderSystem.contentDefocus().tapDx(i);
                final float ty = y + WLRenderSystem.contentDefocus().tapDy(i);
                if (bitmap != null) {
                    BitmapTextRenderQueue.enqueue(graphics, bitmap.atlas(), bitmap.layoutScale(), text, pose, tx, ty, c, scissor);
                } else {
                    MsdfRenderQueue.enqueue(this, text, pose, tx, ty, size, c, scissor);
                }
            }
            return;
        }
        if (bitmap != null) {
            BitmapTextRenderQueue.enqueue(graphics, bitmap.atlas(), bitmap.layoutScale(), text, pose, x, y, color, scissor);
            return;
        }
        MsdfRenderQueue.enqueue(this, text, pose, x, y, size, color, scissor);
    }

    public void extractWithShadow(final WLGraphics2D graphics, final String text, final float x, final float y, final float size, final int color) {
        this.extractWithShadow(graphics, text, x, y, size, color, 1.0f, 1.0f, shadowColor(color));
    }

    public void extractWithShadow(final WLGraphics2D graphics, final String text, final float x, final float y, final float size, final int color, final float shadowOffsetX, final float shadowOffsetY, final int shadowColor) {
        if (this.countRenderable(text) == 0) {
            return;
        }
        if (WLRenderSystem.contentDefocus().isActive() || UiStyle.minecraft()) {
            this.extract(graphics, text, x, y, size, color);
            return;
        }
        final Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        final WLRect scissor = graphics.scissor();
        final BitmapChoice bitmap = this.bitmapFor(size, pose);
        if (bitmap != null) {
            BitmapTextRenderQueue.enqueueShadowed(graphics, bitmap.atlas(), bitmap.atlas(), bitmap.layoutScale(), text, pose, x, y, color, shadowOffsetX, shadowOffsetY, shadowColor, scissor);
            return;
        }
        MsdfRenderQueue.enqueue(this, text, pose, x + shadowOffsetX, y + shadowOffsetY, size, shadowColor, scissor);
        MsdfRenderQueue.enqueue(this, text, pose, x, y, size, color, scissor);
    }

    private static int shadowColor(final int color) {
        return (color & 0xFF000000) | ((color & 0x00FCFCFC) >> 2);
    }

    void buildVerticesRaw(final ByteBuffer buf, final Matrix3x2f pose, final String text, final float size, float x, final float y, final int color, @Nullable final OverlayBounds bounds, @Nullable final ContentStretch stretch) {
        final float baselineY = y + (this.metrics.lineHeight() + this.metrics.descender()) * size;
        final Map<Integer, MsdfGlyph> glyphs = this.sheet().glyphs();
        int prev = -1;
        for (int i = 0; i < text.length(); i++) {
            final int ch = text.charAt(i);
            final Float advance = this.metrics.advances().get(ch);
            if (advance == null) {
                continue;
            }
            x += this.kerning(prev, ch) * size;
            final MsdfGlyph g = glyphs.get(ch);
            if (g != null && g.isRenderable()) {
                g.emitRaw(buf, pose, size, x, baselineY, color, bounds, stretch);
            }
            x += advance * size;
            prev = ch;
        }
    }

    AbstractTexture getTexture() {
        return this.sheet().texture();
    }

    int countSheetGlyphs(final String text) {
        final Map<Integer, MsdfGlyph> glyphs = this.sheet().glyphs();
        int n = 0;
        for (int i = 0; i < text.length(); i++) {
            final MsdfGlyph g = glyphs.get((int) text.charAt(i));
            if (g != null && g.isRenderable()) {
                n++;
            }
        }
        return n;
    }

    private Sheet sheet() {
        if (this.sheet == null) {
            this.sheet = SdfSheet.build(this.outlines, this.id);
        }
        return this.sheet;
    }

    private float kerning(final int prev, final int ch) {
        final Map<Integer, Float> kern = this.metrics.kernings().get(prev);
        return kern == null ? 0f : kern.getOrDefault(ch, 0f);
    }

    private void close() {
        this.pendingAtlases.values().forEach(pending -> pending.thenAccept(prepared -> prepared.img().close()));
        this.pendingAtlases.clear();
        this.bitmapAtlases.values().forEach(BitmapFontAtlas::release);
        if (this.sheet != null && this.sheet.ownedTexture() != null) {
            FontTextures.release(this.sheet.ownedTexture());
        }
        this.paramsUbo.close();
    }

    WLUniformBuffer getParamsUbo() {
        return this.paramsUbo;
    }

    private record BitmapChoice(BitmapFontAtlas atlas, float layoutScale) {}

    private @Nullable BitmapChoice bitmapFor(final float size, final Matrix3x2f pose) {
        final BitmapFontAtlas normal = this.getBitmapAtlas(size);
        if (normal == null) {
            return null;
        }
        if (ContentStretch.current() != null) {
            return this.denseFor(normal, STRETCH_OVERSAMPLE);
        }
        if (!DevicePixels.isNearlyUnscaled(pose)) {
            return this.denseFor(normal, MOTION_OVERSAMPLE);
        }
        return new BitmapChoice(normal, 1f);
    }

    public void warmStretched(final float size) {
        final BitmapFontAtlas normal = this.getBitmapAtlas(size);
        if (normal != null) {
            this.denseFor(normal, STRETCH_OVERSAMPLE);
        }
    }

    public void prepareInBackground(final float size) {
        final int physicalSize = this.bitmapPx(size);
        if (physicalSize > 0) {
            this.schedule(new BitmapAtlasKey(physicalSize));
        }
    }

    public void prepareOversampledInBackground(final float size) {
        final int physicalSize = this.bitmapPx(size);
        if (physicalSize > 0) {
            this.schedule(new BitmapAtlasKey(densePx(physicalSize, MOTION_OVERSAMPLE)));
            this.schedule(new BitmapAtlasKey(densePx(physicalSize, STRETCH_OVERSAMPLE)));
        }
    }

    private int bitmapPx(final float size) {
        if (this.outlines == null || size <= 0f) {
            return 0;
        }
        final int physicalSize = Math.max(1, Math.round(size * DevicePixels.perLogicalY()));
        return physicalSize > BITMAP_MAX_DEVICE_PX ? 0 : physicalSize;
    }

    public boolean finishOneReady() {
        for (final Map.Entry<BitmapAtlasKey, CompletableFuture<BitmapFontAtlas.Prepared>> entry : this.pendingAtlases.entrySet()) {
            if (entry.getValue().isDone()) {
                this.collect(entry.getKey(), false);
                return true;
            }
        }
        return false;
    }

    private static int densePx(final int normalPx, final int oversample) {
        return Math.max(normalPx, Math.min(normalPx * oversample, BITMAP_MAX_DEVICE_PX));
    }

    private void schedule(final BitmapAtlasKey key) {
        if (this.outlines == null || this.bitmapAtlases.containsKey(key) || this.pendingAtlases.containsKey(key)) {
            return;
        }
        final int physicalSize = key.physicalSize();
        this.pendingAtlases.put(key, CompletableFuture.supplyAsync(() -> BitmapFontAtlas.prepare(this.outlines, this.id, physicalSize), ATLAS_WORKER));
    }

    private @Nullable BitmapFontAtlas collect(final BitmapAtlasKey key, final boolean wait) {
        final BitmapFontAtlas known = this.bitmapAtlases.get(key);
        if (known != null) {
            return known;
        }
        final CompletableFuture<BitmapFontAtlas.Prepared> pending = this.pendingAtlases.get(key);
        if (pending == null || (!wait && !pending.isDone())) {
            return null;
        }
        this.pendingAtlases.remove(key);
        BitmapFontAtlas atlas;
        try {
            atlas = BitmapFontAtlas.finish(pending.join());
        } catch (final RuntimeException failed) {
            atlas = BitmapFontAtlas.create(this.outlines, this.id, key.physicalSize());
        }
        this.bitmapAtlases.put(key, atlas);
        return atlas;
    }

    private BitmapChoice denseFor(final BitmapFontAtlas normal, final int oversample) {
        final int normalPx = normal.physicalSize();
        final int densePx = densePx(normalPx, oversample);
        if (densePx == normalPx) {
            return new BitmapChoice(normal, 1f);
        }
        final BitmapAtlasKey key = new BitmapAtlasKey(densePx);
        final BitmapFontAtlas dense = this.collect(key, false);
        if (dense == null) {
            this.schedule(key);
            return new BitmapChoice(normal, 1f);
        }
        return new BitmapChoice(dense, normalPx / (float) densePx);
    }

    private @Nullable BitmapFontAtlas getBitmapAtlas(final float size) {
        final int physicalSize = this.bitmapPx(size);
        if (physicalSize == 0) {
            return null;
        }
        final BitmapFontAtlas known = this.atlasBySize[physicalSize];
        if (known != null) {
            return known;
        }
        final BitmapAtlasKey key = new BitmapAtlasKey(physicalSize);
        BitmapFontAtlas atlas = this.collect(key, true);
        if (atlas == null) {
            atlas = BitmapFontAtlas.create(this.outlines, this.id, physicalSize);
            this.bitmapAtlases.put(key, atlas);
        }
        this.atlasBySize[physicalSize] = atlas;
        return atlas;
    }

    public float width(final String text, final float size) {
        if (UiStyle.minecraft()) {
            final BitmapFontAtlas pixel = PixelFont.atlas();
            if (pixel != null) {
                return PixelFont.width(pixel, text, size);
            }
        }
        final BitmapFontAtlas bitmapAtlas = this.getBitmapAtlas(size);
        if (bitmapAtlas != null) {
            return bitmapAtlas.width(text);
        }
        float w = 0f;
        int prev = -1;
        for (int i = 0; i < text.length(); i++) {
            final int ch = text.charAt(i);
            final Float advance = this.metrics.advances().get(ch);
            if (advance == null) {
                continue;
            }
            w += (this.kerning(prev, ch) + advance) * size;
            prev = ch;
        }
        return w;
    }

    public String truncate(final String text, final float size, final float maxWidth) {
        if (text == null) {
            return "";
        }
        if (this.width(text, size) <= maxWidth) {
            return text;
        }
        final float room = maxWidth - this.width(ELLIPSIS, size);
        if (room <= 0f) {
            return ELLIPSIS;
        }
        int end = text.length();
        while (end > 0 && this.width(text.substring(0, end), size) > room) {
            end--;
        }
        return text.substring(0, end).stripTrailing() + ELLIPSIS;
    }

    public List<String> wrap(final String text, final float size, final float maxWidth) {
        final List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        for (final String word : text.trim().split("\\s+")) {
            final String candidate = line.isEmpty() ? word : line + " " + word;
            if (this.width(candidate, size) > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    public float height(final float size) {
        if (UiStyle.minecraft() && PixelFont.atlas() != null) {
            return PixelFont.height(size);
        }
        return this.metrics.lineHeight() * size;
    }

    public boolean pixelated(final float size) {
        return UiStyle.minecraft() && PixelFont.atlas() != null;
    }

    public float topForPixelCenter(final float centerY, final float size) {
        return centerY - PixelFont.ascent(size) / 2f;
    }

    public float topForCenter(final float centerY, final float size, final float capRatio) {
        return this.pixelated(size) ? this.topForPixelCenter(centerY, size) : this.topForBaseline(centerY + size * capRatio * 0.5f, size);
    }

    public float leftForPixelCenter(final float centerX, final String text, final float size) {
        return centerX - (this.width(text, size) - PixelFont.unit(size)) / 2f;
    }

    public float topForBaseline(final float baselineY, final float size) {
        if (UiStyle.minecraft() && PixelFont.atlas() != null) {
            return baselineY - PixelFont.ascent(size);
        }
        return baselineY - (this.metrics.lineHeight() + this.metrics.descender()) * size;
    }

    int countRenderable(final String text) {
        int n = 0;
        for (int i = 0; i < text.length(); i++) {
            if (this.metrics.renderable().contains((int) text.charAt(i))) {
                n++;
            }
        }
        return n;
    }

    void uploadParams() {
        if (this.paramsUbo == null) {
            return;
        }
        final float oA = ((this.outlineColor >> 24) & 0xFF) / 255f;
        final float oR = ((this.outlineColor >> 16) & 0xFF) / 255f;
        final float oG = ((this.outlineColor >> 8) & 0xFF) / 255f;
        final float oB = (this.outlineColor & 0xFF) / 255f;
        try (final WLMapping map = this.paramsUbo.map()) {
            final var b = map.writer();
            b.putVec4(this.onEdge, this.distanceRange, this.thickness, this.smoothness);
            b.putVec4(this.outlineThickness, this.outline ? 1f : 0f, this.isMsdf ? 1f : 0f, 0f);
            b.putVec4(oR, oG, oB, oA);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Identifier fontId;
        private Identifier dataId;
        private Identifier atlasId;
        private String charset = ASCII_PRINTABLE;
        private @Nullable MsdfFont previous;

        private Builder() {
        }

        public Builder ttf(final Identifier id) {
            this.fontId = id;
            return this;
        }

        public Builder otf(final Identifier id) {
            this.fontId = id;
            return this;
        }

        public Builder font(final Identifier id) {
            this.fontId = id;
            return this;
        }

        public Builder data(final Identifier id) {
            this.dataId = id;
            return this;
        }

        public Builder atlas(final Identifier id) {
            this.atlasId = id;
            return this;
        }

        public Builder charset(final String cs) {
            this.charset = cs;
            return this;
        }

        public Builder replacing(@Nullable final MsdfFont font) {
            this.previous = font;
            return this;
        }

        public MsdfFont build() {
            if (this.fontId != null) {
                return this.buildFromFont();
            }
            if (this.dataId != null) {
                return this.buildFromJson();
            }
            throw new IllegalStateException("MsdfFont.Builder: call ttf()/otf()/font() or data()+atlas()");
        }

        private MsdfFont buildFromFont() {
            final Minecraft mc = Minecraft.getInstance();
            final ByteBuffer ttfBuf;
            final ResourceManager resourceManager = mc.getResourceManager();
            if (resourceManager == null) {
                throw new IllegalStateException("Cannot build MsdfFont before Minecraft resources are initialized: " + this.fontId);
            }
            try (final var stream = resourceManager.open(this.fontId)) {
                final byte[] raw = stream.readAllBytes();
                ttfBuf = BufferUtils.createByteBuffer(raw.length);
                ttfBuf.put(raw).flip();
            } catch (final IOException e) {
                throw new RuntimeException("Cannot open font: " + this.fontId, e);
            }
            if (this.previous != null && this.previous.outlines != null && this.previous.outlines.data().equals(ttfBuf)) {
                return this.previous;
            }
            final STBTTFontinfo info = STBTTFontinfo.create();
            if (!STBTruetype.stbtt_InitFont(info, ttfBuf)) {
                throw new RuntimeException("stbtt_InitFont failed (not a valid TTF/OTF?): " + this.fontId);
            }
            final float scale = STBTruetype.stbtt_ScaleForPixelHeight(info, 1f);
            final IntBuffer first = BufferUtils.createIntBuffer(1);
            final IntBuffer second = BufferUtils.createIntBuffer(1);
            final IntBuffer third = BufferUtils.createIntBuffer(1);
            final IntBuffer fourth = BufferUtils.createIntBuffer(1);
            STBTruetype.stbtt_GetFontVMetrics(info, first, second, third);
            final float descender = second.get(0) * scale;
            final float lineHeight = first.get(0) * scale - descender + third.get(0) * scale;
            final Map<Integer, Float> advances = new HashMap<>();
            final Set<Integer> renderable = new HashSet<>();
            final Map<Integer, Map<Integer, Integer>> rawKernings = new HashMap<>();
            final Map<Integer, Map<Integer, Float>> kernings = new HashMap<>();
            for (int i = 0; i < this.charset.length(); i++) {
                final int cp = this.charset.charAt(i);
                STBTruetype.stbtt_GetCodepointHMetrics(info, cp, first, second);
                advances.put(cp, first.get(0) * scale);
                if (STBTruetype.stbtt_GetCodepointBox(info, cp, first, second, third, fourth) && third.get(0) > first.get(0) && fourth.get(0) > second.get(0)) {
                    renderable.add(cp);
                }
                for (int j = 0; j < this.charset.length(); j++) {
                    final int next = this.charset.charAt(j);
                    final int kern = STBTruetype.stbtt_GetCodepointKernAdvance(info, cp, next);
                    if (kern != 0) {
                        rawKernings.computeIfAbsent(cp, key -> new HashMap<>()).put(next, kern);
                        kernings.computeIfAbsent(cp, key -> new HashMap<>()).put(next, kern * scale);
                    }
                }
            }
            final Metrics metrics = new Metrics(lineHeight, descender, advances, renderable, kernings);
            final MsdfFont font = new MsdfFont(metrics, null, SdfSheet.ON_EDGE_VALUE, SdfSheet.DISTANCE_RANGE, false, new Outlines(ttfBuf, info, this.charset, rawKernings));
            if (this.previous != null) {
                this.previous.close();
            }
            return font;
        }

        private MsdfFont buildFromJson() {
            if (this.atlasId == null) {
                throw new IllegalStateException("MsdfFont.Builder: atlas() required with data()");
            }
            final Minecraft mc = Minecraft.getInstance();
            final FontData fontData;
            final ResourceManager resourceManager = mc.getResourceManager();
            if (resourceManager == null) {
                throw new IllegalStateException("Cannot build MsdfFont before Minecraft resources are initialized: " + this.dataId);
            }
            try (final var stream = resourceManager.open(this.dataId); final var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                fontData = new Gson().fromJson(reader, FontData.class);
            } catch (final IOException e) {
                throw new RuntimeException("Cannot read MSDF font data: " + this.dataId, e);
            }
            final AbstractTexture tex = mc.getTextureManager().getTexture(this.atlasId);
            final float aw = fontData.atlas().width();
            final float ah = fontData.atlas().height();
            final Map<Integer, MsdfGlyph> glyphs = new HashMap<>();
            final Map<Integer, Float> advances = new HashMap<>();
            final Set<Integer> renderable = new HashSet<>();
            for (final GlyphData gd : fontData.glyphs()) {
                final MsdfGlyph glyph = new MsdfGlyph(gd, aw, ah);
                glyphs.put(gd.unicode(), glyph);
                advances.put(gd.unicode(), glyph.getAdvance());
                if (glyph.isRenderable()) {
                    renderable.add(gd.unicode());
                }
            }
            final Map<Integer, Map<Integer, Float>> kernings = new HashMap<>();
            if (fontData.kernings() != null) {
                for (final KerningData k : fontData.kernings()) {
                    kernings.computeIfAbsent(k.leftChar(), key -> new HashMap<>()).put(k.rightChar(), k.advance());
                }
            }
            final float lineHeight = fontData.metrics().lineHeight();
            final float descender = fontData.metrics().descender();
            final float range = fontData.atlas().range();
            return new MsdfFont(new Metrics(lineHeight, descender, advances, renderable, kernings), new Sheet(tex, glyphs, null), 0.5f, range, true, null);
        }
}
}
