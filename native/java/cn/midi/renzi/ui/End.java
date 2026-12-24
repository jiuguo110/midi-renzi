package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Sent;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.U;

import java.util.List;

/** 做完了：开宝箱、点亮了哪些字、考考爸爸妈妈、新朋友的燃料，识字量测试的火箭高度。 */
final class End {
    private End() { }
    private static Sess of; private static Sess.End e; private static boolean open; private static Box prize; private static View chest;

    static void show() {
        App.clear(); Sess s = Sess.cur; if (s == null) { Home.show(); return; } boolean first = of != s || e == null; if (first) { of = s; open = false; e = s.mode.equals("level") ? s.finishLevel() : s.finish(); }   // 转屏重画时不再算一遍
        App.space.scene("done"); if (first && !s.mode.equals("daily")) { App.fx.confetti(); Sfx.play("win"); } if (s.mode.equals("level")) level(s, first); else done(s, first);
    }
    private static Box ach(String ic, String t, String sub, String st, String c, View btn) { return row("g14 r22 p12,16 b3" + st + " w" + n(Math.min(W * .94f, 540)), ic.equals("ico.check") ? row("jc noshr w40 h40 r40 bg#3DDC97", Art.pic(ic, "w28")) : Art.pic(ic, "w40"), col("f1 g2", text(t, "f19 fw8 c" + c), text(sub, "f14 c#C9CFF5")), btn); }

    private static void done(final Sess s, boolean first) {
        final boolean daily = s.mode.equals("daily"), low = land && H <= 760; Play.stars = null; Box m = box((land ? "wrap jc ic" : "col ic") + " g" + (land ? "12,28" : "16")); String full = land ? " w*" : "";
        m.addView(text(e.title, "f" + n(low ? 44 : clamp(34, W * .07, 60)) + " fw9 c#FFD23F tc" + full)); m.addView(row("jc g6" + full, Art.pic("ico.star", "w" + (low ? 32 : 38)), text("+" + s.stars, "f" + (low ? 30 : 36) + " fw9 one")));
        prize = col("ic"); chest = null; if (daily) { m.addView(chest = chestV(s)); m.addView(prize); if (open) prizeV(s); }
        Box a = col("ic g10"); if (e.rankUp != null) a.addView(ach("ico.medal", "恭喜晋升「" + e.rankUp + "」！", "已经认识 " + knownCount() + " 个汉字啦", "#FFD23F bg#36295A", "#FFD23F", null));
        for (final List<Lib.Lesson> u : e.units) { final Lib.Story so = Sent.storyOf(u.get(0).book, u.get(0).unit); if (so != null) a.addView(ach("book", "新故事：《" + so.title + "》", u.get(0).unit + "的字都认识了，自己读一读！", "#FFD23F bg#232A6E", "#FFD23F", id(btn("go|mnh52", "去读", () -> { Sess.cur = null; StoryUi.story(so.id, "home"); }), "storyopen"))); }
        for (List<Lib.Lesson> u : e.units) a.addView(ach("ico.sky", u.get(0).bookName + " · " + u.get(0).unit + " 通关！", "这一整个单元的星星全都点亮啦", "#B28DFF bg#2B205E", "#FFE27A", null)); for (Lib.Lesson L : e.lessons) a.addView(ach("ico.sky", "点亮新星座：" + L.bookName + " · " + L.name, "这一课的字全都认识啦", "#FFD23F bg#232A6E", "#FFD23F", null));
        if (e.bookCert != null) { String nm = ""; for (Core.Badge b : e.badges) if (b.id.equals("b" + e.bookCert)) nm = b.name; a.addView(ach("ico.medal", "得到一张奖状！", nm + "，请爸爸妈妈保存下来打印", "#FFD23F bg#36295A", "#FFD23F", btn("go", "看奖状", () -> Cert.show("book", e.bookCert)))); }
        if (!e.conquered.isEmpty()) { StringBuilder q = new StringBuilder(); for (String c : e.conquered) q.append("「").append(c).append("」"); a.addView(ach("ico.check", "收服难字：" + q, "以前难住过你，今天一下就认出来啦！", "#3DDC97 bg#1A3550", "#3DDC97", null)); } if (a.getChildCount() > 0) m.addView(a);
        if (e.dr != null) { m.addView(line(e.lit.isEmpty() ? "写字有点难，多练练就会！" : "这些字你都会写啦！", false, full)); if (!e.lit.isEmpty()) m.addView(lit()); if (!e.dr.wrong.isEmpty()) m.addView(line("“" + U.join(e.dr.wrong, "") + "”还要再练练，米迪过几天再来听写。", true, full)); }
        else { if (e.tr != null) m.addView(line(e.lit.isEmpty() ? "这次的字有点难，没关系！" : "这些字你都认出来啦！", false, full)); if (!e.lit.isEmpty()) m.addView(lit()); }
        if (e.tr != null) { if (!e.tr.known.isEmpty()) m.addView(line("还有 " + e.tr.known.size() + " 个没学过的字你也认识，直接点亮成星星啦！", true, full)); if (!e.tr.weak.isEmpty()) m.addView(line(e.tr.weak.size() + " 个字还要再练练，米迪会让它们早点再来找你。", true, full)); }
        if (e.parentChar != null) m.addView(askParent(e.parentChar)); if (e.newVis >= 0) m.addView(fuel(e.newVis, "新朋友「" + ALIEN_NAMES[e.newVis] + "」来做客啦！", 100)); else if (e.nextVis >= 0) m.addView(fuel(e.nextVis, "再得 " + (ALIEN_THR[e.nextVis] - S.i("stars")) + " 颗星星，「" + ALIEN_NAMES[e.nextVis] + "」就来做客", e.fuel));
        for (Core.Badge b : e.badges) m.addView(row("g14 r20 bg#FFD54A1F b1#FFD54A73 p10,20", Art.pic("medal." + b.id + ".1", "w54"), col("g2 mxw" + n(Math.min(W - 150, 420)), text("获得新奖章：" + b.name, "f19 fw8"), text(b.desc, "f14 c#9AA3E0")))); if (s.mode.equals("rescue")) m.addView(line(e.left > 0 ? "还有 " + e.left + " 颗快熄灭的星星" : "星空全都亮起来啦！", true, full));
        Box more = null; if (e.left > 0) more = id(btn("mint big|mnh88", "再救 " + Math.min(e.left, Sess.RESCUE_N) + " 颗", Play::rescue), "again"); else if (e.morePlace) more = id(btn("mint big", "再摸底 20 个", Play::place), "again"); else if (e.more != null) more = id(btn("mint big", e.more.ahead != null ? "继续探险：" + e.more.ahead.name : "再点亮 " + e.more.nw.size() + " 颗", Play::extra), "again"); boolean below = land && W >= 900; if (more != null && !below) m.addView(row("jc" + full, more));   // 横屏高度不够：按钮放到最下面一排，不用往上滑就点得到
        frame(m, below ? more : null, daily && !open ? "点一点宝箱！" : (S.str("name").isEmpty() ? "你" : S.str("name")) + "真棒！"); if (first) App.say(e.say, 500); if (daily && !open) App.later(() -> openChest(s), 6000);
    }
    private static View line(String t, boolean small, String st) { return text(t, small ? "f16 fw6 c#C9CFF5 tc" + st : "f20 fw8 tc" + st); }
    private static View lit() { int s = phone ? 60 : land ? 64 : 84; Box b = box("wrap jc g12 mxw640"); for (final String c : e.lit) b.addView(on(say(text(c, "w" + s + " h" + s + " r" + s + " noshr bg#FFD23F b4#fff glow24#FFD23F99 f" + (phone ? 38 : land ? 40 : 52) + " c#151A4F tc one lh1"), c), () -> Voice.sayChar(c))); return b; }
    private static View fuel(int i, String t, int pct) { return row("g16 r28 bg#232A6E b3#3B44A0 p14,20 w" + n(Math.min(W - 60, 600)), Art.pic("alien." + i, "w84 h84"), col("ix f1 g10", text(t, "f" + n(clamp(18, W * .032, 24)) + " fw9"), St.apply(new Tank(pct), "h22"))); }
    static final class Tank extends View { private final int pct; private final Paint p = new Paint(1); Tank(int pct) { super(ctx); this.pct = pct; } @Override protected void onDraw(Canvas c) { float w = getWidth(), h = getHeight(), r = h / 2, b = px(3); p.setShader(null); p.setColor(0xFF3B44A0); c.drawRoundRect(0, 0, w, h, r, r, p); p.setColor(0xFF151A4F); c.drawRoundRect(b, b, w - b, h - b, r, r, p); float x = b + (w - 2 * b) * pct / 100f; if (pct <= 0) return; Path k = new Path(); k.addRoundRect(b, b, w - b, h - b, r, r, Path.Direction.CW); c.save(); c.clipPath(k); c.clipRect(b, b, x, h - b); p.setColor(0xFFFFD23F); c.drawRect(0, 0, w, h, p); p.setColor(0xFFFFE48A); p.setStrokeWidth(px(12)); for (float i = -h; i < w + h; i += px(34)) c.drawLine(i, h + px(6), i + h + px(12), -px(6), p); c.restore(); } }
    private static View askParent(final String c) {
        final Box r = col("is f1 g2", text("去考考爸爸妈妈！", "f22 fw9 c#151A4F"), text("问他们：这个字念什么？组个词？", "f16 c#5A63B8")); final Lib.Zi x = info(c); int q = land ? 72 : 96;
        r.addView(id(btn("mint|mnh48 mt6", Art.pic("spk", "w22").tint(0xFF05291F), "揭晓答案", () -> { r.removeViewAt(2); Txt t = text("", "f20 c#151A4F em#E0A800"); t.big = 1.3f; t.html("<em>" + x.py + "</em>" + (x.words.isEmpty() ? "" : " · " + U.join(U.head(x.words, 2), "、"))); t.setTag("qans"); r.addView(t); Voice.say(promptOf(c)); }), "qreveal"));
        return row("g16 r26 bg#FFF8E7 p14,20 w" + n(Math.min(W - 60, 600)), text(c, "noshr w" + q + " h" + q + " r22 bg#fff b4#FFD23F f" + (land ? 54 : 72) + " c#151A4F tc one lh1"), r);
    }
    private static void frame(View m, View more, String bubble) {
        boolean low = land && H <= 760; float mw = low ? 96 : clamp(84, W * .14, 124), s = low ? 112 : clamp(110, W * .17, 150); Play.midi = Art.midi("joy", "w" + n(mw) + " noshr"); on(say(Play.midi, "米迪"), () -> Voice.say(e.say)); Play.bub = text(bubble, "f" + n(clamp(18, W * .032, 26)) + " fw9 c#151A4F lh1.35 bg#fff r20 p12,16 sh6#C9CFF5 mb" + (low ? 50 : 56) + " mxw" + n(Math.min(W * .52, 360)) + " sm18#5A63B8"); Play.bub.setTag("bbub");
        View home = id(on(say(row("jc noshr w" + n(s) + " h" + n(s) + " r" + n(s) + " b" + (low ? 5 : 6) + "#fff bg#4CC9F0 sh" + (low ? 7 : 10) + "#2A8CB0", pic(Art.HOME, "w" + n(s * .48)).tint(-1)), "回基地"), () -> { Sess.cur = null; Home.show(); }), "home");
        App.show("done", St.apply(col("ix p" + (low ? 10 : 14) + ",18 pb0", scroll(col("jc ic p10,0", m), "f1"), row("ie jb g12 p4,0 pb" + (low ? 10 : 16), row("ie g10", Play.midi, Play.bub), more, home)), "w* h*"), End::show);
    }

    /* ---------- 宝箱 ---------- */
    private static View lid;
    private static Box chestV(final Sess s) {
        String svg = Art.s("chest"); int a = svg.indexOf("<g class=\"lid\">"), b = svg.indexOf("</g>", a) + 4; float w = land ? Math.min(H * .34f, 240) : Math.min(W * .6f, 300), h = w * .8f; lid = pic("<svg viewBox=\"0 0 150 120\">" + svg.substring(a, b) + "</svg>", "w" + n(w) + " h" + n(h));
        Box c = box("over noshr w" + n(w) + " h" + n(h), lid, pic("<svg viewBox=\"0 0 150 120\">" + svg.substring(b), "w" + n(w) + " h" + n(h))); lid.setPivotX(px(w * 20 / 150)); lid.setPivotY(px(h * 46 / 120)); if (open) lift(0); else floaty(c, 0, 4, 1800, 0); return id(on(say(c, "打开宝箱"), () -> openChest(s)), "chest");
    }
    private static void lift(int ms) { float k = lid.getLayoutParams().width / 150f; lid.animate().rotation(-24).translationX(-6 * k).translationY(-14 * k).setDuration(ms).setInterpolator(new android.view.animation.OvershootInterpolator()).start(); }
    private static void openChest(Sess s) {
        if (open || Sess.cur != s || s.prize == null || chest == null) return; open = true; lift(500); Sfx.play("win"); App.fx.confetti(); App.fx.boom(chest, true); String[] t = s.prize; Sess.wearPrize(t); prizeV(s); pop(prize); Play.mood("joy", "哇！是" + t[2] + "！<br><small>明天还有新惊喜</small>"); Voice.say("哇！是" + t[2] + "！");
    }
    private static void prizeV(Sess s) { String[] t = s.prize; prize.removeAllViews(); prize.addView(col("ic g6", Art.pic(t[1].equals("stars") ? "ico.star" : "t." + t[0], "w110 h110"), text(t[2], "f26 fw9 tc"), text(t[1].equals("hat") ? "米迪戴上啦！" : t[1].equals("paint") ? "火箭换上新涂装啦！" : t[1].equals("stars") ? "宝贝都收齐啦，送你星星攒着换心愿" : "收进宝箱收藏", "f17 c#C9CFF5 tc"))); }

    /* ---------- 识字量测试 ---------- */
    private static void level(Sess s, boolean first) {
        if (!land) App.space.aliens(false);   // 竖屏时高度尺在最左边，外星朋友会挡住刻度
        int nn = e.lvN; Box r = col("ix f1 g" + (phone && H <= 700 ? 8 : phone ? 10 : 16) + " mxw420"); Box c = col("is r30 bg#fff sh10#C9CFF5 p" + (phone ? "14,18" : "18,26"), text("你大约认识", "f" + (phone ? 15 : 18) + " fw7 c#5A63B8"), row("ie g8", text("" + nn, "f" + n(land ? Math.min(H * .13f, 96) : phone && H <= 700 ? 56 : clamp(64, W * .13, 104)) + " fw9 c#151A4F one lh1.05"), text("个字", "f" + (phone ? 24 : 34) + " fw9 c#151A4F one mb8"))); if (e.lvPrev >= 0 && nn > e.lvPrev) c.addView(text("比上次多了 " + (nn - e.lvPrev) + " 个", "f" + (phone ? 14 : 17) + " fw9 c#0D5A3C bg#D9F7EA r99 p6,16 mt8 one")); r.addView(c);
        if (e.lvPrev >= 0 && nn - e.lvPrev >= 50) r.addView(btn("go|sc", Art.pic("ico.medal", "w22"), "领奖状", () -> Cert.show("level", null))); r.addView(col("is g6 r24 bg#232A6E b3#3B44A0 p" + (phone ? "10,14" : "16,20"), text(e.title, "f" + (phone ? 19 : 22) + " fw9 c#FFD23F"), text(e.lvNext >= 0 ? "再认识 " + (Sess.LV_MARK_N[e.lvNext] - nn) + " 个字，就能飞到" + Sess.LV_MARK[e.lvNext] + "。" : "你已经飞到银河啦！", "f" + (phone ? 15 : 17) + " c#C9CFF5 lh1.5")));
        r.addView(row("g12", mini("" + s.answers, "这次测的字"), mini(e.lvMins + " 分钟", "用了多久"))); if (!e.badges.isEmpty()) { StringBuilder q = new StringBuilder(); for (Core.Badge b : e.badges) q.append(q.length() > 0 ? "、" : "").append(b.name); r.addView(row("g10 r20 bg#FFD54A1F b1#FFD54A73 p8,12", Art.pic("medal." + e.badges.get(0).id + ".1", "w34"), text("获得新奖章：" + q, "f" + (phone ? 14 : 16) + " fw8 f1"))); }
        float h = land ? Math.min(H * .72f, 520) : phone ? H <= 700 ? H * .44f : W * .34f * 2.73f : Math.min(W * .3f, 220) * 2.73f; frame(row("jc g" + (phone ? 10 : 24) + " w" + n(Math.min(W - 36, 720)), St.apply(new Rocket(nn), "noshr w" + n(h / 2.73f) + " h" + n(h)), r), null, "你认识 " + nn + " 个字啦！<br><small>下个月再来测</small>"); if (first) App.say(e.say, 500);
    }
    private static View mini(String a, String b) { return col("ic f1 r20 bg#232A6E b3#3B44A0 p10,12", text(a, "f" + (phone ? 20 : 26) + " fw9 one tc"), text(b, "f" + (phone ? 12 : 14) + " c#9AA3E0 one tc")); }
    /** 高度尺：底部 0 字，顶部 2900 字，按开平方拉开前面的刻度 */
    static final class Rocket extends View {
        private final int n; private final Paint p = new Paint(1); private final Svg rk = Svg.of("<svg viewBox=\"0 0 48 64\"><path d=\"M24 0c11 7 16 21 16 34l-6 13H14l-6-13C8 21 13 7 24 0z\" fill=\"#fff\" stroke=\"#151A4F\" stroke-width=\"2\"/><circle cx=\"24\" cy=\"22\" r=\"6.5\" fill=\"#4CC9F0\" stroke=\"#151A4F\" stroke-width=\"2\"/><path d=\"M14 40l-10 10 3-16M34 40l10 10-3-16\" fill=\"#FF6B6B\"/><path d=\"M18 47l6 14 6-14z\" fill=\"#FFD23F\"/></svg>", -1);
        Rocket(int n) { super(ctx); this.n = n; say(this, "火箭飞到了 " + n + " 个字的高度"); } private static float y(int v) { return 40 + 520 * (1 - (float) Math.sqrt(Math.min(v, 2900) / 2900.0)); }
        @Override protected void onDraw(Canvas c) {
            float k = getWidth() / 220f; c.scale(k, k); p.setStrokeCap(Paint.Cap.ROUND); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8); p.setColor(0xFF3B44A0); for (float q = 40; q < 560; q += 18) c.drawLine(60, q, 60, q + 2, p); p.setColor(0xFFFFD23F); c.drawLine(60, y(n), 60, 560, p);
            for (int i = 0; i < Sess.LV_MARK.length; i++) { int m = Sess.LV_MARK_N[i]; boolean g = n >= m; float yy = y(m); p.setStyle(Paint.Style.FILL); p.setColor(g ? 0xFFFFD23F : 0xFF2C3488); c.drawCircle(60, yy, g ? 15 : 12, p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setColor(g ? -1 : 0xFF5A63B8); c.drawCircle(60, yy, g ? 15 : 12, p); p.setStyle(Paint.Style.FILL); p.setTypeface(face(8)); p.setTextSize(24); p.setColor(g ? 0xFFFFD23F : 0xFFC9CFF5); c.drawText(Sess.LV_MARK[i], 88, yy + 2, p); p.setTypeface(face(4)); p.setTextSize(17); p.setColor(0xFF9AA3E0); c.drawText(m + " 字", 88, yy + 26, p); }
            c.translate(36, y(n) - 34); rk.draw(c, 48, 64, null);
        }
    }
}
