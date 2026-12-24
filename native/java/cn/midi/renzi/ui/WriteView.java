package cn.midi.renzi.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.view.MotionEvent;
import android.view.View;

import cn.midi.renzi.core.Ink;
import cn.midi.renzi.core.Lib;

import java.util.ArrayList;
import java.util.List;

/** 田字格里的一个字：按笔顺演示、描红、一笔一笔写并判断。代替网页版的 Hanzi Writer，判断规则在 core/Ink.java。
 *  画的时候用格子里的像素坐标，判断和记录用 1024 方格坐标（y 轴向上，基线 900）。 */
public class WriteView extends View {
    public interface On { /** onStroke 这一笔错了几次，total 一共错几次 */ void mistake(int onStroke, int total); void correct(List<float[]> pts); void complete(int total); }
    static final int INK = 0xFF151A4F, SOFT = 0xFFDDD5C2, HI = 0xFFFFB000;
    private final Lib.Glyph g; private final int n; private final Path[] shape, line; private final float[] len; private final Matrix toPx = new Matrix(); private float k, pad; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG), med = new Paint(Paint.ANTI_ALIAS_FLAG); private final PathMeasure pm = new PathMeasure(); private final Path seg = new Path();
    boolean outline, shown; private float outA; private int done; private float[] doneA;
    /* 演示 */ private int anim = -1; private float animP; private long animT; private Runnable animEnd;
    /* 写 */ private On on; private double leni = 1; private int hintAfter = 3, miss, total, at; private List<float[]> cur; private Path curP; private final List<Object[]> fading = new ArrayList<>(); private int hint = -1; private long hintT, flashT;

    public WriteView(Context c, String ch) {
        super(c); g = Lib.glyph(ch); n = g.strokes.length; shape = new Path[n]; line = new Path[n]; len = new float[n]; doneA = new float[n];
        for (int i = 0; i < n; i++) { shape[i] = Svg.path(g.strokes[i]); float[] m = g.medians[i]; Path q = new Path(); float dx = m[0] - m[2], dy = m[1] - m[3], l = (float) Math.max(1, Math.hypot(dx, dy)); q.moveTo(m[0] + dx / l * 100, m[1] + dy / l * 100); for (int j = 2; j + 1 < m.length; j += 2) q.lineTo(m[j], m[j + 1]); line[i] = q; for (int j = 2; j + 1 < m.length; j += 2) len[i] += Math.hypot(m[j] - m[j - 2], m[j + 1] - m[j - 1]); }
        ink.setStyle(Paint.Style.STROKE); ink.setStrokeCap(Paint.Cap.ROUND); ink.setStrokeJoin(Paint.Join.ROUND); ink.setColor(INK); med.setStyle(Paint.Style.STROKE); med.setStrokeCap(Paint.Cap.ROUND); med.setStrokeJoin(Paint.Join.ROUND); med.setStrokeWidth(200);
    }
    @Override protected void onSizeChanged(int w, int h, int a, int b) { pad = Math.round(w * .07f); k = (w - 2 * pad) / 1024f; toPx.setValues(new float[]{k, 0, pad, 0, -k, pad + 900 * k, 0, 0, 1}); ink.setStrokeWidth(Math.max(Ui.px(10), w * .05f)); }

    /* ---------- 给画面用的 ---------- */
    WriteView outline(boolean v) { outline = v; invalidate(); return this; }
    /** 直接显示整个字 */
    WriteView full() { shown = true; on = null; invalidate(); return this; }
    void hide() { shown = false; done = 0; java.util.Arrays.fill(doneA, 0); invalidate(); }
    /** 按笔顺演示一遍 */
    void play(Runnable end) { on = null; hide(); anim = 0; animP = 0; animT = 0; animEnd = end; invalidate(); }
    boolean playing() { return anim >= 0; }
    /** 开始让孩子写 */
    void quiz(double leniency, int hintAfterMisses, On o) { anim = -1; hide(); on = o; leni = leniency; hintAfter = hintAfterMisses; at = 0; miss = 0; total = 0; cur = null; hint = -1; }
    int left() { return n - at; } boolean ready() { return on != null && at < n; } int next() { return at; } Lib.Glyph glyph() { return g; }
    /** 1024 方格坐标 → 这个控件里的像素 */
    float[] toView(float x, float y) { return new float[]{pad + x * k, pad + (900 - y) * k}; }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (on == null || at >= n) return cur != null || on != null; int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) { getParent().requestDisallowInterceptTouchEvent(true); cur = new ArrayList<>(); curP = new Path(); curP.moveTo(e.getX(), e.getY()); add(e.getX(), e.getY()); }
        else if (a == MotionEvent.ACTION_MOVE && cur != null) { for (int i = 0; i < e.getHistorySize(); i++) to(e.getHistoricalX(i), e.getHistoricalY(i)); to(e.getX(), e.getY()); }
        else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && cur != null) { if (a == MotionEvent.ACTION_UP) to(e.getX(), e.getY()); end(); }
        invalidate(); return true;
    }
    private void add(float x, float y) { cur.add(new float[]{(x - pad) / k, 900 - (y - pad) / k}); }
    private void to(float x, float y) { curP.lineTo(x, y); add(x, y); }
    private void end() {
        List<float[]> s = cur; cur = null; fading.add(new Object[]{curP, android.os.SystemClock.uptimeMillis()}); curP = null; int m = 1; for (int i = 1; i < s.size(); i++) if (s.get(i)[0] != s.get(0)[0] || s.get(i)[1] != s.get(0)[1]) m++; if (m < 2) return;   // 只是点了一下，不算
        Ink.R r = Ink.stroke(s, g.medians, at, leni, outline); On o = on;
        if (r.ok) { o.correct(s); at++; done = at; miss = 0; hint = -1; if (at == n) { on = null; flashT = android.os.SystemClock.uptimeMillis() + 250; o.complete(total); } }
        else { miss++; total++; if (miss >= hintAfter) { hint = at; hintT = android.os.SystemClock.uptimeMillis(); } o.mistake(miss, total); }
    }

    /* ---------- 画 ---------- */
    private void stroke(Canvas c, int i, int col, float a) { if (a <= 0) return; p.setColor(Ui.alpha(col, a)); c.drawPath(shape[i], p); }
    /** 沿着中线露出一笔的前面一部分 */
    private void part(Canvas c, int i, int col, float f, float a) { c.save(); c.clipPath(shape[i]); pm.setPath(line[i], false); seg.rewind(); pm.getSegment(0, pm.getLength() * f, seg, true); med.setColor(Ui.alpha(col, a)); c.drawPath(seg, med); c.restore(); }
    @Override protected void onDraw(Canvas c) {
        long now = android.os.SystemClock.uptimeMillis(); boolean more = false; float want = outline ? 1 : 0; if (outA != want) { outA += Math.signum(want - outA) * .12f; outA = Math.max(0, Math.min(1, outA)); more = true; }
        c.save(); c.concat(toPx);
        if (outA > 0) for (int i = 0; i < n; i++) stroke(c, i, SOFT, outA);
        if (shown) for (int i = 0; i < n; i++) stroke(c, i, INK, 1);
        else for (int i = 0; i < done; i++) { if (doneA[i] < 1) { doneA[i] = Math.min(1, doneA[i] + .15f); more = true; } stroke(c, i, INK, doneA[i]); }
        if (anim >= 0) {
            if (animT == 0) animT = now; float dur = Math.max(120, (len[anim] + 600) / 3.3f), t = now - animT; part(c, anim, INK, Math.max(0, Math.min(1, t / dur)), 1);
            if (t >= dur + 150) { doneA[anim] = 1; done = ++anim; animT = now; if (anim >= n) { anim = -1; final Runnable e = animEnd; animEnd = null; if (e != null) postDelayed(e, 120); } } more = true;
        }
        if (hint >= 0) { float t = (now - hintT) / Math.max(120, (len[hint] + 600) / 6f); if (t < 1) part(c, hint, HI, t, 1); else if (t < 2) stroke(c, hint, HI, 2 - t); else hint = -1; more = true; }
        if (flashT > 0) { float t = (now - flashT) / 400f; if (t > 0) for (int i = 0; i < n; i++) stroke(c, i, HI, t < 1 ? t : Math.max(0, 2 - t)); if (t < 2) more = true; else flashT = 0; }
        c.restore();
        for (int i = fading.size() - 1; i >= 0; i--) { float t = (now - (Long) fading.get(i)[1]) / 300f; if (t >= 1) { fading.remove(i); continue; } ink.setAlpha((int) (255 * (1 - t))); c.drawPath((Path) fading.get(i)[0], ink); more = true; }
        if (curP != null) { ink.setAlpha(255); c.drawPath(curP, ink); }
        if (more) postInvalidateOnAnimation();
    }
    /** 自动测试用：照着第 i 笔的中线，给出屏幕上该怎么划（像素） */
    float[][] demo(int i) { float[] m = g.medians[i]; float[][] o = new float[m.length / 2][]; for (int j = 0; j < o.length; j++) o[j] = toView(m[j * 2], m[j * 2 + 1]); return o; }
}
