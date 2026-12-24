package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import cn.midi.renzi.core.Obj;

import java.util.ArrayList;
import java.util.List;

/** 家长区的图表和表格。 */
final class Charts {
    private Charts() { }
    static final int OK = 0xFF338CED, NO = 0xFFE76624, MUTED = 0xFFAAB3E0;
    static final int[] RAMP = {0xFF1757AC, 0xFF2370CD, 0xFF338CED, 0xFF6AABF1, 0xFFB6D5F8};   // 星尘 → 星球（同一色相，由暗到亮）
    static final String[] STAGES = {"星尘（还没点亮）", "小星星", "亮星星", "大星星", "星球"};
    static int stageIdx(int l) { return l <= 0 ? 0 : l <= 2 ? 1 : l <= 4 ? 2 : l == 5 ? 3 : 4; }
    static String hex(int c) { return String.format("#%06X", c & 0xFFFFFF); }
    static int niceMax(int v) { return v <= 5 ? 5 : v <= 10 ? 10 : v <= 20 ? 20 : v <= 50 ? (v + 9) / 10 * 10 : (v + 49) / 50 * 50; }

    /** 点哪一格，就在那一格上面弹一条说明 */
    abstract static class Tip extends View {
        final Paint p = new Paint(1); int sel = -1; Tip() { super(ctx); setClickable(true); }
        abstract int at(float x, float y); abstract String tip(int i); abstract float[] top(int i);
        @Override public boolean onTouchEvent(MotionEvent e) { if (e.getActionMasked() == MotionEvent.ACTION_UP) { int i = at(e.getX(), e.getY()); sel = i == sel ? -1 : i; if (sel >= 0) announceForAccessibility(tip(sel)); invalidate(); } return true; }
        void drawTip(Canvas c) {
            if (sel < 0) return; String t = tip(sel); p.setTextSize(px(13)); p.setTypeface(face(4)); p.setTextAlign(Paint.Align.LEFT); String a = t, b = ""; float max = getWidth() - px(24); if (p.measureText(t) > max) { int k = t.length() / 2; for (int d = 0; d < t.length() / 2; d++) if (t.charAt(k + d) == '，') { k += d + 1; break; } else if (t.charAt(k - d) == '，') { k -= d - 1; break; } a = t.substring(0, k); b = t.substring(k); }
            float w = Math.max(p.measureText(a), p.measureText(b)) + px(20), h = px(b.isEmpty() ? 32 : 50); float[] q = top(sel); float x = Math.max(0, Math.min(getWidth() - w, q[0] - w / 2)), y = q[1] - h - px(6); p.setStyle(Paint.Style.FILL); p.setColor(0xFFF3F5FF); c.drawRoundRect(x, y, x + w, y + h, px(10), px(10), p); p.setColor(0xFF14183A); c.drawText(a, x + px(10), y + px(21), p); if (!b.isEmpty()) c.drawText(b, x + px(10), y + px(39), p);
        }
    }
    /** 近 14 天答题：答对在下、答错在上 */
    static final class Days extends Tip {
        private final int[] ok, no; private final String[] tips, days; private final int mx;
        Days(int[] ok, int[] no, String[] tips, String[] days) { this.ok = ok; this.no = no; this.tips = tips; this.days = days; int m = 1; for (int i = 0; i < ok.length; i++) m = Math.max(m, ok[i] + no[i]); mx = niceMax(m); St.apply(this, "h212 w*"); }
        private float l() { return px(36); } private float h() { return px(186); } private float cw() { return (getWidth() - l()) / ok.length; } private float y(float v) { return h() - v / mx * (h() - px(10)); }
        int at(float x, float y) { int i = (int) ((x - l()) / cw()); return x < l() || i >= ok.length ? -1 : i; } String tip(int i) { return tips[i]; } float[] top(int i) { return new float[]{l() + cw() * (i + .5f), Math.max(px(40), y(ok[i] + no[i]))}; }
        @Override protected void onDraw(Canvas c) {
            p.setStyle(Paint.Style.FILL); p.setTypeface(face(4)); p.setTextSize(px(12)); p.setTextAlign(Paint.Align.RIGHT);
            for (int k = 0; k < 3; k++) { float v = mx * k / 2f, y = y(v); p.setColor(k == 0 ? 0xFF3A4380 : 0xFF262E66); c.drawRect(l(), y - px(1) / 2f, getWidth(), y + px(1) / 2f, p); p.setColor(MUTED); c.drawText(v == Math.round(v) ? "" + Math.round(v) : "" + v, l() - px(6), y + px(4), p); }
            float bw = Math.min(px(24), cw() * .7f); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(px(11));
            for (int i = 0; i < ok.length; i++) {
                float x = l() + cw() * (i + .5f), a = y(ok[i]), b = y(ok[i] + no[i]); int hi = i == sel ? 0x33FFFFFF : 0; if (ok[i] > 0) bar(c, x, bw, a, h(), OK, no[i] == 0, hi); if (no[i] > 0) bar(c, x, bw, b, a - (ok[i] > 0 ? px(2) : 0), NO, true, hi);
                if (i % 3 == 1 || i == ok.length - 1) { p.setColor(MUTED); c.drawText(days[i], x, h() + px(18), p); }
            } drawTip(c);
        }
        private void bar(Canvas c, float x, float w, float t, float b, int col, boolean round, int hi) { if (b <= t) return; Path q = new Path(); float r = round ? Math.min(px(4), b - t) : 0; q.addRoundRect(new RectF(x - w / 2, t, x + w / 2, b), new float[]{r, r, r, r, 0, 0, 0, 0}, Path.Direction.CW); p.setColor(col); c.drawPath(q, p); if (hi != 0) { p.setColor(hi); c.drawPath(q, p); } }
    }
    /** 学习日历：12 周，每格一天 */
    static final class Heat extends Tip {
        private final int[] n; private final String[] tips; Heat(int[] n, String[] tips) { this.n = n; this.tips = tips; St.apply(this, "h160 w*"); }
        private float s() { return Math.min(px(19), (getWidth() + px(3)) / 12f); } private float t() { return px(24); }
        int at(float x, float y) { int a = (int) (x / s()), b = (int) ((y - t()) / s()), i = a * 7 + b; return y < t() || a > 11 || b > 6 || i >= n.length || n[i] < 0 ? -1 : i; } String tip(int i) { return tips[i]; } float[] top(int i) { return new float[]{(i / 7 + .5f) * s(), Math.max(px(38), t() + i % 7 * s())}; }
        static int col(int a) { return a >= 40 ? 0xFF6AABF1 : a >= 20 ? 0xFF338CED : a >= 10 ? 0xFF2370CD : a > 0 ? 0xFF1757AC : 0xFF232A5C; }
        @Override protected void onDraw(Canvas c) { p.setStyle(Paint.Style.FILL); float s = s(), g = px(3); for (int i = 0; i < n.length; i++) { if (n[i] < 0) continue; float x = i / 7 * s, y = t() + i % 7 * s; p.setColor(i == sel ? 0xFFFFD54A : col(n[i])); c.drawRoundRect(x, y, x + s - g, y + s - g, px(3), px(3), p); } drawTip(c); }
    }
    /** 识字量曲线：最近 6 次 */
    static final class Level extends View {
        private final List<Obj> h; private final Paint p = new Paint(1); private final int mx;
        Level(List<Obj> h) { super(ctx); this.h = h; int m = 50; StringBuilder b = new StringBuilder("识字量曲线："); for (Obj o : h) { m = Math.max(m, o.i("n")); b.append(o.str("d")).append(" 约 ").append(o.i("n")).append(" 字，"); } mx = niceMax(m); say(this, b.toString()); St.apply(this, "h180 w* mxw680"); }
        @Override protected void onDraw(Canvas c) {
            float l = px(46), t = px(26), b = getHeight() - px(30), w = getWidth(); int n = h.size(); float[] x = new float[n], y = new float[n]; p.setTypeface(face(4)); p.setTextSize(px(12)); p.setTextAlign(Paint.Align.RIGHT);
            for (int k = 0; k < 3; k++) { float q = b - (b - t) * k / 2; p.setColor(0x4D6E7CDC); p.setStrokeWidth(px(1)); c.drawLine(l, q, w, q, p); p.setColor(0xFF9AA3E0); c.drawText("" + Math.round(mx * k / 2f), l - px(6), q + px(4), p); }
            for (int i = 0; i < n; i++) { x[i] = n == 1 ? l + (w - l) / 2 : l + px(30) + i * (w - l - px(70)) / (n - 1); y[i] = b - h.get(i).i("n") / (float) mx * (b - t); } p.setColor(0xFFFFD23F); p.setStrokeWidth(px(3)); for (int i = 1; i < n; i++) c.drawLine(x[i - 1], y[i - 1], x[i], y[i], p); p.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < n; i++) { p.setColor(0xFF151A4F); c.drawCircle(x[i], y[i], px(7), p); p.setColor(0xFFFFD23F); c.drawCircle(x[i], y[i], px(5), p); c.drawText("" + h.get(i).i("n"), x[i], y[i] - px(11), p); p.setColor(0xFF9AA3E0); c.drawText(Parent.md(h.get(i).str("d")), x[i], getHeight() - px(8), p); }
        }
    }
    /** 一条彩色分段条 */
    static Box stack(int[] n, int[] col) { int t = 0; for (int v : n) t += v; Box b = row("g2 h22"); for (int i = 0; i < n.length; i++) if (n[i] > 0) { View v = gap("h22 r4 bg" + hex(col[i])); St.lp(v).grow = n[i] / (float) t; b.addView(v); } return b; }
    static Box legend(String[] t, int[] c) { Box b = box("wrap g6,14"); for (int i = 0; i < t.length; i++) b.addView(row("g5", gap("w12 h12 r3 bg" + hex(c[i])), text(t[i], "f13 c#AAB3E0"))); return b; }
    /** 名字 · 进度条 · 几 / 几 */
    static Box bar(String name, int k, int all) { float f = k / (float) Math.max(1, all); return row("g10 mt6", text(name, "f15 w" + (phone ? 84 : 98)), St.apply(new Wish.Pct(f, 0x12FFFFFF, k > 0 ? OK : 0), "h14 f1"), text(k + " / " + all, "f15 c#AAB3E0 w84 one")); }

    /** 表格：每列按最宽的一格定宽，放得下就把多出来的给最后一列 */
    static final class Table extends ViewGroup {
        private final int cols; private int[] cw, rh; private final Paint p = new Paint();
        Table(int cols) { super(ctx); this.cols = cols; setWillNotDraw(false); }
        Table head(String... h) { for (String s : h) addView(text(s, "f13 fw7 c#AAB3E0 one")); return this; }
        Table add(Object... o) { for (Object x : o) addView(x instanceof View ? (View) x : text(String.valueOf(x), "f15 lh1.4")); return this; }
        @Override protected void onMeasure(int ws, int hs) {
            int n = getChildCount(), px = px(8), py = px(7), max = MeasureSpec.getMode(ws) == MeasureSpec.UNSPECIFIED ? 0 : MeasureSpec.getSize(ws), sum = 0; cw = new int[cols]; rh = new int[(n + cols - 1) / cols];
            for (int i = 0; i < n; i++) { View v = getChildAt(i); Box.Lp l = St.lp(v); v.measure(l.width > 0 ? MeasureSpec.makeMeasureSpec(l.width, MeasureSpec.EXACTLY) : l.maxW < 1 << 28 ? MeasureSpec.makeMeasureSpec(l.maxW, MeasureSpec.AT_MOST) : 0, l.height > 0 ? MeasureSpec.makeMeasureSpec(l.height, MeasureSpec.EXACTLY) : 0); cw[i % cols] = Math.max(cw[i % cols], v.getMeasuredWidth() + px * 2); } for (int w : cw) sum += w; if (sum < max) { cw[cols - 1] += max - sum; sum = max; }
            int h = 0; for (int i = 0; i < n; i++) rh[i / cols] = Math.max(rh[i / cols], getChildAt(i).getMeasuredHeight() + py * 2); for (int r : rh) h += r; setMeasuredDimension(sum, h);
        }
        @Override protected void onLayout(boolean c, int l, int t, int r, int b) { int y = 0; for (int i = 0; i < getChildCount(); y += rh[i / cols], i += cols) { int x = 0; for (int j = 0; j < cols && i + j < getChildCount(); j++) { View v = getChildAt(i + j); int q = y + (rh[i / cols] - v.getMeasuredHeight()) / 2; v.layout(x + px(8), q, x + px(8) + v.getMeasuredWidth(), q + v.getMeasuredHeight()); x += cw[j]; } } }
        @Override protected void onDraw(Canvas c) { p.setColor(0xFF313A78); int y = 0; for (int r : rh) { y += r; c.drawRect(0, y - Math.max(1, px(1)), getWidth(), y, p); } }
        View wrap() { android.widget.HorizontalScrollView s = new android.widget.HorizontalScrollView(ctx); s.setFillViewport(true); s.setHorizontalScrollBarEnabled(false); s.addView(this, new ViewGroup.LayoutParams(-2, -2)); return St.apply(s, "w*"); }
    }
}
