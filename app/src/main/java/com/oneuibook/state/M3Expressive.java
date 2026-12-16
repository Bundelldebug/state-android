package com.oneuibook.state;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Material 3 Expressive building blocks (m3.material.io): color roles come from {@link M3},
 * motion uses the expressive spring tokens, shapes use the M3 corner scale and shape library.
 */
final class M3Expressive {
    private M3Expressive() {}

    // ---- Motion: expressive spring tokens (stiffness, damping ratio) ----
    static final float[] SPATIAL_FAST = {800f, 0.6f};
    static final float[] SPATIAL_DEFAULT = {380f, 0.8f};
    static final float[] SPATIAL_SLOW = {200f, 0.8f};
    static final float[] EFFECTS_FAST = {3800f, 1f};
    static final float[] EFFECTS_DEFAULT = {1600f, 1f};
    static final float[] EFFECTS_SLOW = {800f, 1f};

    static Ui.Spring spring(float[] token, float precision) { return new Ui.Spring(token[0], token[1], precision); }

    // ---- Shape: corner scale in dp ----
    static final float XS = 4f, SM = 8f, MD = 12f, LG = 16f, LG_UP = 20f, XL = 28f, XL_UP = 32f, XXL = 48f;

    // Kept for callers that rotate through tile colors.
    static final int BLUE = 0, RED = 1, YELLOW = 2, GREEN = 3, INDIGO = 4, HUES = 3;

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF r = new RectF();
    private static final Path path = new Path();

    static int hue(int i) { return ((i % HUES) + HUES) % HUES; }
    /** Container color for a rotating role: primary, secondary, tertiary. */
    static int base(int h) {
        switch (hue(h)) { case 1: return M3.secondaryContainer; case 2: return M3.tertiaryContainer; default: return M3.primaryContainer; }
    }
    static int tail(int h) { return base(h); }
    /** Content color on {@link #base(int)}. */
    static int ink(int h) {
        switch (hue(h)) { case 1: return M3.onSecondaryContainer; case 2: return M3.onTertiaryContainer; default: return M3.onPrimaryContainer; }
    }

    /** Flat role color as a shader, for callers that paint with shaders. */
    static Shader shader(int h, float l, float t, float r0, float b) {
        return new android.graphics.LinearGradient(l, t, Math.max(l + 1, r0), b, M3.primary, M3.primary, Shader.TileMode.CLAMP);
    }

    static int surfaceHigh() { return M3.surfaceContainerHighest; }
    static int surfaceContainer() { return M3.surfaceContainer; }

    /** Floating container (toolbars, nav bar, menus): tonal surface with a level-2 shadow. */
    static void drawSurface(Canvas c, RectF box, float rad, float alpha) {
        drawSurface(c, box, rad, alpha, M3.surfaceContainer);
    }

    static void drawSurface(Canvas c, RectF box, float rad, float alpha, int color) {
        if (alpha <= 0.005f || box.isEmpty()) return;
        float rr = Math.min(rad, Math.min(box.width(), box.height()) / 2f);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Ui.alpha(color, alpha));
        p.setShadowLayer(Ui.dpf(6), 0, Ui.dpf(2), Ui.alpha(0xFF000000, alpha * (Ui.dark ? 0.40f : 0.14f)));
        c.drawRoundRect(box, rr, rr, p);
        p.clearShadowLayer();
    }

    /**
     * M3E button container. Pressing morphs the corners (round → square-ish) on the fast spatial spring;
     * the selected state fills with primary, otherwise it is a tonal (secondary container) button.
     */
    static final class Fill extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final float rest, held;
        private final float sel;
        private final Ui.Spring press = spring(SPATIAL_FAST, 0.002f);
        private final Ui.Spring state = spring(EFFECTS_FAST, 0.002f);
        private boolean down;

        Fill(float sel, float restDp, float pressedDp) {
            this.sel = sel;
            this.rest = Ui.dpf(restDp);
            this.held = Ui.dpf(pressedDp);
            press.onUpdate = this::invalidateSelf;
            state.onUpdate = this::invalidateSelf;
        }

        Fill hue(int h) { return this; }

        private float radius() {
            float full = Math.min(box.width(), box.height()) / 2f;
            return Math.max(0f, Ui.lerp(Math.min(rest, full), Math.min(held, full), press.value));
        }

        @Override public void draw(Canvas c) {
            box.set(getBounds());
            if (box.isEmpty()) return;
            float rad = radius();
            int fill = sel > 0.5f ? M3.primary : M3.secondaryContainer;
            int on = sel > 0.5f ? M3.onPrimary : M3.onSecondaryContainer;
            paint.setColor(fill);
            c.drawRoundRect(box, rad, rad, paint);
            float s = Ui.clamp(state.value, 0f, 1f);
            if (s > 0f) { // pressed state layer: 10% of the content color
                paint.setColor(Ui.alpha(on, 0.10f * s));
                c.drawRoundRect(box, rad, rad, paint);
            }
        }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] st) {
            boolean now = false;
            for (int s : st) if (s == android.R.attr.state_pressed) now = true;
            if (now == down) return false;
            down = now;
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) { press.snap(now ? 1f : 0f); state.snap(now ? 1f : 0f); return true; }
            press.to(now ? 1f : 0f);
            state.to(now ? 1f : 0f);
            return true;
        }

        @Override public void getOutline(Outline o) { box.set(getBounds()); o.setRoundRect(getBounds(), radius()); }
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Icon container in an M3E library shape (circle, 4-sided cookie, 9-sided cookie, soft burst) and a container color. */
    static final class ShapeTile extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int index;

        ShapeTile(int index) { this.index = Math.abs(index); }

        @Override public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) return;
            paint.setColor(base(index));
            shapePath(path, index % 4, b.exactCenterX(), b.exactCenterY(), Math.min(b.width(), b.height()) / 2f);
            c.drawPath(path, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Builds one of the shape-library shapes as a polar curve. 0 circle, 1 cookie-4, 2 cookie-9, 3 soft burst. */
    static void shapePath(Path out, int kind, float cx, float cy, float rad) {
        out.reset();
        if (kind == 0) { out.addCircle(cx, cy, rad, Path.Direction.CW); return; }
        int lobes = kind == 1 ? 4 : kind == 2 ? 9 : 10;
        float depth = kind == 1 ? 0.10f : kind == 2 ? 0.07f : 0.12f;
        int n = 144;
        for (int i = 0; i <= n; i++) {
            double t = Math.PI * 2 * i / n - Math.PI / 2;
            double k = (1 + Math.cos(lobes * (t + Math.PI / 2))) / 2; // 1 on a lobe, 0 between
            if (kind == 3) k = Math.pow(k, 0.6);
            double rr = rad * (1 - depth + depth * k);
            float x = (float) (cx + rr * Math.cos(t)), y = (float) (cy + rr * Math.sin(t));
            if (i == 0) out.moveTo(x, y); else out.lineTo(x, y);
        }
        out.close();
    }

    /** Section title: title-small in primary, as in M3 lists. */
    static void decorateTitle(TextView t) {
        if (t == null) return;
        t.setTextColor(M3.primary);
        t.setTypeface(Ui.semibold);
    }

    /** M3E segmented list: items are separate containers with 4dp inner and 20dp outer corners and a 2dp gap; a held item rounds fully. */
    static final class Segments extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path seg = new Path();
        private final RectF box = new RectF();
        private final float[] radii = new float[8];

        Segments(Context c) {
            super(c);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
        }

        private boolean isSeg(View v) { return v.getVisibility() == VISIBLE && v.getHeight() > Ui.dp(4); }

        @Override protected void onDraw(Canvas c) {
            int first = -1, last = -1;
            for (int i = 0; i < getChildCount(); i++) {
                if (!isSeg(getChildAt(i))) continue;
                if (first < 0) first = i;
                last = i;
            }
            float outer = Ui.dpf(LG_UP), inner = Ui.dpf(XS), seam = Ui.dpf(1f);
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (!isSeg(v)) continue;
                box.set(v.getLeft(), v.getTop() + (i == first ? 0 : seam), v.getRight(), v.getBottom() - (i == last ? 0 : seam));
                boolean held = v.isPressed();
                float top = held ? Ui.dpf(LG) : (i == first ? outer : inner);
                float bot = held ? Ui.dpf(LG) : (i == last ? outer : inner);
                for (int k = 0; k < 4; k++) radii[k] = top;
                for (int k = 4; k < 8; k++) radii[k] = bot;
                seg.reset();
                seg.addRoundRect(box, radii, Path.Direction.CW);
                paint.setColor(held ? Ui.mix(M3.surfaceContainerLowest, M3.onSurface, 0.10f) : M3.surfaceContainerLowest);
                c.drawPath(seg, paint);
            }
        }

        @Override public void childDrawableStateChanged(View child) { super.childDrawableStateChanged(child); invalidate(); }
        @Override protected void onLayout(boolean ch, int l, int t, int r0, int b) { super.onLayout(ch, l, t, r0, b); invalidate(); }
    }

    /** M3 switch: 52×32 track; handle 16dp off, 24dp on, 28dp pressed; check icon when on. */
    static void drawSwitch(Canvas c, float w, float h, float pos, float press) {
        float tw = Ui.dpf(52), th = Ui.dpf(32), left = (w - tw) / 2f, top = (h - th) / 2f;
        float on = Ui.clamp(pos, 0f, 1f), pr = Ui.clamp(press, 0f, 1f);
        r.set(left, top, left + tw, top + th);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Ui.mix(M3.surfaceContainerHighest, M3.primary, on));
        c.drawRoundRect(r, th / 2f, th / 2f, p);
        if (on < 1f) {
            float sw = Ui.dpf(2);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor(Ui.alpha(M3.outline, 1f - on));
            r.inset(sw / 2f, sw / 2f);
            c.drawRoundRect(r, r.height() / 2f, r.height() / 2f, p);
            p.setStyle(Paint.Style.FILL);
        }
        float cx = left + th / 2f + (tw - th) * on, cy = h / 2f;
        float rad = Ui.lerp(Ui.lerp(Ui.dpf(8), Ui.dpf(12), on), Ui.dpf(14), pr);
        p.setColor(Ui.mix(M3.outline, M3.onPrimary, on));
        c.drawCircle(cx, cy, rad, p);
        if (on > 0.55f) Icons.draw(c, Icons.CHECK, cx, cy, Ui.dpf(16), Ui.alpha(M3.onPrimaryContainer, (on - 0.55f) / 0.45f));
    }

    /** M3E slider: 16dp track split by a 4dp bar handle with a 6dp gap; the handle narrows while dragged; stop dot at the end. */
    static void drawSlider(Canvas c, float left, float right, float cy, float value, float press, int rest, int handleCol) {
        float v = Ui.clamp(value, 0f, 1f), pr = Ui.clamp(press, 0f, 1f);
        float track = Ui.dpf(16), handle = Ui.dpf(44);
        float x = left + (right - left) * v;
        float hw = Ui.lerp(Ui.dpf(4), Ui.dpf(2), pr), gap = hw / 2f + Ui.dpf(6);
        float outer = track / 2f, inner = Ui.dpf(2);
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        if (x - gap > left + 1f) {
            r.set(left, cy - track / 2f, x - gap, cy + track / 2f);
            p.setColor(M3.primary);
            half(c, outer, inner);
        }
        if (right > x + gap + 1f) {
            r.set(x + gap, cy - track / 2f, right, cy + track / 2f);
            p.setColor(M3.secondaryContainer);
            half(c, inner, outer);
            p.setColor(M3.primary);
            c.drawCircle(right - outer, cy, Ui.dpf(2), p);
        }
        r.set(x - hw / 2f, cy - handle / 2f, x + hw / 2f, cy + handle / 2f);
        p.setColor(M3.primary);
        c.drawRoundRect(r, hw / 2f, hw / 2f, p);
    }

    private static void half(Canvas c, float startR, float endR) {
        path.reset();
        path.addRoundRect(r, new float[]{startR, startR, endR, endR, endR, endR, startR, startR}, Path.Direction.CW);
        c.drawPath(path, p);
    }

    static boolean isLight(int color) {
        int r0 = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        return (r0 * 299 + g * 587 + b * 114) / 1000 > 150;
    }
}
