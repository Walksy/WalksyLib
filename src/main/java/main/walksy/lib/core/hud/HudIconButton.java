package main.walksy.lib.core.hud;

import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.gui.widget.WLButton;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.texture.Icons;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.function.Supplier;

final class HudIconButton extends WLWidget {
    private static final float ICON_RATIO = 0.5f;
    private final WLButton button;
    private final Supplier<Icons.Icon> icon;

    HudIconButton(final int x, final int y, final int size, final Supplier<Icons.Icon> icon, final Runnable onPress) {
        super(x, y, size, size);
        this.icon = icon;
        this.button = WLButton.icon(x, y, size, size, press -> onPress.run());
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        final float alpha = MathUtils.clamp(this.getAlpha(), 0f, 1f);
        if (alpha <= 0.001f) {
            return;
        }
        this.button.setX(this.getX());
        this.button.setY(this.getY());
        this.button.setAlpha(alpha);
        graphics.widget(this.button, mouseX, mouseY, a);
        final float size = Math.min(this.getWidth(), this.getHeight()) * ICON_RATIO;
        final float cx = this.getX() + this.getWidth() / 2f;
        final float cy = this.getY() + this.getHeight() / 2f;
        final Icons.Icon glyph = this.icon.get();
        this.button.stretchContent(() -> ResetButton.lift(false, () -> glyph.extractCentered(graphics, cx, cy, size, ColorUtils.withAlpha(Theme.get().label(), alpha), 0f)));
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!this.isMouseOver(event.x(), event.y())) {
            return false;
        }
        this.button.setX(this.getX());
        this.button.setY(this.getY());
        this.button.mouseClicked(event, doubleClick);
        return true;
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        return WLButton.release(this.button, event);
    }
}
