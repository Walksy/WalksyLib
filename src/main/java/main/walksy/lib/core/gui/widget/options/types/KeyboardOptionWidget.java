package main.walksy.lib.core.gui.widget.options.types;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.value.KeyboardKeys;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.widget.options.OptionRowWidget;
import main.walksy.lib.core.gui.widget.options.OptionWidgetFactory;
import main.walksy.lib.core.gui.widget.options.RowContext;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A small keyboard and mouse; clicking a key (or dragging across keys) adds it to or removes it from the list. */
public class KeyboardOptionWidget extends OptionRowWidget<List<String>> {
    private static final float TOTAL_UNITS = KeyboardKeys.MOUSE_X + KeyboardKeys.MOUSE_WIDTH;
    private static final float MAX_PITCH = 17f;
    private static final float MIN_PITCH = 6f;
    private static final float KEY_GAP = 0.1f;
    private static final float KEY_RADIUS = 0.2f;
    private static final float LABEL_RATIO = 0.36f;
    private static final float LABEL_PAD = 0.12f;
    private static final float TOP_GAP = 4f;
    private static final float CARD_PADDING = 6f;
    private static final float CARD_RADIUS = 8f;
    private static final float HINT_HEIGHT = 13f;
    private static final float BOTTOM_PADDING = 4f;
    private static final float HOVER_SPEED = 16f;
    private static final float PICK_SPEED = 18f;
    private static final float IDLE_FILL = 0.07f;
    private static final float HOVER_FILL = 0.08f;
    private static final float PICKED_FILL = 0.9f;
    private static final float MOUSE_BUTTONS = 0.42f;
    private static final float MOUSE_BUTTON_ROUNDNESS = 0.55f;
    private static final float MOUSE_BODY_ROUNDNESS = 0.9f;
    private static final float WHEEL_WIDTH = 0.1f;
    private static final float WHEEL_HEIGHT = 0.4f;
    private static final String HINT = "Click keys to show or hide them";

    private final Map<String, Float> hover = new HashMap<>();
    private final Map<String, Float> picked = new HashMap<>();
    private float pitch;
    private float originX;
    private float originY;
    private @Nullable String hoveredId;
    private boolean painting;
    private boolean paintValue;
    private @Nullable String lastPainted;

    public KeyboardOptionWidget(final Option<List<String>> option, final RowContext ctx, final int x, final int y, final int width, final int height) {
        super(option, ctx, x, y, width, height);
        this.setHeight(Math.round(this.preferredHeight()));
    }

    @Override
    public void setWidth(final int width) {
        super.setWidth(width);
        this.setHeight(Math.round(this.preferredHeight()));
    }

    private float fittedPitch() {
        final float available = this.getWidth() - (PADDING + CARD_PADDING) * 2f * this.uiScale;
        return Math.max(MIN_PITCH * this.uiScale, Math.min(MAX_PITCH * this.uiScale, available / TOTAL_UNITS));
    }

    private float preferredHeight() {
        final float s = this.uiScale;
        return OptionWidgetFactory.ROW_HEIGHT_BASE * s + TOP_GAP * s + KeyboardKeys.HEIGHT * this.fittedPitch() + CARD_PADDING * 2f * s + HINT_HEIGHT * s + BOTTOM_PADDING * s;
    }

    private Set<String> selection() {
        final List<String> value = this.option.getValue();
        return value == null ? Set.of() : new LinkedHashSet<>(value);
    }

    @Override
    protected void extractControl(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float dt, final float alpha, final boolean available) {
        final float s = this.uiScale;
        this.pitch = this.fittedPitch();
        final float cardW = TOTAL_UNITS * this.pitch + CARD_PADDING * 2f * s;
        final float cardH = KeyboardKeys.HEIGHT * this.pitch + CARD_PADDING * 2f * s;
        final float cardX0 = this.getX() + PADDING * s;
        final float cardY0 = this.getY() + this.rowLabelHeight() + TOP_GAP * s;
        this.originX = cardX0 + CARD_PADDING * s;
        this.originY = cardY0 + CARD_PADDING * s;
        final int card = ColorUtils.withAlpha(Theme.get().cardFillArgb(), alpha);
        graphics.fillRoundedGradient(cardX0, cardY0, cardX0 + cardW, cardY0 + cardH, card, card, card, card, CARD_RADIUS * s);

        this.hoveredId = available && !coveredByOverlay(mouseX, mouseY) ? this.idAt(mouseX, mouseY) : null;
        WLRenderSystem.cursors().requestIf(this.hoveredId != null, Cursors.Cursor.POINTER);
        final Set<String> selection = this.selection();
        for (final KeyboardKeys.Key key : KeyboardKeys.keys()) {
            final float pick = this.animate(this.picked, key.id(), selection.contains(key.id()), PICK_SPEED, dt);
            final float over = this.animate(this.hover, key.id(), key.id().equals(this.hoveredId), HOVER_SPEED, dt);
            this.extractKey(graphics, key, pick, over, alpha);
        }
        final float pick = this.animate(this.picked, KeyboardKeys.MOUSE, selection.contains(KeyboardKeys.MOUSE), PICK_SPEED, dt);
        final float over = this.animate(this.hover, KeyboardKeys.MOUSE, KeyboardKeys.MOUSE.equals(this.hoveredId), HOVER_SPEED, dt);
        this.extractMouse(graphics, pick, over, alpha);

        final float hintSize = Type.FOOTNOTE.size() * s;
        final float hintBaseline = cardY0 + cardH + HINT_HEIGHT * s * 0.5f + hintSize * 0.3f;
        Fonts.SFPRO_DISPLAY.extract(graphics, HINT, cardX0, Fonts.SFPRO_DISPLAY.topForBaseline(hintBaseline, hintSize), hintSize, ColorUtils.withAlpha(Theme.get().tertiaryLabel(), alpha));
    }

    private float animate(final Map<String, Float> values, final String id, final boolean on, final float speed, final float dt) {
        final float next = MathUtils.approach(values.getOrDefault(id, on ? 1f : 0f), on ? 1f : 0f, speed, dt);
        values.put(id, next);
        return next;
    }

    private int fill(final float pick, final float over, final float alpha) {
        final int ink = Theme.get().isDark() ? 0xFFFFFF : 0x000000;
        final float idleAlpha = IDLE_FILL + HOVER_FILL * over;
        final int idle = (Math.round(idleAlpha * 255f) << 24) | ink;
        final int accent = (Math.round(Math.min(1f, PICKED_FILL + 0.1f * over) * 255f) << 24) | (Theme.get().accent() & 0xFFFFFF);
        return ColorUtils.withAlpha(ColorUtils.lerpColor(idle, accent, pick), alpha);
    }

    private void extractKey(final WLGraphics2D graphics, final KeyboardKeys.Key key, final float pick, final float over, final float alpha) {
        final float gap = this.pitch * KEY_GAP / 2f;
        final float x0 = this.originX + key.x() * this.pitch + gap;
        final float y0 = this.originY + key.y() * this.pitch + gap;
        final float x1 = this.originX + key.right() * this.pitch - gap;
        final float y1 = this.originY + key.bottom() * this.pitch - gap;
        final int color = this.fill(pick, over, alpha);
        graphics.fillRoundedGradient(x0, y0, x1, y1, color, color, color, color, this.pitch * KEY_RADIUS);
        final float room = x1 - x0 - this.pitch * LABEL_PAD * 2f;
        float size = this.pitch * LABEL_RATIO;
        final float width = Fonts.SFPRO_DISPLAY_MEDIUM.width(key.label(), size);
        if (width > room && width > 0f) {
            size *= room / width;
        }
        final int text = ColorUtils.withAlpha(ColorUtils.lerpColor(Theme.get().secondaryLabel(), 0xFFFFFFFF, pick), alpha);
        final float baseline = (y0 + y1) / 2f + size * 0.59043f * 0.5f;
        Fonts.SFPRO_DISPLAY_MEDIUM.extract(graphics, key.label(), (x0 + x1) / 2f - Fonts.SFPRO_DISPLAY_MEDIUM.width(key.label(), size) / 2f, Fonts.SFPRO_DISPLAY_MEDIUM.topForBaseline(baseline, size), size, text);
    }

    private void extractMouse(final WLGraphics2D graphics, final float pick, final float over, final float alpha) {
        final float gap = this.pitch * KEY_GAP;
        final float x0 = this.originX + KeyboardKeys.MOUSE_X * this.pitch;
        final float y0 = this.originY + KeyboardKeys.MOUSE_Y * this.pitch + gap / 2f;
        final float w = KeyboardKeys.MOUSE_WIDTH * this.pitch;
        final float h = KeyboardKeys.MOUSE_HEIGHT * this.pitch - gap;
        final float half = (w - gap) / 2f;
        final float buttons = h * MOUSE_BUTTONS;
        final int color = this.fill(pick, over, alpha);
        rounded(graphics, x0, y0, half, buttons, MOUSE_BUTTON_ROUNDNESS, color);
        rounded(graphics, x0 + half + gap, y0, half, buttons, MOUSE_BUTTON_ROUNDNESS, color);
        rounded(graphics, x0, y0 + buttons + gap, w, h - buttons - gap, MOUSE_BODY_ROUNDNESS, color);
        final int wheel = ColorUtils.withAlpha(ColorUtils.lerpColor(Theme.get().secondaryLabel(), 0xFFFFFFFF, pick), alpha);
        final float wheelW = w * WHEEL_WIDTH;
        final float wheelH = buttons * WHEEL_HEIGHT;
        final float centerX = x0 + w / 2f;
        final float centerY = y0 + buttons / 2f;
        graphics.fillRoundedGradient(centerX - wheelW / 2f, centerY - wheelH / 2f, centerX + wheelW / 2f, centerY + wheelH / 2f, wheel, wheel, wheel, wheel, wheelW / 2f);
    }

    private static void rounded(final WLGraphics2D graphics, final float x, final float y, final float w, final float h, final float roundness, final int color) {
        graphics.fillRoundedGradient(x, y, x + w, y + h, color, color, color, color, roundness * Math.min(w, h) / 2f);
    }

    private @Nullable String idAt(final double mouseX, final double mouseY) {
        if (this.pitch <= 0f) {
            return null;
        }
        final double ux = (mouseX - this.originX) / this.pitch;
        final double uy = (mouseY - this.originY) / this.pitch;
        for (final KeyboardKeys.Key key : KeyboardKeys.keys()) {
            if (ux >= key.x() && ux < key.right() && uy >= key.y() && uy < key.bottom()) {
                return key.id();
            }
        }
        if (ux >= KeyboardKeys.MOUSE_X && ux < KeyboardKeys.MOUSE_X + KeyboardKeys.MOUSE_WIDTH && uy >= KeyboardKeys.MOUSE_Y && uy < KeyboardKeys.MOUSE_Y + KeyboardKeys.MOUSE_HEIGHT) {
            return KeyboardKeys.MOUSE;
        }
        return null;
    }

    private void set(final String id, final boolean on) {
        final Set<String> selection = this.selection();
        if (on ? selection.add(id) : selection.remove(id)) {
            this.option.setValue(KeyboardKeys.ordered(selection));
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!this.isInteractive() || coveredByOverlay(event.x(), event.y()) || event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        final String id = this.idAt(event.x(), event.y());
        if (id == null) {
            return false;
        }
        this.paintValue = !this.selection().contains(id);
        this.painting = true;
        this.lastPainted = id;
        this.set(id, this.paintValue);
        return true;
    }

    @Override
    public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY) {
        if (!this.painting) {
            return false;
        }
        final String id = this.idAt(event.x(), event.y());
        if (id != null && !id.equals(this.lastPainted)) {
            this.lastPainted = id;
            this.set(id, this.paintValue);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (!this.painting) {
            return false;
        }
        this.painting = false;
        this.lastPainted = null;
        return true;
    }
}
