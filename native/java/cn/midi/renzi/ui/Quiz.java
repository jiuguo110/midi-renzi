package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.List;

/** 做题：打陨石和飞碟（听音、看拼音、看图、填空、声调、多音字、字族、同音字、几笔、第几笔）、喂外星朋友、读一读、米迪认错了你来教、快速摸底。
 *  答错不出红叉、不扣星：点错的晃一晃，对的那个发光，米迪再读一遍。 */
final class Quiz {
    private Quiz() { }
    private static final String EAR = "<svg viewBox=\"0 0 24 24\"><path d=\"M8 9a5 5 0 0110 0c0 3-3 4-3 7a3 3 0 01-6 0\" fill=\"none\" stroke=\"#151A4F\" stroke-width=\"2.4\" stroke-linecap=\"round\"/><path d=\"M11 10a2 2 0 014 0c0 1.5-2 2-2 3.5\" fill=\"none\" stroke=\"#151A4F\" stroke-width=\"2\" stroke-linecap=\"round\"/></svg>",
        YES = "<svg viewBox=\"0 0 24 24\"><path d=\"M7 10v10H4V10zM7 10l4-7c1.5 0 2.5 1 2 3l-1 4h6a2 2 0 012 2.3l-1.2 6A2 2 0 0116.8 20H7\" fill=\"#fff\" stroke=\"#0D3B2A\" stroke-width=\"1.6\" stroke-linejoin=\"round\"/></svg>",
        NO = "<svg viewBox=\"0 0 24 24\"><circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"#fff\" stroke=\"#4A2300\" stroke-width=\"1.6\"/><path d=\"M8.5 9.5l7 5M15.5 9.5l-7 5\" stroke=\"#4A2300\" stroke-width=\"2.2\" stroke-linecap=\"round\"/></svg>",
        CAP = "<svg viewBox=\"0 0 60 30\"><path d=\"M4 12L30 2l26 10-26 10z\" fill=\"#151A4F\" stroke=\"#FFD23F\" stroke-width=\"2\"/><path d=\"M50 14v10\" stroke=\"#FFD23F\" stroke-width=\"2\"/></svg>";
    private static boolean low() { return land && W >= 900 && H <= 760; }
    private static String small(String c) { return Sess.cur.comboMsg == null || Sess.cur.comboMsg.isEmpty() ? c : c + "<br><small>" + Sess.cur.comboMsg + "</small>"; }

    static void show(Step st) { if (st.t.equals("read")) read(st); else if (st.t.equals("teach")) teach(st); else if (st.v.equals("feed") && st.t.equals("listen")) feed(st); else field(st); }

    /* ---------- 打陨石 / 飞碟 ---------- */
    private static List<Rocks.Opt> opts = new ArrayList<>(); private static Box head;
    private static void field(final Step st) {
        App.space.mode("session"); final String c = st.c; Lib.Zi x = info(c); boolean rock = st.v.equals("rock"), pyo = Sess.plainOpts(st), six = st.opts.size() > 4; head = null;
        View q; switch (st.t) {
            case "fill": case "homo": case "poly": q = head = col("ic jc g4 noshr r28 bg#fff p16,34 sh8#C9CCF2"); word(st, !st.t.equals("poly")); break;
            case "fam": { Txt f = text("<b>" + st.fph + "</b>字一家", "f20 fw8 c#C9CFF5 tc"); f.big = 1.5f; f.html("<em>" + st.fph + "</em>字一家"); f.em = 0xFF4CC9F0; f.html("<em>" + st.fph + "</em>字一家"); q = col("ic g8", f, ear(c)); break; }
            case "strk": case "tone": { Rocks.Holo h = new Rocks.Holo(low() ? H * .31f : tall && W >= 700 && H <= 1180 ? H * .2f : Math.min(Math.min(W * .44f, H * .38f), 320)); float s = h.getLayoutParams().width / D; h.addView(text(c, "f" + n(s * .72) + " c#fff one tc")); q = h; break; }
            case "nth": { float s = low() ? H * .31f : tall && W >= 700 && H <= 1180 ? H * .2f : Math.min(Math.min(W * .56f, H * (phone ? .24f : .36f)), 260); q = box("over ic jc noshr w" + n(s) + " h" + n(s) + " r24 bg#FFF8E7 ring6#FF5D7340", new Nth(c, st.k0)); break; }
            case "listen": q = ear(c); break;
            case "py": q = text(x.py, "f" + n(land ? Math.min(H * .14, 96) : clamp(64, W * .14, 120)) + " fw9 c#FFD23F ls4 one tc"); break;
            default: { Rocks.Radar r = new Rocks.Radar(Math.min(W * .52f, phone ? H * .22f : 200)); r.addView(text(x.emoji, "f" + n(Math.min(W * .24, phone ? H * .11 : 96)) + " one")); q = r; }
        }
        int cols = land ? six ? low() ? 6 : 3 : 4 : six ? 3 : 2; float gx = six && low() ? 18 : clamp(22, W * .06, 56), gy = six && low() ? 18 : clamp(18, W * .04, 40), w = land ? six ? low() ? Math.min(W * .94f, 1080) : Math.min(W * .8f, H * .88f) : Math.min(W * .94f, H * 1.36f) : six ? Math.min(W * .94f, 720) : Math.min(W * .92f, 600), s = (w - gx * (cols - 1)) / cols;
        // 屏幕矮就把选项缩小一点，尽量不用上下拖
        q.measure(0, 0); int rows = (st.opts.size() + cols - 1) / cols; float room = H - (low() ? 60 : 78) - (low() ? 126 : phone ? 132 : 150) - q.getMeasuredHeight() / D - (land ? 14 : phone ? 16 : 66) - (st.t.equals("listen") ? tall && !phone ? 92 : 44 : 0) - gy * (rows - 1), fit = Math.max(Math.min(s, 96), room / rows); if (fit < s) { w -= (s - fit) * cols; s = fit; }
        float f = land ? six ? Math.min(W * .09f, H * .11f) : Math.min(W * .12f, H * .15f) : six ? clamp(56, W * .11, 104) : clamp(70, W * .15, 140), uf = land ? Math.min(W * .1f, H * .12f) : clamp(56, W * .11, 100); if (st.t.equals("tone") || st.t.equals("poly")) { f = clamp(34, W * .06, 58); uf = clamp(26, W * .044, 42); }
        if (!rock) uf = Math.min(uf, s * .46f); f = Math.min(f, s * .62f); Box g = box("grid" + cols + " g" + n(gy) + "," + n(gx) + " w" + n(w)); opts = new ArrayList<>(); boolean py = pyShow("quiz") && !st.t.equals("py") && !pyo;
        for (int i = 0; i < st.opts.size(); i++) {
            final String o = st.opts.get(i); final Rocks.Opt b = rock ? new Rocks.Rock(o, i) : new Rocks.Ufo(o); St.apply(b, "col ic jc h" + n(s)); if (!rock) b.setPadding(0, px(s * .14), 0, px(s * .24)); b.addView(col("ic jc", py ? text(info(o).py, "f" + (rock ? 16 : 13) + " fw8 c#E8FFF7 one tc") : null, text(o, "f" + n(rock ? f : uf) + (pyo ? " fw8" : "") + " c#fff one tc tsh3#00000059")));
            opts.add(b); on(b, () -> choose(st, b)); floaty(b, 10, 3, 3400, i * 400); g.addView(b);
        }
        String[] a = ask(st, rock); View ns = st.t.equals("listen") ? on(text("听不到声音？", "f15 c#9AA3E0 one p12,16 mnh44"), Quiz::noSound) : null;
        Play.frame(col("ic g" + (land || phone ? 14 : 22), q, g, ns), a[0], a[1], null); App.say(Sess.cur.say, 450);
    }
    private static String[] ask(Step st, boolean rock) {
        String c = st.c; switch (st.t) {
            case "listen": return new String[]{rock ? "哪块陨石是它？" : "它在哪个飞碟上？", "找一找，" + promptOf(c)}; case "py": return new String[]{"看拼音，<br>找出这个字！", "看拼音，找出这个字！"};
            case "fill": return new String[]{"这个词缺了一个字，<br>是哪个？", "这个词缺了一个字，是哪个？看仔细，长得像的字很多哦！"}; case "tone": return new String[]{"这个字念什么？<br><small>看清声调</small>", "这个字念什么？看清楚声调哦！"};
            case "poly": return new String[]{"在这个词里，<br>它念什么？", "它是多音字！在这个词里念什么？"}; case "fam": return new String[]{"都是" + st.fph + "字一家，<br>是哪一个？", "它们都是" + st.fph + "字一家的！看偏旁想意思。找一找，" + promptOf(c)};
            case "homo": return new String[]{"读音一样，<br>是哪个字？", "这几个字读音一样！" + st.word + "，要填哪一个？"}; case "strk": return new String[]{"“" + c + "”一共<br>有几笔？", saySelf(c) + "，一共有几笔？在心里数一数。"};
            case "nth": return new String[]{"红色的这一笔，<br>是第几笔？", "红色的这一笔，是第几笔？按笔顺数一数。"}; default: return new String[]{"雷达发现了它，<br>是哪个字？", "雷达发现了它，是哪个字？"};
        }
    }
    /** 词。blank：把要填的字空出来 */
    private static void word(Step st, boolean blank) {
        float f = clamp(64, W * .11, 110); if (land) f = Math.min(f, H * .14f); Box w = row("jc"); head.removeAllViews();
        for (String x : U.chars(st.word)) w.addView(x.equals(st.c) && blank ? col("ic", text("？", "f" + n(f) + " fw9 c#4CC9F0 one tc lh1.05"), St.apply(new Dash(), "w" + n(f * 1.05) + " h" + n(f * .08))) : text(x, "f" + n(f) + " fw9 c" + (x.equals(st.c) ? "#E0A100" : "#151A4F") + " one lh1.05 mr" + n(f * .06))); head.addView(w);
        if (st.t.equals("homo")) head.addView(text(wordPy(st.c, st.word), "f" + n(clamp(18, W * .034, 26)) + " fw7 c#E0A100 ls1 one tc")); else if (st.t.equals("poly") && st.done) head.addView(text(st.ans, "f" + n(f * .32) + " fw9 c#E0A100 one tc"));
    }
    static final class Dash extends View { private final Paint p = new Paint(1); Dash() { super(ctx); p.setColor(0xFF4CC9F0); } @Override protected void onDraw(Canvas c) { float s = getWidth() / 9f; for (int i = 0; i < 9; i += 2) c.drawRect(i * s, 0, (i + 1) * s, getHeight(), p); } }
    /** 红色的第 k 笔 */
    static final class Nth extends View { private final Lib.Glyph g; private final int k; private final Paint p = new Paint(1); Nth(String c, int k) { super(ctx); g = Lib.glyph(c); this.k = k; St.apply(this, "w88% at50,50"); } @Override protected void onMeasure(int w, int h) { int s = View.MeasureSpec.getSize(w); setMeasuredDimension(s, s); } @Override protected void onDraw(Canvas c) { float s = getWidth() / 1024f; c.scale(s, -s); c.translate(0, -900); for (int i = 0; i < g.strokes.length; i++) { p.setColor(i == k ? 0xFFFF5D73 : 0xFF3B4290); c.drawPath(Svg.path(g.strokes[i]), p); } } }
    private static View ear(final String c) { boolean lo = land || H <= 760; float s = lo ? 84 : 128; return col("ic g" + (lo ? 10 : 14) + " p" + (lo ? 10 : 24) + ",0", id(on(say(row("jc noshr w" + n(s) + " h" + n(s) + " r" + n(s) + " bg#FFD23F b6#fff sh8#C99A00 ring" + (lo ? 12 : 16) + "#FFD23F33", pic(EAR, "w" + (lo ? 46 : 66))), "再听一遍"), () -> Voice.sayChar(c)), "ear"), text("再听一遍", "f" + (lo ? 18 : 22) + " fw9 c#C9CFF5 one mt" + (lo ? 6 : 8))); }
    private static void noSound() { App.modal(true, text("听不到声音？", "f21 fw9 tc"), text("先看看平板是不是静音了、音量有没有开。还是没有声音，可能是平板读不了中文。", "f17 lh1.5"), text("请家长在“家长 → 设置”里按“试听”检查，或者关掉读音，听音题会换成“读给爸爸妈妈听”。", "f17 lh1.5"), id(btn("go", "知道了", App::closeModal), "mclose")); }

    /** 打中：激光、爆炸，星星飞上去 */
    private static void hit(final Rocks.Opt b, final boolean stars) { float[] m = App.fx.mid(b); Sfx.play("laser"); App.fx.laser(m[0], m[1], () -> { Sfx.play("boom"); App.fx.boom(m[0], m[1], false); b.vanish(); App.space.happy(); if (stars) App.fx.starsTo(b, Play.stars, 3, Play::bumpStars); }); }
    private static void choose(final Step st, Rocks.Opt b) {
        final Sess s = Sess.cur; if (s == null || s.step() != st || !b.isEnabled()) return; String ans = st.ans == null ? st.c : st.ans; boolean ok = b.o.equals(ans);
        if (st.done) { if (ok) { hit(b, false); Play.mood("joy", "打中啦！"); App.later(Play::next, 800); } else wob(b); return; }
        if (ok) { s.result(st, true); Play.updHud(); hit(b, s.gave > 0); Sfx.play("ok"); combo(s); Play.mood("joy", small(Play.praise())); App.say(Play.vpraise(), 300); App.later(Play::next, 1450); return; }
        st.wo = b.o; wob(b); s.result(st, false); Play.updHud(); Sfx.play("no"); for (Rocks.Opt o : opts) if (o.o.equals(ans)) o.glow(); boolean l = st.t.equals("listen"), w = st.t.equals("poly") || st.t.equals("fill") || st.t.equals("homo");
        Play.mood("wow", (l ? "我们再听一次～" : "是发光的这个～") + "<br><small>点发光的那个</small>"); App.say(st.t.equals("strk") ? "一共" + st.ans + "笔。" : st.t.equals("nth") ? "是第" + st.ans + "笔。" : (l ? "我们再听一次。" : "是这个：") + (w ? st.word : promptOf(st.c)), 400); if (w) App.later(() -> word(st, false), 200);
    }
    private static void combo(Sess s) { if (s.comboUp) Sfx.play("combo"); }

    /* ---------- 喂外星朋友 ---------- */
    private static Pic mouth;
    private static void feed(final Step st) {
        App.space.mode("hide"); final String c = st.c; String[] ci = {"#4CC9F0", "#3DDC97", "#FFD23F", "#B28DFF"}; float mw = land ? Math.min(H * .3f, 260) : Math.min(W * .6f, 340), s = land ? Math.min(H * .16f, 130) : clamp(110, W * .18, 150), f = land ? Math.min(H * .1f, 76) : clamp(60, W * .1, 92); mouth = id(Art.pic("mouth", "w" + n(mw) + " h" + n(mw)), "mouth"); if (s < 110) s = 110;
        View e = id(on(say(row("jc noshr ss w84 h84 r84 bg#FFD23F b6#fff sh6#C99A00", pic(EAR, "w46")), "再听一遍"), () -> Voice.sayChar(c)), "ear"); Box cs = box((phone ? "grid2" : "wrap jc") + " g" + n(clamp(14, W * .03, 26))); opts = new ArrayList<>(); boolean py = pyShow("quiz"); cs.setClipChildren(false);
        for (int i = 0; i < st.opts.size(); i++) { final Candy b = new Candy(st, st.opts.get(i)); St.apply(b, "col ic jc noshr sc w" + n(s) + " h" + n(s) + " r" + n(s) + " bg" + ci[i % 4] + " b6#fff sh8#00000040"); if (py) b.addView(text(info(b.o).py, "f15 fw8 c#E8FFF7 one tc")); b.addView(text(b.o, "f" + n(f) + " c#fff one tc lh1 tsh2#0000004D")); on(b, () -> eatPick(st, b)); opts.add(b); cs.addView(b); }
        Play.frame(col("ic g" + (land ? 12 : 22), row("jc g18", e, mouth), cs, text("把字糖果拖进嘴里，或者点一下", "f17 fw7 c#9AA3E0 one tc")), "它饿啦！<br><small>喂它吃米迪说的字</small>", "外星朋友饿啦！它想吃，" + promptOf(c), null); App.say(Sess.cur.say, 450);
    }
    /** 字糖果：点一下，或者拖进嘴里 */
    static final class Candy extends Rocks.Opt {
        private float x0, y0; private boolean moved; private final Step st;
        Candy(Step st, String o) { super(o); this.st = st; }
        @Override protected void onDraw(Canvas c) { halo(c, getWidth() / 2f, getHeight() / 2f, getWidth() * .72f); super.onDraw(c); }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return true; int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { x0 = e.getRawX(); y0 = e.getRawY(); moved = false; getParent().requestDisallowInterceptTouchEvent(true); bringUp(); }
            else if (a == MotionEvent.ACTION_MOVE) { float dx = e.getRawX() - x0, dy = e.getRawY() - y0; if (!moved && Math.abs(dx) + Math.abs(dy) > px(12)) { moved = true; MotionEvent k = MotionEvent.obtain(e); k.setAction(MotionEvent.ACTION_CANCEL); super.onTouchEvent(k); k.recycle(); Ui.press(this, false); setScaleX(1.08f); setScaleY(1.08f); } if (moved) { setTranslationX(dx); setTranslationY(dy); return true; } }
            else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && moved) { moved = false; int[] m = new int[2]; mouth.getLocationOnScreen(m); boolean in = a == MotionEvent.ACTION_UP && e.getRawX() > m[0] && e.getRawX() < m[0] + mouth.getWidth() && e.getRawY() > m[1] && e.getRawY() < m[1] + mouth.getHeight(); animate().translationX(0).translationY(0).scaleX(1).scaleY(1).setDuration(in ? 0 : 300).start(); if (in) { setTranslationX(0); setTranslationY(0); eatPick(st, this); } return true; }
            return super.onTouchEvent(e);
        }
        private void bringUp() { setTranslationZ(px(8)); }
    }
    private static void eat(final Rocks.Opt b, final boolean stars) {
        int[] a = at(b), m = at(mouth); b.setEnabled(false); b.animate().translationXBy(m[0] + mouth.getWidth() / 2f - a[0] - b.getWidth() / 2f).translationYBy(m[1] + mouth.getHeight() * .7f - a[1] - b.getHeight() / 2f).scaleX(.2f).scaleY(.2f).alpha(.2f).setDuration(450).setInterpolator(new android.view.animation.AccelerateInterpolator()).start();
        App.later(() -> { b.setAlpha(0); mouth.animate().scaleX(1.1f).scaleY(.9f).setDuration(150).withEndAction(() -> mouth.animate().scaleX(1).scaleY(1).setDuration(300).start()).start(); Sfx.play("boom"); float[] p = App.fx.mid(mouth); App.fx.boom(p[0], p[1] + 20, true); if (stars) App.fx.starsTo(mouth, Play.stars, 3, Play::bumpStars); }, 460);
    }
    private static void eatPick(final Step st, Rocks.Opt b) {
        final Sess s = Sess.cur; if (s == null || s.step() != st || !b.isEnabled()) return; boolean ok = b.o.equals(st.c);
        if (st.done) { if (ok) { eat(b, false); Play.mood("joy", "啊呜！好吃！"); App.later(Play::next, 1100); } else wob(b); return; }
        if (ok) { s.result(st, true); Play.updHud(); eat(b, s.gave > 0); Sfx.play("ok"); combo(s); Play.mood("joy", small("啊呜！好吃！")); App.say("啊呜，好吃！" + Play.vpraise(), 500); App.later(Play::next, 1700); return; }
        st.wo = b.o; s.result(st, false); Play.updHud(); Sfx.play("no"); wob(b); wob(mouth); for (Rocks.Opt o : opts) if (o.o.equals(st.c)) o.glow(); Play.mood("wow", "这是“" + b.o + "”，<br>它想吃发光的那个"); App.say("这不是我想吃的。我要" + promptOf(st.c), 300);
    }

    /* ---------- 读一读 ---------- */
    private static Box after; private static View card, help; private static Txt msg;
    private static void read(final Step st) {
        App.space.mode("hide"); String c = st.c, w = readWord(c); float f = land ? Math.min(H * .18f, 140) : clamp(90, W * .2, 170); if (w != null) f = Math.min(f, (Math.min(W, 1180) - 150) / (float) U.chars(w).size()); boolean low = low();
        card = id(col("ic noshr r40 bg#fff sh10#C9CFF5 p" + (low ? "12,48 pb14" : phone ? "14,28 pb18" : "18,48 pb22"), pyShow("quiz") ? text(w == null ? info(c).py : wordPy(c, w), "f" + n(clamp(22, W * .04, 30)) + " fw9 c#5A63B8 ls4 one tc") : null, text(Play.hl(w == null ? c : w, c), "f" + n(f) + " c#151A4F em#E0A800 lh1.05 ls6 one tc")), "rcard");
        boolean as = asrOn(); after = col("ic g8"); help = null; Box main = col("ic g" + (low ? 8 : land ? 14 : 22), card, after); if (as) { mic(st, true); final Box j = yesno(st, false); j.setVisibility(View.GONE); help = id(col("ic g10", id(on(text("大人帮忙", "f16 fw7 c#9AA3E0 one tc r14 b2#3B44A0 bg#0 p11,16 mnh44"), () -> j.setVisibility(View.VISIBLE)), "help"), j), "helpw"); main.addView(help); } else after.addView(yesno(st, true));
        if (as) Play.frame(main, "按麦克风，<br>读给米迪听！", "按麦克风，读给米迪听：" + (w == null ? c : w), null); else Play.frame(main, "读给爸爸妈妈听！", "读给爸爸妈妈听", null); App.say(Sess.cur.say, 400);
    }
    private static Box yesno(Step st, boolean big) { String b = big ? " big" : ""; return row("jc g14", id(btn("mint" + b, "读对了", () -> readDone(st, true, "")), "rok"), id(btn("ghost" + b, "还不会", () -> readDone(st, false, "")), "rno")); }
    private static void note(String t, boolean good) { if (msg != null) { msg.setTextColor(good ? 0xFF45E3B5 : 0xFFFFB08A); msg.html(t); } }
    private static void mic(final Step st, boolean big) {
        msg = text("", "f17 fw7 c#FFB08A tc mxw520 mnh" + (big && land ? 4 : 24)); after.addView(new Mic(big, new Mic.On() { public void heard(List<String> tx) { if (Play.cur() == st && !st.done) Quiz.heard(st, tx); } public void error(String e) { note(e.isEmpty() ? "" : asrErrText(e), false); } })); after.addView(msg);
    }
    private static void heard(final Step st, List<String> tx) {
        Core.Heard r = asrMatch(st.c, tx); boolean j = st.k.equals("judge"), hard = Sess.cur.mode.equals("test") || Core.level() >= 2; String as = r.heard.isEmpty() ? "" : "米迪听成了“" + r.heard + "”<br>";
        if (r.ok) { if (j) { note("米迪听到了：" + r.heard, true); judged(st, true); } else readDone(st, true, r.heard); return; }
        // 没听对：不说“错”，米迪先示范，再请孩子跟着读；第 3 次就先过去，稍后再复习
        st.tries++; if (!j && st.tries >= (hard ? 2 : 3)) { readDone(st, false, ""); return; } if (hard) { Play.mood("wow", as + "<small>再大声读一次</small>"); App.say("米迪没听清，再大声读一次。", 300); return; }
        String w = readWord(st.c); if (!j) Play.mood("wow", as + "<small>听米迪读，再跟着读一次</small>"); else note(r.heard.isEmpty() ? "米迪没听清，再大声读一次吧。" : "米迪听到的是“" + r.heard + "”，再读一次，或者请大人判断。", false); App.say("听我读：" + (w == null ? st.c : w) + "。你也读一次！", 300);
    }
    private static void readDone(Step st, boolean ok, String heard) {
        final Sess s = Sess.cur; if (s == null || s.step() != st || st.done) return; s.result(st, ok); Play.updHud(); if (help != null) help.setVisibility(View.GONE); after.removeAllViews();
        if (ok) { Sfx.play("ok"); combo(s); App.fx.boom(card, true); Sfx.play("boom"); App.fx.starsTo(card, Play.stars, s.gave > 0 ? 3 : 0, Play::bumpStars); App.space.happy(); St.apply(card, "glow60#FFD23FE6"); card.animate().scaleX(1.08f).scaleY(1.08f).setDuration(300).start(); Play.mood("joy", small(Play.praise() + (heard.isEmpty() ? "" : "<br><small>米迪听到：" + heard + "</small>"))); App.say(Play.vpraise(), 300); App.later(Play::next, 1900); }
        else { Play.mood("happy", "没关系，我们一起记一记"); after.addView(relearn(st.c, "听读音", pyShow("learn"))); Play.addArrow(Play::next); App.say("没关系。" + promptOf(st.c), 300); }
    }
    static View relearn(String c, String t, boolean py) { return col("ic g12", py ? text(info(c).py, "f" + (W >= 700 ? 42 : 34) + " fw8 c#45E3B5 ls1 one tc") : null, sayBtn(c, t)); }
    static View sayBtn(final String c, String t) { return audioOn() ? on(say(row("jc g8 r99 bg#FFE27A>#FFB830 sh5#B8820F p10,24 mnh52", Art.pic("spk", "w22").tint(0xFF3A2500), text(t, "f19 fw9 c#3A2500 one")), t), () -> Voice.sayChar(c)) : text("请大人读：" + promptOf(c), "f15 c#9AA3E0 tc"); }

    /* ---------- 米迪认错了，你来教 ---------- */
    private static Box tq;
    private static void teach(final Step st) {
        App.space.mode("hide"); float s = land ? Math.min(H * .36f, 260) : Math.min(W * .6f, 320), f = land ? Math.min(H * .26f, 180) : Math.min(W * .4f, 220), bw = clamp(150, W * .26, 220), bh = clamp(120, W * .19, 160); if (phone) bw = Math.min(bw, (W - 60) / 2);
        View t = col("ic jc noshr w" + n(s) + " h" + n(s) + " r44 bg#1E2566 b6#4CC9F0 glow50#4CC9F059", text(st.c, "f" + n(f) + " c#fff one tc lh1")); t.setRotation(-4);
        tq = row("jc g" + n(clamp(20, W * .06, 48)), id(on(say(col("ic jc noshr g2 w" + n(bw) + " h" + n(bh) + " r40 bg#3DDC97 b6#fff sh10#1E9E68", pic(YES, "w64"), text("对", "f30 fw9 c#0D3B2A one")), "对"), () -> teachYes(st)), "tyes"), id(on(say(col("ic jc noshr g2 w" + n(bw) + " h" + n(bh) + " r40 bg#FF9F43 b6#fff sh10#C26A14", pic(NO, "w64"), text("不对", "f30 fw9 c#4A2300 one")), "不对"), () -> teachNo(st)), "tno"));
        Play.frame(col("ic g" + (land ? 18 : 26), t, tq), "这个字念“" + st.wrongC + "”，<br>对不对呀？", "小老师，考考你！这个字念" + saySelf(st.wrongC) + "，对不对呀？", null); Play.midi.cap(CAP); App.say(Sess.cur.say, 450);
    }
    private static void teachYes(Step st) {
        Sess s = Sess.cur; if (st.done || !st.phase.isEmpty()) return; st.phase = "1"; s.result(st, false); Play.updHud(); Play.mood("wow", "哈哈，米迪说错啦！<br>它念“" + st.c + "”"); tq.removeAllViews(); tq.addView(relearn(st.c, "听一听", false)); Voice.say("哈哈，米迪说错啦，这个字不念" + st.wrongC + "。它念" + promptOf(st.c) + "。"); Play.addArrow(Play::next);
    }
    private static void teachNo(final Step st) {
        if (st.done || !st.phase.isEmpty()) return; st.phase = "2"; tq.removeAllViews(); final List<Box> bs = new ArrayList<>();
        for (final String o : U.shuffle(U.listOf(st.c, st.wrongC))) { List<String> ws = info(o).words; String w = ws.isEmpty() ? o : ws.get(0); final Box b = col("ic jc r26 bg#fff sh7#C9CFF5 p10,20 mnh120 mnw" + (phone ? 140 : 200), pyShow("quiz") ? text(wordPy(o, w), "f16 fw7 c#5A63B8 one tc") : null, text(Play.hl(w, o), "f56 c#151A4F em#E0A800 one tc lh1.1")); b.setTag("tpick" + o); on(say(b, w), () -> teachPick(st, b, o, bs)); bs.add(b); tq.addView(b); }
        Play.mood("happy", "小老师，那它念什么？<br><small>点一点，教教米迪</small>"); Voice.say("小老师，那它念什么？点一点，教教米迪。");
    }
    private static void teachPick(Step st, Box b, String o, List<Box> bs) {
        final Sess s = Sess.cur; if (st.done) { if (o.equals(st.c)) Play.next(); return; } Voice.say(promptOf(o));
        if (o.equals(st.c)) { s.result(st, true); Play.updHud(); Sfx.play("ok"); combo(s); App.fx.boom(b, true); App.fx.starsTo(b, Play.stars, s.gave > 0 ? 3 : 0, Play::bumpStars); St.apply(b, "glow40#FFD23FE6"); b.animate().scaleX(1.08f).scaleY(1.08f).setDuration(300).start(); Play.mood("joy", "哦——原来是“" + st.c + "”！<br>谢谢小老师！"); App.say("哦，原来念" + saySelf(st.c) + "。谢谢小老师！", 900); App.later(Play::next, 2600); }
        else { s.result(st, false); Play.updHud(); wob(b); for (Box x : bs) if (("tpick" + st.c).equals(x.getTag())) { St.apply(x, "glow40#FFD23FF2"); pulse(x, 1.05f, 1000); } Play.mood("wow", "这个念“" + o + "”～<br><small>它是发光的那个</small>"); Play.addArrow(Play::next); }
    }

    /* ---------- 快速摸底 ---------- */
    static void judge(final Step st) {
        App.space.mode("hide"); String c = st.c, w = readWord(c); boolean as = asrOn(); float s = W >= 700 && !land ? Math.min(Math.min(W * .44f, H * .38f), 320) : land ? Math.min(Math.min(W * .38f, H * .34f), 260) : Math.min(Math.min(W * .56f, H * .36f), 250);
        Rocks.Holo h = new Rocks.Holo(s); h.addView(text(c, "f" + n(s * .74) + " c#fff one tc")); card = h; after = col("ic g8"); help = null; Box main = col("ic g" + (land ? 8 : 16), text("快速摸底 · 第 " + (Sess.cur.i + 1) + " / " + Sess.cur.steps.size() + " 个", "f15 fw8 c#5AD8FF ls2 one tc"), pyShow("quiz") ? text(info(c).py, "f" + (W >= 700 ? 42 : 34) + " fw8 c#45E3B5 ls1 one tc lh1.1") : null, h);
        if (as && w != null) main.addView(col("ic g2", text("按麦克风，大声读这个词：", "f15 c#9AA3E0 one"), text(Play.hl(w, c), "f46 c#fff em#FFD54A ls4 one tc"), pyShow("quiz") ? text(wordPy(c, w), "f17 fw7 c#9FF0D8 one") : null)); if (as) mic(st, false); after.addView(text(as ? "也可以请孩子读，大人按：" : "请孩子读出来，大人按：", "f15 c#9AA3E0 one")); after.addView(row("jc g12", id(btn("mint big|mnw150", "认识", () -> judged(st, true)), "jok"), id(btn("ghost big|mnw150", "不认识", () -> judged(st, false)), "jno"))); main.addView(after);
        Play.frame(main, "这个字认识吗？", "这个字认识吗？", null);
    }
    private static void judged(Step st, boolean ok) { Sess s = Sess.cur; if (s == null || s.step() != st || st.done) return; s.judge(st, ok); if (ok) { App.fx.boom(card, false); Sfx.play("ok"); Play.mood("joy", "认识！"); App.fx.starsTo(card, Play.stars, 1, Play::bumpStars); } else Sfx.play("click"); Play.updHud(); App.later(Play::next, ok ? 500 : 250); }
}
