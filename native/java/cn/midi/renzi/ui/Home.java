package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Rest;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 太空基地（首页）：今日航线、出发、底部四个按钮；还有“谁在学习”。对应 src/ui.js 的 showHome。 */
final class Home {
    private Home() { }
    static final String[] KC = {"#FF8FB1", "#4CC9F0", "#3DDC97", "#FFB347", "#B79CFF", "#FF6B6B"};
    /** 刚因为累了停下 */
    static boolean tired; static String say = "";

    static Txt ava(Obj k, int size) { float b = size >= 60 ? 4 : 3; String nm = k.isTrue("name") ? U.chars(k.str("name")).get(0) : "米"; return text(nm, "w" + size + " h" + size + " noshr r" + size + " b" + n(b) + "#fff bg" + KC[k.i("color") % KC.length] + " f" + n(size * .47) + " fw9 c#151A4F tc one"); }

    static void show() {
        App.clear(); Sess.cur = null; if (!S.isTrue("onboarded")) { Welcome.show(); return; } if (Rest.gate(Home::show)) return;
        App.space.scene("home"); Plan p = plan(); String t = U.today(); boolean done = S.str("lastDone").equals(t); List<Step> ds = DictL.dailyDictSteps(p.nw); boolean five = !ds.isEmpty(); int tot = five ? 5 : 4, state = 0, work = p.work(); String nm = S.str("name"), pre = nm.isEmpty() ? "" : nm + "，", mood = "happy", act = "", label = "", sub = "";
        boolean graced = !done && S.isTrue("lastDone") && S.i("streak") >= 2 && U.diffDays(S.str("lastDone"), t) == 2 && Reward.graceOK(null);   // 昨天没来，用掉每周一次的“漏一天”
        if (!done && (work > 0 || !p.nw.isEmpty() || (p.part && five))) {
            say = p.part ? pre + "刚才做完的都记住啦，我们接着飞！" + (p.nw.isEmpty() ? "" : "还有 " + p.nw.size() + " 颗新星星。") : pre + (p.review ? "今天是复习日！不学新字，把学过的星星擦亮一遍。" : !p.nw.isEmpty() ? "今天有 " + p.nw.size() + " 颗新星星等你点亮！" : "今天有 " + work + " 颗星星要去救一救！");
            state = !p.nw.isEmpty() ? 0 : work > 0 ? 1 : 3; act = "start"; label = "出发"; sub = "大约 " + dayMinutes(p, ds.size()) + " 分钟 · " + (p.review ? "复习日" : tot + " 站");
        } else if (!done) {
            Extra xp = extraPlan(); mood = "wow";
            if (xp != null && xp.ahead != null) { say = "这一课的字都点亮啦！想不想提前去下一课探险？"; act = "extra"; label = "提前探险"; sub = xp.ahead.name + " · " + xp.nw.size() + " 个新字"; } else { say = "学过的字都点亮啦！请爸爸妈妈在家长区把课本进度往后调一调。"; act = learnedList().isEmpty() ? "" : "free"; label = "打陨石"; }
        } else { mood = "joy"; state = tot; say = "今天的航线完成啦！" + pre + "你真棒！明天见！"; act = learnedList().isEmpty() ? "" : "free"; label = "再玩一会"; }
        if (graced && !say.isEmpty()) say = "昨天没来也没关系，火苗还在！" + say; boolean tr = tired; tired = false;
        if (tr) { mood = "happy"; say = pre + "刚才累了吧？先休息一下，喝口水，等会儿再来" + (done ? "玩！" : "接着飞！"); if (done) act = ""; }
        Extra xp0 = done && !tr ? extraPlan() : null; String off = !done && p.nw.isEmpty() && work > 0 && dayDone().i("n") == 0 ? (p.review ? "rv" : "none") : "";

        Box hero = hero(mood), route = route(state, five, off), go = col("ic g" + (phone || land ? 6 : 14) + " sc"), more = box("wrap g10 jc");
        if (!act.isEmpty()) { go.addView(goBtn(act, label)); if (!sub.isEmpty()) go.addView(text(sub, "f" + (phone ? 15 : 18) + " fw7 c#9AA3E0 mt" + (land ? 6 : 4))); }
        if (xp0 != null) more.addView(id(btn("mint", xp0.ahead != null ? "提前探险：" + xp0.ahead.name : "还想学？再点亮 " + xp0.nw.size() + " 颗新星星", Play::extra), "extra"));
        if (done && !tr && Sess.levelDue()) more.addView(id(btn("ghost", Art.pic("ico.rocket2", "w24"), "我认识多少字？", Play::level), "lvgo"));
        Box main; if (land) main = col("g8 mxw1180 sc w* p10,22 pb14", top(), row("g30 f1 ix", col("f1 g8", hero, gap("f1"), go, more.getChildCount() > 0 ? more : null, gap("f1")), col("f1 jc", route)), dock());
        else if (phone) main = col("g6 p10,22 pb14", top(), hero, gap("f1"), route, gap("f1"), go, more.getChildCount() > 0 ? more : null, gap("f1"), dock());
        else main = col("g10 mxw760 sc w* p18,22 pb24", top(), hero, route, go, more.getChildCount() > 0 ? more : null, gap("f1"), dock());
        App.show("home", scroll(col("", St.apply(main, "f1")), ""), Home::show); App.say(say, 600);
    }

    private static Box top() {
        int sk = streakNow(); boolean sm = W <= 430; View av = ava(S, sm ? 50 : 60); Box who = box("over", av); if (kids().size() > 1) who.addView(text("⇄", "w26 h26 r13 bg#151A4F b2#fff f15 fw9 c#fff tc one at90,88"));
        Box me = row("g" + (sm ? 6 : phone ? 8 : 12), id(on(say(who, "换一个小朋友"), Who::show), "who"), id(on(say(pill("ico.star", "" + Reward.starsLeft(), "#232A6E", "#3B44A0", "#fff", sm ? 19 : phone ? 22 : 30), "外星朋友与宝箱装扮"), () -> Badges.show("friends")), "friends"));
        if (sk >= 1) me.addView(say(pill("ico.fire", sk + "天", "#2C2254", "#FF7A3D", "#FFD23F", sm ? 15 : phone ? 17 : 22), "连续打卡 " + sk + " 天")); View w = wish(); if (w != null) me.addView(w);
        Box pb = row("g6 noshr r14 b2#3B44A0 mnh" + (sm ? 40 : 44) + " p" + (sm ? "6,10" : "8,14"), Art.pic("ico.lock", "w" + (sm ? 15 : 18)).tint(0xFF9AA3E0), sm && w != null ? null : text("家长", "f" + (sm ? 15 : 16) + " fw7 c#9AA3E0 one"));
        Box px = box("over", pb); if (syncDue()) px.addView(gap("w12 h12 r6 bg#FF5D73 ring2#151A4F at88,20")); return row("jb g8", me, id(on(say(px, "家长区"), Parent::enter), "parent"));
    }
    private static Box pill(String ic, String t, String bg, String line, String col, int f) { return row("g" + (f < 20 ? 3 : 7) + " noshr r99 bg" + bg + " b" + (f < 20 ? 2 : 3) + line + " p" + (f < 20 ? "4,10" : "6,16") + " pl" + (f < 20 ? 6 : 10), Art.pic(ic, "w" + n(f * 1.08)), text(t, "f" + f + " fw9 c" + col + " one lh1.25")); }
    private static View wish() {
        if (Reward.wishes().isEmpty()) return null; Obj w = Reward.goal(); float s = phone ? 24 : 34, f = phone ? 12 : 16; boolean txt = W > 400; Box b;
        if (w == null) b = row("g6", Art.pic("wish.gift", "w" + n(s)), txt ? text("心愿", "f" + n(f) + " fw9 c#fff one") : null);
        else { int left = Reward.starsLeft(), cost = w.i("cost"); boolean ok = left >= cost; String c = ok ? "#3DDC97" : "#FFD23F"; b = row("g6", Art.pic(Art.has("wish." + w.str("ic")) ? "wish." + w.str("ic") : "wish.gift", "w" + n(s)), bar(phone ? 30 : 56, phone ? 8 : 10, cost > 0 ? (float) left / cost : 1, c, "#151A4F"), txt ? text(ok ? "能换啦" : "差 " + (cost - left), "f" + n(f) + " fw9 one c" + c) : null); say(b, ok ? "星星够了，可以换" + w.str("name") : "再得 " + (cost - left) + " 颗星星，就能换" + w.str("name")); if (ok) pulse(b, 1.05f, 1600); }
        St.apply(b, "noshr r99 bg#232A6E b" + (phone ? 2 : 3) + (w != null && Reward.starsLeft() >= w.i("cost") ? "#3DDC97" : "#3B44A0") + (phone ? " p3,8 pl4 mnh40" : " p4,14 pl6 mnh48")); return id(on(b, Wish::show), "wish");
    }
    /** 进度条 */
    static Box bar(double w, double h, float f, String c, String bg) { f = Math.max(0, Math.min(1, f)); return box("over ss jc js w" + n(w) + " h" + n(h) + " r99 bg" + bg, gap("h* r99 w" + n(Math.max(f > 0 ? h : 0, w * f)) + " bg" + c)); }

    private static Box hero(String mood) {
        float mw = land && H <= 760 ? Math.min(W * .3f, 150) : phone ? Math.min(W * .25f, 120) : Math.min(W * .3f, 200), f = land ? 25 : phone ? clamp(17, W * .048, 22) : clamp(22, W * .042, 32), mb = land ? 26 : phone ? 24 : Math.max(40, W * .08f);
        Box bub = col("r" + (phone ? 20 : 26) + " bg#fff sh8#C9CFF5 f1 " + (land ? "p12,20" : phone ? "p12,14" : "p18,22"), text(say, "f" + n(f) + " fw9 c#151A4F lh1.32"), row("g6 mt" + (land || phone ? 4 : 8) + " ss", Art.pic("spk", "w20").tint(0xFF5A63B8), text("点米迪，再听一遍", "f" + (phone ? 13 : 16) + " fw7 c#5A63B8")));
        Runnable again = () -> Voice.say(say); return id(row("ie g0 mt" + (land || phone ? 0 : 6), id(on(say(Art.midi(mood, "w" + n(mw) + " noshr"), "点米迪，再听一遍"), again), "midi"), box("se noshr mb" + n(mb + 24), pic("<svg viewBox=\"0 0 20 26\"><path d=\"M20 0L0 13L20 26z\" fill=\"#fff\"/></svg>", "w18 h24 mr" + "-2")), on(St.apply(bub, "mb" + n(mb)), again)), "hsay");
    }
    private static Box goBtn(String act, String label) {
        float f = phone ? clamp(30, W * .08, 42) : clamp(34, W * .09, 52), h = phone ? clamp(72, H * .11, 96) : land && H < 640 ? 104 : 120; Runnable r = act.equals("start") ? Play::daily : act.equals("extra") ? Play::extra : Play::free;
        return id(on(say(row("jc g14 mnw" + (phone ? 210 : 260) + " h" + n(h) + " p0,44 r60 b" + (phone ? 5 : 6) + "#fff bg#FF6B6B sh10#B83E4E glow50#FF6B6B73", Art.pic("ico.play", "w" + (phone ? 36 : 48)), text(label, "f" + n(f) + " fw9 c#fff one")), label), r), "gobtn");
    }

    /* ---------- 今日航线 ---------- */
    private static Box route(int state, boolean five, String off) {
        String[] nm = five ? new String[]{"认新字", "打陨石", "读一读", "写一写", "开宝箱"} : new String[]{"认新字", "打陨石", "读一读", "开宝箱"}, ic = five ? new String[]{"starW", "rock", "mic", "pen", "chest"} : new String[]{"starW", "rock", "mic", "chest"}; float[][] at = five ? new float[][]{{9, 72}, {30, 38}, {51, 74}, {72, 38}, {91, 26}} : new float[][]{{11, 72}, {40, 46}, {66, 74}, {89, 32}};
        float w = land ? Math.min(1180, W) / 2 - 37 : Math.min(760, W) - 44, s = five ? clamp(58, W * .105, land ? 80 : 88) : clamp(66, W * .12, land ? 84 : 96), f = clamp(15, W * .026, 22); int tot = nm.length;
        Pic path = pic("<svg viewBox=\"0 0 720 300\"><path d=\"" + (five ? "M65 216 C 135 95, 185 95, 216 114 S 315 240, 367 222 S 470 105, 518 114 S 610 65, 655 78" : "M70 220 C 170 100, 250 100, 290 170 S 430 270, 490 150 S 610 50, 650 90") + "\" fill=\"none\" stroke=\"#3B44A0\" stroke-width=\"10\" stroke-linecap=\"round\" stroke-dasharray=\"2 22\"/></svg>", "w* h*"); path.fill = true;
        Box b = box("over w" + n(w) + " h" + n(w / 2.4f) + " sc", path); b.setContentDescription("今日航线");
        for (int i = 0; i < tot; i++) {
            boolean o = i == 0 && !off.isEmpty(), dn = !o && i < state, now = !o && i == state; String look = dn ? "bg#3DDC97 b5#fff" : now ? "bg#FFD23F b5#fff ring10#FFD23F4D glow40#FFD23FB3" : "bg#2C3488 b5#5A63B8";
            Box ball = row("jc w" + n(s) + " h" + n(s) + " r" + (i == tot - 1 ? "24" : n(s)) + " " + look, Art.pic(dn ? "ico.check" : "ico." + ic[i], "w" + n(s * .52))); if (now) pulse(ball, 1.07f, 1600);
            Box st = col("ic g4 at" + n(at[i][0]) + "," + n(at[i][1]), ball, text(o ? (off.equals("rv") ? "复习日" : "没有新字") : nm[i], "f" + n(f) + " fw7 one c" + (now ? "#fff" : "#C9CFF5"))); if (o) st.setAlpha(.5f); b.addView(st);
        }
        if (state < tot) { float r = clamp(44, W * .08, 64); Pic k = Art.pic("rocket." + (S.isTrue("paint") && Art.has("rocket." + S.str("paint")) ? S.str("paint") : ""), "w" + n(r) + " at" + n(at[state][0]) + "," + n(at[state][1]) + " ml" + n(r * .4) + " mt" + n(-r * .7 - (f + 8) / 2 * .5)); k.setRotation(30); floaty(k, 6, 0, 2200, 0); b.addView(k); }
        return b;
    }
    private static Box dock() {
        int nb = badgeCount(); Box d = box("grid4 g" + (phone ? 8 : 12) + " pt" + (phone || land ? 6 : 14));
        d.addView(tile("map", "ico.sky", "我的星空", Sky::show)); d.addView(tile("testpick", "ico.quiz", "小测验", Tests::pick)); d.addView(tile("dictpick", "ico.pen", "听写", DictUi::pick)); d.addView(tile("badges", "ico.medal", "奖章 " + nb, () -> Badges.show("medals"))); return d;
    }
    private static View tile(String tag, String ic, String name, Runnable r) {
        float h = phone ? clamp(88, H * .12, 112) : land ? 100 : 140, i = phone ? clamp(34, W * .09, 46) : land ? 44 : 60, f = phone ? 13 : clamp(15, W * .029, 24); Box b = col("jc ic g" + (land ? 2 : phone ? 4 : 6) + " h" + n(h) + " r" + (phone ? 22 : 30) + " bg#232A6E b4#3B44A0", Art.pic(ic, "w" + n(i)), text(name, "f" + n(f) + " fw7 one")); on(say(b, name), r); id(b, tag);
        if (!tag.equals("badges")) return b; final int pct = fuelPct(); Box o = box("over", St.apply(b, "w*")); Fuel fu = new Fuel(pct / 100f); o.addView(St.apply(fu, "w* h12 ml18 mr18 se mb-10")); return o;
    }
    /** 离下一个外星朋友还差多少：奖章按钮底下的油箱 */
    static final class Fuel extends View { final float f; private final android.graphics.Paint p = new android.graphics.Paint(1); Fuel(float f) { super(ctx); this.f = f; } @Override protected void onDraw(android.graphics.Canvas c) { float w = getWidth(), h = getHeight(), b = px(2); p.setColor(0xFF3B44A0); c.drawRoundRect(0, 0, w, h, h / 2, h / 2, p); p.setColor(0xFF151A4F); c.drawRoundRect(b, b, w - b, h - b, h / 2, h / 2, p); if (f > 0) { p.setColor(0xFFFFD23F); c.drawRoundRect(b, b, Math.max(h, (w - b) * f), h - b, h / 2, h / 2, p); } } }
}
