package main.walksy.lib.core.gui.widget.options;

import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.gui.old.OldStyle;
import main.walksy.lib.core.gui.modal.PopoverHost;
import main.walksy.lib.core.gui.style.Theme;
import main.walksy.lib.core.gui.style.Type;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.widget.ResetButton;
import main.walksy.lib.core.gui.widget.ScrollPanel;
import main.walksy.lib.core.gui.widget.WLButton;
import main.walksy.lib.core.gui.widget.WLWidget;
import main.walksy.lib.core.gui.widget.options.control.ControlLayers;
import main.walksy.lib.core.mods.remote.ModUpdate;
import main.walksy.lib.core.platform.WLClient;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.element.WLRect;
import main.walksy.lib.core.render.font.Fonts;
import main.walksy.lib.core.render.font.msdf.MsdfFont;
import main.walksy.lib.core.render.texture.Icons;
import main.walksy.lib.core.utils.ColorUtils;
import main.walksy.lib.core.utils.MathUtils;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

public final class ModUpdateBanner extends WLWidget implements ScrollPanel.ExtendedPaint {
    private static final int CARD_LAYER = ControlLayers.BASE;
    private static final int BUTTON_LAYER = ControlLayers.KNOB;
    private static final long CARD_FADE_KEY = 0x0FDA7E02L;
    private static final float PAD = 12f;
    private static final float WELL_SIZE = 34f;
    private static final float WELL_CORNER = 10f;
    private static final float WELL_ICON = 16f;
    private static final float WELL_GAP = 10f;
    private static final float WELL_FILL_ALPHA = 0.16f;
    private static final float META_GAP = 8f;
    private static final String MODRINTH_LABEL = "View on Modrinth";
    private static final float OLD_BUTTON_SHARE = 0.32f;
    private static final float BUTTON_H = 20f;
    private static final float PRIMARY_W = 104f;
    private static final float SECONDARY_W = 104f;
    private static final float BUTTON_GAP = 6f;
    private static final float TEXT_GAP = 12f;
    private static final float PRIMARY_TINT = 1.25f;
    private static final float BUTTON_BASELINE_CENTER = 0.572f;
    private static final float ICON_RATIO = 0.55f;
    private static final float SHORTCUT_FADE_SPEED = 10f;
    private static final float SHADOW_ROOM = 64f;
    private static final float INTERACTIVE_ALPHA = 0.5f;
    private static final int GREEN_INDEX = 3;
    private static final float GREEN_DARKEN = 0.22f;
    private final ModUpdate update;
    private final float uiScale = WLScreen.uiScaleFactor();
    private final WLButton installButton;
    private final WLButton modrinthButton;
    private final @Nullable ScrollPanel scroll;
    private final @Nullable Shortcut shortcut;

    public ModUpdateBanner(final ModUpdate update, final int x, final int y, final int width, final int @Nullable [] anchor, final @Nullable ScrollPanel scroll) {
        super(x, y, width, 1);
        this.update = update;
        this.setHeight(Math.round(preferredHeight(this.uiScale)));
        this.installButton = new WLButton(0, 0, 1, 1, "", press -> update.installLatest());
        this.installButton.style().layer(BUTTON_LAYER);
        this.modrinthButton = new WLButton(0, 0, 1, 1, "", press -> WLClient.openUri(update.pageUrl()));
        this.modrinthButton.style().layer(BUTTON_LAYER);
        this.scroll = scroll;
        this.shortcut = anchor == null || scroll == null ? null : new Shortcut(anchor, scroll);
    }

    public static float preferredHeight(final float uiScale) {
        return (PAD * 2f + WELL_SIZE) * uiScale;
    }

    public @Nullable WLWidget shortcut() {
        return this.shortcut;
    }

    private float primaryWidth() {
        return this.buttonWidth(PRIMARY_W, this.installLabel());
    }

    private float secondaryWidth() {
        return this.buttonWidth(SECONDARY_W, MODRINTH_LABEL);
    }

    private float buttonWidth(final float base, final String label) {
        if (!UiStyle.old()) {
            return this.s(base);
        }
        final float needed = Fonts.SFPRO_DISPLAY.width(label, Type.CAPTION1.size() * this.uiScale) + this.s(BUTTON_GAP) * 2f + OldStyle.pixel() * 2f;
        return Math.max(this.s(base), Math.min(needed, this.getWidth() * OLD_BUTTON_SHARE));
    }

    private float s(final float v) {
        return v * this.uiScale;
    }

    private float alpha() {
        return Math.max(0f, Math.min(1f, this.getAlpha()));
    }

    @Override
    public float paintBottom() {
        return this.getY() + this.getHeight();
    }

    @Override
    public void setHeaderAlpha(final float alpha) {
    }

    @Override
    public void setDissolveBand(final float top, final float height) {
    }

    private boolean scrolledAway() {
        return this.scroll != null && this.paintBottom() <= this.scroll.viewTop();
    }

    private void extractCard(final WLGraphics2D graphics, final float x, final float y, final float w, final float h, final float alpha) {
        final WLRect outer = this.scroll == null ? null : graphics.scissor();
        if (outer == null) {
            this.emitCard(graphics, x, y, w, h, alpha);
            return;
        }
        final int room = Math.round(this.s(SHADOW_ROOM));
        graphics.disableScissor();
        enableScreenScissor(graphics, outer.left() - room, outer.top(), outer.right() + room, outer.bottom() + room);
        try {
            this.emitCard(graphics, x, y, w, h, alpha);
        } finally {
            graphics.disableScissor();
            enableScreenScissor(graphics, outer.left(), outer.top(), outer.right(), outer.bottom());
        }
    }

    private void emitCard(final WLGraphics2D graphics, final float x, final float y, final float w, final float h, final float alpha) {
        graphics.glass()
            .dimensions(x, y, w, h)
            .cornerRadius(PopoverHost.panelCornerRadius())
            .style(PopoverHost.panelStyle(CARD_LAYER)
                .appearanceAs(PopoverHost.PANEL_LAYER)
                .scaled(this.uiScale)
                .opacity(alpha)
                .fadeKey(CARD_FADE_KEY))
            .extract();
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

    @Override
    protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
        final float alpha = this.alpha();
        if (alpha <= 0.001f) {
            return;
        }
        final float x = this.getX();
        final float y = this.getY();
        final float w = this.getWidth();
        final float h = this.getHeight();
        this.extractCard(graphics, x, y, w, h, alpha);
        final float left = x + this.s(PAD);
        final float buttonsLeft = x + w - this.s(PAD) - (this.primaryWidth() + this.secondaryWidth() + this.s(BUTTON_GAP));
        final float centerY = y + h / 2f;
        this.extractButtons(graphics, buttonsLeft, centerY - this.s(BUTTON_H) / 2f, mouseX, mouseY, delta, alpha);
        ResetButton.lift(false, () -> {
            this.extractHeading(graphics, left, buttonsLeft - this.s(TEXT_GAP), centerY - this.s(WELL_SIZE) / 2f, alpha);
            this.extractButtonLabel(graphics, this.installButton, this.installLabel(), Theme.get().onAccent(), alpha);
            this.extractButtonLabel(graphics, this.modrinthButton, MODRINTH_LABEL, Theme.get().label(), alpha);
        });
    }

    private void extractHeading(final WLGraphics2D graphics, final float left, final float right, final float top, final float alpha) {
        final float well = this.s(WELL_SIZE);
        final int green = green();
        final int fill = ColorUtils.withAlpha(ColorUtils.withAlpha(green, WELL_FILL_ALPHA), alpha);
        graphics.fillRoundedGradient(left, top, left + well, top + well, fill, fill, fill, fill, this.s(WELL_CORNER));
        Icons.UPDATE.extractCentered(graphics, left + well / 2f, top + well / 2f, this.s(WELL_ICON), ColorUtils.withAlpha(green, alpha), 0f);
        final float textX = left + well + this.s(WELL_GAP);
        if (right <= textX) {
            return;
        }
        final float eyebrowSize = Type.CAPTION1.size() * this.uiScale;
        final float titleSize = Type.TITLE3.size() * this.uiScale;
        final float eyebrowCenter = top + well * 0.27f;
        final float titleCenter = top + well * 0.68f;
        final String eyebrow = Fonts.SFPRO_DISPLAY_MEDIUM.truncate(this.eyebrow(), eyebrowSize, right - textX);
        drawText(graphics, Fonts.SFPRO_DISPLAY_MEDIUM, eyebrow, textX, eyebrowCenter, eyebrowSize, ColorUtils.withAlpha(this.eyebrowColor(), alpha));
        final String status = this.statusText();
        final float statusX = textX + Fonts.SFPRO_DISPLAY_MEDIUM.width(eyebrow, eyebrowSize) + this.s(META_GAP);
        if (!status.isEmpty() && statusX < right) {
            drawText(graphics, Fonts.SFPRO_DISPLAY, Fonts.SFPRO_DISPLAY.truncate(status, eyebrowSize, right - statusX), statusX, eyebrowCenter, eyebrowSize, ColorUtils.withAlpha(this.statusColor(), alpha));
        }
        final String title = Fonts.SFPRO_DISPLAY_BOLD.truncate(this.update.displayName() + " " + this.update.latestVersion(), titleSize, right - textX);
        drawText(graphics, Fonts.SFPRO_DISPLAY_BOLD, title, textX, titleCenter, titleSize, ColorUtils.withAlpha(Theme.get().label(), alpha));
    }

    private void extractButtons(final WLGraphics2D graphics, final float left, final float top, final int mouseX, final int mouseY, final float delta, final float alpha) {
        final float h = this.s(BUTTON_H);
        this.layOut(this.installButton, left, top, this.primaryWidth(), h, alpha);
        this.installButton.active = this.canInstall();
        this.installButton.style().tint(green() & 0x00FFFFFF, PRIMARY_TINT);
        this.layOut(this.modrinthButton, left + this.primaryWidth() + this.s(BUTTON_GAP), top, this.secondaryWidth(), h, alpha);
        graphics.widget(this.installButton, mouseX, mouseY, delta);
        graphics.widget(this.modrinthButton, mouseX, mouseY, delta);
    }

    private void extractButtonLabel(final WLGraphics2D graphics, final WLButton button, final String label, final int color, final float alpha) {
        final float size = Type.CAPTION1.size() * this.uiScale;
        final String text = Fonts.SFPRO_DISPLAY.truncate(label, size, button.getWidth() - this.s(BUTTON_GAP) * 2f);
        final float centerX = button.getX() + button.getWidth() / 2f;
        final float centerY = button.getY() + button.getHeight() / 2f;
        final boolean pixelated = Fonts.SFPRO_DISPLAY.pixelated(size);
        final float tx = pixelated ? Fonts.SFPRO_DISPLAY.leftForPixelCenter(centerX, text, size) : centerX - Fonts.SFPRO_DISPLAY.width(text, size) / 2f;
        final float ty = pixelated ? Fonts.SFPRO_DISPLAY.topForPixelCenter(centerY, size) : centerY - BUTTON_BASELINE_CENTER * size;
        final float shown = button.active ? alpha : alpha * 0.5f;
        Fonts.SFPRO_DISPLAY.extract(graphics, text, tx, ty, size, ColorUtils.withAlpha(color, shown));
    }

    private void layOut(final WLButton button, final float x, final float y, final float w, final float h, final float alpha) {
        button.setX(Math.round(x));
        button.setY(Math.round(y));
        button.setWidth(Math.round(w));
        button.setHeight(Math.round(h));
        button.setCornerRadius(h / 2f);
        button.setAlpha(alpha);
    }

    private boolean canInstall() {
        return this.update.blockedReason() == null && this.update.installState() != ModUpdate.Install.DOWNLOADING && this.update.installState() != ModUpdate.Install.DONE;
    }

    private String eyebrow() {
        return switch (this.update.installState()) {
            case DOWNLOADING -> "DOWNLOADING";
            case DONE -> "READY AFTER RESTART";
            case FAILED -> "INSTALL FAILED";
            case NONE -> "UPDATE AVAILABLE";
        };
    }

    private int eyebrowColor() {
        return switch (this.update.installState()) {
            case FAILED -> Theme.get().destructive();
            case DOWNLOADING -> Theme.get().accent();
            default -> green();
        };
    }

    private String installLabel() {
        return switch (this.update.installState()) {
            case DOWNLOADING -> "Downloading...";
            case DONE -> "Installed";
            case FAILED -> "Try Again";
            case NONE -> "Install " + this.update.latestVersion();
        };
    }

    private String statusText() {
        return switch (this.update.installState()) {
            case DOWNLOADING, DONE -> "";
            case FAILED -> this.update.installError();
            case NONE -> {
                final String blocked = this.update.blockedReason();
                yield blocked != null ? blocked : "You have " + this.update.currentVersion();
            }
        };
    }

    private int statusColor() {
        return switch (this.update.installState()) {
            case FAILED -> Theme.get().destructive();
            default -> Theme.get().tertiaryLabel();
        };
    }

    private static void drawText(final WLGraphics2D graphics, final MsdfFont font, final String text, final float x, final float centerY, final float size, final int color) {
        font.extract(graphics, text, x, font.topForBaseline(centerY + size * 0.59043f * 0.5f, size), size, color);
    }

    public static int green() {
        final int[] palette = Theme.get().systemPalette();
        return palette.length > GREEN_INDEX ? ColorUtils.lerpColor(palette[GREEN_INDEX], 0xFF000000, GREEN_DARKEN) : Theme.get().label();
    }

    private boolean interactive() {
        return this.alpha() >= INTERACTIVE_ALPHA;
    }

    @Override
    public boolean isMouseOver(final double mouseX, final double mouseY) {
        return this.interactive() && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (!this.isMouseOver(event.x(), event.y())) {
            return false;
        }
        if (this.installButton.isMouseOver(event.x(), event.y())) {
            this.installButton.mouseClicked(event, doubleClick);
        } else if (this.modrinthButton.isMouseOver(event.x(), event.y())) {
            this.modrinthButton.mouseClicked(event, doubleClick);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(final MouseButtonEvent event) {
        final boolean install = this.installButton.mouseReleased(event);
        final boolean modrinth = this.modrinthButton.mouseReleased(event);
        return install || modrinth;
    }

    private final class Shortcut extends WLWidget {
        private final WLButton button;
        private float shown;

        private Shortcut(final int[] anchor, final ScrollPanel scroll) {
            super(anchor[0], anchor[1], anchor[2], anchor[2]);
            this.button = WLButton.icon(anchor[0], anchor[1], anchor[2], anchor[2], press -> scroll.scrollTo(0f));
            this.shown = this.wanted() ? 1f : 0f;
        }

        private boolean wanted() {
            return ModUpdateBanner.this.scrolledAway();
        }

        @Override
        protected void extract(final WLGraphics2D graphics, final int mouseX, final int mouseY, final float delta) {
            this.shown = MathUtils.approach(this.shown, this.wanted() ? 1f : 0f, SHORTCUT_FADE_SPEED, WLRenderSystem.frameDeltaSeconds());
            final float alpha = Math.max(0f, Math.min(1f, this.getAlpha())) * this.shown;
            if (alpha <= 0.001f) {
                return;
            }
            this.button.setAlpha(alpha);
            graphics.widget(this.button, mouseX, mouseY, delta);
            final float size = Math.min(this.button.getWidth(), this.button.getHeight()) * ICON_RATIO;
            final float cx = this.button.getX() + this.button.getWidth() / 2f;
            final float cy = this.button.getY() + this.button.getHeight() / 2f;
            ResetButton.lift(false, () -> Icons.UPDATE.extractCentered(graphics, cx, cy, size, ColorUtils.withAlpha(green(), alpha), 0f));
        }

        private boolean interactive() {
            return this.shown >= INTERACTIVE_ALPHA && this.getAlpha() > 0.001f;
        }

        @Override
        public boolean isMouseOver(final double mouseX, final double mouseY) {
            return this.interactive() && this.button.isMouseOver(mouseX, mouseY);
        }

        @Override
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (!this.isMouseOver(event.x(), event.y())) {
                return false;
            }
            this.button.mouseClicked(event, doubleClick);
            return true;
        }

        @Override
        public boolean mouseReleased(final MouseButtonEvent event) {
            return this.button.mouseReleased(event);
        }
    }
}
