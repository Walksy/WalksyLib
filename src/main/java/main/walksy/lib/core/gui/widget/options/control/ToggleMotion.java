package main.walksy.lib.core.gui.widget.options.control;

import java.util.Map;
import java.util.WeakHashMap;

public final class ToggleMotion {
    public static final ToggleMotion DEFAULT = new ToggleMotion();
    private static final Map<Object, ToggleMotion> ASSIGNED = new WeakHashMap<>();
    public float pressOutset = 3.5f;
    public float pressWidthRatio = 0f;
    public float pressShift = 0f;
    public float materialIn = 40f;
    public float materialOut = 12f;
    public float sizeStiffness = 400f;
    public float sizeDamping = 20f;
    public float sizeFollow = 40f;
    public boolean springRelease = false;
    public float releaseStiffness = 400f;
    public float releaseDamping = 26f;
    public float dragStiffness = 300f;
    public float dragDamping = 34.6f;
    public float settleStiffness = 120f;
    public float settleDamping = 15f;
    public float stretchPerVelocity = 0.035f;
    public float maxStretch = 4f;
    public float stretchStiffness = 150f;
    public float stretchDamping = 9f;
    public float minHeightScale = 0.8f;
    public float releaseFrost = 0f;
    public float lensTint = 0f;
    public float lensRefraction = 1f;
    public float lensRim = 1f;
    public float trackFlip = 0.98f;
    public float trackColorSpeed = 14f;
    public float pressTrackDim = 0f;

    public static ToggleMotion create() {
        return new ToggleMotion();
    }

    public static void assign(final Object key, final ToggleMotion motion) {
        ASSIGNED.put(key, motion);
    }

    public static ToggleMotion of(final Object key) {
        final ToggleMotion motion = key == null ? null : ASSIGNED.get(key);
        return motion == null ? DEFAULT : motion;
    }

    public ToggleMotion pressOutset(final float v) {
        this.pressOutset = v;
        return this;
    }

    public ToggleMotion pressWidthRatio(final float v) {
        this.pressWidthRatio = v;
        return this;
    }

    public ToggleMotion pressShift(final float v) {
        this.pressShift = v;
        return this;
    }

    public ToggleMotion material(final float in, final float out) {
        this.materialIn = in;
        this.materialOut = out;
        return this;
    }

    public ToggleMotion sizeSpring(final float stiffness, final float damping) {
        this.sizeStiffness = stiffness;
        this.sizeDamping = damping;
        return this;
    }

    public ToggleMotion sizeFollow(final float v) {
        this.sizeFollow = v;
        return this;
    }

    public ToggleMotion releaseSpring(final float stiffness, final float damping) {
        this.springRelease = true;
        this.releaseStiffness = stiffness;
        this.releaseDamping = damping;
        return this;
    }

    public ToggleMotion dragSpring(final float stiffness, final float damping) {
        this.dragStiffness = stiffness;
        this.dragDamping = damping;
        return this;
    }

    public ToggleMotion settleSpring(final float stiffness, final float damping) {
        this.settleStiffness = stiffness;
        this.settleDamping = damping;
        return this;
    }

    public ToggleMotion stretch(final float perVelocity, final float max, final float stiffness, final float damping) {
        this.stretchPerVelocity = perVelocity;
        this.maxStretch = max;
        this.stretchStiffness = stiffness;
        this.stretchDamping = damping;
        return this;
    }

    public ToggleMotion minHeightScale(final float v) {
        this.minHeightScale = v;
        return this;
    }

    public ToggleMotion releaseFrost(final float v) {
        this.releaseFrost = v;
        return this;
    }

    public ToggleMotion lensTint(final float v) {
        this.lensTint = v;
        return this;
    }

    public ToggleMotion lensRefraction(final float v) {
        this.lensRefraction = v;
        return this;
    }

    public ToggleMotion lensRim(final float v) {
        this.lensRim = v;
        return this;
    }

    public ToggleMotion trackFlip(final float v) {
        this.trackFlip = v;
        return this;
    }

    public ToggleMotion trackColorSpeed(final float v) {
        this.trackColorSpeed = v;
        return this;
    }

    public ToggleMotion pressTrackDim(final float v) {
        this.pressTrackDim = v;
        return this;
    }
}
