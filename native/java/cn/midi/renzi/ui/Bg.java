package cn.midi.renzi.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;

/** 按钮和卡片的底：颜色或上下渐变、圆角、边、底下的厚度、光、外圈。会画到控件外面，外面的盒子都不裁切。 */
class Bg extends Drawable {
    int c0, c1, bc, sc, gc, rc; float rad, bw, shadow, gw, rw; boolean dash, down; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF q = new RectF(); private Shader sh; private int shH, shA, shB; private int al = 255;
    Bg fill(int c) { c0 = c1 = c; sh = null; invalidateSelf(); return this; } Bg fill(int a, int b) { c0 = a; c1 = b; sh = null; invalidateSelf(); return this; }
    Bg radius(float r) { rad = r; return this; } Bg border(float w, int c, boolean d) { bw = w; bc = c; dash = d; invalidateSelf(); return this; } Bg shadow(float h, int c) { shadow = h; sc = c; return this; } Bg glow(float w, int c) { gw = w; gc = c; invalidateSelf(); return this; } Bg ring(float w, int c) { rw = w; rc = c; invalidateSelf(); return this; }
    private void rr(Canvas c, float in, float dy) { Rect b = getBounds(); q.set(b.left + in, b.top + in + dy, b.right - in, b.bottom - in + dy); float r = Math.max(0, Math.min(rad, Math.min(b.width(), b.height()) / 2f) - in); c.drawRoundRect(q, r, r, p); }
    @Override public void draw(Canvas c) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); boolean cut = (gw > 0 || rw > 0) && (c0 >>> 24) < 255 && Build.VERSION.SDK_INT >= 26;   // 半透明的底：光只画在外面，不透进来
        if (cut) { c.save(); android.graphics.Path k = new android.graphics.Path(); android.graphics.Rect b = getBounds(); float r = Math.min(rad, Math.min(b.width(), b.height()) / 2f); k.addRoundRect(new android.graphics.RectF(b), r, r, android.graphics.Path.Direction.CW); c.clipOutPath(k); }
        if (gw > 0 && Build.VERSION.SDK_INT >= 28) { p.setColor(gc); p.setShadowLayer(gw * .5f, 0, 0, gc | 0xFF000000 & gc); rr(c, Ui.px(1), 0); p.clearShadowLayer(); }
        if (rw > 0) { p.setColor(rc); rr(c, -rw, 0); }
        if (cut) c.restore();
        if (shadow > 0) { p.setColor(sc); rr(c, 0, down ? shadow * .4f : shadow); }
        if ((c0 | c1) != 0) {
            if (c0 != c1) { int h = getBounds().height(); if (sh == null || shH != h || shA != c0 || shB != c1) { sh = new LinearGradient(0, 0, 0, h, c0, c1, Shader.TileMode.CLAMP); shH = h; shA = c0; shB = c1; } p.setColor(0xFFFFFFFF); p.setShader(sh); } else p.setColor(c0);
            rr(c, bw > 0 && (bc >>> 24) == 255 && !dash ? bw * .5f : 0, 0); p.setShader(null);
        }
        if (bw > 0 && bc != 0) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(bw); p.setColor(bc); if (dash) p.setPathEffect(new DashPathEffect(new float[]{bw * 3, bw * 2}, 0)); rr(c, bw / 2, 0); p.setPathEffect(null); }
    }
    @Override public void setAlpha(int a) { al = a; } @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); } @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
