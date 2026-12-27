package main.walksy.lib.core.gui.widget.options.types;

import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.core.gui.old.OldStyle;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import main.walksy.lib.core.gui.widget.PressGate;
import net.minecraft.client.input.MouseButtonEvent;
import main.walksy.lib.core.gui.widget.options.OptionRowWidget;
import main.walksy.lib.core.gui.widget.options.RowContext;

public class ButtonOptionWidget extends OptionRowWidget<Runnable> {
    private final PressGate gate = new PressGate();

    @Override
    protected boolean dimsDescription() {
        return false;
    }

    private static final float HOVER_SPEED = 14f;
    private static final float CORNER_RATIO = 0.28f;
    private static final float CARD_RADIUS = 6f;
    private static final float OLD_BUTTON_W = 38f;
    private static final float OLD_BUTTON_H = 16f;
    private static final String OLD_LABEL = "Press";
    private float hoverAnim;

    public ButtonOptionWidget(final Option<Runnable> option, final RowContext ctx, final int x, final int y, final int width, final int height) {
        super(option, ctx, x, y, width, height);
    }

    @Override
    protected void extractControl(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float dt, final float alpha, final boolean available) {
        final boolean overRow = this.isOverRow(mouseX, mouseY) && !this.coveredByOverlay(mouseX, mouseY);
        final boolean hovered = available && overRow;
        WLRenderSystem.cursors().requestControl(overRow, available);
        this.hoverAnim = MathUtils.approach(this.hoverAnim, hovered ? 1f : 0f, HOVER_SPEED, dt);
        if (UiStyle.old()) {
            this.extractOld(graphics, alpha, available);
            return;
        }
        if (this.hoverAnim <= 0.001f) {
            return;
        }
        final float h = this.rowLabelHeight();
        final int fill = ColorUtils.withAlpha(Theme.get().hoverFillArgb(), alpha * this.hoverAnim);
        final float radius = Math.min(h * CORNER_RATIO, CARD_RADIUS * this.uiScale);
        graphics.fillRoundedGradient(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + h, fill, fill, fill, fill, radius);
    }

    private void extractOld(final WLGraphics2D graphics, final float alpha, final boolean available) {
        final float size = LABEL_SIZE * this.uiScale;
        final float h = OLD_BUTTON_H * this.uiScale;
        final float x1 = this.getX() + this.getWidth() - PADDING * this.uiScale;
        final float x0 = x1 - Math.max(OLD_BUTTON_W * this.uiScale, Fonts.SFPRO_DISPLAY.width(OLD_LABEL, size) + PADDING * 2f * this.uiScale);
        final float y0 = this.getY() + (this.rowLabelHeight() - h) / 2f;
        final boolean lit = this.hoverAnim > 0.5f;
        OldStyle.panel(graphics, x0, y0, x1, y0 + h, OldStyle.fill(), OldStyle.innerLine(lit), alpha);
        OldStyle.centeredText(graphics, OLD_LABEL, (x0 + x1) / 2f, y0 + h / 2f, size, ColorUtils.withAlpha(OldStyle.buttonText(lit, available), alpha));
    }

    @Override
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.isInteractive() && this.isOverRow(event.x(), event.y())) {
            this.gate.arm(this::isOverRow, () -> this.option.getValue().run());
        }
    }

    @Override
    public void onRelease(final MouseButtonEvent event) {
        this.gate.release(event.x(), event.y());
    }
}
