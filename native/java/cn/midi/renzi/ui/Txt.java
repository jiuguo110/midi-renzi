package cn.midi.renzi.ui;

import android.content.Context;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.LineHeightSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

/** 一段字。认得 <br> <b> <em>（换颜色）<small>（小一号）。行高和网页一样按倍数算，多出来的上下平分。 */
public class Txt extends TextView {
    int em = 0xFFFFD23F, smallC; float smallPx, lh = 1.3f, big = 1; private float ls;
    public Txt(Context c) { super(c); setIncludeFontPadding(false); setTextColor(0xFFF3F5FF); size(17); setTypeface(Ui.face(4)); }
    void size(float dp) { setTextSize(TypedValue.COMPLEX_UNIT_PX, dp * Ui.D); if (ls != 0) spacing(ls); }
    void spacing(float dp) { ls = dp; setLetterSpacing(dp * Ui.D / getTextSize()); }
    void one() { setSingleLine(true); setEllipsize(null); setHorizontallyScrolling(false); setMaxLines(1); } void center() { setGravity(Gravity.CENTER); } void left() { setGravity(Gravity.START | Gravity.CENTER_VERTICAL); }
    public Txt html(String h) {
        if (h == null) h = ""; SpannableStringBuilder b = new SpannableStringBuilder(); int i = 0, bAt = -1, eAt = -1, sAt = -1, kAt = 0;
        while (i < h.length()) {
            char c = h.charAt(i); int e = c == '<' ? h.indexOf('>', i) : -1; if (e < 0) { b.append(c); i++; continue; }
            switch (h.substring(i + 1, e)) {
                case "br": b.append('\n'); break; case "b": bAt = b.length(); break; case "em": eAt = b.length(); break; case "small": sAt = b.length(); break; case "s": kAt = b.length(); break; case "/s": b.setSpan(new android.text.style.StrikethroughSpan(), kAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); b.setSpan(new ForegroundColorSpan(0xFFC9CCF2), kAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); break;
                case "/b": b.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), bAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); break;
                case "/em": b.setSpan(new ForegroundColorSpan(em), eAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); if (big != 1) b.setSpan(new AbsoluteSizeSpan((int) (getTextSize() * big)), eAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); break;
                case "/small": b.setSpan(new AbsoluteSizeSpan((int) (smallPx > 0 ? smallPx : getTextSize() * .68f)), sAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); if (smallC != 0) b.setSpan(new ForegroundColorSpan(smallC), sAt, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); break;
                default: b.append(h, i, e + 1);
            }
            i = e + 1;
        }
        if (b.length() > 0) b.setSpan(new Lh(lh), 0, b.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE); setText(b); return this;
    }
    /** CSS 的 line-height：每一行按这一行里最大的字算，多出来的上下平分 */
    static final class Lh implements LineHeightSpan {
        final float k; Lh(float k) { this.k = k; }
        @Override public void chooseHeight(CharSequence t, int s, int e, int sp, int v, Paint.FontMetricsInt f) {
            float size = 0; if (t instanceof Spanned) for (AbsoluteSizeSpan a : ((Spanned) t).getSpans(s, e, AbsoluteSizeSpan.class)) if (((Spanned) t).getSpanStart(a) <= s && ((Spanned) t).getSpanEnd(a) >= e - 1) size = a.getSize();
            int have = f.descent - f.ascent; if (have <= 0) return; if (size == 0) size = BASE.get()[0]; int want = Math.round(size * k), d = want - have, up = d / 2; f.ascent -= up; f.descent += d - up; f.top = f.ascent; f.bottom = f.descent;
        }
        static final ThreadLocal<float[]> BASE = new ThreadLocal<float[]>() { @Override protected float[] initialValue() { return new float[]{17}; } };
    }
    @Override protected void onMeasure(int w, int h) { Lh.BASE.get()[0] = getTextSize(); super.onMeasure(w, h); }
    @Override protected void onLayout(boolean c, int l, int t, int r, int b) { Lh.BASE.get()[0] = getTextSize(); super.onLayout(c, l, t, r, b); }
}
