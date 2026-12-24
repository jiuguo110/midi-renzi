package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sess;

import java.util.List;

/** 我的心愿：孩子选一个目标，星星够了请大人来换。 */
final class Wish {
    private Wish() { }
    static void show() { App.clear(); Sess.cur = null; App.space.scene("badges"); draw(); App.say(Reward.wishSay(), 300); }
    private static void draw() {
        int left = Reward.starsLeft(); final Obj w = Reward.goal(); boolean ok = w != null && left >= w.i("cost"), low = land && H <= 760; Box g = box("wrap jc g" + (phone ? 12 : 18) + " mxw980 p14,0"); float cw = phone ? (W - 28 - 12) / 2f : 230;
        for (Object o : Reward.wishes()) {
            final Obj x = (Obj) o; int cost = x.i("cost"); boolean me = w != null && x.str("id").equals(w.str("id")), en = left >= cost; View ic = Art.pic("wish." + x.str("ic"), "w" + (phone ? 58 : 84) + " h" + (phone ? 58 : 84)); if (me && en) bob(ic);
            Box b = col("ic jc g8 noshr w" + n(cw) + " mnh" + (phone ? 160 : 200) + " r" + (phone ? 20 : 26) + " p14,12 bg#fff sh7" + (me ? "#D99B00 b4#FFD23F" : "#C9CFF5"), ic, text(x.str("name"), "f" + (phone ? 16 : 21) + " fw9 c#151A4F tc lh1.25"), row("jc g4", Art.pic("ico.star", "w" + (phone ? 18 : 22)), text("" + cost, "f" + (phone ? 16 : 20) + " fw9 c#D99B00 one")), St.apply(new Pct(Math.min(1, left / (float) Math.max(1, cost)), 0xFFE6E9FF, en ? 0xFF3DDC97 : 0xFFFFD23F), "w82% h12 sc"));
            on(say(b, x.str("name") + "，" + cost + " 颗星星"), () -> { S.set("goal", x.str("id")); save(); Sfx.play("ok"); show(); }); b.setTag("wish_" + x.str("id")); g.addView(me ? box("over", b, text(en ? "能换啦" : "我的目标", "f14 fw9 r99 p4,12 one at80,0 " + (en ? "bg#3DDC97 c#fff" : "bg#FFD23F c#151A4F"))) : b);
        }
        List<Obj> pd = Reward.pending(); StringBuilder q = new StringBuilder(); for (int i = Math.max(0, pd.size() - 4); i < pd.size(); i++) q.append(q.length() > 0 ? "、" : "").append(pd.get(i).str("name")); Box m = col("ic g14 p10,0", Reward.wishes().isEmpty() ? text("爸爸妈妈还没有写心愿。请他们在“家长 → 心愿单”里加一个！", "f20 c#C9CFF5 tc mxw520 lh1.6 mt40") : g, pd.isEmpty() ? null : row("jc g8", Art.pic("ico.check", "w22"), text("等爸爸妈妈兑现：" + q, "f17 fw7 c#C9CFF5")));
        float mw = low ? 96 : clamp(84, W * .14, 124), bs = phone ? 100 : 128; Play.midi = Art.midi(ok ? "joy" : "happy", "w" + n(mw) + " noshr"); on(say(Play.midi, "听米迪说"), () -> Voice.say(Reward.wishSay())); Play.bub = text(Reward.wishSay(), "f" + n(phone ? 15 : clamp(18, W * .032, 26)) + " fw9 c#151A4F lh1.35 bg#fff r20 p12,16 sh6#C9CFF5 mb" + (low ? 50 : 56) + " mxw420");
        View buy = ok ? id(on(say(col("ic jc noshr g2 w" + n(bs) + " h" + n(bs) + " r99 bg#3DDC97 sh8#1FA971", pic(SentUi.TICK, "w" + (phone ? 40 : 52)), text("换！", "f" + (phone ? 19 : 24) + " fw9 one")), "换"), () -> redeem(w)), "wbuy") : null; if (buy != null) pulse(buy, 1.05f, 1600);
        App.show("wish", St.apply(col("ix p" + (low ? 10 : 14) + ",14 pb0", Top.bar("我的心愿", "攒星星，换爸爸妈妈准备的奖励", Top.pill("ico.star", "" + left), Home::show), scroll(m, "f1"), row("ie jb g12 p4,0 pb" + (low ? 10 : 16), row("ie g10 f1", Play.midi, Play.bub), buy)), "w* h*"), Wish::draw);
    }
    private static void redeem(Obj w) {
        if (Reward.starsLeft() < w.i("cost")) { App.toast("星星还不够哦"); return; }
        Gate.ask("孩子要用 " + w.i("cost") + " 颗星星换“" + w.str("name") + "”，请大人确认", () -> { Obj x = Reward.redeem(); if (x == null) return; save(); show(); App.clear(); App.modal(true, Art.pic("wish." + x.str("ic"), "w130 h130"), text("换到啦！", "f22 fw9"), text(x.str("name"), "f26 fw9 tc"), text("用了 " + x.i("cost") + " 颗星星。请爸爸妈妈记得兑现哦！", "f16 tc lh1.5"), id(btn("go", "好", App::closeModal), "mclose")); App.fx.confetti(); Sfx.play("win"); Voice.say("换到啦！" + x.str("name") + "！"); });
    }
    /** 小进度条 */
    static final class Pct extends View { private final float f; private final int a, b; private final android.graphics.Paint p = new android.graphics.Paint(1); Pct(float f, int a, int b) { super(ctx); this.f = f; this.a = a; this.b = b; } @Override protected void onDraw(android.graphics.Canvas c) { float h = getHeight(), w = getWidth(); p.setColor(a); c.drawRoundRect(0, 0, w, h, h / 2, h / 2, p); if (f > 0) { p.setColor(b); c.drawRoundRect(0, 0, Math.max(h, w * f), h, h / 2, h / 2, p); } } }
}
