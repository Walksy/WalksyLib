package main.walksy.lib.core.hud;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.widget.ModWidget;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.gui.widget.options.control.ToggleControl;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

final class HudEntryRow extends WLWidget {
    private static final AtomicLong FADE_KEYS = new AtomicLong(0x4D0E5000L);
    private static final float HOVER_SPEED = 14f;
    private static final float HOVER_HIGHLIGHT = 0.55f;
    private static final float TEXT_PAD = 8f;
    private static final float TOGGLE_GAP = 8f;
    private static final float OWNER_GAP = 5f;
    private static final float OWNER_RATIO = 0.85f;
    private final PressGate gate = new PressGate();
    private final float uiScale = WLScreen.uiScaleFactor();
    private final String name;
    private final String owner;
    private final BooleanSupplier shown;
    private final BooleanSupplier selected;
    private final Runnable onSelect;
    private final ToggleControl toggle;
    private float hoverAnim;

    HudEntryRow(final int x, final int y, final int width, final int height, final HudSpace space, final BooleanSupplier shown, final Consumer<Boolean> onShown, final BooleanSupplier selected, final Runnable onSelect) {
        super(x, y, width, height);
        this.name = space.name();
        final String owner = HudOptions.ownerName(space);
        this.owner = owner.equalsIgnoreCase(this.name) ? "" : owner;
        this.shown = shown;
        this.selected = selected;
        this.onSelect = onSelect;
        this.toggle = new ToggleControl(shown, this.uiScale, FADE_KEYS.addAndGet(2L), onShown, null, space);
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        final float dt = WLRenderSystem.frameDeltaSeconds();
        final float alpha = MathUtils.clamp(this.getAlpha(), 0f, 1f);
        if (alpha <= 0.001f) {
            return;
        }
        final boolean overToggle = this.toggle.isOverControl(mouseX, mouseY);
        final boolean hovered = this.isHovered() && !overToggle;
        WLRenderSystem.cursors().requestControl(this.isHovered(), true);
        this.hoverAnim = MathUtils.approach(this.hoverAnim, hovered ? 1f : 0f, HOVER_SPEED, dt);
        final float highlight = this.selected.getAsBoolean() ? 1f : this.hoverAnim * HOVER_HIGHLIGHT;
        ModWidget.extractHighlight(graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(), ModWidget.rowCornerRadius(this.getHeight()), alpha * highlight);
        final float right = this.getX() + this.getWidth() - TEXT_PAD * this.uiScale;
        this.toggle.extract(graphics, dt, alpha, right, this.getY(), this.getHeight());
        final boolean shown = this.shown.getAsBoolean();
        final Theme theme = Theme.get();
        final float textSize = ModWidget.rowTextSize(this.getHeight());
        final float ownerSize = textSize * OWNER_RATIO;
        final float textX = this.getX() + TEXT_PAD * this.uiScale;
        final float room = right - ToggleControl.TRACK_W * this.uiScale - TOGGLE_GAP * this.uiScale - textX;
        final String label = Fonts.SFPRO_DISPLAY.truncate(this.name, textSize, room);
        final float labelWidth = Fonts.SFPRO_DISPLAY.width(label, textSize);
        final float baseline = this.getY() + this.getHeight() / 2f + textSize * 0.59043f * 0.5f;
        Fonts.SFPRO_DISPLAY.extract(graphics, label, textX, Fonts.SFPRO_DISPLAY.topForBaseline(baseline, textSize), textSize, ColorUtils.withAlpha(shown ? theme.label() : theme.tertiaryLabel(), alpha));
        final float ownerRoom = room - labelWidth - OWNER_GAP * this.uiScale;
        if (!this.owner.isEmpty() && label.equals(this.name) && ownerRoom > ownerSize * 2f) {
            final String owner = Fonts.SFPRO_DISPLAY.truncate(this.owner, ownerSize, ownerRoom);
            Fonts.SFPRO_DISPLAY.extract(graphics, owner, textX + labelWidth + OWNER_GAP * this.uiScale, Fonts.SFPRO_DISPLAY.topForBaseline(baseline, ownerSize), ownerSize, ColorUtils.withAlpha(shown ? theme.secondaryLabel() : theme.quaternaryLabel(), alpha));
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!this.isMouseOver(event.x(), event.y())) {
            return false;
        }
        if (this.toggle.mouseClicked(event)) {
            return true;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            return this.gate.arm(this::isMouseOver, this.onSelect);
        }
        return false;
    }

    @Override
    public boolean mouseDragged(final MouseButtonEvent event, final double dragX, final double dragY) {
        return this.toggle.isPressed() && this.toggle.mouseDragged(event);
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        if (this.toggle.isPressed()) {
            return this.toggle.mouseReleased(event);
        }
        return this.gate.release(event.x(), event.y());
    }
}
