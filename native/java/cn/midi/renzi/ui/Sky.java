package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.widget.ScrollView;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Sent;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.U;

import java.util.List;

/** 我的星空：每课是一个星座。星星亮度 = 记得多牢；该复习的星星会变暗闪烁（快熄灭了）。古诗架、小故事也在这里。 */
final class Sky {
    private Sky() { }
    private static String book; private static ScrollView sv;
    static final String BOOK = "<svg viewBox=\"0 0 24 24\"><path d=\"M3 5.5C6 4 9 4 12 6c3-2 6-2 9-.5V19c-3-1.5-6-1.5-9 .5-3-2-6-2-9-.5z\" fill=\"#FFF8E7\" stroke=\"#151A4F\" stroke-width=\"1.4\" stroke-linejoin=\"round\"/><path d=\"M12 6v13.5\" stroke=\"#151A4F\" stroke-width=\"1.4\"/><path d=\"M5.5 9h4M5.5 12h4M14.5 9h4M14.5 12h4\" stroke=\"#E0A800\" stroke-width=\"1.4\" stroke-linecap=\"round\"/></svg>";
    private static final String LOCK = "<svg viewBox=\"0 0 24 24\"><rect x=\"5\" y=\"10\" width=\"14\" height=\"10\" rx=\"2\" fill=\"#3B44A0\"/><path d=\"M8 10V7a4 4 0 018 0v3\" fill=\"none\" stroke=\"#3B44A0\" stroke-width=\"2.4\"/></svg>";

    static void show() { show(null); }
    static void show(String b) {
        App.clear(); Sess.cur = null; Lib.Lesson L0 = lessonAt(progress()); if (b != null) book = b; if (book == null || !has(book)) book = L0 != null ? L0.book : "1a"; App.space.scene("map"); draw(true); int due = dueList().size(); App.say(due > 0 ? "有 " + due + " 颗星星快熄灭了，去救救它们吧！" : "这是你的星空，点一颗星星听一听。", 400);
    }
    private static boolean has(String b) { return !lessonsOf(b).isEmpty(); }
    private static void draw(boolean toCur) {
        final int due = dueList().size(); Box in = col("g" + (phone ? 12 : 16)); View cur = null;
        if (due > 0) in.addView(row("wrap jb g12,16 r26 bg#2A1F55 b3#FF8FB1 p14,18", new Star("字", 56, 2, false, true, false, ""), text("<b>" + due + " 颗星星快熄灭了！</b><br><small>复习一下，它们就会重新亮起来</small>", "f20 lh1.4 sm16#FFC9D9 f1 mnw180"), id(btn("go|mnh88", due > Sess.RESCUE_N ? "先救 " + Sess.RESCUE_N + " 颗" : "去救它们", Play::rescue), "rescue")));
        in.addView(books(book, b -> { book = b; draw(true); })); View poems = poems(); if (poems != null) in.addView(poems);
        for (Lib.Lesson L : lessonsOf(book)) {
            boolean open = lessonOpen(L), now = L.idx == progress(); int lit = 0; for (String c : L.chars) if (lv(c) > 0) lit++;
            if (!open && lit == 0) { in.addView(row("g14 r30 bg#141848 d3#2C3488 p16,20", pic(LOCK, "w42 noshr"), col("f1", text(L.name, "f20 fw7 c#9AA3E0"), text("火箭飞到这里，就能看见这片星空", "f15 c#7B84C9")))); continue; }   // 提前探险学过的课：显示学过的星星，没学的还是锁着
            Box s = col("r30 bg#181D56 b3" + (now ? "#FFD23F glow30#FFD23F40" : "#2C3488") + " p14,18 pb10", row("jb g10", text(L.name, "f22 fw7 c#FFD23F f1 one"), text((now ? "正在学 · " : open ? "" : "提前探险 · ") + lit + " / " + L.chars.size() + " 颗点亮", "f16 c#9AA3E0 one")), stars(L, open)); if (now) cur = s; in.addView(s); View st = story(L); if (st != null) in.addView(st);
        }
        in.addView(legend()); ScrollView old = sv; int y = old == null || toCur ? 0 : old.getScrollY(); Box inner = St.apply(in, "ix p14,0 pb24 mxw864 w* sc"); sv = scroll(col("ic", inner), "f1");
        App.show("map", St.apply(col("ix p" + (land && H <= 760 ? 10 : 14) + "," + (phone ? 12 : 18) + " pb0", Top.bar("我的星空", null, Top.pill("ico.star", phone ? learnedList().size() + " 颗" : "点亮 " + learnedList().size() + " 颗"), Home::show), sv), "w* h*"), () -> draw(true));
        final ScrollView s = sv; final View cv = cur; s.post(() -> { if (cv != null && due == 0 && toCur) s.scrollTo(0, Math.max(0, cv.getTop() - (s.getHeight() - cv.getHeight()) / 2)); else if (y > 0) s.scrollTo(0, y); });   // 有快熄灭的星星时停在最上面，按钮要看得见
    }
    interface OnBook { void pick(String b); }
    /** 选哪一册：年级一排，上册下册一排，自定义字组单独一个 */
    static Box books(String cur, final OnBook on) {
        boolean cu = cur.equals("custom"); int cg = cu ? 0 : Math.max(1, gradeOf(cur)); Lib.Lesson me = lessonAt(progress()); String mb = me == null ? "1a" : me.book; Box g = box("wrap g8"), s = box("wrap g8");
        for (int k : gradesAvail()) g.addView(tab(GRADE_NAMES[k] + "年级", !cu && cg == k, false, gradeOf(mb) == k ? mb : k + "a", on)); if (!lessonsOf("custom").isEmpty()) g.addView(tab("自定义字组", cu, false, "custom", on));
        if (!cu) for (Lib.Book b : Lib.BOOKS) if (gradeOf(b.id) == cg) s.addView(tab(b.id.endsWith("a") ? "上册" : "下册", b.id.equals(cur), true, b.id, on)); return col("g8", g, cu ? null : s);
    }
    private static View tab(String t, boolean me, boolean small, final String b, final OnBook on) { return id(tab(t, me, small, () -> on.pick(b)), "bk" + b); }
    static Box tab(String t, boolean me, boolean small, Runnable r) { return on(say(row("jc r99 mnh" + (small ? 40 : 46) + " p6," + (phone ? 14 : 18) + (me ? " bg#FFE27A>#FFB830 b2#FFE27A" : " bg#FFFFFF0D b2#313A78"), text(t, "f" + (small ? 14 : 16) + " fw8 one" + (me ? " c#3A2500" : ""))), t), r); }

    /** 一课的星座：第二行反着走，连线像 S 形 */
    private static View stars(Lib.Lesson L, boolean open) {
        int n = L.chars.size(), most = phone ? 6 : 8, rows = phone ? Math.max(1, (n + most - 1) / most) : n > 8 ? 2 : 1, per = (n + rows - 1) / rows; if (!phone && per > 13) { rows = (n + 12) / 13; per = (n + rows - 1) / rows; } float z = phone ? 44 : 58, h = rows == 1 ? 150 : rows * 125; Box b = box("over h" + n(phone ? rows == 1 ? 120 : rows * 104 : h) + " m6,10"); Line ln = new Line(open); b.addView(St.apply(ln, "w* h*"));
        for (int i = 0; i < n; i++) { int r = i / per, j = i % per, cols = Math.min(per, n - r * per), xr = r % 2 == 1 ? cols - 1 - j : j; float x = cols == 1 ? 50 : 8 + xr * 84f / (cols - 1), y = (rows == 1 ? 50 : rows == 2 ? (r == 0 ? 30 : 72) : 100f * (r + .5f) / rows) + (j % 2 == 1 ? -10 : 10) * (rows == 1 ? 1.6f : rows == 2 ? 1 : 2f / rows); ln.add(x / 100, y / 100); String c = L.chars.get(i); b.addView(St.apply(Star.of(c, z, !open && lv(c) == 0), "at" + n(x) + "," + n(y))); }
        return b;
    }
    private static final class Line extends View {
        private final java.util.ArrayList<float[]> p = new java.util.ArrayList<>(); private final Paint q = new Paint(1);
        Line(boolean open) { super(ctx); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(px(2.2)); q.setColor(open ? 0x73FFD23F : 0x995A63B8); if (!open) q.setPathEffect(new android.graphics.DashPathEffect(new float[]{px(4), px(6)}, 0)); }
        void add(float x, float y) { p.add(new float[]{x, y}); }
        @Override protected void onDraw(Canvas c) { Path a = new Path(); for (int i = 0; i < p.size(); i++) { float x = p.get(i)[0] * getWidth(), y = p.get(i)[1] * getHeight(); if (i == 0) a.moveTo(x, y); else a.lineTo(x, y); } c.drawPath(a, q); }
    }
    /** 单元的最后一课下面是这个单元的小故事 */
    private static View story(Lib.Lesson L) {
        if (L.custom) return null; Lib.Lesson last = null; for (Lib.Lesson x : Lib.LESSONS) if (!x.custom && x.book.equals(L.book) && x.unit.equals(L.unit)) last = x; if (last != L) return null; final Lib.Story s = Sent.storyOf(L.book, L.unit); if (s == null) return null; int[] r = Sent.storyLit(s); Obj rd = S.obj("stories") == null ? null : S.obj("stories").obj(s.id);
        if (r[0] != r[1]) return row("g14 r30 d2#5A63B8 p14,18", pic(BOOK, "w44 noshr"), col("f1 g2", text(L.unit + "的小故事", "f19 fw7 c#D3D7F2"), text("把这个单元的星星全点亮，就能读（" + r[0] + " / " + r[1] + "）", "f14 c#AEB4DC")));
        return row("g14 r30 bg#FFD23F14 b2#FFD23F p14,18", pic(BOOK, "w44 noshr"), col("f1 g2", text("小故事《" + s.title + "》", "f19 fw7"), text(rd != null ? "读过 " + rd.i("n") + " 次，再读一遍吧" : "新故事！读给米迪听", "f14 c#C9CFF5")), id(btn("go|noshr mnh64", rd != null ? "再读" : "去读", () -> StoryUi.story(s.id, "map")), "story_" + s.id));
    }
    private static View poems() {
        if (set().isFalse("poems")) return null; Box l = box("wrap g10"); for (final Lib.Story p : Lib.POEMS) if (p.book.equals(book)) { Obj r = S.obj("poems") == null ? null : S.obj("poems").obj(p.id); l.addView(id(on(say(col("is jc g2 mnh88 mnw" + (phone ? 130 : 150) + " p10,18 r18 bg#FFFFFF14 b2" + (r != null ? "#3DDC9799" : "#AAB3E059"), text(p.title + (r != null ? " <em>✓</em>" : ""), "f26 fw4 lh1.2 em#3DDC97"), text((p.kind.equals("古诗") ? p.author : p.kind) + (r != null ? " · 读过 " + r.i("n") + " 次" : ""), "f13 c#9AA3E0")), p.title), () -> StoryUi.poem(p.id, "map")), "poem_" + p.id)); }
        return l.getChildCount() == 0 ? null : col("g10 r22 bg#FFF8E714 b2#FFD23F59 p14,16", box("wrap g4,10", pic(BOOK, "w34"), text("古诗和儿歌", "f22 fw7 c#FFD23F"), text("米迪读一句，你跟着读一句", "f15 c#9AA3E0")), l);
    }
    static View legend() {
        Box b = box("wrap jc g10,14"); for (int l : STAGE_LV) b.addView(col("ic g3", new Star("字", 42, l, false, false, false, ""), text(STAGE[l], "f13 c#AAB3E0"))); b.addView(col("ic g3", new Star("字", 42, 3, false, false, true, ""), text("会写了", "f13 c#AAB3E0")));
        return col("ic g8 mt6", b, row("jc g8", new Star("字", 30, 2, false, true, false, ""), text("一闪一闪变暗 = 快熄灭了，该复习啦", "f15 c#C9CFF5 lh1.4")));
    }

    /* ---------- 看一个字 ---------- */
    static void look(final String c) {
        Lib.Zi x = info(c); Lib.Lesson L = Lib.CH.containsKey(c) ? lessonAt(Lib.CH.get(c).lesson) : null; float s = Math.min(W * .54f, land ? 150 : 210); String say = audioOn() ? null : "请大人读：" + promptOf(c);
        App.modal(true, row("jc w" + n(s) + " h" + n(s) + " r18 bg#5AD8FF12 b2#5AD8FFCC glow28#5AD8FF4D", text(c, "f" + n(s * .72f) + " fw4 lh1.02 one tsh1#5AD8FF")), text(x.py, "f34 fw8 c#FFD54A one"), say != null ? text(say, "f16 c#AAB3E0") : id(btn("|r99", Art.pic("spk", "w24").tint(-1), "听读音", () -> Voice.sayChar(c)), "lksay"), x.emoji.isEmpty() ? null : text(x.emoji, "f44"), Learn.words(c, true),
                x.alt.isEmpty() ? null : text("多音字：" + U.join(x.alt, "，"), "f17 c#C9CFF5 tc"), x.story.isEmpty() ? null : text("<b>记一记：</b>" + x.story, "f17 lh1.6 c#D8DCF7 tc"), text(STAGE[lv(c)] + (canWrite(c) ? " · 会写了" : "") + " · 下次复习：" + nextLabel(c) + (L != null ? " · " + L.bookName + " " + L.name : ""), "f14 c#AAB3E0 tc lh1.5"), id(btn("ghost", "关上", App::closeModal), "mclose")); Voice.sayChar(c);
    }
}
