package main.walksy.lib.core.config.internal;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.option.AvailabilityMode;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionDescription;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;
import main.walksy.lib.api.config.option.builder.LiquidGlassOptionBuilder;
import main.walksy.lib.api.config.value.GlassParam;
import main.walksy.lib.api.config.value.LiquidGlass;
import main.walksy.lib.api.config.value.WLColor;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.old.OldSurface;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.gui.widget.options.control.ControlLayers;
import main.walksy.lib.core.gui.widget.options.category.CategoryTabBar;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.LiquidGlassComposite;
import main.walksy.lib.core.render.glass.LiquidGlassUniforms;
import main.walksy.lib.core.render.glass.SimpleGlass;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.toast.WLToast;
import main.walksy.lib.core.toast.ToastCorner;
import main.walksy.lib.core.toast.WLToastManager;
import main.walksy.lib.api.config.PathUtils;
import net.minecraft.util.Mth;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AppearanceConfig {
    public static final String CATEGORY = "Appearance";
    private static final int BACKGROUND_BLUR_DEFAULT = 15;
    private static final int PREVIOUS_BACKGROUND_BLUR_DEFAULT = 48;
    private static final String GLASS_DEFAULTS_CATEGORY = "Glass Defaults";
    private static final int PERCENT_MIN = 0;
    private static final int PERCENT_MAX = 300;
    private static final int PERCENT_DEFAULT = 100;
    private static final int TOAST_CORNER_RADIUS = 16;
    private static final float TOAST_PREVIEW_WIDTH = 170f;
    private static final float TOAST_PREVIEW_HEIGHT = 44f;
    private static final LiquidGlass LEGACY_TOAST_GLASS = LiquidGlass.CARD.withCornerRadius(TOAST_CORNER_RADIUS);
    private static final LiquidGlass TOAST_GLASS = new LiquidGlass(LiquidKnob.GLASS_BLUR, LiquidGlass.THEME_TINT, 100, LiquidGlass.CARD.refraction(), 100, TOAST_CORNER_RADIUS, LiquidGlass.CARD.lensWidth(), LiquidGlass.CARD.fringe());
    private static final int TOAST_TIME_MIN = 25;
    private static final int TOAST_TIME_MAX = 400;
    private static final int TOAST_SIZE_MIN = 50;
    private static final int TOAST_SIZE_MAX = 200;
    private static final int TOAST_SIZE_DEFAULT = 85;
    private static final int UI_SCALE_MIN = 50;
    private static final int UI_SCALE_MAX = 200;
    private static final int GLASS_RATE_MIN = 10;
    private static final int GLASS_RATE_MAX = 240;
    private static final int GLASS_RATE_DEFAULT = 60;
    private final Map<Surface, LiquidGlass> surfaceGlass = new EnumMap<>(Surface.class);
    private WLColor accent = new WLColor(Theme.DARK.accentRgb());
    private int scrollGlide = 150;
    private UiStyle style = UiStyle.OLD;
    private UiStyle queuedStyle;
    private Theme queuedTheme;
    private ToastCorner toastCorner = ToastCorner.TOP_RIGHT;
    private LiquidGlass toastGlass = TOAST_GLASS;
    private int toastTime = 100;
    private int toastSize = TOAST_SIZE_DEFAULT;
    private int uiScale = PERCENT_DEFAULT;
    private Config config;
    private boolean sidebarCategories;
    private boolean lightMode = true;
    private boolean oldLightMode;
    private boolean focusRing;
    private boolean updateChecks = true;
    private SimpleGlass.Mode simpleGlass = SimpleGlass.Mode.AUTO;
    private boolean limitHudGlass;
    private int hudGlassRate = GLASS_RATE_DEFAULT;
    private boolean limitPanelGlass;
    private int panelGlassRate = GLASS_RATE_DEFAULT;
    private Option<Boolean> updateChecksOption;
    private int savedBackgroundBlurDefault = PREVIOUS_BACKGROUND_BLUR_DEFAULT;

    private enum Surface {
        BACKGROUND("Background", "The main panel and the world behind it", LiquidGlassConstants.BLUR_PANEL, BACKGROUND_BLUR_DEFAULT, 96, 34, 6f, 0f, 18, 180f, 56f, WalksyLibPanelScreen::panelStyle),
        SIDE_PANELS("Side Panels", "The mods list and category rail", 0, 0, 0, 40, 4f, 1f, 12, 150f, 48f, WalksyLibPanelScreen::sidebarStyle),
        TAB_BAR("Tab Bar", "The category strip, search bar and Reset button", 0, 0, 0, 30, 2f, 0f, LiquidGlass.MAX_CORNER_RADIUS, 180f, 26f, CategoryTabBar::barStyle),
        POPOVERS("Popovers", "Dropdowns, color pickers and other floating panels", LiquidGlassConstants.BLUR_POPOVER, 20, 60, 30, 2f, 0f, 14, 160f, 56f, () -> PopoverHost.panelStyle(PopoverHost.PANEL_LAYER)),
        CONTROLS("Controls", "Switches, sliders, buttons, cards and text boxes", LiquidKnob.GLASS_BLUR, LiquidKnob.GLASS_BLUR, LiquidKnob.GLASS_BLUR, 30, 2f, 0f, LiquidGlass.MAX_CORNER_RADIUS, 40f, 24f, () -> LiquidKnob.lensedKnobStyle(ControlLayers.KNOB));

        private final String label;
        private final String description;
        private final int authoredBlur;
        private final LiquidGlass defaults;
        private final LiquidGlass legacyDefaults;
        private final Supplier<GlassStyle> look;
        private final float previewWidth;
        private final float previewHeight;

        Surface(final String label, final String description, final int authoredBlur, final int defaultBlur, final int legacyBlur, final int refraction, final float lensWidth, final float fringe, final int cornerRadius, final float previewWidth, final float previewHeight, final Supplier<GlassStyle> look) {
            this.previewWidth = previewWidth;
            this.previewHeight = previewHeight;
            this.label = label;
            this.description = description;
            this.authoredBlur = authoredBlur;
            this.defaults = new LiquidGlass(defaultBlur, LiquidGlass.THEME_TINT, 100, refraction, 100, cornerRadius, lensWidth, fringe);
            this.legacyDefaults = this.defaults.withBlur(legacyBlur);
            this.look = look;
        }
    }

    public AppearanceConfig() {
        GlassStyle.restyler(this::restyle);
        for (final Surface surface : Surface.values()) {
            this.surfaceGlass.put(surface, surface.defaults);
        }
    }

    public Config config() {
        if (this.config == null) {
            this.updateChecksOption = Options.ofBoolean("Notify For New Updates", this::checksForUpdates, true, this::setUpdateChecks).visibility(() -> false).build();
            this.config = Config.builder()
                .path(PathUtils.ofGlobalDir("walksylib"))
                .sharedFile()
                .seedFrom(PathUtils.ofLibraryDir("walksylib"))
                .movedFrom(PathUtils.ofConfigDir("walksylib-appearance"))
                .category(Category.builder(CATEGORY)
                    .library()
                    .group(OptionGroup.builder("General")
                        .option(Options.ofEnum("Style", this::targetStyle, UiStyle.OLD, this::setStyle, UiStyle.class).saveKey("Menu Style").description(OptionDescription.ofText(() -> this.targetStyle().description())).build())
                        .option(Options.ofBoolean("Light Mode", () -> this.lightMode, true, this::setLightMode).visibility(() -> this.targetStyle() != UiStyle.OLD).build())
                        .option(Options.ofBoolean("Light Mode", () -> this.oldLightMode, false, this::setOldLightMode).saveKey("Old Style Light Mode").visibility(() -> this.targetStyle() == UiStyle.OLD).build())
                        .option(Options.ofNumber("UI Scale", () -> this.uiScale, PERCENT_DEFAULT, this::setUiScale).range(UI_SCALE_MIN, UI_SCALE_MAX, 5).build())
                        .option(Options.ofNumber("Scroll Smoothness", () -> this.scrollGlide, 150, v -> this.scrollGlide = v).range(PERCENT_MIN, PERCENT_MAX, 5).description("How long scrolling keeps gliding after you stop").build())
                        .option(Options.ofBoolean("Text Box Focus Ring", this::focusRing, false, v -> this.focusRing = v)
                            .description(OptionDescription.ofText(() -> "Sweep a light around the edge of a text box while it is being typed in."))
                            .build())
                        .build())
                    .group(OptionGroup.builder("Notifications")
                        .option(Options.ofEnum("Corner", this::toastCorner, ToastCorner.TOP_RIGHT, this::setToastCorner, ToastCorner.class)
                            .description(OptionDescription.ofText(() -> "Which corner notifications sit in and animate out of."))
                            .build())
                            .option(Options.ofNumber("Size", () -> this.toastSize, TOAST_SIZE_DEFAULT, v -> this.toastSize = v).saveKey("Notification Size").range(TOAST_SIZE_MIN, TOAST_SIZE_MAX, 5).description("How big notification cards are, as a percentage of their normal size").build())
                            .option(Options.ofNumber("Time On Screen", () -> this.toastTime, 100, v -> this.toastTime = v).range(TOAST_TIME_MIN, TOAST_TIME_MAX, 5).build())
                            .option(this.updateChecksOption)
                            .option(Options.ofButton("Show Me One", this::previewToast).build())
                        .build())
                    .group(OptionGroup.builder("Glass")
                        .option(this.glass(Surface.BACKGROUND))
                        .option(this.glass(Surface.SIDE_PANELS))
                        .option(this.glass(Surface.TAB_BAR))
                        .option(this.glass(Surface.POPOVERS))
                        .option(this.glass(Surface.CONTROLS))
                        .option(Options.ofLiquidGlass("Notifications", () -> this.toastGlass, TOAST_GLASS, v -> this.toastGlass = v).saveKey("Notifications Glass").visibility(() -> !this.targetStyle().pixelated()).preview(glass -> glass.toastStyle(0, 1f)).previewSize(TOAST_PREVIEW_WIDTH, TOAST_PREVIEW_HEIGHT).description("The notification cards").build())
                        .build())
                    .group(OptionGroup.builder("Performance")
                        .option(Options.ofEnum("Simple Glass", () -> this.simpleGlass, SimpleGlass.Mode.AUTO, this::setSimpleGlass, SimpleGlass.Mode.class)
                            .description(OptionDescription.ofText(() -> "Draw glass without bending or reflections, for graphics cards that struggle with it. Auto uses the full glass on newer graphics cards and simpler glass on older or unknown ones. Off always uses the full glass."))
                            .build())
                        .option(Options.ofBoolean("Limit HUD Glass Updates", () -> this.limitHudGlass, false, v -> { this.limitHudGlass = v; this.applyGlassRates(); })
                            .description(OptionDescription.ofText(() -> "Redraw the glass of HUD widgets less often than your monitor refreshes. Saves FPS, but the world seen through the glass trails fast camera turns."))
                            .build())
                        .option(Options.ofNumber("HUD Glass Updates Per Second", () -> this.hudGlassRate, GLASS_RATE_DEFAULT, v -> { this.hudGlassRate = v; this.applyGlassRates(); })
                            .range(GLASS_RATE_MIN, GLASS_RATE_MAX, 5)
                            .description("How many times a second HUD glass is redrawn, at most")
                            .availability(() -> this.limitHudGlass, AvailabilityMode.HIDE)
                            .build())
                        .option(Options.ofBoolean("Limit Panel Glass Updates", () -> this.limitPanelGlass, false, v -> { this.limitPanelGlass = v; this.applyGlassRates(); })
                            .description(OptionDescription.ofText(() -> "Blur what is behind menu and panel glass less often. Saves FPS in menus, but the blurred background trails what moves behind it. The glass and everything on it still update every frame."))
                            .build())
                        .option(Options.ofNumber("Panel Glass Updates Per Second", () -> this.panelGlassRate, GLASS_RATE_DEFAULT, v -> { this.panelGlassRate = v; this.applyGlassRates(); })
                            .range(GLASS_RATE_MIN, GLASS_RATE_MAX, 5)
                            .description("How many times a second the background behind panel glass is blurred again, at most")
                            .availability(() -> this.limitPanelGlass, AvailabilityMode.HIDE)
                            .build())
                        .build())
                    .group(OptionGroup.builder("Accent")
                        .option(Options.ofColor("Accent Colour", () -> this.accent, new WLColor(Theme.DARK.accentRgb()), this::setAccent).disableAlpha().disableChroma().build())
                        .build())
                    .build())
                .build();
            this.config.load();
            this.adoptGlassDefaults();
            this.applyGlassRates();
        }
        return this.config;
    }
    

    private void adoptGlassDefaults() {
        final Config defaults = Config.builder()
            .path(PathUtils.ofGlobalDir("walksylib"))
            .sharedFile()
            .category(Category.builder(GLASS_DEFAULTS_CATEGORY)
                .option(Options.ofNumber("Background Blur", () -> this.savedBackgroundBlurDefault, BACKGROUND_BLUR_DEFAULT, v -> this.savedBackgroundBlurDefault = v).range(0, LiquidGlass.MAX_BLUR, 1).build())
                .build())
            .build();
        defaults.load();
        if (this.savedBackgroundBlurDefault == BACKGROUND_BLUR_DEFAULT) {
            return;
        }
        this.savedBackgroundBlurDefault = BACKGROUND_BLUR_DEFAULT;
        for (final Surface surface : Surface.values()) {
            if (surface.legacyDefaults.equals(this.surfaceGlass.get(surface))) {
                this.surfaceGlass.put(surface, surface.defaults);
            }
        }
        if (LEGACY_TOAST_GLASS.equals(this.toastGlass)) {
            this.toastGlass = TOAST_GLASS;
        }
        this.surfaceGlass.put(Surface.BACKGROUND, this.surfaceGlass.get(Surface.BACKGROUND).withBlur(BACKGROUND_BLUR_DEFAULT));
        this.config.save();
        defaults.save();
    }

    private void setSimpleGlass(final SimpleGlass.Mode value) {
        this.simpleGlass = value == null ? SimpleGlass.Mode.AUTO : value;
        SimpleGlass.mode(this.simpleGlass);
    }

    private void applyGlassRates() {
        LiquidGlassUniforms.hudRefreshCap(this.limitHudGlass ? this.hudGlassRate : 0);
        LiquidGlassComposite.panelRefreshCap(this.limitPanelGlass ? this.panelGlassRate : 0);
    }

    public void save() {
        if (this.config != null) {
            this.config.save();
        }
    }

    private Option<LiquidGlass> glass(final Surface surface) {
        final LiquidGlassOptionBuilder builder = Options.ofLiquidGlass(surface.label, () -> this.surfaceGlass.get(surface), surface.defaults, v -> this.surfaceGlass.put(surface, v))
            .saveKey(surface.label + " Glass")
            .description(surface.description)
            .preview(glass -> previewLook(surface, glass))
            .menuGlass()
            .previewSize(surface.previewWidth, surface.previewHeight);
        if (surface == Surface.TAB_BAR) {
            builder.fixedBlur();
        }
        if (surface == Surface.SIDE_PANELS || surface == Surface.TAB_BAR) {
            builder.visibility(() -> this.targetStyle() != UiStyle.OLD);
        }
        return builder.build();
    }

    private static GlassStyle previewLook(final Surface surface, final LiquidGlass glass) {
        final GlassStyle look = surface.look.get();
        final GlassStyle restyled = restyle(look, surface, glass);
        return OldSurface.active() ? OldSurface.of(look, restyled, false) : restyled;
    }

    private void previewToast() {
        WalksyLib.getInstance()
            .getToastManager()
            .submit(WLToast.of("Notifications", "This is what a toast looks like!").info());
    }

    public void setAccent(final WLColor value) {
        value.setRainbow(false);
        this.accent = value;
        Theme.setAccentOverride(0xFF000000 | rgb(value));
        WalksyLibPanelScreen.applyAppearance();
    }

    public int accent() {
        return rgb(this.accent);
    }

    private static int rgb(final WLColor color) {
        return (color.getRed() << 16) | (color.getGreen() << 8) | color.getBlue();
    }

    public float uiScale() {
        return this.uiScale / 100f;
    }

    private void setUiScale(final int value) {
        final int clamped = Math.max(UI_SCALE_MIN, Math.min(UI_SCALE_MAX, value));
        if (this.uiScale == clamped) {
            return;
        }
        this.uiScale = clamped;
        WalksyLibPanelScreen.applyAppearance();
    }

    public UiStyle style() {
        return this.style;
    }

    public UiStyle targetStyle() {
        return this.queuedStyle != null ? this.queuedStyle : this.style;
    }

    private void setStyle(final UiStyle value) {
        final UiStyle next = value == null ? UiStyle.OLD : value;
        if (this.targetStyle() == next) {
            return;
        }
        this.queuedStyle = next;
        Fonts.prepareMenuText(next, true);
        if (WalksyLibPanelScreen.swapAppearance(() -> this.applyStyle(next))) {
            WLRenderSystem.warmGlass(next);
            return;
        }
        this.applyStyle(next);
        WalksyLibPanelScreen.applyAppearance();
    }

    private void applyStyle(final UiStyle value) {
        this.style = value;
        if (this.queuedStyle == value) {
            this.queuedStyle = null;
        }
        this.applyTheme(this.themeFor(value));
    }

    public boolean focusRing() {
        return this.focusRing;
    }

    public boolean checksForUpdates() {
        return this.updateChecks;
    }

    public Option<Boolean> updateChecksOption() {
        this.config();
        return this.updateChecksOption;
    }

    private void setUpdateChecks(final boolean updateChecks) {
        final boolean changed = this.updateChecks != updateChecks;
        this.updateChecks = updateChecks;
        if (changed) {
            WalksyLib.getInstance().applyUpdateChecks();
        }
    }

    public boolean sidebarCategories() {
        return this.sidebarCategories;
    }

    public void setSidebarCategories(final boolean value) {
        if (this.sidebarCategories == value) {
            return;
        }
        this.sidebarCategories = value;
        WalksyLibPanelScreen.applyAppearance();
    }

    public int panelTint() {
        return Theme.get().panelTint();
    }

    public int sidebarTint() {
        return Theme.get().sidebarTint();
    }

    public int tabBarTint() {
        return Theme.get().fieldTint();
    }

    public LiquidGlass toastGlass() {
        return this.toastGlass;
    }

    public static LiquidGlass defaultToastGlass() {
        return TOAST_GLASS;
    }

    public float toastTimeScale() {
        return this.toastTime / 100f;
    }

    public float toastSizeScale() {
        return Math.max(TOAST_SIZE_MIN, Math.min(TOAST_SIZE_MAX, this.toastSize)) / 100f;
    }

    public ToastCorner toastCorner() {
        return this.toastCorner;
    }

    private void setToastCorner(final ToastCorner value) {
        this.toastCorner = value == null ? ToastCorner.TOP_RIGHT : value;
    }

    public boolean lightMode() {
        return WalksyLibPanelScreen.THEME != Theme.DARK;
    }

    public void setLightMode(final boolean light) {
        this.lightMode = light;
        this.refreshTheme();
    }

    private void setOldLightMode(final boolean light) {
        this.oldLightMode = light;
        this.refreshTheme();
    }

    private Theme themeFor(final UiStyle style) {
        return (style == UiStyle.OLD ? this.oldLightMode : this.lightMode) ? Theme.LIGHT : Theme.DARK;
    }

    public Theme hudTheme() {
        return this.themeFor(UiStyle.MODERN);
    }

    private void refreshTheme() {
        final Theme wanted = this.themeFor(this.targetStyle());
        if ((this.queuedTheme != null ? this.queuedTheme : WalksyLibPanelScreen.THEME) == wanted) {
            return;
        }
        this.queuedTheme = wanted;
        if (WalksyLibPanelScreen.swapAppearance(() -> this.applyTheme(wanted))) {
            return;
        }
        this.applyTheme(wanted);
        WalksyLibPanelScreen.applyAppearance();
    }

    private void applyTheme(final Theme theme) {
        WalksyLibPanelScreen.THEME = theme;
        if (this.queuedTheme == theme) {
            this.queuedTheme = null;
        }
    }

    private static Surface surfaceFor(final int layer) {
        if (layer <= WalksyLibPanelScreen.PANEL_LAYER) {
            return Surface.BACKGROUND;
        }
        if (layer == WalksyLibPanelScreen.SIDEBAR_LAYER) {
            return Surface.SIDE_PANELS;
        }
        if (layer == CategoryTabBar.BAR_LAYER) {
            return Surface.TAB_BAR;
        }
        if (layer >= WLToastManager.PANEL_LAYER) {
            return null;
        }
        if (PopoverHost.isPanelLayer(layer)) {
            return Surface.POPOVERS;
        }
        return Surface.CONTROLS;
    }

    private static boolean applies(final GlassStyle style) {
        return style != null && style.isThemed() && !style.isAppearanceExempt() && !WLRenderSystem.inHud();
    }

    private static boolean shapes(final GlassStyle style) {
        return style != null && style.isCornerThemed() && !style.isAppearanceExempt() && !WLRenderSystem.inHud();
    }

    public float cornerRadius(final GlassStyle style, final float radius, final float width, final float height) {
        if (!shapes(style)) {
            return radius;
        }
        final Surface surface = surfaceFor(style.getAppearanceLayer());
        if (surface == null) {
            return radius;
        }
        final int wanted = this.surfaceGlass.get(surface).cornerRadius();
        final int reference = surface.defaults.cornerRadius();
        if (wanted == reference || reference <= 0) {
            return radius;
        }
        final float half = 0.5f * Math.min(width, height);
        final float authored = radius < 0f ? half : radius;
        return Math.max(0f, Math.min(half, authored * wanted / reference));
    }

    public GlassStyle restyle(final GlassStyle style) {
        if (!applies(style)) {
            return style;
        }
        final Surface surface = surfaceFor(style.getAppearanceLayer());
        return surface == null ? style : restyle(style, surface, this.surfaceGlass.get(surface));
    }

    private static GlassStyle restyle(final GlassStyle style, final Surface surface, final LiquidGlass glass) {
        final LiquidGlass defaults = surface.defaults;
        final int authored = Math.max(0, style.getBlurRadius());
        final int scaledBlur;
        if (surface.authoredBlur <= 0) {
            scaledBlur = authored + glass.blur();
        } else if (authored > 0) {
            scaledBlur = Math.round(authored * (float) glass.blur() / surface.authoredBlur);
        } else {
            scaledBlur = Math.max(0, glass.blur() - surface.authoredBlur);
        }
        final int blur = style.isLabelled() ? authored : scaledBlur;
        final boolean tinted = !glass.followsTheme() || glass.tintStrength() != 100;
        final boolean refracted = glass.refraction() != defaults.refraction();
        final boolean lensed = glass.lensWidth() != defaults.lensWidth();
        final boolean fringed = glass.fringe() != defaults.fringe();
        final boolean shaded = glass.shadow() != defaults.shadow();
        final boolean innerShaded = glass.innerShadow() != defaults.innerShadow() || glass.shadows() != defaults.shadows();
        final boolean advanced = !glass.advanced().isEmpty();
        if (blur == authored && !tinted && !refracted && !lensed && !fringed && !shaded && !innerShaded && !advanced) {
            return style;
        }
        final GlassStyle restyled = style.copy().blurRadius(Math.min(LiquidGlassConstants.MAX_BLUR_RADIUS, blur));
        if (tinted) {
            restyled.tint(glass.tintColor(style.getTintColor()), glass.tintAlpha(style.getTintAlpha()));
            fadeToneWithTint(restyled, style, glass.tintStrength() / 100f);
        }
        if (refracted) {
            restyled.refractionReach(adjust(style.getRefractionReach(), glass.refraction() / 100f, defaults.refraction() / 100f))
                .refractionStrength(adjust(style.getRefStrength(), glass.refraction() / 100f, defaults.refraction() / 100f))
                .bevel(adjust(style.getBevelHeight(), glass.refraction() / 100f, defaults.refraction() / 100f));
        }
        if (lensed) {
            restyled.refractionThickness(adjust(style.getRefThickness(), glass.lensWidth(), defaults.lensWidth()));
        }
        if (fringed) {
            restyled.refractionDispersion(adjust(style.getRefDispersion(), glass.fringe(), defaults.fringe()));
        }
        if (shaded) {
            restyled.dropShadowStrength(glass.shadow() / Math.max(1f, defaults.shadow()));
        }
        if (shaded || innerShaded) {
            glass.applyShadows(restyled, glass.shadow() / Math.max(1f, defaults.shadow()));
        }
        if (advanced) {
            applyAdvanced(restyled, surface.look.get(), glass);
        }
        return restyled;
    }

    private static void fadeToneWithTint(final GlassStyle restyled, final GlassStyle source, final float strength) {
        if (strength >= 1f) {
            return;
        }
        final float keep = Math.max(0f, strength);
        restyled.chroma(Mth.lerp(keep, 1f, source.getChroma()));
        if (source.getToneCeiling() <= source.getToneFloor()) {
            return;
        }
        if (keep <= 0f) {
            restyled.toneRange(0f, 0f);
            return;
        }
        restyled.toneRange(Mth.lerp(keep, 0f, source.getToneFloor()), Mth.lerp(keep, 1f, source.getToneCeiling()));
    }

    private static void applyAdvanced(final GlassStyle style, final GlassStyle reference, final LiquidGlass glass) {
        final float pixelScale = style.isScaleResolved() ? WLScreen.uiScaleFactor() : 1f;
        glass.advanced().forEach((param, wanted) -> {
            switch (param.kind()) {
                case COLOR, ABSOLUTE -> param.set(style, wanted);
                case PIXELS -> param.set(style, adjustSigned(param.get(style), wanted, param.get(reference), pixelScale));
                case RATIO -> param.set(style, adjustSigned(param.get(style), wanted, param.get(reference), 1f));
            }
        });
    }

    private static float adjustSigned(final float authored, final float wanted, final float reference, final float additiveScale) {
        return Math.abs(reference) > 1e-5f ? authored * wanted / reference : authored + wanted * additiveScale;
    }

    private static float adjust(final float authored, final float wanted, final float reference) {
        return Math.max(0f, reference > 0f ? authored * wanted / reference : authored + wanted);
    }

    public int blurRadius(final int authored, final int layer) {
        return Math.max(0, Math.min(LiquidGlassConstants.MAX_BLUR_RADIUS, authored));
    }

    public int scrollGlidePercent() {
        return this.scrollGlide;
    }

    public float scrollGlideSpeed(final float authoredRate) {
        if (this.scrollGlide <= 0) {
            return 0f;
        }
        if (this.scrollGlide == 100) {
            return authoredRate;
        }
        return authoredRate * 100f / this.scrollGlide;
    }
}
