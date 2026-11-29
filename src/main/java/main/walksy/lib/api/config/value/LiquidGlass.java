package main.walksy.lib.api.config.value;

import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import net.minecraft.util.Mth;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record LiquidGlass(int blur, int tint, int tintStrength, int refraction, int shadow, int innerShadow, boolean shadows, int cornerRadius, float lensWidth, float fringe, Map<GlassParam, Float> advanced) {
    public static final int MAX_BLUR = 128;
    public static final int THEME_TINT = -1;
    public static final int MAX_TINT_STRENGTH = 200;
    public static final int MAX_REFRACTION = 100;
    public static final int MAX_SHADOW = 300;
    public static final int MAX_INNER_SHADOW = 300;
    public static final int DEFAULT_INNER_SHADOW = 100;
    public static final int MAX_CORNER_RADIUS = 24;
    public static final float MAX_LENS_WIDTH = 24f;
    public static final float MAX_FRINGE = 20f;
    private static final int WHITE = 0xFFFFFF;
    private static final int BLACK = 0x000000;
    public static final LiquidGlass POPOVER = new LiquidGlass(LiquidGlassConstants.BLUR_POPOVER, WHITE, 18, 30, 100, 14, 2f, 10f);
    public static final LiquidGlass CARD = new LiquidGlass(2, WHITE, 25, 34, 100, 12, 6f, 0f);
    public static final LiquidGlass CLEAR = new LiquidGlass(0, WHITE, 0, 30, 100, 14, 2f, 10f);
    public static final LiquidGlass FROSTED = new LiquidGlass(24, WHITE, 35, 20, 100, 14, 2f, 0f);
    public static final LiquidGlass LIGHT = new LiquidGlass(12, WHITE, 55, 30, 100, 14, 2f, 10f);
    public static final LiquidGlass DARK = new LiquidGlass(12, BLACK, 60, 30, 100, 14, 2f, 10f);
    public static final List<Preset> PRESETS = List.of(new Preset("Clear", CLEAR), new Preset("Frosted", FROSTED), new Preset("Light", LIGHT), new Preset("Dark", DARK));

    public record Preset(String name, LiquidGlass look) {
    }

    public LiquidGlass {
        blur = Mth.clamp(blur, 0, MAX_BLUR);
        tint = tint < 0 ? THEME_TINT : tint & 0xFFFFFF;
        tintStrength = Mth.clamp(tintStrength, 0, MAX_TINT_STRENGTH);
        refraction = Mth.clamp(refraction, 0, MAX_REFRACTION);
        shadow = Mth.clamp(shadow, 0, MAX_SHADOW);
        innerShadow = Mth.clamp(innerShadow, 0, MAX_INNER_SHADOW);
        cornerRadius = Mth.clamp(cornerRadius, 0, MAX_CORNER_RADIUS);
        lensWidth = Mth.clamp(lensWidth, 0f, MAX_LENS_WIDTH);
        fringe = Mth.clamp(fringe, 0f, MAX_FRINGE);
        advanced = cleanAdvanced(advanced);
    }

    public LiquidGlass(final int blur, final int tint, final int tintStrength, final int refraction, final int shadow, final int cornerRadius, final float lensWidth, final float fringe) {
        this(blur, tint, tintStrength, refraction, shadow, cornerRadius, lensWidth, fringe, Map.of());
    }

    public LiquidGlass(final int blur, final int tint, final int tintStrength, final int refraction, final int shadow, final int cornerRadius, final float lensWidth, final float fringe, final Map<GlassParam, Float> advanced) {
        this(blur, tint, tintStrength, refraction, shadow, DEFAULT_INNER_SHADOW, true, cornerRadius, lensWidth, fringe, advanced);
    }

    private static Map<GlassParam, Float> cleanAdvanced(final Map<GlassParam, Float> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        final EnumMap<GlassParam, Float> clean = new EnumMap<>(GlassParam.class);
        source.forEach((param, value) -> {
            if (param != null && value != null && Float.isFinite(value)) {
                clean.put(param, param.clamp(value));
            }
        });
        return clean.isEmpty() ? Map.of() : Collections.unmodifiableMap(clean);
    }

    public LiquidGlass withBlur(final int value) {
        return new LiquidGlass(value, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withTint(final int value) {
        return new LiquidGlass(this.blur, value, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withTintStrength(final int value) {
        return new LiquidGlass(this.blur, this.tint, value, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withRefraction(final int value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, value, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withShadow(final int value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, value, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withInnerShadow(final int value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, value, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withShadows(final boolean value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, value, this.cornerRadius, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withLensWidth(final float value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, value, this.fringe, this.advanced);
    }

    public LiquidGlass withFringe(final float value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, value, this.advanced);
    }

    public LiquidGlass withCornerRadius(final int value) {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, value, this.lensWidth, this.fringe, this.advanced);
    }

    public LiquidGlass withLook(final LiquidGlass look) {
        return new LiquidGlass(look.blur, look.tint, look.tintStrength, look.refraction, look.shadow, look.innerShadow, look.shadows, this.cornerRadius, look.lensWidth, look.fringe, look.advanced);
    }

    public LiquidGlass withAdvanced(final GlassParam param, final float value) {
        final EnumMap<GlassParam, Float> next = this.advanced.isEmpty() ? new EnumMap<>(GlassParam.class) : new EnumMap<>(this.advanced);
        next.put(param, value);
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, next);
    }

    public LiquidGlass withoutAdvanced() {
        return new LiquidGlass(this.blur, this.tint, this.tintStrength, this.refraction, this.shadow, this.innerShadow, this.shadows, this.cornerRadius, this.lensWidth, this.fringe, Map.of());
    }

    public void applyAdvanced(final GlassStyle style) {
        this.advanced.forEach((param, value) -> param.set(style, value));
    }

    public void applyShadows(final GlassStyle style, final float dropShadowScale) {
        if (!this.shadows) {
            style.withoutShadows();
            return;
        }
        style.innerShadowStrength(this.innerShadow / 100f, dropShadowScale);
    }

    public boolean followsTheme() {
        return this.tint == THEME_TINT;
    }

    public int tintColor(final int themeColor) {
        return this.followsTheme() ? themeColor : this.tint;
    }

    public float tintAlpha(final float themeAlpha) {
        return themeAlpha * this.tintStrength / 100f;
    }

    public boolean sameLook(final LiquidGlass other) {
        return other != null && this.withCornerRadius(other.cornerRadius).equals(other);
    }

    public float cornerRadius(final float scale, final float width, final float height) {
        return Math.min(this.cornerRadius * scale, 0.5f * Math.min(width, height));
    }

    public GlassStyle style(final int layer, final float scale) {
        final Theme theme = Theme.get();
        final float shadowScale = this.shadow / 100f;
        final GlassStyle style = LiquidKnob.lensKnobStyle(layer)
            .blurRadius(this.blur)
            .tint(this.tintColor(theme.menuTint()), this.tintAlpha(theme.menuTintAlpha()))
            .refractionThickness(this.lensWidth)
            .refractionReach(this.refraction / 100f)
            .refractionDispersion(this.fringe)
            .outlineDirectional(theme.outlineWidth(), theme.shadowColor(), theme.outlineAlpha(), LiquidGlassConstants.GLASS_SHADOW_ALPHA, LiquidGlassConstants.GLASS_SHADOW_EXPAND, LiquidGlassConstants.GLASS_SHADOW_OFFSET_Y)
            .dropShadowStrength(shadowScale)
            .exemptFromAppearance();
        this.applyShadows(style, shadowScale);
        this.applyAdvanced(style);
        return style.scaled(scale);
    }

    public GlassStyle hudStyle(final int layer, final float scale) {
        return this.style(layer, scale)
            .toneRange(LiquidGlassConstants.OVER_WORLD_TONE_FLOOR, LiquidGlassConstants.OVER_WORLD_TONE_CEILING)
            .chroma(Theme.get().chroma());
    }

    public GlassStyle toastStyle(final int layer, final float scale) {
        final Theme theme = Theme.get();
        final GlassStyle lens = LiquidKnob.lensKnobStyle(layer)
            .refractionThickness(this.lensWidth)
            .refractionReach(this.refraction / 100f)
            .refractionDispersion(this.fringe);
        final GlassStyle style = LiquidKnob.bevelKnobStyle(layer)
            .innerShadow(theme.innerShadow())
            .blurRadius(this.blur)
            .tint(this.tintColor(theme.controlGlassTint()), this.tintAlpha(theme.controlGlassAlpha()))
            .refractionStrength(lens.getRefStrength())
            .refractionThickness(lens.getRefThickness())
            .refractionFactor(lens.getRefFactor())
            .refractionDispersion(lens.getRefDispersion())
            .refractionReach(lens.getRefractionReach())
            .refractionShift(lens.getRefractionShift())
            .lensFold(lens.getLensFold())
            .softLens(lens.isSoftLens())
            .exemptFromAppearance();
        style.dropShadowStrength(this.shadow / 100f);
        this.applyShadows(style, this.shadow / 100f);
        this.applyAdvanced(style);
        return style.scaled(scale)
            .toneRange(LiquidGlassConstants.OVER_WORLD_TONE_FLOOR, LiquidGlassConstants.OVER_WORLD_TONE_CEILING)
            .chroma(theme.chroma());
    }
}
