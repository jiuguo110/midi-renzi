package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;
import cn.midi.renzi.core.Words;

/** 词语小游戏（找朋友、连一连、排句子）和拼字。点错了晃一晃，不出红叉。 */
final class Games {
    private Games() { }
    private static Step said; private static Box main; private static View wobMe;
    private static Box tile(String t, String py, boolean got, boolean sel, float w, float h, float f, String tag, Runnable r) {
        Box b = col("ic jc g2 r22 p6," + (phone ? 6 : 14) + " b4" + (got ? "#3DDC97 bg#14523D" : sel ? "#FFD23F bg#232A6E glow24#FFD23F99" : "#5A63B8 bg#232A6E") + (w > 0 ? " mnw" + n(w) : "") + " mnh" + n(h), py.isEmpty() ? null : text(py, "f15 c#C9CFF5 one tc"), text(t, "f" + n(f) + " one tc lh1.1")); if (got) b.setAlpha(.75f); if (sel) { b.setScaleX(1.05f); b.setScaleY(1.05f); } b.setTag(tag); say(b, t); on(b, r); if (got) b.setEnabled(false); return b;
    }
    private static void no(View v) { wob(v); Sfx.play("no"); }

    /* ---------- 词语小游戏 ---------- */
    static void word(final Step st) {
        App.space.mode("hide"); final Words.Round w = st.w; Box b; String tip; float h = land ? 88 : 104, f = phone ? 40 : land ? 46 : clamp(44, W * .08, 64);
        if (w.t.equals("anti")) {
            tip = "找朋友！<br><small>意思相反的两个字</small>"; Box g = box("grid" + (phone ? 3 : 4) + " g" + (phone ? 8 : 14) + " w" + n(Math.min(W - 36, 720)));
            for (int i = 0; i < w.tiles.size(); i++) { final int k = i; String c = w.tiles.get(i); g.addView(tile(c, pyShow("learn") && lv(c) == 0 ? info(c).py : "", w.got.contains(i), w.sel == i, 0, land ? 104 : phone ? 88 : 104, f, "wg" + i, () -> anti(st, k))); } b = col("ic g18", DictUi.tag("词语小游戏 · 找朋友"), g);
        } else if (w.t.equals("abb")) {
            tip = "连一连！<br><small>先点左边，再点右边</small>"; Box l = col("ix f1 g" + (land ? 8 : 14)), r = col("ix f1.4 g" + (land ? 8 : 14)); if (land) { h = Math.min(88, (H - 60 - 126 - 80) / 4f); f = 40; }
            for (int i = 0; i < w.items.size(); i++) { final int k = i; String x = w.items.get(i), a = x.substring(0, 1); boolean g = w.got.contains(i); l.addView(tile(g ? x : a, g ? "" : Words.pyIfNew(a), g, w.sel == i, 0, h, f, "wl" + i, () -> { if (st.done) return; w.sel = k; Voice.say(a); word(st); })); }
            for (int i = 0; i < w.right.size(); i++) { final String t = w.right.get(i); boolean g = false; for (int k : w.got) g |= w.items.get(k).substring(1).equals(t); r.addView(tile(t, Words.pyIfNew(t), g, false, 0, h, f, "wr" + i, null)); final View v = r.getChildAt(i); on(v, () -> right(st, t, v)); if (g) v.setEnabled(false); }
            b = col("ic g" + (land ? 10 : 18), DictUi.tag("词语小游戏 · 连一连"), row("ix g20 w" + n(Math.min(W - 36, 640)), l, r));
        } else {
            tip = "排句子！<br><small>按顺序点词卡</small>"; float sf = phone ? 34 : clamp(34, W * .06, 48); if (land) sf = 44; Box line = box("wrap jc ie g8 r24 bg#FFF8E7 p14,18 mnh" + (land ? 92 : 110) + " w" + n(Math.min(W - 36, land ? 1080 : 900))), g = box("wrap jc g" + (phone ? 8 : 14) + " mxw" + (land ? 1080 : 720));
            for (int i = 0; i < w.cards.size(); i++) { boolean on = i < w.built.size(); line.addView(col("ic je mnw80 mnh" + (land ? 62 : 70), on ? text(w.cards.get(w.built.get(i)), "f" + n(sf) + " c#151A4F one tc") : null, St.apply(new Line(on), "sx h4 mnw80"))); } line.addView(text("。", "f48 c#151A4F one"));
            for (final int k : w.pool) { boolean u = w.built.contains(k); g.addView(tile(w.cards.get(k), "", u, false, phone ? 88 : 96, phone ? 88 : land ? 92 : 104, sf, "wc" + k, () -> { })); final View v = g.getChildAt(g.getChildCount() - 1); on(v, () -> card(st, k, v)); if (u) v.setEnabled(false); } b = col("ic g" + (land ? 14 : 18), DictUi.tag("词语小游戏 · 排句子"), line, g);
        }
        main = b; Play.frame(b, tip, Words.say(w), null); if (said != st) { said = st; App.say(Sess.cur.say, 400); }
    }
    /** 词卡下面的虚线，放好了变绿的实线 */
    static final class Line extends View { private final android.graphics.Paint p = new android.graphics.Paint(); private final boolean on; Line(boolean on) { super(ctx); this.on = on; p.setColor(on ? 0xFF3DDC97 : 0xFFC9B98E); } @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getMode(w) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(w) : px(80), px(4)); } @Override protected void onDraw(android.graphics.Canvas c) { if (on) { c.drawRect(0, 0, getWidth(), getHeight(), p); return; } for (float x = 0; x < getWidth(); x += px(20)) c.drawRect(x, 0, x + px(12), getHeight(), p); } }
    private static void win(final Step st) { if (st.done || Play.cur() != st) return; st.done = true; int s0 = S.i("stars"); Sess.cur.played("wgames"); Play.updHud(); Sfx.play("ok"); App.fx.boom(main, true); if (S.i("stars") > s0) App.fx.starsTo(main, Play.stars, 2, Play::bumpStars); Play.mood("joy", "全做对啦！"); App.later(Play::next, 2200); }
    private static void anti(final Step st, int i) {
        if (st.done) return; Words.Round w = st.w; String c = w.tiles.get(i); if (w.sel < 0 || w.sel == i) { Voice.say(c); w.sel = w.sel == i ? -1 : i; word(st); return; } String a = w.tiles.get(w.sel), pair = null; for (String p : w.pairs) if (p.equals(a + c) || p.equals(c + a)) pair = p;
        if (pair != null) { w.got.add(w.sel); w.got.add(i); w.sel = -1; Sfx.play("click"); word(st); App.say(pair.substring(0, 1) + "和" + pair.substring(1) + "，是好朋友！", 300); if (w.got.size() >= w.tiles.size()) App.later(() -> win(st), 1400); }
        else { w.sel = -1; word(st); View v = App.find("wg" + i); if (v != null) no(v); App.say(a + "和" + c + "，不是一对哦。", 300); }
    }
    private static void right(final Step st, String t, View v) {
        if (st.done) return; Words.Round w = st.w; if (w.sel < 0) { Voice.say("先点左边的字。"); return; } String x = w.items.get(w.sel);
        if (x.substring(1).equals(t)) { w.got.add(w.sel); w.sel = -1; Sfx.play("click"); word(st); Voice.say(x); if (w.got.size() >= w.items.size()) App.later(() -> win(st), 1400); } else { no(v); Voice.say(x.substring(0, 1) + t + "？不对哦，再找找。"); }
    }
    private static void card(final Step st, int k, View v) {
        if (st.done) return; final Words.Round w = st.w; if (w.built.size() >= w.cards.size()) return; if (!w.cards.get(k).equals(w.cards.get(w.built.size()))) { no(v); Voice.say("想一想，下一个是哪个词？"); return; }   // 一样的词卡放哪个都行
        w.built.add(k); Sfx.play("click"); Voice.say(w.cards.get(k)); word(st); if (w.built.size() == w.cards.size()) { App.say(U.join(w.cards, "") + "。排对啦！", 400); App.later(() -> win(st), 1800); }
    }

    /* ---------- 拼字：形旁 + 声旁 ---------- */
    private static View ansV;
    static void pin(final Step st) {
        App.space.mode("hide"); final Words.Pz x = st.pz; boolean ok = x.ok(); float s = phone ? 76 : land ? clamp(72, H * .14, 140) : clamp(96, W * .18, 140), f = s * .66f; ansV = slot(ok ? st.c : "？", s, f, ok ? "b4#FFD23F bg#FFD23F glow40#FFD23F99" : "d4#FFD23F", ok ? "#151A4F" : "#FFD23F");
        View eq = row("jc g" + (phone ? 6 : 12), slot(x.a, s, f, x.a != null ? "b4#7FE0FF bg#1B3A6E" : "d4#5A63B8", "#fff"), sign("+"), slot(x.b, s, f, x.b != null ? "b4#7FE0FF bg#1B3A6E" : "d4#5A63B8", "#fff"), sign("="), ansV), rows = col("ix g" + (land ? 12 : 14), line(st, true), line(st, false)), tag = DictUi.tag("拼一拼");
        View ear = col("ic g6", id(on(say(row("jc noshr w84 h84 r84 bg#FFD23F b6#fff sh6#C99A00", Art.pic("ear", "w46")), "再听一遍"), () -> Voice.sayChar(st.c)), "ear"), text("再听一遍", "f18 fw9 c#C9CFF5 one mt8"));
        Play.frame(land ? col("ic g18", tag, row("jc g56", col("ic g20", eq, ear), rows)) : col("ic g18", tag, eq, rows, ear), ok ? "拼出来啦！" : "拼一拼，<br><small>米迪说的是哪个字？</small>", "拼一拼：" + promptOf(st.c) + "。它和什么有关？怎么读？", null); if (said != st) { said = st; App.say(Sess.cur.say, 400); }
    }
    private static View sign(String t) { return text(t, "f" + (phone ? 30 : 44) + " fw9 c#9AA3E0 one"); }
    private static View slot(String t, float s, float f, String st, String c) { return col("ic jc noshr w" + n(s) + " h" + n(s) + " r" + (phone ? 18 : 24) + " " + st, t == null ? null : text(t, "f" + n(f) + " c" + c + " one tc lh1")); }
    private static View line(final Step st, final boolean a) {
        Box r = row("jc g" + (phone ? 8 : 12)); if (!phone) r.addView(text(a ? "管意思" : "管读音", "f16 fw7 c#C9CFF5 one w72"));
        for (final String v : a ? st.pz.so : st.pz.po) { String m = a ? Lib.FAM_MEAN.get(v) : null; Box b = tile(v, "", v.equals(a ? st.pz.a : st.pz.b), false, phone ? 88 : 110, land ? 92 : 104, phone ? 40 : land ? 44 : 56, (a ? "pza" : "pzb") + v, () -> { }); if (m != null && !m.isEmpty()) b.addView(text(m, "f15 c#C9CFF5 one tc")); on(b, () -> set(st, a, v, b)); if (v.equals(a ? st.pz.a : st.pz.b)) b.setEnabled(false); r.addView(b); }
        return phone ? col("ic g6", text(a ? "管意思" : "管读音", "f16 fw7 c#C9CFF5 one"), r) : r;
    }
    private static void set(final Step st, boolean a, String v, View el) {
        Words.Pz x = st.pz; if (x.ok()) return; String c = st.c;
        if (!v.equals(a ? x.sem : x.ph)) {
            no(el); if (!st.done) { st.wo = ""; Sess.cur.result(st, false); Play.updHud(); }   // 第一次就拼对才算答对，拼错了照样拼完
            String m = Lib.FAM_MEAN.get(v); Play.mood("wow", a ? "想一想，<br><small>" + c + "和什么有关？</small>" : "不对哦，<br><small>听一听读音</small>"); Voice.say(a ? (m == null || m.isEmpty() ? "" : v + "，" + m + "。") + "想一想，" + c + "和什么有关？" : "不对哦，听一听" + saySelf(c) + "的读音。"); return;
        }
        if (a) x.a = v; else x.b = v; Sfx.play("click"); if (!x.ok()) { pin(st); return; }
        boolean first = !st.done; if (first) Sess.cur.result(st, true); pin(st); Sfx.play("ok"); final boolean stars = first && Sess.cur.gave > 0; App.root.post(() -> { App.fx.boom(ansV, true); if (stars) App.fx.starsTo(ansV, Play.stars, 3, Play::bumpStars); }); Play.mood("joy", "拼出来啦！"); Voice.say(x.sem + "加" + x.ph + "，是" + promptOf(c)); App.later(Play::next, 2600);
    }
}
