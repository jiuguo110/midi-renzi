package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ScrollView;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Rest;
import cn.midi.renzi.core.Sess;

import java.util.ArrayList;
import java.util.List;

/** 整个应用的框架：一层层叠起来的画面（星空、内容、特效、休息、弹窗、提示），计时器，返回键。 */
public final class App {
    private App() { }
    static Activity act; static FrameLayout root, page, rest, mask; static Space space; static Fx fx; static Txt toast;
    /** home welcome session done map badges wish story wgame parent */
    static String screen = "home"; static final Handler H = new Handler(Looper.getMainLooper()); private static final List<Runnable> TS = new ArrayList<>();
    /** 屏幕大小变了（横过来、竖过来）怎么重画 */
    static Runnable redraw; private static int lw, lh; private static boolean started;

    public static void start(Activity a) throws java.io.IOException {
        clear(); started = false; lw = lh = 0; redraw = null; screen = "home"; cn.midi.renzi.core.Sess.cur = null;   // 按返回键退出再打开，进程可能还是原来那个
        act = a; ctx = a; D = a.getResources().getDisplayMetrics().density; Lib.Opener op = n -> act.getAssets().open("n/" + n); Lib.load(op); Art.load(op); new Thread(() -> Lib.loadStrokes(op)).start();
        root = new FrameLayout(a) { @Override protected void onSizeChanged(int w, int h, int ow, int oh) { super.onSizeChanged(w, h, ow, oh); sized(w, h); } }; root.setBackgroundColor(0xFF0D1135); root.setClipChildren(false);
        space = new Space(a); page = new FrameLayout(a); page.setClipChildren(false); fx = new Fx(a, space); rest = new FrameLayout(a); rest.setVisibility(View.GONE); mask = new FrameLayout(a); mask.setVisibility(View.GONE); mask.setBackgroundColor(0xB3030514); mask.setOnClickListener(v -> closeModal());
        for (View v : new View[]{space, page, fx, rest, mask}) root.addView(v, new FrameLayout.LayoutParams(-1, -1));
        toast = text("", "f17 fw8 c#14183A bg#F3F5FF r99 p10,20 tc"); FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); p.bottomMargin = px(28); p.leftMargin = p.rightMargin = px(16); toast.setAlpha(0); root.addView(toast, p); a.setContentView(root);
        Core.host = new Core.Host() { public String loadRaw() { return Store.get(); } public void saveRaw(String j) { Store.set(j); } public boolean ttsReady() { return Voice.ready(); } public boolean asrSupported() { return Ears.available(); } public void toast(String t) { App.toast(t); } };
        Store.init(a); Voice.init(a); Sfx.init(a); Ears.init(a); Core.load();
        Rest.reset(); Rest.view = new Rest.View() {
            public void speak(String t) { Voice.say(t); } public void toast(String t, int ms) { App.toast(t, ms); } public void show(String m) { clear(); RestUi.show(m); } public void hide() { rest.removeAllViews(); rest.setVisibility(View.GONE); } public void home() { Home.show(); } public void later(Runnable r, int ms) { App.later(r, ms); }
            public String place() { return !resumed || screen.equals("parent") || screen.equals("welcome") ? "no" : screen.equals("session") || screen.equals("story") || screen.equals("wgame") ? "busy" : "kid"; }
        };
    }
    static boolean resumed;
    private static final Runnable TICK = new Runnable() { public void run() { if (!resumed) return; if (started) Rest.tick(); H.postDelayed(this, 5000); } };
    public static void resume() { resumed = true; space.go(); H.removeCallbacks(TICK); H.postDelayed(TICK, 5000); }
    public static void pause() { resumed = false; space.stop(); Voice.stop(); Ears.pause(); H.removeCallbacks(TICK); }
    private static void sized(int w, int h) {
        if (w == 0 || h == 0) return; boolean kb = started && w == lw && h < lh * .8 && act.getCurrentFocus() instanceof android.widget.EditText;   // 只是弹出了键盘，不用重画
        if (kb || (w == lw && h == lh)) return; lw = w; lh = h; Ui.size(act, w, h); H.post(() -> { if (!started) { started = true; Home.show(); } else if (redraw != null) redraw.run(); });
    }

    /* ---------- 换画面 ---------- */
    /** 换成新画面。again：屏幕转了方向时怎么重画 */
    static void show(String name, View v, Runnable again) { screen = name; redraw = again; resetTap(); hideKeys(); page.removeAllViews(); page.addView(v, new FrameLayout.LayoutParams(-1, -1)); }
    static <T extends View> T find(String tag) { return page.findViewWithTag(tag); }
    static void hideKeys() { View f = act.getCurrentFocus(); if (f != null) { ((InputMethodManager) act.getSystemService(Activity.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(f.getWindowToken(), 0); f.clearFocus(); } }

    /* ---------- 计时器：换画面时全部取消 ---------- */
    static void later(final Runnable r, int ms) { Runnable[] b = new Runnable[1]; b[0] = () -> { TS.remove(b[0]); r.run(); }; TS.add(b[0]); H.postDelayed(b[0], ms); }
    static void clear() { for (Runnable r : TS) H.removeCallbacks(r); TS.clear(); }
    static void say(final String t, int ms) { later(() -> Voice.say(t), ms); }

    /* ---------- 弹窗、提示 ---------- */
    static Box modal(boolean center, View... kids) {
        Box b = col("g14 p22 r24 bg#1D2358>#141943 b2#6E7CDC80 " + (center ? "ic" : ""), kids); ScrollView s = new ScrollView(ctx) { @Override protected void onMeasure(int w, int h) { super.onMeasure(w, MeasureSpec.makeMeasureSpec((int) (App.root.getHeight() * .9f), MeasureSpec.AT_MOST)); } }; s.setVerticalScrollBarEnabled(false); s.setClipToPadding(false); b.setClickable(true); s.addView(b);
        mask.removeAllViews(); FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(px(Math.min(540, W - 32)), -2, Gravity.CENTER); mask.addView(s, p); mask.setVisibility(View.VISIBLE); resetTap(); return b;
    }
    static void closeModal() { hideKeys(); mask.setVisibility(View.GONE); mask.removeAllViews(); }
    static boolean modalOpen() { return mask.getVisibility() == View.VISIBLE; }
    static void confirm(String msg, String ok, final Runnable r) { modal(true, text(msg, "f19 tc lh1.5"), box("wrap g12 jc", id(btn("go", ok, () -> { closeModal(); r.run(); }), "mok"), id(btn("ghost", "取消", App::closeModal), "mclose"))); }
    private static final Runnable HIDE = () -> toast.animate().alpha(0).setDuration(250).start();
    static void toast(String t) { toast(t, 2400); }
    static void toast(String t, int ms) { toast.html(t); toast.animate().alpha(1).setDuration(200).start(); H.removeCallbacks(HIDE); H.postDelayed(HIDE, ms); }

    /** 返回键：先关弹窗，再退出任务，再回基地。返回 false 表示可以退出应用了 */
    public static boolean back() {
        if (modalOpen()) { closeModal(); return true; } if (rest.getVisibility() == View.VISIBLE) return false; if (Sess.cur != null && screen.equals("session")) { Play.quit(); return true; } if (screen.equals("story")) { StoryUi.back(); return true; }
        if (!screen.equals("home") && !screen.equals("welcome")) { Home.show(); return true; } return false;
    }
}
