package main.walksy.lib.core.gui.widget.options;
import main.walksy.lib.core.gui.style.Type;

import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import main.walksy.lib.core.render.glass.api.LiquidGlassConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.widget.ScrollPanel;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.old.OldStyle;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.render.Cursors;
import main.walksy.lib.core.render.WLRenderSystem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;

import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;

public class OptionGroupHeaderWidget extends WLWidget implements ScrollPanel.ExtendedPaint {
    private static final float TEXT_SIZE = Type.HEADLINE.size();
    private static final float CARD_RADIUS = 6f;
    private final int cardLayer;
    private static final float TITLE_GAP = 3f;
    private static final float OLD_RULE_LENGTH = 44f;
    private static final float OLD_RULE_GAP = 8f;
    private static final float OLD_ARROW_ROOM = 8f;
    private static final float CARD_EDGE_WIDTH = 1f;
    private static final float CARD_EDGE_ROOM = 3f;
    private final String title;
    private final float uiScale;
    private final List<AbstractWidget> rows = new ArrayList<>();
    private float headerAlpha = 1f;
    private float bandTop;
    private float bandHeight;
    private boolean oldPage;
    private @Nullable OptionGroup collapsible;
    private final PressGate gate = new PressGate();

    private void extractCard(final WLGraphics2D graphics, final float top, final float bottom, final int fill, final int edge, final float r) {
        final WLRect outer = graphics.scissor();
        if (outer == null) {
            this.extractClippedCard(graphics, top, bottom, fill, edge, r);
            return;
        }
        final int room = Math.round(CARD_EDGE_ROOM * this.uiScale);
        graphics.disableScissor();
        enableScreenScissor(graphics, outer.left() - room, outer.top(), outer.right() + room, outer.bottom());
        try {
            this.extractClippedCard(graphics, top, bottom, fill, edge, r);
        } finally {
            graphics.disableScissor();
            enableScreenScissor(graphics, outer.left(), outer.top(), outer.right(), outer.bottom());
        }
    }

    private static void enableScreenScissor(final WLGraphics2D graphics, final int x0, final int y0, final int x1, final int y1) {
        final Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.identity();
        try {
            graphics.enableScissor(x0, y0, x1, y1);
        } finally {
            pose.popMatrix();
        }
    }

    private void extractClippedCard(final WLGraphics2D graphics, final float top, final float bottom, final int fill, final int edge, final float r) {
        final float room = CARD_EDGE_ROOM * this.uiScale;
        final float x0 = this.getX();
        final float x1 = this.getX() + this.getWidth();
        final float bandBottom = this.bandTop + this.bandHeight;
        if (this.bandHeight <= 0f || top >= bandBottom) {
            this.extractCardBody(graphics, x0, top, x1, bottom, fill, edge, r);
            return;
        }
        final int bandBottomEdge = screenEdge(bandBottom);
        if (bottom > bandBottom) {
            graphics.enableScissor(Math.round(x0 - room), bandBottomEdge, Math.round(x1 + room), (int) Math.ceil(bottom) + 2);
            this.extractCardBody(graphics, x0, top, x1, bottom, fill, edge, r);
            graphics.disableScissor();
        }
        final float rampTop = Math.max(top, this.bandTop);
        final float rampBottom = Math.min(bottom, bandBottom + r);
        if (rampBottom <= rampTop) {
            return;
        }
        final int topFill = scaleAlpha(fill, this.bandRamp(rampTop));
        final int botFill = scaleAlpha(fill, this.bandRamp(rampBottom));
        final float rampRadius = top >= this.bandTop ? r : 0f;
        final int rampTopEdge = top >= this.bandTop ? (int) Math.floor(top) - 2 : screenEdge(this.bandTop);
        graphics.enableScissor(Math.round(x0 - room), rampTopEdge, Math.round(x1 + room), bandBottomEdge);
        graphics.fillRoundedGradient(x0, rampTop, x1, rampBottom, topFill, topFill, botFill, botFill, rampRadius);
        final float edgeTop = rampTop + rampRadius;
        if (UiStyle.minecraft() || rampBottom <= edgeTop) {
            graphics.disableScissor();
            return;
        }
        final float hair = WLScreen.hairlinePx();
        final int topEdge = scaleAlpha(edge, this.bandRamp(edgeTop));
        final int botEdge = scaleAlpha(edge, this.bandRamp(rampBottom));
        graphics.fillRoundedGradient(x0 - hair, edgeTop, x0, rampBottom, topEdge, topEdge, botEdge, botEdge, 0f);
        graphics.fillRoundedGradient(x1, edgeTop, x1 + hair, rampBottom, topEdge, topEdge, botEdge, botEdge, 0f);
        graphics.disableScissor();
    }

    private void extractCardBody(final WLGraphics2D graphics, final float x0, final float y0, final float x1, final float y1, final int fill, final int edge, final float r) {
        if (UiStyle.old()) {
            OldStyle.panel(graphics, x0, y0, x1, y1, fill, OldStyle.innerLine(false), 1f);
            return;
        }
        if (UiStyle.minecraft()) {
            graphics.fillRoundedGradient(x0, y0, x1, y1, fill, fill, fill, fill, r);
            return;
        }
        final float fillAlpha = ((fill >>> 24) & 0xFF) / 255f;
        graphics.glass()
            .dimensions(x0, y0, x1 - x0, y1 - y0)
            .cornerRadius(r)
            .style(cardGlass(this.cardLayer, fill & 0xFFFFFF, Theme.tintAlpha(fillAlpha), edge).scaled(this.uiScale))
            .extract();
    }

    private static GlassStyle cardGlass(final int layer, final int rgb, final float tintAlpha, final int edge) {
        return new GlassStyle()
            .layer(layer)
            .blurRadius(LiquidGlassConstants.BLUR_CLEAR)
            .tint(rgb, tintAlpha)
            .opacity(1f)
            .refractionStrength(0f)
            .refractionThickness(0f)
            .refractionFactor(1f)
            .refractionDispersion(0f)
            .refractionReach(0f)
            .bevel(0f)
            .lensFold(0f)
            .outline(CARD_EDGE_WIDTH, edge & 0xFFFFFF, ((edge >>> 24) & 0xFF) / 255f)
            .fresnelRange(0f)
            .fresnelHardness(0f)
            .fresnelFactor(0f)
            .glareRange(0f)
            .glareHardness(0f)
            .glareFactor(0f)
            .brightEdge(0f)
            .edgeDarken(0x000000, 0f)
            .rimLight(0xFFFFFF, 0f)
            .innerShadow(0f)
            .bakesText(false);
    }

    private static int screenEdge(final float localY) {
        return (int) Math.ceil(localY);
    }

    public OptionGroupHeaderWidget(final OptionGroup group, final int x, final int y, final int width, final int height) {
        this(group, x, y, width, height, RowContext.DEFAULT_CARD_LAYER);
    }

    public OptionGroupHeaderWidget(final OptionGroup group, final int x, final int y, final int width, final int height, final int cardLayer) {
        this(group.getName(), x, y, width, height, cardLayer);
    }

    public OptionGroupHeaderWidget(final String title, final int x, final int y, final int width, final int height) {
        this(title, x, y, width, height, RowContext.DEFAULT_CARD_LAYER);
    }

    public OptionGroupHeaderWidget(final String title, final int x, final int y, final int width, final int height, final int cardLayer) {
        super(x, y, width, height);
        this.title = title;
        this.uiScale = WLScreen.uiScaleFactor();
        this.cardLayer = cardLayer;
    }

    public OptionGroupHeaderWidget oldPage(final boolean separated, final @Nullable OptionGroup group) {
        this.oldPage = separated;
        this.collapsible = separated ? group : null;
        return this;
    }

    private boolean overTitle(final double mouseX, final double mouseY) {
        return this.collapsible != null && this.isMouseOver(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !this.overTitle(event.x(), event.y())) {
            return false;
        }
        return this.gate.arm(this::overTitle, this.collapsible::toggleExpanded);
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        return this.gate.release(event.x(), event.y());
    }

    private void extractOld(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float alpha) {
        for (final AbstractWidget row : this.rows) {
            final boolean lit = row.isHovered() && !PopoverHost.anyPanelContains(mouseX, mouseY);
            OldStyle.panel(graphics, row.getX(), row.getY(), row.getX() + row.getWidth(), row.getY() + row.getHeight(), OldStyle.fill(), OldStyle.innerLine(lit), alpha);
        }
        if (this.title.isEmpty() || this.headerAlpha <= 0.001f) {
            return;
        }
        final boolean hovered = this.isHovered() && this.overTitle(mouseX, mouseY) && !PopoverHost.anyPanelContains(mouseX, mouseY);
        WLRenderSystem.cursors().requestIf(hovered, Cursors.Cursor.POINTER);
        final boolean expanded = this.collapsible == null || this.collapsible.isExpanded();
        final int ink = expanded || hovered ? Theme.get().label() : Theme.get().secondaryLabel();
        final int color = ColorUtils.withAlpha(ink, this.headerAlpha);
        final float size = TEXT_SIZE * this.uiScale;
        final float centerX = this.getX() + this.getWidth() / 2f;
        final float centerY = this.getY() + this.getHeight() / 2f;
        final float ruleLength = OLD_RULE_LENGTH * this.uiScale;
        final float gap = OLD_RULE_GAP * this.uiScale;
        final float arrowRoom = OLD_ARROW_ROOM * this.uiScale;
        final String label = Fonts.SFPRO_DISPLAY.truncate(this.title, size, Math.max(1f, this.getWidth() - 2f * (ruleLength + gap + arrowRoom * 2f)));
        final float half = Fonts.SFPRO_DISPLAY.width(label, size) / 2f;
        OldStyle.centeredText(graphics, label, centerX, centerY, size, color);
        final float pixel = OldStyle.pixel();
        for (int side = -1; side <= 1; side += 2) {
            final float near = centerX + side * (half + gap);
            final float far = near + side * ruleLength;
            OldStyle.line(graphics, Math.min(near, far), Math.max(near, far), centerY - pixel, color);
            OldStyle.line(graphics, Math.min(near, far), Math.max(near, far), centerY, color);
            if (this.collapsible != null) {
                final OldStyle.Direction closed = side < 0 ? OldStyle.Direction.RIGHT : OldStyle.Direction.LEFT;
                OldStyle.miniArrow(graphics, far + side * arrowRoom, centerY, expanded ? OldStyle.Direction.DOWN : closed, color);
            }
        }
    }

    public void addRow(final AbstractWidget row) {
        this.rows.add(row);
    }

    @Override
    public float paintBottom() {
        float bottom = this.getY() + this.getHeight();
        for (final AbstractWidget row : this.rows) {
            bottom = Math.max(bottom, row.getY() + row.getHeight());
        }
        return bottom;
    }

    @Override
    public void setHeaderAlpha(final float alpha) {
        this.headerAlpha = Math.max(0f, Math.min(1f, alpha));
    }

    @Override
    public void setDissolveBand(final float top, final float height) {
        this.bandTop = top;
        this.bandHeight = Math.max(0f, height);
    }

    private float bandRamp(final float y) {
        if (this.bandHeight <= 0f) {
            return 1f;
        }
        return Math.max(0f, (y - this.bandTop) / this.bandHeight);
    }

    private static int scaleAlpha(final int argb, final float factor) {
        final int a = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, factor));
        return (Math.min(255, a) << 24) | (argb & 0x00FFFFFF);
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        final float alpha = Math.max(0f, Math.min(1f, this.getAlpha()));
        if (alpha <= 0.001f) {
            return;
        }
        if (this.oldPage) {
            this.extractOld(graphics, mouseX, mouseY, alpha);
            return;
        }
        if (!this.rows.isEmpty()) {
            float top = Float.MAX_VALUE;
            float bottom = -Float.MAX_VALUE;
            for (final AbstractWidget row : this.rows) {
                top = Math.min(top, row.getY());
                bottom = Math.max(bottom, row.getY() + row.getHeight());
            }
            if (bottom > top) {
                final int fill = ColorUtils.withAlpha(Theme.get().cardFillArgb(), alpha);
                final int edge = ColorUtils.withAlpha(Theme.alpha(Theme.get().cardEdge(), Theme.get().cardEdgeAlpha()), alpha);
                final float r = CARD_RADIUS * this.uiScale;
                this.extractCard(graphics, top, bottom, fill, edge, r);
                final int hairBase = ColorUtils.withAlpha(Theme.get().separator(), alpha);
                final float hair = WLScreen.hairlinePx();
                final float hairInset = UiStyle.old() ? OldStyle.pixel() * 2f : 0f;
                for (int i = 0; i < this.rows.size() - 1; i++) {
                    final AbstractWidget above = this.rows.get(i);
                    final float sy = above.getY() + above.getHeight();
                    final int hairColor = scaleAlpha(hairBase, Math.min(1f, this.bandRamp(sy)));
                    graphics.fill(this.getX() + hairInset, sy, this.getX() + this.getWidth() - hairInset, sy + hair, hairColor, null);
                }
            }
        }
        if (this.headerAlpha <= 0.001f) {
            return;
        }
        final float size = TEXT_SIZE * this.uiScale;
        final float capHeight = size * 0.59043f;
        final float baseline = this.getY() + (this.getHeight() - TITLE_GAP * this.uiScale) / 2f + capHeight * 0.5f;
        final float top = Fonts.SFPRO_DISPLAY_BOLD.topForBaseline(baseline, size);
        Fonts.SFPRO_DISPLAY_BOLD.extract(graphics, this.title, this.getX(), top, size, ColorUtils.withAlpha(Theme.get().label(), this.headerAlpha));
    }
}
