package main.walksy.lib.core.gui.old;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.widget.PressGate;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.texture.Icons;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class OldCardGrid extends WLWidget {
    private static final float CARD_W = 158f;
    private static final float CARD_H = 34f;
    private static final float CARD_GAP = 10f;
    private static final float TEXTURE_SIZE = 28f;
    private static final float GLYPH_SIZE = 16f;
    private static final float TEXT_GAP = 6f;
    private static final float MARKER_SIZE = 10f;
    private static final float DISABLED_ALPHA = 0.4f;
    private final PressGate gate = new PressGate();
    private final List<Card> cards;
    private final Consumer<Card> onHover;
    private final float uiScale = WLScreen.uiScaleFactor();
    private final int columns;
    private final float cardW;

    public record Card(String name, String detail, String description, @Nullable Identifier texture, @Nullable Icons.Icon glyph, boolean blocked, boolean outdated, BooleanSupplier enabled, Runnable action) {
    }

    public OldCardGrid(final List<Card> cards, final Consumer<Card> onHover, final int x, final int y, final int width) {
        super(x, y, width, 1);
        this.cards = cards;
        this.onHover = onHover;
        final float gap = CARD_GAP * this.uiScale;
        this.columns = Math.max(1, (int) ((width + gap) / (CARD_W * this.uiScale + gap)));
        this.cardW = (width - gap * (this.columns - 1)) / this.columns;
        final int rows = Math.max(1, (cards.size() + this.columns - 1) / this.columns);
        this.setHeight(Math.round(rows * CARD_H * this.uiScale + (rows - 1) * gap));
    }

    private float cardX(final int index) {
        return this.getX() + (index % this.columns) * (this.cardW + CARD_GAP * this.uiScale);
    }

    private float cardY(final int index) {
        return this.getY() + (index / this.columns) * (CARD_H + CARD_GAP) * this.uiScale;
    }

    private int cardAt(final double mouseX, final double mouseY) {
        for (int i = 0; i < this.cards.size(); i++) {
            final float x = this.cardX(i);
            final float y = this.cardY(i);
            if (mouseX >= x && mouseX < x + this.cardW && mouseY >= y && mouseY < y + CARD_H * this.uiScale) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float a) {
        final float alpha = MathUtils.clamp(this.getAlpha(), 0f, 1f);
        if (alpha <= 0.001f) {
            return;
        }
        final int hovered = this.isHovered() && !PopoverHost.anyPanelContains(mouseX, mouseY) ? this.cardAt(mouseX, mouseY) : -1;
        if (hovered >= 0) {
            WLRenderSystem.cursors().requestControl(true, this.cards.get(hovered).enabled().getAsBoolean());
            this.onHover.accept(this.cards.get(hovered));
        }
        for (int i = 0; i < this.cards.size(); i++) {
            this.extractCard(graphics, this.cards.get(i), this.cardX(i), this.cardY(i), i == hovered, alpha);
        }
    }

    private void extractCard(final WLGraphics2D graphics, final Card card, final float x, final float y, final boolean hovered, final float alpha) {
        final float h = CARD_H * this.uiScale;
        final boolean enabled = card.enabled().getAsBoolean();
        OldStyle.panel(graphics, x, y, x + this.cardW, y + h, OldStyle.fill(), card.blocked() ? OldStyle.BLOCKED_LINE : OldStyle.innerLine(hovered && enabled), alpha);
        final float inkAlpha = alpha * (enabled ? 1f : DISABLED_ALPHA);
        final float cell = TEXTURE_SIZE * this.uiScale;
        final float inset = (h - cell) / 2f;
        final float centerY = y + h / 2f;
        if (card.texture() != null) {
            graphics.blitRounded(card.texture(), x + inset, y + inset, 0f, 0f, cell, cell, (int) TEXTURE_SIZE, (int) TEXTURE_SIZE, (int) TEXTURE_SIZE, (int) TEXTURE_SIZE, ColorUtils.withAlpha(0xFFFFFFFF, inkAlpha), 0f);
        } else if (card.glyph() != null) {
            card.glyph().extractCentered(graphics, x + inset + cell / 2f, centerY, GLYPH_SIZE * this.uiScale, ColorUtils.withAlpha(Theme.get().label(), inkAlpha), 0f);
        }
        final float textX = x + inset + cell + TEXT_GAP * this.uiScale;
        float room = x + this.cardW - TEXT_GAP * this.uiScale - textX;
        if (card.outdated()) {
            final float marker = MARKER_SIZE * this.uiScale;
            Icons.UPDATE.extractCentered(graphics, x + this.cardW - TEXT_GAP * this.uiScale - marker / 2f, centerY, marker, ColorUtils.withAlpha(Theme.get().accent(), inkAlpha), 0f);
            room -= marker + TEXT_GAP * this.uiScale;
        }
        final float nameSize = Type.SUBHEADLINE.size() * this.uiScale;
        final float detailSize = Type.CAPTION1.size() * this.uiScale;
        final boolean detailed = !card.detail().isEmpty();
        Fonts.SFPRO_DISPLAY.extract(graphics, Fonts.SFPRO_DISPLAY.truncate(card.name(), nameSize, room), textX, OldStyle.textTop(detailed ? centerY - h * 0.17f : centerY, nameSize), nameSize, ColorUtils.withAlpha(Theme.get().label(), inkAlpha));
        if (detailed) {
            Fonts.SFPRO_DISPLAY.extract(graphics, Fonts.SFPRO_DISPLAY.truncate(card.detail(), detailSize, room), textX, OldStyle.textTop(centerY + h * 0.19f, detailSize), detailSize, ColorUtils.withAlpha(Theme.get().secondaryLabel(), inkAlpha));
        }
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        final int index = this.cardAt(event.x(), event.y());
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || index < 0 || !this.cards.get(index).enabled().getAsBoolean()) {
            return false;
        }
        return this.gate.arm((x, y) -> this.cardAt(x, y) == index, this.cards.get(index).action());
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        return this.gate.release(event.x(), event.y());
    }
}
