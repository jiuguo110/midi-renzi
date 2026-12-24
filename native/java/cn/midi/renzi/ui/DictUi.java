package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 听写：写字（一笔一笔判断）、照着写、拼一拼、把拼音写进四线三格。 */
final class DictUi {
    private DictUi() { }
    private static Box grid, acts; private static View peekB; private static final List<WriteView> ws = new ArrayList<>(); private static final List<Box> cells = new ArrayList<>();

    /** 选听写哪些 */
    static void pick() {
        List<String[]> o = DictL.dictScopes(); Lib.Lesson L = Lib.LESSONS.get(Math.max(0, Math.min(progress(), Lib.LESSONS.size() - 1))); if (DictL.writableSet().isEmpty() && !L.book.equals("1a")) { App.toast("还没有要会写的字"); return; }
        Box g = box("grid2 g10"); for (int i = 0; i < o.size(); i++) { final String[] x = o.get(i); g.addView(id(kind(x[1], x[2], i == 0, () -> { App.closeModal(); Play.dict(x[0]); }), "d_" + x[0])); }
        App.modal(false, text("听写", "f22 fw9"), text("米迪读，你来写！写在格子里，写完和正确的字对一对。", "f16 c#9AA3E0 lh1.5"), g, id(btn("ghost", "下次再写", App::closeModal), "mclose")); App.say("听写！米迪读，你来写。", 200);
    }
    static Box kind(String t, String sub, boolean cur, Runnable r) { return on(say(col("is jc g4 r20 bg#232A6E b3" + (cur ? "#FFD23F" : "#3B44A0") + " p14,16 mnh76", text(t, "f" + (phone ? 18 : 21) + " fw9"), text(sub, "f14 c#C9CFF5 lh1.35")), t), r); }

    static void show(Step st) {
        App.space.mode("hide"); ws.clear(); cells.clear(); grid = null; peekB = null;
        if (st.t.equals("pin")) pin(st); else if (st.t.equals("py")) four(st); else write(st);
    }
    private static View head(final Step st, boolean peek) {
        View e = id(on(say(row("jc noshr w" + (low() ? "64 h64" : "84 h84") + " r84 bg#FFD23F b6#fff sh6#C99A00", Art.pic("ear", "w" + (low() ? 36 : 46))), "再听一遍"), () -> { if (st.t.equals("copy")) Voice.sayChar(st.c); else Voice.say(DictL.say(st)); }), "ear");
        peekB = peek ? id(btn("ghost sm|ml18", "偷看一下", () -> peek(st)), "dpeek") : null; return row("g12 mb6", e, text("再听一遍", "f17 fw7 c#C9CFF5 one"), peekB);
    }
    private static boolean low() { return land; }
    private static View tag(String ic, String t) { return row("g6 r99 bg#4CC9F02E p6,16", Art.pic(ic, "w22"), text(t, "f18 fw8 c#BDEBFF one")); }
    static View tag(String t) { return tag("ico.starW", t); }

    /* ---------- 写字 ---------- */
    private static void write(final Step st) {
        final boolean copyT = st.t.equals("copy"), copy = st.phase.equals("copy"), fin = st.phase.equals("done"); final List<String> word = st.dictWord(); int n = word.size(); if (!copyT && st.cr == null) { st.cr = new Step.Cr[n]; for (int i = 0; i < n; i++) st.cr[i] = new Step.Cr(); }
        View tg = copyT ? tag("ico.pen", "今天新认识的字，照着写一写") : st.recent > 0 ? tag((st.recent == 1 ? "昨天" : st.recent == 2 ? "前天" : "前几天") + "认识的字，今天会写吗？") : null, ans = st.phase.isEmpty() ? null : text(U.join(word, "") + " <small>" + (st.t.equals("wd") ? wordPy(st.c, st.word) : info(st.c).py) + "</small>", "f34 fw9 c#FFE9A8 sm20#C9CFF5 one tc");
        float used = (land ? 98 + 126 + 74 + 84 + 40 : 78 + (phone ? 120 : 150) + 100 + 72 + 60) + (tg == null ? 0 : 46) + (ans == null ? 0 : 50), s = Math.min(n == 1 ? Math.min(W * .56f, 360) : n == 2 ? Math.min(W * .4f, 290) : Math.min(W * .28f, 230), H - used); s = Math.max(s, Math.min(150, (W - 60) / (float) n)); if (phone && n == 1) s = Math.min(W * .72f, Math.max(s, H - used));
        grid = row("jc g14"); int lv = Core.level(); final int hintN = lv <= 1 ? 2 : 3;
        for (int i = 0; i < n; i++) {
            WriteView w = St.apply(new WriteView(ctx, word.get(i)), "w* h*"); if (i == 0) w.setTag("write"); ws.add(w); Box c = box("over noshr w" + n(s) + " h" + n(s) + " r10 bg#FFFDF6 b4#E57373", new Learn.Tian(0xCCF2A7A7, false), w); cells.add(c); grid.addView(c);
            if (copyT) { w.outline(true); w.quiz(1.5, 2, copyOn(st)); continue; } final Step.Cr r = st.cr[i];
            if (fin || (copy && !r.res.equals("no")) || (st.phase.isEmpty() && r.done)) { w.full(); continue; }
            if (copy) { w.outline(true); final WriteView v = w; App.later(() -> v.play(() -> v.quiz(1.5, 1, new WriteView.On() { public void mistake(int a, int b) { } public void correct(List<float[]> p) { } public void complete(int t) { } })), 80); continue; }
            r.pts.clear(); w.quiz(lv <= 1 ? 1.4 : 1.0, hintN, new WriteView.On() {
                public void mistake(int k, int t) { r.mist++; if (k >= hintN) r.hint = true; if (k == 1) Play.mood("wow", "这一笔不对哦～<br><small>想一想笔顺</small>"); }
                public void correct(List<float[]> p) { Play.mood("happy", null); r.pts.addAll(p); }
                public void complete(int t) { r.done = true; r.mist = t; tagWrite(); check(st); }
            });
        }
        tagWrite(); final String bh = land ? "mnh80" : "mnh96"; acts = row("jc g12 " + bh);
        if (copyT) acts.addView(id(btn("ghost big|" + bh, "重写", () -> { if (!st.done) Play.step(); }), "redo")); else if (copy) acts.addView(id(btn("go big|mnw200 " + bh, "下一个", Play::next), "dnext"));
        else if (!fin) { acts.addView(id(btn("ghost big|" + bh, "擦掉重写", () -> { if (st.phase.isEmpty()) { for (Step.Cr r : st.cr) if (!r.done) { r.mist = 0; r.hint = false; r.pts.clear(); } show(st); } }), "redo")); acts.addView(id(btn("ghost big|" + bh, "不会写", () -> giveUp(st)), "giveup")); }
        Box main = col("ic g" + (land ? 10 : 14), tg, head(st, DictL.peekOK() && !copyT && st.phase.isEmpty() && !st.peeked), grid, ans, acts);
        if (copyT) { Play.frame(main, "照着淡淡的字，<br>一笔一笔写！", "今天认识的" + promptOf(st.c) + "，照着写一写。", Play.arrow(true, Play::next)); App.say(Sess.cur.say, 400); }
        else if (copy) { Play.frame(main, "看米迪写一遍，<br>再照着写！", "没关系，看米迪写一遍，再照着写。" + (st.t.equals("wd") ? st.word : promptOf(st.c)), null); App.say(Sess.cur.say, 200); }
        else if (fin) Play.frame(main, "写好啦！", "", null); else { Play.frame(main, "听一听，<br>一笔一笔写下来！", DictL.say(st), null); App.say(Sess.cur.say, 450); }
    }
    /** 自动测试照着“现在该写的这一格”写 */
    private static void tagWrite() { boolean got = false; for (WriteView w : ws) { boolean me = !got && w.ready(); w.setTag(me ? "write" : null); got |= me; } }
    private static WriteView.On copyOn(final Step st) {
        return new WriteView.On() {
            public void mistake(int k, int t) { if (k == 1) Play.mood("wow", "这一笔不对哦～<br><small>照着淡淡的字写</small>"); } public void correct(List<float[]> p) { }
            public void complete(int t) { if (st.done) return; st.done = true; Play.win(grid, 1); Sess.cur.bonus(); Play.updHud(); Sfx.play("ok"); Play.mood("joy", "写得真好！<br><small>明天不看着写试试</small>"); Voice.say("写得真好！明天我们不看着写，试一试。"); Play.unskip(Play::next); App.later(Play::next, 2000); }
        };
    }
    private static String resOf(Step st, Step.Cr r) { return r.mist <= 1 && !r.hint && !st.peeked ? "ok" : "peek"; }
    private static void check(Step st) {
        if (Play.cur() != st || !st.phase.isEmpty()) return; for (Step.Cr r : st.cr) if (!r.done) return; boolean ok = true, clean = true; String[] res = new String[st.cr.length]; for (int i = 0; i < res.length; i++) { Step.Cr r = st.cr[i]; res[i] = r.res = resOf(st, r); ok &= r.res.equals("ok"); clean &= r.mist <= 1 && !r.hint; }
        boolean only = st.peeked && clean; DictL.record(st, res); st.phase = "done"; Play.updHud(); Play.win(grid, ok ? 2 : 1); Sfx.play("ok"); acts.removeAllViews(); if (peekB != null) peekB.setVisibility(View.INVISIBLE); DictL.Pos p = DictL.posWorst(st.dictWord(), st.cr); boolean off = p != null && !p.k.equals("ok");   // 占格和大小：挑最需要提醒的一个字
        if (p != null) acts.addView(row("g6 r14 p8,16 bg" + (off ? "#FFF4E0" : "#E3F8EE"), off ? null : Art.pic("ico.check", "w22"), text(p.txt, "f18 fw7 c" + (off ? "#8A5A00" : "#1A8F55") + " tc"))); if (off) cells.get(p.i).addView(new PosMark(p));   // 在格子里画出来：虚线框是该写的地方，橙色框是孩子写的地方
        save(); Play.mood("joy", (ok ? Play.praise() : only ? "写对啦！<br><small>下次不偷看试试</small>" : "写出来啦！<br><small>有几笔要再练练</small>") + (off ? "<br><small>" + p.txt + "</small>" : "")); Voice.say((ok ? Play.vpraise() + "。" : only ? "写对啦！下次不偷看试试。" : "写出来啦！有几笔要再练练，过两天再写一次。") + (off ? p.txt : ""));
        App.later(Play::next, (ok ? 1500 : 2300) + (off ? 2800 : 0));   // 有占格提示时多留一会儿，让孩子看清框
    }
    private static void giveUp(Step st) { if (!st.phase.isEmpty()) return; String[] res = new String[st.cr.length]; for (int i = 0; i < res.length; i++) res[i] = st.cr[i].res = st.cr[i].done ? resOf(st, st.cr[i]) : "no"; DictL.record(st, res); Sfx.play("no"); st.phase = "copy"; show(st); }
    private static void peek(Step st) {
        if (!st.phase.isEmpty() || st.peeked) return; st.peeked = true; Sess.cur.dpeek++; if (peekB != null) peekB.setVisibility(View.INVISIBLE); Play.mood("happy", "看清楚了吗？<br><small>马上藏起来</small>");
        if (st.t.equals("py")) { pad.show = true; pad.invalidate(); App.later(() -> { pad.show = false; pad.invalidate(); }, 1600); return; } final List<WriteView> v = new ArrayList<>(ws); for (WriteView w : v) if (w.ready()) w.outline(true); App.later(() -> { for (WriteView w : v) w.outline(false); }, 1600);
    }
    /** 占格提示画在格子上：绿色虚线框“应该在这里”，橙色框是孩子写的范围，偏了再画一个箭头 */
    static final class PosMark extends View {
        private final DictL.Pos h; private final Paint p = new Paint(1); PosMark(DictL.Pos h) { super(ctx); this.h = h; St.apply(this, "w* h*"); }
        private float x(float v) { return getWidth() * (.07f + v * .86f / 1024); } private float y(float v) { return getHeight() * (.07f + (900 - v) * .86f / 1024); }
        @Override protected void onDraw(Canvas c) {
            float s = getWidth() / 100f, a = x(h.ref.cx()), b = y(h.ref.cy()), d = x(h.me.cx()), e = y(h.me.cy()); p.setStyle(Paint.Style.FILL); p.setColor(0x1FFF8A00); c.drawRect(x(h.me.x0), y(h.me.y1), x(h.me.x1), y(h.me.y0), p); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.4f * s); p.setColor(0xFFFF8A00); c.drawRect(x(h.me.x0), y(h.me.y1), x(h.me.x1), y(h.me.y0), p);
            p.setColor(0xFF2FBF80); p.setStrokeWidth(1.6f * s); p.setPathEffect(new DashPathEffect(new float[]{4 * s, 3 * s}, 0)); c.drawRect(x(h.ref.x0) - 2 * s, y(h.ref.y1) - 2 * s, x(h.ref.x1) + 2 * s, y(h.ref.y0) + 2 * s, p); p.setPathEffect(null);
            if (h.k.equals("pos")) { double an = Math.atan2(b - e, a - d); p.setColor(0xFFFF8A00); p.setStrokeWidth(2 * s); p.setStrokeCap(Paint.Cap.ROUND); c.drawLine(d, e, a, b, p); float q = 7 * s; Path k = new Path(); k.moveTo(a + (float) Math.cos(an) * 2 * s, b + (float) Math.sin(an) * 2 * s); k.lineTo(a - (float) Math.cos(an - .5) * q, b - (float) Math.sin(an - .5) * q); k.lineTo(a - (float) Math.cos(an + .5) * q, b - (float) Math.sin(an + .5) * q); k.close(); p.setStyle(Paint.Style.FILL); c.drawPath(k, p); }
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF1F9E68); p.setTypeface(face(7)); p.setTextSize(6 * s); c.drawText("应该在这里", Math.max(4 * s, x(h.ref.x0) - 2 * s), Math.max(8 * s, y(h.ref.y1) - 4 * s), p);
        }
    }

    /* ---------- 拼一拼：选声母、韵母、声调 ---------- */
    private static Txt shown;
    private static void pin(final Step st) {
        if (st.pinIni == null) DictL.pinOptions(st); boolean s = land || phone; float bw = phone ? 62 : land ? 84 : 92, bh = phone ? 58 : land ? 58 : 88, f = phone ? 24 : land ? 27 : 36;
        shown = text(DictL.pinCompose(st), "f" + (phone ? 40 : land ? 42 : 64) + " fw8 c#151A4F bg#fff r24 sh8#C9CCF2 tc one p" + (s ? "4,26" : "10,30") + " mnw" + (s ? 180 : 240)); shown.setTag("dpshow"); if (st.phase.equals("judged")) shown.html(DictL.pinCompose(st).equals(st.ans) ? st.ans : "<s>" + DictL.pinCompose(st) + "</s> → " + st.ans);
        Box tones = row("jc g" + (phone ? 6 : 12)); final List<Box> tb = new ArrayList<>(); String[] tn = {"ā", "á", "ǎ", "à", "轻声"}; for (int i = 0; i < 5; i++) { final int k = i; final Box b = key(tn[i], bw * (phone ? .92f : 1), bh, i == 4 ? f * .72f : f * 1.1f, st.pt == i); b.setTag("dpt" + i); on(b, () -> { if (st.phase.isEmpty()) { st.pt = k; mark(tb, b); shown.html(DictL.pinCompose(st)); } }); tb.add(b); tones.addView(b); }
        acts = row("jc g12 mnh60"); if (st.phase.isEmpty()) acts.addView(id(btn("go big|mnw200", "拼好了", () -> pinOK(st)), "dpok")); else acts.addView(id(btn("go big|mnw200", "下一个", Play::next), "dnext"));
        Box ini = keys(st, true, bw, bh, f), fin = keys(st, false, bw, bh, f); Box main;
        // 横屏放不下五行：声母和韵母放一排
        if (land) main = col("ic g8", row("jc g28", head(st, false), shown), row("jc g36", col("ic g4", lab("声母"), ini), col("ic g4", lab("韵母"), fin)), lab("声调"), tones, acts); else main = col("ic g" + (phone ? 5 : 8), head(st, false), shown, lab("声母"), ini, lab("韵母"), fin, lab("声调"), tones, acts);
        Play.frame(main, "听一听，<br>拼出来！", DictL.say(st), null); if (st.phase.isEmpty()) App.say(Sess.cur.say, 450);
    }
    private static View lab(String t) { return text(t, "f" + (land || phone ? 14 : 17) + " fw7 c#C9CFF5 one"); }
    private static Box key(String t, float w, float h, float f, boolean on) { Box b = col("ic jc r20 p4,8 b3" + (on ? "#FFD23F bg#3A3F98" : "#3B44A0 bg#232A6E") + " mnw" + n(w) + " mnh" + n(h), text(t, "f" + n(f) + " fw8 one tc lh1.1")); say(b, t); return b; }
    private static void mark(List<Box> all, Box me) { for (Box b : all) St.apply(b, b == me ? "b3#FFD23F bg#3A3F98" : "b3#3B44A0 bg#232A6E"); }
    private static Box keys(final Step st, final boolean ini, float bw, float bh, float f) {
        Box r = row("jc g" + (phone ? 8 : 12)); final List<Box> all = new ArrayList<>(); for (final String x : ini ? st.pinIni : st.pinFin) { final Box b = key(x.isEmpty() ? "没有" : x, bw, bh, x.isEmpty() ? f * .72f : f, x.equals(ini ? st.pi : st.pf)); b.setTag((ini ? "dpi" : "dpf") + x); on(b, () -> { if (!st.phase.isEmpty()) return; if (ini) st.pi = x; else st.pf = x; mark(all, b); shown.html(DictL.pinCompose(st)); }); all.add(b); r.addView(b); } return r;
    }
    private static void pinOK(Step st) {
        if (!st.phase.isEmpty()) return; if (st.pf == null || st.pt < 0) { Play.mood("wow", "声母、韵母、声调<br><small>都要选哦</small>"); Voice.say("声母、韵母、声调都要选哦。"); return; }
        String got = DictL.pinCompose(st); boolean ok = got.equals(st.ans); DictL.mark(st, ok); Play.updHud(); st.phase = "judged";
        if (ok) { St.apply(shown, "bg#DFF8EC"); Sfx.play("ok"); Play.win(shown, 2); Play.mood("joy", Play.praise()); Voice.say(Play.vpraise()); acts.removeAllViews(); App.later(Play::next, 1500); }
        else { Sfx.play("no"); shown.html("<s>" + got + "</s> → " + st.ans); Play.mood("wow", "是“" + st.ans + "”<br><small>我们记住它</small>"); Voice.say("是这样拼的。" + promptOf(st.c)); acts.removeAllViews(); acts.addView(id(btn("go big|mnw200", "下一个", Play::next), "dnext")); }
    }

    /* ---------- 四线三格：把拼音写下来，自己对 ---------- */
    private static Four pad; private static Step padOf; private static List<List<float[]>> ink = new ArrayList<>();
    static final class Four extends View {
        private final Step st; boolean show; private final Paint p = new Paint(1); private List<float[]> now;
        Four(Step st) { super(ctx); this.st = st; if (padOf != st) { padOf = st; ink = new ArrayList<>(); } p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!st.phase.isEmpty()) return false; int a = e.getActionMasked(); if (a == MotionEvent.ACTION_DOWN) { getParent().requestDisallowInterceptTouchEvent(true); now = new ArrayList<>(); ink.add(now); } if (now == null) return true;
            for (int i = 0; i < e.getHistorySize(); i++) now.add(new float[]{e.getHistoricalX(i) / getWidth(), e.getHistoricalY(i) / getHeight()}); now.add(new float[]{e.getX() / getWidth(), e.getY() / getHeight()}); if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) now = null; invalidate(); return true;
        }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); float[] y = {.18f * h, .41f * h, .64f * h, .87f * h}; p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(px(2)); for (int i = 0; i < 4; i++) { p.setColor(i == 2 ? 0xFFE57373 : 0xFF9FB8E8); c.drawLine(0, y[i], w, y[i], p); }
            if (!st.phase.isEmpty() || show) { p.setStyle(Paint.Style.FILL); p.setTypeface(face(5)); p.setTextAlign(Paint.Align.CENTER); p.setTextSize((y[2] - y[1]) * 1.9f); p.setColor(0x73FF5F7A); c.drawText(st.ans, w / 2, y[2], p); }
            p.setStyle(Paint.Style.STROKE); p.setColor(0xFF151A4F); p.setStrokeWidth((y[2] - y[1]) * .14f); for (List<float[]> s : ink) { Path q = new Path(); for (int i = 0; i < s.size(); i++) if (i == 0) { q.moveTo(s.get(0)[0] * w, s.get(0)[1] * h); q.lineTo(s.get(0)[0] * w + .1f, s.get(0)[1] * h); } else q.lineTo(s.get(i)[0] * w, s.get(i)[1] * h); c.drawPath(q, p); }
        }
    }
    private static void four(final Step st) {
        float w = Math.min(W * .9f, 560), h = Math.min(w * .46f, H - (land ? 360 : 470)); h = Math.max(h, 140); pad = St.apply(new Four(st), "w* h*"); pad.setTag("dfour"); Box b = box("over w" + n(w) + " h" + n(h) + " r14 bg#FFFDF6 b4#E57373", pad); acts = row("jc g12 mnh64"); boolean chk = st.phase.equals("check");
        if (st.phase.isEmpty()) { acts.addView(id(btn("ghost big", "擦掉", () -> { ink.clear(); pad.invalidate(); }), "dclear")); acts.addView(id(btn("go big|mnw200", "写好了", () -> { if (ink.isEmpty()) { Play.mood("wow", "还没写呢～<br><small>用手指写在格子里</small>"); Voice.say("用手指写在格子里哦。"); return; } st.phase = "check"; show(st); }), "ddone")); }
        else if (chk) { acts.addView(id(btn("ghost big", "写错了", () -> { if (!st.phase.equals("check")) return; DictL.mark(st, false); Sfx.play("no"); st.phase = "judged"; show(st); Play.mood("wow", "是“" + st.ans + "”<br><small>记住它</small>"); Voice.say("是这样写的。" + promptOf(st.c)); }), "dno")); acts.addView(id(btn("mint big|mnw200", "写对了", () -> { if (!st.phase.equals("check")) return; DictL.mark(st, true); Play.updHud(); st.phase = "judged"; Play.win(pad, 2); Sfx.play("ok"); Play.mood("joy", Play.praise() + (st.peeked ? "<br><small>下次不偷看试试！</small>" : "")); Voice.say(Play.vpraise()); App.later(Play::next, 1500); }), "dok")); }
        else acts.addView(id(btn("go big|mnw200", "下一个", Play::next), "dnext"));
        Play.frame(col("ic g" + (land ? 10 : 14), head(st, DictL.peekOK() && st.phase.isEmpty() && !st.peeked), b, st.phase.isEmpty() ? null : text(st.ans, "f34 fw9 c#FFE9A8 one tc"), acts), chk ? "对一对，<br>写对了吗？" : "听一听，<br>把拼音写下来！", chk ? "对一对，写对了吗？" : DictL.say(st), null); if (!st.phase.equals("judged")) App.say(Sess.cur.say, chk ? 200 : 450);
    }
}
