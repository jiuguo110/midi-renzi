package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** 听写（会写的字）的安排和记录。对应 src/dict.js 的逻辑部分。会写的进度在 S.wr，和认字的 S.cards 分开。 */
public final class DictL {
    private DictL() { }
    static final int[] WGAP = {0, 1, 2, 4, 7, 15};
    public static Obj wrOf(String c) { Obj w = S.sub("wr"), k = w.obj(c); if (k == null) { k = new Obj().set("l", 0).set("d", "").set("r", 0).set("w", 0); w.put(c, k); } return k; }
    static Obj wr(String c) { Obj w = S.obj("wr"); return w == null ? null : w.obj(c); }
    public static int wrLv(String c) { Obj k = wr(c); return k == null ? 0 : k.i("l"); }
    /** res: ok 写对 · peek 偷看后写对 · no 写错 */
    public static void writeGrade(String c, String res) {
        Obj k = wrOf(c); String t = today();
        if (res.equals("ok")) { k.add("r", 1); k.set("l", Math.min(5, k.i("l") + 1)); k.set("d", addDays(t, WGAP[clamp(k.i("l"), 0, 5)])); }
        else if (res.equals("peek")) { k.add("r", 1); k.set("d", addDays(t, 2)); }
        else { k.add("w", 1); logWrong(c, "write", null); k.set("l", Math.max(0, k.i("l") - 1)); k.set("d", addDays(t, 1)); if (lv(c) > 0) cards().obj(c).set("ws", t); }   // 写错的字，明天在打陨石里辨一辨长得像的字
    }
    static String lessonWrite(int i) { return i >= 0 && i < BASE_LESSONS && i < WRITE.size() ? WRITE.get(i) : ""; }
    public static String lessonWrite(Lesson L) { return L == null || L.custom ? "" : lessonWrite(L.idx); }
    static int prog() { return Math.min(progress(), BASE_LESSONS - 1); }
    /** 学校学到的课（含这一课）为止，所有要会写的字 */
    public static Set<String> writableSet() { Set<String> s = new LinkedHashSet<>(); for (int i = 0; i <= prog(); i++) s.addAll(chars(lessonWrite(i))); return s; }
    public static Lesson dictLesson() { for (int i = prog(); i >= 0; i--) if (!lessonWrite(i).isEmpty()) return LESSONS.get(i); return null; }
    static List<String> wrKeys() { Obj w = S.obj("wr"); List<String> o = new ArrayList<>(); if (w != null) for (String c : w.keySet()) if (w.obj(c) != null) o.add(c); return o; }
    public static List<String> dictPool(String scope) {
        String t = today(); List<String> a = new ArrayList<>();
        if (scope.equals("lesson")) { Lesson L = dictLesson(); return L == null ? a : chars(lessonWrite(L)); }
        if (scope.equals("wrong")) { for (String c : wrKeys()) { Obj k = wr(c); if (k.num("w") > 0 && (k.num("l") < 3 || (k.isTrue("d") && k.str("d").compareTo(t) <= 0))) a.add(c); } return a; }
        // 这个单元：当前课所在单元学到的课；字太少就往前补
        Lesson L0 = curLesson();
        for (Lesson L : LESSONS) if (!L.custom && L.book.equals(L0.book) && L.unit.equals(L0.unit) && L.idx <= progress()) for (String c : chars(lessonWrite(L))) if (!a.contains(c)) a.add(c);
        for (int i = prog(); i >= 0 && a.size() < 8; i--) for (String c : chars(lessonWrite(i))) if (!a.contains(c)) a.add(c);
        for (String c : wrKeys()) { Obj k = wr(c); if (k.isTrue("d") && k.str("d").compareTo(t) <= 0 && !a.contains(c)) a.add(c); }   // 该复习的写字也带上
        return a;
    }
    static final Pattern ONE = Pattern.compile("^[a-zāáǎàōóǒòēéěèīíǐìūúǔùǖǘǚǜü]+$");
    /** 拼音听写用的字：学到的课里、读音是一个音节的字 */
    static List<String> pinyinPool() { Set<String> o = new LinkedHashSet<>(); for (int i = 0; i <= prog(); i++) for (String c : LESSONS.get(i).chars) { String p = info(c).py; if (!p.isEmpty() && ONE.matcher(p).matches()) o.add(c); } return new ArrayList<>(o); }
    public static boolean peekOK() { return level() <= 1 && curGrade() <= 2; }
    public static int dailyDictWant() { int n = !audioOn() ? 0 : !set().has("dailyDict") ? 2 : set().i("dailyDict"); return n > 0 && isReviewDay() ? n + 2 : n; }
    private static Map<String, Integer> WIDX;
    /** 写字表的字在全书第几课，没有是 -1 */
    public static int writeIdx(String c) {
        if (WIDX == null) { Map<String, Integer> m = new HashMap<>(); for (int i = 0; i < WRITE.size(); i++) for (String ch : chars(WRITE.get(i))) if (!m.containsKey(ch)) m.put(ch, i); WIDX = m; }
        Integer i = WIDX.get(c); return i == null ? -1 : i;
    }
    /** 这个字现在要不要会写（写字表里、那一课已经学到） */
    public static boolean mustWrite(String c) { int i = writeIdx(c); return i >= 0 && i <= Math.max(Math.max(maxUnlocked(), progress()), S.has("aheadMax") ? S.i("aheadMax") : -1); }
    static int daysAgo(String d) { return d.isEmpty() ? 99 : diffDays(d, today()); }

    static boolean onlyWritable(String w, String c, Set<String> ws, boolean lit) {
        List<String> a = chars(w); if (a.size() < 2 || a.size() > 3 || !a.contains(c)) return false;
        for (String ch : a) if (!(ws.contains(ch) || ch.equals(c) || (lit && lv(ch) > 0 && mustWrite(ch)))) return false; return true;
    }
    static Step writeStep(String c, boolean useWord, Set<String> ws, boolean lit) {
        if (useWord) { List<String> cand = new ArrayList<>(); for (String x : info(c).words) if (onlyWritable(x, c, ws, lit)) cand.add(x); if (!cand.isEmpty()) { Step s = new Step("dict", c, "wd"); s.word = pick(cand); return s; } }
        return new Step("dict", c, "ch");
    }
    static Step pinStep(String c, String t) { Step s = new Step("dict", c, t); s.ans = info(c).py; return s; }
    static boolean useWord() { return (curGrade() >= 2 && level() >= 1) || level() >= 2; }

    /** 每日航线的“写一写”：昨天刚认识还没写过的 → 写错过或到期的 → 其他已经认识的写字表字。今天新认识的先照着写 */
    public static List<Step> dailyDictSteps(List<String> nw) {
        List<Step> steps = new ArrayList<>(); int want = dailyDictWant() - dayDone().i("w"); if (want <= 0) return steps;   // 中途退出再进来：写过的不再写
        String t = today(); Set<String> ws = writableSet(); List<String> ok = new ArrayList<>();
        for (String c : cards().keySet()) if (!nw.contains(c) && lv(c) > 0 && mustWrite(c)) ok.add(c);
        if (curLesson().book.equals("1a") && (ok.isEmpty() || (progress() < 21 && want >= 2)))
            for (String c : head(shuffle(pinyinPool()), ok.isEmpty() ? want : 1)) steps.add(pinStep(c, "pin"));
        if (steps.size() < want && !ok.isEmpty()) {
            final Map<String, Integer> ago = new HashMap<>(); for (String c : ok) ago.put(c, daysAgo(cards().obj(c).str("s")));
            List<String> fresh = new ArrayList<>(), due = new ArrayList<>(), rest = new ArrayList<>();
            for (String c : ok) { Obj w = wr(c); int a = ago.get(c); if (a >= 1 && a <= 3 && !(w != null && (w.num("r") > 0 || w.num("w") > 0))) fresh.add(c); }
            Collections.sort(fresh, new Comparator<String>() { public int compare(String a, String b) { return ago.get(a) - ago.get(b); } });
            for (String c : ok) { Obj k = wr(c); if (!fresh.contains(c) && k != null && ((k.num("w") > 0 && k.num("l") < 3) || (k.isTrue("d") && k.str("d").compareTo(t) <= 0))) due.add(c); }
            due = shuffle(due); for (String c : ok) if (!fresh.contains(c) && !due.contains(c)) rest.add(c); rest = shuffle(rest);
            Collections.sort(rest, new Comparator<String>() { public int compare(String a, String b) { return wrLv(a) - wrLv(b); } });
            List<String> pool = new ArrayList<>(fresh); pool.addAll(due); pool.addAll(rest); boolean uw = useWord();
            for (String c : pool) { if (steps.size() >= want) break; Step st = writeStep(c, uw, ws, true); if (fresh.contains(c)) st.recent = ago.get(c); steps.add(st); }
        }
        List<Step> out = new ArrayList<>(); for (String c : nw) if (mustWrite(c) && out.size() < 2) out.add(new Step("dict", c, "copy"));
        out.addAll(steps); return out;
    }
    public static List<Step> dictPlan(String scope) {
        int L = level(), n = curGrade() <= 1 ? (L >= 2 ? 8 : 5) : (L >= 2 ? 10 : 8); List<Step> steps = new ArrayList<>();
        if (curLesson().book.equals("1a") && !scope.equals("wrong")) { int i = 0; for (String c : head(shuffle(pinyinPool()), L == 0 ? 3 : 2)) steps.add(pinStep(c, L == 0 || i++ % 2 == 1 ? "pin" : "py")); }
        Set<String> ws = writableSet(); boolean uw = useWord();
        for (String c : shuffle(dictPool(scope))) { if (steps.size() >= n) break; steps.add(writeStep(c, uw, ws, false)); }
        return steps;
    }
    /** 能选的听写范围：[代号, 名字, 说明] */
    public static List<String[]> dictScopes() {
        List<String[]> o = new ArrayList<>(); Lesson L = dictLesson(); int wr = dictPool("wrong").size();
        if (L != null) o.add(new String[]{"lesson", "这一课", L.name + "：" + lessonWrite(L)});
        o.add(new String[]{"unit", "这个单元", curLesson().book.equals("1a") ? "拼音和学过的字" : "这个单元要会写的字"});
        if (wr > 0) o.add(new String[]{"wrong", "写错过的字", wr + " 个字再写一写"});
        return o;
    }
    public static String scopeName(String s) { switch (s) { case "lesson": return "这一课"; case "unit": return "这个单元"; case "wrong": return "写错过的字"; case "daily": return "每日航线"; default: return "听写"; } }
    public static String say(Step st) { return st.t.equals("wd") ? st.word + "。" + st.word + "。" : (st.t.equals("py") || st.t.equals("pin") ? "写拼音：" : "写一写：") + promptOf(st.c) + "。"; }

    static int rank(String r) { return r.equals("no") ? 2 : r.equals("peek") ? 1 : 0; }
    static boolean all(String[] r, String x) { for (String s : r) if (!s.equals(x)) return false; return true; }
    /** 按笔画自动判断的结果：ok 写对 · peek 写出来了但不熟 · no 不会写 */
    public static void record(Step st, String[] res0) {
        Sess ss = Sess.cur; String[] res = res0.clone(); List<String> word = st.dictWord();
        if (ss.mode.equals("daily")) dayDoneAdd("w");
        for (int i = 0; i < word.size(); i++) {
            String ch = word.get(i); if (word.indexOf(ch) != i) continue;   // “妈妈”这样的叠字词只记一次，取写得差的那个
            for (int j = 0; j < word.size(); j++) if (word.get(j).equals(ch) && rank(res[j]) > rank(res[i])) res[i] = res[j];
            writeGrade(ch, res[i]); String had = ss.dres.get(ch);
            if (had == null || res[i].equals("no") || (res[i].equals("peek") && had.equals("ok"))) ss.dres.put(ch, res[i]);
        }
        ss.answers++; boolean no = false; for (String r : res) if (r.equals("no")) no = true;
        if (all(res, "ok")) { ss.correct++; ss.star(1); ss.combo++; ss.best = Math.max(ss.best, ss.combo); }
        else { ss.combo = 0; if (!no) ss.star(1); }
        save();
    }
    /** 人来判断的结果（没有笔画数据的字、拼音） */
    public static void mark(Step st, boolean ok) {
        Sess ss = Sess.cur; List<String> word = st.dictWord(); List<Integer> bad = st.bad;
        if (bad == null) { bad = new ArrayList<>(); if (!ok) for (int i = 0; i < word.size(); i++) bad.add(i); }
        if (ss.mode.equals("daily")) dayDoneAdd("w"); boolean py = st.t.equals("py") || st.t.equals("pin");
        if (!py) for (int i = 0; i < word.size(); i++) {
            String ch = word.get(i); if (word.indexOf(ch) != i) continue; boolean no = false; for (int j : bad) if (word.get(j).equals(ch)) no = true;
            String res = no ? "no" : st.peeked ? "peek" : "ok"; writeGrade(ch, res); if (!ss.dres.containsKey(ch) || no) ss.dres.put(ch, res);
        } else ss.dres.put("py:" + st.ans, ok ? "ok" : "no");
        ss.answers++;
        if (ok && bad.isEmpty()) { ss.correct++; ss.star(1); ss.combo++; ss.best = Math.max(ss.best, ss.combo); } else ss.combo = 0;
        save();
    }
    public static class Res { public List<String> ok = new ArrayList<>(), wrong = new ArrayList<>(); }
    /** 听写结束：记进 S.dicts */
    public static Res applyDict() {
        Sess ss = Sess.cur; Res r = new Res(); int ok = 0, py = 0, pyok = 0; StringBuilder wrong = new StringBuilder(), cs = new StringBuilder();
        for (Map.Entry<String, String> e : ss.dres.entrySet()) {
            boolean no = e.getValue().equals("no"); if (!no) ok++;
            if (e.getKey().startsWith("py:")) { py++; if (e.getValue().equals("ok")) pyok++; continue; }
            cs.append(e.getKey()); if (no) { wrong.append(e.getKey()); r.wrong.add(e.getKey()); } else r.ok.add(e.getKey());
        }
        List<Object> D = S.list("dicts");
        D.add(0, new Obj().set("d", today()).set("s", ss.dscope).set("n", ss.dres.size()).set("ok", ok).set("wrong", wrong.toString()).set("cs", cs.toString()).set("py", py).set("pyok", pyok).set("peek", ss.dpeek));
        while (D.size() > 40) D.remove(D.size() - 1);
        stat().add("dicts", 1); return r;
    }

    /* ---------- 拼一拼 ---------- */
    static final String[] INI = "b p m f d t n l g k h j q x zh ch sh r z c s y w".split(" ");
    static final String[] FIN = "a o e i u ü ai ei ui ao ou iu ie üe er an en in un ün ang eng ing ong ia iao ian iang iong ua uo uai uan uang ue".split(" ");
    static final String[] NEAR = {"b", "pdm", "p", "bqm", "d", "btn", "t", "dfl", "n", "lm", "l", "nr", "g", "kh", "k", "gh", "h", "fk", "j", "qx", "q", "jx", "x", "jsq", "zh", "zch", "ch", "czh", "sh", "sx", "z", "zhc", "c", "chs", "s", "shx", "r", "l", "y", "w", "w", "y", "m", "n", "f", "h"};
    public static void pinOptions(Step st) {
        String[] P = pyParts(st.ans); List<String> ini = listOf(P[1]), fin = listOf(P[2]), a = new ArrayList<>(); String near = "";
        for (int i = 0; i < NEAR.length; i += 2) if (NEAR[i].equals(P[1])) near = NEAR[i + 1];
        for (String x : INI) if (!x.equals(P[1])) a.add(x); a = shuffle(a);
        for (String x : INI) if (near.contains(x) && !x.equals(P[1]) && ini.size() < 4 && !ini.contains(x)) ini.add(x);
        for (String x : a) if (ini.size() < 4 && !ini.contains(x)) ini.add(x);
        List<String> fp = new ArrayList<>(); String f = P[2]; for (String x : FIN) if (!f.isEmpty() && !x.equals(f) && (x.charAt(0) == f.charAt(0) || x.charAt(x.length() - 1) == f.charAt(f.length() - 1))) fp.add(x);
        fp = shuffle(fp); fp.addAll(shuffle(Arrays.asList(FIN)));
        for (String x : fp) if (fin.size() < 4 && !fin.contains(x)) fin.add(x);
        st.pinIni = shuffle(ini); st.pinFin = shuffle(fin);
    }
    public static String pinCompose(Step st) {
        String i = st.pi == null ? "" : st.pi, f = st.pf == null ? "" : st.pf; if (f.isEmpty()) return i + " _";
        return st.pt < 0 || st.pt == 4 ? i + f : withTone(i + f, st.pt);
    }

    /* ---------- 占格和大小提示：坐标是 1024 方格、y 轴向上 ---------- */
    public static class Box { public float x0 = 1e9f, y0 = 1e9f, x1 = -1e9f, y1 = -1e9f; public void add(float x, float y) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y); } public float w() { return x1 - x0; } public float h() { return y1 - y0; } public float cx() { return (x0 + x1) / 2; } public float cy() { return (y0 + y1) / 2; } }
    public static class Pos { public String k, txt; public Box ref, me; public int i; }
    public static Pos posHint(String c, List<float[]> pts) {
        Glyph g = glyph(c); if (g == null || pts == null || pts.size() < 2) return null;
        Box ref = new Box(), me = new Box(); for (float[] m : g.medians) for (int i = 0; i + 1 < m.length; i += 2) ref.add(m[i], m[i + 1]); for (float[] p : pts) me.add(p[0], p[1]);
        if (me.x0 < -400 || me.x1 > 1450 || me.y0 < -600 || me.y1 > 1400) return null;
        double size = Math.max(me.w(), me.h()) / Math.max(Math.max(ref.w(), ref.h()), 200); if (size < .3 || size > 3) return null;   // 差太多，多半是坐标没对上，不乱说
        double dx = (me.cx() - ref.cx()) / 1024, dy = (me.cy() - ref.cy()) / 1024; Pos p = new Pos(); p.ref = ref; p.me = me;
        if (size < .72) { p.k = "small"; p.txt = "字写小了，写大一点，把格子占满一些。"; return p; }
        if (size > 1.28) { p.k = "big"; p.txt = "字写大了，写小一点，别碰到格子边。"; return p; }
        String h = Math.abs(dx) > .12 ? (dx > 0 ? "往左一点" : "往右一点") : "", v = Math.abs(dy) > .12 ? (dy > 0 ? "往下一点" : "往上一点") : "";
        if (!h.isEmpty() || !v.isEmpty()) { p.k = "pos"; p.txt = "写得有点偏，" + (!h.isEmpty() && !v.isEmpty() ? h + "、" + v : h + v) + "，写在格子中间。"; return p; }
        p.k = "ok"; p.txt = "写在格子中间，大小也合适。"; return p;
    }
    static int prank(String k) { return k.equals("ok") ? 1 : k.equals("pos") ? 2 : 3; }
    /** 挑最需要提醒的一个字 */
    public static Pos posWorst(List<String> word, Step.Cr[] cr) {
        if (set().isFalse("pos") || cr == null) return null; Pos best = null;
        for (int i = 0; i < cr.length; i++) {
            Pos h = posHint(word.get(i), cr[i].pts); if (h == null) continue; h.i = i;
            if (!h.k.equals("ok")) { Obj k = wr(word.get(i)); if (k != null) k.set("pos", h.k); }
            if (best == null || prank(h.k) > prank(best.k)) best = h;
        }
        if (best != null && !best.k.equals("ok")) logAdd("pos", 1); return best;
    }
}
