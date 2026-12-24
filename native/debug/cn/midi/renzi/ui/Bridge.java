package cn.midi.renzi.ui;

import android.net.LocalServerSocket;
import android.net.LocalSocket;
import android.view.View;
import android.view.ViewGroup;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Json;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.Step;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/** 测试接口：只在调试包里有，给模拟器测试问“现在是哪个画面、按钮在哪”。点按钮用 adb 真的点，不走这里。
 *  一行一个命令，回一行 JSON。 */
public final class Bridge {
    private Bridge() { }
    public static void start() {
        Thread t = new Thread(() -> {
            try (LocalServerSocket s = new LocalServerSocket("midi-test")) {
                while (true) { LocalSocket c = s.accept(); new Thread(() -> { try { BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8")); String l; while ((l = r.readLine()) != null) c.getOutputStream().write((ask(l) + "\n").getBytes("UTF-8")); } catch (Exception e) { /* 断开了 */ } }).start(); }
            } catch (Exception e) { android.util.Log.e("midi", "测试接口", e); }
        }); t.setDaemon(true); t.start();
    }
    private static String ask(String l) throws InterruptedException { String[] o = new String[1]; CountDownLatch d = new CountDownLatch(1); App.H.post(() -> { try { o[0] = run(l); } catch (Throwable e) { o[0] = Json.write(new Obj().set("err", String.valueOf(e))); } d.countDown(); }); d.await(); return o[0]; }
    private static String run(String l) {
        String c = l.split(" ")[0], a = l.length() > c.length() ? l.substring(c.length() + 1) : "";
        switch (c) {
            case "look": {   // 现在的画面、这一步、能点的东西
                Obj o = new Obj().set("screen", App.screen).set("modal", App.modalOpen()).set("rest", App.rest.getVisibility() == View.VISIBLE).set("stars", Core.S.i("stars")).set("gate", Gate.ans).set("soon", Ui.justShown()); Sess s = Sess.cur;
                if (s != null) { Step x = s.step(); o.set("i", s.i).set("n", s.steps.size()).set("say", s.say); if (x != null) o.set("k", x.k).set("t", x.t).set("c", x.c).set("phase", x.phase).set("ans", x.ans == null ? x.c : x.ans).set("wrongC", x.wrongC == null ? "" : x.wrongC).set("done", x.done); if (x != null && x.pz != null) o.set("sem", x.pz.sem).set("ph", x.pz.ph);
                if (x != null && x.w != null) { List<Object> tap = new ArrayList<>(); hint(x.w, tap); o.set("hint", tap); } if (x != null && x.t.equals("pin")) { String[] q = Core.pyParts(x.ans); o.set("pin", new ArrayList<Object>(java.util.Arrays.asList("dpi" + q[1], "dpf" + q[2], "dpt" + Core.toneIdx(x.ans)))); } } List<Object> v = new ArrayList<>(); walk(App.root, v); return Json.write(o.set("v", v)); }
            case "show": {   // 要点的按钮被切掉了就先滑过去（孩子也得这样滑），回滑了多少
                View v = null; for (View x : all(App.root, a, new ArrayList<>())) if (x.isShown()) { v = x; break; } if (v == null) return "{}"; android.graphics.Rect r = new android.graphics.Rect(); boolean full = v.getGlobalVisibleRect(r) && r.width() >= v.getWidth() * .9f && r.height() >= v.getHeight() * .9f; if (!full) v.requestRectangleOnScreen(new android.graphics.Rect(0, 0, v.getWidth(), v.getHeight()), true); return Json.write(new Obj().set("moved", !full)); }
            case "state": return Json.write(Core.WD);
            case "load": Core.useWorld((Obj) Json.parse(a)); Core.rebuildCustom(); Core.save(); App.clear(); Home.show(); return "{}";
            case "stroke": {   // 下一笔该怎么划（屏幕坐标）
                WriteView w = App.root.findViewWithTag("write"); List<Object> o = new ArrayList<>(); if (w != null && w.ready()) { int[] at = new int[2]; w.getLocationOnScreen(at); for (float[] p : w.demo(w.next())) o.add(new Obj().set("x", (int) p[0] + at[0]).set("y", (int) p[1] + at[1])); } return Json.write(new Obj().set("p", o)); }
            default: return "{\"err\":\"不认识的命令\"}";
        }
    }
    /** 词语小游戏下一下该点什么 */
    private static void hint(cn.midi.renzi.core.Words.Round w, List<Object> o) {
        if (w.t.equals("anti")) for (int i = 0; i < w.tiles.size(); i++) { if (w.got.contains(i)) continue; for (int j = i + 1; j < w.tiles.size(); j++) if (!w.got.contains(j) && (w.pairs.contains(w.tiles.get(i) + w.tiles.get(j)) || w.pairs.contains(w.tiles.get(j) + w.tiles.get(i)))) { o.add("wg" + i); o.add("wg" + j); return; } }
        if (w.t.equals("abb")) for (int i = 0; i < w.items.size(); i++) if (!w.got.contains(i)) { o.add("wl" + i); o.add("wr" + w.right.indexOf(w.items.get(i).substring(1))); return; }
        if (w.t.equals("sent") && w.built.size() < w.cards.size()) for (int k : w.pool) if (!w.built.contains(k) && w.cards.get(k).equals(w.cards.get(w.built.size()))) { o.add("wc" + k); return; }
    }
    private static List<View> all(View v, String tag, List<View> o) { if (tag.equals(v.getTag())) o.add(v); if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) all(((ViewGroup) v).getChildAt(i), tag, o); return o; }
    private static void walk(View v, List<Object> o) {
        if (v.getVisibility() != View.VISIBLE || !v.isShown() || !v.isLaidOut() || v.isLayoutRequested() || v.getWidth() == 0) return; Object t = v.getTag(); if (v.hasOnClickListeners() || t instanceof String) { int[] p = new int[2]; v.getLocationOnScreen(p); o.add(new Obj().set("tag", t instanceof String ? t : "").set("say", v.getContentDescription() == null ? "" : v.getContentDescription().toString()).set("x", p[0] + v.getWidth() / 2).set("y", p[1] + v.getHeight() / 2).set("w", v.getWidth()).set("h", v.getHeight()).set("on", v.isEnabled())); }
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) walk(((ViewGroup) v).getChildAt(i), o);
    }
}
