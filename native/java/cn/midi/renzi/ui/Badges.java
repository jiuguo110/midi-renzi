package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sess;

/** 我的奖章、朋友与装扮（外星朋友、帽子、火箭涂装、贴纸）。 */
final class Badges {
    private Badges() { }
    private static String tab = "medals"; static final String[] RANK_C = {"#4CC9F0", "#3DDC97", "#FFD23F", "#FF9A4D", "#B28DFF", "#FF6B8B"};
    static void show(String t) { App.clear(); Sess.cur = null; tab = "friends".equals(t) ? t : "medals"; App.space.scene("badges"); draw(); }
    static View tank(double pct, String color) { Box f = row("w* h16 r8 bg#151A4F", St.apply(new Tank((float) Math.max(0, Math.min(100, pct)) / 100, color == null ? 0 : color(color)), "w* h*")); return St.apply(f, "b3#3B44A0 h22 r11 p3"); }
    /** 油箱一样的进度条；没给颜色就是黄色斜条纹 */
    private static final class Tank extends View {
        private final float f; private final int col; private final android.graphics.Paint p = new android.graphics.Paint(1); Tank(float f, int c) { super(ctx); this.f = f; col = c; }
        @Override protected void onDraw(android.graphics.Canvas c) { if (f <= 0) return; float w = Math.max(getHeight(), getWidth() * f), h = getHeight(); android.graphics.Path q = new android.graphics.Path(); q.addRoundRect(0, 0, w, h, h / 2, h / 2, android.graphics.Path.Direction.CW); c.clipPath(q); p.setColor(col == 0 ? 0xFFFFD23F : col); c.drawRect(0, 0, w, h, p); if (col == 0) { p.setColor(0xFFFFE48A); p.setStrokeWidth(px(8)); for (float x = -h; x < w + h; x += px(17)) c.drawLine(x, h + px(4), x + h + px(8), -px(4), p); } }
    }
    private static View top(final String t, View ic, String name, String n) { boolean me = tab.equals(t); return id(on(say(row("jc g" + (phone ? 6 : 10) + " mnh" + (phone ? 52 : 64) + " r20 p8,10 b3" + (me ? "#FFD23F " : "#3B44A0 ") + (me ? "bg#2A3280 sh4#0000004D" : "bg#1A2054"), ic, text(name + " <small>" + n + "</small>", "f" + (phone ? 15 : 18) + " fw9 one c" + (me ? "#fff" : "#AAB3E0") + " sm" + (phone ? 13 : 15) + (me ? "#fff" : "#AAB3E0"))), name), () -> show(t)), "tab_" + t); }
    private static void draw() {
        final int nb = badgeCount(), st = S.i("stars"), got = visitors(st); int nt = S.arr("treasure") == null ? 0 : S.arr("treasure").size(); boolean fr = tab.equals("friends"); int iw = phone ? 26 : 34;
        Box in = col("g0", box("grid2 g12 mb16", top("medals", Art.pic("ico.medal", "w" + iw), "我的奖章", nb + "/" + BADGES.size()), top("friends", Art.pic("alien." + Math.max(0, got - 1), "w" + iw), "朋友与装扮", nt + "/" + Reward.TREASURE.length)));
        if (fr) friends(in, st, got, nt); else medals(in);
        App.show("badges", Top.page(Top.bar(fr ? "朋友与装扮" : "我的奖章", null, fr ? Top.pill("ico.star", "" + Reward.starsLeft()) : Top.pill("ico.medal", nb + " / " + BADGES.size()), Home::show), 1100, in), Badges::draw);
    }
    static final String PANEL = "r24 bg#171C45D1 b2#6E7CDC59 ";
    private static void medals(Box in) {
        int kn = knownCount(), r = rankOf(kn), sk = streakNow(), best = stat().i("bestStreak"); boolean top = r == RANK_MIN.length - 1; double pct = top ? 100 : Math.round((double) (kn - RANK_MIN[r]) / (RANK_MIN[r + 1] - RANK_MIN[r]) * 100);
        in.addView(col("g10 mb16 p18 " + PANEL, box("wrap jb g8", col("is g6", text(RANK_NAME[r], "f16 fw8 c#151A4F r99 p4,14 bg" + RANK_C[r]), text("已认识 <em>" + kn + "</em> 字 · 连续打卡 <em>" + sk + "</em> 天" + (best > sk ? "（最高 " + best + " 天）" : ""), "f15 c#AAB3E0 em#fff")), text(top ? "已达最高头衔！" : "再认 " + (RANK_MIN[r + 1] - kn) + " 字升「" + RANK_NAME[r + 1] + "」", "f14 fw7 c#FFD23F")), tank(pct, RANK_C[r])));
        Box g = box("grid" + Math.max(2, (int) ((Math.min(W, 1100) - 30) / (phone ? 164 : 174))) + " g" + (phone ? 10 : 14));
        for (Core.Badge b : BADGES) { boolean on = S.obj("badges").isTrue(b.id); Box m = col("ic g6 p14,10 " + PANEL, Art.pic("medal." + b.id + (on ? ".1" : ".0"), "w86"), text(b.name, "f16 fw7 tc"), text(b.desc + (on ? "<br>" + S.obj("badges").str(b.id) : ""), "f13 c#AAB3E0 tc lh1.4")); if (!on) m.setAlpha(.55f); g.addView(m); } in.addView(g);
    }
    private static String nameOf(String id) { String[] t = Reward.treasure(id); return t == null ? "" : t[2]; }
    private static void friends(Box in, int st, int got, int nt) {
        boolean all = got >= ALIEN_THR.length; String hat = nameOf(S.str("hat")), paint = nameOf(S.str("paint"));
        in.addView(row("g" + (phone ? 12 : 18) + " mb18 p" + (phone ? 14 : 18) + " " + PANEL, row("ie g10 noshr", Art.midi("joy", "w" + (phone ? 68 : 84)), Art.pic("rocket." + S.str("paint"), "w" + (phone ? 36 : 46))), col("f1 g8", text(all ? "9 位外星朋友全都来做客啦！" : "再得 " + (ALIEN_THR[got] - st) + " 颗星星，「" + ALIEN_NAMES[got] + "」就来做客啦！", "f" + (phone ? 15 : 18) + " fw7 lh1.35"), tank(fuelPct(), null), text("当前装扮：" + (hat.isEmpty() ? "没戴帽子" : hat) + " · " + (paint.isEmpty() ? "经典红白火箭" : paint), "f13 c#AAB3E0"))));
        in.addView(sec("外星朋友", got + " / " + ALIEN_THR.length)); Box g = box("grid" + (phone ? 3 : land ? 5 : 3) + " g12 mb10");
        for (int i = 0; i < ALIEN_THR.length; i++) { boolean ok = st >= ALIEN_THR[i]; Pic a = Art.pic("alien." + i, "w72 h72"); if (!ok) dark(a); g.addView(col("ic g4 r18 bg#FFFFFF0F p10", a, text(ok ? ALIEN_NAMES[i] : "？", "f17 fw7"), text(ok ? "来做客啦" : ALIEN_THR[i] + " 颗星星", "f13 c#9AA3E0"))); } in.addView(g);
        in.addView(sec("宝箱收藏", nt + " / " + Reward.TREASURE.length + "（点帽子或火箭换装）")); g = box("grid" + (phone ? 3 : land ? 7 : 4) + " g10 mb12");
        for (final String[] t : Reward.TREASURE) {
            if (!Reward.hasTreasure(t[0])) { g.addView(say(row("jc r16 bg#FFFFFF0F mnh104", text("？", "f34 fw9 c#5A63B8")), "还没开到")); continue; }
            final boolean h = t[1].equals("hat"), p = t[1].equals("paint"), me = h && S.str("hat").equals(t[0]) || p && S.str("paint").equals(t[0]); Box b = col("ic jc g4 r16 bg#FFFFFF0F p8,4 mnh104 b2" + (me ? "#FFD23F" : "#0"), Art.pic("t." + t[0], "w56 h56"), text(t[2] + (h ? me ? "（戴着）" : "（点我戴上）" : p ? me ? "（用着）" : "（点我换上）" : ""), "f13 c#C9CFF5 tc lh1.3")); say(b, t[2]); if (h || p) on(b, () -> wear(t, me)); g.addView(id(b, "tr_" + t[0]));
        } in.addView(g);
    }
    private static View sec(String t, String n) { return text(t + " <small>" + n + "</small>", "f20 fw7 mt14 mb10 sm15#AAB3E0"); }
    /** 还没来的朋友只看得见一个影子 */
    static void dark(View v) { android.graphics.ColorMatrix m = new android.graphics.ColorMatrix(); m.setSaturation(0); android.graphics.ColorMatrix k = new android.graphics.ColorMatrix(); k.setScale(.4f, .4f, .4f, 1); m.postConcat(k); android.graphics.Paint p = new android.graphics.Paint(); p.setColorFilter(new android.graphics.ColorMatrixColorFilter(m)); v.setLayerType(View.LAYER_TYPE_HARDWARE, p); }
    private static void wear(String[] t, boolean on) { S.set(t[1], on ? "" : t[0]); save(); Sfx.play("ok"); int y = Top.scrollY(); draw(); Top.scrollTo(y); }
}
