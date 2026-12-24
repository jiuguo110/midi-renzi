package cn.midi.renzi.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/** 排版用的盒子：横排、竖排、自动换行、等宽格子、叠放。规则照着网页的 flex 来，这样尺寸能和网页版对上。 */
public class Box extends ViewGroup {
    static final int ROW = 0, COL = 1, WRAP = 2, GRID = 3, OVER = 4;
    int dir = COL, gap, rgap = -1, cols = 1; char ai = 'x', jc = 's';
    public static class Lp extends MarginLayoutParams { float pct, grow, ratio, ax = -1, ay = -1; int minW, minH, maxW = 1 << 28, maxH = 1 << 28; char self; boolean shrink = true; Lp() { super(-2, -2); } Lp(ViewGroup.LayoutParams p) { super(p); } }
    public Box(Context c) { super(c); setClipChildren(false); setClipToPadding(false); }
    @Override protected LayoutParams generateDefaultLayoutParams() { return new Lp(); }
    @Override protected LayoutParams generateLayoutParams(LayoutParams p) { return new Lp(p); }
    @Override protected boolean checkLayoutParams(LayoutParams p) { return p instanceof Lp; }
    @Override public boolean shouldDelayChildPressedState() { return false; }

    static int ex(int v) { return MeasureSpec.makeMeasureSpec(Math.max(0, v), MeasureSpec.EXACTLY); }
    static int most(int v) { return v >= 1 << 28 ? MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED) : MeasureSpec.makeMeasureSpec(Math.max(0, v), MeasureSpec.AT_MOST); }
    static int mw(View v) { Lp p = (Lp) v.getLayoutParams(); return v.getMeasuredWidth() + p.leftMargin + p.rightMargin; }
    static int mh(View v) { Lp p = (Lp) v.getLayoutParams(); return v.getMeasuredHeight() + p.topMargin + p.bottomMargin; }
    /** fw / fh 大于等于 0 表示这个方向定死（不含外边距） */
    static void meas(View v, int aw, int ah, int fw, int fh) {
        Lp p = (Lp) v.getLayoutParams(); aw = aw >= 1 << 28 ? aw : aw - p.leftMargin - p.rightMargin; ah = ah >= 1 << 28 ? ah : ah - p.topMargin - p.bottomMargin;
        int w = fw >= 0 ? fw : p.width >= 0 ? p.width : p.pct > 0 && aw < 1 << 28 ? (int) (aw * p.pct) : p.width == -1 && aw < 1 << 28 ? aw : -1, h = fh >= 0 ? fh : p.height >= 0 ? p.height : p.height == -1 && ah < 1 << 28 ? ah : -1;
        if (w >= 0) w = Math.max(p.minW, Math.min(w, p.maxW)); if (h >= 0) h = Math.max(p.minH, Math.min(h, p.maxH));
        if (p.ratio > 0) { if (w >= 0 && h < 0) h = (int) (w / p.ratio); else if (h >= 0 && w < 0) w = (int) (h * p.ratio); else if (w < 0) { w = Math.min(aw, p.maxW); h = (int) (w / p.ratio); } }
        v.measure(w >= 0 ? ex(w) : most(Math.min(aw, p.maxW)), h >= 0 ? ex(h) : most(Math.min(ah, p.maxH)));
        int gw = v.getMeasuredWidth(), gh = v.getMeasuredHeight();
        if (gw < p.minW || gh < p.minH) v.measure(gw < p.minW ? ex(p.minW) : w >= 0 ? ex(w) : gh < p.minH ? ex(gw) : most(aw), gh < p.minH ? ex(p.minH) : h >= 0 ? ex(h) : most(ah));
        if (h < 0 && v.getMeasuredHeight() > p.maxH) v.measure(ex(v.getMeasuredWidth()), ex(p.maxH));
    }
    char self(Lp p) { return p.self != 0 ? p.self : ai; }

    @Override protected void onMeasure(int ws, int hs) {
        int pw = getPaddingLeft() + getPaddingRight(), ph = getPaddingTop() + getPaddingBottom(), n = getChildCount(); boolean xw = MeasureSpec.getMode(ws) == MeasureSpec.EXACTLY, xh = MeasureSpec.getMode(hs) == MeasureSpec.EXACTLY;
        int aw = MeasureSpec.getMode(ws) == MeasureSpec.UNSPECIFIED ? 1 << 28 : Math.max(0, MeasureSpec.getSize(ws) - pw), ah = MeasureSpec.getMode(hs) == MeasureSpec.UNSPECIFIED ? 1 << 28 : Math.max(0, MeasureSpec.getSize(hs) - ph);
        int w = 0, h = 0, live = 0; for (int i = 0; i < n; i++) if (getChildAt(i).getVisibility() != GONE) live++;
        if (dir == ROW) {
            int sum = Math.max(0, live - 1) * gap; float grow = 0, can = 0;
            for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0 && aw < 1 << 28) { grow += p.grow; sum += p.leftMargin + p.rightMargin; continue; } meas(v, aw, ah, -1, -1); sum += mw(v); if (p.shrink && p.width < 0) can += v.getMeasuredWidth(); }
            if (sum > aw && can > 0) { float over = sum - aw; for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0 || !p.shrink || p.width >= 0) continue; int b = v.getMeasuredWidth(), t = (int) Math.floor(b - over * b / can); meas(v, aw, ah, Math.max(0, t), -1); } sum = aw; }
            if (grow > 0) { float left = Math.max(0, aw - sum); for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0) meas(v, aw, ah, (int) (left * p.grow / grow), -1); } }
            for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; w += mw(v); h = Math.max(h, mh(v)); } w += Math.max(0, live - 1) * gap;
            int th = xh ? ah : h; for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (self(p) == 'x' && p.height < 0 && p.ratio == 0 && mh(v) != th) meas(v, aw, ah, v.getMeasuredWidth(), th - p.topMargin - p.bottomMargin); }
        } else if (dir == COL) {
            for (int pass = 0; pass < 2; pass++) {   // 宽度没定死时，先量出最宽的，再把要撑满的拉齐
                int tw = xw ? aw : pass == 1 ? w : -1; h = 0; int mxw = 0; float grow = 0; boolean again = false;
                for (int i = 0; i < n; i++) {
                    View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); boolean st = self(p) == 'x' && p.width == -2 && p.pct == 0 && !(p.ratio > 0 && p.height >= 0); again |= st; grow += p.grow;
                    int nat = tw < 0 ? aw : tw; meas(v, nat, 1 << 28, st && tw >= 0 ? tw - p.leftMargin - p.rightMargin : -1, -1); h += mh(v); mxw = Math.max(mxw, mw(v));
                }
                w = Math.max(xw ? 0 : w, mxw); h += Math.max(0, live - 1) * gap; int th = xh ? ah : Math.max(0, getSuggestedMinimumHeight() - ph);
                if (grow > 0 && th > h) { int left = th - h; for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0) { int b = mh(v); meas(v, tw < 0 ? aw : tw, 1 << 28, v.getMeasuredWidth(), v.getMeasuredHeight() + (int) (left * p.grow / grow)); h += mh(v) - b; } } }
                else if (grow > 0 && xh && h > th) { int over = h - th; for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0) { int b = mh(v); meas(v, tw < 0 ? aw : tw, 1 << 28, v.getMeasuredWidth(), Math.max(p.minH, v.getMeasuredHeight() - (int) (over * p.grow / grow))); h += mh(v) - b; } } }
                if (xw || !again) break;
            }
        } else if (dir == WRAP) {
            for (int i = 0; i < n; ) {   // 一行一行来：f1 的先按最小宽度占位，一行排完再把剩下的分给它们
                int j = i, x = 0, lh = 0, k = 0; float grow = 0;
                for (; j < n; j++) { View v = getChildAt(j); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); boolean g = p.grow > 0 && aw < 1 << 28; meas(v, aw, 1 << 28, g && p.minW > 0 ? Math.min(p.minW, aw) : -1, -1); int cw = mw(v); if (k > 0 && x + gap + cw > aw) break; x += (k > 0 ? gap : 0) + cw; k++; if (g) grow += p.grow; }
                if (grow > 0 && aw > x) { int left = aw - x; for (int q = i; q < j; q++) { View v = getChildAt(q); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams(); if (p.grow > 0) meas(v, aw, 1 << 28, v.getMeasuredWidth() + (int) (left * p.grow / grow), -1); } x = aw; }
                for (int q = i; q < j; q++) if (getChildAt(q).getVisibility() != GONE) lh = Math.max(lh, mh(getChildAt(q))); w = Math.max(w, x); h += lh + (j < n ? rgap < 0 ? gap : rgap : 0); i = j;
            }
        } else if (dir == GRID) {
            int cw = aw < 1 << 28 ? (aw - gap * (cols - 1)) / cols : -1; if (cw < 0) { for (int i = 0; i < n; i++) { meas(getChildAt(i), aw, 1 << 28, -1, -1); cw = Math.max(cw, mw(getChildAt(i))); } }
            for (int i = 0, k = 0, lh = 0; i < n; i++) {
                View v = getChildAt(i); Lp p = (Lp) v.getLayoutParams(); boolean st = p.width == -2 && p.pct == 0 && self(p) == 'x'; meas(v, cw, 1 << 28, st ? cw - p.leftMargin - p.rightMargin : -1, -1); lh = Math.max(lh, mh(v)); k++;
                if (k == cols || i == n - 1) { for (int j = i - k + 1; j <= i; j++) { View u = getChildAt(j); Lp q = (Lp) u.getLayoutParams(); if (q.height == -2 && q.ratio == 0 && mh(u) != lh && self(q) == 'x') meas(u, cw, 1 << 28, u.getMeasuredWidth(), lh - q.topMargin - q.bottomMargin); } h += lh + (i == n - 1 ? 0 : rgap < 0 ? gap : rgap); k = 0; lh = 0; }
            }
            w = cw * cols + gap * (cols - 1);
        } else {
            for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; meas(v, aw, ah, -1, -1); Lp p = (Lp) v.getLayoutParams(); if (p.ax < 0) { w = Math.max(w, mw(v)); h = Math.max(h, mh(v)); } }
            int tw = xw ? aw : w, th = xh ? ah : h; for (int i = 0; i < n; i++) { View v = getChildAt(i); Lp p = (Lp) v.getLayoutParams(); if (p.width == -1 || p.height == -1) meas(v, tw, th, p.width == -1 ? tw - p.leftMargin - p.rightMargin : -1, p.height == -1 ? th - p.topMargin - p.bottomMargin : -1); }
        }
        setMeasuredDimension(xw ? MeasureSpec.getSize(ws) : Math.max(w + pw, getSuggestedMinimumWidth()), xh ? MeasureSpec.getSize(hs) : Math.max(h + ph, getSuggestedMinimumHeight()));
    }

    static void put(View v, int x, int y) { Lp p = (Lp) v.getLayoutParams(); x += p.leftMargin; y += p.topMargin; v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight()); }
    static int off(char a, int room) { return a == 'c' ? room / 2 : a == 'e' ? room : 0; }
    @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
        int n = getChildCount(), x0 = getPaddingLeft(), y0 = getPaddingTop(), w = r - l - x0 - getPaddingRight(), h = b - t - y0 - getPaddingBottom(), sum = 0, live = 0;
        if (dir == ROW || dir == COL) {
            boolean row = dir == ROW; for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; live++; sum += row ? mw(v) : mh(v); }
            float g = gap, room = (row ? w : h) - sum - gap * Math.max(0, live - 1), at = 0; if (jc == 'c') at = room / 2; else if (jc == 'e') at = room; else if (jc == 'b' && live > 1 && room > 0) g += room / (live - 1); else if (jc == 'a' && live > 0 && room > 0) { g += room / live; at = room / live / 2; } if (!row && at < 0) at = 0;
            for (int i = 0; i < n; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; char a = self((Lp) v.getLayoutParams()); if (row) { put(v, x0 + (int) at, y0 + off(a, h - mh(v))); at += mw(v) + g; } else { put(v, x0 + off(a, w - mw(v)), y0 + (int) at); at += mh(v) + g; } }
        } else if (dir == WRAP) {
            int y = y0, i = 0;
            while (i < n) { int j = i, x = 0, lh = 0, k = 0; for (; j < n; j++) { View v = getChildAt(j); if (v.getVisibility() == GONE) continue; int cw = mw(v); if (k > 0 && x + gap + cw > w) break; x += (k > 0 ? gap : 0) + cw; k++; lh = Math.max(lh, mh(v)); } int at = x0 + off(jc, w - x), g = jc == 'b' && k > 1 ? gap + (w - x) / (k - 1) : gap; for (; i < j; i++) { View v = getChildAt(i); if (v.getVisibility() == GONE) continue; put(v, at, y + off(self((Lp) v.getLayoutParams()), lh - mh(v))); at += mw(v) + g; } y += lh + (rgap < 0 ? gap : rgap); }
        } else if (dir == GRID) {
            int cw = (w - gap * (cols - 1)) / cols, y = y0; for (int i = 0; i < n; i += cols) { int lh = 0; for (int j = i; j < Math.min(n, i + cols); j++) lh = Math.max(lh, mh(getChildAt(j))); for (int j = i; j < Math.min(n, i + cols); j++) { View v = getChildAt(j); char a = self((Lp) v.getLayoutParams()); put(v, x0 + (j - i) * (cw + gap) + off(a, cw - mw(v)), y + off(a, lh - mh(v))); } y += lh + (rgap < 0 ? gap : rgap); }
        } else for (int i = 0; i < n; i++) {
            View v = getChildAt(i); if (v.getVisibility() == GONE) continue; Lp p = (Lp) v.getLayoutParams();
            if (p.ax >= 0) { v.layout(0, 0, 0, 0); int x = x0 + (int) (w * p.ax) - v.getMeasuredWidth() / 2 + p.leftMargin, y = y0 + (int) (h * p.ay) - v.getMeasuredHeight() / 2 + p.topMargin; v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight()); }
            else put(v, x0 + off(jc, w - mw(v)), y0 + off(p.self != 0 ? p.self : ai, h - mh(v)));
        }
    }
}
