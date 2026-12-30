package main.walksy.lib.core.gui.widget.options.types;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.config.serialization.ConfigSerializer;
import main.walksy.lib.core.toast.WLToast;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.value.GlassParam;
import main.walksy.lib.api.config.value.LiquidGlass;
import main.walksy.lib.api.config.value.WLColor;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.animation.Materialize;
import main.walksy.lib.core.gui.liquid.LiquidRect;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.old.OldSurface;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.widget.PressFeel;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.gui.widget.options.OptionRowWidget;
import main.walksy.lib.core.gui.widget.options.RowContext;
import main.walksy.lib.core.gui.widget.options.category.CategoryTabBar;
import main.walksy.lib.core.gui.widget.options.control.ColorPickerBody;
import main.walksy.lib.core.gui.widget.options.control.ControlLayers;
import main.walksy.lib.core.gui.widget.options.control.SliderControl;
import main.walksy.lib.core.gui.widget.options.control.ToggleControl;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.render.texture.Icons;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class LiquidGlassOptionWidget extends OptionRowWidget<LiquidGlass> {
    private static final AtomicLong FADE_KEYS = new AtomicLong(0x61A550L);
    private static final float HOVER_SPEED = 14f;
    private static final String EDIT_GLASS_LABEL = "Edit Glass";
    private static final String EDIT_STYLE_LABEL = "Edit Style";
    private static final String DEFAULT_PRESET = "Default";
    private static final float FRINGE_PERCENT = 5f;
    private static final float EDIT_PILL_H_PADDING = 8f;
    private static final float POPOVER_WIDTH = 300f;
    private static final float POP_PAD = 14f;
    private static final float POP_GAP = 8f;
    private static final float PREVIEW_HEIGHT = 72f;
    private static final float PREVIEW_RADIUS = 8f;
    private static final float PREVIEW_GLASS_WIDTH = 0.56f;
    private static final float PREVIEW_GLASS_INSET = 18f;
    private static final float PREVIEW_GLASS_MARGIN = 6f;
    private static final float SKY_HUE_SPEED = 0.02f;
    private static final float SKY_SATURATION = 0.55f;
    private static final float SKY_BRIGHTNESS = 0.42f;
    private static final float STRIPE_WIDTH = 3f;
    private static final float STRIPE_SPACING = 14f;
    private static final float STRIPE_SPEED = 20f;
    private static final float STRIPE_ALPHA = 0.18f;
    private static final float STRIPE_FADE = 18f;
    private static final float[][] ORBS = {
        {13f, 0.23f, 0.31f, 0.0f, 1.7f, 0.92f},
        {10f, 0.17f, 0.27f, 2.1f, 0.4f, 0.08f},
        {16f, 0.13f, 0.21f, 4.2f, 2.9f, 0.55f},
        {8f, 0.29f, 0.19f, 1.1f, 5.0f, 0.15f},
        {11f, 0.19f, 0.35f, 3.3f, 3.8f, 0.75f}
    };
    private static final float PRESET_HEIGHT = 20f;
    private static final float PRESET_GAP = 5f;
    private static final float CARD_ROW_H = 26f;
    private static final float CARD_RADIUS = 8f;
    private static final float ROW_INSET = 10f;
    private static final float SETTINGS_LABEL_COLUMN = 118f;
    private static final float UNIT_FIELD_WIDTH = 46f;
    private static final int UNIT_FIELD_LENGTH = 8;
    private static final float SWATCH_RATIO = 0.5f;
    private static final int SECTIONS = 4;
    private static final int CARD_LAYER = PopoverHost.CONTENT_LAYER;
    private static final int EDITOR_CONTENT_LAYER = PopoverHost.CONTENT_LAYER + 1;
    private static final int NESTED_PANEL_LAYER = 40;
    private static final int NESTED_CONTENT_LAYER = NESTED_PANEL_LAYER + 1;
    private static final int PREVIEW_LAYER = NESTED_CONTENT_LAYER + 6;
    private static final String BASIC_LABEL = "Basic";
    private static final String ADVANCED_LABEL = "Advanced";
    private static final float TABS_WIDTH = 128f;
    private static final float TABS_HEIGHT = 18f;
    private static final int TAB_LAYER = CARD_LAYER + 1;
    private static final float TAB_SPEED = 12f;
    private static final float SWITCH_FADE_SPEED = 7f;
    private static final float SCROLL_EASE = 18f;
    private static final float SCROLL_ROWS = 1.5f;
    private static final float SECTION_HEADER_H = 22f;
    private static final float HEADER_BASELINE_INSET = 6f;
    private static final float SCROLLBAR_INSET = 3f;
    private static final float SCROLLBAR_WIDTH = 2f;
    private static final float SCROLLBAR_MIN = 16f;
    private static final int ADVANCED_VISIBLE_ROWS = 6;
    private static final int ADVANCED_FIELD_LENGTH = 7;
    private static final float RESET_GAP = 5f;
    private static final float RESET_SIZE_RATIO = 1.1f;
    private static final float RESET_SLOP = 3f;
    private static final float HEADER_RESET_GAP = 8f;
    private static final float HEADER_ICON_GAP = 6f;
    private static final String CLIPBOARD_KEY = "walksylibGlass";
    private static final float NESTED_PICKER_EDGE_MARGIN = 4f;
    private static final float NESTED_PICKER_GAP = 14f;
    private static final float COVER_FADE_SPEED = 8f;
    private static final float PANEL_REFRACTION_IOR = 1.25f;
    private static final float PICKER_BOX_ASPECT = 0.4f;
    private static final float PICKER_HUE_H = 10f;
    private static final float PICKER_HEX_ROW_H = 18f;
    private static final float PICKER_SWATCH_GAP = 3f;
    private static final float PICKER_SWATCH_ROW_LABEL_H = 10f;
    private static final float PICKER_SWATCH_LABEL_GAP = 3f;
    private static final float SHADOW_AVAILABILITY_SPEED = 10f;
    private final GlassStyle editPillStyle;
    private final long editorPreviewFadeKey;
    private final long tintSwatchFadeKey;
    private final long cardFadeKey;
    private final Map<GlassParam, SliderControl> paramSliders = new EnumMap<>(GlassParam.class);
    private final PressGate gate = new PressGate();
    private final PressFeel feel = new PressFeel();
    private final SliderControl blurSlider;
    private final SliderControl strengthSlider;
    private final SliderControl refractionSlider;
    private final SliderControl lensSlider;
    private final SliderControl fringeSlider;
    private final SliderControl shadowSlider;
    private final SliderControl innerShadowSlider;
    private final ToggleControl shadowsToggle;
    private final SliderControl cornerSlider;
    private final ColorPickerBody colorPickerBody;
    private WLColor tintColor;
    private GlassParam colorTarget;
    private LiquidGlass referenceGlass;
    private GlassStyle referenceLook;
    private Theme referenceTheme;
    private float pillX0;
    private float pillY0;
    private float pillW;
    private float pillH;
    private boolean popoverActive;
    private float hoverAnim;
    private float shadowAvailability = 1f;

    private enum Row {
        BLUR("Blur"),
        TINT("Tint"),
        STRENGTH("Tint Strength"),
        OPACITY("Opacity"),
        REFRACTION("Refraction"),
        LENS("Lens Width"),
        FRINGE("Chromatic Aberration"),
        SHADOWS("Shadows"),
        SHADOW("Shadow Strength"),
        INNER_SHADOW("Inner Shadow"),
        CORNERS("Corner Radius");

        private final String label;

        Row(final String label) {
            this.label = label;
        }
    }

    public LiquidGlassOptionWidget(final Option<LiquidGlass> option, final RowContext ctx, final int x, final int y, final int width, final int height) {
        super(option, ctx, x, y, width, height);
        this.editPillStyle = ResetButton.knobStyle(ControlLayers.KNOB).fadeKey(FADE_KEYS.incrementAndGet());
        this.editorPreviewFadeKey = FADE_KEYS.incrementAndGet();
        this.tintSwatchFadeKey = FADE_KEYS.addAndGet(GlassParam.values().length + 1) - GlassParam.values().length;
        this.cardFadeKey = FADE_KEYS.incrementAndGet();
        this.tintColor = new WLColor(0xFFFFFF);
        final long colorPickerFadeKeyBase = FADE_KEYS.addAndGet(ColorPickerBody.FADE_KEY_COUNT) - ColorPickerBody.FADE_KEY_COUNT + 1;
        this.colorPickerBody = new ColorPickerBody(() -> this.tintColor, hue -> this.mutateTint(c -> { c.setHue(hue); c.syncValueFromHsb(); }), (sat, val) -> this.mutateTint(c -> { c.setSaturation(sat); c.setBrightness(val); c.syncValueFromHsb(); }), this::applyTint, this::applyTint, this.uiScale, colorPickerFadeKeyBase, ColorPickerBody.Metrics.embeddedPicker(), new ColorPickerBody.Layers(NESTED_CONTENT_LAYER + 4, NESTED_CONTENT_LAYER + 3, NESTED_CONTENT_LAYER, NESTED_PANEL_LAYER));
        this.blurSlider = this.slider(() -> this.value().blur(), LiquidGlass.MAX_BLUR, " px", (glass, v) -> glass.withBlur(v));
        this.strengthSlider = this.slider(() -> this.value().tintStrength(), LiquidGlass.MAX_TINT_STRENGTH, "%", (glass, v) -> glass.withTintStrength(v));
        this.refractionSlider = this.slider(() -> this.value().refraction(), LiquidGlass.MAX_REFRACTION, "%", (glass, v) -> glass.withRefraction(v));
        this.lensSlider = this.slider(() -> Math.round(this.value().lensWidth()), Math.round(LiquidGlass.MAX_LENS_WIDTH), " px", (glass, v) -> glass.withLensWidth(v));
        this.fringeSlider = this.slider(() -> Math.round(this.value().fringe() * FRINGE_PERCENT), Math.round(LiquidGlass.MAX_FRINGE * FRINGE_PERCENT), "%", (glass, v) -> glass.withFringe(v / FRINGE_PERCENT));
        this.shadowSlider = this.slider(() -> this.value().shadow(), LiquidGlass.MAX_SHADOW, "%", (glass, v) -> glass.withShadow(v));
        this.innerShadowSlider = this.slider(() -> this.value().innerShadow(), LiquidGlass.MAX_INNER_SHADOW, "%", (glass, v) -> glass.withInnerShadow(v));
        this.shadowsToggle = new ToggleControl(() -> this.value().shadows(), this.uiScale, this.reserveFadeKeys(), v -> this.mutate(glass -> glass.withShadows(v)), EDITOR_CONTENT_LAYER);
        this.cornerSlider = this.slider(() -> this.value().cornerRadius(), LiquidGlass.MAX_CORNER_RADIUS, " px", (glass, v) -> glass.withCornerRadius(v));
    }

    private interface Edit {
        LiquidGlass apply(LiquidGlass glass, int value);
    }

    private interface IntGetter {
        int get();
    }

    private SliderControl slider(final IntGetter getter, final int max, final String unit, final Edit edit) {
        return new SliderControl(() -> (double) getter.get(), 0, max, 1, this.reserveFadeKeys(), v -> this.mutate(glass -> edit.apply(glass, (int) Math.round(v))), true, v -> Math.round(v) + unit, unitMetrics(), this.uiScale, EDITOR_CONTENT_LAYER);
    }

    private static SliderControl.Metrics unitMetrics() {
        final SliderControl.Metrics base = SliderControl.Metrics.popover();
        return new SliderControl.Metrics(base.knobWidthRatio(), base.knobRestWidthRatio(), base.knobRestH(), base.knobPressH(), base.trackH(), UNIT_FIELD_WIDTH, base.valueGap(), base.fieldHeightRatio(), base.labelSize(), base.fieldTextSize(), base.fieldTextInset(), base.textColor(), UNIT_FIELD_LENGTH, false, base.fieldCapHeight());
    }

    private long reserveFadeKeys() {
        return FADE_KEYS.addAndGet(5) - 4;
    }

    private LiquidGlass value() {
        final LiquidGlass value = this.option.getValue();
        return value == null ? LiquidGlass.POPOVER : value;
    }

    private void mutate(final UnaryOperator<LiquidGlass> edit) {
        this.option.setValue(edit.apply(this.value()));
    }

    private void mutateTint(final Consumer<WLColor> mutator) {
        final WLColor updated = this.tintColor.copy();
        mutator.accept(updated);
        this.tintColor = updated;
        this.setPickedColor(updated.getRGB() & 0xFFFFFF);
    }

    private void applyTint(final int argb) {
        this.tintColor = new WLColor((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF);
        this.setPickedColor(argb & 0xFFFFFF);
    }

    private void setPickedColor(final int rgb) {
        final GlassParam target = this.colorTarget;
        if (target == null) {
            this.mutate(glass -> glass.withTint(rgb));
        } else {
            this.mutate(glass -> glass.withAdvanced(target, rgb));
        }
    }

    private void resetParam(final GlassParam param) {
        final LiquidGlass glass = this.value();
        if (!glass.advanced().containsKey(param)) {
            return;
        }
        LiquidGlass next = glass.withoutAdvanced();
        for (final Map.Entry<GlassParam, Float> entry : glass.advanced().entrySet()) {
            if (entry.getKey() != param) {
                next = next.withAdvanced(entry.getKey(), entry.getValue());
            }
        }
        final LiquidGlass result = next;
        this.mutate(ignored -> result);
    }

    private LiquidGlass defaults() {
        final LiquidGlass fallback = this.option.getDefaultValue();
        return fallback == null ? LiquidGlass.POPOVER : fallback;
    }

    private boolean rowChanged(final Row row) {
        final LiquidGlass v = this.value();
        final LiquidGlass d = this.defaults();
        return switch (row) {
            case BLUR -> v.blur() != d.blur();
            case TINT -> v.tint() != d.tint();
            case STRENGTH -> v.tintStrength() != d.tintStrength();
            case OPACITY -> v.advanced().containsKey(GlassParam.OPACITY);
            case REFRACTION -> v.refraction() != d.refraction();
            case LENS -> v.lensWidth() != d.lensWidth();
            case FRINGE -> v.fringe() != d.fringe();
            case SHADOWS -> v.shadows() != d.shadows();
            case SHADOW -> v.shadow() != d.shadow();
            case INNER_SHADOW -> v.innerShadow() != d.innerShadow();
            case CORNERS -> v.cornerRadius() != d.cornerRadius();
        };
    }

    private void resetRow(final Row row) {
        if (row == Row.OPACITY) {
            this.resetParam(GlassParam.OPACITY);
            return;
        }
        final LiquidGlass d = this.defaults();
        this.mutate(v -> switch (row) {
            case BLUR -> v.withBlur(d.blur());
            case TINT -> v.withTint(d.tint());
            case STRENGTH -> v.withTintStrength(d.tintStrength());
            case OPACITY -> v;
            case REFRACTION -> v.withRefraction(d.refraction());
            case LENS -> v.withLensWidth(d.lensWidth());
            case FRINGE -> v.withFringe(d.fringe());
            case SHADOWS -> v.withShadows(d.shadows());
            case SHADOW -> v.withShadow(d.shadow());
            case INNER_SHADOW -> v.withInnerShadow(d.innerShadow());
            case CORNERS -> v.withCornerRadius(d.cornerRadius());
        });
        if (row == Row.TINT) {
            this.syncTintColor();
        }
    }

    private void resetAll() {
        final LiquidGlass d = this.defaults();
        this.mutate(v -> d);
        this.syncTintColor();
    }

    private void copyStyle() {
        final JsonObject root = new JsonObject();
        root.add(CLIPBOARD_KEY, ConfigSerializer.GSON.toJsonTree(this.value(), LiquidGlass.class));
        Minecraft.getInstance().keyboardHandler.setClipboard(ConfigSerializer.GSON.toJson(root));
        WalksyLib.getInstance().getToastManager().submit(WLToast.of("Style Copied", this.option.getName() + " can now be pasted into another style").icon(Icons.COPY).success());
    }

    private void pasteStyle() {
        final LiquidGlass pasted = parseClipboard(Minecraft.getInstance().keyboardHandler.getClipboard());
        if (pasted == null) {
            WalksyLib.getInstance().getToastManager().submit(WLToast.of("Nothing To Paste", "Copy a glass style first").icon(Icons.PASTE).warning());
            return;
        }
        this.mutate(current -> {
            LiquidGlass next = pasted;
            if (!this.option.isGlassBlurEditable()) {
                next = next.withBlur(current.blur());
            }
            if (!this.option.isGlassCornersEditable()) {
                next = next.withCornerRadius(current.cornerRadius());
            }
            return next;
        });
        this.syncTintColor();
    }

    private static LiquidGlass parseClipboard(final String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            final JsonElement parsed = JsonParser.parseString(text.trim());
            if (!parsed.isJsonObject()) {
                return null;
            }
            final JsonObject object = parsed.getAsJsonObject();
            final JsonElement glass = object.has(CLIPBOARD_KEY) ? object.get(CLIPBOARD_KEY) : object;
            if (!glass.isJsonObject() || !glass.getAsJsonObject().has("blur") || !glass.getAsJsonObject().has("refraction")) {
                return null;
            }
            return ConfigSerializer.GSON.fromJson(glass, LiquidGlass.class);
        } catch (final RuntimeException e) {
            return null;
        }
    }

    private GlassStyle referenceLook() {
        return this.option.isMenuGlass() ? this.buildReferenceLook() : OldSurface.asHud(this::buildReferenceLook);
    }

    private GlassStyle buildReferenceLook() {
        final LiquidGlass base = this.value().withoutAdvanced();
        final Theme theme = Theme.get();
        if (this.referenceLook == null || theme != this.referenceTheme || !base.equals(this.referenceGlass)) {
            final Function<LiquidGlass, GlassStyle> preview = this.option.getGlassPreview();
            this.referenceLook = preview == null ? base.style(EDITOR_CONTENT_LAYER, 1f) : preview.apply(base);
            this.referenceGlass = base;
            this.referenceTheme = theme;
        }
        return this.referenceLook;
    }

    private float paramValue(final GlassParam param) {
        final Float value = this.value().advanced().get(param);
        return value != null ? value : param.get(this.referenceLook());
    }

    private SliderControl paramSlider(final GlassParam param) {
        return this.paramSliders.computeIfAbsent(param, p -> new SliderControl(() -> p.toDisplay(this.paramValue(p)), p.displayMin(), p.displayMax(), p.displayStep(), this.reserveFadeKeys(), v -> this.mutate(glass -> glass.withAdvanced(p, p.fromDisplay(v))), true, p::format, advancedMetrics(), this.uiScale, EDITOR_CONTENT_LAYER));
    }

    private static SliderControl.Metrics advancedMetrics() {
        final SliderControl.Metrics base = SliderControl.Metrics.popover();
        return new SliderControl.Metrics(base.knobWidthRatio(), base.knobRestWidthRatio(), base.knobRestH(), base.knobPressH(), base.trackH(), UNIT_FIELD_WIDTH, base.valueGap(), base.fieldHeightRatio(), base.labelSize(), base.fieldTextSize(), base.fieldTextInset(), base.textColor(), ADVANCED_FIELD_LENGTH, true, base.fieldCapHeight());
    }

    private int displayTint(final LiquidGlass glass) {
        return glass.followsTheme() ? this.referenceLook().getTintColor() & 0xFFFFFF : glass.tint();
    }

    private void syncTintColor() {
        final int tint = this.colorTarget == null ? this.displayTint(this.value()) : (int) this.paramValue(this.colorTarget) & 0xFFFFFF;
        if ((this.tintColor.getRGB() & 0xFFFFFF) != tint) {
            this.tintColor = new WLColor(tint);
        }
    }

    private boolean flat() {
        return UiStyle.minecraft() && this.option.isMenuGlass();
    }

    private boolean plainBox() {
        return UiStyle.old() && this.option.isMenuGlass();
    }

    private List<Row> styleRows() {
        if (this.plainBox()) {
            return List.of(Row.BLUR, Row.TINT, Row.STRENGTH, Row.OPACITY);
        }
        if (this.flat()) {
            return List.of(Row.BLUR, Row.TINT, Row.STRENGTH, Row.SHADOWS, Row.SHADOW);
        }
        return List.of(Row.BLUR, Row.TINT, Row.STRENGTH, Row.REFRACTION, Row.SHADOWS, Row.SHADOW, Row.INNER_SHADOW);
    }

    private boolean worksInStyle(final GlassParam param) {
        return !this.flat() || param.section() == GlassParam.Section.OUTLINE || param == GlassParam.OPACITY || param == GlassParam.SATURATION;
    }

    private List<Row> basicRows() {
        final List<Row> rows = new ArrayList<>(this.styleRows());
        if (!this.option.isGlassBlurEditable()) {
            rows.remove(Row.BLUR);
        }
        if (this.option.isGlassCornersEditable() && !this.flat()) {
            rows.add(Row.CORNERS);
        }
        return rows;
    }

    private SliderControl sliderFor(final Row row) {
        return switch (row) {
            case BLUR -> this.blurSlider;
            case STRENGTH -> this.strengthSlider;
            case OPACITY -> this.paramSlider(GlassParam.OPACITY);
            case REFRACTION -> this.refractionSlider;
            case LENS -> this.lensSlider;
            case FRINGE -> this.fringeSlider;
            case SHADOW -> this.shadowSlider;
            case INNER_SHADOW -> this.innerShadowSlider;
            case CORNERS -> this.cornerSlider;
            case TINT, SHADOWS -> null;
        };
    }

    private static boolean shadowRow(final Row row) {
        return row == Row.SHADOW || row == Row.INNER_SHADOW;
    }

    private List<SliderControl> allSliders() {
        final List<SliderControl> sliders = new ArrayList<>(List.of(this.blurSlider, this.strengthSlider, this.refractionSlider, this.lensSlider, this.fringeSlider, this.shadowSlider, this.innerShadowSlider, this.cornerSlider));
        sliders.addAll(this.paramSliders.values());
        return sliders;
    }

    private GlassStyle previewStyle(final LiquidGlass glass, final int layer, final float scale, final long fadeKey) {
        final Function<LiquidGlass, GlassStyle> preview = this.option.getGlassPreview();
        final GlassStyle look = preview == null ? glass.style(layer, 1f) : preview.apply(glass);
        return look.copy().layer(layer).exemptFromAppearance().scaled(scale).fadeKey(fadeKey);
    }

    private List<LiquidGlass.Preset> presets() {
        final LiquidGlass fallback = this.option.getDefaultValue();
        final List<LiquidGlass.Preset> presets = new ArrayList<>();
        presets.add(new LiquidGlass.Preset(DEFAULT_PRESET, fallback == null ? LiquidGlass.POPOVER : fallback));
        presets.addAll(LiquidGlass.PRESETS);
        return presets;
    }

    private String editLabel() {
        return this.flat() ? EDIT_STYLE_LABEL : EDIT_GLASS_LABEL;
    }

    @Override
    protected void extractControl(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float dt, final float alpha, final boolean available) {
        final float rowRight = this.getX() + this.getWidth() - PADDING * this.uiScale;
        final float pillTextSize = Type.FOOTNOTE.size() * this.uiScale;
        this.pillW = Fonts.SFPRO_DISPLAY.width(this.editLabel(), pillTextSize) + EDIT_PILL_H_PADDING * 2f * this.uiScale;
        this.pillH = this.controlHeight(this.rowLabelHeight() * 0.8f);
        this.pillX0 = rowRight - this.pillW;
        this.pillY0 = this.getY() + (this.rowLabelHeight() - this.pillH) / 2f;
        if (this.popoverActive) {
            this.hoverAnim = 0f;
            return;
        }
        final boolean overPill = this.isOverControl(mouseX, mouseY) && !coveredByOverlay(mouseX, mouseY);
        WLRenderSystem.cursors().requestControl(overPill, available);
        this.hoverAnim = MathUtils.approach(this.hoverAnim, available && overPill ? 1f : 0f, HOVER_SPEED, dt);
        this.feel.update(PressFeel.held(this.gate), mouseX, mouseY, this.pillX0, this.pillY0, this.pillW, this.pillH, this.uiScale);
        this.feel.glass(graphics, this.pillH / 2f)
            .style(this.editPillStyle.scaled(this.uiScale)
                .opacity(alpha))
            .hover(this.hoverAnim)
            .extract();
        ResetButton.lift(false, () -> this.feel.content(graphics, () -> this.extractPillLabel(graphics, alpha)));
    }

    private void extractPillLabel(final WLGraphics2D graphics, final float alpha) {
        final float size = Type.FOOTNOTE.size() * this.uiScale;
        final float top = Fonts.SFPRO_DISPLAY.topForBaseline(this.pillY0 + this.pillH / 2f + size * 0.59043f * 0.5f, size);
        final String label = this.editLabel();
        Fonts.SFPRO_DISPLAY.extract(graphics, label, this.pillX0 + (this.pillW - Fonts.SFPRO_DISPLAY.width(label, size)) / 2f, top, size, ColorUtils.withAlpha(Theme.get().label(), alpha));
    }

    private boolean isOverControl(final double mouseX, final double mouseY) {
        if (this.isOverOldRow(mouseX, mouseY)) {
            return true;
        }
        final float slop = 2f * this.uiScale;
        return mouseX >= this.pillX0 - slop && mouseX <= this.pillX0 + this.pillW + slop && mouseY >= this.pillY0 - slop && mouseY <= this.pillY0 + this.pillH + slop;
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !this.isInteractive() || !this.isOverControl(event.x(), event.y())) {
            return false;
        }
        return this.gate.arm(this::isOverControl, this::openEditor);
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        return this.gate.release(event.x(), event.y());
    }

    private void openEditor() {
        if (!this.isInteractive() || this.popoverActive) {
            return;
        }
        final LiquidRect anchor = new LiquidRect(this.pillX0, this.pillY0, this.pillW, this.pillH, this.pillH / 2f);
        this.syncTintColor();
        if (this.openPopover(anchor, new GlassEditorPopover())) {
            this.popoverActive = true;
        }
    }

    private float pad() {
        return POP_PAD * this.uiScale;
    }

    private float gap() {
        return POP_GAP * this.uiScale;
    }

    private float pickerSwatchSize(final int panelW) {
        final float contentWidth = panelW - this.pad() * 2f;
        return (contentWidth - (ColorPickerBody.SWATCH_COLUMNS - 1) * PICKER_SWATCH_GAP * this.uiScale) / ColorPickerBody.SWATCH_COLUMNS;
    }

    private record Layout(float titleTop, float titleSize, float previewY0, float previewY1, float presetY0, float presetH, float cardY0, float rowH, int rowCount, float bottom) {
        float cardY1() {
            return this.cardY0 + this.rowH * this.rowCount;
        }

        float rowY(final int index) {
            return this.cardY0 + this.rowH * index;
        }
    }

    private Layout computeLayout(final int panelY) {
        final float s = this.uiScale;
        final float titleSize = LABEL_SIZE * s;
        final float titleTop = Fonts.SFPRO_DISPLAY_BOLD.topForBaseline(panelY + this.pad() + titleSize * 0.59043f, titleSize);
        final float previewY0 = titleTop + titleSize + this.gap();
        final float previewY1 = previewY0 + PREVIEW_HEIGHT * s;
        final float presetY0 = previewY1 + this.gap();
        final float presetH = PRESET_HEIGHT * s;
        final float cardY0 = presetY0 + presetH + this.gap() * 1.5f;
        final float rowH = CARD_ROW_H * s;
        final int rowCount = this.plainBox() ? this.basicRows().size() : Math.max(this.basicRows().size(), ADVANCED_VISIBLE_ROWS);
        final float bottom = cardY0 + rowH * rowCount + this.pad();
        return new Layout(titleTop, titleSize, previewY0, previewY1, presetY0, presetH, cardY0, rowH, rowCount, bottom);
    }

    private static boolean inRect(final double x, final double y, final float x0, final float y0, final float x1, final float y1) {
        return x >= x0 && x < x1 && y >= y0 && y < y1;
    }

    private record Swatch(GlassParam target, float x0, float y0, float size) {
        boolean contains(final double x, final double y, final float slop) {
            return inRect(x, y, this.x0 - slop, this.y0 - slop, this.x0 + this.size + slop, this.y0 + this.size + slop);
        }
    }

    private record ResetMark(Runnable action, float x0, float y0, float x1, float y1) {
        boolean contains(final double x, final double y) {
            return inRect(x, y, this.x0, this.y0, this.x1, this.y1);
        }
    }

    private record Entry(GlassParam.Section header, Row row, GlassParam param) {
    }

    private List<Entry> advancedEntries() {
        final List<Entry> entries = new ArrayList<>();
        if (this.plainBox()) {
            return entries;
        }
        for (final GlassParam.Section section : GlassParam.Section.values()) {
            final List<Entry> rows = new ArrayList<>();
            if (section == GlassParam.Section.REFRACTION && !this.flat()) {
                rows.add(new Entry(null, Row.LENS, null));
                rows.add(new Entry(null, Row.FRINGE, null));
            }
            for (final GlassParam param : GlassParam.values()) {
                if (param.section() == section && this.worksInStyle(param)) {
                    rows.add(new Entry(null, null, param));
                }
            }
            if (!rows.isEmpty()) {
                entries.add(new Entry(section, null, null));
                entries.addAll(rows);
            }
        }
        return entries;
    }

    private final class GlassEditorPopover implements PopoverHost.PopoverContent {
        private final PopoverHost colorPopover = new PopoverHost(NESTED_PANEL_LAYER);
        private final List<ResetButton> presetButtons = new ArrayList<>();
        private final List<Entry> entries = LiquidGlassOptionWidget.this.advancedEntries();
        private final List<SliderControl> liveSliders = new ArrayList<>();
        private final List<Swatch> liveSwatches = new ArrayList<>();
        private final List<ResetMark> liveResets = new ArrayList<>();
        private final PressGate press = new PressGate();
        private final Category basicTab = Category.builder(BASIC_LABEL).build();
        private final Category advancedTab = Category.builder(ADVANCED_LABEL).build();
        private CategoryTabBar tabBar;
        private SliderControl draggingSlider;
        private boolean toggleLive;
        private boolean advanced;
        private float tabAnim;
        private float switchFade = 1f;
        private float scroll;
        private float scrollTarget;
        private float viewX0;
        private float viewY0;
        private float viewX1;
        private float viewY1;
        private float tabsX0;
        private float tabsY0;
        private float tabsW;
        private float tabsH;
        private Swatch pickerAnchor;
        private boolean pickerCovers;
        private float cover;

        private float s() {
            return LiquidGlassOptionWidget.this.uiScale;
        }

        private void ensurePresetButtons(final int width, final int height) {
            if (!this.presetButtons.isEmpty() && this.presetButtons.get(0).getWidth() == width && this.presetButtons.get(0).getHeight() == height) {
                return;
            }
            this.presetButtons.clear();
            for (final LiquidGlass.Preset preset : LiquidGlassOptionWidget.this.presets()) {
                this.presetButtons.add(new ResetButton(0, 0, width, height, preset.name(), () -> LiquidGlassOptionWidget.this.mutate(glass -> DEFAULT_PRESET.equals(preset.name()) ? preset.look() : glass.withLook(preset.look())), PopoverHost.CONTENT_LAYER));
            }
        }

        @Override
        public int preferredWidth() {
            return Math.round(POPOVER_WIDTH * this.s());
        }

        @Override
        public int preferredHeight() {
            return Math.round(LiquidGlassOptionWidget.this.computeLayout(0).bottom());
        }

        @Override
        public float panelRefractionFactor() {
            return PANEL_REFRACTION_IOR;
        }

        @Override
        public GlassStyle originStyle() {
            return LiquidGlassOptionWidget.this.editPillStyle.scaled(this.s())
                .layer(PopoverHost.PANEL_LAYER);
        }

        @Override
        public void onClosed() {
            this.colorPopover.close();
            this.draggingSlider = null;
            LiquidGlassOptionWidget.this.shadowsToggle.settle();
            LiquidGlassOptionWidget.this.colorTarget = null;
            LiquidGlassOptionWidget.this.popoverActive = false;
        }

        @Override
        public boolean hasTriggerHandoff() {
            return true;
        }

        @Override
        public void extractTriggerHandoff(final WLGraphics2D graphics, final float handoff) {
            LiquidGlassOptionWidget.this.extractPillLabel(graphics, handoff);
        }

        private float contentHeight() {
            final float s = this.s();
            float h = 0f;
            for (final Entry entry : this.entries) {
                h += entry.header() != null ? SECTION_HEADER_H * s : CARD_ROW_H * s;
            }
            return h;
        }

        private float maxScroll() {
            return Math.max(0f, this.contentHeight() - (this.viewY1 - this.viewY0));
        }

        @Override
        public void extract(final WLGraphics2D graphics, final int panelX, final int panelY, final int panelW, final int panelH, final int mouseX, final int mouseY, final float delta, final float reveal) {
            final float s = this.s();
            final LiquidGlass glass = LiquidGlassOptionWidget.this.value();
            if (!this.colorPopover.isOpen()) {
                LiquidGlassOptionWidget.this.colorTarget = null;
                LiquidGlassOptionWidget.this.syncTintColor();
            }
            final float dtSeconds = delta / 20f;
            final float coverTarget = this.colorPopover.isOpen() && this.pickerCovers ? 1f : 0f;
            this.cover = MathUtils.clamp(this.cover + Math.signum(coverTarget - this.cover) * dtSeconds * COVER_FADE_SPEED, Math.min(this.cover, coverTarget), Math.max(this.cover, coverTarget));
            this.tabAnim = MathUtils.approach(this.tabAnim, this.advanced ? 1f : 0f, TAB_SPEED, dtSeconds);
            this.switchFade = MathUtils.approach(this.switchFade, 1f, SWITCH_FADE_SPEED, dtSeconds);
            this.scroll += (this.scrollTarget - this.scroll) * MathUtils.clamp(dtSeconds * SCROLL_EASE, 0f, 1f);
            final float shown = 1f - this.cover;
            final Layout l = LiquidGlassOptionWidget.this.computeLayout(panelY);
            final float x0 = panelX + LiquidGlassOptionWidget.this.pad();
            final float x1 = panelX + panelW - LiquidGlassOptionWidget.this.pad();
            final float cx = (x0 + x1) / 2f;
            final Matrix3x2fStack pose = graphics.pose();
            final WLRect outerScissor = graphics.scissor();
            graphics.disableScissor();
            this.colorPopover.extract(graphics, mouseX, mouseY, delta);
            if (outerScissor != null) {
                graphics.enableScissor(outerScissor.left(), outerScissor.top(), outerScissor.left() + outerScissor.width(), outerScissor.top() + outerScissor.height());
            }
            this.liveSliders.clear();
            this.liveSwatches.clear();
            this.liveResets.clear();
            this.toggleLive = false;
            if (shown <= 0f) {
                return;
            }
            int section = 0;
            float a = Materialize.enter(pose, Materialize.stagger(reveal, section++, SECTIONS), cx, l.titleTop() + l.titleSize() / 2f, s) * shown;
            Fonts.SFPRO_DISPLAY_BOLD.extract(graphics, LiquidGlassOptionWidget.this.option.getName(), x0, l.titleTop(), l.titleSize(), ColorUtils.withAlpha(LABEL_COLOR(), a));
            this.extractTabs(graphics, x1, l.titleTop() + l.titleSize() / 2f, mouseX, mouseY, delta, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section++, SECTIONS), cx, (l.previewY0() + l.previewY1()) / 2f, s) * shown;
            this.extractPreview(graphics, glass, x0, l.previewY0(), x1, l.previewY1(), a);
            Materialize.exit(pose);
            final List<LiquidGlass.Preset> presetList = LiquidGlassOptionWidget.this.presets();
            final int presets = presetList.size();
            final float presetGap = PRESET_GAP * s;
            final float presetW = (x1 - x0 - presetGap * (presets - 1)) / presets;
            this.ensurePresetButtons(Math.round(presetW), Math.round(l.presetH()));
            final float presetAlpha = Materialize.stagger(reveal, section++, SECTIONS) * shown;
            for (int i = 0; i < presets; i++) {
                final ResetButton button = this.presetButtons.get(i);
                button.setX(Math.round(x0 + i * (presetW + presetGap)));
                button.setY(Math.round(l.presetY0()));
                button.setAlpha(presetAlpha);
                graphics.widget(button, mouseX, mouseY, delta);
            }
            final int basicCount = LiquidGlassOptionWidget.this.basicRows().size();
            final float basicH = l.rowH() * basicCount;
            final float fullH = l.rowH() * l.rowCount();
            final float cardH = Mth.lerp(this.tabAnim, basicH, fullH);
            final float cardY1 = l.cardY0() + cardH;
            final float cardCy = l.cardY0() + cardH / 2f;
            a = Materialize.enter(pose, Materialize.stagger(reveal, section, SECTIONS), cx, cardCy, s) * shown;
            graphics.glass()
                .dimensions(x0, l.cardY0(), x1 - x0, cardH)
                .cornerRadius(CARD_RADIUS * s)
                .style(PopoverHost.surfaceStyle().layer(CARD_LAYER).fadeKey(LiquidGlassOptionWidget.this.cardFadeKey).scaled(s).opacity(a))
                .extract();
            this.viewX0 = x0;
            this.viewX1 = x1;
            this.viewY0 = l.cardY0();
            this.viewY1 = cardY1;
            final float contentAlpha = a * this.switchFade;
            if (this.advanced) {
                this.extractAdvanced(graphics, glass, x0, x1, l.rowH(), dtSeconds, mouseX, mouseY, delta, contentAlpha);
            } else {
                this.extractBasic(graphics, glass, x0, x1, l, dtSeconds, mouseX, mouseY, delta, contentAlpha);
            }
            Materialize.exit(pose);
        }

        private void extractTabs(final WLGraphics2D graphics, final float right, final float centerY, final int mouseX, final int mouseY, final float delta, final float alpha) {
            final float s = this.s();
            final boolean tabbed = !this.entries.isEmpty();
            this.tabsW = tabbed ? TABS_WIDTH * s : 0f;
            this.tabsH = TABS_HEIGHT * s;
            this.tabsX0 = right - this.tabsW;
            this.tabsY0 = centerY - this.tabsH / 2f;
            final int x = Math.round(this.tabsX0);
            final int y = Math.round(this.tabsY0);
            if (tabbed && this.tabBar == null) {
                this.tabBar = new CategoryTabBar(List.of(this.basicTab, this.advancedTab), category -> this.setTab(category == this.advancedTab), () -> this.advanced ? this.advancedTab : this.basicTab, null, x, y, Math.round(this.tabsH))
                    .fixedWidth(Math.round(this.tabsW))
                    .layers(TAB_LAYER);
            }
            if (tabbed) {
                this.tabBar.place(x, y);
                this.tabBar.setAlpha(alpha);
                this.tabBar.solidAccent(this.colorPopover.isOpen());
                this.tabsX0 = this.tabBar.getX();
                this.tabsW = this.tabBar.getWidth();
            }
            final float iconSize = Type.SUBHEADLINE.size() * s * RESET_SIZE_RATIO;
            final float pasteX = this.tabsX0 - (tabbed ? HEADER_RESET_GAP * s : 0f) - iconSize;
            final float copyX = pasteX - HEADER_ICON_GAP * s - iconSize;
            this.extractHeaderIcon(graphics, Icons.PASTE, pasteX, centerY, iconSize, LiquidGlassOptionWidget.this::pasteStyle, mouseX, mouseY, alpha);
            this.extractHeaderIcon(graphics, Icons.COPY, copyX, centerY, iconSize, LiquidGlassOptionWidget.this::copyStyle, mouseX, mouseY, alpha);
            if (!LiquidGlassOptionWidget.this.value().equals(LiquidGlassOptionWidget.this.defaults())) {
                final float iconX = copyX - HEADER_RESET_GAP * s - iconSize;
                this.extractResetIcon(graphics, iconX, centerY, iconSize, LiquidGlassOptionWidget.this::resetAll, mouseX, mouseY, alpha);
            }
            if (!tabbed) {
                return;
            }
            ResetButton.lift(true, TAB_LAYER + 1, () -> this.tabBar.extractInlineLabels(graphics));
            graphics.widget(this.tabBar, mouseX, mouseY, delta);
        }

        private void extractResetIcon(final WLGraphics2D graphics, final float x, final float centerY, final float size, final Runnable action, final int mouseX, final int mouseY, final float alpha) {
            this.extractHeaderIcon(graphics, Icons.RESET, x, centerY, size, action, mouseX, mouseY, alpha);
        }

        private void extractHeaderIcon(final WLGraphics2D graphics, final Icons.Icon icon, final float x, final float centerY, final float size, final Runnable action, final int mouseX, final int mouseY, final float alpha) {
            final float slop = RESET_SLOP * this.s();
            final float y = centerY - size / 2f;
            final ResetMark mark = new ResetMark(action, x - slop, y - slop, x + size + slop, y + size + slop);
            this.liveResets.add(mark);
            final boolean hovered = !this.colorPopover.isOpen() && mark.contains(mouseX, mouseY);
            WLRenderSystem.cursors().requestIf(hovered, Cursors.Cursor.POINTER);
            final int color = hovered ? Theme.get().label() : Theme.get().tertiaryLabel();
            icon.extract(graphics, x, y, size, ColorUtils.withAlpha(color, alpha));
        }

        private void extractRowReset(final WLGraphics2D graphics, final String label, final float x, final float rowY, final float rowH, final float labelSize, final boolean changed, final Runnable action, final int mouseX, final int mouseY, final float alpha) {
            if (!changed) {
                return;
            }
            final float size = labelSize * RESET_SIZE_RATIO;
            final float iconX = x + Fonts.SFPRO_DISPLAY.width(label, labelSize) + RESET_GAP * this.s();
            this.extractResetIcon(graphics, iconX, rowY + rowH / 2f, size, action, mouseX, mouseY, alpha);
        }

        private void extractBasic(final WLGraphics2D graphics, final LiquidGlass glass, final float x0, final float x1, final Layout l, final float dtSeconds, final int mouseX, final int mouseY, final float delta, final float a) {
            final float s = this.s();
            final float hair = WLScreen.hairlinePx();
            final float rowInset = ROW_INSET * s;
            final List<Row> rows = LiquidGlassOptionWidget.this.basicRows();
            LiquidGlassOptionWidget.this.shadowAvailability = MathUtils.approach(LiquidGlassOptionWidget.this.shadowAvailability, glass.shadows() ? 1f : 0f, SHADOW_AVAILABILITY_SPEED, dtSeconds);
            for (int i = 1; i < rows.size(); i++) {
                final float sy = l.rowY(i);
                graphics.fill(x0 + rowInset, sy, x1 - rowInset, sy + hair, ColorUtils.withAlpha(Theme.get().separator(), a), null);
            }
            final float rowLabelSize = Type.SUBHEADLINE.size() * s;
            final float rowTextX = x0 + rowInset;
            final float rowCtrlX1 = x1 - rowInset;
            final float ctrlX0 = rowTextX + SETTINGS_LABEL_COLUMN * s;
            for (int i = 0; i < rows.size(); i++) {
                final Row row = rows.get(i);
                final float rowY = l.rowY(i);
                this.extractRowLabel(graphics, row.label, rowTextX, rowY, l.rowH(), rowLabelSize, Theme.get().label(), a);
                this.extractRowReset(graphics, row.label, rowTextX, rowY, l.rowH(), rowLabelSize, LiquidGlassOptionWidget.this.rowChanged(row), () -> LiquidGlassOptionWidget.this.resetRow(row), mouseX, mouseY, a);
                if (row == Row.TINT) {
                    this.extractSwatch(graphics, null, LiquidGlassOptionWidget.this.displayTint(glass), rowCtrlX1, rowY, l.rowH(), mouseX, mouseY, a);
                    continue;
                }
                if (row == Row.SHADOWS) {
                    LiquidGlassOptionWidget.this.shadowsToggle.extract(graphics, dtSeconds, a, rowCtrlX1, rowY, l.rowH());
                    this.toggleLive = true;
                    continue;
                }
                final SliderControl slider = LiquidGlassOptionWidget.this.sliderFor(row);
                final boolean shadowRow = shadowRow(row);
                slider.setAvailability(shadowRow ? LiquidGlassOptionWidget.this.shadowAvailability : 1f);
                slider.extractInRow(graphics, dtSeconds, ctrlX0, rowCtrlX1, rowY, l.rowH(), a, mouseX, mouseY, delta);
                if (!shadowRow || glass.shadows()) {
                    this.liveSliders.add(slider);
                }
            }
        }

        private void extractAdvanced(final WLGraphics2D graphics, final LiquidGlass glass, final float x0, final float x1, final float rowH, final float dtSeconds, final int mouseX, final int mouseY, final float delta, final float a) {
            final float s = this.s();
            this.scrollTarget = MathUtils.clamp(this.scrollTarget, 0f, this.maxScroll());
            this.scroll = MathUtils.clamp(this.scroll, 0f, this.maxScroll());
            final float hair = WLScreen.hairlinePx();
            final float rowInset = ROW_INSET * s;
            final float rowLabelSize = Type.SUBHEADLINE.size() * s;
            final float headerSize = Type.FOOTNOTE.size() * s;
            final float rowTextX = x0 + rowInset;
            final float rowCtrlX1 = x1 - rowInset;
            final float ctrlX0 = rowTextX + SETTINGS_LABEL_COLUMN * s;
            graphics.enableScissorWithin(this.viewX0, this.viewY0, this.viewX1, this.viewY1);
            try {
                float y = this.viewY0 - this.scroll;
                Entry previous = null;
                for (final Entry entry : this.entries) {
                    final float h = entry.header() != null ? SECTION_HEADER_H * s : rowH;
                    final boolean visible = y + h > this.viewY0 && y < this.viewY1;
                    if (visible && entry.header() != null) {
                        final float baseline = y + h - HEADER_BASELINE_INSET * s;
                        Fonts.SFPRO_DISPLAY_BOLD.extract(graphics, entry.header().label().toUpperCase(java.util.Locale.ROOT), rowTextX, Fonts.SFPRO_DISPLAY_BOLD.topForBaseline(baseline, headerSize), headerSize, ColorUtils.withAlpha(Theme.get().secondaryLabel(), a));
                    } else if (visible) {
                        if (previous != null && previous.header() == null) {
                            graphics.fill(rowTextX, y, rowCtrlX1, y + hair, ColorUtils.withAlpha(Theme.get().separator(), a), null);
                        }
                        final boolean rowVisible = y >= this.viewY0 - 0.5f && y + h <= this.viewY1 + 0.5f;
                        if (entry.row() != null) {
                            this.extractRowLabel(graphics, entry.row().label, rowTextX, y, h, rowLabelSize, Theme.get().label(), a);
                            final Row row = entry.row();
                            this.extractRowReset(graphics, row.label, rowTextX, y, h, rowLabelSize, LiquidGlassOptionWidget.this.rowChanged(row), () -> LiquidGlassOptionWidget.this.resetRow(row), mouseX, mouseY, a);
                            final SliderControl slider = LiquidGlassOptionWidget.this.sliderFor(entry.row());
                            slider.extractInRow(graphics, dtSeconds, ctrlX0, rowCtrlX1, y, h, a, mouseX, mouseY, delta);
                            if (rowVisible) {
                                this.liveSliders.add(slider);
                            }
                        } else {
                            this.extractParamRow(graphics, glass, entry.param(), rowTextX, ctrlX0, rowCtrlX1, y, h, rowLabelSize, dtSeconds, mouseX, mouseY, delta, a, rowVisible);
                        }
                    }
                    previous = entry;
                    y += h;
                }
            } finally {
                graphics.disableScissor();
            }
            this.extractScrollbar(graphics, x1, a);
        }

        private void extractParamRow(final WLGraphics2D graphics, final LiquidGlass glass, final GlassParam param, final float rowTextX, final float ctrlX0, final float rowCtrlX1, final float y, final float h, final float labelSize, final float dtSeconds, final int mouseX, final int mouseY, final float delta, final float a, final boolean interactive) {
            this.extractRowLabel(graphics, param.label(), rowTextX, y, h, labelSize, Theme.get().label(), a);
            this.extractRowReset(graphics, param.label(), rowTextX, y, h, labelSize, glass.advanced().containsKey(param), () -> LiquidGlassOptionWidget.this.resetParam(param), mouseX, mouseY, a);
            if (param.isColor()) {
                this.extractSwatch(graphics, param, (int) LiquidGlassOptionWidget.this.paramValue(param), rowCtrlX1, y, h, mouseX, mouseY, a);
                return;
            }
            final SliderControl slider = LiquidGlassOptionWidget.this.paramSlider(param);
            slider.extractInRow(graphics, dtSeconds, ctrlX0, rowCtrlX1, y, h, a, mouseX, mouseY, delta);
            if (interactive) {
                this.liveSliders.add(slider);
            }
        }

        private void extractScrollbar(final WLGraphics2D graphics, final float x1, final float a) {
            final float max = this.maxScroll();
            if (max <= 0f) {
                return;
            }
            final float s = this.s();
            final float viewH = this.viewY1 - this.viewY0;
            final float inset = SCROLLBAR_INSET * s;
            final float trackH = viewH - inset * 2f;
            final float thumbH = Math.max(SCROLLBAR_MIN * s, trackH * viewH / this.contentHeight());
            final float thumbY = this.viewY0 + inset + (trackH - thumbH) * (this.scroll / max);
            final float w = SCROLLBAR_WIDTH * s;
            final float bx = x1 - inset - w;
            final int color = ColorUtils.withAlpha(Theme.get().tertiaryLabel(), a);
            graphics.fillRoundedGradient(bx, thumbY, bx + w, thumbY + thumbH, color, color, color, color, w / 2f);
        }

        private void extractPreview(final WLGraphics2D graphics, final LiquidGlass glass, final float x0, final float y0, final float x1, final float y1, final float alpha) {
            final float s = this.s();
            WLRenderSystem.contentStratum().beginPopover(PopoverHost.PANEL_LAYER);
            try {
                this.extractScene(graphics, x0, y0, x1, y1, alpha);
            } finally {
                WLRenderSystem.contentStratum().endPopover();
            }
            final float wantedW = LiquidGlassOptionWidget.this.option.getGlassPreviewWidth();
            final float wantedH = LiquidGlassOptionWidget.this.option.getGlassPreviewHeight();
            final float roomW = (x1 - x0) - PREVIEW_GLASS_MARGIN * 2f * s;
            final float roomH = (y1 - y0) - PREVIEW_GLASS_MARGIN * 2f * s;
            final float glassW = wantedW > 0f ? Math.min(wantedW * s, roomW) : (x1 - x0) * PREVIEW_GLASS_WIDTH;
            final float glassH = wantedH > 0f ? Math.min(wantedH * s, roomH) : (y1 - y0) - PREVIEW_GLASS_INSET * 2f * s;
            final float gx = (x0 + x1) / 2f - glassW / 2f;
            final float gy = (y0 + y1) / 2f - glassH / 2f;
            final Runnable draw = () -> graphics.glass()
                .dimensions(gx, gy, glassW, glassH)
                .cornerRadius(glass.cornerRadius(s, glassW, glassH))
                .style(LiquidGlassOptionWidget.this.previewStyle(glass, PREVIEW_LAYER, s, LiquidGlassOptionWidget.this.editorPreviewFadeKey).opacity(alpha))
                .extract();
            if (LiquidGlassOptionWidget.this.option.isMenuGlass()) {
                draw.run();
            } else {
                OldSurface.hudPreview(draw);
            }
        }

        private void extractScene(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final float alpha) {
            final float s = this.s();
            final float t = (System.nanoTime() % 3_600_000_000_000L) / 1_000_000_000f;
            final float radius = PREVIEW_RADIUS * s;
            final float hue = t * SKY_HUE_SPEED;
            graphics.fillRoundedGradient(x0, y0, x1, y1, sky(hue, alpha), sky(hue + 0.12f, alpha), sky(hue + 0.33f, alpha), sky(hue + 0.21f, alpha), radius);
            final float stripeW = STRIPE_WIDTH * s;
            final float spacing = STRIPE_SPACING * s;
            final int stripe = ColorUtils.withAlpha(0xFFFFFFFF, STRIPE_ALPHA * alpha);
            final float drift = (t * STRIPE_SPEED * s) % spacing;
            final float fade = STRIPE_FADE * s;
            for (float sx = x0 - spacing + drift; sx < x1; sx += spacing) {
                final float edge = Math.min(sx - x0 - radius, x1 - radius - (sx + stripeW));
                final float k = Math.max(0f, Math.min(1f, edge / fade));
                if (k <= 0f) {
                    continue;
                }
                final int color = ColorUtils.withAlpha(stripe, k * k * (3f - 2f * k));
                graphics.fillRoundedGradient(sx, y0, sx + stripeW, y1, color, color, color, color, stripeW / 2f);
            }
            final float w = x1 - x0;
            final float h = y1 - y0;
            for (final float[] orb : ORBS) {
                final float r = orb[0] * s;
                final float cx = x0 + r + (w - r * 2f) * (0.5f + 0.5f * (float) Math.sin(t * orb[1] + orb[3]));
                final float cy = y0 + r + (h - r * 2f) * (0.5f + 0.5f * (float) Math.sin(t * orb[2] + orb[4]));
                final int color = ColorUtils.withAlpha(WLColor.getHSBColor(orb[5] + hue, 0.75f, 1f).getRGB() | 0xFF000000, alpha);
                graphics.fillRoundedGradient(cx - r, cy - r, cx + r, cy + r, color, color, color, color, r);
            }
        }

        private static int sky(final float hue, final float alpha) {
            return ColorUtils.withAlpha(WLColor.getHSBColor(hue - (float) Math.floor(hue), SKY_SATURATION, SKY_BRIGHTNESS).getRGB() | 0xFF000000, alpha);
        }

        private void extractSwatch(final WLGraphics2D graphics, final GlassParam target, final int rgb, final float rowCtrlX1, final float rowY, final float rowH, final int mouseX, final int mouseY, final float alpha) {
            final float swatchSize = rowH * SWATCH_RATIO;
            final float swatchX0 = rowCtrlX1 - swatchSize;
            final float swatchY0 = rowY + (rowH - swatchSize) / 2f;
            final Swatch swatch = new Swatch(target, swatchX0, swatchY0, swatchSize);
            this.liveSwatches.add(swatch);
            if (this.colorPopover.isOpen() && LiquidGlassOptionWidget.this.colorTarget == target) {
                return;
            }
            WLRenderSystem.cursors().requestIf(swatch.contains(mouseX, mouseY, 0f), Cursors.Cursor.POINTER);
            graphics.glass()
                .dimensions(swatchX0, swatchY0, swatchSize, swatchSize)
                .cornerRadius(swatchSize * 0.3f)
                .style(new GlassStyle()
                    .blurRadius(LiquidGlassConstants.BLUR_POPOVER)
                    .layer(EDITOR_CONTENT_LAYER)
                    .fadeKey(LiquidGlassOptionWidget.this.tintSwatchFadeKey + (target == null ? 0 : 1 + target.ordinal()))
                    .tint(rgb & 0xFFFFFF, 1.25f)
                    .shadow(0f, 0f, 0f, 0f)
                    .shadowColor(Theme.get().shadowColor(), 0f)
                    .scaled(this.s())
                    .opacity(alpha))
                .extract();
        }

        private void extractRowLabel(final WLGraphics2D graphics, final String text, final float x, final float rowY, final float rowH, final float size, final int color, final float alpha) {
            final float cap = size * 0.59043f;
            final float baseline = rowY + rowH / 2f + cap * 0.5f;
            Fonts.SFPRO_DISPLAY.extract(graphics, text, x, Fonts.SFPRO_DISPLAY.topForBaseline(baseline, size), size, ColorUtils.withAlpha(color, alpha));
        }

        private void openColorPicker(final Swatch swatch, final int panelX, final int panelW) {
            LiquidGlassOptionWidget.this.colorTarget = swatch.target();
            LiquidGlassOptionWidget.this.syncTintColor();
            this.pickerAnchor = swatch;
            final LiquidRect triggerAnchor = new LiquidRect(swatch.x0(), swatch.y0(), swatch.size(), swatch.size(), swatch.size() * 0.3f);
            final var window = Minecraft.getInstance().getWindow();
            final int screenW = window.getGuiScaledWidth();
            final int screenH = window.getGuiScaledHeight();
            final ColorPickerPopover picker = new ColorPickerPopover();
            final int pickerW = picker.preferredWidth();
            final int gap = Math.round(NESTED_PICKER_GAP * this.s());
            final int edgeMargin = Math.round(NESTED_PICKER_EDGE_MARGIN * this.s());
            final int rightX = panelX + panelW + gap;
            final int leftX = panelX - gap - pickerW;
            final int boundsX;
            if (rightX + pickerW <= screenW - edgeMargin) {
                boundsX = rightX;
            } else if (leftX >= edgeMargin) {
                boundsX = leftX;
            } else {
                boundsX = Math.max(edgeMargin, Math.min(rightX, screenW - edgeMargin - pickerW));
            }
            this.pickerCovers = boundsX < panelX + panelW && boundsX + pickerW > panelX;
            final int pickerH = picker.preferredHeight();
            final int margin = Math.round(PopoverHost.screenMargin());
            int boundsY = Math.round(swatch.y0() + swatch.size() / 2f - pickerH / 2f);
            boundsY = Math.max(margin, Math.min(boundsY, screenH - margin - pickerH));
            this.colorPopover.openCentered(triggerAnchor, boundsX, boundsY, pickerW, pickerH, screenW, screenH, picker);
        }

        private boolean inView(final double mx, final double my) {
            return inRect(mx, my, this.viewX0, this.viewY0, this.viewX1, this.viewY1);
        }

        private void setTab(final boolean advanced) {
            if (this.advanced == advanced) {
                return;
            }
            this.advanced = advanced;
            this.switchFade = 0f;
            this.draggingSlider = null;
            LiquidGlassOptionWidget.this.shadowsToggle.cancel();
            for (final SliderControl slider : this.liveSliders) {
                slider.setFieldFocused(false);
            }
        }

        @Override
        public boolean mouseClickedOutside(final MouseButtonEvent event, final boolean doubleClick) {
            return this.colorPopover.isOpen() && this.colorPopover.mouseClicked(event, doubleClick);
        }

        @Override
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick, final int panelX, final int panelY, final int panelW, final int panelH) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.mouseClicked(event, doubleClick);
            }
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            final double mx = event.x();
            final double my = event.y();
            if (this.tabBar != null && this.tabBar.isMouseOver(mx, my)) {
                return this.tabBar.mouseClicked(event, doubleClick);
            }
            for (final ResetMark mark : this.liveResets) {
                if (mark.contains(mx, my) && (my < this.viewY0 || this.inView(mx, my))) {
                    return this.press.arm(mark::contains, mark.action());
                }
            }
            for (final ResetButton button : this.presetButtons) {
                if (button.active && button.isMouseOver(mx, my)) {
                    return button.mouseClicked(event, doubleClick);
                }
            }
            final boolean inView = this.inView(mx, my);
            SliderControl clickedField = null;
            if (inView) {
                for (final SliderControl slider : this.liveSliders) {
                    if (slider.isOverField(mx, my)) {
                        clickedField = slider;
                    }
                }
            }
            for (final SliderControl slider : LiquidGlassOptionWidget.this.allSliders()) {
                slider.setFieldFocused(slider == clickedField);
            }
            if (clickedField != null) {
                clickedField.fieldClicked(event, doubleClick);
                return true;
            }
            if (!inView) {
                return true;
            }
            if (this.toggleLive && LiquidGlassOptionWidget.this.shadowsToggle.mouseClicked(event)) {
                return true;
            }
            for (final SliderControl slider : this.liveSliders) {
                if (slider.isOverTrack(mx, my)) {
                    this.draggingSlider = slider;
                    slider.startDrag(mx);
                    return true;
                }
            }
            final float slop = 2f * this.s();
            for (final Swatch swatch : this.liveSwatches) {
                if (swatch.contains(mx, my, slop) && (swatch.target() == null || this.inView(mx, my))) {
                    return this.press.arm((px, py) -> swatch.contains(px, py, slop), () -> this.openColorPicker(swatch, panelX, panelW));
                }
            }
            return true;
        }

        @Override
        public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY, final int panelX, final int panelY, final int panelW, final int panelH) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.mouseDragged(event, dragX, dragY);
            }
            if (this.tabBar != null && this.tabBar.mouseDragged(event, dragX, dragY)) {
                return true;
            }
            if (this.draggingSlider != null) {
                this.draggingSlider.dragTo(event.x());
                return true;
            }
            if (LiquidGlassOptionWidget.this.shadowsToggle.mouseDragged(event)) {
                return true;
            }
            for (final SliderControl slider : LiquidGlassOptionWidget.this.allSliders()) {
                if (slider.isFieldFocused()) {
                    return slider.fieldDragged(event, dragX, dragY);
                }
            }
            for (final ResetButton button : this.presetButtons) {
                if (button.mouseDragged(event, dragX, dragY)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean mouseReleased(final MouseButtonEvent event) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.mouseReleased(event);
            }
            boolean handled = this.tabBar != null && this.tabBar.mouseReleased(event);
            handled |= this.press.release(event.x(), event.y());
            handled |= LiquidGlassOptionWidget.this.shadowsToggle.mouseReleased(event);
            for (final ResetButton button : this.presetButtons) {
                handled |= button.mouseReleased(event);
            }
            if (this.draggingSlider != null) {
                this.draggingSlider.release();
                this.draggingSlider = null;
                return true;
            }
            return handled;
        }

        @Override
        public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX, final double scrollY, final int panelX, final int panelY, final int panelW, final int panelH) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
            }
            if (!this.advanced || !this.inView(mouseX, mouseY)) {
                return false;
            }
            this.scrollTarget = MathUtils.clamp(this.scrollTarget - (float) scrollY * CARD_ROW_H * SCROLL_ROWS * this.s(), 0f, this.maxScroll());
            return true;
        }

        @Override
        public boolean keyPressed(final KeyEvent event) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.keyPressed(event);
            }
            for (final SliderControl slider : LiquidGlassOptionWidget.this.allSliders()) {
                if (slider.isFieldFocused()) {
                    return slider.fieldKeyPressed(event);
                }
            }
            return false;
        }

        @Override
        public boolean charTyped(final CharacterEvent event) {
            if (this.colorPopover.isOpen()) {
                return this.colorPopover.charTyped(event);
            }
            for (final SliderControl slider : LiquidGlassOptionWidget.this.allSliders()) {
                if (slider.isFieldFocused()) {
                    return slider.fieldCharTyped(event);
                }
            }
            return false;
        }
    }

    private final class ColorPickerPopover implements PopoverHost.PopoverContent {
        private static final float WIDTH = 200f;
        private static final int PICKER_SECTIONS = 6;
        private Drag drag = Drag.NONE;

        private enum Drag {
            NONE,
            BOX,
            HUE
        }

        private float s() {
            return LiquidGlassOptionWidget.this.uiScale;
        }

        @Override
        public int preferredWidth() {
            return Math.round(WIDTH * this.s());
        }

        @Override
        public int preferredHeight() {
            return Math.round(this.layout(0, this.preferredWidth()).bottom());
        }

        @Override
        public float panelRefractionFactor() {
            return PANEL_REFRACTION_IOR;
        }

        @Override
        public GlassStyle originStyle() {
            return new GlassStyle()
                .blurRadius(LiquidGlassConstants.BLUR_POPOVER)
                .layer(NESTED_PANEL_LAYER)
                .tint(LiquidGlassOptionWidget.this.tintColor.getRGB() & 0x00FFFFFF, 1.25f);
        }

        @Override
        public int bloomColor() {
            return 0x50000000 | (LiquidGlassOptionWidget.this.tintColor.getRGB() & 0x00FFFFFF);
        }

        private record PickerLayout(float boxY0, float boxY1, float hueY0, float hexY0, float rgbY0, float popularLabelY, float popularSwatchY, float favoritesLabelY, float favoritesSwatchY, float bottom) {
        }

        private PickerLayout layout(final int panelY, final int panelW) {
            final float s = this.s();
            final float pad = LiquidGlassOptionWidget.this.pad();
            final float gap = LiquidGlassOptionWidget.this.gap();
            final float available = panelW - pad * 2f;
            final float swSize = LiquidGlassOptionWidget.this.pickerSwatchSize(panelW);
            final float labelBlock = PICKER_SWATCH_ROW_LABEL_H * s + PICKER_SWATCH_LABEL_GAP * s;
            final float boxY0 = panelY + pad;
            final float boxY1 = boxY0 + available * PICKER_BOX_ASPECT;
            final float hueY0 = boxY1 + gap;
            final float hexY0 = hueY0 + PICKER_HUE_H * s + gap;
            final float rgbY0 = hexY0 + PICKER_HEX_ROW_H * s + gap;
            final float popularLabelY = rgbY0 + PICKER_HEX_ROW_H * s + gap;
            final float popularSwatchY = popularLabelY + labelBlock;
            final float favoritesLabelY = popularSwatchY + swSize + gap;
            final float favoritesSwatchY = favoritesLabelY + labelBlock;
            return new PickerLayout(boxY0, boxY1, hueY0, hexY0, rgbY0, popularLabelY, popularSwatchY, favoritesLabelY, favoritesSwatchY, favoritesSwatchY + swSize + pad);
        }

        @Override
        public void extract(final WLGraphics2D graphics, final int panelX, final int panelY, final int panelW, final int panelH, final int mouseX, final int mouseY, final float delta, final float reveal) {
            final float s = this.s();
            final ColorPickerBody body = LiquidGlassOptionWidget.this.colorPickerBody;
            final float x0 = panelX + LiquidGlassOptionWidget.this.pad();
            final float x1 = panelX + panelW - LiquidGlassOptionWidget.this.pad();
            final float cx = (x0 + x1) / 2f;
            final PickerLayout l = this.layout(panelY, panelW);
            final float dtSeconds = delta / 20f;
            final float swSize = LiquidGlassOptionWidget.this.pickerSwatchSize(panelW);
            final float labelBlock = PICKER_SWATCH_ROW_LABEL_H * s + PICKER_SWATCH_LABEL_GAP * s;
            final Matrix3x2fStack pose = graphics.pose();
            int section = 0;
            float a = Materialize.enter(pose, Materialize.stagger(reveal, section++, PICKER_SECTIONS), cx, (l.boxY0() + l.boxY1()) / 2f, s);
            body.extractBox(graphics, dtSeconds, x0, x1, l.boxY0(), l.boxY1(), this.drag == Drag.BOX, mouseX, mouseY, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section++, PICKER_SECTIONS), cx, l.hueY0() + PICKER_HUE_H * s / 2f, s);
            body.extractHueStrip(graphics, dtSeconds, x0, x1, l.hueY0(), this.drag == Drag.HUE, mouseX, mouseY, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section++, PICKER_SECTIONS), cx, l.hexY0() + PICKER_HEX_ROW_H * s / 2f, s);
            body.extractHexField(graphics, x0, l.hexY0(), x1 - x0, PICKER_HEX_ROW_H * s, mouseX, mouseY, delta, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section++, PICKER_SECTIONS), cx, l.rgbY0() + PICKER_HEX_ROW_H * s / 2f, s);
            body.extractRgbRow(graphics, x0, x1, l.rgbY0(), PICKER_HEX_ROW_H * s, mouseX, mouseY, delta, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section++, PICKER_SECTIONS), cx, l.popularLabelY() + (labelBlock + swSize) / 2f, s);
            body.extractSwatchLabel(graphics, "Main", x0, l.popularLabelY(), a);
            body.extractPopularRow(graphics, dtSeconds, x0, l.popularSwatchY(), swSize, mouseX, mouseY, a);
            Materialize.exit(pose);
            a = Materialize.enter(pose, Materialize.stagger(reveal, section, PICKER_SECTIONS), cx, l.favoritesLabelY() + (labelBlock + swSize) / 2f, s);
            body.extractFavoritesLabel(graphics, x0, l.favoritesLabelY(), mouseX, mouseY, a);
            body.extractFavoritesRow(graphics, dtSeconds, x0, l.favoritesSwatchY(), swSize, mouseX, mouseY, a);
            Materialize.exit(pose);
        }

        @Override
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick, final int panelX, final int panelY, final int panelW, final int panelH) {
            final int button = event.button();
            if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) {
                return false;
            }
            final ColorPickerBody body = LiquidGlassOptionWidget.this.colorPickerBody;
            final double mx = event.x();
            final double my = event.y();
            final float x0 = panelX + LiquidGlassOptionWidget.this.pad();
            final float x1 = panelX + panelW - LiquidGlassOptionWidget.this.pad();
            final PickerLayout l = this.layout(panelY, panelW);
            final float swSize = LiquidGlassOptionWidget.this.pickerSwatchSize(panelW);
            if (body.handleFavoritesRowClick(event, mx, my, x0, l.favoritesSwatchY(), swSize)) {
                return true;
            }
            if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            if (body.fieldClicked(event, doubleClick, mx, my)) {
                return true;
            }
            if (my >= l.boxY0() && my < l.boxY1()) {
                this.drag = Drag.BOX;
                body.applyBox(mx, my, x0, x1, l.boxY0(), l.boxY1());
                return true;
            }
            if (my >= l.hueY0() && my < l.hueY0() + PICKER_HUE_H * this.s()) {
                this.drag = Drag.HUE;
                body.applyHue(mx, x0, x1);
                return true;
            }
            body.handlePopularRowClick(event, mx, my, x0, l.popularSwatchY(), swSize);
            return true;
        }

        @Override
        public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY, final int panelX, final int panelY, final int panelW, final int panelH) {
            final ColorPickerBody body = LiquidGlassOptionWidget.this.colorPickerBody;
            if (this.drag != Drag.NONE) {
                final PickerLayout l = this.layout(panelY, panelW);
                final float x0 = panelX + LiquidGlassOptionWidget.this.pad();
                final float x1 = panelX + panelW - LiquidGlassOptionWidget.this.pad();
                if (this.drag == Drag.BOX) {
                    body.applyBox(event.x(), event.y(), x0, x1, l.boxY0(), l.boxY1());
                } else {
                    body.applyHue(event.x(), x0, x1);
                }
                return true;
            }
            return body.isFieldFocused() && body.fieldDragged(event, dragX, dragY);
        }

        @Override
        public boolean mouseReleased(final MouseButtonEvent event) {
            LiquidGlassOptionWidget.this.colorPickerBody.release(event.x(), event.y());
            this.drag = Drag.NONE;
            return true;
        }

        @Override
        public boolean keyPressed(final KeyEvent event) {
            final ColorPickerBody body = LiquidGlassOptionWidget.this.colorPickerBody;
            return body.isFieldFocused() && body.fieldKeyPressed(event);
        }

        @Override
        public boolean charTyped(final CharacterEvent event) {
            final ColorPickerBody body = LiquidGlassOptionWidget.this.colorPickerBody;
            return body.isFieldFocused() && body.fieldCharTyped(event);
        }
    }
}
