package main.walksy.lib.core.render.perf;

import main.walksy.lib.core.WalksyLib;
import main.walksy.lib.core.WalksyLibConstants;
import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import main.walksy.lib.core.platform.WLClient;
import main.walksy.lib.core.render.GuiContext;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.render.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class PanelWarmup {
    private static final String TITLE = "Warmup";
    private static final int SETTLED_FRAMES = 10;
    private boolean done;
    private boolean requested;
    private long deferredDelayMs;
    private int framesSinceLoading;

    public void request() {
        if (!this.done) {
            this.requested = true;
        }
    }

    public boolean pending() {
        return this.requested && !this.done && this.ready();
    }

    public void catchUp(final WLGraphics2D graphics) {
        if (this.done) {
            return;
        }
        if (WLClient.overlay() != null || !this.ready()) {
            this.framesSinceLoading = 0;
            return;
        }
        this.framesSinceLoading++;
        final Screen screen = WLClient.screen();
        if (screen instanceof WLScreen) {
            this.done = screen instanceof WalksyLibPanelScreen;
            return;
        }
        if (this.framesSinceLoading < SETTLED_FRAMES) {
            return;
        }
        if (!GuiContext.vanillaBatching()) {
            this.request();
            return;
        }
        if (WLRenderSystem.glassUniforms().claimGlassPass(graphics)) {
            this.onLoadingFinished(graphics);
        }
    }

    public void abandon(final Throwable reason) {
        this.done = true;
        WalksyLib.getLogger().err("Panel warmup skipped, the first opening may stutter: " + reason);
    }

    public void deferDelay(final long ms) {
        this.deferredDelayMs += ms;
    }

    public long takeDeferredDelay() {
        final long delay = this.deferredDelayMs;
        this.deferredDelayMs = 0L;
        return delay;
    }

    public long onLoadingFinished(final WLGraphics2D graphics) {
        if (this.done || graphics == null || !this.ready()) {
            return 0L;
        }
        this.done = true;
        final long startedAt = System.nanoTime();
        try {
            this.warm(graphics);
        } catch (final Throwable broken) {
            WalksyLib.getLogger().err("Panel warmup failed, be prepared for the smoothest opening experience!: " + broken);
        }
        final long tookMs = (System.nanoTime() - startedAt) / 1_000_000L;
        if (WalksyLibConstants.DEV_BUILD) {
            WalksyLib.getLogger().info("Panel warmup took " + tookMs + " ms");
        }
        return tookMs;
    }

    private boolean ready() {
        final Minecraft client = Minecraft.getInstance();
        return client != null && Fonts.SFPRO_DISPLAY != null && client.getWindow().getGuiScaledWidth() > 0 && client.getWindow().getGuiScaledHeight() > 0;
    }

    private void warm(final WLGraphics2D graphics) {
        final Minecraft client = Minecraft.getInstance();
        final int width = client.getWindow().getGuiScaledWidth();
        final int height = client.getWindow().getGuiScaledHeight();
        final WalksyLibPanelScreen screen = new WalksyLibPanelScreen(null, TITLE);
        try {
            screen.init(width, height);
            screen.warmPages();
            screen.warmFrame(graphics);
            WLRenderSystem.warmGlass();
        } finally {
            screen.removed();
        }
        Fonts.prepareOversampledInBackground();
    }
}
