package cn.midi.renzi.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** 一张矢量图。只给了宽或高时，另一边按图的比例来。 */
public class Pic extends View {
    Svg s; private String src; private int color = 0xFFF3F5FF; Svg.Mover mv; boolean fill; private boolean blink; private long blinkAt;
    public Pic(Context c, String svg) { super(c); src = svg; s = Svg.of(svg, color); }
    public Pic set(String svg) { src = svg; s = Svg.of(svg, color); invalidate(); return this; }
    /** 图里写 currentColor 的地方用什么颜色 */
    public Pic tint(int c) { color = c; s = Svg.of(src, c); invalidate(); return this; }
    /** 眼睛隔几秒眨一下（米迪） */
    public Pic blinks() {
        blink = true; mv = (cls, c) -> { if (cls.equals("eyes") && android.os.SystemClock.uptimeMillis() - blinkAt < 130) { c.translate(0, 102); c.scale(1, .12f); c.translate(0, -102); } }; tick(); return this;
    }
    private final Runnable t = this::tick;
    private void tick() { removeCallbacks(t); if (!blink || !isAttachedToWindow() || Ui.calm()) return; blinkAt = android.os.SystemClock.uptimeMillis(); invalidate(); postDelayed(this::invalidate, 140); postDelayed(t, 2600 + (long) (Math.random() * 2600)); }
    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (blink) postDelayed(t, 1500); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); removeCallbacks(t); }
    @Override protected void onMeasure(int ws, int hs) {
        int mw = MeasureSpec.getMode(ws), mh = MeasureSpec.getMode(hs), w = MeasureSpec.getSize(ws), h = MeasureSpec.getSize(hs); float r = s.vw / s.vh;
        if (mw == MeasureSpec.EXACTLY && mh != MeasureSpec.EXACTLY) h = Math.round(w / r); else if (mh == MeasureSpec.EXACTLY && mw != MeasureSpec.EXACTLY) w = Math.round(h * r); else if (mw != MeasureSpec.EXACTLY) { if (mw == MeasureSpec.UNSPECIFIED) w = Ui.px(s.vw); h = Math.round(w / r); }
        setMeasuredDimension(w, h);
    }
    @Override protected void onDraw(Canvas c) { int l = getPaddingLeft(), t = getPaddingTop(); c.save(); c.translate(l, t); if (fill) s.stretch(c, getWidth() - l * 2, getHeight() - t * 2); else s.draw(c, getWidth() - l * 2, getHeight() - t * 2, mv); c.restore(); }
}
