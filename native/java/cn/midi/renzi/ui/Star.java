package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** 一颗字星星：越记得牢越亮（星尘 → 小星星 → 亮星星 → 大星星 → 星球）。到了复习日子会一闪一闪变暗，会写了右下角有支蓝铅笔。一颗只有一个控件，几百颗也不卡。 */
final class Star extends View {
    private final String c, py; private final int l; private final float z; private final boolean locked, fading, wr; private static final Paint P = new Paint(1), T = new Paint(1); private static final RectF R = new RectF();
    Star(String c, float z, int level, boolean locked, boolean fading, boolean wr, String py) {
        super(ctx); this.c = c; this.z = px(z); l = level; this.locked = locked; this.fading = fading && !locked; this.wr = wr && !locked && l > 0; this.py = py; if (locked) setAlpha(.35f);
        if (this.fading && !calm()) { android.animation.ObjectAnimator o = android.animation.ObjectAnimator.ofFloat(this, View.ALPHA, 1, .35f); o.setDuration(800); o.setRepeatCount(-1); o.setRepeatMode(android.animation.ValueAnimator.REVERSE); bind(this, o); }
    }
    /** 能点的：点一下看这个字 */
    static Star of(final String c, float z, boolean locked) { Star s = new Star(c, z, lv(c), locked, isFading(c), canWrite(c), pyShow("learn") ? info(c).py : ""); on(say(s, c + " " + info(c).py + " " + STAGE[lv(c)]), () -> Sky.look(c)); s.setTag("star" + c); return s; }
    private float pad() { return px(4); } private float top() { return py.isEmpty() ? 0 : px(15); }
    @Override protected void onMeasure(int w, int h) { P.setTextSize(px(12)); float t = py.isEmpty() ? 0 : P.measureText(py); setMeasuredDimension((int) Math.max(z + pad() * 2, t), (int) (z + pad() * 2 + top())); }
    private static int[] cols(int l) { return l <= 2 ? new int[]{0xFFFFFFFF, 0xFFDCE6FF, 0xFF9DB2F0} : l <= 4 ? new int[]{0xFFFFFBE0, 0xFFFFE27A, 0xFFF5B82E} : l == 5 ? new int[]{0xFFFFFFFF, 0xFFFFD27A, 0xFFFF8A4C} : new int[]{0xFF9FE7FF, 0xFF4F7CFF, 0xFF2A2E9A}; }
    private static final float[][] AT = {{0, .5f, 1}, {0, .45f, 1}, {0, .4f, 1}, {0, .55f, 1}};
    @Override protected void onDraw(Canvas g) {
        float r = z / 2, x = getWidth() / 2f, y = top() + pad() + r; P.setStyle(Paint.Style.FILL); P.setShader(null);
        if (top() > 0) { T.setTypeface(face(7)); T.setTextAlign(Paint.Align.CENTER); T.setTextSize(px(12)); T.setColor(0xFF9FF0D8); g.drawText(py, x, px(11), T); }
        if (l == 0) { P.setColor(0x1AAAB3E0); g.drawCircle(x, y, r, P); P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(px(2)); P.setColor(0x59AAB3E0); g.drawCircle(x, y, r - px(1), P); P.setStyle(Paint.Style.FILL); }
        else {
            int k = l <= 2 ? 0 : l <= 4 ? 1 : l == 5 ? 2 : 3, halo = k == 0 ? 0x40BED2FF : k == 1 ? 0x40FFE27A : k == 2 ? 0x4DFFA05A : 0x335AA0FF; P.setColor(halo); g.drawCircle(x, y, r + pad(), P);
            P.setColor(0xFFFFFFFF); P.setShader(new RadialGradient(x + r * (k == 3 ? -.3f : -.2f), y + r * (k == 3 ? -.4f : -.3f), r * 1.5f, cols(l), AT[k], Shader.TileMode.CLAMP)); g.drawCircle(x, y, r, P); P.setShader(null); if (fading) { P.setColor(0x66444A66); g.drawCircle(x, y, r, P); }
        }
        T.setTypeface(face(4)); T.setTextAlign(Paint.Align.CENTER); T.setTextSize(z * .5f); T.setColor(l == 0 ? 0xFFAAB3E0 : l <= 2 ? 0xFF1B2550 : l <= 5 ? 0xFF2A1B00 : 0xFFFFFFFF); if (l == 6) T.setShadowLayer(px(1), 0, px(1), 0x59000000); Paint.FontMetrics m = T.getFontMetrics(); g.drawText(c, x, y - (m.ascent + m.descent) / 2, T); T.clearShadowLayer();
        if (l >= 6) { g.save(); g.rotate(-16, x, y); P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(px(3)); P.setColor(0xD9FFD54A); R.set(x - r * 1.2f, y - r * .16f, x + r * 1.2f, y + r * .2f); g.drawOval(R, P); g.restore(); P.setStyle(Paint.Style.FILL); }
        if (wr) { float q = Math.min(px(22), z * .4f) / 2, a = x + r + px(4) - q, b = y + r + px(4) - q; P.setColor(0xFF4CC9F0); g.drawCircle(a, b, q, P); g.save(); g.translate(a - q * .72f, b - q * .72f); PEN.draw(g, q * 1.44f, q * 1.44f, null); g.restore(); }
    }
    private static final Svg PEN = Svg.of("<svg viewBox=\"0 0 24 24\"><path d=\"M4 20l1-5L15 5l4 4L9 19z\" fill=\"#fff\" stroke=\"#0E1446\" stroke-width=\"1.6\" stroke-linejoin=\"round\"/></svg>", -1);
}
