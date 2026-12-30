package main.walksy.lib.core.gui.old;

import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionDescription;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.EnumNames;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class OldDescriptionPanel {
    private static final float PADDING = 8f;
    private static final float SECTION_GAP = 5f;
    private static final float LINE_SPACING = 1.3f;
    private static final float SCROLL_SPEED = 14f;
    private static final float SCROLL_HOLD = 2.5f;
    private static final float TITLE_SIZE = Type.HEADLINE.size();
    private static final float TEXT_SIZE = Type.FOOTNOTE.size();
    private static final String NO_DESCRIPTION = "No Description";
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final float uiScale = WLScreen.uiScaleFactor();
    private Object subject;
    private float overflow;
    private float clock;
    private float shift;

    public record Page(String title, String detail, String text) {
    }

    public OldDescriptionPanel(final float x, final float y, final float width, final float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void extract(final WLGraphics2D graphics, @Nullable final Option<?> option, final Page fallback, final float alpha) {
        if (this.width <= PADDING * this.uiScale * 4f || this.height <= PADDING * this.uiScale * 4f) {
            return;
        }
        this.advance(option == null ? fallback : option);
        OldStyle.panel(graphics, this.x, this.y, this.x + this.width, this.y + this.height, OldStyle.fill(), OldStyle.innerLine(false), alpha);
        final int inset = (int) Math.ceil(OldStyle.pixel() * 2f);
        graphics.enableScissor(Math.round(this.x) + inset, Math.round(this.y) + inset, Math.round(this.x + this.width) - inset, Math.round(this.y + this.height) - inset);
        try {
            if (option == null) {
                this.extractPage(graphics, fallback, alpha);
            } else {
                this.extractOption(graphics, option, alpha);
            }
        } finally {
            graphics.disableScissor();
        }
    }

    private void advance(final Object shown) {
        if (!shown.equals(this.subject)) {
            this.subject = shown;
            this.overflow = 0f;
            this.clock = 0f;
        }
        this.shift = 0f;
        if (this.overflow <= 0f) {
            return;
        }
        final float dt = WLRenderSystem.frameDeltaSeconds();
        final float travel = this.overflow / (SCROLL_SPEED * this.uiScale);
        this.clock = (this.clock + (Float.isFinite(dt) ? Math.max(0f, dt) : 0f)) % (travel + SCROLL_HOLD * 2f);
        this.shift = Math.min(this.overflow, Math.max(0f, this.clock - SCROLL_HOLD) * SCROLL_SPEED * this.uiScale);
    }

    private void extractBody(final WLGraphics2D graphics, final float top, final Body body) {
        final int left = Math.round(this.x);
        graphics.enableScissor(left, Math.round(top), Math.round(this.x + this.width), Math.max(Math.round(top), Math.round(this.limit())));
        try {
            final float bottom = body.extract(top - this.shift) + this.shift;
            this.overflow = Math.max(0f, bottom - SECTION_GAP * this.uiScale - this.limit());
        } finally {
            graphics.disableScissor();
        }
    }

    @FunctionalInterface
    private interface Body {
        float extract(float top);
    }

    private float limit() {
        return this.y + this.height - PADDING * this.uiScale;
    }

    private void extractPage(final WLGraphics2D graphics, final Page page, final float alpha) {
        this.extractBody(graphics, this.extractTitle(graphics, page.title(), alpha), start -> {
            final float top = page.detail().isEmpty() ? start : this.extractLines(graphics, page.detail(), start, Theme.get().tertiaryLabel(), alpha);
            return this.extractLines(graphics, page.text().isBlank() ? NO_DESCRIPTION : page.text(), top, Theme.get().secondaryLabel(), alpha);
        });
    }

    private void extractOption(final WLGraphics2D graphics, final Option<?> option, final float alpha) {
        this.extractBody(graphics, this.extractTitle(graphics, option.getName(), alpha), start -> this.extractDetails(graphics, option, start, alpha));
    }

    private float extractDetails(final WLGraphics2D graphics, final Option<?> option, final float start, final float alpha) {
        float top = start;
        final String helper = option.getAvailabilityHelper();
        if (!option.isAvailable() && helper != null && !helper.isBlank()) {
            top = this.extractLines(graphics, helper, top, Theme.get().destructive(), alpha);
        }
        final OptionDescription description = option.getDescription();
        if (description != null && description.getType() == OptionDescription.Type.RENDER && description.getRenderer() != null) {
            top = this.extractRendered(graphics, description, top);
        } else {
            final String text = description == null || description.getText() == null ? null : description.getText().get();
            top = this.extractLines(graphics, text == null || text.isBlank() ? NO_DESCRIPTION : text, top, Theme.get().secondaryLabel(), alpha);
        }
        final String facts = facts(option);
        return facts.isEmpty() ? top : this.extractLines(graphics, facts, top, Theme.get().tertiaryLabel(), alpha);
    }

    private float extractRendered(final WLGraphics2D graphics, final OptionDescription description, final float top) {
        final int left = Math.round(this.x + PADDING * this.uiScale);
        final int size = Math.round(this.width - PADDING * this.uiScale * 2f);
        final int room = Math.min(size, Math.round(this.height / 2f));
        if (room <= 0) {
            return top;
        }
        graphics.enableScissor(left, Math.round(top), left + size, Math.round(top) + room);
        try {
            description.getRenderer().accept(graphics, new OptionDescription.Panel(left, Math.round(top), size, room));
        } catch (final RuntimeException broken) {
        } finally {
            graphics.disableScissor();
        }
        return top + room + SECTION_GAP * this.uiScale;
    }

    private float extractTitle(final WLGraphics2D graphics, final String title, final float alpha) {
        final float size = TITLE_SIZE * this.uiScale;
        final float advance = lineAdvance(size);
        float top = this.y + PADDING * this.uiScale;
        for (final String line : this.wrap(title, size)) {
            OldStyle.centeredText(graphics, line, this.x + this.width / 2f, top + advance / 2f, size, ColorUtils.withAlpha(Theme.get().label(), alpha));
            top += advance;
        }
        top += SECTION_GAP * this.uiScale;
        OldStyle.line(graphics, this.x + PADDING * this.uiScale, this.x + this.width - PADDING * this.uiScale, top, ColorUtils.withAlpha(OldStyle.innerLine(false), alpha));
        return top + PADDING * this.uiScale;
    }

    private float extractLines(final WLGraphics2D graphics, final String text, final float top, final int color, final float alpha) {
        final float size = TEXT_SIZE * this.uiScale;
        final float advance = lineAdvance(size);
        float lineTop = top;
        for (final String line : this.wrap(text, size)) {
            OldStyle.centeredText(graphics, line, this.x + this.width / 2f, lineTop + advance / 2f, size, ColorUtils.withAlpha(color, alpha));
            lineTop += advance;
        }
        return lineTop + SECTION_GAP * this.uiScale;
    }

    private static float lineAdvance(final float size) {
        return Math.max(size * LINE_SPACING, Fonts.SFPRO_DISPLAY.height(size) + OldStyle.pixel());
    }

    private List<String> wrap(final String text, final float size) {
        final float room = Math.max(1f, this.width - PADDING * this.uiScale * 2f);
        final List<String> lines = new ArrayList<>();
        for (final String paragraph : text.split("\n", -1)) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }
            for (final String line : Fonts.SFPRO_DISPLAY.wrap(paragraph, size, room)) {
                lines.add(Fonts.SFPRO_DISPLAY.truncate(line, size, room));
            }
        }
        return lines;
    }

    private static String facts(final Option<?> option) {
        final Object value = option.getDefaultValue();
        if (value instanceof Number) {
            return "Default: " + value + "\nRange: " + option.getMin() + " to " + option.getMax();
        }
        if (value instanceof final Boolean enabled) {
            return "Default: " + (enabled ? "On" : "Off");
        }
        return value instanceof final Enum<?> constant ? "Default: " + EnumNames.pretty(constant) : "";
    }
}
