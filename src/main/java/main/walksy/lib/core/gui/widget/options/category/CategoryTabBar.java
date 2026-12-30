package main.walksy.lib.core.gui.widget.options.category;
import com.mojang.blaze3d.platform.InputConstants;

import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.TextQueueMark;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.gui.widget.SearchBar;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CategoryTabBar extends WLWidget {
    static final float SMALL_SURFACE_INNER_SHADOW = 1f;
    public static final int BAR_LAYER = 19;
    public static final int HEIGHT = 26;
    private static final int HIGHLIGHT_LAYER = 20;
    private static final float TEXT_SIZE = Type.SUBHEADLINE.size();
    private static final float SEGMENT_PADDING_X = 14f;
    private static final float OUTER_PADDING_X = 6f;
    private static final float HIGHLIGHT_INSET = 3f;
    private static final float GLASS_INSET = -6.5f;
    private static final float CLICK_GLOW_RISE_SPEED = 50f;
    private static final float CLICK_GLOW_DECAY_SPEED = 10f;
    private static final float TAP_SIZE_AMOUNT = 0.35f;
    private static final float HOLD_GROW_TIME = 0.25f;
    private static final float COMPLETE_THRESHOLD = 0.99f;
    private static final float BAR_HOVER_SPEED = 14f;
    private static final float BAR_HOVER_POP = 0f;
    private static final float WIDTH_LERP_SPEED = 10f;
    private static final float MINECRAFT_SLIDE_SECONDS = 0.15f;
    private static final float DRAG_THRESHOLD = 3f;
    private static final float MOULD_BULGE = 0f;
    private static final float MOULD_SMOOTHING = 0.006f;

    private static final float LEAD_STIFFNESS = 380f;
    private static final float LEAD_DAMPING = 25f;
    private static final float TRAIL_STIFFNESS = 165f;
    private static final float TRAIL_DAMPING = 19f;
    private static final float DRAG_LEAD_STIFFNESS = 700f;
    private static final float DRAG_LEAD_DAMPING = 53f;
    private static final float DRAG_TRAIL_STIFFNESS = 260f;
    private static final float DRAG_TRAIL_DAMPING = 32.5f;
    private static final float DRAG_TRAVEL_THRESHOLD = 4f;
    private static final float DRAG_TARGET_SMOOTH = 28f;
    private static final float STRETCH_DEAD_LAG = 1.5f;
    private static final float EDGE_OVERFLOW_ALLOWANCE = 4f;
    private static final float VELOCITY_SAMPLE_WINDOW = 0.03f;
    private static final float VELOCITY_SMOOTH_SPEED = 14f;
    private static final float STRETCH_DEAD_SPEED = 80f;
    private static final float STRETCH_REF_SPEED = 900f;
    private static final float MAX_STRETCH = 11f;
    private static final float MIN_HEIGHT_SCALE = 0.82f;
    private static final float EDGE_STRETCH_MAX = 10f;
    private static final float EDGE_STRETCH_REACH = 40f;
    private static final float EDGE_STRETCH_SPEED = 18f;
    private static final float DRAG_SHRINK = 0.35f;
    private static final float DRAG_SHRINK_SPEED = 5f;
    private static final float SIZE_RISE_SPEED = 16f;
    private static final float BLOB_HEIGHT_SCALE = 0.9f;


    private static final float BLOB_BEVEL = 5.6f;
    private static final float BLOB_TEXT_WARP = 0.5f;
    private static final float BLOB_LENS_BAND = 9f;
    private static final float BLOB_LENS_FACTOR = 2.1f;
    private static final float BLOB_LENS_SHIFT = 2f;
    private static final float BLOB_DISPERSION = 20f;


    private static final float CAP_HEIGHT_RATIO = 0.59043f;
    private final List<Category> categories;
    private final Consumer<Category> onSelect;
    private final Supplier<Category> selectedSupplier;
    private boolean solidAccent;
    private final float uiScale;
    private final GlassStyle barStyle;
    private final GlassStyle mouldStyle;
    private final GlassStyle restStyle;
    private final GlassStyle hoverStyle;
    private final float[] segmentX;
    private final float[] segmentW;
    private Spring1D followerX;
    private Spring1D trailX;
    private boolean pressed;
    private double pressX;
    private boolean minecraftDragging;
    private float prevMouseX;
    private boolean mouseTracked;
    private float velocityWindowTime;
    private float velocityWindowDelta;
    private float sampleVelocity;
    private float velocitySmoothed;
    private float dragTravel;
    private float dragTargetX = Float.NaN;
    private float clickGlow;
    private float materialAmount;
    private boolean completing;
    private float earnedSize;
    private float pressHoldTime;
    private float sizeAmount;
    private float smoothedBaseW;
    private float barHoverAnim;
    private int prevSelected = Integer.MIN_VALUE;
    private int slideTarget = -1;
    private float slideStartX;
    private float slideStartWidth;
    private float slideElapsed = MINECRAFT_SLIDE_SECONDS;
    private int fixedWidth = -1;
    private float dragShrink;
    private float edgeStretch;

    private final PopoverHost activePopover;

    private static int LABEL_COLOR() {
        return Theme.get().label();
    }

    private static float BLOB_OUTLINE_WIDTH() {
        return Theme.get().outlineWidth() * 0.5f;
    }

    private static final class Spring1D {
        private static final float MAX_STEP = 1f / 240f;
        float value;
        float velocity;

        Spring1D(final float initial) {
            this.value = initial;
        }

        void step(final float target, final float stiffness, final float damping, final float dt) {
            if (UiStyle.minecraft()) {
                this.value = target;
                this.velocity = 0f;
                return;
            }
            if (dt <= 0f) {
                return;
            }
            final int steps = (int) Math.ceil(dt / MAX_STEP);
            final float h = dt / steps;
            for (int i = 0; i < steps; i++) {
                final float accel = (target - this.value) * stiffness - this.velocity * damping;
                this.velocity += accel * h;
                this.value += this.velocity * h;
            }
        }
}

    public static GlassStyle barStyle() {
        return LiquidKnob.bevelKnobStyle(BAR_LAYER)
            .refractionReach(SearchBar.DEEP_LENS_REACH)
            .lensFold(SearchBar.DEEP_LENS_FOLD)
            .refractionDispersion(0f)
            .softLens(true)
            .bakesText(false)
            .labelled();
    }

    public CategoryTabBar(final List<Category> categories, final Consumer<Category> onSelect, final Supplier<Category> selectedSupplier, final PopoverHost activePopover, final int x, final int y, final int height) {
        super(x, y, 1, height);
        this.categories = categories;
        this.onSelect = onSelect;
        this.selectedSupplier = selectedSupplier;
        this.activePopover = activePopover;
        this.uiScale = WLScreen.uiScaleFactor();
        this.barStyle = barStyle();
        this.mouldStyle = this.barStyle.copy().smoothing(MOULD_SMOOTHING);
        this.restStyle = new GlassStyle()
            .blurRadius(LiquidGlassConstants.BLUR_CLEAR)
            .refractionStrength(0f)
            .refractionThickness(0f)
            .refractionFactor(1f)
            .refractionDispersion(0f)
            .shadow(0f, 0f, 0f, 0f)
            .shadowColor(Theme.get().shadowColor(), 0f)
            .bevel(0f)
            .lensFold(0f)
            .layer(HIGHLIGHT_LAYER)
            .tint(Theme.get().fillColor(), Theme.get().fillSecondary())
            .opacity(1f)
            .refractionStrength(0f)
            .fresnelRange(0f)
            .fresnelHardness(0f)
            .fresnelFactor(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .glareFactor(0f)
            .brightEdge(0f)
            .edgeDarken(Theme.get().edgeDarkenColor(), 0f)
            .rimLight(Theme.get().rimLightColor(), 0f)
            .innerShadow(0f)
            .outline(BLOB_OUTLINE_WIDTH(), Theme.get().shadowColor(), 0f);
        this.hoverStyle = SearchBar.barStyle(HIGHLIGHT_LAYER)
            .bevel(BLOB_BEVEL)
            .refractionStrength(1f)
            .refractionThickness(BLOB_LENS_BAND)
            .refractionFactor(BLOB_LENS_FACTOR)
            .refractionDispersion(BLOB_DISPERSION)
            .wideFringe(true)
            .refractionReach(0f)
            .refractionShift(BLOB_LENS_SHIFT);
        this.segmentX = new float[categories.size()];
        this.segmentW = new float[categories.size()];
        this.layoutSegments();
    }

    public CategoryTabBar fixedWidth(final int width) {
        this.fixedWidth = width;
        this.layoutSegments();
        return this;
    }

    public CategoryTabBar layers(final int barLayer) {
        this.barStyle.layer(barLayer).appearanceAs(BAR_LAYER);
        this.mouldStyle.layer(barLayer).appearanceAs(BAR_LAYER);
        this.restStyle.layer(barLayer + 1).appearanceAs(HIGHLIGHT_LAYER);
        this.hoverStyle.layer(barLayer + 1).appearanceAs(HIGHLIGHT_LAYER);
        return this;
    }

    public CategoryTabBar solidAccent(final boolean value) {
        this.solidAccent = value;
        return this;
    }

    public void extractInlineLabels(final WLGraphics2D graphics) {
        final float alpha = Math.max(0f, Math.min(1f, this.getAlpha()));
        if (alpha > 0.001f) {
            this.extractLabels(graphics, alpha);
        }
    }

    public void place(final int x, final int y) {
        if (this.getX() == x && this.getY() == y) {
            return;
        }
        this.setX(x);
        this.setY(y);
        this.layoutSegments();
    }

    public boolean matches(final List<Category> categories, final int x, final int y, final int height) {
        return this.categories.equals(categories) && this.getX() == x && this.getY() == y && this.getHeight() == height && this.uiScale == WLScreen.uiScaleFactor();
    }

    public static float measureWidth(final List<Category> categories) {
        final float uiScale = WLScreen.uiScaleFactor();
        final float size = TEXT_SIZE * uiScale;
        float total = OUTER_PADDING_X * uiScale * 2f;
        for (final Category category : categories) {
            total += Fonts.SFPRO_DISPLAY_MEDIUM.width(category.name(), size) + SEGMENT_PADDING_X * 2f * uiScale;
        }
        return total;
    }

    private void layoutSegments() {
        if (this.fixedWidth > 0 && !this.categories.isEmpty()) {
            final float pad = OUTER_PADDING_X * this.uiScale;
            final float segW = (this.fixedWidth - pad * 2f) / this.categories.size();
            for (int i = 0; i < this.categories.size(); i++) {
                this.segmentX[i] = this.getX() + pad + segW * i;
                this.segmentW[i] = segW;
            }
            this.setWidth(this.fixedWidth);
            return;
        }
        final float size = TEXT_SIZE * this.uiScale;
        float cursor = this.getX() + OUTER_PADDING_X * this.uiScale;
        for (int i = 0; i < this.categories.size(); i++) {
            final float textWidth = Fonts.SFPRO_DISPLAY_MEDIUM.width(this.categories.get(i).name(), size);
            final float segW = textWidth + SEGMENT_PADDING_X * 2f * this.uiScale;
            this.segmentX[i] = cursor;
            this.segmentW[i] = segW;
            cursor += segW;
        }
        cursor += OUTER_PADDING_X * this.uiScale;
        this.setWidth(Math.round(cursor - this.getX()));
    }

    private void slideMinecraftHighlight(final int mouseX, final float center, final float dt) {
        if (this.pressed && Math.abs(mouseX - this.pressX) >= DRAG_THRESHOLD * this.uiScale) {
            this.minecraftDragging = true;
        }
        final int target = this.minecraftDragging ? this.nearestSegmentIndex(mouseX) : this.prevSelected;
        if (target != this.slideTarget) {
            this.slideTarget = target;
            this.slideStartX = this.followerX.value;
            this.slideStartWidth = this.smoothedBaseW;
            this.slideElapsed = 0f;
        }
        this.slideElapsed = Math.min(MINECRAFT_SLIDE_SECONDS, this.slideElapsed + dt);
        final float remaining = 1f - this.slideElapsed / MINECRAFT_SLIDE_SECONDS;
        final float weight = remaining * remaining * remaining;
        this.followerX.velocity = 0f;
        this.smoothedBaseW = this.segmentW[target] + (this.slideStartWidth - this.segmentW[target]) * weight;
        if (this.minecraftDragging) {
            final float margin = OUTER_PADDING_X * this.uiScale + this.smoothedBaseW / 2f;
            this.followerX.value = MathUtils.clamp((float) mouseX, this.getX() + margin, this.getX() + this.getWidth() - margin);
        } else {
            this.followerX.value = center + (this.slideStartX - center) * weight;
        }
        // Keep the pixelated highlight rectangular by eliminating spring lag.
        this.trailX.value = this.followerX.value;
        this.trailX.velocity = 0f;
    }

    private int selectedIndex() {
        final Category selected = this.selectedSupplier == null ? null : this.selectedSupplier.get();
        return this.categories.indexOf(selected);
    }

    private int segmentAt(final double mouseX, final double mouseY) {
        if (!this.isMouseOver(mouseX, mouseY)) {
            return -1;
        }
        for (int i = 0; i < this.segmentX.length; i++) {
            if (mouseX >= this.segmentX[i] && mouseX < this.segmentX[i] + this.segmentW[i]) {
                return i;
            }
        }
        return -1;
    }

    private int nearestSegmentIndex(final double mouseX) {
        int best = 0;
        float bestDist = Float.MAX_VALUE;
        for (int i = 0; i < this.segmentX.length; i++) {
            final float center = this.segmentX[i] + this.segmentW[i] / 2f;
            final float dist = Math.abs((float) mouseX - center);
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        float dt = WLRenderSystem.frameDeltaSeconds();
        if (!Float.isFinite(dt) || dt < 0f) {
            dt = 0f;
        }
        final float alpha = Math.max(0f, Math.min(1f, this.getAlpha()));
        if (alpha <= 0.001f) {
            return;
        }
        final boolean blockedByPopover = this.activePopover != null && this.activePopover.containsPoint(mouseX, mouseY);
        WLRenderSystem.cursors().requestIf(!blockedByPopover && this.segmentAt(mouseX, mouseY) >= 0, Cursors.Cursor.POINTER);
        final boolean overBar = this.pressed || (!blockedByPopover && this.isMouseOver(mouseX, mouseY));
        this.barHoverAnim = MathUtils.approach(this.barHoverAnim, overBar ? 1f : 0f, BAR_HOVER_SPEED, dt);
        final float barPop = this.barHoverAnim * BAR_HOVER_POP * this.uiScale;
        graphics.glass()
            .dimensions(this.getX() - barPop, this.getY() - barPop, this.getWidth() + barPop * 2f, this.getHeight() + barPop * 2f)
            .cornerRadius(this.getHeight() / 2f + barPop)
            .style(this.barStyle.scaled(this.uiScale).refractionThickness(GlassStyle.centreLensBand(graphics.pose(), this.getHeight() + barPop * 2f, LiquidGlassConstants.HOVER_SCALE_PX * this.barHoverAnim)).opacity(alpha))
            .hover(this.barHoverAnim)
            .extract();
        final float mouseDelta = this.mouseTracked ? mouseX - this.prevMouseX : 0f;
        this.prevMouseX = mouseX;
        this.mouseTracked = true;
        final boolean dragging = this.pressed && !UiStyle.minecraft();
        this.velocityWindowTime += dt;
        this.velocityWindowDelta += mouseDelta;
        if (dragging) {
            this.dragTravel += Math.abs(mouseDelta);
        }
        if (this.velocityWindowTime >= VELOCITY_SAMPLE_WINDOW) {
            this.sampleVelocity = this.velocityWindowDelta / this.velocityWindowTime;
            this.velocityWindowTime = 0f;
            this.velocityWindowDelta = 0f;
        }
        this.velocitySmoothed = MathUtils.approach(this.velocitySmoothed, dragging ? this.sampleVelocity : 0f, VELOCITY_SMOOTH_SPEED, dt);
        final int selected = this.selectedIndex();
        this.prevSelected = selected;
        final int target = dragging ? this.nearestSegmentIndex(mouseX) : selected;
        if (target >= 0) {
            final float segCenter = this.segmentX[target] + this.segmentW[target] / 2f;
            final float pointerX = Math.max(this.getX(), Math.min(this.getX() + this.getWidth(), (float) mouseX));
            if (dragging) {
                this.dragTargetX = Float.isNaN(this.dragTargetX) ? pointerX : MathUtils.approach(this.dragTargetX, pointerX, DRAG_TARGET_SMOOTH, dt);
            } else {
                this.dragTargetX = Float.NaN;
            }
            final float desiredCenter = dragging ? this.dragTargetX : segCenter;
            if (this.followerX == null) {
                this.followerX = new Spring1D(desiredCenter);
                this.trailX = new Spring1D(desiredCenter);
                this.smoothedBaseW = this.segmentW[target];
            }
            if (UiStyle.minecraft()) {
                this.slideMinecraftHighlight(mouseX, segCenter, dt);
            } else {
                final boolean sliding = dragging && this.dragTravel > DRAG_TRAVEL_THRESHOLD * this.uiScale;
                this.followerX.step(desiredCenter, sliding ? DRAG_LEAD_STIFFNESS : LEAD_STIFFNESS, sliding ? DRAG_LEAD_DAMPING : LEAD_DAMPING, dt);
                this.trailX.step(this.followerX.value, sliding ? DRAG_TRAIL_STIFFNESS : TRAIL_STIFFNESS, sliding ? DRAG_TRAIL_DAMPING : TRAIL_DAMPING, dt);
                this.smoothedBaseW = MathUtils.approach(this.smoothedBaseW, this.segmentW[target], WIDTH_LERP_SPEED, dt);
            }
            if (dragging) {
                this.completing = true;
            }
            final float glassTarget = dragging || this.completing ? 1f : 0f;
            final float glowSpeed = glassTarget > this.clickGlow ? CLICK_GLOW_RISE_SPEED : CLICK_GLOW_DECAY_SPEED;
            this.clickGlow = MathUtils.approach(this.clickGlow, glassTarget, glowSpeed, dt);
            this.materialAmount = this.clickGlow;
            this.pressHoldTime = dragging ? this.pressHoldTime + dt : 0f;
            if (dragging) {
                final float holdT = Math.min(1f, this.pressHoldTime / HOLD_GROW_TIME);
                this.earnedSize = TAP_SIZE_AMOUNT + (1f - TAP_SIZE_AMOUNT) * holdT;
            }
            final float sizeTarget = dragging || this.completing ? this.earnedSize : 0f;
            final float sizeSpeed = sizeTarget > this.sizeAmount ? SIZE_RISE_SPEED : CLICK_GLOW_DECAY_SPEED;
            this.sizeAmount = MathUtils.approach(this.sizeAmount, sizeTarget, sizeSpeed, dt);
            if (this.completing && !dragging && this.clickGlow >= COMPLETE_THRESHOLD && this.sizeAmount >= this.earnedSize * COMPLETE_THRESHOLD) {
                this.completing = false;
            }
            if (!Float.isFinite(this.followerX.value) || !Float.isFinite(this.trailX.value)) {
                this.followerX = new Spring1D(desiredCenter);
                this.trailX = new Spring1D(desiredCenter);
            }
            final float speed = dragging ? Math.max(Math.abs(this.velocitySmoothed), Math.abs(this.followerX.velocity)) : Math.abs(this.followerX.velocity);
            final float fast = Math.max(0f, speed - STRETCH_DEAD_SPEED * this.uiScale) / (STRETCH_REF_SPEED * this.uiScale);
            final float lag = this.followerX.value - this.trailX.value;
            final float maxStretch = MAX_STRETCH * this.uiScale;
            final float shownLag = Math.max(0f, Math.abs(lag) - STRETCH_DEAD_LAG * this.uiScale);
            final float stretch = maxStretch * shownLag / (maxStretch + shownLag);
            final float shrinkTarget = dragging ? fast / (1f + fast) : 0f;
            this.dragShrink = MathUtils.approach(this.dragShrink, shrinkTarget, DRAG_SHRINK_SPEED, dt);
            final float shownSize = this.sizeAmount * (1f - DRAG_SHRINK * this.dragShrink);
            final float inset = (HIGHLIGHT_INSET + (GLASS_INSET - HIGHLIGHT_INSET) * shownSize) * this.uiScale;
            final float baseW = this.smoothedBaseW - inset * 2f;
            final float baseH = (this.getHeight() - inset * 2f) * BLOB_HEIGHT_SCALE;
            final float pastLeft = dragging ? Math.max(0f, this.getX() - mouseX) : 0f;
            final float pastRight = dragging ? Math.max(0f, mouseX - (this.getX() + this.getWidth())) : 0f;
            final float past = pastRight > 0f ? pastRight : -pastLeft;
            final float pull = Math.abs(past) / (EDGE_STRETCH_REACH * this.uiScale);
            final float edgeTarget = Math.signum(past) * EDGE_STRETCH_MAX * this.uiScale * (pull / (1f + pull));
            this.edgeStretch = MathUtils.approach(this.edgeStretch, edgeTarget, EDGE_STRETCH_SPEED, dt);
            final float w = baseW + stretch + Math.abs(this.edgeStretch);
            final float heightScale = Math.max(MIN_HEIGHT_SCALE, baseW / w);
            final float h = baseH * heightScale;
            final float cx = this.followerX.value - Math.signum(lag) * stretch / 2f;
            final float cy = this.getY() + this.getHeight() / 2f;
            float x0 = cx - w / 2f;
            final float y0 = cy - h / 2f;
            final float overflow = EDGE_OVERFLOW_ALLOWANCE * this.uiScale;
            final float barLeft = this.getX() - overflow - Math.max(0f, -this.edgeStretch);
            final float barRight = this.getX() + this.getWidth() + overflow + Math.max(0f, this.edgeStretch);
            x0 = Math.max(barLeft, Math.min(x0, barRight - w));
            GlassStyle blended = GlassStyle.lerp(this.restStyle, this.hoverStyle, this.materialAmount);
            final float reachGateStart = 0.85f;
            final float reachEase = this.materialAmount <= reachGateStart ? 0f : (this.materialAmount - reachGateStart) / (1f - reachGateStart);
            blended.refractionReach(this.hoverStyle.getRefractionReach() * reachEase);
            blended.refractionShift(this.hoverStyle.getRefractionShift() * reachEase);
            final float lensEase = this.sizeAmount * this.sizeAmount * this.sizeAmount;
            blended.refractionStrength(this.hoverStyle.getRefStrength() * lensEase);
            blended.refractionFactor(1f + (this.hoverStyle.getRefFactor() - 1f) * lensEase);
            blended.refractionDispersion(this.hoverStyle.getRefDispersion() * lensEase);
            blended.textRefract(dragging ? 1f : 0f);
            blended.holdText(true);
            blended.textWarp(BLOB_TEXT_WARP * lensEase);
            blended.textTint(Theme.get().accentRgb(), 1f);
            blended = blended.scaled(this.uiScale).opacity(blended.getOpacity() * alpha);
            blended.refractionThickness(this.hoverStyle.getRefThickness() * this.uiScale * lensEase);
            blended.bevel(this.hoverStyle.getBevelHeight() * this.uiScale * reachEase);
            final float bulge = this.mouldBulgePx();
            if (bulge > 0.01f) {
                final float mh = this.getHeight() + bulge * 2f;
                graphics.glass()
                    .dimensions(x0, cy - mh / 2f, w, mh)
                    .cornerRadius(mh / 2f)
                    .style(this.mouldStyle.scaled(this.uiScale).opacity(alpha))
                    .hover(this.barHoverAnim)
                    .extract();
            }
            graphics.glass().dimensions(x0, y0, w, h).cornerRadius(h / 2f).style(blended).extract();
        }
    }

    public void extractEarlyText(final WLGraphics2D graphics) {
        final float alpha = Math.max(0f, Math.min(1f, this.getAlpha()));
        if (alpha <= 0.001f) {
            return;
        }
        final TextQueueMark mark = WLRenderSystem.textMark();
        this.extractLabels(graphics, alpha);
        WLRenderSystem.markEarlyText(mark);
    }

    private void extractLabels(final WLGraphics2D graphics, final float alpha) {
        final float size = TEXT_SIZE * this.uiScale;
        final float capHeight = size * CAP_HEIGHT_RATIO;
        final float centerY = this.getY() + this.getHeight() / 2f;
        final float top = Fonts.SFPRO_DISPLAY_MEDIUM.topForBaseline(centerY + capHeight * 0.5f, size);
        final int selected = this.solidAccent ? this.selectedIndex() : -1;
        for (int i = 0; i < this.categories.size(); i++) {
            final String name = this.categories.get(i).name();
            final float textWidth = Fonts.SFPRO_DISPLAY_MEDIUM.width(name, size);
            final float textX = this.segmentX[i] + (this.segmentW[i] - textWidth) / 2f;
            final int color = i == selected ? Theme.get().accent() : LABEL_COLOR();
            Fonts.SFPRO_DISPLAY_MEDIUM.extractUnshadowed(graphics, name, textX, top, size, ColorUtils.withAlpha(color, alpha));
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !this.isMouseOver(event.x(), event.y())) {
            return false;
        }
        this.pressed = true;
        this.pressX = event.x();
        this.dragTravel = 0f;
        this.dragTargetX = Float.NaN;
        return true;
    }

    @Override
    public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY) {
        return this.pressed;
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (!this.pressed) {
            return false;
        }
        this.pressed = false;
        if (this.minecraftDragging) {
            this.minecraftDragging = false;
            // Settle from the pointer even when returning to the same tab.
            this.slideTarget = -1;
        }
        if (!this.isMouseOver(event.x(), event.y())) {
            return true;
        }
        final int landed = this.nearestSegmentIndex(event.x());
        if (this.onSelect != null) {
            this.onSelect.accept(this.categories.get(landed));
        }
        return true;
    }

    private float mouldBulgePx() {
        return MOULD_BULGE * this.uiScale * this.sizeAmount;
    }
}
