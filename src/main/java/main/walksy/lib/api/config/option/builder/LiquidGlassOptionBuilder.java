package main.walksy.lib.api.config.option.builder;

import main.walksy.lib.api.config.value.LiquidGlass;
import main.walksy.lib.core.render.glass.api.GlassStyle;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class LiquidGlassOptionBuilder extends OptionBuilder<LiquidGlass, LiquidGlassOptionBuilder> {
    private boolean cornersEditable = true;
    private boolean blurEditable = true;
    private boolean menuGlass;
    private float previewWidth;
    private float previewHeight;
    private Function<LiquidGlass, GlassStyle> preview;

    public LiquidGlassOptionBuilder(final String name, final Supplier<LiquidGlass> getter, final LiquidGlass defaultValue, final Consumer<LiquidGlass> setter) {
        super(name, getter, defaultValue, setter);
    }

    public LiquidGlassOptionBuilder fixedCorners() {
        this.cornersEditable = false;
        return this;
    }

    public LiquidGlassOptionBuilder fixedBlur() {
        this.blurEditable = false;
        return this;
    }

    public LiquidGlassOptionBuilder menuGlass() {
        this.menuGlass = true;
        return this;
    }

    public LiquidGlassOptionBuilder preview(final Function<LiquidGlass, GlassStyle> preview) {
        this.preview = preview;
        return this;
    }

    public LiquidGlassOptionBuilder previewSize(final float width, final float height) {
        this.previewWidth = Math.max(0f, width);
        this.previewHeight = Math.max(0f, height);
        return this;
    }

    @Override
    public float glassPreviewWidth() {
        return this.previewWidth;
    }

    @Override
    public float glassPreviewHeight() {
        return this.previewHeight;
    }

    public LiquidGlassOptionBuilder hud() {
        return this.preview(glass -> glass.hudStyle(0, 1f));
    }

    @Override
    public Function<LiquidGlass, GlassStyle> glassPreview() {
        return this.preview;
    }

    @Override
    public boolean glassBlurEditable() {
        return this.blurEditable;
    }

    @Override
    public boolean isMenuGlass() {
        return this.menuGlass;
    }

    @Override
    public boolean glassCornersEditable() {
        return this.cornersEditable;
    }

    @Override
    public Class<LiquidGlass> valueType() {
        return LiquidGlass.class;
    }
}
