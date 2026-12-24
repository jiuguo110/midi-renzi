package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.D;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import cn.midi.renzi.core.Core;

import java.util.ArrayList;
import java.util.List;

/** 画面后面的星空：慢慢飘的星星、偶尔的流星、火箭、来做客的外星朋友。对应网页版的 world 画布，一秒 30 帧。 */
public class Space extends View {
    static final class Star { float x, y, bs, sp, ba, f, ph; int tint; }
    static final class P { float x, y, vx, vy, life = 1, decay, s0; int tint; boolean streak; }
    static final class Al { Svg s; float cx, cy, ax, ay, fx, fy, ph; }
    private final List<Star> stars = new ArrayList<>(); private final List<P> ps = new ArrayList<>(); private final List<Al> als = new ArrayList<>();
    private Bitmap bg; static Bitmap dot, spark, streak; private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG), add = new Paint(Paint.FILTER_BITMAP_FLAG); private final RectF r = new RectF(); private final Matrix m = new Matrix();
    float W, H, T, warp, warpT, shootIn = 4; String mode = "hide"; float rx, ry, rs = 1, rot, aim, aimT, jump, shake, boost, blink = 3; private long last; private boolean run;
    private Svg hull; private String paintId = "?"; private final Path flame = new Path();

    public Space(Context c) { super(c); add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD)); }
    static double rnd() { return Math.random(); }
    static void textures() {
        if (dot != null) return; int n = 64; Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888); p.setShader(new RadialGradient(32, 32, 32, new int[]{-1, 0xD9FFFFFF, 0x00FFFFFF}, new float[]{0, .3f, 1}, Shader.TileMode.CLAMP)); new Canvas(dot).drawRect(0, 0, n, n, p);
        spark = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(spark); p.setShader(new RadialGradient(48, 48, 48, new int[]{0xE6FFFFFF, 0x40FFFFFF, 0x00FFFFFF}, new float[]{0, .25f, 1}, Shader.TileMode.CLAMP)); c.drawRect(0, 0, 96, 96, p); p.setShader(null); p.setColor(-1); c.scale(2, 2); c.drawPath(Svg.path("M24 2Q27 21 46 24Q27 27 24 46Q21 27 2 24Q21 21 24 2Z"), p);
        streak = Bitmap.createBitmap(8, 96, Bitmap.Config.ARGB_8888); p.setShader(new LinearGradient(0, 0, 0, 96, new int[]{0x00FFFFFF, 0xE6FFFFFF, 0x00FFFFFF}, new float[]{0, .85f, 1}, Shader.TileMode.CLAMP)); new Canvas(streak).drawRect(0, 0, 8, 96, p);
    }
    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        W = w / D; H = h / D; if (w == 0 || h == 0) return; textures();
        // 背景渐变只画一次，画小一点再放大
        int bw = Math.max(1, w / 6), bh = Math.max(1, h / 6); bg = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(bg); Paint q = new Paint(Paint.DITHER_FLAG);
        q.setShader(new LinearGradient(0, 0, 0, bh, 0xFF0D1135, 0xFF060920, Shader.TileMode.CLAMP)); c.drawRect(0, 0, bw, bh, q);
        glow(c, q, bw, bh, .6f, 1f, .7f, .5f, 0x29FF5F8F); glow(c, q, bw, bh, .9f, .3f, .6f, .45f, 0x295AD8FF); glow(c, q, bw, bh, .15f, .1f, .7f, .5f, 0x478C6CFF);
        stars.clear(); int n = Math.max(50, Math.min(Ui.calm() ? 60 : 110, Math.round(W * H / 9000))); int[] tints = {-1, 0xFFCFE3FF, 0xFFFFE9B0, 0xFFFFD0E8};
        for (int i = 0; i < n; i++) { Star s = new Star(); int l = i % 3; s.x = (float) rnd() * W; s.y = (float) rnd() * H; s.bs = new float[]{.16f, .26f, .4f}[l] * (float) (.7 + rnd() * .6); s.sp = new float[]{.12f, .3f, .65f}[l]; s.ba = new float[]{.45f, .7f, .95f}[l]; s.f = (float) (.6 + rnd() * 2); s.ph = (float) (rnd() * 6.28); s.tint = tints[(int) (rnd() * 4)]; stars.add(s); }
        float[] t = target(mode); if (ow == 0) { t = target("hide"); rx = t[0]; ry = t[1]; rs = t[2]; }
    }
    private static void glow(Canvas c, Paint q, int w, int h, float x, float y, float rw, float rh, int col) { RadialGradient g = new RadialGradient(0, 0, 1, new int[]{col, col & 0xFFFFFF}, new float[]{0, .7f}, Shader.TileMode.CLAMP); Matrix m = new Matrix(); m.setScale(w * rw, h * rh); m.postTranslate(w * x, h * y); g.setLocalMatrix(m); q.setShader(g); c.drawRect(0, 0, w, h, q); }

    /* ---------- 火箭 ---------- */
    float[] target(String md) {
        float s = Ui.clamp(.55, Math.min(W, H) / 720, 1.15);
        switch (md) { case "session": case "done": return new float[]{W - 64 * s, H - 86 * s, s * .72f}; case "launch": return new float[]{W / 2, -260, s * 1.1f}; case "center": return new float[]{W / 2, H * .62f, s * 1.2f}; default: return new float[]{W / 2, H + 260, s}; }
    }
    void mode(String md) { mode = md; go(); }
    /** 换画面：home 首页 · session 做题 · done 完成 · 其他 */
    private float aa = 1;
    void scene(String n) { aa = n.equals("map") || n.equals("badges") ? .4f : 1;   // 满屏都是字的页面，外星朋友淡一点，别抢着看
        mode(n.equals("session") ? "session" : n.equals("done") ? "done" : "hide"); aliens(n.equals("home") || n.equals("done") || n.equals("map") || n.equals("badges")); }
    void warp(int ms, final float k) { warpT = k; postDelayed(new Runnable() { public void run() { warpT = 0; } }, ms); }
    void happy() { jump = 1; }
    float[] nose() { double a = rot; return new float[]{rx + (float) Math.sin(a) * 60 * rs, ry - (float) Math.cos(a) * 60 * rs}; }
    void aim(float x, float y) { aim = Ui.clamp(-.8, Math.atan2(x - rx, ry - y), .8); aimT = .5f; }
    static String hullSvg(String id) {
        String[] c; switch (id) { case "paint-mint": c = new String[]{"#3DDC97", "#1FA971"}; break; case "paint-gold": c = new String[]{"#FFD23F", "#D99B00"}; break; case "paint-purple": c = new String[]{"#B28DFF", "#8459E0"}; break; case "paint-pink": c = new String[]{"#FF8FB1", "#E05A88"}; break; case "paint-sky": c = new String[]{"#4CC9F0", "#2196C4"}; break; case "paint-flame": c = new String[]{"#FF7A3D", "#D44D13"}; break; default: c = new String[]{"#FF5F7A", "#E04E66"}; }
        return "<svg viewBox=\"-50 -70 100 150\"><polygon points=\"-20,16 -46,50 -44,68 -16,48\" fill=\"" + c[0] + "\"/><polygon points=\"20,16 46,50 44,68 16,48\" fill=\"" + c[0] + "\"/><ellipse cx=\"0\" cy=\"4\" rx=\"26\" ry=\"58\" fill=\"#F4F6FF\"/><ellipse cx=\"14\" cy=\"8\" rx=\"8\" ry=\"44\" fill=\"#C6CEF2\" opacity=\".8\"/><path d=\"M-21 -30C-19 -46 -8 -58 0 -60C8 -58 19 -46 21 -30Q0 -37 -21 -30Z\" fill=\"" + c[0] + "\"/><rect x=\"-24\" y=\"30\" width=\"48\" height=\"7\" rx=\"3.5\" fill=\"#FFB830\"/><rect x=\"-13\" y=\"58\" width=\"26\" height=\"9\" rx=\"4\" fill=\"#6C75B8\"/><rect x=\"-3.5\" y=\"34\" width=\"7\" height=\"32\" rx=\"3.5\" fill=\"" + c[1] + "\"/><circle cx=\"0\" cy=\"-6\" r=\"15\" fill=\"#6FE3C4\" stroke=\"#9AA6E0\" stroke-width=\"5\"/><ellipse cx=\"-9\" cy=\"0\" rx=\"2.8\" ry=\"1.7\" fill=\"#FF8FB1\" opacity=\".8\"/><ellipse cx=\"9\" cy=\"0\" rx=\"2.8\" ry=\"1.7\" fill=\"#FF8FB1\" opacity=\".8\"/><path d=\"M-3.2 1.5Q0 4.5 3.2 1.5\" fill=\"none\" stroke=\"#1B1F3B\" stroke-width=\"1.8\"/><ellipse cx=\"-6\" cy=\"-14\" rx=\"4.5\" ry=\"2.6\" fill=\"#fff\" opacity=\".55\"/></svg>";
    }

    /* ---------- 外星朋友 ---------- */
    private static final float[][] SPOT = {{.08f, .55f}, {.9f, .35f}, {.12f, .85f}, {.85f, .72f}, {.5f, .12f}, {.3f, .35f}, {.7f, .2f}, {.2f, .15f}, {.62f, .9f}};
    /** 完成页：中间是标题、星星数和奖品，外星朋友都站到两边去，别挡住字 */
    private static final float[][] SIDE = {{.08f, .4f}, {.92f, .36f}, {.08f, .74f}, {.92f, .7f}, {.08f, .22f}, {.92f, .53f}, {.92f, .19f}, {.08f, .57f}, {.94f, .06f}};
    void aliens(boolean on) {
        float[][] at = mode.equals("done") ? SIDE : SPOT;
        als.clear(); if (on && Core.S != null) for (int i = 0, n = Core.visitors(Core.S.i("stars")); i < n; i++) { Al a = new Al(); a.s = Svg.of(Art.s("alien." + i), -1); a.cx = at[i][0]; a.cy = at[i][1]; a.ax = (float) (18 + rnd() * 24); a.ay = (float) (12 + rnd() * 18); a.fx = (float) (.3 + rnd() * .4); a.fy = (float) (.4 + rnd() * .5); a.ph = (float) (rnd() * 6.28); als.add(a); }
    }

    /* ---------- 每一帧 ---------- */
    void go() { if (!run) { run = true; last = 0; postInvalidateOnAnimation(); } }
    void stop() { run = false; }
    private static int fade(int c, float a) { return (int) (255 * Math.max(0, Math.min(1, a))) << 24 | c & 0xFFFFFF; }
    /** 贴一张白色的小图，染上颜色 */
    static void sprite(Canvas c, Paint p, RectF r, Bitmap b, float x, float y, float hw, float hh, int col, float a) { p.setColorFilter(TINT.get(col)); p.setAlpha((int) (255 * Math.max(0, Math.min(1, a)))); r.set(x - hw, y - hh, x + hw, y + hh); c.drawBitmap(b, null, r, p); }
    static final class Tints { private final android.util.SparseArray<PorterDuffColorFilter> m = new android.util.SparseArray<>(); PorterDuffColorFilter get(int c) { if (c == -1) return null; PorterDuffColorFilter f = m.get(c); if (f == null) { f = new PorterDuffColorFilter(c | 0xFF000000, PorterDuff.Mode.SRC_IN); m.put(c, f); } return f; } }
    static final Tints TINT = new Tints();

    @Override protected void onDraw(Canvas c) {
        long now = android.os.SystemClock.uptimeMillis(); float dm = last == 0 ? 33 : Math.min(100, now - last); last = now; step(dm);
        if (bg != null) { r.set(0, 0, getWidth(), getHeight()); p.setAlpha(255); p.setColorFilter(null); c.drawBitmap(bg, null, r, p); }
        c.save(); c.scale(D, D);
        float wf = warp; for (Star s : stars) sprite(c, add, r, dot, s.x, s.y, 16 * s.bs, 16 * s.bs * (1 + wf * 9), s.tint, s.ba * (float) (.62 + .38 * Math.sin(T * s.f + s.ph)));
        float sz = Ui.clamp(46, Math.min(W, H) / 9, 82); int dim = aa < 1 && !als.isEmpty() ? c.saveLayerAlpha(0, 0, getWidth(), getHeight(), (int) (aa * 255)) : -1; for (Al a : als) { float x = a.cx * W + (float) Math.sin(T * a.fx + a.ph) * a.ax, y = a.cy * H + (float) Math.sin(T * a.fy + a.ph * 2) * a.ay; c.save(); c.translate(x, y); c.rotate((float) Math.toDegrees(Math.sin(T * 1.5 + a.ph) * .15)); c.translate(-sz / 2, -sz / 2); a.s.draw(c, sz, sz, null); c.restore(); } if (dim >= 0) c.restoreToCount(dim);
        for (P q : ps) { if (q.streak) { c.save(); c.translate(q.x, q.y); c.rotate((float) Math.toDegrees(.9)); sprite(c, add, r, streak, 0, -67, 2.8f, 67, -1, q.life * .9f); c.restore(); } else { float s = 16 * q.s0 * (.3f + .7f * q.life); sprite(c, add, r, dot, q.x, q.y, s, s, q.tint, q.life); } }
        if (ry < H + 150 && ry > -200) rocket(c);
        c.restore();
        if (run) postInvalidateDelayed(warp > .02f || !mode.equals("hide") ? 16 : 33);   // 星星慢慢飘，30 帧就够；火箭在动的时候 60 帧
    }
    private void rocket(Canvas c) {
        String id = Core.S == null ? "" : Core.S.str("paint"); if (!id.equals(paintId)) { hull = Svg.of(hullSvg(id), -1); paintId = id; }
        c.save(); c.translate(rx, ry); c.scale(rs, rs); c.rotate((float) Math.toDegrees(rot)); p.setColorFilter(null);
        float L = (float) (22 + rnd() * 10) * boost; p.setColor(0xF2FF7A3D); flame.reset(); flame.moveTo(-11, 64); flame.quadTo(-9, 64 + L * .6f, 0, 64 + L); flame.quadTo(9, 64 + L * .6f, 11, 64); flame.close(); c.drawPath(flame, p);
        p.setColor(0xF2FFE07A); flame.reset(); flame.moveTo(-6, 64); flame.quadTo(-4, 64 + L * .4f, 0, 64 + L * .62f); flame.quadTo(4, 64 + L * .4f, 6, 64); flame.close(); c.drawPath(flame, p);
        c.save(); c.translate(-50, -70); hull.draw(c, 100, 150, null); c.restore();
        float e = blink < .12f ? .15f : 1; p.setColor(0xFF1B1F3B); r.set(-7.8f, -6 - 3.8f * e, -2.2f, -6 + 3.8f * e); c.drawOval(r, p); r.set(2.2f, -6 - 3.8f * e, 7.8f, -6 + 3.8f * e); c.drawOval(r, p); if (e == 1) { p.setColor(-1); c.drawCircle(-4, -7.6f, 1.1f, p); c.drawCircle(6, -7.6f, 1.1f, p); }
        p.setColor(-1); c.restore();
    }
    private void step(float dm) {
        float d = Math.min(dm / 16.67f, 6), dt = dm / 1000; T += dt; warp += (warpT - warp) * Math.min(1, .07f * d);
        for (Star s : stars) { s.y += s.sp * (1 + warp * 22) * d; if (s.y > H + 30) { s.y = -30; s.x = (float) rnd() * W; } }
        if ((shootIn -= dt) <= 0) { shootIn = (float) (5 + rnd() * 6); P q = new P(); q.streak = true; q.x = (float) (rnd() * W * .8 + W * .2); q.y = -20; q.vx = -7; q.vy = 6; q.decay = .012f; ps.add(q); }
        float[] t = target(mode); boolean la = mode.equals("launch"); float k = Math.min(1, (la ? .05f : .08f) * d);
        rx += (t[0] - rx) * k; ry += (t[1] + (float) Math.sin(T * 2.2) * 6 - jump * 26 - ry) * Math.min(1, k * 1.5f); rs += (t[2] - rs) * k; jump = Math.max(0, jump - .05f * d); if ((aimT = Math.max(0, aimT - dt)) <= 0) aim *= Math.pow(.9, d);
        rot += (aim + (shake > 0 ? (float) Math.sin(T * 60) * .12f * shake : 0) + (float) Math.sin(T * 1.3) * .03f - rot) * Math.min(1, .25f * d); shake = Math.max(0, shake - .04f * d); boost += ((la ? 2.2f : 1) + warp * 1.5f - boost) * Math.min(1, .1f * d); if ((blink -= dt) < 0) blink = (float) (2.5 + rnd() * 3);
        if (rnd() < .5 * d && ry < H + 100) { P q = new P(); double a = rot + Math.PI / 2 + (rnd() - .5) * .5, v = 2 + rnd() * 2; float ox = (float) ((rnd() - .5) * 14) * rs, oy = 70 * rs; q.x = rx + (float) (ox * Math.cos(rot) - oy * Math.sin(rot)); q.y = ry + (float) (ox * Math.sin(rot) + oy * Math.cos(rot)); q.vx = (float) (Math.cos(a) * v); q.vy = (float) (Math.sin(a) * v); q.decay = .05f; q.s0 = .35f * rs; q.tint = rnd() < .5 ? 0xFFFF9A4D : 0xFFFFD54A; ps.add(q); }
        for (int i = ps.size() - 1; i >= 0; i--) { P q = ps.get(i); q.x += q.vx * d; q.y += q.vy * d; if ((q.life -= q.decay * d) <= 0) ps.remove(i); }
    }
}
