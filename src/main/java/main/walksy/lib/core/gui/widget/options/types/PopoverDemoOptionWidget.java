package main.walksy.lib.core.gui.widget.options.types;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.core.config.internal.PopoverDemo;
import main.walksy.lib.core.gui.liquid.LiquidRect;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.widget.options.OptionRowWidget;
import main.walksy.lib.core.gui.widget.options.RowContext;
import main.walksy.lib.core.gui.widget.options.control.ControlLayers;
import main.walksy.lib.core.gui.widget.options.control.LiquidKnob;
import main.walksy.lib.core.gui.widget.options.popover.DemoMenuPopover;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.texture.Icons;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;

public class PopoverDemoOptionWidget extends OptionRowWidget<PopoverDemo> {
    private static final float BUTTON_RATIO = 0.95f;
    private static final float ICON_RATIO = 0.5f;
    private static final float WHITE_TINT_ALPHA = 1.1f;
    private boolean pressed;
    private boolean popoverOpen;
    private float press;
    private float pressVelocity;
    private float buttonX;
    private float buttonY;
    private float buttonSize;

    public PopoverDemoOptionWidget(final Option<PopoverDemo> option, final RowContext ctx, final int x, final int y, final int width, final int height) {
        super(option, ctx, x, y, width, height);
    }

    private PopoverDemo demo() {
        return this.option.getValue();
    }

    private float scale() {
        return 1f + (this.demo().pressSwell() - 1f) * this.press;
    }

    private LiquidRect buttonRect() {
        final float size = this.buttonSize * this.scale();
        final float cx = this.buttonX + this.buttonSize / 2f;
        final float cy = this.buttonY + this.buttonSize / 2f;
        return new LiquidRect(cx - size / 2f, cy - size / 2f, size, size, size / 2f);
    }

    private GlassStyle buttonStyle(final int layer) {
        final GlassStyle base = LiquidKnob.bevelKnobStyle(layer);
        final float white = MathUtils.clamp(this.demo().pressWhite() * this.press, 0f, 1f);
        if (white > 0.001f) {
            base.tint(ColorUtils.lerpColor(base.getTintColor(), Theme.get().knobBody(), white), Mth.lerp(white, base.getTintAlpha(), WHITE_TINT_ALPHA));
        }
        return base;
    }

    private void stepPress(final float dt) {
        final float target = this.pressed ? 1f : 0f;
        if (UiStyle.minecraft() || dt <= 0f) {
            if (UiStyle.minecraft()) {
                this.press = target;
                this.pressVelocity = 0f;
            }
            return;
        }
        final PopoverDemo demo = this.demo();
        final int steps = (int) Math.ceil(dt / (1f / 240f));
        final float h = dt / steps;
        for (int i = 0; i < steps; i++) {
            final float accel = (target - this.press) * demo.pressStiffness() - this.pressVelocity * demo.pressDamping();
            this.pressVelocity += accel * h;
            this.press += this.pressVelocity * h;
        }
    }

    @Override
    protected void extractControl(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float dt, final float alpha, final boolean available) {
        this.buttonSize = this.controlHeight(this.rowLabelHeight() * BUTTON_RATIO);
        this.buttonX = this.getX() + this.getWidth() - PADDING * this.uiScale - this.buttonSize;
        this.buttonY = this.getY() + (this.rowLabelHeight() - this.buttonSize) / 2f;
        this.stepPress(dt);
        final boolean over = this.isOverButton(mouseX, mouseY) && !coveredByOverlay(mouseX, mouseY);
        WLRenderSystem.cursors().requestControl(over, available);
        if (this.popoverOpen) {
            return;
        }
        final LiquidRect r = this.buttonRect();
        graphics.glass()
            .dimensions(r.x(), r.y(), r.w(), r.h())
            .cornerRadius(r.h() / 2f)
            .style(this.buttonStyle(ControlLayers.KNOB).scaled(this.uiScale).opacity(alpha))
            .extract();
        final float icon = this.buttonSize * ICON_RATIO;
        final int iconColor = ColorUtils.withAlpha(Theme.get().label(), alpha * (1f - MathUtils.clamp(this.demo().pressWhite() * this.press, 0f, 1f) * 0.6f));
        Icons.CHEVRON.extractCentered(graphics, r.centerX(), r.centerY(), icon * this.scale(), iconColor, 90f);
    }

    private boolean isOverButton(final double mouseX, final double mouseY) {
        if (this.isOverOldRow(mouseX, mouseY)) {
            return true;
        }
        final float slop = 2f * this.uiScale;
        return mouseX >= this.buttonX - slop && mouseX <= this.buttonX + this.buttonSize + slop && mouseY >= this.buttonY - slop && mouseY <= this.buttonY + this.buttonSize + slop;
    }

    private void open() {
        final PopoverDemo demo = this.demo();
        final LiquidRect anchor = this.buttonRect();
        final DemoMenuPopover content = new DemoMenuPopover(demo, this::closePopover, () -> this.popoverOpen = false, () -> this.buttonStyle(PopoverHost.PANEL_LAYER).scaled(this.uiScale), PopoverHost.PANEL_LAYER);
        this.popoverOpen = this.openPopover(anchor, content);
        this.pressed = false;
        this.press = 0f;
        this.pressVelocity = 0f;
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.popoverOpen || !this.isInteractive() || event.button() != InputConstants.MOUSE_BUTTON_LEFT || !this.isOverButton(event.x(), event.y())) {
            return false;
        }
        this.pressed = true;
        if (this.demo().openOnPress()) {
            this.open();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (!this.pressed) {
            return false;
        }
        if (this.isOverButton(event.x(), event.y())) {
            this.open();
        } else {
            this.pressed = false;
        }
        return true;
    }
}
