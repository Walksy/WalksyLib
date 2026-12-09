package main.walksy.lib.core.gui.widget.options.control;

import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.util.Mth;

public final class LiquidKnob {
    private static final float GLASS_BAND_PIXELS = 3.5f;
    public static final int GLASS_BLUR = 0;
    private static final float KNOB_LENS_REACH = 0.30f;
    private static final float KNOB_LENS_BAND = 2f;
    private static final float KNOB_LENS_FACTOR = 1.6f;
    private static final float KNOB_LENS_DISPERSION = 10f;
    private static final float GLASS_BEVEL_PER_BAND = 0.34f;
    private static final int GLASS_RING_COLOR = 0xFFFFFF;
    private static final float LIGHT_TOP_RING = 0.21f;
    private static final float DARK_TOP_RING = 0.19f;
    private static final float LIGHT_TOP_GLOW = 0.07f;
    private static final float DARK_TOP_GLOW = 0.06f;
    private static final float LIGHT_BOTTOM_RING = 0.21f;
    private static final float DARK_BOTTOM_RING = 0.14f;
    private static final float LIGHT_BOTTOM_GLOW = 0.08f;
    private static final float DARK_BOTTOM_GLOW = 0.06f;
    private static final float LIGHT_OUTLINE_TOP = 0.45f;
    private static final float LIGHT_OUTLINE_BOTTOM = 1.0f;
    private static final float DARK_OUTLINE_TOP = 0.45f;
    private static final float DARK_OUTLINE_BOTTOM = 0.6f;
    private static final float GLOW_BAND_PIXELS = 10f;
    public static final int PANEL_RING_COLOR = 0xFFFFFF;
    public static final float PANEL_RING = 0.22f;
    private static final float GLASS_REFRACTION_FACTOR = 1.5f;
    private static final float GLASS_SHINE = 30f;
    private static final float GLASS_SHINE_TIGHTNESS = 30f;
    private static final float GLASS_OUTLINE_WIDTH = 1f;
    private static final int GLASS_OUTLINE_COLOR = 0x000000;
    static final float DRAG_STIFFNESS = 300f;
    static final float DRAG_DAMPING = 34.6f;
    static final float SETTLE_STIFFNESS = 120f;
    static final float SETTLE_DAMPING = 15f;
    private static final float STRETCH_STIFFNESS = 150f;
    private static final float STRETCH_DAMPING = 9f;
    private static final float STRETCH_PER_VELOCITY = 0.035f;
    private static final float MAX_KNOB_STRETCH = 4f;
    private static final float MIN_HEIGHT_SCALE = 0.8f;
    private static final float DISABLED_MIX = 0.5f;
    static final float MATERIAL_IN_SPEED = 40f;
    static final float MATERIAL_OUT_SPEED = 12f;
    static final float MELT_BLEND_SPAN = 0.4f;
    private static final float CLEAR_LENS_DELAY = 0.05f;
    static final float SIZE_STIFFNESS = 400f;
    static final float SIZE_DAMPING = 20f;
    static final float SIZE_FOLLOW_SPEED = 40f;
    static final float REACH_GATE_START = 0.85f;
    private final Spring1D posSpring;
    private final Spring1D stretchSpring = new Spring1D(0f);
    private float materialAmount;
    private final Spring1D sizeSpring = new Spring1D(0f);
    private final float uiScale;
    private final float widthRatio;
    private float restWidthRatio;
    private final GlassStyle restStyle;
    private final GlassStyle glassStyle;
    private final long fadeKey;
    private float availFade = 1f;
    private ToggleMotion motion = ToggleMotion.DEFAULT;
    private boolean clearsWhenPressed;
    private boolean pressActive;
    private float pressSeconds;
    private boolean clearLens;

    public static int ACCENT_COLOR() {
        return Theme.get().accentRgb();
    }

    public void setAvailability(final float amount) {
        this.availFade = Math.max(0f, Math.min(1f, amount));
    }

    static GlassStyle dimmed(final GlassStyle style, final float availFade) {
        if (availFade >= 0.999f) {
            return style;
        }
        final GlassStyle flat = GlassStyle.inactive(style);
        flat.tint(ColorUtils.lerpColor(flat.getTintColor(), Theme.get().trackFillSolid(), DISABLED_MIX), Math.max(flat.getTintAlpha(), Theme.tintAlpha(Theme.SURFACE_OPACITY)));
        final GlassStyle blend = availFade <= 0.001f ? flat : GlassStyle.lerp(flat, style, availFade);
        blend.layer(style.getLayer());
        if (style.hasFadeKey()) {
            blend.fadeKey(style.getFadeKey());
        }
        return blend;
    }

    static final class Spring1D {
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
            int steps = (int) Math.ceil(dt / MAX_STEP);
            float h = dt / steps;
            for (int i = 0; i < steps; i++) {
                final float accel = (target - this.value) * stiffness - this.velocity * damping;
                this.velocity += accel * h;
                this.value += this.velocity * h;
            }
        }
}

    public static int knobLayer() {
        return ControlLayers.KNOB;
    }

    public LiquidKnob(final float initial01, final float widthRatio, final float uiScale, final long fadeKey) {
        this(initial01, widthRatio, uiScale, fadeKey, ControlLayers.KNOB);
    }

    public LiquidKnob(final float initial01, final float widthRatio, final float uiScale, final long fadeKey, final int knobLayer) {
        this(initial01, widthRatio, uiScale, fadeKey, knobLayer, false);
    }

    public LiquidKnob(final float initial01, final float widthRatio, final float uiScale, final long fadeKey, final int knobLayer, final boolean overAccent) {
        this.posSpring = new Spring1D(initial01);
        this.widthRatio = widthRatio;
        this.restWidthRatio = widthRatio;
        this.uiScale = uiScale;
        this.fadeKey = fadeKey;
        this.restStyle = restKnobStyle(knobLayer);
        this.glassStyle = lensedKnobStyle(knobLayer);
    }

    public LiquidKnob motion(final ToggleMotion motion) {
        this.motion = motion == null ? ToggleMotion.DEFAULT : motion;
        return this;
    }

    LiquidKnob clearsWhenPressed() {
        this.clearsWhenPressed = true;
        return this;
    }

    LiquidKnob restWidthRatio(final float ratio) {
        this.restWidthRatio = ratio;
        return this;
    }

    static GlassStyle restKnobStyle(final int knobLayer) {
        return new GlassStyle()
            .layer(knobLayer)
            .blurRadius(LiquidGlassConstants.BLUR_CLEAR)
            .tint(Theme.get().knobBody(), 1.25f)
            .refractionStrength(0f)
            .refractionThickness(0f)
            .refractionFactor(1f)
            .refractionDispersion(0f)
            .refractionReach(0f)
            .fresnelRange(0f)
            .fresnelHardness(0f)
            .fresnelFactor(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .brightEdge(0f)
            .sideDarken(0x000000, 0f)
            .rimLight(Theme.get().rimLightColor(), 0f)
            .innerShadow(0f)
            .outlineDirectional(Theme.get().outlineWidth(), Theme.get().shadowColor(), 0f, 0f, 0f, 0f);
    }

    static GlassStyle glassKnobStyle(final int knobLayer) {
        return lensedKnobStyle(knobLayer)
            .tint(Theme.get().controlTint(), Theme.get().controlTintAlpha());
    }

    public static GlassStyle bevelKnobStyle(final int knobLayer) {
        final float perPixel = Math.max(1f, DevicePixels.perLogicalY());
        final float band = GLASS_BAND_PIXELS / perPixel;
        final boolean dark = Theme.get().isDark();
        return new GlassStyle()
            .layer(knobLayer)
            .blurRadius(GLASS_BLUR)
            .tint(Theme.get().controlGlassTint(), Theme.get().controlGlassAlpha())
            .bevel(band * GLASS_BEVEL_PER_BAND)
            .refractionThickness(band)
            .refractionFactor(GLASS_REFRACTION_FACTOR)
            .refractionDispersion(0f)
            .refractionShift(0f)
            .fresnelRange(0f)
            .fresnelFactor(GLASS_SHINE)
            .fresnelHardness(GLASS_SHINE_TIGHTNESS)
            .glareRange(0f)
            .glareHardness(0f)
            .edgeDarken(0f)
            .innerShadow(0f)
            .brightEdge(0f)
            .innerRim(GLASS_RING_COLOR, dark ? DARK_TOP_RING : LIGHT_TOP_RING, false)
            .edgeProfile(GLOW_BAND_PIXELS / perPixel, dark ? DARK_TOP_GLOW : LIGHT_TOP_GLOW, dark ? DARK_BOTTOM_RING : LIGHT_BOTTOM_RING, dark ? DARK_BOTTOM_GLOW : LIGHT_BOTTOM_GLOW, dark ? DARK_OUTLINE_TOP : LIGHT_OUTLINE_TOP, dark ? DARK_OUTLINE_BOTTOM : LIGHT_OUTLINE_BOTTOM)
            .outlineWithShadow(GLASS_OUTLINE_WIDTH, GLASS_OUTLINE_COLOR, Theme.get().glassOutlineAlpha(), LiquidGlassConstants.GLASS_SHADOW_ALPHA, LiquidGlassConstants.GLASS_SHADOW_EXPAND, LiquidGlassConstants.GLASS_SHADOW_OFFSET_Y)
            .themed();
    }

    public static GlassStyle lensedKnobStyle(final int knobLayer) {
        return bevelKnobStyle(knobLayer)
            .tint(Theme.get().knobBody(), 0f)
            .innerShadow(Theme.get().innerShadow())
            .refractionReach(KNOB_LENS_REACH)
            .refractionThickness(KNOB_LENS_BAND)
            .bevel(KNOB_LENS_BAND * GLASS_BEVEL_PER_BAND)
            .refractionFactor(KNOB_LENS_FACTOR)
            .refractionDispersion(KNOB_LENS_DISPERSION)
            .lensFold(1f);
    }

    public static GlassStyle lensKnobStyle(final int knobLayer) {
        return new GlassStyle()
            .layer(knobLayer)
            .blurRadius(LiquidGlassConstants.BLUR_CLEAR)
            .tint(Theme.get().knobBody(), 0f)
            .bevel(0f)
            .refractionReach(0.30f)
            .refractionThickness(2f)
            .refractionFactor(1.6f)
            .refractionDispersion(10f)
            .fresnelRange(0f)
            .fresnelFactor(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .lensFold(1f)
            .refractionShift(0f)
            .edgeDarken(0f)
            .brightEdge(LiquidGlassConstants.KNOB_BRIGHT_EDGE)
            .sideDarken(0x000000, 0f)
            .rimLight(Theme.get().rimLightColor(), 0f)
            .standardShadowDirectional(Theme.get().outlineWidth(), Theme.get().shadowColor(), Theme.get().outlineAlpha())
            .themed();
    }

    public static GlassStyle toggleBevelKnobStyle(final int knobLayer) {
        return lensedKnobStyle(knobLayer);
    }

    public static GlassStyle grayTrackStyle() {
        return new GlassStyle()
            .layer(ControlLayers.BASE)
            .blurRadius(LiquidGlassConstants.BLUR_CLEAR)
            .tint(Theme.get().trackFill(), Theme.get().trackFillAlpha())
            .refractionStrength(0f)
            .refractionThickness(0f)
            .refractionFactor(1f)
            .refractionDispersion(0f)
            .fresnelRange(0f)
            .fresnelHardness(0f)
            .fresnelFactor(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .edgeDarken(0f)
            .brightEdge(0f)
            .rimLight(Theme.get().rimLightColor(), 0f)
            .shadow(0f, 0f, 0f, 0f)
            .shadowColor(Theme.get().shadowColor(), 0f);
    }

    public static GlassStyle accentFillStyle() {
        return grayTrackStyle()
            .layer(ControlLayers.FILL)
            .tint(ACCENT_COLOR(), 1.25f)
            .shadow(0f, 0f, 0f, 0f)
            .shadowColor(Theme.get().shadowColor(), 0f);
    }

    public float position01() {
        return this.posSpring.value;
    }

    float springValue() {
        return this.posSpring.value;
    }

    float springVelocity() {
        return this.posSpring.velocity;
    }

    void seedSpring(final float value, final float velocity) {
        this.posSpring.value = value;
        this.posSpring.velocity = velocity;
    }

    void settle() {
        this.materialAmount = 0f;
        this.sizeSpring.value = 0f;
        this.sizeSpring.velocity = 0f;
        this.stretchSpring.value = 0f;
        this.stretchSpring.velocity = 0f;
        this.pressActive = false;
        this.pressSeconds = 0f;
        this.clearLens = false;
    }

    private void trackClearLens(final boolean pressed, final float dt) {
        if (!this.clearsWhenPressed) {
            return;
        }
        if (pressed) {
            this.pressActive = true;
        }
        if (!this.pressActive) {
            return;
        }
        this.pressSeconds += dt;
        if (this.pressSeconds >= CLEAR_LENS_DELAY) {
            this.clearLens = true;
        }
        if (!pressed && this.materialAmount <= 0.001f) {
            this.pressActive = false;
            this.pressSeconds = 0f;
            this.clearLens = false;
        }
    }

    public void extract(final WLGraphics2D graphics, float dt, final float target01, final boolean pressed, final boolean dragging, final float travelMin, final float travelMax, final float centerY, final float restH, final float pressH, final float alpha) {
        final ToggleMotion m = this.motion;
        if (!Float.isFinite(dt) || dt < 0f) {
            dt = 0f;
        }
        this.posSpring.step(target01, dragging ? m.dragStiffness : m.settleStiffness, dragging ? m.dragDamping : m.settleDamping, dt);
        if (!Float.isFinite(this.posSpring.value)) {
            this.posSpring.value = target01;
            this.posSpring.velocity = 0f;
        }
        final float slideGlass = MathUtils.clamp(Math.abs(this.posSpring.value - target01) / MELT_BLEND_SPAN, 0f, 1f);
        final float materialTarget = UiStyle.minecraft() ? 0f : pressed ? 1f : slideGlass;
        this.materialAmount = MathUtils.approach(this.materialAmount, materialTarget, materialTarget > this.materialAmount ? m.materialIn : m.materialOut, dt);
        this.trackClearLens(pressed, dt);
        if (pressed) {
            this.sizeSpring.step(this.materialAmount, m.sizeStiffness, m.sizeDamping, dt);
        } else if (m.springRelease) {
            this.sizeSpring.step(this.materialAmount, m.releaseStiffness, m.releaseDamping, dt);
        } else {
            this.sizeSpring.value = MathUtils.approach(this.sizeSpring.value, this.materialAmount, m.sizeFollow, dt);
            this.sizeSpring.velocity = 0f;
        }
        if (!Float.isFinite(this.sizeSpring.value)) {
            this.sizeSpring.value = this.materialAmount;
            this.sizeSpring.velocity = 0f;
        }
        final float sizeAmount = Math.max(0f, Math.min(1.25f, this.sizeSpring.value));
        final float travelPx = travelMax - travelMin;
        final float speedPx = Math.abs(this.posSpring.velocity) * travelPx;
        final float stretchTarget = Math.min(m.maxStretch * this.uiScale, speedPx * m.stretchPerVelocity);
        this.stretchSpring.step(stretchTarget, m.stretchStiffness, m.stretchDamping, dt);
        if (!Float.isFinite(this.stretchSpring.value)) {
            this.stretchSpring.value = 0f;
            this.stretchSpring.velocity = 0f;
        } else {
            this.stretchSpring.value = Math.min(this.stretchSpring.value, m.maxStretch * 1.5f * this.uiScale);
        }
        final float stretch = Math.max(0f, this.stretchSpring.value);
        final float baseH = restH + (pressH - restH) * sizeAmount;
        final float pressRatio = m.pressWidthRatio > 0f ? m.pressWidthRatio : this.widthRatio;
        final float ratio = this.restWidthRatio + (pressRatio - this.restWidthRatio) * Math.min(1f, sizeAmount);
        final float baseW = baseH * ratio;
        final float knobW = baseW + stretch;
        final float knobH = baseH * Math.max(m.minHeightScale, baseW / knobW);
        final float pos = MathUtils.clamp(this.posSpring.value, 0f, 1f);
        final float cx = travelMin + travelPx * pos + m.pressShift * restH * sizeAmount * (2f * pos - 1f);
        GlassStyle knob = GlassStyle.lerp(this.restStyle, this.glassStyle, this.materialAmount);
        if (m.lensRefraction != 1f && this.materialAmount > 0f) {
            final float k = 1f + (m.lensRefraction - 1f) * this.materialAmount;
            knob.refractionReach(knob.getRefractionReach() * k).refractionThickness(knob.getRefThickness() * k);
        }
        if (m.lensRim != 1f && this.materialAmount > 0f && knob.hasEdgeProfile()) {
            final float k = 1f + (m.lensRim - 1f) * this.materialAmount;
            knob.edgeProfile(knob.getEdgeGlowBand(), knob.getEdgeTopGlow() * k, knob.getEdgeBottomRing() * k, knob.getEdgeBottomGlow() * k, knob.getEdgeOutlineTop(), knob.getEdgeOutlineBottom());
            if (knob.getRimLightIntensity() < 0f) {
                knob.innerRim(knob.getRimLightColor(), -knob.getRimLightIntensity() * k, false);
            }
        }
        final float milk = MathUtils.clamp(m.lensTint * this.materialAmount + m.releaseFrost * sizeAmount * (1f - this.materialAmount), 0f, 1f);
        if (milk > 0.001f) {
            knob.tint(ColorUtils.lerpColor(knob.getTintColor(), Theme.get().knobBody(), milk), Mth.lerp(milk, knob.getTintAlpha(), 0.95f));
        }
        if (this.clearLens) {
            knob.blurRadius(LiquidGlassConstants.BLUR_CLEAR);
        }
        knob = dimmed(knob, this.availFade);
        knob = knob.fadeKey(this.fadeKey).scaled(this.uiScale).opacity(knob.getOpacity() * alpha);
        graphics.glass()
            .dimensions(cx - knobW / 2f, centerY - knobH / 2f, knobW, knobH)
            .cornerRadius(knobH / 2f)
            .style(knob)
            .extract();
    }

    public float pressAmount() {
        return Math.max(0f, Math.min(1f, this.sizeSpring.value));
    }
}
