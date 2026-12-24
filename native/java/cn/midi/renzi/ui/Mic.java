package cn.midi.renzi.ui;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import java.util.List;

/** 麦克风按钮：平时是绿的；在听时变粉，声波跟着孩子的声音跳；在想时是跳动的小点。画面走了就停止录音。 */
final class Mic extends View {
    interface On { /** 识别出来的几种可能 */ void heard(List<String> texts); void error(String err); }
    private static final String SVG = "<svg viewBox=\"0 0 24 24\"><rect x=\"8.5\" y=\"2.5\" width=\"7\" height=\"12\" rx=\"3.5\" fill=\"currentColor\"/><path d=\"M5 11a7 7 0 0 0 14 0M12 18v3.5M8.5 21.5h7\" stroke=\"currentColor\" stroke-width=\"2\" fill=\"none\" stroke-linecap=\"round\"/></svg>";
    private final boolean big; private final int bw, bh; private final Svg icon = Svg.of(SVG, 0xFF05291F); private String state = "idle", label = "按一下，大声读"; private final On on; private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF r = new RectF(); private long t0; private float lv;

    Mic(boolean big, On on) {
        super(Ui.ctx); this.big = big; this.on = on; t.setTypeface(Ui.face(9)); t.setTextSize(Ui.px(big ? 22 : 21)); t.setTextAlign(big ? Paint.Align.CENTER : Paint.Align.LEFT); int h = big ? (Ui.land ? 160 : 200) : 64; bh = Ui.px(h); bw = Math.max(big ? bh : 0, (int) t.measureText("米迪在听，请读…") + Ui.px(big ? 36 : 104));
        St.apply(this, "noshr m" + (big ? "4,8" : "6,8")); setTag("mic"); Ui.say(this, label); Ui.on(this, this::tap);
    }
    @Override protected void onMeasure(int w, int h) { setMeasuredDimension(bw, bh + Ui.px(6)); }
    boolean busy() { return !state.equals("idle"); }
    private void set(String s) { state = s; label = s.equals("loading") ? "米迪在准备耳朵…" : s.equals("listening") ? "米迪在听，请读…" : s.equals("processing") ? "米迪在想…" : "按一下，大声读"; t0 = SystemClock.uptimeMillis(); lv = 0; Ui.say(this, label); invalidate(); }
    private void tap() {
        if (busy()) { Ears.stop(); set("idle"); return; } set("listening"); on.error("");
        Ears.start((st, tx, err) -> { if (!isAttachedToWindow()) return; if (st.equals("result")) { set("idle"); on.heard(tx); } else if (st.equals("error")) { set("idle"); on.error(err); } else if (!st.equals(state)) set(st); });
    }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); if (busy()) { Ears.stop(); state = "idle"; } }

    @Override protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis(); float s = (now - t0) / 1000f, w = bw, h = bh; boolean live = state.equals("listening"), act = busy(); r.set(0, 0, w, h); float rx = big ? w / 2 : h / 2, ry = h / 2;
        if (live) { float x = now - Ears.levelAt < 400 ? Ears.level : .18f + .08f * (float) Math.sin(s * 3); lv = Math.max(lv * .88f, x); }
        if (live && !Ui.calm()) {
            float kx = big ? 1.1f + lv * .5f : 1.1f + lv * .5f, ky = big ? kx : 1.3f + lv * 1.5f; c.save(); c.scale(kx, ky, w / 2, h / 2); c.scale(w / h, 1, w / 2, h / 2); p.setStyle(Paint.Style.FILL); p.setShader(new RadialGradient(w / 2, h / 2, h / 2, new int[]{0xBFFF5F8F, 0x40FF8CC8, 0x00FF5F8F}, new float[]{0, .6f, 1}, Shader.TileMode.CLAMP)); c.drawCircle(w / 2, h / 2, h / 2, p); c.restore(); p.setShader(null);
            for (int i = 0; i < 2; i++) { float q = (s / 1.6f + i * .5f) % 1; p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Ui.px(3)); p.setColor(Ui.alpha(0xFFFF8CAF, .7f * .85f * (1 - q))); c.save(); c.scale(1 + q * (big ? .5f : .35f), 1 + q * (big ? .5f : .9f), w / 2, h / 2); c.drawRoundRect(r, rx, ry, p); c.restore(); }
        }
        p.setStyle(Paint.Style.FILL); p.setShader(null); c.save(); c.translate(0, Ui.px(6)); p.setColor(act ? 0xFFA9344C : 0xFF157A5E); c.drawRoundRect(r, rx, ry, p); c.restore();
        if (isPressed()) c.translate(0, Ui.px(3)); p.setColor(-1); p.setShader(new LinearGradient(0, 0, 0, h, act ? 0xFFFFB0C4 : 0xFF8FF8DA, act ? 0xFFFF5F8F : 0xFF2CC79C, Shader.TileMode.CLAMP)); c.drawRoundRect(r, rx, ry, p); p.setShader(null); t.setColor(act ? -1 : 0xFF05291F);
        float ih = Ui.px(big ? 72 : 32), cx = big ? w / 2 : Ui.px(30) + (act ? Ui.px(24) : ih / 2), cy = big ? h * .42f : h / 2;
        if (!act) { c.save(); c.translate(cx - ih / 2, cy - ih / 2); icon.draw(c, ih, ih, null); c.restore(); }
        else if (live) {
            int n = 9; float bwid = Ui.px(big ? 8 : 4), gap = Ui.px(big ? 5 : 2), hh = Ui.px(big ? 70 : 42), x = cx - (n * bwid + (n - 1) * gap) / 2; p.setColor(-1);
            for (int i = 0; i < n; i++) { float mid = 1 - Math.abs(i - 4) / 5f, wob = .55f + .45f * (float) Math.sin(s * (7 + i * 1.3) + i * 1.7), k = .16f + Math.min(1, lv * 1.35f) * (.35f + .65f * mid) * wob; c.drawRoundRect(x, cy - hh * k / 2, x + bwid, cy + hh * k / 2, bwid / 2, bwid / 2, p); x += bwid + gap; }
        } else { p.setColor(-1); for (int i = 0; i < 3; i++) { float q = (float) Math.sin((s - i * .15) * 2 * Math.PI); c.drawCircle(cx + (i - 1) * Ui.px(14), cy - q * Ui.px(5), Ui.px(4.5), p); } }
        c.drawText(label, big ? w / 2 : Ui.px(30) + (act ? Ui.px(58) : ih + Ui.px(10)), big ? h * .8f : h / 2 + t.getTextSize() * .36f, t); if (act) postInvalidateOnAnimation();
    }
}
