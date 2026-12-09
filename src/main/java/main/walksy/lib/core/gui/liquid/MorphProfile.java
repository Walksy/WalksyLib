package main.walksy.lib.core.gui.liquid;

import main.walksy.lib.core.utils.MathUtils;

public final class MorphProfile {
    public float roundnessSwell = 1f;
    public float roundSetAt = 0.62f;
    public float roundSetTicks = 4f;
    public float anchorResidue = 0.65f;
    public float bridge = 0.50f;
    public float closeSpeed = 1f;
    public float swellTicks = 1.2f;
    public float swellFactor = 2.0f;
    public float swellBias = 0.25f;
    public float swellOmega = 1.3f;
    public float swellZeta = 0.95f;
    public float flightOmegaX = 1.0f;
    public float flightZetaX = 0.78f;
    public float flightOmegaY = 0.86f;
    public float flightZetaY = 0.68f;
    public float collapseOmegaX = 1.05f;
    public float collapseZetaX = 0.74f;
    public float collapseOmegaY = 0.92f;
    public float collapseZetaY = 0.66f;
    public float collapseTicks = 2.4f;
    public float contractOmega = 1.0f;
    public float contractZeta = 0.95f;
    public float overshootFraction = 0.08f;
    public float overshootMax = 8f;
    public float meltGain = 0.040f;
    public float meltCap = 0.045f;
    public float contentRevealStart = 0.35f;
    public float contentRevealFull = 0.75f;
    public float contentAlphaTicks = 4f;
    public float contentBlur = 0f;
    public float closeFlash = 0f;
    public float closeFlashTicks = 3f;
    public float openGlow = 1f;

    public static MorphProfile apple() {
        return new MorphProfile();
    }

    public static MorphProfile blobby() {
        final MorphProfile p = new MorphProfile();
        p.roundSetAt = 1f;
        p.roundSetTicks = 5.5f;
        p.anchorResidue = 0.75f;
        return p;
    }

    public static MorphProfile crisp() {
        final MorphProfile p = new MorphProfile();
        p.roundnessSwell = 0f;
        p.anchorResidue = 0.35f;
        p.bridge = 0.30f;
        return p;
    }

    public static MorphProfile dropdown() {
        final MorphProfile p = new MorphProfile();
        p.roundnessSwell = 0f;
        p.anchorResidue = 0f;
        p.bridge = 0f;
        return p;
    }

    public MorphProfile roundnessSwell(final float v) {
        this.roundnessSwell = MathUtils.clamp(v, 0f, 1f);
        return this;
    }

    public MorphProfile roundSetAt(final float v) {
        this.roundSetAt = MathUtils.clamp(v, 0f, 1f);
        return this;
    }

    public MorphProfile roundSetTicks(final float v) {
        this.roundSetTicks = Math.max(0.01f, v);
        return this;
    }

    public MorphProfile anchorResidue(final float v) {
        this.anchorResidue = MathUtils.clamp(v, 0f, 1f);
        return this;
    }

    public MorphProfile bridge(final float v) {
        this.bridge = Math.max(0f, v);
        return this;
    }

    public MorphProfile closeSpeed(final float v) {
        this.closeSpeed = Math.max(0.1f, v);
        return this;
    }

    public MorphProfile swellTicks(final float v) {
        this.swellTicks = v;
        return this;
    }

    public MorphProfile swellFactor(final float v) {
        this.swellFactor = v;
        return this;
    }

    public MorphProfile swellBias(final float v) {
        this.swellBias = v;
        return this;
    }

    public MorphProfile swellOmega(final float v) {
        this.swellOmega = v;
        return this;
    }

    public MorphProfile swellZeta(final float v) {
        this.swellZeta = v;
        return this;
    }

    public MorphProfile flightOmegaX(final float v) {
        this.flightOmegaX = v;
        return this;
    }

    public MorphProfile flightZetaX(final float v) {
        this.flightZetaX = v;
        return this;
    }

    public MorphProfile flightOmegaY(final float v) {
        this.flightOmegaY = v;
        return this;
    }

    public MorphProfile flightZetaY(final float v) {
        this.flightZetaY = v;
        return this;
    }

    public MorphProfile collapseOmegaX(final float v) {
        this.collapseOmegaX = v;
        return this;
    }

    public MorphProfile collapseZetaX(final float v) {
        this.collapseZetaX = v;
        return this;
    }

    public MorphProfile collapseOmegaY(final float v) {
        this.collapseOmegaY = v;
        return this;
    }

    public MorphProfile collapseZetaY(final float v) {
        this.collapseZetaY = v;
        return this;
    }

    public MorphProfile collapseTicks(final float v) {
        this.collapseTicks = v;
        return this;
    }

    public MorphProfile contractOmega(final float v) {
        this.contractOmega = v;
        return this;
    }

    public MorphProfile contractZeta(final float v) {
        this.contractZeta = v;
        return this;
    }

    public MorphProfile overshootFraction(final float v) {
        this.overshootFraction = v;
        return this;
    }

    public MorphProfile overshootMax(final float v) {
        this.overshootMax = v;
        return this;
    }

    public MorphProfile meltGain(final float v) {
        this.meltGain = v;
        return this;
    }

    public MorphProfile meltCap(final float v) {
        this.meltCap = v;
        return this;
    }

    public MorphProfile contentRevealStart(final float v) {
        this.contentRevealStart = v;
        return this;
    }

    public MorphProfile contentRevealFull(final float v) {
        this.contentRevealFull = v;
        return this;
    }

    public MorphProfile contentAlphaTicks(final float v) {
        this.contentAlphaTicks = v;
        return this;
    }

    public MorphProfile contentBlur(final float v) {
        this.contentBlur = v;
        return this;
    }

    public MorphProfile closeFlash(final float v) {
        this.closeFlash = v;
        return this;
    }

    public MorphProfile closeFlashTicks(final float v) {
        this.closeFlashTicks = v;
        return this;
    }

    public MorphProfile openGlow(final float v) {
        this.openGlow = v;
        return this;
    }

    public MorphProfile copy() {
        final MorphProfile p = new MorphProfile();
        p.roundnessSwell = this.roundnessSwell;
        p.roundSetAt = this.roundSetAt;
        p.roundSetTicks = this.roundSetTicks;
        p.anchorResidue = this.anchorResidue;
        p.bridge = this.bridge;
        p.closeSpeed = this.closeSpeed;
        p.swellTicks = this.swellTicks;
        p.swellFactor = this.swellFactor;
        p.swellBias = this.swellBias;
        p.swellOmega = this.swellOmega;
        p.swellZeta = this.swellZeta;
        p.flightOmegaX = this.flightOmegaX;
        p.flightZetaX = this.flightZetaX;
        p.flightOmegaY = this.flightOmegaY;
        p.flightZetaY = this.flightZetaY;
        p.collapseOmegaX = this.collapseOmegaX;
        p.collapseZetaX = this.collapseZetaX;
        p.collapseOmegaY = this.collapseOmegaY;
        p.collapseZetaY = this.collapseZetaY;
        p.collapseTicks = this.collapseTicks;
        p.contractOmega = this.contractOmega;
        p.contractZeta = this.contractZeta;
        p.overshootFraction = this.overshootFraction;
        p.overshootMax = this.overshootMax;
        p.meltGain = this.meltGain;
        p.meltCap = this.meltCap;
        p.contentRevealStart = this.contentRevealStart;
        p.contentRevealFull = this.contentRevealFull;
        p.contentAlphaTicks = this.contentAlphaTicks;
        p.contentBlur = this.contentBlur;
        p.closeFlash = this.closeFlash;
        p.closeFlashTicks = this.closeFlashTicks;
        p.openGlow = this.openGlow;
        return p;
    }
}
