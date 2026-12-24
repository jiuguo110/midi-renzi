package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 一次任务：排步骤、出题、算结果、收尾。对应 src/ui.js 里 session 相关的逻辑，画面在 ui 包里。 */
public class Sess {
    /** 正在做的任务，没有是 null */
    public static Sess cur;

    /** daily extra test level rescue free place dict */
    public String mode, dscope = "", kind = "", aheadName = "";
    public List<Step> steps; public int i, stars, combo, best, answers, correct, dpeek, startStars, startKnown, placeKnown, maxSt;
    public final List<String> newDone = new ArrayList<>(), grew = new ArrayList<>(), wrong = new ArrayList<>(), conquered = new ArrayList<>();
    public final LinkedHashMap<String, String> dres = new LinkedHashMap<>(); public final LinkedHashMap<String, Boolean> tres = new LinkedHashMap<>();
    public long t0 = now(), shownAt; public Set<Integer> litL0; public Set<String> litU0;
    public boolean five, tired, tiredAsked, ending; public String[] prize; public String say = "", comboMsg = ""; public int gave;
    public Level lv; private final List<boolean[]> recent = new ArrayList<>();

    public Sess(String mode, List<Step> steps) {
        this.mode = mode; this.steps = steps; if (mode.equals("daily")) dscope = "daily";
        startStars = S.i("stars"); startKnown = knownCount(); litL0 = litLessonSet(); litU0 = litUnitSet().keySet();
    }
    public Step step() { return i >= 0 && i < steps.size() ? steps.get(i) : null; }
    public boolean isDaily() { return mode.equals("daily"); }
    void star(int n) { stars += n; S.add("stars", n); }

    /* ========== 排步骤 ========== */
    static Step quiz(String c, String t, boolean g) { Step s = new Step("quiz", c, t); s.g = g; return s; }
    static String easyType(String c) { return audioOn() ? "listen" : info(c).emoji.isEmpty() ? "py" : "pic"; }
    static Step read(String c) { Step s = quiz(c, "read", false); s.fin = true; return s; }
    static Sess start(String mode, List<Step> steps) { return cur = new Sess(mode, steps); }

    /** 今天的航线。没有可做的返回 null */
    public static Sess daily() { return daily(plan()); }
    public static Sess daily(Plan p) {
        if (p.due.isEmpty() && p.nw.isEmpty() && p.slip.isEmpty() && p.weak.isEmpty() && !(p.part && !DictL.dailyDictSteps(Collections.<String>emptyList()).isEmpty())) return null;
        if (!p.part) S.put("dayDone", new Obj().set("d", today()).set("n", 0).set("r", 0).set("w", 0).set("N", p.nw.size()).set("npd", set().num("newPerDay")));   // 今天这一趟定下几个新字，中途退出再进来不会变多
        List<Step> steps = new ArrayList<>();
        for (String c : p.nw) { Zi z = CH.get(c); Lesson L = z == null ? null : lessonAt(z.lesson); if (L != null && !L.custom && L.idx > maxUnlocked()) noteAhead(L); }   // 从后面的课补来的新字
        for (String c : p.nw) steps.add(new Step("learn", c));
        for (String c : p.nw) steps.add(quiz(c, easyType(c), false));
        int teach = 0;
        for (String c : shuffle(p.due)) {
            // 米迪认错了，你来教：每天最多 2 次，只用在有形近字的复习字上
            if (teach < 2 && !similarOf(c).isEmpty() && Core.lv(c) >= 2) { teach++; steps.add(quiz(c, "teach", true)); continue; }
            steps.add(quiz(c, pickType(c), true));
        }
        for (String c : p.slip) { Step s = quiz(c, !fillWords(c).isEmpty() ? "fill" : audioOn() ? "listen" : "py", false); s.slip = s.hard = true; steps.add(s); }
        for (String c : p.weak) { Step s = quiz(c, pickType(c), false); s.weak = true; steps.add(s); }
        // 打陨石这一站按天轮换：拼字（换掉 1～2 道复习题）或者词语小游戏一关
        if (p.game.equals("pin")) {
            int k = 0; for (int pass = 0; pass < 2; pass++) for (Step s : steps) if (k < 2 && s.k.equals("quiz") && (pass == 0 ? s.g : s.weak) && !s.t.equals("teach") && !s.t.equals("pz") && Words.pzOK(s.c)) { s.t = "pz"; k++; }
            if (k == 0) for (String c : p.pzx) { Step s = quiz(c, "pz", false); s.weak = true; steps.add(s); }
        } else if (p.game.equals("word")) {
            List<Integer> q = new ArrayList<>(); for (int j = 0; j < steps.size(); j++) if (steps.get(j).k.equals("quiz") && !steps.get(j).fin) q.add(j);
            Step s = new Step("word", ""); s.w = Words.wordRound(null); steps.add(q.isEmpty() ? steps.size() : q.get(Math.min(q.size() - 1, q.size() / 2)) + 1, s);
        }
        for (String c : shuffle(p.nw)) steps.add(read(c));
        String line = set().isFalse("sent") ? null : Sent.sentFor(p.nw);   // 读一读的最后：用今天的新字读一句话
        if (line != null) { Step s = new Step("sent", ""); s.line = line; s.nw = new ArrayList<>(p.nw); steps.add(s); }
        List<Step> ds = DictL.dailyDictSteps(p.nw); steps.addAll(ds);
        Sess ss = start("daily", steps); ss.five = !ds.isEmpty(); return ss;
    }
    /** 孩子自己要多学几个 */
    public static Sess extra(Extra xp) {
        List<Step> steps = new ArrayList<>(); for (String c : xp.nw) steps.add(new Step("learn", c));
        for (String c : xp.nw) steps.add(quiz(c, easyType(c), false)); for (String c : shuffle(xp.nw)) steps.add(read(c));
        if (xp.ahead != null) { noteAhead(xp.ahead); save(); }
        Sess ss = start("extra", steps); ss.aheadName = xp.ahead == null ? "" : xp.ahead.name; return ss;
    }
    static String testType(String c) {
        List<String> t = new ArrayList<>(); if (audioOn()) { t.add("listen"); t.add("listen"); } t.add("py");
        if (asrOn()) t.add("read"); else if (!info(c).emoji.isEmpty() && level() <= 1) t.add("pic");
        t.addAll(hardTypes(c)); return pick(t);
    }
    /** 小测验，字太少返回 null */
    public static Sess test(String kind) { return test(kind, testPool(kind)); }
    static Sess test(String kind, List<String> pool) {
        if (pool.size() < 3) return null; List<Step> steps = new ArrayList<>(); for (String c : pool) { Step s = quiz(c, testType(c), false); s.r = true; steps.add(s); }
        Sess ss = start("test", steps); ss.kind = kind; return ss;
    }
    public static final int RESCUE_N = 15;
    /** 救星星：快熄灭的字，最久没复习的先来 */
    public static Sess rescue() {
        List<String> q = head(dueList(), RESCUE_N); if (q.isEmpty()) return null; List<Step> steps = new ArrayList<>(); for (String c : shuffle(q)) steps.add(quiz(c, pickType(c), true)); return start("rescue", steps);
    }
    /** 自由练习：快熄灭的字先来，不够 10 个再从学过的字里随便抽 */
    public static Sess free() {
        List<String> dq = head(dueList(), 10), rest = new ArrayList<>(); for (String c : learnedList()) if (!dq.contains(c)) rest.add(c);
        List<String> all = new ArrayList<>(dq); all.addAll(head(shuffle(rest), 10 - dq.size())); List<String> pool = shuffle(all); if (pool.isEmpty()) return null;
        List<Step> steps = new ArrayList<>(); for (String c : pool) { Step s = quiz(c, audioOn() ? pick(new String[]{"listen", "listen", "read"}) : pickType(c), dq.contains(c)); s.six = true; steps.add(s); }
        return start("free", steps);
    }
    public static Sess place() { List<String> q = head(placeQueue(), 20); if (q.isEmpty()) return null; List<Step> steps = new ArrayList<>(); for (String c : q) steps.add(new Step("judge", c)); return start("place", steps); }
    public static Sess dict(String scope) { List<Step> s = DictL.dictPlan(scope); if (s.isEmpty()) return null; Sess ss = start("dict", s); ss.dscope = scope; return ss; }

    /* ---------- 识字量测试：按册分档，每档 6 个字，连续两档答对不到一半就停 ---------- */
    public static final int LV_N = 6; public static final int[] LV_MARK_N = {50, 300, 800, 1600, 2900}; public static final String[] LV_MARK = {"云朵", "月亮", "火星", "木星", "银河"};
    public static class Level { public List<List<String>> bands = new ArrayList<>(); public int[][] res; public int bi, low; }
    public static boolean levelDue() { List<Object> H = S.arr("levels"); if (H == null || H.isEmpty()) return knownCount() >= 20; return diffDays(((Obj) H.get(H.size() - 1)).str("d"), today()) >= 30; }
    public static Sess level0() {
        Sess ss = start("level", new ArrayList<Step>()); Level L = ss.lv = new Level();
        for (Book b : BOOKS) { List<String> l = new ArrayList<>(); for (Zi z : CH.values()) if (b.id.equals(z.book)) l.add(z.c); if (!l.isEmpty()) L.bands.add(l); }
        L.res = new int[L.bands.size()][2]; ss.steps.addAll(ss.lvSteps(0)); return ss;
    }
    List<Step> lvSteps(int bi) {
        List<String> q = new ArrayList<>(); for (String c : lv.bands.get(bi)) if (!info(c).py.isEmpty()) q.add(c); List<Step> o = new ArrayList<>();
        for (String c : head(shuffle(q), LV_N)) { Step s = quiz(c, audioOn() ? "listen" : "py", false); s.r = s.hard = true; s.v = "rock"; s.lvb = bi; o.add(s); } return o;
    }
    void levelMore() {
        int[] r = lv.res[lv.bi]; lv.low = r[1] > 0 && r[0] * 2 < r[1] ? lv.low + 1 : 0;
        if (lv.low >= 2 || lv.bi >= lv.bands.size() - 1) return; lv.bi++; steps.addAll(lvSteps(lv.bi));
    }
    /** 每档按答对比例扣掉蒙对的机会（4 选 1 是 25%），乘这一册的字数，加起来 */
    public int estimate() { double n = 0; for (int j = 0; j < lv.res.length; j++) { int[] r = lv.res[j]; if (r[1] > 0) n += Math.max(0, ((double) r[0] / r[1] - .25) / .75) * lv.bands.get(j).size(); } return (int) Math.round(n / 10) * 10; }

    /* ========== 走到哪一站 ========== */
    /** 0 认新字 · 1 打陨石 · 2 读一读 · 3 写一写 */
    public static int stationOf(Step s) { return s.k.equals("learn") ? 0 : s.k.equals("dict") ? 3 : s.k.equals("sent") || (s.is("quiz", "read") && s.fin) ? 2 : 1; }
    public int station() { if (!isDaily()) return -1; Step s = step(); if (s == null) return five ? 4 : 3; return maxSt = Math.max(maxSt, stationOf(s)); }
    public static void markDay(int st) { S.put("dayProg", new Obj().set("d", today()).set("st", st)); save(); }

    /* ========== 出题：把题型、选项定下来（定过就不再变） ========== */
    static String gameVariant() { return pick(now() / 86400000L % 2 != 0 ? new String[]{"rock", "feed"} : new String[]{"ufo", "feed"}); }
    static List<String> with(String c, List<String> o) { List<String> a = listOf(c); a.addAll(o); return shuffle(a); }
    public void prep(Step st) {
        String c = st.c; Zi x = info(c); shownAt = now(); int sn = station(); if (sn >= 0 && !st.k.equals("dict")) markDay(sn);   // 今天走到第几站，首页的航线要用
        if (st.k.equals("learn") && st.phase.equals("find") && st.fd == null) st.fd = findPuzzle(c);
        if (!st.k.equals("quiz")) return;
        if (st.t.equals("pz")) { if (st.pz == null) st.pz = Words.pzMake(c); return; }
        if (st.t.equals("pic") && (x.emoji.isEmpty() || picDistract(c, 3).isEmpty())) st.t = audioOn() ? "listen" : "read";
        if (st.t.equals("listen") && !audioOn()) st.t = x.emoji.isEmpty() ? "py" : "pic";
        if (st.t.equals("read")) return;
        if (st.t.equals("teach")) { if (st.wrongC == null) { String s = similarOf(c); st.wrongC = s.isEmpty() ? distract(c, 1).get(0) : s; } return; }
        if (st.t.equals("listen") && (st.v.equals("feed") || (st.v.isEmpty() && isDaily() && (st.v = gameVariant()).equals("feed")))) {
            if (st.opts == null) st.opts = with(c, Core.level() >= 2 ? hardDistract(c, 3, "listen") : distract(c, 3)); confused(st); return;
        }
        if (st.v.isEmpty() || st.v.equals("feed")) st.v = rnd() < .5 ? "rock" : "ufo";
        fillPrep(st);
        if (st.t.equals("fam") && st.opts == null) {
            Fam f = Fam.of(c); List<String> a = new ArrayList<>(), b = new ArrayList<>(); if (f != null) for (String z : f.all) if (!z.equals(c)) (Core.lv(z) > 0 ? a : b).add(z);
            a = shuffle(a); a.addAll(shuffle(b)); a = head(a, 3);
            if (a.size() >= 2 && audioOn()) { st.fph = f.ph; st.opts = with(c, a); } else st.t = "listen";
        }
        if (st.t.equals("homo") && st.opts == null) { Homo h = homoPlan(c); if (h != null) { st.word = h.word; st.opts = with(c, h.opts); } else st.t = fillWords(c).isEmpty() ? "py" : "fill"; }
        if ((st.t.equals("strk") || st.t.equals("nth")) && st.opts == null) {
            int n = strokeN(c);
            if (n >= 3) { if (st.t.equals("nth")) st.k0 = 1 + rnd(n - 1); int a = st.t.equals("nth") ? st.k0 + 1 : n; st.ans = "" + a; st.opts = numOpts(a); } else st.t = toneOpts(x.py).size() >= 2 ? "tone" : "py";
        }
        fillPrep(st);
        if (st.t.equals("tone") && st.opts == null) { List<String> to = toneOpts(x.py); if (to.size() >= 2) { st.ans = x.py; st.opts = with(x.py, head(shuffle(to), 3)); } else st.t = "py"; }
        if (st.t.equals("poly") && st.opts == null) {
            List<String[]> pl = polyList(c);
            if (pl.size() > 1) { String[] it = pick(pl); st.ans = it[0]; st.word = it[1]; List<String> o = new ArrayList<>(); for (String[] z : pl) if (!o.contains(z[0])) o.add(z[0]); for (String v : shuffle(toneOpts(it[0]))) if (o.size() < 4 && !o.contains(v)) o.add(v); st.opts = shuffle(head(o, 4)); if (!st.opts.contains(st.ans)) st.opts.set(0, st.ans); }
            else st.t = "py";
        }
        int n = st.six ? 5 : 3;
        if (st.opts == null && st.t.equals("fill")) st.opts = with(c, fillDistract(c, st.word, n));
        if (st.opts == null) st.opts = with(c, st.t.equals("pic") ? picDistract(c, 3) : Core.level() >= 2 || st.hard ? hardDistract(c, n, st.t) : distract(c, n));
        if (!st.t.equals("pic")) confused(st);
    }
    private void fillPrep(Step st) { if (st.t.equals("fill") && st.word == null) { List<String> f = fillWords(st.c); if (!f.isEmpty()) st.word = pick(f); else st.t = "py"; } }
    /** 选项不是字，是拼音或数字 */
    public static boolean plainOpts(Step st) { return st.t.equals("tone") || st.t.equals("poly") || st.t.equals("strk") || st.t.equals("nth"); }
    /** 上次和哪个字分不清，这次把那个字放进选项里一起考（只换一个干扰项） */
    void confused(Step st) {
        Obj k = cards().obj(st.c); String cf = k == null ? "" : k.str("cf"); if (cf.isEmpty() || cf.equals(st.c) || st.opts == null || st.opts.contains(cf) || plainOpts(st)) return;
        if (st.t.equals("fill") && allWords().contains(sub1(st.word, st.c, cf))) return;
        for (int j = 0; j < st.opts.size(); j++) if (!st.opts.get(j).equals(st.c)) { st.opts.set(j, cf); return; }
    }
    /** 找一找：把新字放进它自己的词里，再混进长得像的字组成的词 */
    public static Step.Find findPuzzle(String c) {
        List<List<String>> mine = new ArrayList<>(), decoy = new ArrayList<>(); for (String w : head(shuffle(fillWords(c)), 3)) mine.add(chars(w));
        Set<String> used = new HashSet<>(); used.add(c); List<String> ds = simOf(c); ds.addAll(distract(c, 4));
        for (String d : ds) {
            if (decoy.size() >= (mine.isEmpty() ? 4 : 2) || !used.add(d)) continue; String w = null;
            for (String x : info(d).words) { List<String> a = chars(x); if (w == null && a.size() >= 2 && a.size() <= 3 && !a.contains(c)) w = x; }
            decoy.add(w != null && !mine.isEmpty() ? chars(w) : listOf(d));
        }
        if (mine.isEmpty()) { mine.add(listOf(c)); mine.add(listOf(c)); }
        mine.addAll(decoy); Step.Find f = new Step.Find(); f.groups = shuffle(mine); for (List<String> g : f.groups) for (String ch : g) if (ch.equals(c)) f.left++; return f;
    }

    /* ========== 答题结果 ========== */
    static final List<Integer> COMBO = Arrays.asList(3, 5, 8, 12, 16, 20);
    public boolean comboUp;
    public void result(Step st, boolean ok) {
        if (st.done) return; st.done = true; comboUp = false;
        if (mode.equals("level")) { answers++; int[] r = lv.res[st.lvb]; r[1]++; if (ok) { r[0]++; correct++; gave = Reward.giveStars(1); } save(); return; }   // 识字量测试不动认字进度
        Obj k = cardOf(st.c); answers++;
        if (ok) {
            if (k.has("cf") && st.opts != null && st.opts.contains(k.str("cf"))) k.remove("cf");   // 放在一起也认对了，就不再特意考
            k.add("r", 1); correct++; gave = Reward.giveStars(1); combo++; best = Math.max(best, combo); comboMsg = "";
            if (COMBO.contains(combo) && Reward.giveStars(1) > 0) { comboMsg = "连击 ×" + combo + " 多给 1 颗星"; comboUp = true; }
        } else {
            k.add("w", 1); combo = 0; comboMsg = ""; String cf = st.t.equals("teach") ? st.wrongC : st.wo;
            if (!mode.equals("place")) logWrong(st.c, wrongKind(st.t), cf);
            if (cf != null && !cf.equals(st.c) && CH.containsKey(cf) && wrongKind(st.t).equals("see")) k.set("cf", cf);   // 记下和哪个字分不清，下次把它放进选项里
            if (!wrong.contains(st.c)) wrong.add(st.c);
        }
        if (st.g) {
            int prev = k.i("l"); grade(st.c, ok); if (isDaily()) dayDoneAdd("r");
            if (ok && !grew.contains(st.c)) grew.add(st.c);
            if (ok && k.num("w") >= 2 && k.i("l") > prev && k.i("l") >= 3 && !wrong.contains(st.c) && !conquered.contains(st.c)) conquered.add(st.c);
        }
        if (st.slip) { k.remove("ws"); if (!ok) grade(st.c, false); }
        if (st.weak) { if (!ok) grade(st.c, false); if (isDaily()) dayDoneAdd("r"); }
        if (st.fin && learnNew(st.c)) { if (isDaily()) dayDoneAdd("n"); newDone.add(st.c); star(1); }
        if (mode.equals("test") && !tres.containsKey(st.c)) tres.put(st.c, ok);
        tiredNote(ok);
        if (!ok && !st.r) { Step s = quiz(st.c, easyType(st.c), false); s.r = true; steps.add(Math.min(steps.size(), i + 3), s); }
        save();
    }
    /** 摸底：认识 / 不认识 */
    public void judge(Step st, boolean ok) {
        if (st.done) return; st.done = true; Obj k = cardOf(st.c);
        if (ok) { k.set("l", 3).set("d", addDays(today(), 1 + rnd(6))).set("s", today()).add("r", 1); placeKnown++; star(1); newDone.add(st.c); } else k.set("p", 1);
        save();
    }
    /** 描完、找完、照着写完：多得一颗星 */
    public void bonus() { star(1); save(); }
    /** 读完一句话（sents）、玩完一关词语小游戏（wgames）：给一颗星，不算对错。返回发了几颗 */
    public int played(String stat) { int g = Reward.giveStars(1, false); stat().add(stat, 1); save(); return g; }
    /** 下一步。识字量测试做完一档会自动加下一档 */
    public void advance() { i++; if (mode.equals("level") && i >= steps.size()) levelMore(); }

    /* ---------- 累了就停：最近 5 题错 4 题、连错 3 题、或者 3 题不到 1.5 秒就点错 ---------- */
    static final List<String> TIRED = Arrays.asList("daily", "free", "rescue", "extra", "test");
    void tiredNote(boolean ok) {
        if (set().isFalse("tired") || !TIRED.contains(mode)) return;
        recent.add(new boolean[]{ok, !ok && shownAt > 0 && now() - shownAt < 1500}); if (recent.size() > 5) recent.remove(0); if (tiredAsked) return;
        int w = 0, f = 0, n = recent.size(); for (boolean[] x : recent) { if (!x[0]) w++; if (x[1]) f++; }
        boolean run3 = n >= 3 && !recent.get(n - 1)[0] && !recent.get(n - 2)[0] && !recent.get(n - 3)[0];
        if ((n >= 5 && w >= 4) || run3 || f >= 3) tired = true;
    }
    /** 这时候该停下休息了吗。一次任务最多一次，只剩一两题就做完 */
    public boolean tiredStop() {
        if (ending) return true; if (!tired || tiredAsked || i >= steps.size() - 2) return false;
        tiredAsked = true; tired = false; ending = true; logAdd("tr", 1); save(); return true;
    }

    /* ========== 收尾 ========== */
    public void endLog() {
        int secs = (int) Math.min(1800, Math.round((now() - t0) / 1000.0)); if (mode.equals("level")) { logAdd("s", secs); return; }
        logAdd("a", answers, "ok", correct, "n", mode.equals("place") ? 0 : newDone.size(), "s", secs, "x", 1);
    }
    public static void quit() { if (cur != null) { cur.endLog(); checkBadges(); save(); } cur = null; }

    /** 结束画面要显示的东西 */
    public static class End {
        public String title, say, parentChar; public List<Badge> badges; public TestRes tr; public DictL.Res dr; public List<String> lit = new ArrayList<>();
        public String rankUp; public List<List<Lesson>> units = new ArrayList<>(); public List<Lesson> lessons = new ArrayList<>(); public List<String> conquered; public String bookCert;
        public int newVis = -1, nextVis = -1, fuel = 100, left; public Extra more; public boolean morePlace;
        public int lvN, lvPrev = -1, lvGot = -1, lvNext = -1, lvMins;
    }
    public End finish() {
        End e = new End(); String t = today(); endLog();
        if (isDaily()) {
            star(3); if (!S.str("lastDone").equals(t)) { S.set("streak", Reward.nextStreak(t)); S.set("lastDone", t); }
            stat().set("bestStreak", Math.max(stat().num("bestStreak"), S.num("streak"))); if (hour() < 8) stat().add("early", 1);
            markDay(five ? 5 : 4); if (!dres.isEmpty()) DictL.applyDict();
            prize = Reward.drawTreasure(); if (prize[1].equals("stars")) star(5);
        }
        if (mode.equals("place")) stat().add("place", 1);
        if (mode.equals("extra")) { extraUsed(); star(1); }
        if (mode.equals("test")) { e.tr = applyTest(tres, kind); Reward.giveStars(2); }
        if (mode.equals("dict")) { e.dr = DictL.applyDict(); star(2); }
        stat().add("sessions", 1).set("bestCombo", Math.max(stat().num("bestCombo"), best));
        if (!mode.equals("place") && answers >= 10 && correct == answers) stat().add("perfect", 1);
        e.badges = checkBadges(); save();
        for (Map.Entry<String, List<Lesson>> u : litUnitSet().entrySet()) if (!litU0.contains(u.getKey()) && e.units.size() < 2) e.units.add(u.getValue());
        if (e.units.isEmpty()) for (int x : litLessonSet()) if (!litL0.contains(x) && e.lessons.size() < 2) e.lessons.add(LESSONS.get(x));
        int r1 = rankOf(knownCount()); if (r1 > rankOf(startKnown)) e.rankUp = RANK_NAME[r1];
        e.conquered = head(conquered, 4); for (Badge b : e.badges) if (e.bookCert == null && b.id.matches("b\\d[ab]")) e.bookCert = b.id.substring(1);
        if (e.dr != null) e.lit = head(e.dr.ok, 12);
        else if (e.tr != null) { for (Map.Entry<String, Boolean> x : tres.entrySet()) if (x.getValue() && e.lit.size() < 12) e.lit.add(x.getKey()); }
        else { List<String> a = new ArrayList<>(newDone); for (String c : grew) if (!a.contains(c)) a.add(c); e.lit = head(a, 10); }
        int st = S.i("stars"), v1 = visitors(st); if (v1 > visitors(startStars)) e.newVis = v1 - 1; else if (v1 < ALIEN_THR.length) e.nextVis = v1; e.fuel = fuelPct();
        if (mode.equals("rescue")) e.left = dueList().size(); if (mode.equals("extra")) e.more = extraPlan(); e.morePlace = mode.equals("place") && !placeQueue().isEmpty();
        e.title = e.dr != null ? "听写完成！" : e.tr != null ? "测验完成！" : mode.equals("place") ? "摸底完成！" : isDaily() ? "今天的航线完成啦！" : mode.equals("extra") ? (aheadName.isEmpty() ? "又点亮了新星星！" : "探险成功！") : mode.equals("rescue") ? "救回 " + grew.size() + " 颗星星！" : "挑战完成！";
        String xs = e.rankUp != null ? "恭喜你晋升为" + e.rankUp + "！" : !e.units.isEmpty() ? e.units.get(0).get(0).unit + "全部点亮通关啦！" : !e.lessons.isEmpty() ? "点亮了" + e.lessons.get(0).name + "整座星座！" : !e.conquered.isEmpty() ? "太厉害啦，把难字" + e.conquered.get(0) + "彻底收服啦！" : "";
        say = e.say = isDaily() ? "今天的航线完成啦！" + xs + "点一点宝箱！" : e.tr != null ? "测验完成！你认出了好多字，真棒！" : e.dr != null ? "听写完成！" + (e.dr.ok.isEmpty() ? "多练练就会写啦！" : "你会写好多字了，真棒！") : mode.equals("rescue") ? "救回了 " + grew.size() + " 颗星星，真棒！" + (e.left > 0 ? "还有 " + e.left + " 颗，歇一歇再来救。" : "星空全都亮起来啦！") : xs.isEmpty() ? "真棒！" : xs;
        if (isDaily() && !e.lit.isEmpty()) e.parentChar = pick(e.lit);
        return e;
    }
    public End finishLevel() {
        End e = new End(); endLog(); e.lvN = estimate(); List<Object> H = S.list("levels"); if (!H.isEmpty()) e.lvPrev = ((Obj) H.get(H.size() - 1)).i("n");
        H.add(new Obj().set("d", today()).set("n", e.lvN).set("q", answers)); while (H.size() > 24) H.remove(0);
        Reward.giveStars(2); stat().add("sessions", 1); e.badges = checkBadges(); save();
        for (int j = 0; j < LV_MARK_N.length; j++) if (LV_MARK_N[j] <= e.lvN) e.lvGot = j; else if (e.lvNext < 0) e.lvNext = j;
        e.lvMins = Math.max(1, (int) Math.round((now() - t0) / 60000.0)); e.title = e.lvGot >= 0 ? "火箭飞过了" + LV_MARK[e.lvGot] + "！" : "火箭起飞啦！";
        say = e.say = "你大约认识" + e.lvN + "个字！" + e.title + (e.lvNext >= 0 ? "再认识" + (LV_MARK_N[e.lvNext] - e.lvN) + "个字，就能飞到" + LV_MARK[e.lvNext] + "。" : ""); return e;
    }
    /** 打开宝箱：帽子和涂装直接换上 */
    public static void wearPrize(String[] t) { if (t[1].equals("hat")) S.set("hat", t[0]); if (t[1].equals("paint")) S.set("paint", t[0]); save(); }
}
