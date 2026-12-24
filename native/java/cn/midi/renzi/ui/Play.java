package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;
import android.widget.FrameLayout;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Rest;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.List;

/** 一次任务的流程和外框：倒计时、上面的航线进度、下面的米迪和话框、下一题、结束。每种题的画面在别的文件里。 */
final class Play {
    private Play() { }
    static final String[] PRAISE = {"太棒了！", "打中啦！", "真厉害！", "好眼力！", "你记住了！", "完美！"}, VPRAISE = {"太棒了", "打中啦", "真厉害", "好眼力", "你真棒"};
    static Art.Midi midi; static Txt bub, stars; static Box foot; private static Home.Fuel bar; private static View barV;
    static Step cur() { return Sess.cur == null ? null : Sess.cur.step(); }

    /* ---------- 开始 ---------- */
    static void daily() { Sess s = Sess.daily(); if (s == null) { App.toast("现在没有要点亮的星星"); Home.show(); return; } countdown(() -> { App.space.scene("session"); step(); }); }
    static void go(Sess s) { App.space.scene("session"); App.space.warp(600, .8f); Sfx.play("warp"); step(); }
    static void extra() { Core.Extra x = extraPlan(); if (x == null) { App.toast(extraLeft() > 0 ? "现在没有新星星了" : "今天学得够多啦，明天再来！"); Home.show(); return; } go(Sess.extra(x)); }
    static void free() { Sess s = Sess.free(); if (s == null) { App.toast("还没有点亮的星星"); return; } boolean full = Reward.practiceLeft() == 0; go(s); if (full) App.toast("今天练习的星星拿满啦，还可以接着练"); }
    static void rescue() { Sess s = Sess.rescue(); if (s == null) { App.toast("星星都亮着呢，不用救"); Sky.show(); return; } go(s); }
    static void place() { Sess s = Sess.place(); if (s == null) { App.toast("没有需要摸底的字"); Home.show(); return; } go(s); }
    static void test(String kind) { Sess s = Sess.test(kind); if (s == null) { App.toast("字太少，还不能测"); return; } go(s); }
    static void level() { go(Sess.level0()); }
    static void dict(String scope) { Sess s = Sess.dict(scope); if (s == null) { App.toast("这里还没有要写的字"); return; } go(s); }

    /** 3、2、1、出发！火箭飞走 */
    private static void countdown(final Runnable cb) {
        App.clear(); final FrameLayout f = new FrameLayout(ctx); final String[] q = {"3", "2", "1", "出发！"}; App.show("session", f, () -> { }); App.space.mode("center");
        for (int i = 0; i < 4; i++) { final int k = i; App.later(() -> { f.removeAllViews(); Txt t = text(q[k], "f" + n(k == 3 ? Math.min(W * .2, 120) : Math.min(W * .4, 220)) + " fw9 c#FFD23F tc one tsh6#7A2E3B"); f.addView(t, new FrameLayout.LayoutParams(-2, -2, android.view.Gravity.CENTER)); pop(t); Sfx.play(k < 3 ? "beep" : "go"); if (k == 3) { Sfx.play("launch"); App.space.mode("launch"); App.space.warp(1300, 1); } }, i * 560); }
        App.later(cb, 3 * 560 + 900);
    }

    /* ---------- 一步 ---------- */
    static void step() {
        App.clear(); final Sess s = Sess.cur; if (s == null) { Home.show(); return; } Step st = s.step(); if (st == null) { End.show(); return; } s.prep(st);
        switch (st.k) {
            case "learn": Learn.show(st); break; case "dict": DictUi.show(st); break; case "sent": SentUi.show(st); break; case "word": Games.word(st); break; case "judge": Quiz.judge(st); break;
            default: if (st.t.equals("pz")) Games.pin(st); else Quiz.show(st);
        }
    }
    static void next() {
        App.clear(); final Sess s = Sess.cur; if (s == null) return; s.advance(); if (s.i < s.steps.size()) { if (Rest.gate(Play::step)) return; if (tired()) return; if (!s.mode.equals("place")) App.space.warp(320, .45f); } step();
    }
    /** 孩子累了：就在这一题的画面上说一声，过几秒回首页 */
    private static boolean tired() {
        boolean was = Sess.cur.ending; if (!Sess.cur.tiredStop()) return false; if (was) return true; mood("happy", "我们休息一下吧！<br><small>做完的都记住啦</small>"); View c = App.find("cover"); if (c != null) { c.setClickable(true); c.setVisibility(View.VISIBLE); }
        Voice.say("米迪有点累了，你是不是也累了？我们休息一下吧，做完的都记住了，等会儿再来。"); App.later(() -> { Home.tired = true; quit(); }, 4500); return true;
    }
    static void quit() { Sess.quit(); Home.show(); }

    /* ---------- 外框 ---------- */
    /** main 中间的内容 · bubble 米迪说的（画面）· voice 米迪说的（读音）· right 右下角的按钮 */
    static void frame(View main, String bubble, String voice, View right) { frame(main, bubble, voice, right, "happy"); }
    static void frame(View main, String bubble, String voice, View right, String mood) {
        Sess.cur.say = voice; boolean low = land && H <= 760; float mw = low ? 96 : clamp(84, W * .14, 124), bf = clamp(18, W * .032, land ? 24 : 26), mb = low ? 50 : clamp(40, W * .07, 60);
        midi = Art.midi(mood, "w" + n(mw) + " noshr"); Runnable again = () -> { if (Sess.cur != null) Voice.say(Sess.cur.say); }; on(say(midi, "点米迪，再听一遍"), again);
        bub = text(bubble, "f" + n(bf) + " fw9 c#151A4F lh1.35 bg#fff r20 p12,16 sh6#C9CFF5 mb" + n(mb) + " mxw" + n(Math.min(W * .52, 360)) + " sm" + n(bf * .68) + "#5A63B8"); bub.setTag("bbub");
        foot = row("ie jb g12 p" + (low ? "4" : "8") + ",0 pb" + (low ? 10 : 16), row("ie g10", midi, bub), right);
        Box body = col("jc ic mnh0 g" + (phone && H <= 700 ? 12 : land ? 14 : 22) + " p" + (land ? "8" : "18") + ",0", main); View cover = gap("w* h*"); cover.setTag("cover"); cover.setVisibility(View.GONE);
        App.show("session", box("over", St.apply(col("ix p" + (low ? 10 : 14) + ",18 pb0", hud(), scroll(body, "f1 m0,-18 p0,18"), foot), "w* h*"), cover), Play::step);
    }
    /** 右下角的大箭头；skip 是灰一点、小一点的“跳过” */
    static View arrow(boolean skip, Runnable r) { boolean low = land && H <= 760; float s = low ? 112 : clamp(110, W * .17, 150); Box b = row("jc noshr w" + n(s) + " h" + n(s) + " r" + n(s) + " b" + (low ? 5 : 6) + "#fff " + (skip ? "bg#5A63B8 sh8#3B44A0" : "bg#FF6B6B sh" + (low ? 7 : 10) + "#B83E4E"), pic(Art.NEXT, "w" + n(s * .48))); if (skip) { b.setScaleX(.8f); b.setScaleY(.8f); b.setPivotX(px(s)); b.setPivotY(px(s)); b.setAlpha(.8f); } return id(on(say(b, skip ? "跳过" : "下一步"), r), "nextb"); }
    /** 做完了：“跳过”变成正常的箭头 */
    static void unskip(Runnable r) { View o = App.find("nextb"); if (o == null || foot == null) return; int i = foot.indexOfChild(o); if (i < 0) return; foot.removeViewAt(i); foot.addView(arrow(false, r), i); }
    static void addArrow(Runnable r) { if (App.find("nextb") == null && foot != null) foot.addView(arrow(false, r)); }

    private static Box hud() {
        Sess s = Sess.cur; int sn = s.station(); float hb = phone ? 48 : 60; Box home = row("jc noshr w" + n(hb) + " h" + n(hb) + " r" + n(hb) + " bg#232A6E b3#3B44A0", pic(Art.HOME, "w" + n(hb * .46)).tint(0xFF9AA3E0)); id(on(say(home, "回基地"), Play::quit), "quit"); View mid;
        if (sn >= 0) {
            String[] nm = s.five ? new String[]{"认新字", "打陨石", "读一读", "写一写", "开宝箱"} : new String[]{"认新字", "打陨石", "读一读", "开宝箱"}, ic = s.five ? new String[]{"starW", "rock", "mic", "pen", "chest"} : new String[]{"starW", "rock", "mic", "chest"}; Box r = row("f1 g" + (phone ? 3 : 6)); r.setContentDescription("第 " + (sn + 1) + " 站：" + nm[sn]); int same = 0, idx = 0; for (Step x : s.steps) if (Sess.stationOf(x) == sn) { if (x == s.step()) idx = same; same++; }
            for (int i = 0; i < nm.length; i++) {
                if (i > 0) r.addView(new Dash()); boolean nw = i == sn, dn = i < sn; float q = phone ? (nw ? 40 : 30) : (nw ? 54 : 42); r.addView(row("jc noshr w" + n(q) + " h" + n(q) + " r" + (i == nm.length - 1 ? "12" : n(q)) + " " + (dn ? "bg#3DDC97 b" + (phone ? 2 : 3) + "#fff" : nw ? "bg#FFD23F b" + (phone ? 3 : 4) + "#fff glow18#FFD23FB3" : "bg#2C3488 b" + (phone ? 2 : 3) + "#5A63B8"), Art.pic(dn ? "ico.check" : "ico." + ic[i], "w" + n(q * .6))));
                if (nw && !phone) { Box d = box("wrap g5 noshr mxw" + n(W * (land ? .26 : .2))); for (int j = 0; j < same; j++) d.addView(gap("w14 h14 r7 " + (j < idx ? "bg#FFD23F" : j == idx ? "bg#FFD23F ring4#FFD23F59" : "bg#3B44A0"))); r.addView(d); }
            }
            mid = r; barV = null;
        } else { final Bar b = new Bar((float) s.i / Math.max(1, s.steps.size())); barV = b; mid = St.apply(b, "f1 h14"); }
        stars = text("" + Reward.starsLeft(), "f" + (phone ? 22 : 30) + " fw9 one"); stars.setTag("scount"); return row("g" + (phone ? 8 : 14), home, mid, row("g6 noshr", Art.pic("ico.star", "w" + (phone ? 24 : 32)), stars));
    }
    static final class Dash extends View { private final android.graphics.Paint p = new android.graphics.Paint(1); Dash() { super(ctx); St.apply(this, "f1 h5 mnw8"); p.setColor(0xFF3B44A0); } @Override protected void onDraw(android.graphics.Canvas c) { for (float x = 0; x < getWidth(); x += px(14)) c.drawRoundRect(x, 0, Math.min(getWidth(), x + px(8)), getHeight(), px(2), px(2), p); } }
    static final class Bar extends View { float f; private final android.graphics.Paint p = new android.graphics.Paint(1); Bar(float f) { super(ctx); this.f = f; } void to(float t) { android.animation.ValueAnimator a = android.animation.ValueAnimator.ofFloat(f, t); a.setDuration(400); a.addUpdateListener(v -> { f = (Float) v.getAnimatedValue(); invalidate(); }); a.start(); } @Override protected void onDraw(android.graphics.Canvas c) { float h = getHeight(), w = getWidth(); p.setColor(0xFF232A6E); c.drawRoundRect(0, 0, w, h, h / 2, h / 2, p); if (f > 0) { p.setColor(0xFFFFD23F); c.drawRoundRect(0, 0, Math.max(h, w * f), h, h / 2, h / 2, p); } } }
    static void updHud() { if (stars != null) stars.html("" + Reward.starsLeft()); if (barV instanceof Bar) ((Bar) barV).to((float) (Sess.cur.i + 1) / Math.max(1, Sess.cur.steps.size())); }

    /* ---------- 米迪的反应、星星飞过去 ---------- */
    static void mood(String m, String t) { if (midi != null) midi.mood(m); if (t != null && bub != null) { bub.setVisibility(View.VISIBLE); bub.html(t); } }
    static void bumpStars() { if (stars != null) bump(stars); }
    /** 从 v 炸开，n 颗星飞到右上角 */
    static void win(View v, int n) { App.fx.boom(v, true); App.fx.starsTo(v, stars, n, Play::bumpStars); }
    static String praise() { return U.pick(PRAISE); } static String vpraise() { return U.pick(VPRAISE); }
    /** 词里把这个字标出来 */
    static String hl(String w, String c) { StringBuilder b = new StringBuilder(); for (String x : U.chars(w)) b.append(x.equals(c) ? "<em>" + x + "</em>" : x); return b.toString(); }
}
