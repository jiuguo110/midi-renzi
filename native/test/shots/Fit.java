package cn.midi.renzi.ui;

import cn.midi.renzi.core.*;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;

/** 平板上每一种题都要一眼看全，不用上下拖才找得到按钮（MatePad 11 横屏 1137×679、竖屏 712×1106，带任务栏的平板 1280×716）。 */
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Fit {
    private final TreeMap<String, Integer> over = new TreeMap<>(); private int n; private final java.util.Set<String> got = new java.util.HashSet<>(); private Auto a;
    private void see(String name, Step s) { Sess.cur = new Sess("free", new ArrayList<>(Arrays.asList(s))); Play.step(); look(name); }
    private void look(String name) { Rob.wait(120); n++; if (System.getProperty("only", "x").equals("图") && (name.startsWith("排") || name.startsWith("听写")) && got.add(name.split("[ /]")[0] + name.length())) try { Rob.ME.shot("看全_" + App.root.getWidth() + "_" + name.replace("/", "")); } catch (Exception e) { throw new RuntimeException(e); } int b = a.over.size(); a.over.clear(); a.tall(Sess.cur.step()); for (int v : a.over.values()) { over.merge(name, v, Math::max); if (over.size() < 4) try { Rob.ME.shot("看不全_" + App.root.getWidth() + "_" + over.size()); } catch (Exception e) { throw new RuntimeException(e); } } }
    private void all(String size) throws Exception {
        Rob r = new Rob().open(size, Rob.world(Rob.kid("迪迪"))); Obj k = Flow.learned(120, 4); k.obj("settings").set("pinyin", "all"); Core.useWorld(Rob.world(k)); App.clear(); Home.show(); Rob.wait(100); a = new Auto(r, 0);
        for (String[] t : new String[][]{{"listen", "花"}, {"py", "花"}, {"pic", "鱼"}, {"fill", "花"}, {"tone", "花"}, {"poly", "长"}, {"fam", "请"}, {"homo", "在"}, {"strk", "花"}, {"nth", "花"}, {"read", "花"}, {"teach", "花"}, {"pz", "请"}})
            for (String v : t[0].equals("listen") ? new String[]{"rock", "ufo", "feed"} : new String[]{"rock", "ufo"}) for (int six = 0; six < 2; six++) { Step s = new Step("quiz", t[1], t[0]); s.v = v; s.six = six == 1; try { see(t[0] + " " + v + (s.six ? " 6选1" : ""), s); } catch (RuntimeException e) { throw new RuntimeException(t[0] + v, e); } }
        for (String c : new String[]{"花", "赢"}) { Step l = new Step("learn", c); see("认新字", l); l.phase = "trace"; Play.step(); look("描一描"); Step f = new Step("learn", c); f.phase = "find"; see("找一找", f); see("摸底", new Step("judge", c)); }
        TreeMap<String, Boolean> had = new TreeMap<>(); for (String w : new String[]{"anti", "abb"}) for (int i = 0; i < 6; i++) { Step s = new Step("word", "花", ""); s.w = Words.wordRound(w); see("词语" + w, s); }
        for (int i = 0; i < 260; i++) { Step s = new Step("word", "花", ""); s.w = Words.wordRound("sent"); if (had.put(String.join("", s.w.cards), true) != null) continue; see("排句子 " + String.join("/", s.w.cards), s); for (int j = 0; j < s.w.cards.size(); j++) for (int p : s.w.pool) if (!s.w.built.contains(p) && s.w.cards.get(p).equals(s.w.cards.get(j))) { s.w.built.add(p); break; } Games.word(s); look("排好了 " + String.join("/", s.w.cards)); }
        for (String[] t : new String[][]{{"ch", "花", null}, {"wd", "花", "花朵"}, {"wd", "花", "向日葵"}, {"copy", "花", null}, {"pin", "花", null}, {"py", "花", null}}) for (String ph : t[0].equals("copy") || t[0].equals("py") ? new String[]{""} : t[0].equals("pin") ? new String[]{"", "judged"} : new String[]{"", "copy", "done"}) for (int rec = 0; rec < 2; rec++) {
            Step s = new Step("dict", t[1], t[0]); s.word = t[2]; s.recent = rec; s.ans = Core.info(t[1]).py; Sess.cur = new Sess("free", new ArrayList<>(Arrays.asList(s))); Play.step(); if (!ph.isEmpty()) { s.phase = ph; if (s.cr != null) for (Step.Cr c : s.cr) { c.done = true; c.res = ph.equals("copy") ? "no" : "ok"; } Play.step(); } look("听写 " + t[0] + (t[2] == null ? "" : t[2].length()) + " " + ph + (rec > 0 ? " 昨天的字" : "")); }
        r.close(); System.out.println(size + "：看了 " + n + " 个画面，要拖的 " + over.size() + " 个 " + over); Assert.assertTrue("要拖才看得全：" + over, over.isEmpty());
    }
    @Test public void land() throws Exception { all(Rob.LAND); }
    @Test public void dock() throws Exception { all(Rob.DOCK); }
    @Test public void tall() throws Exception { all(Rob.TALL); }
}
