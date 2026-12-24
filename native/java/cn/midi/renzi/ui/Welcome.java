package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;
import android.widget.EditText;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Json;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.List;

/** 第一次打开：名字、学到哪一课、前面的字要不要直接设为满级、从备份文件恢复。 */
final class Welcome {
    private Welcome() { }
    static String book, name; static int lesson; static boolean master;
    static void show() { Lib.Lesson L = curLesson(); book = L.book; lesson = L.idx; master = !book.equals("1a"); name = S.str("name"); draw(); }
    static void draw() {
        App.clear(); App.space.scene("home"); final EditText in = input(name, "例如：小宝", 12, false); in.setTag("w-name"); in.setContentDescription("孩子的名字"); in.addTextChangedListener(new Typed(t -> name = t));
        final List<String> bn = new ArrayList<>(), ln = new ArrayList<>(); int bi = 0, li = 0; for (Lib.Book b : Lib.BOOKS) { if (b.id.equals(book)) bi = bn.size(); bn.add(b.name); } final List<Lib.Lesson> ls = lessonsOf(book); for (Lib.Lesson L : ls) { if (L.idx == lesson) li = ln.size(); ln.add(L.unit + " · " + L.name + "（" + L.chars.size() + "字）"); }
        Box hero = col("ic jc g14 p22,18 r24 bg#171C45D1 b2#6E7CDC59", Art.midi("happy", "w" + n(Math.min(W * (land ? .2 : .4), 200))), text("你好呀！我是米迪，从米迪星来的小宇航员。我们一起去汉字宇宙收集星星吧！", "f19 fw7 c#1B1F3B bg#fff r20 p12,18 mxw460 lh1.5 sh6#00000033"));
        Box set = col("g14 p18 r24 bg#171C45D1 b2#6E7CDC59", text("请家长先设置一下", "f20 fw8"), text("孩子的名字", "f16"), in, text("学校里已经学到哪一课？", "f16"), id(Pick.field("课本", bn, bi, i -> { book = Lib.BOOKS.get(i).id; lesson = lessonsOf(book).get(0).idx; master = !book.equals("1a"); draw(); }), "w-book"), id(Pick.field("学到哪一课", ln, li, i -> { lesson = ls.get(i).idx; draw(); }), "w-lesson"), prior(book, lesson, master, () -> { master = !master; draw(); }), text("内置统编版小学语文一至五年级共十册识字表（" + Lib.TEXT_CHARS + " 字）。新字会从你选的这一课开始出。", "f14 c#AAB3E0 lh1.5"),
            box("wrap g12", id(btn("go big", "出发", Welcome::done), "wgo"), kids().size() > 1 ? id(btn("ghost", "不添加了", Welcome::cancel), "wcancel") : id(btn("ghost", "从备份文件恢复", () -> Store.pick(t -> Backup.restore(t, true))), "impf")));
        Box main = land ? row("g16 ix", St.apply(hero, "f1"), St.apply(set, "f1")) : col("g16", hero, set);
        App.show("welcome", scroll(col("g8 mxw1180 sc w* p14,16 pb30", row("g12", Art.pic("logo", "w54"), col("", text("米迪认字", "f34 fw9 c#FFC36A ls2 lh1.15"), text("和米迪一起，把认识的字变成星星", "f15 c#AAB3E0"))), main), ""), Welcome::draw);
    }
    /** “把前面的字直接设为满级星球”的勾选框；没有可设的就不显示 */
    static View prior(String bid, int idx, boolean on, Runnable tap) {
        List<Lib.Lesson> l0 = lessonsOf(bid); int first = l0.isEmpty() ? 0 : l0.get(0).idx, tg = idx >= 0 ? idx : first; Prior pu = priorLessonsUnlit(tg); if (pu.chars.isEmpty()) return null;
        String rng = bid.equals("1a") ? "前面 " + pu.lessons.size() + " 课" : tg == first ? "前面册次（" + priorRangeLabel(bid) + "）" : "这一课之前的 " + pu.lessons.size() + " 课";
        return id(on(say(row("is g10 p12,14 r14 bg#3DDC971A b2#3DDC9759", check(on), text("把" + rng + "（共 " + pu.chars.size() + " 字）直接设为满级星球<br><small>算已掌握，不安排每天复习；以后想抽查可以用“小测验”</small>", "f15 lh1.45 sm13#AAB3E0 f1")), "设为满级星球：" + (on ? "已勾选" : "没勾选")), tap), "w-master");
    }
    static Box check(boolean on) { return row("jc w24 h24 r7 noshr " + (on ? "bg#3DDC97 b2#3DDC97" : "bg#0B0F30 b2#6E7CDC"), on ? Art.pic("ico.check", "w18") : null); }
    static void cancel() {   // 不添加了：把刚建的去掉，回到原来的孩子
        int back = Core.WD.i("prevCur"), me = cur(); if (kids().size() > 1) { removeKid(me); switchKid(Math.min(back, kids().size() - 1)); } Home.show();
    }
    static void done() {
        String nm = name.trim(); nm = nm.substring(0, Math.min(12, nm.length())); if (nm.isEmpty() && kids().size() > 1) { App.toast("请填孩子的名字，方便切换"); return; }
        S.set("name", nm).set("progress", lesson).set("onboarded", true); if (master && !priorLessonsUnlit(lesson).chars.isEmpty()) masterBefore(lesson); else save();
        int q = placeQueue().size(); Home.show(); if (q < 8) return;
        App.modal(true, text("先做个快速摸底吗？", "f22 fw8"), Art.midi("wow", "w120"), text("学校已经学过的课里有 <b>" + q + "</b> 个字。孩子读，大人按“认识/不认识”，认识的直接点亮，每次 20 个，大约 2 分钟。", "f17 tc lh1.5"), box("wrap g12 jc", id(btn("mint", "现在摸底", () -> { App.closeModal(); Play.place(); }), "mok"), id(btn("ghost", "以后再说", App::closeModal), "mclose")));
    }
    /** 输入框里的字变了 */
    static final class Typed implements android.text.TextWatcher { interface On { void on(String t); } final On f; Typed(On f) { this.f = f; } public void beforeTextChanged(CharSequence s, int a, int b, int c) { } public void onTextChanged(CharSequence s, int a, int b, int c) { } public void afterTextChanged(android.text.Editable e) { f.on(e.toString()); } }
}
