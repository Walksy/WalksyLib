package main.walksy.lib.core.gui.liquid;

import java.util.ArrayList;
import java.util.List;

import main.walksy.lib.core.gui.WLScreen;
import main.walksy.lib.core.gui.style.UiStyle;
import main.walksy.lib.core.render.WLGraphics2D;
import main.walksy.lib.core.render.glass.api.GlassStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class LiquidMorph {
    private static long NEXT_ID = 1L;
    private static final float MAX_STEP = 0.25f;
    private static final float MAX_FRAME_TICKS = 1.5f;
    private static final float SWELL_TICKS = 1.2f;
    private static final float SWELL_FACTOR = 2.0f;
    private static final float SWELL_BIAS = 0.25f;
    private static final float SWELL_REACH = 1.0f;
    private static final float SWELL_OMEGA = 1.3f;
    private static final float SWELL_ZETA = 0.95f;
    private static final float FLIGHT_OMEGA_X = 1.0f;
    private static final float FLIGHT_ZETA_X = 0.78f;
    private static final float FLIGHT_OMEGA_Y = 0.86f;
    private static final float FLIGHT_ZETA_Y = 0.68f;
    private static final float DAMPED_OMEGA = 0.95f;
    private static final float DAMPED_ZETA = 1.0f;
    private static final float UNFOLD_LEAD_OMEGA = 0.95f;
    private static final float UNFOLD_LEAD_ZETA = 0.62f;
    private static final float COLLAPSE_OMEGA_X = 1.05f;
    private static final float COLLAPSE_ZETA_X = 0.74f;
    private static final float COLLAPSE_OMEGA_Y = 0.92f;
    private static final float COLLAPSE_ZETA_Y = 0.66f;
    private static final float COLLAPSE_TICKS = 2.4f;
    private static final float CONTRACT_OMEGA = 1.0f;
    private static final float CONTRACT_ZETA = 0.95f;
    private static final float RADIUS_OMEGA = 0.9f;
    private static final float ROUND_LAND_SPAN = 0.30f;
    private static final float ROUND_CAP = 4f;
    private static final float REST_SMOOTHING = 0.003f;
    private static final float MELT_GAIN = 0.040f;
    private static final float MELT_CAP = 0.045f;
    private static final float MELT_ANCHOR_CAP = 0.9f;
    private static final float MELT_MIN_PX = 12f;
    private static final float MELT_TRAVEL_SHARE = 0.25f;
    private static final float BRIDGE_ANCHOR_CAP = 4f;
    private static final float MERGE_MIN_ANCHOR = 0.6f;
    private static final float MERGE_FULL = 0.15f;
    private static final float MERGE_GONE = 0.4f;
    private static final float CLOSE_FILL_SPAN = 0.45f;
    private static final float CLOSE_FILL_TICKS = 3f;
    private static final float OVERSHOOT_FRACTION = 0.08f;
    private static final float OVERSHOOT_MIN = 1.5f;
    private static final float OVERSHOOT_MAX = 8f;
    private final long id = NEXT_ID++;
    private final Spring x0 = new Spring();
    private final Spring y0 = new Spring();
    private final Spring x1 = new Spring();
    private final Spring y1 = new Spring();
    private final Spring radius = new Spring();
    private LiquidRect anchor;
    private LiquidRect panel;
    private boolean closing;
    private boolean swelling;
    private float swellClock;
    private boolean springy;
    private boolean contracting;
    private float collapseClock;
    private float roundness;
    private float fill;
    private MorphProfile profile = MorphProfile.apple();
    private boolean bridged = true;

    private static final class Spring {
        float value;
        float velocity;
        float target;
        float omega;
        float zeta;
        float dir;
        float cap = Float.MAX_VALUE;

        void configure(final float omega, final float zeta) {
            this.omega = omega;
            this.zeta = zeta;
        }

        void reset(final float at) {
            this.value = at;
            this.velocity = 0f;
            this.target = at;
            this.dir = 0f;
        }

        void aim(final float target, final float cap) {
            this.value = this.shown();
            this.target = target;
            this.cap = Math.max(OVERSHOOT_MIN, cap);
            final float travel = target - this.value;
            this.dir = Math.abs(travel) < 0.5f ? 0f : Math.signum(travel);
        }

        void step(final float dt) {
            final float k = this.omega * this.omega;
            final float c = 2f * this.zeta * this.omega;
            this.velocity += (k * (this.target - this.value) - c * this.velocity) * dt;
            this.value += this.velocity * dt;
        }

        boolean settled(final float eps) {
            return Math.abs(this.target - this.value) < eps && Math.abs(this.velocity) < eps;
        }

        void snap() {
            this.value = this.target;
            this.velocity = 0f;
        }

        float shown() {
            if (this.dir == 0f) {
                return this.value;
            }
            final float past = (this.value - this.target) * this.dir;
            if (past <= 0f) {
                return this.value;
            }
            return this.target + this.dir * this.cap * (float) Math.tanh(past / this.cap);
        }
    }

    public LiquidMorph profile(final MorphProfile v) {
        this.profile = v == null ? MorphProfile.apple() : v;
        return this;
    }

    public MorphProfile profile() {
        return this.profile;
    }

    public LiquidMorph bridged(final boolean v) {
        this.bridged = v;
        return this;
    }

    public void open(final LiquidRect anchor, final LiquidRect panel, final boolean springy) {
        this.anchor = anchor;
        this.panel = panel;
        this.closing = false;
        this.contracting = false;
        this.roundness = 1f;
        this.fill = 0f;
        this.x0.reset(anchor.x());
        this.y0.reset(anchor.y());
        this.x1.reset(anchor.x() + anchor.w());
        this.y1.reset(anchor.y() + anchor.h());
        this.radius.reset(anchor.clampedRadius());
        this.radius.configure(RADIUS_OMEGA, 1f);
        this.springy = springy && !UiStyle.minecraft();
        if (this.springy) {
            this.swelling = true;
            this.swellClock = 0f;
            this.configureAll(SWELL_OMEGA, SWELL_ZETA, SWELL_OMEGA, SWELL_ZETA);
            this.targetRect(this.swollenAnchor());
        } else {
            this.swelling = false;
            this.configureUnfold();
            this.targetRect(this.panel);
        }
    }

    public void settleOpen(final LiquidRect anchor, final LiquidRect panel) {
        this.settle(anchor, panel, panel);
        this.closing = false;
        this.contracting = false;
        this.roundness = 0f;
    }

    public void settleClosed(final LiquidRect anchor, final LiquidRect panel) {
        this.settle(anchor, panel, anchor);
        this.closing = true;
        this.contracting = true;
        this.roundness = 1f;
    }

    private void settle(final LiquidRect anchor, final LiquidRect panel, final LiquidRect at) {
        this.anchor = anchor;
        this.panel = panel;
        this.swelling = false;
        this.springy = !UiStyle.minecraft();
        this.radius.configure(RADIUS_OMEGA, 1f);
        this.configureUnfold();
        this.x0.reset(at.x());
        this.y0.reset(at.y());
        this.x1.reset(at.x() + at.w());
        this.y1.reset(at.y() + at.h());
        this.radius.reset(at.clampedRadius());
    }

    public void reopen() {
        if (this.anchor == null || this.panel == null) {
            return;
        }
        this.closing = false;
        this.contracting = false;
        this.swelling = false;
        this.radius.configure(RADIUS_OMEGA, 1f);
        if (this.springy) {
            this.configureAll(FLIGHT_OMEGA_X, FLIGHT_ZETA_X, FLIGHT_OMEGA_Y, FLIGHT_ZETA_Y);
        } else {
            this.configureUnfold();
        }
        this.targetRect(this.panel);
    }

    private void release() {
        this.swelling = false;
        this.configureAll(FLIGHT_OMEGA_X, FLIGHT_ZETA_X, FLIGHT_OMEGA_Y, FLIGHT_ZETA_Y);
        this.targetRect(this.panel);
    }

    public void close() {
        this.fill = 0f;
        this.closing = true;
        this.swelling = false;
        final float k = this.profile.closeSpeed;
        this.radius.configure(RADIUS_OMEGA * k, 1f);
        if (!this.springy) {
            this.contracting = true;
            this.configureAll(DAMPED_OMEGA * k, DAMPED_ZETA, DAMPED_OMEGA * k, DAMPED_ZETA);
            final Spring lead = this.leadingEdgeIsBottom() ? this.y1 : this.y0;
            lead.configure(UNFOLD_LEAD_OMEGA * k, DAMPED_ZETA);
            this.targetRect(this.anchorRect());
            return;
        }
        final LiquidRect swollen = this.swollenAnchor();
        final LiquidRect cur = this.current();
        if (cur.w() + cur.h() <= swollen.w() + swollen.h()) {
            this.contract();
            return;
        }
        this.contracting = false;
        this.collapseClock = 0f;
        this.configureAll(COLLAPSE_OMEGA_X * k, COLLAPSE_ZETA_X, COLLAPSE_OMEGA_Y * k, COLLAPSE_ZETA_Y);
        this.targetRect(swollen);
    }

    private void contract() {
        this.contracting = true;
        final float k = this.profile.closeSpeed;
        this.configureAll(CONTRACT_OMEGA * k, CONTRACT_ZETA, CONTRACT_OMEGA * k, CONTRACT_ZETA);
        this.targetRect(this.anchorRect());
    }

    private LiquidRect swollenAnchor() {
        final float aMin = Math.min(this.anchor.w(), this.anchor.h());
        final float aMax = Math.max(this.anchor.w(), this.anchor.h());
        float dx = SWELL_BIAS * (this.panel.centerX() - this.anchor.centerX());
        float dy = SWELL_BIAS * (this.panel.centerY() - this.anchor.centerY());
        final float reach = (float) Math.hypot(dx, dy);
        final float limit = SWELL_REACH * aMax;
        if (reach > limit) {
            dx *= limit / reach;
            dy *= limit / reach;
        }
        final float grow = (SWELL_FACTOR - 1f) * aMin;
        final float w = Math.min(this.anchor.w() + grow, Math.max(this.anchor.w(), this.panel.w()));
        final float h = Math.min(this.anchor.h() + grow, Math.max(this.anchor.h(), this.panel.h()));
        final float cx = this.anchor.centerX() + dx;
        final float cy = this.anchor.centerY() + dy;
        return new LiquidRect(cx - 0.5f * w, cy - 0.5f * h, w, h, 0.5f * Math.min(w, h));
    }

    private LiquidRect anchorRect() {
        return new LiquidRect(this.anchor.x(), this.anchor.y(), this.anchor.w(), this.anchor.h(), this.anchor.clampedRadius());
    }

    private void configureUnfold() {
        this.configureAll(DAMPED_OMEGA, DAMPED_ZETA, DAMPED_OMEGA, DAMPED_ZETA);
        final Spring lead = this.leadingEdgeIsBottom() ? this.y1 : this.y0;
        lead.configure(UNFOLD_LEAD_OMEGA, UNFOLD_LEAD_ZETA);
    }

    private boolean leadingEdgeIsBottom() {
        final float topTravel = Math.abs(this.panel.y() - this.anchor.y());
        final float bottomTravel = Math.abs((this.panel.y() + this.panel.h()) - (this.anchor.y() + this.anchor.h()));
        return bottomTravel >= topTravel;
    }

    private void configureAll(final float omegaX, final float zetaX, final float omegaY, final float zetaY) {
        this.x0.configure(omegaX, zetaX);
        this.x1.configure(omegaX, zetaX);
        this.y0.configure(omegaY, zetaY);
        this.y1.configure(omegaY, zetaY);
    }

    private void targetRect(final LiquidRect r) {
        final float limit = OVERSHOOT_MAX * WLScreen.uiScaleFactor();
        final float capX = Math.min(limit, OVERSHOOT_FRACTION * Math.max(r.w(), r.h()));
        final float capY = capX;
        this.x0.aim(r.x(), capX);
        this.y0.aim(r.y(), capY);
        this.x1.aim(r.x() + r.w(), capX);
        this.y1.aim(r.y() + r.h(), capY);
        this.radius.target = r.cornerRadius();
    }

    public LiquidMorph followAnchor(final LiquidRect anchor) {
        if (anchor == null || anchor.equals(this.anchor)) {
            return this;
        }
        this.anchor = anchor;
        if (this.closing) {
            this.targetRect(this.contracting ? this.anchorRect() : this.swollenAnchor());
        }
        return this;
    }

    public void translate(final float dx, final float dy) {
        if (dx == 0f && dy == 0f) {
            return;
        }
        shift(this.x0, dx);
        shift(this.x1, dx);
        shift(this.y0, dy);
        shift(this.y1, dy);
        if (this.anchor != null) {
            this.anchor = this.anchor.offset(dx, dy);
        }
        if (this.panel != null) {
            this.panel = this.panel.offset(dx, dy);
        }
    }

    private static void shift(final Spring s, final float d) {
        s.value += d;
        s.target += d;
    }

    public void retarget(final LiquidRect next) {
        if (this.closing) {
            return;
        }
        this.panel = next;
        if (!this.swelling) {
            this.targetRect(this.panel);
        }
    }

    public void update(final float delta) {
        if (UiStyle.minecraft()) {
            this.swelling = false;
            this.roundness = 0f;
            if (this.closing && !this.contracting) {
                this.contract();
            }
            this.x0.snap();
            this.y0.snap();
            this.x1.snap();
            this.y1.snap();
            this.radius.snap();
            return;
        }
        final float frame = Mth.clamp(delta, 0f, MAX_FRAME_TICKS);
        if (this.swelling && !this.closing) {
            this.swellClock += frame;
            if (this.swellClock >= SWELL_TICKS) {
                this.release();
            }
        }
        if (this.closing && !this.contracting) {
            this.collapseClock += frame;
            if (this.collapseClock >= COLLAPSE_TICKS / this.profile.closeSpeed) {
                this.contract();
            }
        }
        float dt = frame;
        while (dt > 0f) {
            final float h = Math.min(MAX_STEP, dt);
            this.x0.step(h);
            this.y0.step(h);
            this.x1.step(h);
            this.y1.step(h);
            this.radius.step(h);
            dt -= h;
        }
        if (this.closing && this.anchor != null && this.panel != null) {
            final LiquidRect body = this.bodyRect();
            this.fill = Math.min(this.residueTarget(body, this.mergePx(body)), this.fill + frame / CLOSE_FILL_TICKS);
        }
        if (this.closing) {
            this.roundness = Math.max(this.roundness, 1f - this.value());
        } else if (this.value() >= this.profile.roundSetAt) {
            final float ticks = Math.max(0.01f, this.profile.roundSetTicks);
            this.roundness = Math.max(0f, this.roundness - frame / ticks);
        }
    }

    public boolean isClosing() {
        return this.closing;
    }

    public boolean isDone() {
        return this.closing && this.contracting && this.x0.settled(0.35f) && this.y0.settled(0.35f) && this.x1.settled(0.35f) && this.y1.settled(0.35f) && this.radius.settled(0.35f);
    }

    private float totalTravel() {
        return Math.abs(this.panel.x() - this.anchor.x()) + Math.abs(this.panel.y() - this.anchor.y()) + Math.abs(this.panel.x() + this.panel.w() - this.anchor.x() - this.anchor.w()) + Math.abs(this.panel.y() + this.panel.h() - this.anchor.y() - this.anchor.h());
    }

    public float value() {
        if (this.anchor == null || this.panel == null) {
            return 0f;
        }
        final float total = this.totalTravel();
        if (total < 1f) {
            return this.closing ? 0f : 1f;
        }
        final float remaining = Math.abs(this.panel.x() - this.x0.shown()) + Math.abs(this.panel.y() - this.y0.shown()) + Math.abs(this.panel.x() + this.panel.w() - this.x1.shown()) + Math.abs(this.panel.y() + this.panel.h() - this.y1.shown());
        return Mth.clamp(1f - remaining / total, 0f, 1f);
    }

    private float anchorSeparation() {
        final float gap = Math.abs(this.x0.shown() - this.anchor.x()) + Math.abs(this.y0.shown() - this.anchor.y()) + Math.abs(this.x1.shown() - (this.anchor.x() + this.anchor.w())) + Math.abs(this.y1.shown() - (this.anchor.y() + this.anchor.h()));
        final float span = Math.max(1f, 0.5f * (this.anchor.w() + this.anchor.h()));
        final float t = Mth.clamp(gap / span, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public float anchorDeviation() {
        if (this.anchor == null) {
            return Float.MAX_VALUE;
        }
        final float left = Math.abs(this.x0.shown() - this.anchor.x());
        final float top = Math.abs(this.y0.shown() - this.anchor.y());
        final float right = Math.abs(this.x1.shown() - (this.anchor.x() + this.anchor.w()));
        final float bottom = Math.abs(this.y1.shown() - (this.anchor.y() + this.anchor.h()));
        return Math.max(Math.max(left, top), Math.max(right, bottom));
    }

    public float anchorExtent() {
        return this.anchor == null ? 0f : Math.max(this.anchor.w(), this.anchor.h());
    }

    public float anchorSize() {
        return this.anchor == null ? 0f : Math.min(this.anchor.w(), this.anchor.h());
    }

    public LiquidRect current() {
        final float left = this.x0.shown();
        final float top = this.y0.shown();
        final float w = Math.max(1f, this.x1.shown() - left);
        final float h = Math.max(1f, this.y1.shown() - top);
        return new LiquidRect(left, top, w, h, this.bodyRadius(Math.min(w, h)));
    }

    private float bodyRadius(final float minDim) {
        float r = Math.max(0f, this.radius.value);
        final float swell = this.profile.roundnessSwell * this.roundness * this.landingRelease();
        if (swell > 0f) {
            float round = swell * 0.5f * minDim;
            if (this.anchor != null && this.panel != null) {
                round = Math.min(round, ROUND_CAP * Math.max(this.anchor.clampedRadius(), this.panel.clampedRadius()));
            }
            r = Math.max(r, round);
        }
        return Math.min(r, 0.5f * minDim);
    }

    private float landingRelease() {
        if (!this.closing) {
            return 1f;
        }
        final float t = Mth.clamp(this.value() / ROUND_LAND_SPAN, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public LiquidShape compute() {
        if (this.anchor == null || this.panel == null) {
            return new LiquidShape(List.of(), REST_SMOOTHING);
        }
        final float left = this.x0.shown();
        final float top = this.y0.shown();
        final float w = Math.max(1f, this.x1.shown() - left);
        final float h = Math.max(1f, this.y1.shown() - top);
        final float minDim = Math.min(w, h);
        final float g = this.value();
        final float aMin = Math.max(1f, this.anchorSize());
        final LiquidRect body = new LiquidRect(left, top, w, h, this.bodyRadius(minDim));
        final List<LiquidRect> blobs = new ArrayList<>(3);
        blobs.add(body);
        if (UiStyle.minecraft()) {
            return new LiquidShape(blobs, 0f);
        }
        final float guiH = Math.max(1, Minecraft.getInstance().getWindow().getGuiScaledHeight());
        final float melt = this.melt(body);
        final float mergePx = this.mergePx(body);
        LiquidRect residue = null;
        if (this.profile.anchorResidue > 0f) {
            final float target = this.residueTarget(body, mergePx);
            final float s = this.closing ? Math.min(target, this.fill) : target;
            final float rw = this.anchor.w() * s;
            final float rh = this.anchor.h() * s;
            if (rw > 1.5f && rh > 1.5f) {
                final float acx = this.anchor.centerX();
                final float acy = this.anchor.centerY();
                final float tx = Mth.clamp(acx, body.x(), body.x() + body.w()) - acx;
                final float ty = Mth.clamp(acy, body.y(), body.y() + body.h()) - acy;
                final float len = (float) Math.hypot(tx, ty);
                float cx = acx;
                float cy = acy;
                if (len > 1e-3f) {
                    final float half = 0.5f * (this.anchor.w() * Math.abs(tx) + this.anchor.h() * Math.abs(ty)) / len;
                    final float shift = Math.min(len, (1f - s) * half);
                    cx += tx / len * shift;
                    cy += ty / len * shift;
                }
                residue = new LiquidRect(cx - 0.5f * rw, cy - 0.5f * rh, rw, rh, Math.min(this.anchor.clampedRadius(), 0.5f * Math.min(rw, rh)));
                blobs.add(residue);
            }
        }
        if (this.bridged && this.profile.bridge > 0f) {
            final float envelope = (float) Math.sin(g * Math.PI);
            final float full = this.profile.bridge * Math.min(minDim, BRIDGE_ANCHOR_CAP * aMin) * envelope;
            if (full > 1.5f) {
                final float bx = Mth.lerp(g, this.anchor.centerX(), this.panel.centerX());
                final float by = Mth.lerp(g, this.anchor.centerY(), this.panel.centerY());
                final LiquidRect circle = LiquidRect.circle(bx, by, full);
                float reach = gap(body, circle);
                if (residue != null) {
                    reach = Math.min(reach, gap(residue, circle));
                }
                final float first = merged(reach, mergePx);
                final float bs = full * merged(reach + 0.5f * full * (1f - first), mergePx);
                if (bs > 1.5f) {
                    blobs.add(LiquidRect.circle(bx, by, bs));
                }
            }
        }
        return new LiquidShape(blobs, blobs.size() > 1 ? mergePx / guiH : melt);
    }

    private LiquidRect bodyRect() {
        final float left = this.x0.shown();
        final float top = this.y0.shown();
        final float w = Math.max(1f, this.x1.shown() - left);
        final float h = Math.max(1f, this.y1.shown() - top);
        return new LiquidRect(left, top, w, h, this.bodyRadius(Math.min(w, h)));
    }

    private float melt(final LiquidRect body) {
        final float minDim = Math.min(body.w(), body.h());
        final float speed = Math.abs(this.x0.velocity) + Math.abs(this.y0.velocity) + Math.abs(this.x1.velocity) + Math.abs(this.y1.velocity);
        final float speedNorm = speed / Math.max(8f, Math.max(minDim, MELT_TRAVEL_SHARE * this.totalTravel()));
        final float guiH = Math.max(1, Minecraft.getInstance().getWindow().getGuiScaledHeight());
        final float meltCap = Math.min(MELT_CAP, MELT_ANCHOR_CAP * Math.max(Math.max(1f, this.anchorSize()), MELT_MIN_PX) / guiH);
        return REST_SMOOTHING + Math.min(meltCap, MELT_GAIN * speedNorm);
    }

    private float mergePx(final LiquidRect body) {
        final float guiH = Math.max(1, Minecraft.getInstance().getWindow().getGuiScaledHeight());
        return Math.max(this.melt(body) * guiH, MERGE_MIN_ANCHOR * Math.max(1f, this.anchorSize()));
    }

    private float residueTarget(final LiquidRect body, final float mergePx) {
        if (this.profile.anchorResidue <= 0f) {
            return 0f;
        }
        final float span = this.closing ? Math.min(CLOSE_FILL_SPAN, this.profile.anchorResidue) : this.profile.anchorResidue;
        float s = 1f - Mth.clamp(this.value() / span, 0f, 1f);
        s = s * s * (3f - 2f * s);
        return s * this.anchorSeparation() * merged(gap(body, this.anchorRect()), mergePx);
    }

    private static float merged(final float gap, final float mergePx) {
        final float t = Mth.clamp((gap - MERGE_FULL * mergePx) / Math.max(1e-3f, (MERGE_GONE - MERGE_FULL) * mergePx), 0f, 1f);
        return 1f - t * t * (3f - 2f * t);
    }

    private static float gap(final LiquidRect a, final LiquidRect b) {
        final float ra = a.clampedRadius();
        final float rb = b.clampedRadius();
        final float ax0 = a.x() + ra;
        final float ay0 = a.y() + ra;
        final float ax1 = a.x() + a.w() - ra;
        final float ay1 = a.y() + a.h() - ra;
        final float bx0 = b.x() + rb;
        final float by0 = b.y() + rb;
        final float bx1 = b.x() + b.w() - rb;
        final float by1 = b.y() + b.h() - rb;
        final float dx = Math.max(0f, Math.max(bx0 - ax1, ax0 - bx1));
        final float dy = Math.max(0f, Math.max(by0 - ay1, ay0 - by1));
        return (float) Math.hypot(dx, dy) - ra - rb;
    }

    private static LiquidRect snapped(final LiquidRect r) {
        final int x0 = Math.round(r.x());
        final int y0 = Math.round(r.y());
        final int x1 = Math.round(r.x() + r.w());
        final int y1 = Math.round(r.y() + r.h());
        return new LiquidRect(x0, y0, Math.max(1, x1 - x0), Math.max(1, y1 - y0), 0f);
    }

    public void emit(final WLGraphics2D ctx, final GlassStyle baseStyle, final int layer) {
        final LiquidShape shape = this.compute();
        final List<LiquidRect> blobs = shape.blobs();
        for (int i = 0; i < blobs.size(); i++) {
            final LiquidRect b = UiStyle.minecraft() ? snapped(blobs.get(i)) : blobs.get(i);
            if (b.w() < 0.5f || b.h() < 0.5f) {
                continue;
            }
            final GlassStyle s = baseStyle.copy().layer(layer).smoothing(shape.smoothing()).fadeKey(this.id * 64L + i);
            ctx.glass().dimensions(b.x(), b.y(), b.w(), b.h()).cornerRadius(b.clampedRadius()).style(s).extract();
        }
    }
}
