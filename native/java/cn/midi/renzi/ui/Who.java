package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Reward;

/** 谁在学习：换孩子、添加孩子。 */
final class Who {
    private Who() { }
    static final String[] RC = {"#4CC9F0", "#3DDC97", "#FFD23F", "#FF9A4D", "#B28DFF", "#FF6B8B"};
    static void show() {
        Box g = box("grid" + (W < 420 ? 2 : 3) + " g14 w*");
        for (int i = 0; i < kids().size(); i++) {
            final int k = i; Obj o = kid(i); int r = rankOf(knownOf(o)); Box b = col("ic g6 p14,8 r22 mnh150 " + (i == cur() ? "bg#2D3585 b3#FFD23F" : "bg#232A6E b3#3B44A0"), Home.ava(o, 80), text(kidName(o), "f22 fw7 tc"), text(RANK_NAME[r], "f13 fw8 c#151A4F bg" + RC[r] + " r99 p2,10 one"), row("g4", Art.pic("ico.star", "w18"), text("" + Reward.starsLeft(o), "f16 c#FFE9A8")));
            g.addView(id(on(say(b, kidName(o)), () -> { App.closeModal(); if (k == cur()) return; switchKid(k); Sfx.play("ok"); Home.show(); App.toast("你好，" + kidName(S) + "！"); }), "kid" + i));
        }
        g.addView(id(on(say(col("ic jc g6 p14,8 r22 mnh150 bg#232A6E b3#3B44A0", text("＋", "w80 h80 r40 d4#fff f38 fw9 tc one"), text("添加小朋友", "f22 fw7 tc"), text("需要家长", "f16 c#9AA3E0")), "添加小朋友"), () -> Gate.ask("", () -> { Core.addKid(); Welcome.show(); })), "addkid"));
        App.modal(true, text("谁在学习？", "f22 fw8"), g, id(btn("ghost", "关闭", App::closeModal), "mclose"));
    }
}
