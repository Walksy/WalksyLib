package main.walksy.lib.core.config.internal;

import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;
import main.walksy.lib.api.config.value.WLColor;
import main.walksy.lib.api.render.PreviewCanvas;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.gui.widget.options.control.ControlLayers;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.render.DevicePixels;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.utils.ColorUtils;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.function.BiFunction;

public final class GlassTestConfig {
    public static final String CATEGORY = "Test";
    private static final int BACKDROP = 0xFF808080;
    private static final float BACKDROP_RADIUS = 8f;
    private static final float OPAQUE_TINT = 1.25f;
    private static final float[] SIZES = {12f, 18f, 26f, 36f};
    private static final float WIDTH_PER_HEIGHT = 2.2f;
    private static final float LABEL_PER_HEIGHT = 0.42f;
    private static final float LIGHT_ROW = 0.3f;
    private static final float DARK_ROW = 0.72f;
    private static final float BEVEL_PER_BAND = 0.34f;
    private static final float CAP_HEIGHT_RATIO = 0.59043f;
    private static final int LIGHT_TINT = 0xFFFFFF;
    private static final int DARK_TINT = 0x000000;
    private static final float LIGHT_TINT_ALPHA = 0.06f;
    private static final float DARK_TINT_ALPHA = 0.80f;
    private static final int LIGHT_LABEL = 0xFF000000;
    private static final int DARK_LABEL = 0xFFFFFFFF;
    private static final int FLANK = 0x000000;
    private static final int RIM = 0xFFFFFF;
    private static final String LABEL = "Label";
    private static final int SCENE_LAYER = 22;
    private static final float SCENE_INSET = 3f;
    private static final float KNOB_WIDTH_PER_HEIGHT = 1.7f;
    private static final float POPOVER_BLUR = LiquidGlassConstants.BLUR_POPOVER * 3f;
    private static final float[] LADDER = {8f, 12f, 16f, 20f, 26f, 32f, 40f};
    private static final Identifier[] BLOCKS = {
        Identifier.withDefaultNamespace("textures/block/stone.png"),
        Identifier.withDefaultNamespace("textures/block/grass_block_side.png"),
        Identifier.withDefaultNamespace("textures/block/oak_planks.png"),
        Identifier.withDefaultNamespace("textures/block/diamond_ore.png"),
        Identifier.withDefaultNamespace("textures/block/bricks.png"),
        Identifier.withDefaultNamespace("textures/block/gold_block.png")
    };
    private static final String[] TEXT_LINES = {
        "The quick brown fox jumps over the lazy dog",
        "Liquid glass should keep text readable underneath",
        "0123456789 ABCDEFGHIJKLMNOPQRSTUVWXYZ",
        "Small print: lens edges bend the letters near the rim",
        "WalksyLib glass test page, scrolling text scene",
        "abcdefghijklmnopqrstuvwxyz .,:;!?()[]{}"
    };
    private Config config;

    private record Variant(String name, String description, BiFunction<Integer, Float, GlassStyle> look) {
    }

    private interface Scene {
        void paint(PreviewCanvas canvas, float x0, float y0, float x1, float y1, float s, float t);
    }

    private interface Layout {
        void place(PreviewCanvas canvas, float s, float t);
    }

    private record Scenario(String name, String description, Scene scene, Layout layout) {
    }

    private static final List<Variant> VARIANTS = List.of(
        new Variant("Controls Default", "The glass knobs, buttons and the search bar now use, without the drop shadow", (tint, alpha) -> LiquidKnob.bevelKnobStyle(ControlLayers.KNOB).tint(tint, alpha).outline(1f, FLANK, 0.33f)),
        new Variant("A2d", "The test version, with light bands that shrink on small widgets", (tint, alpha) -> apple(tint, alpha, 2f, 30f, 30f, 0.22f, 0.33f))
    );

    private static final List<Scenario> BACKGROUNDS = List.of(
        new Scenario("Pure White", "Solid white behind every kind of glass", (c, x0, y0, x1, y1, s, t) -> solid(c, x0, y0, x1, y1, 0xFFFFFFFF), GlassTestConfig::standardLayout),
        new Scenario("Pure Black", "Solid black behind every kind of glass", (c, x0, y0, x1, y1, s, t) -> solid(c, x0, y0, x1, y1, 0xFF000000), GlassTestConfig::standardLayout),
        new Scenario("Apple Grey", "The #808080 grey from the Apple design kit", (c, x0, y0, x1, y1, s, t) -> solid(c, x0, y0, x1, y1, BACKDROP), GlassTestConfig::standardLayout),
        new Scenario("Light Interface", "A light settings screen with cards and text rows", (c, x0, y0, x1, y1, s, t) -> interfaceScene(c, x0, y0, x1, y1, s, t, false), GlassTestConfig::standardLayout),
        new Scenario("Dark Interface", "A dark settings screen with cards and text rows", (c, x0, y0, x1, y1, s, t) -> interfaceScene(c, x0, y0, x1, y1, s, t, true), GlassTestConfig::standardLayout),
        new Scenario("Scrolling Stripes", "Black and white vertical stripes sliding sideways, shows the lens bending lines", GlassTestConfig::verticalStripes, GlassTestConfig::standardLayout),
        new Scenario("Falling Stripes", "Horizontal stripes moving down, shows the top and bottom bands", GlassTestConfig::horizontalStripes, GlassTestConfig::standardLayout),
        new Scenario("Checkerboard", "A still checkerboard, shows distortion at the edges", (c, x0, y0, x1, y1, s, t) -> checker(c, x0, y0, x1, y1, s, 0f, 0f), GlassTestConfig::standardLayout),
        new Scenario("Panning Checkerboard", "A checkerboard drifting diagonally", (c, x0, y0, x1, y1, s, t) -> checker(c, x0, y0, x1, y1, s, t * 9f * s, t * 5f * s), GlassTestConfig::standardLayout),
        new Scenario("Fine Grid", "One pixel grid lines, shows aliasing and crispness", GlassTestConfig::fineGrid, GlassTestConfig::standardLayout),
        new Scenario("Rainbow Sweep", "A full colour gradient sliding sideways, shows chromatic aberration", GlassTestConfig::rainbow, GlassTestConfig::standardLayout),
        new Scenario("Colour Blocks", "Large saturated blocks sliding past each other", GlassTestConfig::colourBlocks, GlassTestConfig::standardLayout),
        new Scenario("Bright Orbs", "Glowing orbs floating on a dark sky", GlassTestConfig::orbs, GlassTestConfig::standardLayout),
        new Scenario("Text Wall", "Lines of text scrolling up behind the glass", GlassTestConfig::textWall, GlassTestConfig::standardLayout),
        new Scenario("Half Black, Half White", "A hard split with glass sitting on both sides of it", GlassTestConfig::split, GlassTestConfig::standardLayout),
        new Scenario("Minecraft Blocks", "Tiled block textures scrolling slowly", GlassTestConfig::blocks, GlassTestConfig::standardLayout),
        new Scenario("Sky and Clouds", "A Minecraft style sky with drifting clouds over grass", GlassTestConfig::sky, GlassTestConfig::standardLayout),
        new Scenario("Static Noise", "Random grey noise that changes ten times a second", GlassTestConfig::noise, GlassTestConfig::standardLayout),
        new Scenario("Flashing", "The whole background flips between white and black every second", (c, x0, y0, x1, y1, s, t) -> solid(c, x0, y0, x1, y1, ((int) t) % 2 == 0 ? 0xFFFFFFFF : 0xFF000000), GlassTestConfig::standardLayout),
        new Scenario("Spotlight", "A bright light sweeping across a dark background", GlassTestConfig::spotlight, GlassTestConfig::standardLayout)
    );

    private static final List<Scenario> LAYOUTS = List.of(
        new Scenario("Size Ladder", "Knobs from 8 to 40 tall over moving stripes, to compare small and large glass", GlassTestConfig::verticalStripes, GlassTestConfig::ladderLayout),
        new Scenario("Size Ladder On Grey", "The same ladder on the Apple grey", (c, x0, y0, x1, y1, s, t) -> solid(c, x0, y0, x1, y1, BACKDROP), GlassTestConfig::ladderLayout),
        new Scenario("Liquid Merge", "Two knobs drifting together and apart over a checkerboard", (c, x0, y0, x1, y1, s, t) -> checker(c, x0, y0, x1, y1, s, 0f, 0f), GlassTestConfig::mergeLayout),
        new Scenario("Moving Glass", "Glass circling over a still checkerboard, the opposite of the moving backgrounds", (c, x0, y0, x1, y1, s, t) -> checker(c, x0, y0, x1, y1, s, 0f, 0f), GlassTestConfig::movingLayout),
        new Scenario("Moving Glass Over Text", "Glass circling over still text", (c, x0, y0, x1, y1, s, t) -> textWall(c, x0, y0, x1, y1, s, 0f), GlassTestConfig::movingLayout)
    );

    public Config config() {
        if (this.config == null) {
            final OptionGroup.Builder styles = OptionGroup.builder("Styles");
            for (final Variant variant : VARIANTS) {
                styles.option(Options.ofPreview(variant.name(), canvas -> render(canvas, variant)).description(variant.description()).build());
            }
            this.config = Config.builder()
                .path(PathUtils.ofLibraryDir("walksylib-test"))
                .category(Category.builder(CATEGORY)
                    .library()
                    .group(styles.build())
                    .group(scenarioGroup("Backgrounds", BACKGROUNDS))
                    .group(scenarioGroup("Layouts", LAYOUTS))
                    .build())
                .build();
        }
        return this.config;
    }

    private static OptionGroup scenarioGroup(final String name, final List<Scenario> scenarios) {
        final OptionGroup.Builder group = OptionGroup.builder(name);
        for (final Scenario scenario : scenarios) {
            group.option(Options.ofPreview(scenario.name(), canvas -> renderScenario(canvas, scenario)).saveKey(name + " " + scenario.name()).description(scenario.description()).build());
        }
        return group.build();
    }

    private static void renderScenario(final PreviewCanvas canvas, final Scenario scenario) {
        final WLGraphics2D graphics = canvas.graphics();
        final float s = canvas.uiScale();
        final float inset = SCENE_INSET * s;
        final float x0 = canvas.x() + inset;
        final float y0 = canvas.y() + inset;
        final float x1 = canvas.x() + canvas.width() - inset;
        final float y1 = canvas.y() + canvas.height() - inset;
        graphics.enableScissorWithin(x0, y0, x1, y1);
        try {
            scenario.scene().paint(canvas, x0, y0, x1, y1, s, canvas.time());
        } finally {
            graphics.disableScissor();
        }
        scenario.layout().place(canvas, s, canvas.time());
    }

    private static void solid(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final int color) {
        canvas.graphics().fill(x0, y0, x1, y1, fade(canvas, color), null);
    }

    private static int fade(final PreviewCanvas canvas, final int color) {
        return ColorUtils.withAlpha(color, canvas.alpha());
    }

    private static int hsb(final float hue, final float saturation, final float brightness) {
        return WLColor.getHSBColor(hue - (float) Math.floor(hue), saturation, brightness).getRGB() | 0xFF000000;
    }

    private static void rounded(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final int color, final float radius) {
        final int c = fade(canvas, color);
        canvas.graphics().fillRoundedGradient(x0, y0, x1, y1, c, c, c, c, radius);
    }

    private static void interfaceScene(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t, final boolean dark) {
        solid(canvas, x0, y0, x1, y1, dark ? 0xFF000000 : 0xFFF2F2F7);
        final int card = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        final int text = dark ? 0xFFEBEBF5 : 0xFF1C1C1E;
        final int secondary = dark ? 0xFF8E8E93 : 0xFF8E8E93;
        final int separator = dark ? 0xFF38383A : 0xFFC6C6C8;
        final float scroll = (t * 8f * s) % (60f * s);
        final float cardW = (x1 - x0) * 0.44f;
        for (int column = 0; column < 2; column++) {
            final float cx0 = x0 + 8f * s + column * (cardW + 12f * s);
            for (float cy = y0 - scroll; cy < y1; cy += 60f * s) {
                rounded(canvas, cx0, cy + 6f * s, cx0 + cardW, cy + 54f * s, card, 10f * s);
                canvas.text("Setting", cx0 + 8f * s, cy + 22f * s, 8f * s, text);
                canvas.text("Description", cx0 + 8f * s, cy + 34f * s, 6f * s, secondary);
                canvas.graphics().fill(cx0 + 8f * s, cy + 40f * s, cx0 + cardW - 8f * s, cy + 40f * s + Math.max(1f, s * 0.5f), fade(canvas, separator), null);
                rounded(canvas, cx0 + cardW - 30f * s, cy + 14f * s, cx0 + cardW - 8f * s, cy + 26f * s, 0xFF34C759, 6f * s);
            }
        }
    }

    private static void verticalStripes(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFFFFFFFF);
        final float period = 12f * s;
        final float offset = (t * 20f * s) % period;
        for (float x = x0 - period + offset; x < x1; x += period) {
            canvas.graphics().fill(x, y0, x + period / 2f, y1, fade(canvas, 0xFF000000), null);
        }
    }

    private static void horizontalStripes(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFF1E1E1E);
        final float period = 10f * s;
        final float offset = (t * 14f * s) % period;
        for (float y = y0 - period + offset; y < y1; y += period) {
            canvas.graphics().fill(x0, y, x1, y + period * 0.4f, fade(canvas, 0xFFF5F5F5), null);
        }
    }

    private static void checker(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float panX, final float panY) {
        final float cell = 10f * s;
        final float ox = panX % (cell * 2f);
        final float oy = panY % (cell * 2f);
        solid(canvas, x0, y0, x1, y1, 0xFFE8E8E8);
        int row = 0;
        for (float y = y0 - cell * 2f + oy; y < y1; y += cell, row++) {
            int column = 0;
            for (float x = x0 - cell * 2f + ox; x < x1; x += cell, column++) {
                if (((row + column) & 1) == 0) {
                    canvas.graphics().fill(x, y, x + cell, y + cell, fade(canvas, 0xFF303030), null);
                }
            }
        }
    }

    private static void fineGrid(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFFFAFAFA);
        final float pixel = 1f / Math.max(1f, DevicePixels.perLogicalX());
        final float step = 6f * s;
        final int line = fade(canvas, 0xFF202020);
        for (float x = x0; x < x1; x += step) {
            canvas.graphics().fill(x, y0, x + pixel, y1, line, null);
        }
        for (float y = y0; y < y1; y += step) {
            canvas.graphics().fill(x0, y, x1, y + pixel, line, null);
        }
    }

    private static void rainbow(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final float column = 4f * s;
        final float span = x1 - x0;
        for (float x = x0; x < x1; x += column) {
            final float hue = (x - x0) / span + t * 0.08f;
            final int top = fade(canvas, hsb(hue, 0.9f, 1f));
            final int bottom = fade(canvas, hsb(hue + 0.15f, 0.9f, 0.6f));
            canvas.graphics().fillRoundedGradient(x, y0, x + column + 0.5f, y1, top, top, bottom, bottom, 0f);
        }
    }

    private static void colourBlocks(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFF101010);
        final int[] colours = {0xFFFF3B30, 0xFFFF9500, 0xFFFFCC00, 0xFF34C759, 0xFF007AFF, 0xFFAF52DE};
        final float width = x1 - x0;
        final float blockW = 70f * s;
        for (int i = 0; i < colours.length; i++) {
            final float speed = (i % 2 == 0 ? 18f : -12f) * s;
            final float travel = width + blockW;
            final float pos = ((i * 61f * s + t * speed) % travel + travel) % travel - blockW;
            final float top = y0 + (y1 - y0) * (i / (float) colours.length);
            final float bottom = top + (y1 - y0) / colours.length * 1.6f;
            canvas.graphics().fill(x0 + pos, top, x0 + pos + blockW, bottom, fade(canvas, colours[i]), null);
        }
    }

    private static void orbs(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final int top = fade(canvas, 0xFF0B1030);
        final int bottom = fade(canvas, 0xFF2A0F3A);
        canvas.graphics().fillRoundedGradient(x0, y0, x1, y1, top, top, bottom, bottom, 0f);
        final float w = x1 - x0;
        final float h = y1 - y0;
        for (int i = 0; i < 7; i++) {
            final float r = (10f + i * 3f) * s;
            final float cx = x0 + r + (w - r * 2f) * (0.5f + 0.5f * (float) Math.sin(t * (0.2f + i * 0.05f) + i * 1.7f));
            final float cy = y0 + r + (h - r * 2f) * (0.5f + 0.5f * (float) Math.sin(t * (0.27f + i * 0.04f) + i * 2.3f));
            rounded(canvas, cx - r, cy - r, cx + r, cy + r, hsb(i / 7f + t * 0.02f, 0.75f, 1f), r);
        }
    }

    private static void textWall(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFFFFFFFF);
        final float line = 12f * s;
        final float scroll = (t * 10f * s) % (line * TEXT_LINES.length);
        int index = 0;
        for (float y = y0 - scroll; y < y1 + line; y += line, index++) {
            final String text = TEXT_LINES[index % TEXT_LINES.length];
            final float size = (index % 3 == 0 ? 9f : 7f) * s;
            canvas.text(text + "  " + text, x0 + 4f * s, y + line * 0.7f, size, index % 4 == 0 ? 0xFF007AFF : 0xFF111111);
        }
    }

    private static void split(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final float mid = (x0 + x1) / 2f;
        solid(canvas, x0, y0, mid, y1, 0xFFFFFFFF);
        solid(canvas, mid, y0, x1, y1, 0xFF000000);
        solid(canvas, x0, (y0 + y1) / 2f, x1, y1, 0xFF808080);
    }

    private static void blocks(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final float tile = 16f * s;
        final float ox = (t * 6f * s) % tile;
        int row = 0;
        for (float y = y0; y < y1; y += tile, row++) {
            int column = 0;
            for (float x = x0 - tile + ox; x < x1; x += tile, column++) {
                final Identifier texture = BLOCKS[Math.floorMod(row * 3 + column - (int) Math.floor(t * 6f * s / tile), BLOCKS.length)];
                canvas.blit(texture, x, y, tile, tile, 0f, 0f, 1f, 1f, 0xFFFFFFFF);
            }
        }
    }

    private static void sky(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final float horizon = y0 + (y1 - y0) * 0.72f;
        final int top = fade(canvas, 0xFF78A7FF);
        final int low = fade(canvas, 0xFFB5D3FF);
        canvas.graphics().fillRoundedGradient(x0, y0, x1, horizon, top, top, low, low, 0f);
        solid(canvas, x0, horizon, x1, horizon + 4f * s, 0xFF5D9E34);
        solid(canvas, x0, horizon + 4f * s, x1, y1, 0xFF79553A);
        final float w = x1 - x0;
        for (int i = 0; i < 5; i++) {
            final float cloudW = (40f + i * 12f) * s;
            final float travel = w + cloudW;
            final float pos = ((i * 83f * s + t * (6f + i * 2f) * s) % travel) - cloudW;
            final float cy = y0 + (10f + i * 11f) * s;
            solid(canvas, x0 + pos, cy, x0 + pos + cloudW, cy + 8f * s, 0xFFFFFFFF);
            solid(canvas, x0 + pos + cloudW * 0.2f, cy - 4f * s, x0 + pos + cloudW * 0.7f, cy, 0xFFFFFFFF);
        }
    }

    private static void noise(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        final float cell = 8f * s;
        final int frame = (int) (t * 10f);
        int row = 0;
        for (float y = y0; y < y1; y += cell, row++) {
            int column = 0;
            for (float x = x0; x < x1; x += cell, column++) {
                int hash = row * 73856093 ^ column * 19349663 ^ frame * 83492791;
                hash ^= hash >>> 13;
                hash *= 0x5bd1e995;
                hash ^= hash >>> 15;
                final int grey = hash & 0xFF;
                canvas.graphics().fill(x, y, x + cell, y + cell, fade(canvas, 0xFF000000 | grey << 16 | grey << 8 | grey), null);
            }
        }
    }

    private static void spotlight(final PreviewCanvas canvas, final float x0, final float y0, final float x1, final float y1, final float s, final float t) {
        solid(canvas, x0, y0, x1, y1, 0xFF050505);
        final float w = x1 - x0;
        final float cx = x0 + w * (0.5f + 0.45f * (float) Math.sin(t * 0.5f));
        final float cy = (y0 + y1) / 2f + (y1 - y0) * 0.25f * (float) Math.sin(t * 0.8f);
        for (int i = 6; i >= 1; i--) {
            final float r = i * 9f * s;
            rounded(canvas, cx - r, cy - r, cx + r, cy + r, ColorUtils.withAlpha(0xFFFFF4D6, 0.22f), r);
        }
    }

    private static GlassStyle scene(final GlassStyle style, final float s, final float alpha) {
        return style.layer(SCENE_LAYER).exemptFromAppearance().scaled(s).opacity(alpha);
    }

    private static void glass(final PreviewCanvas canvas, final float x, final float y, final float w, final float h, final float radius, final GlassStyle style) {
        canvas.graphics().glass()
            .dimensions(x, y, w, h)
            .cornerRadius(radius)
            .style(scene(style, canvas.uiScale(), canvas.alpha()))
            .extract();
    }

    private static void label(final PreviewCanvas canvas, final String text, final float x, final float y, final float w, final float h, final int color) {
        final float size = h * LABEL_PER_HEIGHT;
        canvas.centeredText(text, x + w / 2f, y + h / 2f + size * CAP_HEIGHT_RATIO * 0.5f, size, color);
    }

    private static void standardLayout(final PreviewCanvas canvas, final float s, final float t) {
        final float x = canvas.x();
        final float y = canvas.y();
        final float w = canvas.width();
        final float h = canvas.height();
        final float panelW = w * 0.3f;
        final float panelH = h * 0.56f;
        glass(canvas, x + w * 0.03f, y + h * 0.08f, panelW, panelH, 14f * s, PopoverHost.panelStyle(SCENE_LAYER).blurRadius(Math.round(POPOVER_BLUR)));
        final float knobY = y + h * 0.74f;
        float knobX = x + w * 0.03f;
        for (final float size : new float[]{12f, 18f, 24f}) {
            final float kh = size * s;
            final float kw = kh * KNOB_WIDTH_PER_HEIGHT;
            glass(canvas, knobX, knobY + (24f * s - kh) / 2f, kw, kh, kh / 2f, LiquidKnob.bevelKnobStyle(SCENE_LAYER));
            knobX += kw + 8f * s;
        }
        final float buttonW = 92f * s;
        final float buttonH = 32f * s;
        final float buttonX = x + w * 0.5f - buttonW / 2f;
        final float lightY = y + h * 0.14f;
        final float darkY = y + h * 0.56f;
        label(canvas, "Button", buttonX, lightY, buttonW, buttonH, LIGHT_LABEL);
        glass(canvas, buttonX, lightY, buttonW, buttonH, buttonH / 2f, LiquidKnob.bevelKnobStyle(SCENE_LAYER));
        label(canvas, "Button", buttonX, darkY, buttonW, buttonH, DARK_LABEL);
        glass(canvas, buttonX, darkY, buttonW, buttonH, buttonH / 2f, LiquidKnob.bevelKnobStyle(SCENE_LAYER).tint(DARK_TINT, DARK_TINT_ALPHA));
        final float sliderH = 24f * s;
        final float sliderW = 40f * s;
        final float travelX0 = x + w * 0.68f;
        final float travelX1 = x + w * 0.97f - sliderW;
        final float slide = 0.5f + 0.5f * (float) Math.sin(t * 0.9f);
        glass(canvas, travelX0 + (travelX1 - travelX0) * slide, y + h * 0.16f, sliderW, sliderH, sliderH / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
        final float circle = 36f * s;
        glass(canvas, x + w * 0.80f - circle / 2f, y + h * 0.58f, circle, circle, circle / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
    }

    private static void ladderLayout(final PreviewCanvas canvas, final float s, final float t) {
        final float slot = canvas.width() / LADDER.length;
        for (int i = 0; i < LADDER.length; i++) {
            final float kh = LADDER[i] * s;
            final float kw = kh * KNOB_WIDTH_PER_HEIGHT;
            final float cx = canvas.x() + slot * (i + 0.5f);
            glass(canvas, cx - kw / 2f, canvas.y() + canvas.height() * 0.3f - kh / 2f, kw, kh, kh / 2f, LiquidKnob.bevelKnobStyle(SCENE_LAYER));
            glass(canvas, cx - kw / 2f, canvas.y() + canvas.height() * 0.72f - kh / 2f, kw, kh, kh / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
        }
    }

    private static void mergeLayout(final PreviewCanvas canvas, final float s, final float t) {
        final float kh = 30f * s;
        final float kw = kh * KNOB_WIDTH_PER_HEIGHT;
        final float cx = canvas.x() + canvas.width() / 2f;
        final float cy = canvas.y() + canvas.height() / 2f;
        final float gap = (0.5f + 0.5f * (float) Math.sin(t * 0.7f)) * canvas.width() * 0.25f;
        glass(canvas, cx - gap - kw, cy - kh / 2f, kw, kh, kh / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
        glass(canvas, cx + gap, cy - kh / 2f, kw, kh, kh / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
    }

    private static void movingLayout(final PreviewCanvas canvas, final float s, final float t) {
        final float cx = canvas.x() + canvas.width() / 2f;
        final float cy = canvas.y() + canvas.height() / 2f;
        final float rx = canvas.width() * 0.3f;
        final float ry = canvas.height() * 0.22f;
        final float panelW = 110f * s;
        final float panelH = 56f * s;
        final float px = cx + rx * (float) Math.cos(t * 0.5f) - panelW / 2f;
        final float py = cy + ry * (float) Math.sin(t * 0.5f) - panelH / 2f;
        glass(canvas, px, py, panelW, panelH, 14f * s, PopoverHost.panelStyle(SCENE_LAYER).blurRadius(Math.round(POPOVER_BLUR)));
        final float buttonW = 80f * s;
        final float buttonH = 28f * s;
        final float bx = cx + rx * (float) Math.cos(t * 0.5f + Math.PI) - buttonW / 2f;
        final float by = cy + ry * (float) Math.sin(t * 0.5f + Math.PI) - buttonH / 2f;
        glass(canvas, bx, by, buttonW, buttonH, buttonH / 2f, LiquidKnob.bevelKnobStyle(SCENE_LAYER));
        final float knob = 24f * s;
        final float kx = cx + rx * 0.5f * (float) Math.cos(-t * 0.8f) - knob * KNOB_WIDTH_PER_HEIGHT / 2f;
        final float ky = cy + ry * 0.5f * (float) Math.sin(-t * 0.8f) - knob / 2f;
        glass(canvas, kx, ky, knob * KNOB_WIDTH_PER_HEIGHT, knob, knob / 2f, LiquidKnob.lensedKnobStyle(SCENE_LAYER));
    }

    private static GlassStyle base(final int tint, final float alpha) {
        return new GlassStyle()
            .layer(ControlLayers.KNOB)
            .blurRadius(0)
            .tint(tint, alpha)
            .smoothing(0f)
            .edgeDarken(0f)
            .innerShadow(0f)
            .rimLight(Theme.get().rimLightColor(), 0f)
            .fresnelFactor(0f)
            .fresnelRange(0f)
            .fresnelHardness(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .refractionShift(0f)
            .shadow(0f, 0f, 0f, 0f)
            .shadowColor(FLANK, 0f);
    }

    private static GlassStyle apple(final int tint, final float alpha, final float bandPixels, final float shine, final float tightness, final float ring, final float outline) {
        final float band = bandPixels / DevicePixels.perLogicalY();
        return base(tint, alpha)
            .bevel(band * BEVEL_PER_BAND)
            .refractionThickness(band)
            .refractionFactor(1.5f)
            .refractionDispersion(0f)
            .fresnelFactor(shine)
            .fresnelHardness(tightness)
            .brightEdge(0f)
            .innerRim(RIM, ring)
            .outline(1f, FLANK, outline);
    }

    private static void render(final PreviewCanvas canvas, final Variant variant) {
        final WLGraphics2D graphics = canvas.graphics();
        final float s = canvas.uiScale();
        final float alpha = canvas.alpha();
        graphics.glass()
            .dimensions(canvas.x(), canvas.y(), canvas.width(), canvas.height())
            .cornerRadius(BACKDROP_RADIUS * s)
            .style(new GlassStyle()
                .layer(ControlLayers.BASE)
                .blurRadius(0)
                .flat()
                .tint(BACKDROP & 0xFFFFFF, OPAQUE_TINT)
                .exemptFromAppearance()
                .scaled(s)
                .opacity(alpha))
            .extract();
        row(canvas, variant, canvas.y() + canvas.height() * LIGHT_ROW, LIGHT_TINT, LIGHT_TINT_ALPHA, LIGHT_LABEL);
        row(canvas, variant, canvas.y() + canvas.height() * DARK_ROW, DARK_TINT, DARK_TINT_ALPHA, DARK_LABEL);
    }

    private static void row(final PreviewCanvas canvas, final Variant variant, final float centerY, final int tint, final float tintAlpha, final int label) {
        final float s = canvas.uiScale();
        final float slot = canvas.width() / SIZES.length;
        for (int i = 0; i < SIZES.length; i++) {
            final float h = SIZES[i] * s;
            final float w = h * WIDTH_PER_HEIGHT;
            button(canvas, variant, canvas.x() + slot * (i + 0.5f) - w / 2f, centerY - h / 2f, w, h, tint, tintAlpha, label);
        }
    }

    private static void button(final PreviewCanvas canvas, final Variant variant, final float x, final float y, final float w, final float h, final int tint, final float tintAlpha, final int label) {
        final float s = canvas.uiScale();
        final float alpha = canvas.alpha();
        canvas.graphics().glass()
            .dimensions(x, y, w, h)
            .cornerRadius(h / 2f)
            .style(variant.look().apply(tint, tintAlpha).exemptFromAppearance().scaled(s).opacity(alpha))
            .extract();
        final float size = h * LABEL_PER_HEIGHT;
        ResetButton.lift(false, () -> canvas.centeredText(LABEL, x + w / 2f, y + h / 2f + size * CAP_HEIGHT_RATIO * 0.5f, size, label));
    }
}
