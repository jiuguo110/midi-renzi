package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.D;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** 画面前面的特效：激光、爆炸、飞向计分板的星星、彩带。没有特效时不刷新，不费电；也不挡手指。 */
public class Fx extends View {
    static final int[] BURST = {0xFFFFD54A, 0xFFFF8A4C, 0xFF45E3B5, 0xFF5AD8FF, 0xFFFF5F8F, -1};
    static final class P { float x, y, vx, vy, s0, life = 1, decay, spin, rot, drag = .94f, g; int tint; Bitmap b; boolean norm; int kind; float x1, y1, cx, cy, t, sx, sy; Runnable cb; }
    private final List<P> ps = new ArrayList<>(); private long last; private final Paint add = new Paint(Paint.FILTER_BITMAP_FLAG), p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG); private final RectF r = new RectF(); private final Space space;
    public Fx(Context c, Space s) { super(c); space = s; add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD)); Space.textures(); }
    private static double rnd() { return Math.random(); }
    private P put(float x, float y, double vx, double vy, int tint, double s, double decay) { P q = new P(); q.x = x; q.y = y; q.vx = (float) vx; q.vy = (float) vy; q.tint = tint; q.s0 = (float) s; q.decay = (float) decay; q.spin = (float) (rnd() - .5) * .3f; q.b = Space.spark; ps.add(q); wake(); return q; }
    private void wake() { if (ps.size() == 1) last = 0; postInvalidateOnAnimation(); }
    /** 控件的中心，dp */
    float[] mid(View v) { int[] a = Ui.at(v), b = Ui.at(this); return new float[]{(a[0] - b[0] + v.getWidth() / 2f) / D, (a[1] - b[1] + v.getHeight() / 2f) / D}; }
    void boom(float x, float y, boolean big) {
        int n = Ui.calm() ? 10 : big ? 46 : 30; for (int i = 0; i < n; i++) { double a = rnd() * 6.28, v = (big ? 4 : 3) + rnd() * 6; put(x, y, Math.cos(a) * v, Math.sin(a) * v, BURST[i % 6], .35 + rnd() * .5, .018 + rnd() * .02); }
        for (int i = 0; i < 10; i++) { double a = rnd() * 6.28, v = 1 + rnd() * 3; P q = put(x, y, Math.cos(a) * v, Math.sin(a) * v, 0xFF9AA0C8, .5 + rnd() * .4, .02); q.b = Space.dot; q.norm = true; }
        put(x, y, 0, 0, -1, 1, .045).kind = 1;
    }
    void boom(View v, boolean big) { if (v == null) return; float[] m = mid(v); boom(m[0], m[1], big); }
    void laser(float x, float y, final Runnable cb) { float[] n = space.nose(); space.aim(x, y); P q = put(n[0], n[1], 0, 0, -1, 1, .09); q.kind = 2; q.x1 = x; q.y1 = y; if (cb != null) postDelayed(cb, 110); }
    /** 几颗星星飞到计分板，最后一颗到了再 cb */
    void starsTo(View from, View to, int n, Runnable cb) {
        if (from == null || to == null || n <= 0) { if (cb != null) cb.run(); return; } float[] a = mid(from), t = mid(to);
        for (int i = 0; i < n; i++) { P q = put(a[0], a[1], 0, 0, 0xFFFFD54A, .55, 0); q.kind = 3; q.sx = a[0] + (float) (rnd() - .5) * 40; q.sy = a[1] + (float) (rnd() - .5) * 40; q.cx = (a[0] + t[0]) / 2 + (float) (rnd() - .5) * 200; q.cy = Math.min(a[1], t[1]) - 80 - (float) rnd() * 100; q.x1 = t[0]; q.y1 = t[1]; q.t = -i * .12f; if (i == n - 1) q.cb = cb; }
    }
    void confetti() { if (Ui.calm()) return; float w = getWidth() / D, h = getHeight() / D; for (int i = 0; i < 90; i++) { P q = put((float) rnd() * w, -20 - (float) rnd() * h * .5f, (rnd() - .5) * 2, 2 + rnd() * 3, BURST[i % 6], .35 + rnd() * .35, .004); q.g = .04f; q.drag = .995f; q.norm = true; } }
    void clear() { for (P q : ps) if (q.cb != null) q.cb = null; ps.clear(); invalidate(); }
    @Override protected void onDraw(Canvas c) {
        if (ps.isEmpty()) return; long now = android.os.SystemClock.uptimeMillis(); float d = last == 0 ? 1 : Math.min((now - last) / 16.67f, 3); last = now; float h = getHeight() / D; List<Runnable> done = null; c.save(); c.scale(D, D);
        for (int i = ps.size() - 1; i >= 0; i--) {
            P q = ps.get(i); float s, a;
            if (q.kind == 3) {
                q.t += .028f * d; if (q.t < 0) continue; float t = Math.min(1, q.t), u = 1 - t; q.x = u * u * q.sx + 2 * u * t * q.cx + t * t * q.x1; q.y = u * u * q.sy + 2 * u * t * q.cy + t * t * q.y1; q.rot += .2f * d; s = .55f - .25f * t; a = 1;
                if (t >= 1) { ps.remove(i); Sfx.play("star"); if (q.cb != null) { if (done == null) done = new ArrayList<>(); done.add(q.cb); } }
            } else {
                q.life -= q.decay * d; if (q.life <= 0) { ps.remove(i); continue; }
                if (q.kind == 1) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4 * q.life + 1); p.setColor(-1); p.setAlpha((int) (q.life * 204)); c.drawCircle(q.x, q.y, (1 - q.life) * 110, p); continue; }
                if (q.kind == 2) { p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); line(c, q, 14, 0x5AD8FF, .35f); line(c, q, 6, 0x9FF0FF, .9f); line(c, q, 2, 0xFFFFFF, 1); continue; }
                q.vx *= Math.pow(q.drag, d); q.vy = q.vy * (float) Math.pow(q.drag, d) + q.g * d; q.x += q.vx * d; q.y += q.vy * d; q.rot += q.spin * d; if (q.y > h + 40) { ps.remove(i); continue; } a = Math.min(1, q.life * 1.4f); s = q.s0 * (.35f + .65f * q.life);
            }
            Paint k = q.norm ? p : add; if (q.norm) p.setStyle(Paint.Style.FILL); float hw = (q.b == Space.dot ? 16 : 24) * s; c.save(); c.translate(q.x, q.y); c.rotate((float) Math.toDegrees(q.rot)); Space.sprite(c, k, r, q.b, 0, 0, hw, hw, q.tint, a); c.restore();
        }
        p.setColorFilter(null); c.restore(); if (!ps.isEmpty()) postInvalidateOnAnimation(); if (done != null) for (Runnable x : done) post(x);
    }
    private void line(Canvas c, P q, float w, int col, float a) { p.setColorFilter(null); p.setStrokeWidth(w); p.setColor(col | 0xFF000000); p.setAlpha((int) (255 * a * q.life)); c.drawLine(q.x, q.y, q.x1, q.y1, p); }
}
