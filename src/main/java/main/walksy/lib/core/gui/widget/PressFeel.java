package main.walksy.lib.core.gui.widget;

import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.ContentStretch;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.WLRenderSystem;
import main.walksy.lib.core.utils.MathUtils;

public final class PressFeel {
    private float press;
    private float warpX;
    private float warpY;
    private float gx;
    private float gy;
    private float gw;
    private float gh;

    public void update(final boolean held, final double mouseX, final double mouseY, final float x, final float y, final float w, final float h, final float uiScale) {
        final float dt = WLRenderSystem.frameDeltaSeconds();
        final boolean feel = held && !UiStyle.minecraft();
        this.press = MathUtils.approach(this.press, feel ? 1f : 0f, feel ? WLButton.PRESS_IN_SPEED : WLButton.PRESS_OUT_SPEED, dt);
        this.warpX = MathUtils.approach(this.warpX, feel ? WLButton.warpTarget(mouseX, x + w / 2f, w / 2f, uiScale) : 0f, WLButton.WARP_SPEED, dt);
        this.warpY = MathUtils.approach(this.warpY, feel ? WLButton.warpTarget(mouseY, y + h / 2f, h / 2f, uiScale) : 0f, WLButton.WARP_SPEED, dt);
        final float grow = this.grow();
        final float growX = w * grow / 2f;
        final float growY = h * grow / 2f;
        this.gx = x - growX;
        this.gy = y - growY;
        this.gw = Math.max(1f, w + growX * 2f);
        this.gh = Math.max(1f, h + growY * 2f);
    }

    public float x() {
        return this.gx;
    }

    public float y() {
        return this.gy;
    }

    public float w() {
        return this.gw;
    }

    public float h() {
        return this.gh;
    }

    public float grow() {
        return UiStyle.minecraft() ? 0f : WLButton.PRESS_GROW * this.press;
    }

    public WLGraphics2D.GlassBuilder glass(final WLGraphics2D graphics, final float cornerRadius) {
        return graphics.glass()
            .dimensions(this.gx, this.gy, this.gw, this.gh)
            .cornerRadius(Math.min(cornerRadius * (1f + this.grow()), Math.min(this.gw, this.gh) / 2f))
            .stretch(this.warpX, this.warpY);
    }

    public void content(final WLGraphics2D graphics, final Runnable body) {
        ContentStretch.run(ContentStretch.of(graphics.pose(), this.gx, this.gy, this.gw, this.gh, this.warpX, this.warpY, 1f + this.grow()), body);
    }

    public static boolean held(final PressGate gate) {
        return gate.isArmed() && WLButton.isLeftMouseDown();
    }
}
