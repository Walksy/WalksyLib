package main.walksy.lib.core.render.glass;

import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.gpu.WLFilter;
import main.walksy.lib.core.render.gpu.WLPass;
import main.walksy.lib.core.render.gpu.WLPipeline;
import main.walksy.lib.core.render.gpu.WLTexture;
import main.walksy.lib.core.render.gpu.WLUniformBuffer;
import main.walksy.lib.core.render.perf.UiProfiler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

public final class LiquidGlassComposite {
    private static final String WARM_LABEL = "walksylib glass warmup";
    private static final int WARM_SIZE = 16;
    private static boolean warmupRequested;
    private static final Supplier<String> GLASS_PASS_LABEL = () -> "walksylib liquid glass pass";
    private static final String[] BLUR_SAMPLERS = {"Sampler1", "Sampler2", "Sampler3", "Sampler4", "Sampler5"};
    private static final String[] STRATA_SAMPLERS = {"Sampler6", "Sampler7", "Sampler8", "Sampler9", "Sampler10", "Sampler11"};
    private static final Supplier<String> LAYER_PASS_LABEL = () -> "walksylib liquid glass layer";
    private static long decidedFrame = -1L;
    private static boolean decidedLayer;
    private static long claimedFrame = -1L;
    private static volatile int panelRefreshCap;
    private static long panelFrame = -1L;
    private static boolean panelRefresh = true;
    private static long panelRefreshedAt;
    /** For each blur radius: the slot that last built it, what that build covered, and the runtime's write count then. */
    private static final HashMap<Integer, long[]> PANEL_BLURS = new HashMap<>();

    private record Strata(@Nullable WLTexture text, @Nullable WLTexture textBlurred, @Nullable WLTexture content, @Nullable WLTexture contentBlurred, @Nullable WLTexture popover, @Nullable WLTexture popoverBlurred) {
        private static final Strata NONE = new Strata(null, null, null, null, null, null);
    }

    private LiquidGlassComposite() {
    }

    /**
     * Caps how many times a second the background behind panel glass (everything not drawn as cached HUD glass) is
     * blurred again; 0 or less means every frame. The glass itself and what sits on it still draw every frame, but
     * the blurred world seen through it is held between updates, which saves the blur passes, the costliest part.
     */
    public static void panelRefreshCap(final int perSecond) {
        panelRefreshCap = Math.max(0, perSecond);
    }

    public static int panelRefreshCap() {
        return panelRefreshCap;
    }

    private static boolean panelRefreshDue() {
        final long frame = WLRenderSystem.frameId();
        if (frame != panelFrame) {
            panelFrame = frame;
            final int cap = panelRefreshCap;
            final long now = System.nanoTime();
            final long interval = cap > 0 ? 1_000_000_000L / cap : 0L;
            if (cap <= 0 || now - panelRefreshedAt >= interval) {
                panelRefresh = true;
                panelRefreshedAt = Math.max(panelRefreshedAt + interval, now - interval);
            } else {
                panelRefresh = false;
            }
        }
        return panelRefresh;
    }

    private static long blurKey(final boolean over, final List<Integer> radii, final int @Nullable [] region, final int @Nullable [][] regions, final int fbW, final int fbH) {
        long key = radii.hashCode();
        key = key * 31L + Arrays.hashCode(region);
        key = key * 31L + Arrays.deepHashCode(regions);
        key = key * 31L + fbW;
        key = key * 31L + fbH;
        return key * 2L + (over ? 1L : 0L);
    }

    /** True if this slot can show the blurs it built last time, because the panel cap holds them and nothing changed them. */
    private static boolean keepsPanelBlur(final LiquidGlassPrecomputeRuntime runtime, final int slot, final List<Integer> radii, final long key) {
        if (radii.isEmpty() || panelRefreshDue()) {
            return false;
        }
        for (int i = 0; i < radii.size(); i++) {
            final int radius = radii.get(i);
            if (radius <= 0) {
                continue;
            }
            final long[] built = PANEL_BLURS.get(radius);
            if (built == null || built[0] != slot || built[1] != key || built[2] != runtime.blurWrites(radius)) {
                return false;
            }
        }
        return true;
    }

    private static void rememberPanelBlur(final LiquidGlassPrecomputeRuntime runtime, final int slot, final List<Integer> radii, final long key) {
        if (panelRefreshCap <= 0) {
            PANEL_BLURS.clear();
            return;
        }
        for (int i = 0; i < radii.size(); i++) {
            final int radius = radii.get(i);
            if (radius > 0) {
                PANEL_BLURS.put(radius, new long[] {slot, key, runtime.blurWrites(radius)});
            }
        }
    }

    public static void renderMain() {
        final LiquidGlassUniforms uniforms = WLRenderSystem.glassUniforms();
        if (uniforms.getCount() <= 0) {
            return;
        }
        if (decideLayer()) {
            if (uniforms.layerUpdate() && uniforms.splitRequested()) {
                renderLayer(uniforms);
            }
            return;
        }
        final boolean strataOff = WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.STRATA);
        final boolean textUsed = !strataOff && WLRenderSystem.hasEarlyText();
        final boolean contentUsed = !strataOff && (WLRenderSystem.contentStratum().hasRowContent() || WLRenderSystem.hasContentText());
        final boolean popoverUsed = !strataOff && (WLRenderSystem.contentStratum().hasPopoverContent() || WLRenderSystem.hasPopoverText());
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.count(UiProfiler.Counter.GLASS_SHAPES, uniforms.getCount());
            UiProfiler.begin(UiProfiler.Section.STRATA_CLEAR);
        }
        final WLTexture textOverlay = WLRenderSystem.glassRuntime().prepareEarlyTextTarget(textUsed);
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.STRATA_CLEAR);
            UiProfiler.begin(UiProfiler.Section.STRATA_TEXT);
        }
        if (textUsed) {
            WLRenderSystem.flushEarlyText(textOverlay);
        }
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.STRATA_TEXT);
            UiProfiler.begin(UiProfiler.Section.STRATA_CLEAR);
        }
        final WLTexture contentOverlay = WLRenderSystem.glassRuntime().prepareContentTarget(contentUsed);
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.STRATA_CLEAR);
        }
        if (contentUsed) {
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.begin(UiProfiler.Section.STRATA_SHAPES);
            }
            WLRenderSystem.contentStratum().flush(contentOverlay);
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.STRATA_SHAPES);
                UiProfiler.begin(UiProfiler.Section.STRATA_TEXT);
            }
            WLRenderSystem.flushContentText(contentOverlay);
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.STRATA_TEXT);
            }
        }
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.begin(UiProfiler.Section.STRATA_CLEAR);
        }
        final WLTexture popoverContentOverlay = WLRenderSystem.glassRuntime().preparePopoverContentTarget(popoverUsed);
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.STRATA_CLEAR);
        }
        if (popoverUsed) {
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.begin(UiProfiler.Section.STRATA_SHAPES);
            }
            WLRenderSystem.contentStratum().flushPopover(popoverContentOverlay);
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.STRATA_SHAPES);
                UiProfiler.begin(UiProfiler.Section.STRATA_TEXT);
            }
            WLRenderSystem.flushPopoverText(popoverContentOverlay);
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.STRATA_TEXT);
            }
        }
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.begin(UiProfiler.Section.GLASS_UPLOAD);
        }
        uniforms.setStrataUsed(textUsed, contentUsed, popoverUsed);
        uniforms.upload();
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.GLASS_UPLOAD);
        }
        final boolean blurOff = WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.BLUR);
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.begin(UiProfiler.Section.BLUR);
        }
        final WLTexture contentBlurred = WLRenderSystem.glassRuntime().blurContentOverlay(contentOverlay, !blurOff && contentUsed && uniforms.blurredContentIsRead(), WLRenderSystem.contentBounds().toDeviceRect());
        final WLTexture popoverContentBlurred = WLRenderSystem.glassRuntime().blurPopoverContentOverlay(popoverContentOverlay, !blurOff && popoverUsed && uniforms.blurredPopoverIsRead(), WLRenderSystem.popoverContentBounds().toDeviceRect());
        final WLTexture textBlurred = WLRenderSystem.glassRuntime().blurEarlyTextOverlay(textOverlay, !blurOff && textUsed && uniforms.blurredTextIsRead(), WLRenderSystem.earlyTextBounds().toDeviceRect());
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.end(UiProfiler.Section.BLUR);
        }
        uniforms.setStratumBounds(WLRenderSystem.earlyTextBounds().toDeviceRect(), WLRenderSystem.contentBounds().toDeviceRect(), WLRenderSystem.popoverContentBounds().toDeviceRect());
        compositeSlots(uniforms, 0, uniforms.getMainSlotCount(), blurOff, new Strata(textOverlay, textBlurred, contentOverlay, contentBlurred, popoverContentOverlay, popoverContentBlurred));
        if (warmupRequested) {
            warmupRequested = false;
            warmPipelines(uniforms);
        }
    }

    public static void requestWarmup() {
        warmupRequested = true;
    }

    private static void warmPipelines(final LiquidGlassUniforms uniforms) {
        final LiquidGlassPrecomputeRuntime runtime = WLRenderSystem.glassRuntime();
        final WLTexture source = runtime.captureSceneRegion(new int[] {0, 0, WARM_SIZE, WARM_SIZE});
        runtime.warmBlur(source);
        try (final WLTexture target = WLRenderSystem.colorTexture(WARM_LABEL, WARM_SIZE, WARM_SIZE)) {
            for (final WLPipeline pipeline : List.of(LiquidGlassPipelines.getGuiPipeline(), LiquidGlassPipelines.getGuiOverPipeline())) {
                try (final WLPass pass = WLRenderSystem.pass(GLASS_PASS_LABEL, target)) {
                    pass.pipeline(pipeline);
                    pass.uniform("SamplerInfo", uniforms.getSamplerInfoBuffer());
                    pass.uniform("CustomUniforms", uniforms.getCustomUniformsBuffer(0));
                    pass.uniform("WidgetInfo", uniforms.getWidgetInfoBuffer(0));
                    pass.uniform("BgConfig", uniforms.getBgConfigBuffer());
                    pass.texture("Sampler0", source, WLFilter.LINEAR);
                    for (final String sampler : BLUR_SAMPLERS) {
                        pass.texture(sampler, source, WLFilter.LINEAR);
                    }
                    for (final String sampler : STRATA_SAMPLERS) {
                        pass.texture(sampler, source, WLFilter.LINEAR);
                    }
                    pass.noScissor();
                    pass.drawFullscreenQuad();
                }
            }
        }
    }

    private static boolean decideLayer() {
        final long frame = WLRenderSystem.frameId();
        if (decidedFrame == frame) {
            return decidedLayer;
        }
        decidedFrame = frame;
        final LiquidGlassUniforms uniforms = WLRenderSystem.glassUniforms();
        if (uniforms.getCount() <= 0) {
            decidedLayer = false;
            return false;
        }
        final boolean strataOff = WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.STRATA);
        final boolean textUsed = !strataOff && WLRenderSystem.hasEarlyText();
        final boolean contentUsed = !strataOff && (WLRenderSystem.contentStratum().hasRowContent() || WLRenderSystem.hasContentText());
        final boolean popoverUsed = !strataOff && (WLRenderSystem.contentStratum().hasPopoverContent() || WLRenderSystem.hasPopoverText());
        uniforms.setStrataUsed(textUsed, contentUsed, popoverUsed);
        uniforms.upload();
        decidedLayer = uniforms.layerMode();
        return decidedLayer;
    }

    /** Decides, and when due draws, this frame's HUD glass layer; returns the boxes to show it in, or null. */
    public static int @Nullable [][] layerBoxes(final long frame) {
        if (frame != WLRenderSystem.frameId() || claimedFrame == frame) {
            return null;
        }
        if (!decideLayer()) {
            if (!WLRenderSystem.glassUniforms().splitRequested()) {
                claimedFrame = frame;
                renderMain();
            }
            return null;
        }
        claimedFrame = frame;
        final LiquidGlassUniforms uniforms = WLRenderSystem.glassUniforms();
        if (uniforms.layerUpdate() && !uniforms.splitRequested()) {
            renderLayer(uniforms);
        }
        return uniforms.shownLayerBoxes();
    }

    /**
     * Draws the HUD glass into the cached layer, one glass layer after another. The first reads the world; each
     * later one reads the world with the glass already in the layer laid over it, just as it would when drawn
     * straight to the screen, and is blended over what the layer holds.
     */
    private static void renderLayer(final LiquidGlassUniforms uniforms) {
        final LiquidGlassPrecomputeRuntime runtime = WLRenderSystem.glassRuntime();
        final WLTexture mainTarget = WLRenderSystem.mainTarget();
        final WLTexture layer = runtime.layerTarget();
        final int fbW = WLRenderSystem.targetWidth();
        final int fbH = WLRenderSystem.targetHeight();
        final int slots = uniforms.getMainSlotCount();
        boolean cleared = false;
        if (slots > 1) {
            WLRenderSystem.clear(layer);
            cleared = true;
        }
        for (int slot = 0; slot < slots; slot++) {
            final int[][] scissors = uniforms.getPassScissors(slot, fbW, fbH);
            if (scissors != null && scissors.length == 0) {
                continue;
            }
            // The first layer overwrites, so a pixel two of its boxes share is just written twice. Later ones blend
            // over it, which would apply such a pixel twice, so their boxes are merged until none overlap.
            final int[][] boxes = slot == 0 || scissors == null ? scissors : LiquidGlassUniforms.disjointBoxes(new java.util.ArrayList<>(List.of(scissors)));
            runtime.beginComposite();
            final List<Integer> radii = uniforms.getBlurRadiiForSlot(slot);
            final WLTexture source;
            if (slot == 0) {
                source = mainTarget;
            } else {
                final int[] capture = union(union(uniforms.getPassScissor(slot, fbW, fbH), uniforms.getReadRegion(slot, fbW, fbH)), runtime.blurSourceRegion(uniforms.getBlurRegion(slot, fbW, fbH), radii));
                source = runtime.captureSceneRegion(capture);
                runtime.compositeOverlay(layer, source, capture);
            }
            if (!uniforms.layerBlurInline(slot)) {
                final int[][] blurRegions = uniforms.getBlurRegions(slot, fbW, fbH);
                if (blurRegions != null) {
                    final int blurSlot = slot;
                    runtime.buildBlursPerRadius(source, radii, r -> uniforms.getBlurRegionsForRadius(blurSlot, r, fbW, fbH), blurRegions);
                } else {
                    runtime.buildBlurs(source, radii, uniforms.getBlurRegion(slot, fbW, fbH));
                }
            }
            final boolean split = boxes != null && boxes.length > 1;
            if (split && !cleared) {
                WLRenderSystem.clear(layer);
                cleared = true;
            }
            try (final WLPass pass = WLRenderSystem.pass(LAYER_PASS_LABEL, layer)) {
                pass.pipeline(slot == 0 ? LiquidGlassPipelines.getGuiPipeline() : LiquidGlassPipelines.getGuiOverPipeline());
                pass.uniform("SamplerInfo", uniforms.getSamplerInfoBuffer());
                pass.uniform("CustomUniforms", uniforms.getCustomUniformsBuffer(slot));
                pass.uniform("WidgetInfo", uniforms.getWidgetInfoBuffer(slot));
                pass.uniform("BgConfig", uniforms.getBgConfigBuffer());
                pass.texture("Sampler0", source, WLFilter.LINEAR);
                for (final String sampler : STRATA_SAMPLERS) {
                    pass.texture(sampler, source, WLFilter.LINEAR);
                }
                for (int i = 0; i < BLUR_SAMPLERS.length; i++) {
                    WLTexture view = null;
                    final int widgetLevel = i - 1;
                    if (widgetLevel >= 0 && widgetLevel < radii.size()) {
                        view = runtime.getBlurredViewForRadius(radii.get(widgetLevel));
                    }
                    pass.texture(BLUR_SAMPLERS[i], view != null ? view : source, WLFilter.LINEAR);
                }
                if (boxes == null) {
                    pass.scissor(0, 0, fbW, fbH);
                    pass.drawFullscreenQuad();
                } else {
                    for (final int[] box : boxes) {
                        pass.scissor(box[0], box[1], box[2], box[3]);
                        pass.drawFullscreenQuad();
                    }
                }
            }
        }
        uniforms.markLayerValid();
    }

    public static void renderTop() {
        final LiquidGlassUniforms uniforms = WLRenderSystem.glassUniforms();
        if (uniforms.getTopCount() > 0) {
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.count(UiProfiler.Counter.GLASS_SHAPES, uniforms.getTopCount());
                UiProfiler.begin(UiProfiler.Section.GLASS_UPLOAD);
            }
            uniforms.upload();
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.GLASS_UPLOAD);
            }
            final boolean blurOff = WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.BLUR);
            compositeSlots(uniforms, uniforms.getMainSlotCount(), uniforms.getSlotCount(), blurOff, Strata.NONE);
        }
        WLRenderSystem.contentStratum().flushTop(WLRenderSystem.mainTarget());
        WLRenderSystem.flushTopText();
    }

    private static void compositeSlots(final LiquidGlassUniforms uniforms, final int fromSlot, final int toSlot, final boolean blurOff, final Strata strata) {
        if (toSlot <= fromSlot) {
            return;
        }
        final LiquidGlassPrecomputeRuntime runtime = WLRenderSystem.glassRuntime();
        final WLTexture mainTarget = WLRenderSystem.mainTarget();
        final int fbW = WLRenderSystem.targetWidth();
        final int fbH = WLRenderSystem.targetHeight();
        final boolean unscissored = WLRenderSystem.glassAnim().debugStep() <= 1.5f || (WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.SCISSOR));
        final int lastSlot = WalksyLibConstants.DEV_BUILD && UiProfiler.isBypassed(UiProfiler.Bypass.COMPOSITE) ? fromSlot : toSlot;
        if (WalksyLibConstants.DEV_BUILD) {
            UiProfiler.count(UiProfiler.Counter.GLASS_LAYERS, lastSlot - fromSlot);
        }
        runtime.beginComposite();
        for (int slot = fromSlot; slot < lastSlot; slot++) {
            final int[] area = unscissored ? null : uniforms.getPassScissor(slot, fbW, fbH);
            if (area != null && (area[2] <= 0 || area[3] <= 0)) {
                markStrataWritten(runtime, compositeStrata(uniforms, slot, fbW, fbH, mainTarget, strata));
                continue;
            }
            final boolean over = !unscissored && uniforms.slotBlendsOver(slot);
            final List<Integer> radii = blurOff && !over ? List.of() : uniforms.getBlurRadiiForSlot(slot);
            final int[] blurRegion = uniforms.getBlurRegion(slot, fbW, fbH);
            final WLTexture sceneView;
            if (over) {
                sceneView = null;
            } else {
                if (WalksyLibConstants.DEV_BUILD) {
                    UiProfiler.begin(UiProfiler.Section.CAPTURE);
                }
                final int[] captureRegion = unscissored ? null : union(union(area, uniforms.getReadRegion(slot, fbW, fbH)), runtime.blurSourceRegion(blurRegion, radii));
                if (WalksyLibConstants.DEV_BUILD) {
                    UiProfiler.count(UiProfiler.Counter.CAPTURE_PIXELS, captureRegion == null ? (long) fbW * fbH : (long) captureRegion[2] * captureRegion[3]);
                }
                sceneView = runtime.captureSceneRegion(captureRegion);
                if (WalksyLibConstants.DEV_BUILD) {
                    UiProfiler.end(UiProfiler.Section.CAPTURE);
                }
            }
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.begin(UiProfiler.Section.BLUR);
            }
            final int[][] blurRegions = unscissored ? null : uniforms.getBlurRegions(slot, fbW, fbH);
            final long blurKey = panelRefreshCap > 0 ? blurKey(over, radii, blurRegion, blurRegions, fbW, fbH) : 0L;
            if (!keepsPanelBlur(runtime, slot, radii, blurKey)) {
                if (blurRegions != null) {
                    final int blurSlot = slot;
                    runtime.buildBlursPerRadius(over ? mainTarget : sceneView, radii, r -> uniforms.getBlurRegionsForRadius(blurSlot, r, fbW, fbH), blurRegions);
                } else {
                    runtime.buildBlurs(over ? mainTarget : sceneView, radii, blurRegion);
                }
                rememberPanelBlur(runtime, slot, radii, blurKey);
            }
            final int[][] boxes = unscissored ? null : uniforms.getPassScissors(slot, fbW, fbH);
            final List<LiquidGlassUniforms.FastDraw> draws = boxes == null ? null : uniforms.fastDraws(slot, boxes);
            final WLTexture fallback = over ? runtime.getBlurredViewForRadius(radii.get(0)) : sceneView;
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.BLUR);
                UiProfiler.begin(UiProfiler.Section.COMPOSITE);
                long shaded = 0L;
                if (boxes == null) {
                    shaded = (long) fbW * fbH;
                } else {
                    for (final int[] box : boxes) {
                        shaded += (long) box[2] * box[3];
                    }
                }
                UiProfiler.compositePass(shaded);
                UiProfiler.count(UiProfiler.Counter.RENDER_PASSES, 1L);
            }
            try (final WLPass pass = WLRenderSystem.pass(GLASS_PASS_LABEL, mainTarget)) {
                pass.pipeline(over ? LiquidGlassPipelines.getGuiOverPipeline() : LiquidGlassPipelines.getGuiPipeline());
                pass.uniform("SamplerInfo", uniforms.getSamplerInfoBuffer());
                pass.uniform("CustomUniforms", uniforms.getCustomUniformsBuffer(slot));
                pass.uniform("WidgetInfo", uniforms.getWidgetInfoBuffer(slot));
                pass.uniform("BgConfig", uniforms.getBgConfigBuffer());
                pass.texture("Sampler0", fallback, WLFilter.LINEAR);
                pass.texture("Sampler6", orScene(strata.text(), fallback), WLFilter.LINEAR);
                pass.texture("Sampler7", orScene(strata.content(), fallback), WLFilter.LINEAR);
                pass.texture("Sampler8", orScene(strata.contentBlurred(), fallback), WLFilter.LINEAR);
                pass.texture("Sampler9", orScene(strata.popover(), fallback), WLFilter.LINEAR);
                pass.texture("Sampler10", orScene(strata.popoverBlurred(), fallback), WLFilter.LINEAR);
                pass.texture("Sampler11", orScene(strata.textBlurred(), fallback), WLFilter.LINEAR);
                for (int i = 0; i < BLUR_SAMPLERS.length; i++) {
                    WLTexture view = null;
                    final int widgetLevel = i - 1;
                    if (widgetLevel >= 0 && widgetLevel < radii.size()) {
                        view = runtime.getBlurredViewForRadius(radii.get(widgetLevel));
                    }
                    pass.texture(BLUR_SAMPLERS[i], view != null ? view : fallback, WLFilter.LINEAR);
                }
                if (boxes == null) {
                    pass.noScissor();
                    pass.drawFullscreenQuad();
                } else {
                    if (draws == null) {
                        for (final int[] box : boxes) {
                            pass.scissor(box[0], box[1], box[2], box[3]);
                            pass.drawFullscreenQuad();
                        }
                    } else {
                        WLUniformBuffer bound = uniforms.getCustomUniformsBuffer(slot);
                        for (final LiquidGlassUniforms.FastDraw draw : draws) {
                            if (draw.custom() != bound) {
                                bound = draw.custom();
                                pass.uniform("CustomUniforms", bound);
                            }
                            pass.scissor(draw.x(), draw.y(), draw.width(), draw.height());
                            pass.drawFullscreenQuad();
                        }
                    }
                }
            }
            if (WalksyLibConstants.DEV_BUILD) {
                UiProfiler.end(UiProfiler.Section.COMPOSITE);
            }
            runtime.markTargetWritten(area);
            markStrataWritten(runtime, compositeStrata(uniforms, slot, fbW, fbH, mainTarget, strata));
        }
    }

    private static void markStrataWritten(final LiquidGlassPrecomputeRuntime runtime, @Nullable final int[] written) {
        if (written != null) {
            runtime.markTargetWritten(written);
        }
    }

    private static int[] union(@Nullable final int[] a, @Nullable final int[] b) {
        if (a == null || b == null) {
            return null;
        }
        if (b[2] <= 0 || b[3] <= 0) {
            return a;
        }
        if (a[2] <= 0 || a[3] <= 0) {
            return b;
        }
        final int x0 = Math.min(a[0], b[0]);
        final int y0 = Math.min(a[1], b[1]);
        final int x1 = Math.max(a[0] + a[2], b[0] + b[2]);
        final int y1 = Math.max(a[1] + a[3], b[1] + b[3]);
        return new int[] {x0, y0, x1 - x0, y1 - y0};
    }

    private static WLTexture orScene(@Nullable final WLTexture view, final WLTexture scene) {
        return view != null ? view : scene;
    }

    private static int[] compositeStrata(final LiquidGlassUniforms uniforms, final int slot, final int fbW, final int fbH, final WLTexture target, final Strata strata) {
        int[] written = null;
        for (int which = 0; which < 2; which++) {
            final boolean content = which == 0;
            if (content ? !uniforms.contentCompositesAfter(slot) : !uniforms.popoverCompositesAfter(slot)) {
                continue;
            }
            final WLTexture overlay = content ? strata.content() : strata.popover();
            if (overlay == null) {
                continue;
            }
            final int[] rect = uniforms.getOverlayCompositeScissor(content, fbW, fbH);
            if (rect != null && (rect[2] <= 0 || rect[3] <= 0)) {
                continue;
            }
            WLRenderSystem.glassRuntime().compositeOverlay(overlay, target, rect);
            final int[] box = rect == null ? new int[] {0, 0, fbW, fbH} : rect;
            if (written == null) {
                written = new int[] {box[0], box[1], box[2], box[3]};
            } else {
                final int x0 = Math.min(written[0], box[0]);
                final int y0 = Math.min(written[1], box[1]);
                final int x1 = Math.max(written[0] + written[2], box[0] + box[2]);
                final int y1 = Math.max(written[1] + written[3], box[1] + box[3]);
                written = new int[] {x0, y0, x1 - x0, y1 - y0};
            }
        }
        return written;
    }
}
