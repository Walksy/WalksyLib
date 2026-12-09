package main.walksy.lib.core.gui.widget.options.popover;

import main.walksy.lib.core.config.internal.PopoverDemo;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.liquid.MorphProfile;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.render.TextQueueMark;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.msdf.MsdfFont;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public final class DemoMenuPopover implements PopoverHost.PopoverContent {
    private static final float WIDTH = 150f;
    private static final float PADDING = 6f;
    private static final float ROW_H = 22f;
    private static final float ICON_SIZE = 9f;
    private static final float ICON_GAP = 7f;
    private static final float ROW_RADIUS = 6f;
    private static final float HOVER_SPEED = 16f;
    private static final int DESTRUCTIVE = 0xFFFF453A;
    private final PopoverDemo demo;
    private final List<PopoverDemo.Item> items;
    private final Runnable dismiss;
    private final Runnable onClosed;
    private final Supplier<GlassStyle> originStyle;
    private final int panelLayer;
    private final float uiScale = WLScreen.uiScaleFactor();
    private final float[] hover;

    public DemoMenuPopover(final PopoverDemo demo, final Runnable dismiss, final Runnable onClosed, final Supplier<GlassStyle> originStyle, final int panelLayer) {
        this.demo = demo;
        this.items = demo.items();
        this.dismiss = dismiss;
        this.onClosed = onClosed;
        this.originStyle = originStyle;
        this.panelLayer = panelLayer;
        this.hover = new float[this.items.size()];
    }

    @Override
    public int preferredWidth() {
        return Math.round(WIDTH * this.uiScale);
    }

    @Override
    public int preferredHeight() {
        return Math.round((PADDING * 2f + ROW_H * this.items.size()) * this.uiScale);
    }

    @Override
    public MorphProfile morphProfile() {
        return this.demo.profile();
    }

    @Override
    @Nullable
    public GlassStyle originStyle() {
        return this.originStyle == null ? null : this.originStyle.get();
    }

    @Override
    public void onClosed() {
        if (this.onClosed != null) {
            this.onClosed.run();
        }
    }

    private int rowAt(final double mouseX, final double mouseY, final int panelX, final int panelY, final int panelW) {
        final float pad = PADDING * this.uiScale;
        if (mouseX < panelX + pad || mouseX > panelX + panelW - pad) {
            return -1;
        }
        final int index = (int) Math.floor((mouseY - panelY - pad) / (ROW_H * this.uiScale));
        return index >= 0 && index < this.items.size() ? index : -1;
    }

    @Override
    public void extract(final WLGraphics2D graphics, final int panelX, final int panelY, final int panelW, final int panelH, final int mouseX, final int mouseY, final float delta, final float reveal) {
        final float pad = PADDING * this.uiScale;
        final float rowH = ROW_H * this.uiScale;
        final float dt = WLRenderSystem.frameDeltaSeconds();
        final int hovered = this.rowAt(mouseX, mouseY, panelX, panelY, panelW);
        final MsdfFont font = Type.SUBHEADLINE.regular();
        final float size = Type.SUBHEADLINE.size() * this.uiScale;
        final float iconSize = ICON_SIZE * this.uiScale;
        final TextQueueMark textMark = WLRenderSystem.textMark();
        WLRenderSystem.contentStratum().beginPopover(this.panelLayer);
        try {
            for (int i = 0; i < this.items.size(); i++) {
                final PopoverDemo.Item item = this.items.get(i);
                final float y0 = panelY + pad + i * rowH;
                if (delta > 0f) {
                    this.hover[i] = MathUtils.approach(this.hover[i], i == hovered ? 1f : 0f, HOVER_SPEED, dt);
                }
                if (this.hover[i] > 0.001f) {
                    final int fill = ColorUtils.withAlpha(Theme.get().hoverFillArgb(), reveal * this.hover[i]);
                    graphics.fillRoundedGradient(panelX + pad, y0, panelX + panelW - pad, y0 + rowH, fill, fill, fill, fill, ROW_RADIUS * this.uiScale);
                }
                final int color = ColorUtils.withAlpha(item.destructive() ? DESTRUCTIVE : this.style().label(), reveal);
                final float x = panelX + pad + 6f * this.uiScale;
                final float cy = y0 + rowH / 2f;
                if (item.icon() != null) {
                    item.icon().extract(graphics, x, cy - iconSize / 2f, iconSize, color);
                }
                font.extract(graphics, item.label(), x + iconSize + ICON_GAP * this.uiScale, font.topForBaseline(cy + size * 0.3f, size), size, color);
            }
        } finally {
            WLRenderSystem.contentStratum().endPopover();
            WLRenderSystem.markPopoverText(textMark);
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick, final int panelX, final int panelY, final int panelW, final int panelH) {
        if (this.rowAt(event.x(), event.y(), panelX, panelY, panelW) >= 0) {
            this.dismiss.run();
        }
        return true;
    }
}
