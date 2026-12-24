package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

/** 小测验：选考哪些字，或者测一测认识多少字。 */
final class Tests {
    private Tests() { }
    static final String[] GRADE = {"", "一", "二", "三", "四", "五", "六"};
    static void pick() {
        int nL = learnedList().size(), cg = curGrade(); Box g = box("grid2 g10"), top = col("g10"); Box lv = DictUi.kind("我认识多少字？", "测 5 分钟，看看火箭能飞多高", true, () -> { App.closeModal(); Play.level(); }); ((Txt) lv.getChildAt(0)).setTextColor(0xFFFFD23F); top.addView(id(lv, "t_level"));
        Box ln = DictUi.kind("学过的字", nL >= 5 ? "从你点亮的 " + nL + " 颗星星里抽 " + Math.min(15, nL) + " 个" : "先点亮 5 颗星星才能测", false, () -> { App.closeModal(); Play.test("learned"); }); if (nL < 5) { ln.setEnabled(false); ln.setAlpha(.45f); } top.addView(id(ln, "t_learned"));
        for (final int k : gradesAvail()) g.addView(id(DictUi.kind(GRADE[k] + "年级的字", "课本里抽 20 个" + (k == cg ? " · 你现在学的" : k > cg ? " · 挑战一下" : ""), k == cg, () -> { App.closeModal(); Play.test("g" + k); }), "t_g" + k));
        App.modal(false, text("小测验", "f22 fw9"), text("测一测，米迪看看你记住了多少！答错的字，米迪会让它早点再来找你。", "f16 c#9AA3E0 lh1.5"), top, g, id(btn("ghost", "下次再测", App::closeModal), "mclose")); App.say("小测验！选一个，米迪看看你记住了多少。", 200);
    }
}
