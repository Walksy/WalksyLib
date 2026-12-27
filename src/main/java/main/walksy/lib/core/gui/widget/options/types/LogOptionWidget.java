package main.walksy.lib.core.gui.widget.options.types;

import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.gui.widget.options.OptionRowWidget;
import main.walksy.lib.core.gui.widget.options.RowContext;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import main.walksy.lib.core.utils.log.InternalLog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;

public class LogOptionWidget extends OptionRowWidget<InternalLog> {
    private static final String ARROW = " -> ";
    private static final float HOVER_SPEED = 14f;
    private static final float CORNER_RATIO = 0.28f;
    private static final float CARD_RADIUS = 6f;
    private static final float CAP_HEIGHT_RATIO = 0.59043f;
    private static final float SOURCE_GAP = 8f;
    private static final float FROM_SHARE = 0.45f;
    private final PressGate gate = new PressGate();
    private float hoverAnim;

    public LogOptionWidget(final Option<InternalLog> option, final RowContext ctx, final int x, final int y, final int width, final int height) {
        super(option, ctx, x, y, width, height);
    }

    @Override
    protected boolean hasResetBox() {
        return false;
    }

    @Override
    protected void extractControl(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float dt, final float alpha, final boolean available) {
        final InternalLog log = this.option.getValue();
        if (log.isPlaceholder()) {
            return;
        }
        final boolean hovered = available && this.isOverRow(mouseX, mouseY) && !coveredByOverlay(mouseX, mouseY);
        WLRenderSystem.cursors().requestIf(hovered, Cursors.Cursor.POINTER);
        this.hoverAnim = MathUtils.approach(this.hoverAnim, hovered ? 1f : 0f, HOVER_SPEED, dt);
        if (!UiStyle.old() && this.hoverAnim > 0.001f) {
            final float h = this.rowLabelHeight();
            final int fill = ColorUtils.withAlpha(Theme.get().hoverFillArgb(), alpha * this.hoverAnim);
            graphics.fillRoundedGradient(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + h, fill, fill, fill, fill, Math.min(h * CORNER_RATIO, CARD_RADIUS * this.uiScale));
        }
        this.extractChange(graphics, log, alpha);
    }

    private void extractChange(final WLGraphics2D graphics, final InternalLog log, final float alpha) {
        final float size = LABEL_SIZE * this.uiScale;
        final float room = this.controlRoom();
        final float arrowWidth = Fonts.SFPRO_DISPLAY.width(ARROW, size);
        if (room <= arrowWidth) {
            return;
        }
        String from = log.from();
        String to = log.to();
        if (Fonts.SFPRO_DISPLAY.width(from, size) + arrowWidth + Fonts.SFPRO_DISPLAY.width(to, size) > room) {
            from = Fonts.SFPRO_DISPLAY.truncate(from, size, (room - arrowWidth) * FROM_SHARE);
            to = Fonts.SFPRO_DISPLAY.truncate(to, size, room - arrowWidth - Fonts.SFPRO_DISPLAY.width(from, size));
        }
        final float top = this.textTop(size);
        final float toX = this.getX() + this.getWidth() - PADDING * this.uiScale - Fonts.SFPRO_DISPLAY.width(to, size);
        final float arrowX = toX - arrowWidth;
        final float fromX = arrowX - Fonts.SFPRO_DISPLAY.width(from, size);
        Fonts.SFPRO_DISPLAY.extract(graphics, from, fromX, top, size, ColorUtils.withAlpha(Theme.get().secondaryLabel(), alpha));
        Fonts.SFPRO_DISPLAY.extract(graphics, ARROW, arrowX, top, size, ColorUtils.withAlpha(Theme.get().tertiaryLabel(), alpha));
        Fonts.SFPRO_DISPLAY.extract(graphics, to, toX, top, size, ColorUtils.withAlpha(Theme.get().label(), alpha));
        if (this.ctx != null && this.ctx.sideDescriptions()) {
            this.extractSource(graphics, log, fromX, alpha);
        }
    }

    private void extractSource(final WLGraphics2D graphics, final InternalLog log, final float right, final float alpha) {
        final float size = Type.FOOTNOTE.size() * this.uiScale;
        final float gap = SOURCE_GAP * this.uiScale;
        final float x = this.getX() + PADDING * this.uiScale + Fonts.SFPRO_DISPLAY.width(this.option.getName(), LABEL_SIZE * this.uiScale) + gap;
        final String text = log.source() + "  " + log.time();
        if (x + Fonts.SFPRO_DISPLAY.width(text, size) + gap > right) {
            return;
        }
        Fonts.SFPRO_DISPLAY.extract(graphics, text, x, this.textTop(size), size, ColorUtils.withAlpha(Theme.get().tertiaryLabel(), alpha));
    }

    private float textTop(final float size) {
        final float baseline = this.getY() + this.rowLabelHeight() / 2f + LABEL_SIZE * this.uiScale * CAP_HEIGHT_RATIO * 0.5f;
        return Fonts.SFPRO_DISPLAY.topForBaseline(baseline, size);
    }

    @Override
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.isInteractive() && this.isOverRow(event.x(), event.y())) {
            this.gate.arm(this::isOverRow, this::copy);
        }
    }

    @Override
    public void onRelease(final MouseButtonEvent event) {
        this.gate.release(event.x(), event.y());
    }

    private void copy() {
        final InternalLog log = this.option.getValue();
        if (!log.isPlaceholder()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(log.detail() + "  " + log.summary());
        }
    }
}
