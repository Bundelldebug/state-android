package com.oneuibook.state;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.Editable;
import android.text.InputType;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;

/**
 * Prism-unified Liquid Glass floating bottom dock for State:
 * 3-tab glass pill (앱 / 업데이트 / 설정) with draggable refracting lens (critically damped, zero bounce)
 * + detached glass search bubble that morphs smoothly into a search bar.
 */
final class Dock extends FrameLayout {
    interface Listener {
        void onTab(int index);
        void onSearch();
        void onExitSearch();
        void onQuery(String q);
    }

    static final int[] TAB_ICONS = {Icons.APPS, Icons.UPDATES, Icons.SETTINGS};

    private final Glass.Backdrop backdrop;
    private final String[] labels;
    private Listener listener;
    int selected = 0;
    int updateBadgeCount = 0;
    float search = 0f;
    private int imeOffset = 0;

    final RectF pill = new RectF(), circle = new RectF(), lens = new RectF();
    private final Glass.Surface barGlass = new Glass.Surface();
    private final Glass.Surface lensGlass = new Glass.Surface();

    // Critically damped springs matching Prism 9.5.17 (smooth fluid glide, zero bounce)
    private final Ui.Spring lensX = new Ui.Spring(800f, 0.6f, 0.4f);
    private final Ui.Spring lift = new Ui.Spring(560f, 1.0f, 0.002f);
    private final Ui.Spring searchPress = new Ui.Spring(640f, 1.0f, 0.002f);
    /** M3E floating toolbar state: animated selection index and the item boxes it produces. */
    private final Ui.Spring selK = new Ui.Spring(M3Expressive.SPATIAL_DEFAULT[0], M3Expressive.SPATIAL_DEFAULT[1], 0.001f);
    private RectF[] items;
    private float[] labelW;
    private final Paint itemLabel = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float itemE(int i) { return Ui.clamp(1f - Math.abs(selK.value - i), 0f, 1f); }

    private float toolbarWidth() {
        ensureItems();
        float w = Ui.dpf(16) + Ui.dpf(48) * labels.length + Ui.dpf(4) * (labels.length - 1);
        for (int i = 0; i < labels.length; i++) w += (labelW[i] + Ui.dpf(8)) * itemE(i);
        return w;
    }

    private void ensureItems() {
        if (items != null) return;
        itemLabel.setTypeface(Ui.semibold);
        itemLabel.setTextSize(Ui.sp(14f));
        items = new RectF[labels.length];
        labelW = new float[labels.length];
        for (int i = 0; i < labels.length; i++) { items[i] = new RectF(); labelW[i] = itemLabel.measureText(labels[i]); }
    }

    private void layoutItems() {
        ensureItems();
        float x = pill.left + Ui.dpf(8), cy = pill.centerY(), ih = Ui.dpf(48);
        for (int i = 0; i < labels.length; i++) {
            float w = ih + (labelW[i] + Ui.dpf(8)) * itemE(i);
            items[i].set(x, cy - ih / 2f, x + w, cy + ih / 2f);
            x += w + Ui.dpf(4);
        }
    }

    private static int blend(int a, int b, float t) {
        t = Ui.clamp(t, 0f, 1f);
        int r = Math.round(((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int g = Math.round(((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int bl = Math.round((a & 255) + (((b & 255) - (a & 255)) * t));
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private void drawFloatingToolbar(Canvas c) {
        float a = 1f - Ui.clamp(search * 2.2f, 0f, 1f);
        fill.setShader(null);
        fill.setColor(Ui.alpha(M3.surfaceContainer, Math.max(a, search > 0.01f ? 1f : 0f)));
        fill.setShadowLayer(Ui.dpf(8), 0, Ui.dpf(3), 0x38000000);
        float rad = pill.height() / 2f;
        c.drawRoundRect(pill, rad, rad, fill);
        fill.clearShadowLayer();
        if (a <= 0.01f) return;
        layoutItems();
        int n = labels.length;
        int i0 = (int) Math.floor(Ui.clamp(selK.value, 0f, n - 1)), i1 = Math.min(n - 1, i0 + 1);
        float f = Ui.clamp(selK.value - i0, 0f, 1f);
        RectF r0 = items[i0], r1 = items[i1];
        lens.set(Ui.lerp(r0.left, r1.left, f), r0.top, Ui.lerp(r0.right, r1.right, f), r0.bottom);
        if (touch == 1) lens.inset(Ui.dpf(2) * lift.value, Ui.dpf(2) * lift.value);
        fill.setColor(Ui.alpha(M3.secondaryContainer, a));
        c.drawRoundRect(lens, lens.height() / 2f, lens.height() / 2f, fill);
        for (int i = 0; i < n; i++) {
            float e = itemE(i);
            int col = Ui.alpha(blend(M3.onSurfaceVariant, M3.onSecondaryContainer, e), a);
            RectF r = items[i];
            float ix = r.left + Ui.dpf(24);
            Icons.draw(c, TAB_ICONS[i], ix, r.centerY(), Ui.dpf(22), col);
            if (e > 0.02f) {
                c.save();
                c.clipRect(r);
                itemLabel.setColor(Ui.alpha(col, e));
                c.drawText(labels[i], r.left + Ui.dpf(44), r.centerY() + itemLabel.getTextSize() * 0.36f, itemLabel);
                c.restore();
            }
            if (i == 1 && updateBadgeCount > 0) {
                // M3 large badge: error container dot with a digit, at the icon's top-end corner
                fill.setColor(Ui.alpha(M3.error, a));
                float bx = ix + Ui.dpf(10), by = r.centerY() - Ui.dpf(10);
                c.drawCircle(bx, by, Ui.dpf(8f), fill);
                badgePaint.setColor(Ui.alpha(M3.onError, a));
                c.drawText(String.valueOf(Math.min(9, updateBadgeCount)), bx, by + Ui.dpf(3.3f), badgePaint);
            }
        }
        // search FAB: 56dp, 16dp corners, primary container
        if (!circle.isEmpty()) {
            float fr = Ui.dpf(16) - Ui.dpf(4) * searchPress.value;
            fill.setColor(Ui.alpha(M3.primaryContainer, a));
            fill.setShadowLayer(Ui.dpf(8), 0, Ui.dpf(3), Ui.alpha(0xFF000000, 0.22f * a));
            c.drawRoundRect(circle, fr, fr, fill);
            fill.clearShadowLayer();
            Icons.draw(c, Icons.SEARCH, circle.centerX(), circle.centerY(), Ui.dpf(24), Ui.alpha(M3.onPrimaryContainer, a));
        }
    }

    private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint badgePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Path lensPath = new android.graphics.Path();
    private ValueAnimator searchAnim;

    final EditText field;
    private int touch = 0; // 0=none, 1=tab, 2=search
    private float downX;
    private boolean dragging;

    Dock(Context c, Glass.Backdrop backdrop, String[] labels) {
        super(c);
        this.backdrop = backdrop;
        this.labels = labels;
        setWillNotDraw(false);
        setClipChildren(false);

        labelPaint.setTypeface(Ui.semibold);
        labelPaint.setTextSize(Ui.sp(10.5f));
        labelPaint.setTextAlign(Paint.Align.CENTER);

        badgePaint.setTypeface(Ui.bold);
        badgePaint.setTextSize(Ui.sp(9.5f));
        badgePaint.setTextAlign(Paint.Align.CENTER);

        barGlass.blurDp = Ui.barBlur();
        barGlass.refractDp = 17f;
        barGlass.edgeDp = 26f;
        barGlass.outerDp = 7f;
        barGlass.outerRefractDp = 12f;
        barGlass.chroma = 0f;
        barGlass.vibrance = 1.35f;
        barGlass.rim = 0.32f;
        barGlass.edgeDark = 0.32f;
        barGlass.shadowAlpha = 0.16f;

        lensGlass.blur = false;
        lensGlass.refractDp = 22f;
        lensGlass.edgeDp = 28f;
        lensGlass.outerDp = 8f;
        lensGlass.outerRefractDp = 14f;
        lensGlass.chroma = 0.9f;
        lensGlass.rim = 0.6f;
        lensGlass.shadowAlpha = 0.16f;

        Runnable inv = this::invalidate;
        lensX.onUpdate = inv;
        selK.onUpdate = this::invalidate;
        lift.onUpdate = inv;
        searchPress.onUpdate = inv;

        field = new EditText(c);
        field.setBackground(null);
        field.setSingleLine(true);
        field.setHint(c.getString(R.string.search_hint));
        field.setHintTextColor(Ui.text3());
        field.setTextColor(Ui.text());
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        field.setTypeface(Ui.medium);
        field.setGravity(Gravity.CENTER_VERTICAL);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                InputMethodManager imm = (InputMethodManager) c.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(field.getWindowToken(), 0);
                field.clearFocus();
                return true;
            }
            return false;
        });
        field.setVisibility(GONE);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (listener != null) listener.onQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        addView(field);
    }

    void setListener(Listener l) { listener = l; }
    void setImeOffset(int ime) { imeOffset = ime; requestLayout(); invalidate(); }
    void setUpdateBadge(int count) { updateBadgeCount = Math.max(0, count); invalidate(); }
    boolean animating() { return lensX.running || selK.running || lift.running || searchPress.running || (searchAnim != null && searchAnim.isRunning()); }

    void select(int index, boolean animate) {
        selected = Math.max(0, Math.min(labels.length - 1, index));
        if (animate) selK.to(selected); else selK.snap(selected);
        layoutRects();
        float tx = tabCenterX(selected);
        if (animate && pill.width() > 1) lensX.to(tx);
        else lensX.snap(tx);
        invalidate();
    }

    void setSearchMode(boolean open) {
        if (searchAnim != null) searchAnim.cancel();
        searchAnim = ValueAnimator.ofFloat(search, open ? 1f : 0f);
        searchAnim.setDuration(260);
        searchAnim.setInterpolator(Ui.EMPHASIZED);
        searchAnim.addUpdateListener(a -> {
            search = (float) a.getAnimatedValue();
            field.setVisibility(search > 0.35f ? VISIBLE : GONE);
            field.setAlpha(Ui.clamp((search - 0.35f) / 0.65f, 0f, 1f));
            requestLayout();
            invalidate();
        });
        searchAnim.start();
        if (open) {
            field.setVisibility(VISIBLE);
            field.requestFocus();
            InputMethodManager imm = getContext().getSystemService(InputMethodManager.class);
            if (imm != null) imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
        } else {
            field.setText("");
            field.clearFocus();
            InputMethodManager imm = getContext().getSystemService(InputMethodManager.class);
            if (imm != null) imm.hideSoftInputFromWindow(field.getWindowToken(), 0);
        }
    }

    private float tabCenterX(int idx) {
        if (pill.width() <= 0) return 0f;
        float pad = Ui.dpf(5);
        float seg = (pill.width() - pad * 2f) / labels.length;
        return pill.left + pad + seg * (idx + 0.5f);
    }

    private void layoutRects() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float barH = Ui.dpf(60);
        float margin = Ui.dpf(18);
        float gap = Ui.dpf(12);
        float bottom = h - Math.max(Ui.navInset, Ui.dp(12)) - Ui.dpf(10) - imeOffset;
        float top = bottom - barH;
        float maxW = Math.min(w - margin * 2f, Ui.dpf(440));
        float left = (w - maxW) / 2f;
        float right = left + maxW;

        if (Ui.eStyle) {
            // M3E floating toolbar (64dp pill, 16dp margins) with the tabs, paired with a search FAB;
            // in search mode the toolbar grows into the search field.
            float pad = Ui.dpf(16);
            float fBottom = h - Ui.navInset - pad - imeOffset, fTop = fBottom - Ui.dpf(64);
            float tw = toolbarWidth(), fab = Ui.dpf(56), g = Ui.dpf(12);
            float fl = (w - tw - g - fab) / 2f;
            float k = Ui.clamp(search, 0f, 1f);
            pill.set(Ui.lerp(fl, pad, k), Ui.lerp(fTop, fBottom - Ui.dpf(56), k), Ui.lerp(fl + tw, w - pad, k), fBottom);
            float fcy = (fTop + fBottom) / 2f;
            if (k > 0.01f) circle.setEmpty();
            else circle.set(fl + tw + g, fcy - fab / 2f, fl + tw + g + fab, fcy + fab / 2f);
        } else if (search > 0.01f) {
            float pillRight = Ui.lerp(right - barH - gap, right, search);
            pill.set(left, top, pillRight, bottom);
            circle.set(Ui.lerp(right - barH, right - barH, search), top, right, bottom);
        } else {
            pill.set(left, top, right - barH - gap, bottom);
            circle.set(right - barH, top, right, bottom);
        }
        if (lensX.value < pill.left || lensX.value > pill.right) {
            lensX.snap(tabCenterX(selected));
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        layoutRects();
        if (pill.width() > Ui.dp(60)) {
            int padL = (int) (pill.left + Ui.dpf(44));
            int padR = (int) (pill.right - Ui.dpf(44));
            field.measure(MeasureSpec.makeMeasureSpec(Math.max(0, padR - padL), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec((int) pill.height(), MeasureSpec.EXACTLY));
            field.layout(padL, (int) pill.top, padR, (int) pill.bottom);
        }
    }

    @Override protected void onDraw(Canvas c) {
        layoutRects();
        if (pill.width() <= 1) return;

        barGlass.tint = Ui.barTint();
        barGlass.blurDp = Ui.barBlur();

        if (Ui.eStyle) {
            drawFloatingToolbar(c);
            if (search > 0.45f) {
                float a = Ui.clamp((search - 0.45f) / 0.55f, 0f, 1f);
                Icons.draw(c, Icons.SEARCH, pill.left + Ui.dpf(24), pill.centerY(), Ui.dpf(20), Ui.alpha(Ui.text2(), a));
                Icons.draw(c, Icons.CLOSE, pill.right - Ui.dpf(24), pill.centerY(), Ui.dpf(18), Ui.alpha(Ui.text2(), a));
            }
            return;
        } else if (search < 0.99f) {
            barGlass.shapes(pill, pill.height() / 2f, circle, circle.height() / 2f, null, 0);
            barGlass.draw(c, this, backdrop);
        } else {
            barGlass.shapes(pill, pill.height() / 2f, null, 0, null, 0);
            barGlass.draw(c, this, backdrop);
        }

        if (search > 0.45f) {
            float a = Ui.clamp((search - 0.45f) / 0.55f, 0f, 1f);
            Icons.draw(c, Icons.SEARCH, pill.left + Ui.dpf(24), pill.centerY(), Ui.dpf(20), Ui.alpha(Ui.text2(), a));
            Icons.draw(c, Icons.CLOSE, pill.right - Ui.dpf(24), pill.centerY(), Ui.dpf(18), Ui.alpha(Ui.text2(), a));
            return;
        }

        float tabAlpha = 1f - Ui.clamp(search * 2.2f, 0f, 1f);
        float pad = Ui.dpf(5);
        float seg = (pill.width() - pad * 2f) / labels.length;
        float lf = Ui.clamp(lift.value, 0f, 1f);
        float lw = seg + lf * Ui.dpf(8);
        float lh = pill.height() - pad * 2f + lf * Ui.dpf(4);
        float lx = Ui.clamp(lensX.value, pill.left + pad + lw / 2f, pill.right - pad - lw / 2f);
        lens.set(lx - lw / 2f, pill.centerY() - lh / 2f, lx + lw / 2f, pill.centerY() + lh / 2f);

        // Active indicator capsule (Google gradient in Android style, tinted fill or refractive lens otherwise)
        if (Ui.eStyle) {
            // M3 navigation indicator: a 64x32 secondary-container pill behind the active icon
            float icy = pill.centerY() - Ui.dpf(7.5f);
            float iw = Ui.dpf(56) + lf * Ui.dpf(6), ih = Ui.dpf(32);
            lens.set(lx - iw / 2f, icy - ih / 2f, lx + iw / 2f, icy + ih / 2f);
            fill.setShader(null);
            fill.setColor(Ui.alpha(M3.secondaryContainer, tabAlpha));
            c.drawRoundRect(lens, lens.height() / 2f, lens.height() / 2f, fill);
        } else if (Ui.gStyle || lf < 0.08f) {
            fill.setColor(Ui.alpha(Ui.dark ? 0x26FFFFFF : 0x16000000, tabAlpha));
            c.drawRoundRect(lens, lens.height() / 2f, lens.height() / 2f, fill);
        }
        if (!Ui.gStyle && !Ui.eStyle && lf > 0.04f) {
            lensGlass.tint = Ui.dark ? 0x0FFFFFFF : 0x0AFFFFFF;
            lensGlass.strokeColor = Ui.dark ? 0x40FFFFFF : 0x1A000000;
            lensGlass.mag = 1f + 0.14f * lf;
            lensGlass.magX = lens.centerX();
            lensGlass.magY = lens.centerY();
            lensGlass.alpha = lf * tabAlpha;
            lensGlass.shapes(lens, lens.height() / 2f, null, 0, null, 0);
            lensGlass.draw(c, this, backdrop);
        }

        // Draw tabs (dual-pass: inactive outside lens, accent/contrast color inside lens)
        drawTabs(c, Ui.alpha(Ui.text2(), tabAlpha));
        c.save();
        lensPath.reset();
        lensPath.addRoundRect(lens, lens.height() / 2f, lens.height() / 2f, android.graphics.Path.Direction.CW);
        c.clipPath(lensPath);
        drawTabs(c, Ui.alpha(Ui.eStyle ? M3.onSecondaryContainer : Ui.ACCENT, tabAlpha));
        c.restore();

        if (Ui.eStyle) {
            int sc = Ui.alpha(M3.onSurfaceVariant, tabAlpha);
            Icons.draw(c, Icons.SEARCH, circle.centerX(), circle.centerY() - Ui.dpf(7.5f), Ui.dpf(21), sc);
            labelPaint.setColor(sc);
            c.drawText(getContext().getString(R.string.tab_search), circle.centerX(), circle.centerY() + Ui.dpf(17.5f), labelPaint);
        } else {
            // Detached search icon
            Icons.draw(c, Icons.SEARCH, circle.centerX(), circle.centerY(), Ui.dpf(22), Ui.alpha(Ui.text(), tabAlpha));
        }
    }

    private void drawTabs(Canvas c, int color) {
        float pad = Ui.dpf(5);
        float seg = (pill.width() - pad * 2f) / labels.length;
        labelPaint.setColor(color);
        for (int i = 0; i < labels.length; i++) {
            float cx = pill.left + pad + seg * (i + 0.5f);
            float iy = pill.centerY() - Ui.dpf(7.5f);
            Icons.draw(c, TAB_ICONS[i], cx, iy, Ui.dpf(21), color);
            c.drawText(labels[i], cx, pill.centerY() + Ui.dpf(17.5f), labelPaint);

            // Red update badge dot on Updates tab (index 1)
            if (i == 1 && updateBadgeCount > 0) {
                fill.setColor(0xFFFF3B30);
                float bx = cx + Ui.dpf(12), by = iy - Ui.dpf(7);
                c.drawCircle(bx, by, Ui.dpf(7.5f), fill);
                badgePaint.setColor(0xFFFFFFFF);
                c.drawText(String.valueOf(Math.min(9, updateBadgeCount)), bx, by + Ui.dpf(3.3f), badgePaint);
            }
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        if (search > 0.45f) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP && x >= pill.right - Ui.dpf(48) && y >= pill.top && y <= pill.bottom) {
                setSearchMode(false);
                if (listener != null) listener.onExitSearch();
                return true;
            }
            return y >= pill.top - Ui.dpf(6) && y <= pill.bottom + Ui.dpf(6);
        }

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (pill.contains(x, y)) {
                    touch = 1;
                    downX = x;
                    dragging = false;
                    lift.to(1f);
                    return true;
                }
                if (circle.contains(x, y)) {
                    touch = 2;
                    searchPress.to(1f);
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                if (touch == 1) {
                    if (!Ui.eStyle && Math.abs(x - downX) > Ui.dpf(6)) dragging = true;
                    if (dragging) lensX.snap(Ui.clamp(x, pill.left + Ui.dpf(28), pill.right - Ui.dpf(28)));
                    return true;
                }
                return touch != 0;
            case MotionEvent.ACTION_UP:
                if (touch == 1) {
                    lift.to(0f);
                    float pad = Ui.dpf(5);
                    float seg = Math.max(1f, (pill.width() - pad * 2f) / labels.length);
                    float targetX = dragging ? lensX.value : x;
                    int idx = Math.max(0, Math.min(labels.length - 1, (int) ((targetX - pill.left - pad) / seg)));
                    if (Ui.eStyle) {
                        layoutItems();
                        idx = labels.length - 1;
                        for (int i = 0; i < labels.length; i++) if (x < items[i].right + Ui.dpf(2)) { idx = i; break; }
                    }
                    select(idx, true);
                    if (listener != null) listener.onTab(idx);
                    touch = 0;
                    return true;
                }
                if (touch == 2) {
                    searchPress.to(0f);
                    touch = 0;
                    if (circle.contains(x, y)) {
                        setSearchMode(true);
                        if (listener != null) listener.onSearch();
                    }
                    return true;
                }
                return false;
            case MotionEvent.ACTION_CANCEL:
                lift.to(0f);
                searchPress.to(0f);
                if (touch == 1) select(selected, true);
                touch = 0;
                return true;
        }
        return false;
    }
}
