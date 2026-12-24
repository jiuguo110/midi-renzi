package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.animation.ValueAnimator;
import android.view.View;

import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Fam;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

import java.util.List;

/** 认新字：大字卡、图画变字、组词、字族、讲故事；然后要会写的字描笔顺，只要求认的字在词里找一找。 */
final class Learn {
    private Learn() { }
    static void show(Step st) { if (st.phase.equals("trace")) trace(st); else if (st.phase.equals("find")) find(st); else card(st); }

    private static void card(final Step st) {
        App.space.mode("hide"); final String c = st.c; Lib.Zi x = info(c); boolean morph = Art.has("morph." + c + ".1"), must = DictL.mustWrite(c); Fam fam = phone && H <= 700 ? null : Fam.of(c); boolean two = land && fam != null, fp = phone && fam != null;
        float s = two ? Math.min(H * .5f, 360) : fp ? Math.min(Math.min(W * .5f, H * .3f), 260) : land ? Math.min(H * (H <= 760 ? .34f : .5f), 400) : phone && H <= 700 ? Math.min(W * .56f, H * .44f) : Math.min(W * .66f, 400), f = two ? Math.min(H * .34f, 230) : fp ? Math.min(Math.min(W * .3f, H * .18f), 170) : land ? Math.min(H * .22f, 190) : phone && H <= 700 ? Math.min(W * .34f, H * .26f) : Math.min(W * .4f, 240), pf = fp ? 26 : land ? 30 : clamp(28, W * .05, 40), k = fp ? 60 : 78;
        final Txt py = pyShow("learn") ? text(x.py, "f" + n(pf) + " fw9 c#FFD23F ls2 one tc") : null, ch = text(c, "f" + n(f) + " fw4 c#fff lh1.02 one tc"); Box in = col("ic jc w* h*", py, ch); Box big = box("over w" + n(s) + " h" + n(s) + " r44 bg#1E2566 b6#4CC9F0 ring10#4CC9F026 glow60#4CC9F059", new Cross(), in); Pic[] m = null;
        if (morph) { m = new Pic[]{Art.pic("morph." + c + ".1", "w" + n(s * .62) + " h" + n(s * .62) + " sc"), Art.pic("morph." + c + ".2", "w" + n(s * .62) + " h" + n(s * .62) + " sc")}; Box mb = box("over ic jc w* h*", m[0], m[1], text(Art.s("morph." + c + ".name"), "f24 fw9 c#C9CFF5 at50,88")); big.addView(mb); morph(mb, m, in); }
        final Pic[] fm = m; final View fin = in; big.addView(row("jc w" + n(k) + " h" + n(k) + " r" + n(k) + " bg#FFD23F b5#fff at" + (fp ? "92,92" : "94,94"), Art.pic("spk", "w" + n(k * .51)).tint(0xFF151A4F)));
        id(on(say(big, c + "，点一下听读音"), () -> { if (fm != null) { morph((Box) fm[0].getParent(), fm, fin); Voice.say(Art.s("morph." + c + ".name") + "，变成了" + promptOf(c)); } else Voice.sayChar(c); }), "bigchar");
        Box holder = box("over", big); if (must) holder.addView(row("g4 r99 bg#4CC9F0 sh4#2A8FB2 p5,12 pl8 at" + (two || land ? "96,3" : "92,1"), Art.pic("ico.pen", "w22"), text("要会写", "f17 fw9 c#0E1446 one")));
        Box lc = box("wrap jc g24", holder, !x.emoji.isEmpty() && !morph ? text(x.emoji, "f" + n(Math.min(land ? H * .18 : W * .22, 130)) + " lh1.1") : null);

        View words = words(c, fp), alt = x.alt.isEmpty() ? null : text("多音字：" + U.join(x.alt, "，"), "f17 c#C9CFF5 tc"), story = x.story.isEmpty() ? null : id(on(say(row("g8 r99 bg#232A6E b3#3B44A0 p" + (fp ? "6,16" : "10,20") + " mnh" + (fp ? 44 : 52), Art.pic("spk", "w22").tint(0xFFC9CFF5), text("听米迪讲这个字", "f18 fw7 c#C9CFF5 one")), "听米迪讲这个字"), () -> Voice.say(info(c).story)), "story");
        Box main = two ? row("jc g44", lc, col("ic jc g14 mxw520", words, alt, story, fam(fam, c))) : col("ic g" + (land ? 12 : phone ? 14 : 22), lc, words, alt, story, fam == null ? null : fam(fam, c));
        String w0 = x.words.isEmpty() ? "" : x.words.get(0), mn = morph ? Art.s("morph." + c + ".name") : "";
        if (morph) Play.frame(main, "看！" + mn + "<br>变成了“" + c + "”！", "看，" + mn + "，变呀变，变成了" + promptOf(c) + "。", Play.arrow(false, () -> next(st)));
        else Play.frame(main, "“" + c + "”" + (w0.isEmpty() ? "" : "，" + w0 + "的" + c) + "！<br><small>点一点字和词，听一听</small>", promptOf(c) + "。点一点字和词，听一听。", Play.arrow(false, () -> next(st)));
        App.say(Sess.cur.say, 400);
    }
    /** 认完字练一练 */
    private static void next(Step st) { if (st.phase.isEmpty() && !set().isFalse("trace")) { st.phase = DictL.mustWrite(st.c) && Lib.hasStrokes(st.c) ? "trace" : "find"; Play.step(); } else Play.next(); }
    /** 大字卡上的十字线 */
    static final class Cross extends View { private final android.graphics.Paint p = new android.graphics.Paint(); Cross() { super(ctx); St.apply(this, "w* h*"); p.setColor(0x384CC9F0); p.setStrokeWidth(px(2)); } @Override protected void onDraw(android.graphics.Canvas c) { float w = getWidth(), h = getHeight(); c.drawLine(w / 2, h * .07f, w / 2, h * .93f, p); c.drawLine(w * .07f, h / 2, w * .93f, h / 2, p); } }
    /** 图画 → 简单的线条 → 字，一共 4.2 秒 */
    private static void morph(Box b, Pic[] m, View ch) {
        Object o = b.getTag(); if (o instanceof ValueAnimator) ((ValueAnimator) o).cancel(); final View cap = b.getChildAt(2); if (calm()) { b.setAlpha(0); return; } ValueAnimator a = ValueAnimator.ofFloat(0, 1); b.setTag(a); a.setDuration(4200); a.setInterpolator(null); ch.setAlpha(0);
        a.addUpdateListener(v -> { float t = (Float) v.getAnimatedValue(); fade(m[0], t, 0, .10f, .34f, .46f, .6f, .9f); fade(cap, t, 0, .10f, .34f, .46f, .6f, .9f); fade(m[1], t, .36f, .48f, .66f, .8f, 1.1f, .85f); float q = Math.max(0, Math.min(1, (t - .7f) / .16f)), z = t < .86f ? .7f + .38f * q : 1.08f - .08f * (t - .86f) / .14f; ch.setAlpha(q); ch.setScaleX(z); ch.setScaleY(z); }); a.start();
    }
    private static void fade(View v, float t, float a, float b, float c, float d, float s0, float s1) { float p, s; if (t <= a) { p = 0; s = s0; } else if (t < b) { p = (t - a) / (b - a); s = s0 + (1 - s0) * p; } else if (t <= c) { p = 1; s = 1; } else if (t < d) { p = 1 - (t - c) / (d - c); s = s1 + (1 - s1) * p; } else { p = 0; s = s1; } v.setAlpha(p); v.setScaleX(s); v.setScaleY(s); }

    /** 组词卡（最多 3 个） */
    static View words(final String c, boolean small) {
        List<String> ws = U.head(info(c).words, 3); if (ws.isEmpty()) return null; Box b = box("wrap jc g16");
        for (final String w : ws) b.addView(id(on(say(col("ic jc r26 bg#fff sh7#C9CFF5 mnw" + (phone ? 100 : 150) + " mnh" + (small ? 76 : 96) + " p" + (small ? "6,14" : "10,20"), set().str("pinyin").equals("off") ? null : text(wordPy(c, w), "f16 fw7 c#5A63B8 one"), text(Play.hl(w, c), "f" + (phone ? 38 : 44) + " fw4 c#151A4F em#E0A800 lh1.1 one")), w), () -> Voice.say(w)), "word")); return b;
    }
    /** 字族：形旁管意思，声旁管读音 */
    private static View fam(Fam f, String c) {
        Box b = col("ic g" + (phone ? 6 : 10)); int big = phone ? 28 : 34, sm = phone ? 12 : 14;
        if (!f.sem.isEmpty()) b.addView(row("g10", row("g8 r16 bg#2C2254 b2#FFB020 p4,14 pl10", text(f.sem, "f" + big + " c#FFB020 one"), text((f.mean.isEmpty() ? "" : f.mean + " · ") + "管意思", "f" + sm + " fw7 c#FFE2A6 one")), text("+", "f26 fw9 c#9AA3E0"), row("g8 r16 bg#1E3A5C b2#4CC9F0 p4,14 pl10", text(f.ph, "f" + big + " c#4CC9F0 one"), text("管读音", "f" + sm + " fw7 c#BDEBFF one"))));
        Box r = box("wrap jc g8"); int s = phone ? 50 : 66; for (final String x : f.all) { String st = x.equals(c) ? "bg#FFD23F sh4#C99A00 ring4#FFD23F59" : lv(x) > 0 ? "bg#FFF8E7 sh4#C9B98E" : "bg#1E2566 d2#5A63B8"; r.addView(id(on(say(text(x, "w" + s + " h" + s + " r14 f" + (phone ? 32 : 38) + " tc one c" + (x.equals(c) || lv(x) > 0 ? "#151A4F " : "#C9CFF58C ") + st), x + (x.equals(c) || lv(x) > 0 ? "" : "，还没学")), () -> Voice.sayChar(x)), "fm")); }
        Txt nm = text("<em>" + f.ph + "</em>字一家", "f" + (phone ? 14 : 16) + " fw8 c#C9CFF5 em#4CC9F0 one"); nm.big = 1.35f; nm.html("<em>" + f.ph + "</em>字一家"); b.addView(phone ? col("ic g4 r22 bg#232A6EB3 b2#3B44A0 p6,8", nm, r) : row("g8 r22 bg#232A6EB3 b2#3B44A0 p8,12", nm, r)); return b;
    }

    /* ---------- 描笔顺：先看米迪写一遍，再跟着描 ---------- */
    private static WriteView wv;
    static WriteView writeView() { return wv; }
    private static void trace(final Step st) {
        App.space.mode("hide"); final String c = st.c; float s = land ? Math.min(H * .5f, 380) : Math.min(W * .78f, 440); wv = St.apply(new WriteView(ctx, c), "w* h*").outline(true); final WriteView w = wv; w.setTag("write");
        final Box pad = box("over w" + n(s) + " h" + n(s) + " r36 bg#FFF8E7 b6#3DDC97 glow40#3DDC974D", new Tian(0xE6E7C98A, false), w); pad.setTag("trace"); final Runnable[] go = new Runnable[1];
        go[0] = () -> w.quiz(1.5, 1, new WriteView.On() {
            public void mistake(int k, int t) { if (k == 1) Play.mood("wow", "跟着笔顺描哦～<br><small>发光的是下一笔</small>"); } public void correct(List<float[]> p) { }
            public void complete(int t) { pad.getBackground(); St.apply(pad, "b6#FFD23F glow60#FFD23FCC"); Play.win(pad, 1); Sfx.play("ok"); Sess.cur.bonus(); Play.updHud(); Play.mood("joy", "笔顺描对啦！<br>明天来写“" + c + "”！"); Voice.say("笔顺描对啦！明天我们来写一写。"); Play.unskip(Play::next); App.later(Play::next, 2400); }
        });
        Box bar = row("jc g14", pill("spk", "听一听", () -> Voice.sayChar(c)), id(pill(null, "再看一遍笔顺", () -> { if (w.left() > 0) w.play(go[0]); }), "tdemo"));
        Play.frame(col("ic g14", pad, bar), "看米迪写一遍，<br>再跟着笔顺描！", "这个字要会写哦。看米迪写一遍，再跟着笔顺描一描。", Play.arrow(true, Play::next)); App.say(Sess.cur.say, 300); App.later(() -> w.play(go[0]), 60);
    }
    static Box pill(String ic, String t, Runnable r) { return on(say(row("jc g6 r99 bg#232A6E b3#3B44A0 p10,22 mnh56", ic == null ? null : Art.pic(ic, "w22").tint(0xFFC9CFF5), text(t, "f20 fw7 c#C9CFF5 one")), t), r); }
    /** 田字格的线 */
    static final class Tian extends View { private final android.graphics.Paint p = new android.graphics.Paint(1); Tian(int c, boolean dash) { super(ctx); St.apply(this, "w* h*"); p.setColor(c); p.setStrokeWidth(px(2)); p.setStyle(android.graphics.Paint.Style.STROKE); if (dash) p.setPathEffect(new android.graphics.DashPathEffect(new float[]{px(8), px(8)}, 0)); } @Override protected void onDraw(android.graphics.Canvas c) { float w = getWidth(), h = getHeight(); c.drawLine(w / 2, 0, w / 2, h, p); c.drawLine(0, h / 2, w, h / 2, p); } }

    /* ---------- 找一找 ---------- */
    private static void find(final Step st) {
        App.space.mode("hide"); final String c = st.c; float s = clamp(76, W * (land ? .08 : .15), 100), f = clamp(36, W * .08, 54); if (land) f = 50; final Txt q = text("", "f" + n(clamp(22, W * .044, 30)) + " fw9 c#fff tc lh1.5 sm16#BDEBFF"); q.big = 1.25f; final Runnable head = () -> q.html("把“<em>" + c + "</em>”都找出来<br><small>还有 " + st.fd.left + " 个</small>"); head.run();
        final Box all = box("wrap jc g18,22"); all.setTag("finds");
        for (List<String> g : st.fd.groups) { Box b = row("g6 p8 r22 bg#FFFFFF14"); for (final String ch : g) { final Txt t = text(ch, "w" + n(s) + " h" + n(s) + " noshr r16 bg#FFF8E7 sh5#C9B98E f" + n(f) + " fw7 c#151A4F tc one"); t.setTag("fch" + ch); on(say(t, ch), () -> tap(st, t, ch, all, head)); b.addView(t); } all.addView(b); }
        Play.frame(col("ic g22 mxw760", q, all), "“" + c + "”藏在这些词里，<br>把它都找出来！", promptOf(c) + "藏在这些词里，把它都找出来！", Play.arrow(true, Play::next)); App.say(Sess.cur.say, 300);
    }
    private static void tap(Step st, Txt t, String o, Box all, Runnable head) {
        if (st.done || !t.isEnabled()) return;
        if (o.equals(st.c)) {
            t.setEnabled(false); St.apply(t, "bg#3DDC97 sh5#1E9E68 c#0E1446"); bump(t); st.fd.left--; Sfx.play("ok"); head.run(); if (st.fd.left > 0) { Play.mood("happy", "找到一个！<br><small>还有 " + st.fd.left + " 个</small>"); return; }
            st.done = true; Play.win(all, 1); Sess.cur.bonus(); Play.updHud(); Play.mood("joy", "全找到啦！"); Voice.say("全找到啦！" + Play.vpraise()); Play.unskip(Play::next); App.later(() -> { st.done = false; Play.next(); }, 1600);
        } else { wob(t); Sfx.play("no"); Play.mood("wow", "这是“" + o + "”，<br><small>再找找“" + st.c + "”</small>"); Voice.say("这个是" + saySelf(o) + "。再找找" + saySelf(st.c)); }
    }
}
