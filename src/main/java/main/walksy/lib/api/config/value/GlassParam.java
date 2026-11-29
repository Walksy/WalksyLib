package main.walksy.lib.api.config.value;

import main.walksy.lib.core.render.glass.api.GlassStyle;

import java.util.Locale;

public enum GlassParam {
    REFRACTION_STRENGTH(Section.REFRACTION, "Refraction Strength", 0f, 3f, 100f, "%", 0, Kind.RATIO),
    INDEX(Section.REFRACTION, "Refractive Index", 0f, 3f, 1f, "", 2, Kind.RATIO),
    BEVEL(Section.REFRACTION, "Bevel", 0f, 8f, 1f, " px", 1, Kind.PIXELS),
    LENS_SHIFT(Section.REFRACTION, "Lens Offset", 0f, 8f, 1f, " px", 1, Kind.PIXELS),
    LENS_FOLD(Section.REFRACTION, "Lens Fold", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    SHAPE_BLEND(Section.REFRACTION, "Shape Blend", 0f, 0.05f, 1000f, "", 0, Kind.RATIO),
    INNER_LINE(Section.LIGHT, "Inner Line", 0f, 0.99f, 100f, "%", 0, Kind.RATIO),
    INNER_LINE_COLOR(Section.LIGHT, "Inner Line Colour", 0f, 0xFFFFFF, 1f, "", 0, Kind.COLOR),
    TOP_GLOW(Section.LIGHT, "Top Glow", 0f, 0.5f, 100f, "%", 0, Kind.RATIO),
    BOTTOM_LINE(Section.LIGHT, "Bottom Line", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    BOTTOM_GLOW(Section.LIGHT, "Bottom Glow", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    GLOW_SIZE(Section.LIGHT, "Glow Size", 0f, 30f, 1f, " px", 1, Kind.RATIO),
    BRIGHT_EDGE(Section.LIGHT, "Bright Edge", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    GLARE(Section.LIGHT, "Glare", 0f, 200f, 1f, "%", 0, Kind.RATIO),
    GLARE_SIZE(Section.LIGHT, "Glare Size", 0f, 60f, 1f, " px", 1, Kind.PIXELS),
    GLARE_SHARPNESS(Section.LIGHT, "Glare Sharpness", 0f, 40f, 1f, "", 1, Kind.RATIO),
    GLARE_SPREAD(Section.LIGHT, "Glare Spread", 0f, 100f, 1f, "%", 0, Kind.RATIO),
    GLARE_BACK(Section.LIGHT, "Back Glare", 0f, 200f, 1f, "%", 0, Kind.RATIO),
    GLARE_ANGLE(Section.LIGHT, "Glare Angle", -180f, 180f, 1f, "°", 0, Kind.ABSOLUTE),
    FRESNEL(Section.LIGHT, "Edge Shine", 0f, 200f, 1f, "%", 0, Kind.RATIO),
    FRESNEL_SIZE(Section.LIGHT, "Edge Shine Size", 0f, 40f, 1f, " px", 1, Kind.PIXELS),
    FRESNEL_SHARPNESS(Section.LIGHT, "Edge Shine Sharpness", 0f, 40f, 1f, "", 1, Kind.RATIO),
    OUTLINE(Section.OUTLINE, "Outline", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    OUTLINE_WIDTH(Section.OUTLINE, "Outline Width", 0f, 4f, 1f, " px", 1, Kind.RATIO),
    OUTLINE_TOP(Section.OUTLINE, "Outline Top", 0f, 3f, 100f, "%", 0, Kind.RATIO),
    OUTLINE_BOTTOM(Section.OUTLINE, "Outline Bottom", 0f, 3f, 100f, "%", 0, Kind.RATIO),
    SHADOW_STRENGTH(Section.OUTLINE, "Shadow Strength", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    SHADOW_SIZE(Section.OUTLINE, "Shadow Size", 0f, 48f, 1f, " px", 1, Kind.PIXELS),
    SHADOW_OFFSET(Section.OUTLINE, "Shadow Offset", -16f, 16f, 1f, " px", 1, Kind.PIXELS),
    SHADOW_COLOR(Section.OUTLINE, "Shadow Colour", 0f, 0xFFFFFF, 1f, "", 0, Kind.COLOR),
    OPACITY(Section.SURFACE, "Opacity", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    SATURATION(Section.SURFACE, "Saturation", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    EDGE_DARKEN(Section.SURFACE, "Edge Darken", 0f, 1f, 100f, "%", 0, Kind.RATIO),
    INNER_SHADOW(Section.SURFACE, "Inner Shadow", 0f, 1f, 100f, "%", 0, Kind.RATIO);

    public enum Section {
        REFRACTION("Refraction"),
        LIGHT("Light"),
        OUTLINE("Outline & Shadow"),
        SURFACE("Surface");

        private final String label;

        Section(final String label) {
            this.label = label;
        }

        public String label() {
            return this.label;
        }
    }

    public enum Kind {
        RATIO,
        PIXELS,
        ABSOLUTE,
        COLOR
    }

    private static final float SHADOW_PEAK_SCALE = 0.6f;
    private static final float MIN_OUTLINE_ALPHA = 1e-3f;
    private static final float MIN_OUTLINE_WIDTH = 0.05f;
    private final Section section;
    private final String label;
    private final float min;
    private final float max;
    private final float display;
    private final String unit;
    private final int decimals;
    private final Kind kind;

    GlassParam(final Section section, final String label, final float min, final float max, final float display, final String unit, final int decimals, final Kind kind) {
        this.section = section;
        this.label = label;
        this.min = min;
        this.max = max;
        this.display = display;
        this.unit = unit;
        this.decimals = decimals;
        this.kind = kind;
    }

    public Section section() {
        return this.section;
    }

    public String label() {
        return this.label;
    }

    public Kind kind() {
        return this.kind;
    }

    public boolean isColor() {
        return this.kind == Kind.COLOR;
    }

    public String id() {
        final String[] words = this.name().toLowerCase(Locale.ROOT).split("_");
        final StringBuilder id = new StringBuilder(words[0]);
        for (int i = 1; i < words.length; i++) {
            id.append(Character.toUpperCase(words[i].charAt(0))).append(words[i].substring(1));
        }
        return id.toString();
    }

    public static GlassParam byId(final String id) {
        for (final GlassParam param : values()) {
            if (param.id().equals(id)) {
                return param;
            }
        }
        return null;
    }

    public float clamp(final float value) {
        if (this.isColor()) {
            return (int) value & 0xFFFFFF;
        }
        return Math.max(this.min, Math.min(this.max, value));
    }

    public double displayMin() {
        return this.min * this.display;
    }

    public double displayMax() {
        return this.max * this.display;
    }

    public double displayStep() {
        return Math.pow(10, -this.decimals);
    }

    public double toDisplay(final float value) {
        return value * this.display;
    }

    public float fromDisplay(final double shown) {
        return this.clamp((float) (shown / this.display));
    }

    public String format(final double shown) {
        return String.format(Locale.ROOT, "%." + this.decimals + "f", shown) + this.unit;
    }

    public float get(final GlassStyle style) {
        return switch (this) {
            case REFRACTION_STRENGTH -> style.getRefStrength();
            case INDEX -> style.getRefFactor();
            case BEVEL -> style.getBevelHeight();
            case LENS_SHIFT -> style.getRefractionShift();
            case LENS_FOLD -> style.getLensFold();
            case SHAPE_BLEND -> style.getSmoothing();
            case INNER_LINE -> rimStrength(style.getRimLightIntensity());
            case INNER_LINE_COLOR -> style.getRimLightColor() & 0xFFFFFF;
            case TOP_GLOW -> style.getEdgeTopGlow();
            case BOTTOM_LINE -> style.getEdgeBottomRing();
            case BOTTOM_GLOW -> style.getEdgeBottomGlow();
            case GLOW_SIZE -> style.getEdgeGlowBand();
            case BRIGHT_EDGE -> style.getBrightEdge();
            case GLARE -> style.getGlareFactor();
            case GLARE_SIZE -> style.getGlareRange();
            case GLARE_SHARPNESS -> style.getGlareHardness();
            case GLARE_SPREAD -> style.getGlareConvergence();
            case GLARE_BACK -> style.getGlareOppositeFactor();
            case GLARE_ANGLE -> (float) Math.toDegrees(style.getGlareAngleRad());
            case FRESNEL -> style.getRefFresnelFactor();
            case FRESNEL_SIZE -> style.getRefFresnelRange();
            case FRESNEL_SHARPNESS -> style.getRefFresnelHardness();
            case OUTLINE -> outlined(style) ? style.getShadowColorAlpha() : 0f;
            case OUTLINE_WIDTH -> outlined(style) ? -style.getShadowExpand() : 0f;
            case OUTLINE_TOP -> style.getEdgeOutlineTop();
            case OUTLINE_BOTTOM -> style.getEdgeOutlineBottom();
            case SHADOW_STRENGTH -> shadowPeak(style);
            case SHADOW_SIZE -> outlined(style) ? style.getShadowOffsetX() : Math.max(0f, style.getShadowExpand());
            case SHADOW_OFFSET -> style.getShadowOffsetY();
            case SHADOW_COLOR -> style.getShadowColor() & 0xFFFFFF;
            case OPACITY -> style.getOpacity();
            case SATURATION -> style.getChroma();
            case EDGE_DARKEN -> Math.abs(style.getEdgeDarken());
            case INNER_SHADOW -> style.getInnerShadow();
        };
    }

    public void set(final GlassStyle style, final float raw) {
        final float v = this.clamp(raw);
        switch (this) {
            case REFRACTION_STRENGTH -> style.refractionStrength(v);
            case INDEX -> style.refractionFactor(v);
            case BEVEL -> style.bevel(v);
            case LENS_SHIFT -> style.refractionShift(v);
            case LENS_FOLD -> style.lensFold(v);
            case SHAPE_BLEND -> style.smoothing(v);
            case INNER_LINE -> setRim(style, v, style.getRimLightColor());
            case INNER_LINE_COLOR -> setRim(style, rimStrength(style.getRimLightIntensity()), (int) v);
            case TOP_GLOW -> style.edgeProfile(style.getEdgeGlowBand(), v, style.getEdgeBottomRing(), style.getEdgeBottomGlow(), style.getEdgeOutlineTop(), style.getEdgeOutlineBottom());
            case BOTTOM_LINE -> style.edgeProfile(style.getEdgeGlowBand(), style.getEdgeTopGlow(), v, style.getEdgeBottomGlow(), style.getEdgeOutlineTop(), style.getEdgeOutlineBottom());
            case BOTTOM_GLOW -> style.edgeProfile(style.getEdgeGlowBand(), style.getEdgeTopGlow(), style.getEdgeBottomRing(), v, style.getEdgeOutlineTop(), style.getEdgeOutlineBottom());
            case GLOW_SIZE -> style.edgeProfile(v, style.getEdgeTopGlow(), style.getEdgeBottomRing(), style.getEdgeBottomGlow(), style.getEdgeOutlineTop(), style.getEdgeOutlineBottom());
            case OUTLINE_TOP -> style.edgeProfile(style.getEdgeGlowBand(), style.getEdgeTopGlow(), style.getEdgeBottomRing(), style.getEdgeBottomGlow(), v, style.getEdgeOutlineBottom());
            case OUTLINE_BOTTOM -> style.edgeProfile(style.getEdgeGlowBand(), style.getEdgeTopGlow(), style.getEdgeBottomRing(), style.getEdgeBottomGlow(), style.getEdgeOutlineTop(), v);
            case BRIGHT_EDGE -> style.brightEdge(v);
            case GLARE -> style.glareFactor(v);
            case GLARE_SIZE -> style.glareRange(v);
            case GLARE_SHARPNESS -> style.glareHardness(v);
            case GLARE_SPREAD -> style.glareConvergence(v);
            case GLARE_BACK -> style.glareOppositeFactor(v);
            case GLARE_ANGLE -> style.glareAngleRad((float) Math.toRadians(v));
            case FRESNEL -> style.fresnelFactor(v);
            case FRESNEL_SIZE -> style.fresnelRange(v);
            case FRESNEL_SHARPNESS -> style.fresnelHardness(v);
            case OUTLINE -> setOutline(style, v);
            case OUTLINE_WIDTH -> {
                if (outlined(style)) {
                    style.shadowRadius(-Math.max(MIN_OUTLINE_WIDTH, v));
                }
            }
            case SHADOW_STRENGTH -> setShadowPeak(style, v);
            case SHADOW_SIZE -> {
                if (outlined(style)) {
                    style.shadowOffset(v, style.getShadowOffsetY());
                } else {
                    style.shadowRadius(v);
                }
            }
            case SHADOW_OFFSET -> style.shadowOffset(style.getShadowOffsetX(), v);
            case SHADOW_COLOR -> style.shadowColor((int) v, style.getShadowColorAlpha());
            case OPACITY -> style.opacity(v);
            case SATURATION -> style.chroma(v);
            case EDGE_DARKEN -> {
                if (style.getEdgeDarken() < 0f) {
                    style.edgeDarken(style.getEdgeDarkenColor(), v);
                } else {
                    style.edgeDarken(v);
                }
            }
            case INNER_SHADOW -> style.innerShadow(v);
        }
    }

    private static boolean outlined(final GlassStyle style) {
        return style.getShadowExpand() < 0f;
    }

    private static float rimStrength(final float intensity) {
        if (intensity >= 0f) {
            return intensity;
        }
        return intensity < -1f ? -intensity - 1f : -intensity;
    }

    private static void setRim(final GlassStyle style, final float strength, final int color) {
        final float intensity = style.getRimLightIntensity();
        if (intensity < 0f) {
            style.innerRim(color, strength, intensity < -1f);
        } else {
            style.rimLight(color, strength);
        }
    }

    private static float shadowPeak(final GlassStyle style) {
        if (!outlined(style)) {
            return style.getShadowColorAlpha();
        }
        if (style.getShadowOffsetX() <= 0f) {
            return 0f;
        }
        return Math.abs(style.getShadowFactor()) * Math.max(MIN_OUTLINE_ALPHA, style.getShadowColorAlpha()) * SHADOW_PEAK_SCALE;
    }

    private static void setShadowPeak(final GlassStyle style, final float peak) {
        if (!outlined(style)) {
            style.shadowColor(style.getShadowColor(), peak);
            return;
        }
        final float sign = style.getShadowFactor() < 0f ? -1f : 1f;
        style.shadowFactor(sign * peak / (Math.max(MIN_OUTLINE_ALPHA, style.getShadowColorAlpha()) * SHADOW_PEAK_SCALE));
    }

    private static void setOutline(final GlassStyle style, final float alpha) {
        if (!outlined(style)) {
            return;
        }
        final float peak = shadowPeak(style);
        final float hasShadow = style.getShadowOffsetX();
        style.shadowColor(style.getShadowColor(), alpha);
        if (hasShadow > 0f) {
            setShadowPeak(style, peak);
        }
    }
}
