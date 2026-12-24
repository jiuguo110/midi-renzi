package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 短句、小故事、古诗的选材和判断。对应 src/sent.js、src/story.js 的逻辑部分。 */
public final class Sent {
    private Sent() { }
    /** 挑一句含今天新字的话：没学过的字不超过一半；含新字多的优先，一样多就挑没学过的字少的。没有合适的返回 null */
    public static String sentFor(List<String> nw) {
        if (nw == null || nw.isEmpty()) return null; String best = null; int bn = 0, bu = 0; Set<String> seen = new HashSet<>();
        for (String c : nw) {
            Zi x = CH.get(c); Lesson L = x == null ? null : lessonAt(x.lesson); if (L == null || L.custom) continue;
            List<String> ls = SENTENCES.get(L.book + "|" + L.name); if (ls == null) continue;
            for (String line : ls) {
                if (!seen.add(line)) continue; int n = 0, han = 0, unk = 0; for (String z : nw) if (line.contains(z)) n++;
                for (String z : chars(line)) if (isHan(z)) { han++; if (lv(z) == 0 && !nw.contains(z)) unk++; }
                if (n < 1 || unk * 2 > han) continue;
                if (best == null || n > bn || (n == bn && unk < bu)) { best = line; bn = n; bu = unk; }
            }
        }
        return best;
    }
    public static Story byId(List<Story> l, String id) { for (Story s : l) if (s.id.equals(id)) return s; return null; }
    public static Story storyOf(String book, String unit) { for (Story s : STORIES) if (s.book.equals(book) && s.unit.equals(unit)) return s; return null; }
    /** [点亮几个, 一共几个] */
    public static int[] storyLit(Story s) { Set<String> cs = new HashSet<>(); for (Lesson L : LESSONS) if (!L.custom && L.book.equals(s.book) && L.unit.equals(s.unit)) cs.addAll(L.chars); int n = 0; for (String c : cs) if (lv(c) > 0) n++; return new int[]{n, cs.size()}; }
    public static String storyPy(Story s, String ch) { String p = s.py.get(ch); return p != null && !p.isEmpty() ? p : info(ch).py; }
    public static class Match { public double ratio; public boolean[] gold; public String heard = ""; }
    /** 识别出的话和这一句比：每个字，听到了这个字或者同音字就算读对 */
    public static Match match(String line, List<String> texts) {
        List<String> cs = new ArrayList<>(); for (String c : chars(line)) if (isHan(c)) cs.add(c);
        Set<String> hs = new HashSet<>(), rs = new HashSet<>(); for (String t : texts) for (String h : hanOnly(t)) { hs.add(h); if (CH.containsKey(h)) rs.addAll(readingsOf(h)); }
        Match m = new Match(); m.gold = new boolean[cs.size()]; int n = 0;
        for (int i = 0; i < cs.size(); i++) { String c = cs.get(i); boolean ok = hs.contains(c); if (!ok && CH.containsKey(c)) for (String r : readingsOf(c)) if (rs.contains(r)) ok = true; if (ok) { m.gold[i] = true; n++; } }
        m.ratio = cs.isEmpty() ? 0 : (double) n / cs.size(); if (!texts.isEmpty() && texts.get(0) != null) m.heard = texts.get(0); return m;
    }
    /** 读完一篇：记次数、发星星。返回加了几颗 */
    public static int finish(Story s, boolean poem) {
        Obj box = S.sub(poem ? "poems" : "stories"); Obj r = box.obj(s.id); boolean first = r == null; if (first) { r = new Obj().set("d", today()).set("n", 0); box.put(s.id, r); }
        r.add("n", 1).set("last", today());
        int add = first ? Reward.giveStars(poem ? 2 : 3, false) : Reward.giveStars(1, true);
        stat().add(poem ? "poems" : "stories", 1); return add;
    }
}
