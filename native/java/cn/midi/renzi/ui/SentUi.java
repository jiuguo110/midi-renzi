package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Sent;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;
import cn.midi.renzi.core.U;

/** 读一句话：今天新学的字标黄，没学过的字头上有拼音。小故事、古诗也用这里的字格和三个圆按钮。 */
final class SentUi {
    private SentUi() { }
    static final String MIC = "<svg viewBox=\"0 0 24 24\"><rect x=\"8.5\" y=\"2.5\" width=\"7\" height=\"12\" rx=\"3.5\" fill=\"#fff\"/><path d=\"M5 11a7 7 0 0014 0M12 18v3.5\" stroke=\"#fff\" stroke-width=\"2.2\" fill=\"none\" stroke-linecap=\"round\"/></svg>", TICK = "<svg viewBox=\"0 0 24 24\"><path d=\"M5 12.5l4.5 4.5L19 7.5\" fill=\"none\" stroke=\"#fff\" stroke-width=\"3.2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>";
    private static Box page; private static Step msgOf; private static String msg = "";

    /** 一个字格：上面拼音（空的也占位），下面字 */
    static View cell(String c, String py, float f, String color, boolean fresh, float min) { return col("ic mnw" + n(f * min), text(py, "f" + n(clamp(12, f * .32, 16)) + " fw7 c#5A63B8 one tc lh1.3"), text(c, "f" + n(f) + " c" + color + " one tc lh1.12" + (fresh ? " bg#FFE27A r10 ring3#FFD23F" : ""))); }
    static View punct(String c, float f) { return text(c, "f" + n(f * .9f) + " c#151A4F one se mb2"); }
    static View dot(String c, String t) { return row("g6", gap("w12 h12 r6 bg" + c), text(t, "f14 fw7 c#C9CFF5 one")); }

    static void show(final Step st) {
        App.space.mode("hide"); boolean as = asrOn(); if (msgOf != st) { msgOf = st; msg = ""; } float f = land ? Math.min(clamp(40, W * .08, 64), H * .085f) : clamp(phone ? 34 : 40, W * .08, 64); if (H <= 700 && phone) f = 30; Box line = box("wrap jc ie g4,2 r16 bg#FFF1C2 ring4#FFD23F p10,12"); boolean unk = false; int i = 0;
        for (String c : U.chars(st.line)) { if (!U.isHan(c)) { line.addView(punct(c, f)); continue; } boolean fresh = st.nw.contains(c), known = lv(c) > 0 || fresh, gold = st.gold != null && i < st.gold.length && st.gold[i]; i++; unk |= !known; line.addView(cell(c, known ? "" : info(c).py, f, gold ? "#E0A800" : known ? "#151A4F" : "#7F86B5", fresh, 1.15f)); }
        page = id(col("ix r30 bg#FFF8E7 sh10#C9B98E p" + (phone ? "10,8" : "18,16") + " mxw860", line), "sentp");
        Box main = col("ic g10", DictUi.tag("用今天学的字，读一句话"), page, row("jc g18 mt8", dot("#FFD23F", "今天学的字"), unk ? dot("#7F86B5", "没学过，看拼音") : null), text(msg, "f17 fw7 tc mnh24 c" + (msg.startsWith("读得") ? "#45E3B5" : "#FFB08A")));
        Box b = btns(as, st.listening, !as || st.tries >= 1, () -> Voice.say(st.line), () -> mic(st), () -> done(st, null));
        Play.frame(main, st.listening ? "米迪在听……" : as ? "用今天学的字读一句话！<br><small>按麦克风读给我听</small>" : "读给爸爸妈妈听！<br><small>读完点“读好了”</small>", msg.isEmpty() ? (as ? "用今天学的字，读一句话。按麦克风，读给米迪听。" : "用今天学的字，读一句话，读给爸爸妈妈听。") : "", b); if (msg.isEmpty()) App.say(Sess.cur.say, 400);
    }
    /** 右下角：听一遍、麦克风、读好了 */
    static Box btns(boolean mic, boolean on, boolean ok, Runnable hear, Runnable talk, Runnable good) {
        float a = phone ? 88 : 92, m = phone ? 96 : 128, k = phone ? 90 : 112; if (land && H <= 760) { m = 112; k = 104; } if (phone && ok && mic) { a = 72; m = 80; k = 76; }
        Box e = id(on(say(row("jc noshr w" + n(a) + " h" + n(a) + " r99 bg#FFD23F b5#fff sh7#C99A00", Art.pic("ear", "w" + n(a * .46))), "听米迪读一遍"), hear), "sear"), c = mic ? id(on(say(row("jc noshr w" + n(m) + " h" + n(m) + " r99 bg" + (on ? "#FF5F8F" : "#3DDC97") + " b6#fff sh9" + (on ? "#A9344C" : "#1E9E68"), pic(MIC, "w" + n(m * .47))), "读给米迪听"), talk), "smic") : null; if (on && c != null) pulse(c, 1.08f, 1000);
        Box g = ok ? id(on(say(col("ic jc noshr w" + n(k) + " h" + n(k) + " r99 bg#FF6B6B b6#fff sh9#B83E4E", pic(TICK, "w" + n(k * .41)), text("读好了", "f" + (phone ? 14 : 18) + " fw9 one")), "读好了"), good), "sok") : null; return row("ie noshr g" + (phone ? 8 : 14), e, c, g);
    }
    private static void done(final Step st, String praise) {
        if (st.done) return; st.done = true; int s0 = S.i("stars"); Sess.cur.played("sents"); Sfx.play("ok"); Voice.say(praise == null ? Play.vpraise() : praise); Play.updHud(); App.fx.boom(page, true); if (S.i("stars") > s0) App.fx.starsTo(page, Play.stars, 2, Play::bumpStars); Play.mood("joy", "读得真好！"); App.later(Play::next, 1500);
    }
    private static void mic(final Step st) {
        if (st.done) return; if (st.listening) { Ears.stop(); st.listening = false; msg = ""; show(st); return; } st.listening = true; msg = "米迪在听，读完停一下……"; show(st);
        Ears.start((s, tx, err) -> {
            if (Play.cur() != st || st.done || !st.listening) return; if (!s.equals("result") && !s.equals("error")) return; st.listening = false; if (s.equals("error")) { st.tries++; msg = asrErrText(err); show(st); return; }
            Sent.Match m = Sent.match(st.line, tx); st.gold = m.gold; if (m.ratio >= .6) { msg = "读得真好！"; show(st); done(st, null); } else if (++st.tries >= 2) { msg = "读得很认真！"; show(st); done(st, "读得很认真！"); } else { msg = "米迪没听清，听米迪读一遍，再读一次吧。"; show(st); Voice.say("米迪没听清。听我读一遍：" + st.line + "你再读一次吧。"); }
        });
    }
}
