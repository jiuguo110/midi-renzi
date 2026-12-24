package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;

import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.U;
import cn.midi.renzi.core.Week;

import java.util.ArrayList;
import java.util.List;

/** 存成图片：周报图片、练字纸。存进相册的“米迪认字”。 */
final class Print {
    private Print() { }
    private static String tip() { return Store.hasFileBackup() ? "存到相册：相册 → 米迪认字。" : "这台平板的系统版本不能直接保存，请截图。"; }
    private static View img(Bitmap b, String label, String st) { ImageView i = new ImageView(ctx); i.setImageBitmap(b); i.setAdjustViewBounds(true); i.setScaleType(ImageView.ScaleType.FIT_XY); return St.apply(say(i, label), st + " ar" + b.getWidth() / (float) b.getHeight()); }
    private static View btns(String ok, final Runnable save) { boolean can = Store.hasFileBackup(); return box("wrap jc g12", id(btn("go", can ? ok : "知道了", () -> { if (!can) App.closeModal(); else save.run(); }), "imgsave"), id(btn("ghost", "关闭", App::closeModal), "mclose")); }

    /* ---------- 周报图片：竖版 1080 宽，微信里一屏看完 ---------- */
    private static Canvas g; private static Paint p; private static final int W0 = 1080, P = 60, CW = W0 - P * 2;
    private static void t(String s, float x, float y, float size, int col, boolean b) { p.setStyle(Paint.Style.FILL); p.setTypeface(b ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT); p.setTextSize(size); p.setColor(col); g.drawText(s, x, y, p); }
    private static void card(float x, float y, float w, float h, float r, int fill, int line) { p.setStyle(Paint.Style.FILL); p.setColor(fill); g.drawRoundRect(x, y, x + w, y + h, r, r, p); if (line != 0) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(line); g.drawRoundRect(x, y, x + w, y + h, r, r, p); } }
    private static List<String> wrap(String s, float size, float w) { p.setTypeface(Typeface.DEFAULT); p.setTextSize(size); return Cert.wrap(p, s, w); }
    static Bitmap week() {
        Week w = Week.info(); final Week.Data cur = w.cur; Bitmap big = Bitmap.createBitmap(W0, 3000, Bitmap.Config.RGB_565); g = new Canvas(big); p = new Paint(1); final int ink = 0xFF151A4F, mu = 0xFF6B73B0, ln = 0xFFDDE1F7, wh = 0xFFFFFFFF; g.drawColor(0xFFF4F6FF);
        p.setColor(ink); g.drawRect(0, 0, W0, 230, p); t(kidName(S) + " 的认字周报", P, 110, 54, 0xFFFFD23F, true); t(Parent.md(w.ws) + " – " + Parent.md(w.we) + " · 米迪认字", P, 170, 34, 0xFFC9CEF5, false); float y = 270;
        card(P, y, CW, 200, 26, wh, ln); t("这周学了 " + cur.studied + " 天", P + 36, y + 70, 44, ink, true); t(w.missed.isEmpty() ? cur.studied > 0 ? "到今天为止每天都学了" : "这周还没开始" : U.join(w.missed, "、") + "没学", P + 36, y + 120, 30, mu, false);
        for (int i = 0; i < 7; i++) { Week.Day x = cur.days.get(i); float cx = P + 86 + i * ((CW - 172) / 6f), cy = y + 160; p.setStyle(Paint.Style.FILL); p.setColor(x.on ? 0xFF3DDC97 : x.fut || x.pre ? 0xFFE9ECFA : x.today ? 0xFFFFE9A8 : 0xFFFFC9C9); g.drawCircle(cx, cy, 17, p); p.setTextAlign(Paint.Align.CENTER); t("" + "一二三四五六日".charAt(i), cx + 34, cy + 9, 24, mu, false); p.setTextAlign(Paint.Align.LEFT); } y += 230;
        String[][] ts = {{"新认识的字", "" + cur.nw, "学到" + w.L.bookName + "“" + w.L.name + "”"}, {"会写的字", "" + Parent.writeCount(), cur.dn > 0 ? "这周听写 " + cur.dn + " 个，写对 " + cur.dok + " 个" : "这周还没听写"}, {"答题答对", w.acc < 0 ? "—" : w.acc + "%", w.accTip}, {"每天用时", w.mins + " 分钟", cur.studied > 0 ? "学了的日子平均" : "这周还没学"}}; int[] tc = {0xFFE0A800, 0xFF1F9BCF, 0xFF1FAA6B, 0xFF7C5CE0}; float tw = (CW - 30) / 2f, th = 250;
        for (int i = 0; i < 4; i++) { float x = P + i % 2 * (tw + 30), yy = y + i / 2 * (th + 30); card(x, yy, tw, th, 26, wh, ln); t(ts[i][0], x + 30, yy + 56, 30, mu, false); t(ts[i][1], x + 30, yy + 146, 76, tc[i], true); int k = 0; for (String l : U.head(wrap(ts[i][2], 26, tw - 60), 2)) t(l, x + 30, yy + 196 + k++ * 34, 26, mu, false); } y += th * 2 + 60;
        List<Object> H = S.arr("levels"); if (H != null && !H.isEmpty()) { Obj a = (Obj) H.get(H.size() - 1), b = H.size() > 1 ? (Obj) H.get(H.size() - 2) : null; card(P, y, CW, 120, 26, wh, ln); t("识字量测试：大约认识 " + a.i("n") + " 个字", P + 36, y + 58, 36, ink, true); t(a.str("d") + (b == null ? "" : "，比上次" + (a.i("n") >= b.i("n") ? "多 " + (a.i("n") - b.i("n")) : "少 " + (b.i("n") - a.i("n"))) + " 个"), P + 36, y + 100, 28, mu, false); y += 150; }
        int rows = (w.wl.size() + 2) / 3; float hh = w.wl.isEmpty() ? 150 : 100 + rows * 150; card(P, y, CW, hh, 26, wh, ln); t("这周反复出错的字", P + 36, y + 62, 36, ink, true); if (w.wl.isEmpty()) t(cur.a > 0 ? "这周没有答错的字。" : "这周还没有答题记录。", P + 36, y + 115, 30, mu, false);
        for (int i = 0; i < w.wl.size(); i++) { String c = w.wl.get(i); float cw = (CW - 112) / 3f, x = P + 36 + i % 3 * (cw + 20), yy = y + 92 + i / 3 * 150; card(x, yy, cw, 130, 18, 0xFFFFF4E0, 0); t(c, x + 18, yy + 98, 84, ink, false); Week.Wrong e = cur.wc.get(c); List<String> l = new ArrayList<>(U.head(wrap(Week.why(e), 24, cw - 130), 2)); l.add(e.n + " 次"); int k = 0; for (String s : l) t(s, x + 118, yy + 46 + k++ * 30, 24, 0xFF8A5A00, false); } y += hh + 30;
        List<String> ls = new ArrayList<>(); List<Boolean> first = new ArrayList<>(); for (String s : w.plan) { boolean f = true; for (String l : wrap(s, 30, CW - 110)) { ls.add(l); first.add(f); f = false; } } float ph = 100 + ls.size() * 46; card(P, y, CW, ph, 26, 0xFFFFF8E7, 0xFFF1E2BC); t("下周米迪会这样安排", P + 36, y + 62, 36, ink, true); for (int k = 0; k < ls.size(); k++) { if (first.get(k)) { p.setColor(0xFFE0A800); g.drawCircle(P + 50, y + 104 + k * 46, 6, p); } t(ls.get(k), P + 72, y + 114 + k * 46, 30, ink, false); } y += ph + 30;
        String ws = Parent.wishWeek(w.ws, w.we); if (!ws.isEmpty()) { List<String> l = wrap(ws, 30, CW - 72); float h = 90 + l.size() * 42; card(P, y, CW, h, 26, wh, ln); t("心愿单", P + 36, y + 62, 36, ink, true); int k = 0; for (String s : l) t(s, P + 36, y + 108 + k++ * 42, 30, ink, false); y += h + 30; }
        p.setTextAlign(Paint.Align.CENTER); t("米迪认字 · " + U.today() + " 生成", W0 / 2f, y + 30, 26, 0xFF9AA3E0, false); y += 60; Bitmap out = Bitmap.createBitmap(big, 0, 0, W0, (int) Math.min(3000, y)); if (out != big) big.recycle(); g = null; return out;
    }
    static void showWeek() {
        final Bitmap b = week(); App.modal(true, text("这周的周报", "f22 fw8"), img(b, "周报图片", "w" + n(Math.min(Math.min(W - 90, 380), H * .58f * b.getWidth() / b.getHeight())) + " noshr"), text(tip() + "存好后在微信里选这张图发出去。", "f14 c#AAB3E0 tc lh1.5"), btns("保存到相册", () -> { if (Store.saveImage(b, "米迪认字周报-" + kidName(S) + "-" + U.today() + ".png")) { App.toast("保存好了：相册 → 米迪认字"); App.closeModal(); } else App.toast("没保存成功，请截图"); }));
    }

    /* ---------- 练字纸：A4 竖版田字格，一行一个字 ---------- */
    static final int SW = 1654, SH = 2339, M = 100, COLS = 8, ROWS = 9, GRAY = 3;
    static final class Src { final String k, name; final List<String> cs; Src(String k, String name, List<String> cs) { this.k = k; this.name = name; this.cs = cs; } }
    static List<Src> sources() {
        Week w = Week.info(); List<String> dk = new ArrayList<>(), wk = new ArrayList<>(w.wl); if (S.arr("dicts") != null) for (Object o : S.arr("dicts")) { Obj r = (Obj) o; if (r.str("d").compareTo(w.ws) >= 0 && r.str("d").compareTo(w.we) <= 0) for (String c : U.chars(r.isTrue("cs") ? r.str("cs") : r.str("wrong"))) if (!dk.contains(c)) dk.add(c); } for (String c : w.cur.wc.keySet()) if (!wk.contains(c)) wk.add(c); Lib.Lesson L = DictL.dictLesson();
        List<Src> s = new ArrayList<>(); s.add(new Src("wrong", "错字本", DictL.dictPool("wrong"))); s.add(new Src("dict", "这周听写的字", dk)); s.add(new Src("week", "这周答错的字", wk)); s.add(new Src("lesson", "这一课要会写的字" + (L == null ? "" : "（" + L.name + "）"), L == null ? new ArrayList<>() : U.chars(DictL.lessonWrite(L)))); return s;
    }
    static View panel() {
        Box b = box("wrap g10"); for (final Src s : sources()) { Box x = btn(s.cs.isEmpty() ? "ghost" : "", s.name + "（" + s.cs.size() + "）", () -> go(s.name, s.cs)); if (s.cs.isEmpty()) { x.setEnabled(false); x.setAlpha(.45f); } b.addView(id(x, "sheet_" + s.k)); } final android.widget.EditText in = input("", "例如：秋季苹果", 60, false); id(in, "sh-in");
        return Parent.panel(Parent.h3("练字纸"), Parent.small("把字排成田字格练字纸，一行一个字：第一格是范字，后面三格描红，剩下的自己写。保存到相册后可以打印（A4 纸）。每张 " + ROWS + " 个字，字多会分成几张。"), b, text("或者自己写几个字", "f15 fw8"), St.apply(in, "mxw420"), box("wrap", id(btn("ghost", "用这些字做练字纸", () -> { List<String> c = U.hanOnly(in.getText().toString()); if (c.isEmpty()) App.toast("先写几个字"); else go("自己选的字", c); }), "sheet_own")));
    }
    static void week(List<String> cs) { go("这周答错的字", cs); }
    static void go(String name, List<String> all) {
        if (all.isEmpty()) { App.toast("这里还没有字"); return; } App.hideKeys(); final List<String> cs = U.head(all, 45); String ttl = name.replaceAll("（.*$", ""); final List<Bitmap> ps = new ArrayList<>(); int n = (cs.size() + ROWS - 1) / ROWS;   // 最多 5 张
        for (int i = 0; i < n; i++) ps.add(sheet(cs.subList(i * ROWS, Math.min(cs.size(), (i + 1) * ROWS)), i, n, ttl)); Box im = col("ic g10"); for (int i = 0; i < n; i++) im.addView(img(ps.get(i), "练字纸第 " + (i + 1) + " 张", "w" + n(Math.min(W - 90, 380)) + " noshr"));
        App.modal(true, text("练字纸 · " + ttl, "f22 fw8 tc"), text(cs.size() + " 个字：" + U.join(cs, "") + (n > 1 ? "，共 " + n + " 张" : ""), "f15 tc lh1.5"), im, text(tip() + "打印时选 A4 纸、“适合页面”。", "f14 c#AAB3E0 tc lh1.5"), btns("保存到相册" + (n > 1 ? "（" + n + " 张）" : ""), () -> { int ok = 0; for (int i = 0; i < ps.size(); i++) if (Store.saveImage(ps.get(i), "米迪认字练字纸-" + kidName(S) + "-" + U.today() + (ps.size() > 1 ? "-" + (i + 1) : "") + ".png")) ok++; if (ok > 0) { App.toast("保存好了 " + ok + " 张：相册 → 米迪认字"); App.closeModal(); } else App.toast("没保存成功，请截图"); }));
    }
    static Bitmap sheet(List<String> cs, int page, int pages, String ttl) {
        Bitmap b = Bitmap.createBitmap(SW, SH, Bitmap.Config.RGB_565); g = new Canvas(b); p = new Paint(1); g.drawColor(0xFFFFFFFF); t("练字纸 · " + ttl, M, M + 40, 54, 0xFF222222, true); p.setTextAlign(Paint.Align.RIGHT); t(kidName(S) + "　" + U.today() + (pages > 1 ? "　第 " + (page + 1) + " / " + pages + " 张" : ""), SW - M, M + 40, 34, 0xFF555555, false); p.setTextAlign(Paint.Align.LEFT);
        int s = (SW - M * 2) / COLS, top = M + 110, rh = (SH - top - M) / ROWS, py = rh - s, x0 = M + (SW - M * 2 - s * COLS) / 2;   // 每行上面留出写拼音的地方
        for (int r = 0; r < cs.size(); r++) { String c = cs.get(r); float y = top + r * rh + py; int n = Lib.strokeN(c); t(info(c).py + (n > 0 ? "　" + n + " 笔" : "　笔顺看课本"), x0 + 6, y - 14, 30, 0xFF333333, false); for (int i = 0; i < COLS; i++) { float x = x0 + i * s; cell(x, y, s); if (i == 0) zi(c, x, y, s, 0xFF111111); else if (i <= GRAY) zi(c, x, y, s, 0xFFCFCFCF); } }   // 没有笔顺数据的字不乱写笔画数，请家长对照课本
        p.setTextAlign(Paint.Align.CENTER); t("米迪认字 · 先看范字，再描三遍，后面自己写", SW / 2f, SH - M / 2f, 26, 0xFF999999, false); g = null; return b;
    }
    private static void cell(float x, float y, float s) { Paint q = new Paint(1); q.setStyle(Paint.Style.STROKE); q.setColor(0xFFD9534F); q.setStrokeWidth(3); g.drawRect(x, y, x + s, y + s, q); q.setPathEffect(new DashPathEffect(new float[]{10, 8}, 0)); q.setStrokeWidth(1.6f); q.setColor(0xFFE8A09D); g.drawLine(x + s / 2, y, x + s / 2, y + s, q); g.drawLine(x, y + s / 2, x + s, y + s / 2, q); }
    private static void zi(String c, float x, float y, float s, int col) {
        Lib.Glyph d = Lib.glyph(c); if (d == null) { p.setTextAlign(Paint.Align.CENTER); t(c, x + s / 2, y + s * .82f, s * .8f, col, false); p.setTextAlign(Paint.Align.LEFT); return; }
        p.setStyle(Paint.Style.FILL); p.setColor(col); float k = s / 1024 * .92f; g.save(); g.translate(x + s * .04f, y + s * .04f); g.scale(k, k); g.scale(1, -1); g.translate(0, -900); for (String q : d.strokes) g.drawPath(Svg.path(q), p); g.restore();
    }
}
