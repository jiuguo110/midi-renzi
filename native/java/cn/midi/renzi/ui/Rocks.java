package cn.midi.renzi.ui;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;

/** 做题画面上画出来的东西：陨石、飞碟、雷达、发蓝光的大字框。 */
final class Rocks {
    private Rocks() { }

    /** 一个选项。答错时正确的那个会发光；被打中就炸没了 */
    static class Opt extends Box {
        final String o; private boolean glow; private final Paint gp = new Paint(Paint.ANTI_ALIAS_FLAG);
        Opt(String o) { super(Ui.ctx); this.o = o; setWillNotDraw(false); setTag("opt" + o); setContentDescription(o); }
        void glow() { glow = true; Ui.pulse(this, 1.06f, 1000); invalidate(); }
        void vanish() { setEnabled(false); animate().scaleX(1.5f).scaleY(1.5f).alpha(0).setDuration(350).start(); }
        /** 发光画在自己的框外面一点 */
        void halo(Canvas c, float cx, float cy, float rad) { if (!glow) return; if (gp.getShader() == null) gp.setShader(new RadialGradient(cx, cy, rad, new int[]{0xFFFFD23F, 0xE6FFD23F, 0x00FFD23F}, new float[]{0, .74f, 1}, Shader.TileMode.CLAMP)); c.drawCircle(cx, cy, rad, gp); }
    }

    static final class Rock extends Opt {
        private static final float[][] R = {{.46f, .55f, .54f, .45f, .5f, .55f, .5f, .45f}, {.58f, .48f, .42f, .58f, .53f, .42f, .47f, .52f}, {.44f, .52f, .56f, .44f, .4f, .56f, .6f, .48f}, {.52f, .6f, .48f, .5f, .6f, .5f, .4f, .4f}};
        private final int kind; private Bitmap b; private int m; private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
        Rock(String o, int kind) { super(o); this.kind = kind % 4; }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh); if (w == 0 || h == 0) return; m = Ui.px(34); b = Bitmap.createBitmap(w + 2 * m, h + 2 * m, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); float[] r = new float[8]; for (int i = 0; i < 8; i++) r[i] = R[kind][i] * (i % 2 == 0 ? w : h);
            Path s = new Path(); s.addRoundRect(new RectF(m, m, m + w, m + h), r, Path.Direction.CW); Paint q = new Paint(Paint.ANTI_ALIAS_FLAG); q.setColor(0x73000000); q.setMaskFilter(new BlurMaskFilter(Ui.px(14), BlurMaskFilter.Blur.NORMAL)); c.save(); c.translate(0, Ui.px(12)); c.drawPath(s, q); c.restore(); q.setMaskFilter(null);
            q.setColor(-1); q.setShader(new RadialGradient(m + w * .34f, m + h * .3f, w * .96f, new int[]{0xFFADA0D6, 0xFF6D5F9C, 0xFF41376A}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP)); c.drawPath(s, q); q.setShader(null); c.save(); c.clipPath(s);
            q.setColor(0x33000000); c.drawCircle(m + w * .74f, m + h * .76f, w * .058f, q); q.setColor(0x40000000); c.drawCircle(m + w * .24f, m + h * .72f, w * .1f, q); q.setColor(0x47000000); c.drawCircle(m + w * .72f, m + h * .3f, w * .075f, q); c.restore();
            inner(c, s, w + 2 * m, h + 2 * m, -Ui.px(12), -Ui.px(14), 0x40000000); inner(c, s, w + 2 * m, h + 2 * m, Ui.px(8), Ui.px(8), 0x1AFFFFFF);
        }
        /** 内阴影：形状减去挪了一点的自己 */
        private static void inner(Canvas c, Path s, int w, int h, float dx, float dy, int col) { int k = c.saveLayer(0, 0, w, h, null); Paint q = new Paint(Paint.ANTI_ALIAS_FLAG); q.setColor(col); c.drawPath(s, q); q.setColor(-1); q.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT)); c.translate(dx, dy); c.drawPath(s, q); c.restoreToCount(k); }
        @Override protected void onDraw(Canvas c) { halo(c, getWidth() / 2f, getHeight() / 2f, getWidth() * .68f); if (b != null) c.drawBitmap(b, -m, -m, p); }
    }

    static final class Ufo extends Opt {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final Path dome = new Path(); private final RectF s = new RectF(), d = new RectF(); private static final int[] LIGHT = {0xFFFFD54A, 0xFF45E3B5, 0xFFFF5F8F};
        Ufo(String o) { super(o); }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) { super.onSizeChanged(w, h, ow, oh); d.set(w * .19f, h * .14f, w * .81f, h * .76f); s.set(0, h * .66f, w, h); float a = d.width(), b = d.height(); dome.rewind(); dome.addRoundRect(d, new float[]{a * .5f, b * .7f, a * .5f, b * .7f, a * .12f, b * .12f, a * .12f, b * .12f}, Path.Direction.CW); }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); halo(c, w / 2, h * .58f, w * .68f); p.setStyle(Paint.Style.FILL);
            p.setShader(null); p.setColor(0x38000000); c.drawOval(s.left + Ui.px(6), s.top + Ui.px(12), s.right - Ui.px(6), s.bottom + Ui.px(12), p);
            p.setColor(-1); p.setShader(new LinearGradient(0, s.top, 0, s.bottom, new int[]{0xFFE6EAFF, 0xFF8C96D8, 0xFF5A62A8}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP)); c.drawOval(s, p); p.setShader(null);
            long t = android.os.SystemClock.uptimeMillis(); for (int i = 0; i < 3; i++) { boolean on = Ui.calm() || (t + 330 * i) % 1000 < 500; float x = w * (.26f + .24f * i), y = s.centerY(); p.setColor(Ui.alpha(LIGHT[i], .3f)); if (on) c.drawCircle(x, y, Ui.px(9), p); p.setColor(Ui.alpha(LIGHT[i], on ? 1 : .35f)); c.drawCircle(x, y, Ui.px(5), p); }
            p.setColor(-1); p.setShader(new RadialGradient(d.left + d.width() * .35f, d.top + d.height() * .3f, d.width() * .95f, new int[]{0xD9B9DCF2, 0xCC5E9FCB, 0xB33C82BE}, new float[]{0, .4f, 1}, Shader.TileMode.CLAMP)); c.drawPath(dome, p); p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Ui.px(2)); p.setColor(0xCCC8F0FF); c.drawPath(dome, p);
            if (!Ui.calm()) postInvalidateDelayed(170);
        }
    }

    /** 蓝光字框 */
    static final class Holo extends Box {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final long t0 = android.os.SystemClock.uptimeMillis();
        Holo(float s) { super(Ui.ctx); setWillNotDraw(false); St.apply(this, "col ic jc w" + Ui.n(s) + " h" + Ui.n(s) + " noshr r18 bg#5AD8FF12 b2.5#5AD8FFCC glow28#5AD8FF4D"); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float w = getWidth(), h = getHeight(); p.setStyle(Paint.Style.STROKE); p.setShader(null); p.setStrokeWidth(Ui.px(2)); p.setColor(0x455AD8FF); p.setPathEffect(new DashPathEffect(new float[]{Ui.px(8), Ui.px(6)}, 0)); c.drawLine(w / 2, 0, w / 2, h, p); c.drawLine(0, h / 2, w, h / 2, p); p.setPathEffect(null);
            if (Ui.calm()) return; float t = (android.os.SystemClock.uptimeMillis() - t0) % 2800 / 2800f, y = -h * .3f + t * h * 1.3f; p.setStyle(Paint.Style.FILL); p.setColor(-1); p.setShader(new LinearGradient(0, y, 0, y + h * .3f, new int[]{0, 0x2E5AD8FF, 0}, null, Shader.TileMode.CLAMP)); int in = Ui.px(3); c.save(); c.clipRect(in, in, w - in, h - in); c.drawRect(0, y, w, y + h * .3f, p); c.restore(); postInvalidateOnAnimation();
        }
    }

    /** 雷达：看图找字 */
    static final class Radar extends Box {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private SweepGradient sw; private final long t0 = android.os.SystemClock.uptimeMillis();
        Radar(float s) { super(Ui.ctx); setWillNotDraw(false); St.apply(this, "col ic jc noshr w" + Ui.n(s) + " h" + Ui.n(s)); }
        @Override protected void onDraw(Canvas c) {
            float r = getWidth() / 2f; p.setStyle(Paint.Style.FILL); p.setShader(new RadialGradient(r, r, r, new int[]{0x2E45E3B5, 0x0A45E3B5}, new float[]{0, .7f}, Shader.TileMode.CLAMP)); c.drawCircle(r, r, r, p); p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setColor(0x6645E3B5); p.setStrokeWidth(Ui.px(1.5)); for (int i = 1; i < 5; i++) c.drawCircle(r, r, r * .31f * i > r ? r : r * .31f * i, p);
            if (sw == null) sw = new SweepGradient(r, r, new int[]{0x7345E3B5, 0, 0}, new float[]{0, .25f, 1}); p.setStyle(Paint.Style.FILL); p.setShader(sw); c.save(); if (!Ui.calm()) c.rotate((android.os.SystemClock.uptimeMillis() - t0) % 2400 / 2400f * 360, r, r); c.drawCircle(r, r, r, p); c.restore(); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Ui.px(3)); p.setColor(0xB345E3B5); c.drawCircle(r, r, r - Ui.px(1.5), p); if (!Ui.calm()) postInvalidateOnAnimation();
        }
    }
}
