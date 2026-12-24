package cn.midi.renzi.ui;

import android.view.MotionEvent;
import android.view.View;

import cn.midi.renzi.core.*;

import java.util.List;

/** 自动把一次任务从头点到尾：和孩子一样只点画面上的东西。wrongRate 是故意答错的比例。 */
class Auto {
    final Rob r; final double bad; int steps; final java.util.TreeMap<String, Integer> seen = new java.util.TreeMap<>(); String shots;
    Auto(Rob r, double bad) { this.r = r; this.bad = bad; }
    boolean wrong() { return Math.random() < bad; }
    void see(String k) { Integer n = seen.get(k); seen.put(k, n == null ? 1 : n + 1); if (n == null && shots != null) try { r.shot(shots + "_" + k); } catch (Exception e) { throw new RuntimeException(e); } }
    /** 每一步要上下拖多少才看得全（单位和设计稿一样），留最大的 */
    final java.util.TreeMap<String, Integer> over = new java.util.TreeMap<>();
    void tall(Step s) { View c = App.root.findViewWithTag("bbub"); if (c == null) return; android.view.ViewGroup g = (android.view.ViewGroup) c.getParent(); while (g != null) { for (int i = 0; i < g.getChildCount(); i++) if (g.getChildAt(i) instanceof android.widget.ScrollView) { android.widget.ScrollView v = (android.widget.ScrollView) g.getChildAt(i); int d = (int) ((v.getChildAt(0).getHeight() - v.getHeight()) * 1000L / Ui.px(1000)); if (d > 0) over.merge(s.k + " " + s.t + " " + s.phase + (s.done ? " 做完" : ""), d, Math::max); return; } g = g.getParent() instanceof android.view.ViewGroup ? (android.view.ViewGroup) g.getParent() : null; } }
    /** 一直做到结束画面 */
    void run() {
        int guard = 0; while (App.screen.equals("session") && Sess.cur != null && guard++ < 400) {
            Step s = Sess.cur.step(); if (s == null) { Rob.wait(500); continue; } int i = Sess.cur.i; String ph = s.phase; Rob.wait(500); if (App.rest.getVisibility() == View.VISIBLE) throw new AssertionError("进了休息画面"); if (Play.cur() != s) continue; View cv = App.root.findViewWithTag("cover"); if (cv != null && cv.isShown()) { see("累了休息"); Rob.wait(5000); continue; } steps++; tall(s); one(s);
            for (int k = 0; k < 60 && stay(s, i, ph); k++) { tall(s); Rob.wait(200); }
            if (stay(s, i, ph) && App.screen.equals("session")) throw new AssertionError("卡在 " + s.k + " " + s.t + " " + s.c + " " + ph);
        }
        if (App.screen.equals("session")) throw new AssertionError("做不完");
    }
    static boolean stay(Step s, int i, String ph) { return Sess.cur != null && Sess.cur.step() == s && Sess.cur.i == i && !(!s.phase.equals(ph) && (s.k.equals("learn") || s.phase.equals("copy"))); }
    static boolean has(String t) { View v = App.root.findViewWithTag(t); return v != null && v.isShown() && v.isEnabled(); }
    void write() { for (int g = 0; g < 200; g++) { WriteView w = (WriteView) App.root.findViewWithTag("write"); if (w == null || !w.ready()) return; line(w, w.demo(w.next())); Rob.wait(60); } throw new AssertionError("写不完"); }
    /** 用手指划一笔 */
    static void line(View v, float[][] p) { long t = android.os.SystemClock.uptimeMillis(); for (int i = 0; i < p.length; i++) { MotionEvent e = MotionEvent.obtain(t, t + i * 16, i == 0 ? MotionEvent.ACTION_DOWN : MotionEvent.ACTION_MOVE, p[i][0], p[i][1], 0); v.dispatchTouchEvent(e); e.recycle(); } MotionEvent u = MotionEvent.obtain(t, t + p.length * 16, MotionEvent.ACTION_UP, p[p.length - 1][0], p[p.length - 1][1], 0); v.dispatchTouchEvent(u); u.recycle(); }
    void one(Step s) {
        String c = s.c; switch (s.k) {
            case "learn":
                see("认新字" + s.phase); if (s.phase.isEmpty()) r.tap("nextb"); else if (s.phase.equals("trace")) { waitWrite(); write(); } else { View f = Rob.f("finds"); for (View v : all(f, "fch" + c)) r.tap(v); } break;
            case "judge": see("摸底"); r.tap(wrong() ? "jno" : "jok"); break;
            case "sent": see("短句"); r.tap("sok"); break;
            case "word": word(s); break;
            case "dict": dict(s); break;
            default: quiz(s);
        }
    }
    void waitWrite() { for (int k = 0; k < 200; k++) { WriteView w = (WriteView) App.root.findViewWithTag("write"); if (w != null && w.ready()) return; draw(); Rob.wait(100); } throw new AssertionError("演示放不完"); }
    /** 动画靠重画推进，测试里要自己画 */
    static void draw() { android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(8, 8, android.graphics.Bitmap.Config.ARGB_8888); View w = App.root.findViewWithTag("write"); if (w != null) w.draw(new android.graphics.Canvas(b)); }
    static List<View> all(View v, String tag) { List<View> o = new java.util.ArrayList<>(); if (tag.equals(v.getTag())) o.add(v); if (v instanceof android.view.ViewGroup) for (int i = 0; i < ((android.view.ViewGroup) v).getChildCount(); i++) o.addAll(all(((android.view.ViewGroup) v).getChildAt(i), tag)); return o; }
    void quiz(Step s) {
        see("题" + s.t + (s.t.equals("listen") ? s.v : "")); String c = s.c;
        if (s.t.equals("read")) { if (has("help") && !has("rok")) r.tap("help"); boolean w = wrong(); r.tap(w ? "rno" : "rok"); if (w) r.tap("nextb"); return; }
        if (s.t.equals("teach")) { if (wrong()) { r.tap("tyes"); r.tap("nextb"); return; } r.tap("tno"); if (wrong()) { r.tap("tpick" + s.wrongC); r.tap("tpick" + c); } else r.tap("tpick" + c); return; }
        if (s.t.equals("pz")) { if (wrong()) for (String x : s.pz.so) if (!x.equals(s.pz.sem)) { r.tap("pza" + x); break; } r.tap("pza" + s.pz.sem); r.tap("pzb" + s.pz.ph); return; }
        String ans = s.ans == null ? c : s.ans; if (!s.opts.contains(ans)) throw new AssertionError("没有正确选项 " + s.t + c); if (wrong()) { for (String o : s.opts) if (!o.equals(ans)) { r.tap("opt" + o); break; } see("答错" + s.t); if (!s.done) throw new AssertionError("答错没记上"); } r.tap("opt" + ans);
    }
    void word(Step s) {
        Words.Round w = s.w; see("词语" + w.t); if (w.t.equals("anti")) { for (String p : w.pairs) { int a = -1, b = -1; for (int i = 0; i < w.tiles.size(); i++) if (!w.got.contains(i)) { if (a < 0 && w.tiles.get(i).equals(p.substring(0, 1))) a = i; else if (b < 0 && w.tiles.get(i).equals(p.substring(1))) b = i; } r.tap("wg" + a); r.tap("wg" + b); } }
        else if (w.t.equals("abb")) { for (int i = 0; i < w.items.size(); i++) { r.tap("wl" + i); r.tap("wr" + w.right.indexOf(w.items.get(i).substring(1))); } } else for (int i = 0; i < w.cards.size(); i++) { for (int k : w.pool) if (!w.built.contains(k) && w.cards.get(k).equals(w.cards.get(i))) { r.tap("wc" + k); break; } }
    }
    void dict(Step s) {
        see("听写" + s.t + s.phase); if (s.t.equals("pin")) { String[] p = Core.pyParts(s.ans); int t = Core.toneIdx(s.ans); boolean w = wrong(); r.tap("dpi" + p[1]); r.tap("dpf" + p[2]); r.tap("dpt" + (w ? (t + 1) % 4 : t)); r.tap("dpok"); if (w) { see("拼错"); r.tap("dnext"); } return; }
        if (s.t.equals("py")) { r.tap("dnext"); return; } if (s.phase.equals("copy")) { r.tap("dnext"); return; } if (!s.t.equals("copy") && wrong()) { r.tap("giveup"); return; } if (!s.t.equals("copy") && has("dpeek") && wrong()) { r.tap("dpeek"); Rob.wait(1700); } waitWrite(); write(); see("写完" + s.t);
    }
}
