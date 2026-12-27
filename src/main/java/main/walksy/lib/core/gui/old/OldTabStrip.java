package main.walksy.lib.core.gui.old;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class OldTabStrip extends WLWidget {
    public static final int HEIGHT = 22;
    private static final float TEXT_SIZE = Type.SUBHEADLINE.size();
    private static final float MIN_TAB_WIDTH = 100f;
    private static final float TAB_PADDING = 12f;
    private static final float TAB_GAP = 4f;
    private static final float ARROW_ROOM = 24f;
    private static final float ARROW_PAGE = 0.6f;
    private static final float WHEEL_STEP = 60f;
    private static final float SCROLL_SPEED = 14f;
    private static final float BLINK_SECONDS = 1.5f;
    private final PressGate gate = new PressGate();
    private final List<Category> categories;
    private final Consumer<Category> onSelect;
    private final Supplier<Category> selected;
    private final float uiScale = WLScreen.uiScaleFactor();
    private final float[] tabX;
    private final float[] tabW;
    private final float total;
    private float scroll;
    private float scrollTarget;
    private float clock;

    public OldTabStrip(final List<Category> categories, final Consumer<Category> onSelect, final Supplier<Category> selected, final int x, final int y, final int width, final int height) {
        super(x, y, width, height);
        this.categories = categories;
        this.onSelect = onSelect;
        this.selected = selected;
        this.tabX = new float[categories.size()];
        this.tabW = new float[categories.size()];
        final float size = TEXT_SIZE * this.uiScale;
        float cursor = 0f;
        for (int i = 0; i < categories.size(); i++) {
            this.tabX[i] = cursor;
            this.tabW[i] = Math.max(MIN_TAB_WIDTH * this.uiScale, Fonts.SFPRO_DISPLAY.width(categories.get(i).name(), size) + TAB_PADDING * 2f * this.uiScale);
            cursor += this.tabW[i] + TAB_GAP * this.uiScale;
        }
        this.total = Math.max(0f, cursor - TAB_GAP * this.uiScale);
        this.reveal();
        this.scroll = this.scrollTarget;
    }

    public boolean matches(final List<Category> categories, final int x, final int y, final int width, final int height) {
        return this.categories.equals(categories) && this.getX() == x && this.getY() == y && this.getWidth() == width && this.getHeight() == height && this.uiScale == WLScreen.uiScaleFactor();
    }

    public void reveal() {
        final int index = this.categories.indexOf(this.selected.get());
        if (index < 0) {
            return;
        }
        this.scrollTarget = this.clampScroll(Math.min(this.tabX[index], Math.max(this.scrollTarget, this.tabX[index] + this.tabW[index] - this.viewWidth())));
    }

    private boolean overflowing() {
        return this.total > this.getWidth() - ARROW_ROOM * this.uiScale * 2f;
    }

    private float viewLeft() {
        return this.overflowing() ? this.getX() + ARROW_ROOM * this.uiScale : this.getX() + (this.getWidth() - this.total) / 2f;
    }

    private float viewWidth() {
        return this.overflowing() ? this.getWidth() - ARROW_ROOM * this.uiScale * 2f : this.total;
    }

    private float maxScroll() {
        return Math.max(0f, this.total - this.viewWidth());
    }

    private float clampScroll(final float value) {
        return MathUtils.clamp(value, 0f, this.maxScroll());
    }

    private int tabAt(final double mouseX, final double mouseY) {
        final float left = this.viewLeft();
        if (!this.isMouseOver(mouseX, mouseY) || mouseX < left || mouseX >= left + this.viewWidth()) {
            return -1;
        }
        for (int i = 0; i < this.tabX.length; i++) {
            final float x = left + this.tabX[i] - this.scroll;
            if (mouseX >= x && mouseX < x + this.tabW[i]) {
                return i;
            }
        }
        return -1;
    }

    private int arrowAt(final double mouseX, final double mouseY) {
        if (!this.overflowing() || !this.isMouseOver(mouseX, mouseY)) {
            return 0;
        }
        final float room = ARROW_ROOM * this.uiScale;
        if (mouseX < this.getX() + room && this.scrollTarget > 0.5f) {
            return -1;
        }
        return mouseX >= this.getX() + this.getWidth() - room && this.scrollTarget < this.maxScroll() - 0.5f ? 1 : 0;
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        final float dt = WLRenderSystem.frameDeltaSeconds();
        this.clock = (this.clock + dt) % BLINK_SECONDS;
        this.scroll = MathUtils.approach(this.scroll, this.scrollTarget, SCROLL_SPEED, dt);
        if (Math.abs(this.scroll - this.scrollTarget) < 0.25f) {
            this.scroll = this.scrollTarget;
        }
        final float alpha = MathUtils.clamp(this.getAlpha(), 0f, 1f);
        if (alpha <= 0.001f) {
            return;
        }
        final boolean covered = PopoverHost.anyPanelContains(mouseX, mouseY);
        final int hovered = covered ? -1 : this.tabAt(mouseX, mouseY);
        final int arrow = covered ? 0 : this.arrowAt(mouseX, mouseY);
        WLRenderSystem.cursors().requestIf(hovered >= 0 || arrow != 0, Cursors.Cursor.POINTER);
        ResetButton.lift(false, () -> this.extractTabs(graphics, hovered, arrow, alpha));
    }

    private void extractTabs(final WLGraphics2D graphics, final int hovered, final int arrow, final float alpha) {
        final float p = OldStyle.pixel();
        final float left = this.viewLeft();
        final float right = left + this.viewWidth();
        final float top = this.getY();
        final float bottom = this.getY() + this.getHeight();
        OldStyle.line(graphics, this.getX(), this.getX() + this.getWidth(), bottom - p, ColorUtils.withAlpha(OldStyle.outerLine(), alpha));
        OldStyle.line(graphics, this.getX(), this.getX() + this.getWidth(), bottom - p * 2f, ColorUtils.withAlpha(OldStyle.innerLine(false), alpha));
        graphics.enableScissor((int) Math.floor(left), (int) Math.floor(top), (int) Math.ceil(right), (int) Math.ceil(bottom));
        try {
            this.extractLabels(graphics, hovered, left, right, top, bottom, p, alpha);
        } finally {
            graphics.disableScissor();
        }
        if (!this.overflowing()) {
            return;
        }
        final float blink = 0.6f + 0.4f * (float) Math.sin(this.clock / BLINK_SECONDS * Math.PI * 2f);
        final float half = ARROW_ROOM * this.uiScale / 2f;
        final float centerY = (top + bottom) / 2f - p;
        if (this.scrollTarget > 0.5f) {
            OldStyle.arrow(graphics, this.getX() + half, centerY, false, ColorUtils.withAlpha(Theme.get().label(), alpha * (arrow < 0 ? 1f : blink)));
        }
        if (this.scrollTarget < this.maxScroll() - 0.5f) {
            OldStyle.arrow(graphics, this.getX() + this.getWidth() - half, centerY, true, ColorUtils.withAlpha(Theme.get().label(), alpha * (arrow > 0 ? 1f : blink)));
        }
    }

    private void extractLabels(final WLGraphics2D graphics, final int hovered, final float left, final float right, final float top, final float bottom, final float p, final float alpha) {
        final int chosen = this.categories.indexOf(this.selected.get());
        for (int i = 0; i < this.categories.size(); i++) {
            final float x0 = left + this.tabX[i] - this.scroll;
            final float x1 = x0 + this.tabW[i];
            if (x1 < left || x0 > right) {
                continue;
            }
            final boolean active = i == chosen;
            final boolean lit = active || i == hovered;
            if (lit) {
                graphics.fill(x0, top, x1, bottom - p * 2f, ColorUtils.withAlpha(OldStyle.trackFill(), alpha * (active ? 1f : 0.5f)), null);
                graphics.fill(x0, bottom - p * (active ? 3f : 2f), x1, bottom - p, ColorUtils.withAlpha(active ? Theme.get().accent() : OldStyle.innerLine(true), alpha), null);
            }
            OldStyle.centeredText(graphics, this.categories.get(i).name(), (x0 + x1) / 2f, (top + bottom) / 2f - p, TEXT_SIZE * this.uiScale, ColorUtils.withAlpha(OldStyle.buttonText(lit, true), alpha));
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        final int arrow = this.arrowAt(event.x(), event.y());
        if (arrow != 0) {
            this.scrollTarget = this.clampScroll(this.scrollTarget + arrow * this.viewWidth() * ARROW_PAGE);
            return true;
        }
        final int index = this.tabAt(event.x(), event.y());
        if (index < 0) {
            return false;
        }
        return this.gate.arm((x, y) -> this.tabAt(x, y) == index, () -> this.onSelect.accept(this.categories.get(index)));
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        return this.gate.release(event.x(), event.y());
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double scrollX, final double scrollY) {
        if (!this.overflowing() || !this.isMouseOver(mouseX, mouseY)) {
            return false;
        }
        this.scrollTarget = this.clampScroll(this.scrollTarget - (float) (scrollY + scrollX) * WHEEL_STEP * this.uiScale);
        return true;
    }
}
