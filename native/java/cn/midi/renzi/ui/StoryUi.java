package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Rest;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sent;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.List;

/** 小故事和古诗儿歌：一句一句读给米迪听，读对的字变金色，没学过的字头上有拼音。没有语音识别就读完点“读好了”。不算对错。 */
final class StoryUi {
    private StoryUi() { }
    private static final String PLAY = "<svg viewBox=\"0 0 24 24\"><path d=\"M8 5l9 7-9 7z\" fill=\"#151A4F\"/></svg>", OK = "<svg viewBox=\"0 0 24 24\"><path d=\"M6.5 12.5l3.5 3.5 7.5-8\" fill=\"none\" stroke=\"#fff\" stroke-width=\"3\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>";
    /** 正在读的这一篇 */
    static final class Now { Lib.Story s; boolean poem, listening, fin; int i, tries, add; boolean first; boolean[] done; boolean[][] gold; String from, msg = ""; List<Core.Badge> badges; }
    static Now cur; private static View nowLine; private static android.widget.ScrollView sv;

    static void story(String id, String from) { open(Sent.byId(Lib.STORIES, id), false, from); }
    static void poem(String id, String from) { open(Sent.byId(Lib.POEMS, id), true, from); }
    private static void open(final Lib.Story s, final boolean poem, final String from) {
        if (s == null || Rest.gate(() -> open(s, poem, from))) return; App.clear(); Sess.cur = null; Now n = cur = new Now(); n.s = s; n.poem = poem; n.from = from; n.done = new boolean[s.lines.size()]; n.gold = new boolean[s.lines.size()][]; App.space.scene("session"); App.space.mode("hide"); draw();
        App.say(poem ? s.title + "。" + s.author.replace(" · ", "，") + "。米迪读一句，你跟着读一句。" + s.lines.get(0) : "小故事，" + s.title + "。" + (asrOn() ? "一句一句读给米迪听吧！先读第一句。" : "一句一句读出来，读完一句点一下“读好了”。"), 400);
    }
    private static boolean opener(String c) { return "“‘（《".contains(c); }
    /** 一句。标点不单独换行：和前一个字放在一起；前引号和后一个字放在一起 */
    private static Box line(final int k, float f, boolean plain) {
        final Now n = cur; String l = n.s.lines.get(k); boolean dn = n.done[k], me = k == n.i && !dn && !plain; Box t = box("wrap ie" + (n.poem ? "" : " f1")), g = null; int h = 0; List<String> cs = U.chars(l);
        for (int i = 0; i < cs.size(); i++) {
            String c = cs.get(i); View v; if (!U.isHan(c)) v = SentUi.punct(c, f); else { boolean known = lv(c) > 0, gold = n.gold[k] != null && h < n.gold[k].length && n.gold[k][h]; h++; v = SentUi.cell(c, known ? "" : Sent.storyPy(n.s, c), f, gold ? "#E0A800" : known ? "#151A4F" : "#7F86B5", false, n.poem ? 1.5f : 1.15f); }
            if (g != null && ((!U.isHan(c) && !opener(c)) || (i > 0 && opener(cs.get(i - 1))))) g.addView(v); else { g = row("ie", v); t.addView(g); }
        }
        int m = phone ? 22 : 28; View mark = dn ? row("jc noshr w" + m + " h" + m + " r" + m + " bg#3DDC97", pic(OK, "w" + (m - 8))) : me ? row("jc noshr w" + m + " h" + m + " r" + m + " bg#FFD23F", pic(PLAY, "w" + (m - 8))) : gap("noshr w" + m + " h" + m);
        Box b = row((n.poem ? "jc " : "") + "g" + (phone ? 6 : 10) + " r16 p" + (phone ? "4,6" : "6,10") + (me ? " bg#FFF1C2 ring4#FFD23F" : ""), mark, t); if (me) nowLine = b; b.setTag("stline" + k); return on(say(b, "第" + (k + 1) + "句：" + l), () -> { if (cur == n && !n.listening) { if (!n.fin && !n.done[k]) { n.i = k; n.tries = 0; n.msg = ""; draw(); } Voice.say(n.s.lines.get(k)); } });
    }
    private static Box paper(float f, boolean small, int mxw) { Box p = col("ix r" + (phone ? 22 : 30) + " bg#FFF8E7 sh10#C9B98E g" + (land || phone ? 2 : 6) + " p" + (phone ? "10,8" : land ? "12,16" : "18,16") + " mxw" + mxw + " mnw" + n(Math.min(W - 40, 620))); for (int k = 0; k < cur.s.lines.size(); k++) p.addView(line(k, f, small)); return p; }
    /** 句子多、屏幕矮时把字调小一点，整篇一屏放下（最小 26） */
    private static Box fit(float f, float min, float room, boolean small, int mxw) { int w = px(Math.min(W - 36, mxw)); Box p; while (true) { p = paper(f, small, mxw); p.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), 0); if (p.getMeasuredHeight() / D <= room || f <= min) return p; f = Math.max(min, f - 2); } }

    private static void draw() {
        final Now n = cur; if (n == null) { Home.show(); return; } if (n.fin) { end(); return; } boolean as = asrOn(), low = land && H <= 760; nowLine = null; Lib.Story s = n.s; String bk = ""; for (Lib.Book b : Lib.BOOKS) if (b.id.equals(s.book)) bk = b.name;
        Box dots = row("g6 noshr"); for (int k = 0; k < n.done.length; k++) dots.addView(gap("w14 h14 r7 " + (n.done[k] ? "bg#3DDC97" : k == n.i ? "bg#FFD23F ring4#FFD23F59" : "bg#3B44A0"))); if (phone && n.done.length > 6) dots.setVisibility(View.GONE);
        Box top = Top.bar((n.poem ? s.kind : "小故事") + " · " + s.title, n.poem ? s.author : bk + " · " + s.unit, dots, StoryUi::back), legend = row("jc g18 mt8", SentUi.dot("#E0A800", "读对的字"), SentUi.dot("#7F86B5", "没学过，看拼音")); View msg = text(n.msg, "f17 fw7 tc mnh24 c" + (n.msg.startsWith("读得") ? "#45E3B5" : "#FFB08A"));
        Box p = fit(land ? Math.min(H * .056f, 48) : H <= 700 && phone ? 28 : clamp(32, W * .07, 52), 26, H - (land ? 60 + 128 + 74 : phone ? 48 + 130 + 90 : 74 + 150 + 100), false, land ? 900 : 720);
        Box bs = SentUi.btns(as, n.listening, !as || n.tries >= 1, () -> Voice.say(n.s.lines.get(n.i)), StoryUi::mic, () -> { if (cur == n && !n.done[n.i]) { Sfx.play("ok"); Voice.say(Play.vpraise()); boolean[] g = null; if (!asrOn()) { g = new boolean[U.chars(n.s.lines.get(n.i)).size()]; java.util.Arrays.fill(g, true); } lineDone(n.i, g); } }); if (as && n.tries >= 1 && !n.poem) bs.getChildAt(0).setVisibility(View.GONE);
        String bub = n.listening ? "米迪在听……" : n.poem ? "米迪读一句，<br><small>你跟着读一句" + (as ? "，按麦克风" : "，读完点“读好了”") + "</small>" : "读这一句：<br><small>" + (as ? "按麦克风读给我听" : "读完点“读好了”") + "</small>";
        sv = scroll(col("jc ic g" + (land ? 6 : 12) + " p10,0", p, legend, msg), "f1"); App.show("story", St.apply(col("ix p" + (low ? 10 : 14) + ",18 pb0", top, sv, foot(bub, "happy", bs, () -> { if (cur == n) Voice.say(n.s.lines.get(n.i)); })), "w* h*"), StoryUi::draw); final View v = nowLine; if (v != null) v.post(() -> v.requestRectangleOnScreen(new android.graphics.Rect(0, 0, v.getWidth(), v.getHeight()), true));
    }
    private static Box foot(String bub, String mood, View right, Runnable tap) {
        boolean low = land && H <= 760; float mw = low ? 96 : clamp(84, W * .14, 124), f = phone ? 16 : clamp(18, W * .032, 24); Play.midi = Art.midi(mood, "w" + n(mw) + " noshr"); on(say(Play.midi, "听米迪读这一句"), tap); Play.bub = text(bub, "f" + n(f) + " fw9 c#151A4F lh1.35 bg#fff r20 p12,16 sh6#C9CFF5 mb" + (low ? 50 : clamp(40, W * .07, 60)) + " sm" + n(f * .68f) + "#5A63B8 mxw360"); if (phone && right instanceof Box && ((Box) right).getChildCount() > 1) { St.apply(Play.bub, "mb8 se"); return col("ix p4,0 pb12", Play.bub, row("ie jb g8", Play.midi, right)); }   // 手机窄，话放在按钮上面
        return row("ie jb g12 p4,0 pb" + (low ? 10 : 16), row("ie g10 f1", Play.midi, Play.bub), right);
    }
    private static void lineDone(int k, boolean[] gold) {
        final Now n = cur; n.done[k] = true; if (gold != null) n.gold[k] = gold; n.tries = 0; n.msg = ""; int nx = -1; for (int i = n.done.length - 1; i >= 0; i--) if (!n.done[i]) nx = i; if (nx < 0) { finish(); return; } n.i = nx; if (Rest.gate(() -> { if (cur == n) { draw(); lead(); } })) return; draw(); lead();
    }
    /** 古诗儿歌：每一句米迪先读，孩子再跟着读 */
    private static void lead() { final Now n = cur; if (n == null || !n.poem) return; final int k = n.i; App.later(() -> { if (cur == n && n.i == k && !n.fin) Voice.say(n.s.lines.get(k)); }, 1100); }
    private static void mic() {
        final Now n = cur; if (n == null || n.done[n.i]) return; if (n.listening) { Ears.stop(); n.listening = false; n.msg = ""; draw(); return; } final int k = n.i; final String line = n.s.lines.get(k); n.listening = true; n.msg = "米迪在听，读完停一下……"; draw();
        Ears.start((st, tx, err) -> {
            if (cur != n || !n.listening) return; if (!st.equals("result") && !st.equals("error")) return; n.listening = false; if (st.equals("error")) { n.tries++; n.msg = asrErrText(err); draw(); return; } final Sent.Match m = Sent.match(line, tx); n.gold[k] = m.gold;
            if (m.ratio >= .6) { Sfx.play("ok"); Voice.say(Play.vpraise()); n.done[k] = true; n.msg = "读得真好！"; draw(); App.later(() -> { if (cur == n) lineDone(k, m.gold); }, 1100); }
            else if (++n.tries >= 2) { n.msg = "读得很认真！我们读下一句。"; draw(); Voice.say(n.msg); App.later(() -> { if (cur == n) lineDone(k, m.gold); }, 1400); }   // 读了两次还没听清，不为难孩子：读对的字点亮，接着读下一句
            else { n.msg = "米迪没听清，听米迪读一遍，再读一次吧。"; draw(); Voice.say("米迪没听清。听我读一遍：" + line + "你再读一次吧。"); }
        });
    }
    private static void finish() {
        Now n = cur; if (n.fin) return; n.fin = true; n.first = S.obj(n.poem ? "poems" : "stories") == null || S.obj(n.poem ? "poems" : "stories").obj(n.s.id) == null; n.add = Sent.finish(n.s, n.poem); n.badges = n.poem ? null : checkBadges(); save(); end(); App.fx.confetti(); Sfx.play("win");
        App.say(n.poem ? "《" + n.s.title + "》读完啦！" + (n.first ? "你跟米迪读完了一首" + (n.s.kind.equals("古诗") ? "古诗" : "儿歌") + "，真棒！" : "多读几遍，就能背下来啦！") : "故事读完啦！" + (n.first ? "你自己读完了一个故事，真了不起！" : "又读了一遍，读得越来越好了！"), 400);
    }
    private static void end() {
        final Now n = cur; boolean low = land && H <= 760; App.space.scene("done"); float s = low ? 112 : clamp(110, W * .17, 150); Box m = col("jc ic g" + (low ? 8 : 16) + " p10,0", text("《" + n.s.title + "》读完啦！", "f" + n(low ? 40 : clamp(30, W * .06, 52)) + " fw9 c#FFD23F tc"), row("jc g6", Art.pic("ico.star", "w34"), n.add > 0 ? text("+" + n.add, "f32 fw9 one") : text("今天练习的星星拿满啦", "f18 fw7 c#C9CFF5")), fit(land ? 32 : clamp(24, W * .05, 36), 20, land ? H - 400 - (n.badges != null && !n.badges.isEmpty() ? 74 : 0) : H * .46f, true, land ? 900 : 720));
        if (n.badges != null && !n.badges.isEmpty()) { StringBuilder q = new StringBuilder(); for (Core.Badge b : n.badges) q.append(q.length() > 0 ? "、" : "").append(b.name); m.addView(row("g14 r20 bg#FFD54A1F b1#FFD54A73 p8,20", Art.pic("medal." + n.badges.get(0).id + ".1", "w44"), text("获得新奖章：" + q, "f19 fw8"))); }
        Box r = row("jc g12", id(btn("mint big|mnh88 p12," + (phone ? 20 : 40), "再读一遍", () -> open(n.s, n.poem, n.from)), "again")); if (n.poem) r.addView(id(btn("ghost big|mnh88 p12," + (phone ? 16 : 40), "听米迪读一遍", () -> Voice.say(n.s.title + "。" + U.join(n.s.lines, ""))), "poemall")); boolean below = land && W >= 900; if (!below) m.addView(r);   // 横屏高度不够：按钮放到最下面一排
        View home = id(on(say(row("jc noshr w" + n(s) + " h" + n(s) + " r" + n(s) + " b" + (low ? 5 : 6) + "#fff bg#4CC9F0 sh" + (low ? 7 : 10) + "#2A8CB0", pic(Art.HOME, "w" + n(s * .48)).tint(-1)), "回去"), StoryUi::back), "home");
        App.show("story", St.apply(col("ix p" + (low ? 10 : 14) + ",18 pb0", scroll(m, "f1"), foot(n.poem ? (n.first ? "读完一首啦！" : "越读越熟啦！") : n.first ? "你自己读完了<br>一个故事！" : "读得越来越好了！", "joy", below ? row("ie noshr g24", r, home) : home, () -> Voice.say(U.join(n.s.lines, "")))), "w* h*"), StoryUi::draw);
    }
    static void back() { Ears.stop(); Now n = cur; cur = null; if (n == null || n.from.equals("home")) Home.show(); else Sky.show(n.s.book); }
}
