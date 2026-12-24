package cn.midi.renzi.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

/** 画面的小工具：尺寸（全部用 dp，和网页版的 px 一样大）、颜色、字体、按钮、快速搭界面的几个函数。 */
public final class Ui {
    private Ui() { }
    public static Context ctx; public static float D = 1;
    /** 能画东西的区域，dp */
    public static float W = 1137, H = 679;
    /** 平板横屏（矮）· 手机竖屏 · 其他（平板竖屏） */
    public static boolean land, phone, tall;
    public static void size(Context c, int w, int h) {
        ctx = c; D = c.getResources().getDisplayMetrics().density; W = w / D; H = h / D;
        phone = W <= 520; land = W > H && H <= 820; tall = !phone && !land;
    }
    public static int px(double dp) { return dp == 0 ? 0 : (int) (dp * D + (dp > 0 ? .5 : -.5)); }
    public static float vw(double p) { return (float) (W * p / 100); }
    public static float vh(double p) { return (float) (H * p / 100); }
    public static float clamp(double lo, double v, double hi) { return (float) Math.max(lo, Math.min(hi, v)); }
    /** 数字写进样式里 */
    public static String n(double v) { return String.valueOf(Math.round(v * 10) / 10.0); }

    public static int color(String s) {
        if (s.charAt(0) == '#') s = s.substring(1); if (s.equals("0")) return 0;
        if (s.length() == 3) s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        long v = Long.parseLong(s, 16); if (s.length() == 8) return (int) ((v & 255) << 24 | v >> 8); return (int) (0xFF000000L | v);
    }
    public static int alpha(int c, float a) { return Color.argb((int) (Color.alpha(c) * a), Color.red(c), Color.green(c), Color.blue(c)); }
    private static final Typeface[] TF = new Typeface[10];
    /** 粗细 1～9，对应 CSS 的 100～900 */
    public static Typeface face(int w) {
        if (TF[w] == null) TF[w] = Build.VERSION.SDK_INT >= 28 ? Typeface.create(Typeface.DEFAULT, w * 100, false) : w >= 6 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT; return TF[w];
    }

    /* ---------- 搭界面 ---------- */
    public static Box box(String style, View... kids) { Box b = new Box(ctx); St.apply(b, style); for (View k : kids) if (k != null) b.addView(k); return b; }
    public static Box row(String style, View... kids) { return box("row " + style, kids); }
    public static Box col(String style, View... kids) { return box("col " + style, kids); }
    public static Txt text(String s, String style) { Txt t = new Txt(ctx); St.apply(t, style); t.html(s); return t; }
    public static Pic pic(String svg, String style) { Pic p = new Pic(ctx, svg); St.apply(p, style); return p; }
    /** 大人填字的框 */
    public static android.widget.EditText input(String val, String hint, int max, boolean num) {
        android.widget.EditText e = new android.widget.EditText(ctx); e.setText(val); e.setHint(hint); e.setTextColor(0xFFF3F5FF); e.setHintTextColor(0xFF7A84B8); e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, px(17)); e.setSingleLine(true); e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE | android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        if (num) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); if (max > 0) e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(max)}); return St.apply(e, "bg#0B0F30 b2#313A78 r12 p10,12 mnh48");
    }
    public static View gap(String style) { View v = new View(ctx); St.apply(v, style); return v; }
    public static <T extends View> T id(T v, String tag) { v.setTag(tag); return v; }
    public static <T extends View> T say(T v, String label) { v.setContentDescription(label); return v; }
    /** 上下能拖的一块；里面不够高时撑满 */
    public static ScrollView scroll(View in, String style) {
        ScrollView s = new ScrollView(ctx) {   // 外面的盒子都不裁切（好让光和厚度画出来），只有真的要拖时上下才切齐，不画到标题上
            @Override public void draw(android.graphics.Canvas c) { boolean k = getChildCount() > 0 && getChildAt(0).getHeight() > getHeight() + 1; if (k) { c.save(); c.clipRect(-px(2000), getScrollY(), px(4000), getScrollY() + getHeight()); } super.draw(c); if (k) c.restore(); }
        }; s.setFillViewport(true); s.setVerticalScrollBarEnabled(false); s.setClipToPadding(false); s.setOverScrollMode(View.OVER_SCROLL_NEVER);
        s.addView(in, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)); St.apply(s, style); return s;
    }

    /* ---------- 按钮 ---------- */
    private static long lastTap, shownAt; private static View lastView;
    /** 点一下做什么。孩子常常连点两下：同一个按钮、或者刚换的画面，300 毫秒内不算，免得跳过一题；按下去时整个往下沉一点 */
    public static <T extends View> T on(final T v, final Runnable r) {
        v.setClickable(true); v.setFocusable(true);
        v.setOnClickListener(x -> { long t = android.os.SystemClock.uptimeMillis(); if (t - shownAt < 300 || (v == lastView && t - lastTap < 300)) return; lastTap = t; lastView = v; r.run(); });
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked(); if (a == MotionEvent.ACTION_DOWN) press(v, true); else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) press(v, false); return false;
        });
        return v;
    }
    /** 刚换画面，这时点什么都不算（防连点）。测试用它知道还要等一下 */
    static boolean justShown() { return android.os.SystemClock.uptimeMillis() - shownAt < 300; }
    /** 换了画面：第二下会落在新画面同一个位置的按钮上，不算 */
    public static void resetTap() { lastView = null; if (android.os.SystemClock.uptimeMillis() - lastTap < 300) shownAt = lastTap; }
    static void press(View v, boolean down) {
        if (!v.isEnabled()) return;
        if (v.getBackground() instanceof Bg) { Bg b = (Bg) v.getBackground(); if (b.shadow > 0) { float d = b.shadow * .6f; if (down != b.down) { b.down = down; v.setTranslationY(v.getTranslationY() + (down ? d : -d)); v.invalidate(); } return; } }
        v.animate().alpha(down ? .75f : 1).setDuration(60).start();
    }
    static final String BTN = "row jc ic g8 mnh48 p10,22 r16 b2#313A78 bg#20265A sh4#0A0D2A ";
    /** 按钮的几种样子：go 橙红 · mint 绿 · ghost 透明 · danger 红字；加 big / sm 改大小；| 后面再补几个样式 */
    public static Box btn(String kind, String label, Runnable r) { return btn(kind, null, label, r); }
    public static Box btn(String kind, View icon, String label, Runnable r) {
        String s = BTN, t = "f17 fw8 one "; int at = kind.indexOf('|'); String k = " " + (at < 0 ? kind : kind.substring(0, at)) + " ";
        if (k.contains(" go ")) { s += "bg#FFA05A>#FF5F7A b2#FFB37A sh6#A9344C glow34#FF6E6E59 "; t += "c#fff tsh2#78142859 "; }
        else if (k.contains(" mint ")) { s += "bg#6FF5CF>#2CC79C b2#8FF8DA sh5#157A5E "; t += "c#05291F "; }
        else if (k.contains(" ghost ")) { s += "bg#FFFFFF0F b2#AAB3E059 sh0#0 "; }
        else if (k.contains(" danger ")) { s += "bg#0 b2#FF5A6E66 sh0#0 "; t += "c#FF9AA6 "; }
        if (k.contains(" big ")) { s += "mnh68 p12,40 r24 "; t += "f24 "; } if (k.contains(" sm ")) { s += "mnh44 p6,14 r12 sh0#0 "; t += "f15 "; }
        if (at >= 0) { s += kind.substring(at + 1); }
        Box b = box(s, icon, text(label, t)); say(b, plain(label)); if (r != null) on(b, r); return b;
    }
    public static String plain(String h) { return h == null ? "" : h.replaceAll("<br>", "").replaceAll("<[^>]+>", ""); }
    public static int[] at(View v) { int[] a = new int[2]; v.getLocationInWindow(a); return a; }

    /* ---------- 常用的小动画 ---------- */
    /** 关掉系统动画时（开发者选项或省电）就不做循环动画 */
    public static boolean calm() { return Build.VERSION.SDK_INT >= 26 && !android.animation.ValueAnimator.areAnimatorsEnabled(); }
    private static android.animation.ObjectAnimator loop(View v, android.util.Property<View, Float> p, float a, float b, int ms) {
        android.animation.ObjectAnimator o = android.animation.ObjectAnimator.ofFloat(v, p, a, b); o.setDuration(ms / 2); o.setRepeatCount(-1); o.setRepeatMode(android.animation.ValueAnimator.REVERSE); o.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()); bind(v, o); return o;
    }
    /** 动画跟着画面走：离开屏幕就停，省电 */
    static void bind(final View v, final android.animation.Animator o) {
        if (calm()) return; if (v.isAttachedToWindow()) o.start();
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { public void onViewAttachedToWindow(View x) { if (!o.isStarted()) o.start(); } public void onViewDetachedFromWindow(View x) { o.cancel(); } });
    }
    /** 米迪轻轻上下浮 */
    public static <T extends View> T bob(T v) { loop(v, View.TRANSLATION_Y, 0, -px(5), 3200); loop(v, View.ROTATION, 0, -2, 3200); return v; }
    public static <T extends View> T floaty(T v, float dy, float rot, int ms, int delay) { loop(v, View.TRANSLATION_Y, 0, -px(dy), ms).setCurrentPlayTime(delay); if (rot != 0) loop(v, View.ROTATION, -rot, rot, ms).setCurrentPlayTime(delay); return v; }
    public static <T extends View> T pulse(T v, float s, int ms) { loop(v, View.SCALE_X, 1, s, ms); loop(v, View.SCALE_Y, 1, s, ms); return v; }
    /** 点错了晃一晃 */
    public static void wob(View v) { android.animation.ObjectAnimator o = android.animation.ObjectAnimator.ofFloat(v, View.TRANSLATION_X, 0, -px(10), px(9), -px(7), px(5), 0); o.setDuration(450).start(); }
    public static void pop(View v) { v.setScaleX(.7f); v.setScaleY(.7f); v.setAlpha(0); v.animate().scaleX(1).scaleY(1).alpha(1).setDuration(320).setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start(); }
    public static void bump(View v) { v.setScaleX(1.35f); v.setScaleY(1.35f); v.animate().scaleX(1).scaleY(1).setDuration(420).start(); }
}
