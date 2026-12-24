package cn.midi.renzi.core;

import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 存档（多个孩子）、复习算法、每天的安排、小测验、勋章、干扰项。对应网页版 src/core.js，同名函数做同样的事。 */
public final class Core {
    private Core() { }

    /** 平台提供的：读写存档、有没有声音、有没有语音识别 */
    public interface Host {
        String loadRaw();
        void saveRaw(String json);
        boolean ttsReady();
        boolean asrSupported();
        void toast(String t);
    }
    public static Host host;

    /* ========== 存档 ========== */
    /** S 是正在学习的孩子，WD 是整个存档 {v:2, cur, kids:[…]} */
    public static Obj S, WD;
    public static final int KID_COLORS_N = 6;

    static String b36(long n) { return Long.toString(n, 36); }
    public static String kidId() { return "k" + b36(now()) + b36((long) Math.floor(rnd() * 1e4)); }
    static Obj freshSettings() {
        return new Obj().set("newPerDay", 5).set("maxReview", 20).set("audio", true).set("rate", .8).set("sfx", true).set("preview", false)
            .set("pinyin", "learn").set("asr", true).set("dailyDict", 2).set("reviewDay", 0);
    }
    static Obj freshStat() { return new Obj().set("sessions", 0).set("bestStreak", 0).set("bestCombo", 0).set("perfect", 0).set("place", 0).set("early", 0); }
    public static Obj fresh() {
        return new Obj().set("v", 1).set("name", "").set("progress", 0).set("onboarded", false).set("id", kidId()).set("color", 0)
            .set("settings", freshSettings())
            .set("cards", new Obj()).set("stars", 0).set("streak", 0).set("lastDone", "").set("log", new Obj()).set("badges", new Obj()).set("paint", "")
            .set("stat", freshStat())
            .set("custom", new ArrayList<Object>()).set("edits", new Obj()).set("wishes", new ArrayList<Object>()).set("redeems", new ArrayList<Object>()).set("spent", 0);
    }
    /** 老存档补上缺的字段 */
    public static Obj merge(Obj o) {
        Obj b = fresh(); b.putAll(o);
        Obj st = freshSettings(); if (o.obj("settings") != null) st.putAll(o.obj("settings")); b.put("settings", st);
        Obj sa = freshStat(); if (o.obj("stat") != null) sa.putAll(o.obj("stat")); b.put("stat", sa);
        for (String k : new String[]{"cards", "log", "badges", "edits"}) if (b.obj(k) == null) b.put(k, new Obj());
        for (String k : new String[]{"custom", "wishes", "redeems"}) if (b.arr(k) == null) b.put(k, new ArrayList<Object>());
        b.set("progress", clamp(b.num("progress"), 0, BASE_LESSONS - 1));
        if (!b.isTrue("id")) b.set("id", kidId());
        if (!(b.get("color") instanceof Double) || b.num("color") < 0) b.set("color", 0);
        if (!b.isTrue("syncAt")) b.set("syncAt", today());
        if (!b.isTrue("wcSince")) b.set("wcSince", today());   // 2.5 起记录答错的字
        b.set("spent", Math.max(0, b.num("spent")));
        // 坏掉的卡片（不是 {…}）留着会让后面每一步都出错，去掉
        List<String> bad = new ArrayList<>(); Obj cards = b.obj("cards"); for (String c : cards.keySet()) if (cards.obj(c) == null) bad.add(c); for (String c : bad) cards.remove(c);
        return b;
    }
    public static List<Object> kids() { return WD.arr("kids"); }
    public static Obj kid(int i) { return (Obj) kids().get(i); }
    public static int cur() { return WD.i("cur"); }

    public static void load() {
        String raw = host.loadRaw(); Object o = null;
        if (raw != null && !raw.isEmpty()) try { o = Json.parse(raw); } catch (IllegalArgumentException e) { o = null; }
        Obj ob = o instanceof Obj ? (Obj) o : null;
        if (!useWorld(ob)) {
            // 1.x / 2.0 的存档只有一个孩子：原样变成第一个账号
            S = ob != null ? merge(ob) : fresh();
            WD = new Obj().set("v", 2).set("cur", 0).set("kids", new ArrayList<Object>()); kids().add(S);
            if (ob != null) save();
        }
        if (!S.isTrue("id")) S.set("id", kidId());
        rebuildCustom();
    }
    /** 用一份多孩子存档替换现在的；不是这种格式返回 false */
    public static boolean useWorld(Obj ob) {
        List<Object> ks = ob == null ? null : ob.arr("kids"); if (ks == null || ks.isEmpty()) return false;
        List<Object> nk = new ArrayList<>(); for (Object k : ks) nk.add(merge(k instanceof Obj ? (Obj) k : new Obj()));
        WD = new Obj().set("v", 2).set("cur", 0).set("kids", nk); WD.set("cur", clamp((int) ob.num("cur"), 0, nk.size() - 1)); S = kid(cur());
        return true;
    }
    public static void save() {
        if (WD != null) kids().set(cur(), S);
        host.saveRaw(Json.write(WD));
    }
    public static boolean switchKid(int i) {
        if (i < 0 || i >= kids().size()) return false;
        save(); WD.set("cur", i); S = kid(i); rebuildCustom(); save(); return true;
    }
    public static Obj addKid() {
        Obj k = fresh();
        for (String x : new String[]{"audio", "rate", "sfx", "asr", "pinyin"}) k.obj("settings").put(x, set().get(x));
        k.set("id", kidId());
        int col = -1; for (int c = 0; c < KID_COLORS_N && col < 0; c++) { boolean used = false; for (Object x : kids()) if (((Obj) x).i("color") == c) used = true; if (!used) col = c; }
        k.set("color", col < 0 ? kids().size() % KID_COLORS_N : col);
        save(); WD.set("prevCur", cur()); kids().add(k); WD.set("cur", kids().size() - 1); S = k; rebuildCustom(); save();
        return k;
    }
    public static boolean removeKid(int i) {
        if (kids().size() <= 1 || i < 0 || i >= kids().size()) return false;
        String id = S.str("id"); kids().remove(i);
        int j = 0; for (int x = kids().size() - 1; x >= 0; x--) if (kid(x).str("id").equals(id)) j = x;
        WD.set("cur", j); S = kid(j); rebuildCustom(); save(); return true;
    }
    /** 清空全部 */
    public static void wipe() { S = fresh(); WD = new Obj().set("v", 2).set("cur", 0).set("kids", new ArrayList<Object>()); kids().add(S); rebuildCustom(); save(); }
    /** 用一个孩子的备份码替换现在的孩子 */
    public static void importKid(Obj o) {
        int same = -1; for (int i = 0; i < kids().size(); i++) if (o.isTrue("id") && same < 0 && kid(i).str("id").equals(o.str("id"))) same = i;
        Object id = S.get("id"), col = S.get("color"); S = merge(o);
        if (same < 0 || same != cur()) { S.put("id", id); S.put("color", col); }
        kids().set(cur(), S); rebuildCustom(); save();
    }
    public static String kidName(Obj k) { return k.isTrue("name") ? k.str("name") : "小朋友"; }

    public static Obj set() { return S.obj("settings"); }
    public static Obj stat() { return S.obj("stat"); }
    public static Obj cards() { return S.obj("cards"); }

    /* ========== 字和课 ========== */
    public static void rebuildCustom() {
        while (LESSONS.size() > BASE_LESSONS) LESSONS.remove(LESSONS.size() - 1);
        List<Object> cs = S.arr("custom"); if (cs == null) return;
        for (int i = 0; i < cs.size(); i++) {
            Obj g = (Obj) cs.get(i); List<String> chars = hanOnly(g.str("chars"));
            for (String c : chars) if (!CH.containsKey(c)) { Zi z = new Zi(); z.c = c; CH.put(c, z); }
            Lesson L = new Lesson(); L.id = "c-" + i; L.book = "custom"; L.bookName = L.unit = "自定义字组"; L.name = g.isTrue("name") ? g.str("name") : "字组" + (i + 1);
            L.chars = chars; L.idx = LESSONS.size(); L.custom = true; LESSONS.add(L);
        }
    }
    public static List<Lesson> lessonsOf(String bid) { List<Lesson> o = new ArrayList<>(); for (Lesson L : LESSONS) if (L.book.equals(bid)) o.add(L); return o; }
    /** 一个字的资料，家长改过的盖在上面 */
    public static Zi info(String c) {
        Zi b = CH.get(c); Obj e = S == null || S.obj("edits") == null ? null : S.obj("edits").obj(c);
        if (b == null) { b = new Zi(); b.c = c; }
        if (e == null) return b;
        Zi z = new Zi(); z.c = b.c; z.py = b.py; z.words = b.words; z.emoji = b.emoji; z.story = b.story; z.alt = b.alt; z.wpy = b.wpy; z.lesson = b.lesson; z.book = b.book;
        if (e.has("py")) z.py = e.str("py"); if (e.has("story")) z.story = e.str("story"); if (e.has("emoji")) z.emoji = e.str("emoji");
        if (e.arr("words") != null) { z.words = new ArrayList<>(); for (Object w : e.arr("words")) z.words.add(String.valueOf(w)); }
        return z;
    }
    /** 家长改一个字的拼音、组词、小故事、图；和内置的一样就不记 */
    public static void editChar(String c, String py, String words, String story, String emoji) {
        Zi b = CH.get(c); if (b == null) b = new Zi(); Obj e = new Obj(); py = cut(py, 20); story = cut(story, 140); emoji = join(head(chars(emoji.trim()), 4), ""); List<String> w = new ArrayList<>(); for (String x : words.split("[,，、;；\\s]+")) if (!x.trim().isEmpty() && w.size() < 4) w.add(x.trim());
        if (!py.equals(b.py)) e.set("py", py); if (!w.equals(b.words)) e.put("words", new ArrayList<Object>(w)); if (!story.equals(b.story)) e.set("story", story); if (!emoji.equals(b.emoji)) e.set("emoji", emoji);
        if (e.isEmpty()) S.obj("edits").remove(c); else S.obj("edits").put(c, e); save();
    }
    private static String cut(String t, int n) { t = t.trim(); return t.substring(0, Math.min(n, t.length())); }
    /** 组词的拼音：内置词用整理好的（多音字按词读），家长改过的按单字拼起来 */
    public static String wordPy(String c, String w) {
        Zi b = CH.get(c); int i = b == null ? -1 : b.words.indexOf(w);
        if (i >= 0 && i < b.wpy.size() && !b.wpy.get(i).isEmpty()) return b.wpy.get(i);
        List<String> o = new ArrayList<>(); for (String ch : chars(w)) if (isHan(ch)) { String p = info(ch).py; if (!p.isEmpty()) o.add(p); }
        return join(o, " ");
    }
    /** learn 学习和看字时显示（题目里不显示）；all 全部显示；off 不显示 */
    public static boolean pyShow(String where) {
        String m = set().str("pinyin"); if (!m.equals("off") && where.equals("quiz") && level() == 0) return true;
        return m.equals("all") || (m.equals("learn") && where.equals("learn"));
    }
    public static Lesson lessonAt(int i) { return i >= 0 && i < LESSONS.size() ? LESSONS.get(i) : null; }
    public static int progress() { return S.i("progress"); }
    /** 正在学的课（进度坏了也不会越界） */
    public static Lesson curLesson() { return LESSONS.get(clamp(progress(), 0, BASE_LESSONS - 1)); }
    public static String lessonLabel(int i) { Lesson L = lessonAt(i); return L == null ? "" : L.bookName + " · " + L.name; }

    /* ========== 星星等级和复习 ========== */
    public static final int[] INTERVALS = {0, 1, 2, 4, 7, 15, 30};
    public static final int MAX_LEVEL = 6;
    public static final String[] STAGE = {"星尘", "小星星", "小星星", "亮星星", "亮星星", "大星星", "星球"};
    public static final int[] STAGE_LV = {0, 1, 3, 5, 6};
    public static int lv(String c) { Obj k = cards().obj(c); return k == null ? 0 : k.i("l"); }
    public static Obj cardOf(String c) { Obj k = cards().obj(c); if (k == null) { k = new Obj().set("l", 0).set("d", "").set("r", 0).set("w", 0).set("s", ""); cards().put(c, k); } return k; }
    public static void grade(String c, boolean ok) {
        Obj k = cardOf(c); String t = today();
        if (ok) { k.set("l", Math.min(MAX_LEVEL, k.i("l") + 1)); k.set("d", addDays(t, INTERVALS[clamp(k.i("l"), 0, MAX_LEVEL)])); }
        else { k.set("l", Math.max(1, k.i("l") - 2)); k.set("d", addDays(t, 1)); }
    }
    public static boolean learnNew(String c) { Obj k = cardOf(c); if (k.i("l") == 0) { k.set("l", 1).set("d", addDays(today(), 1)).set("s", today()); return true; } return false; }
    public static int maxUnlocked() { return Math.min(BASE_LESSONS - 1, progress() + (set().isTrue("preview") ? 1 : 0)); }
    public static boolean lessonOpen(Lesson L) { return L.custom || L.idx <= maxUnlocked(); }
    public static List<String> unlockedChars() {
        Set<String> seen = new HashSet<>(); List<String> out = new ArrayList<>();
        for (Lesson L : LESSONS) if (lessonOpen(L)) for (String c : L.chars) if (seen.add(c)) out.add(c);
        return out;
    }
    /** 今天学的新字：这一课剩的不够 n 个，就从后面的课接着补；家长关了“自动进入下一课”就不补 */
    public static List<String> dailyNew(int n) {
        List<String> q = newQueue();
        if (q.size() < n && !set().isFalse("auto")) {
            Set<String> seen = new HashSet<>(q);
            for (int i = maxUnlocked() + 1; i < BASE_LESSONS && q.size() < n; i++) for (String c : LESSONS.get(i).chars) if (lv(c) == 0 && seen.add(c)) q.add(c);
        }
        return head(q, n);
    }
    /** 新字队列：当前课（含预习）→ 前面摸底标过“不认识”的 → 自定义字组 */
    public static List<String> newQueue() {
        Set<String> seen = new HashSet<>(); List<String> out = new ArrayList<>(); int hi = maxUnlocked();
        for (int i = progress(); i <= hi; i++) for (String c : LESSONS.get(i).chars) if (lv(c) == 0 && seen.add(c)) out.add(c);
        for (int i = 0; i < progress(); i++) for (String c : LESSONS.get(i).chars) { Obj k = cards().obj(c); if (k != null && k.i("l") == 0 && k.isTrue("p") && seen.add(c)) out.add(c); }
        for (int i = BASE_LESSONS; i < LESSONS.size(); i++) for (String c : LESSONS.get(i).chars) if (lv(c) == 0 && seen.add(c)) out.add(c);
        return out;
    }
    public static boolean syncDue() { return S.isTrue("onboarded") && S.isTrue("syncAt") && diffDays(S.str("syncAt"), today()) >= 14; }
    public static List<String> learnedList() { List<String> o = new ArrayList<>(); for (Map.Entry<String, Object> e : cards().entrySet()) if (((Obj) e.getValue()).num("l") > 0) o.add(e.getKey()); return o; }
    public static boolean isFading(String c) { Obj k = cards().obj(c); return k != null && k.i("l") > 0 && k.isTrue("d") && k.str("d").compareTo(today()) <= 0; }
    /** 到期的字：昨天刚学、刚答错的（1～2 级）先来，其他的谁拖得最久谁先来 */
    public static List<String> dueList() {
        String t = today(); List<String> o = new ArrayList<>();
        for (String c : learnedList()) { Obj k = cards().obj(c); if (k.isTrue("d") && k.str("d").compareTo(t) <= 0) o.add(c); }
        Collections.sort(o, new Comparator<String>() { public int compare(String a, String b) {
            Obj x = cards().obj(a), y = cards().obj(b); int fx = x.i("l") <= 2 ? 0 : 1, fy = y.i("l") <= 2 ? 0 : 1; if (fx != fy) return fx - fy;
            int d = x.str("d").compareTo(y.str("d")); return d != 0 ? d : x.i("l") - y.i("l"); } });
        return o;
    }
    /** 今天的航线已经做掉多少：n 新字、r 复习、w 写字 */
    public static Obj dayDone() { Obj x = S.obj("dayDone"); String t = today(); return x != null && x.str("d").equals(t) && !S.str("lastDone").equals(t) ? x : new Obj().set("n", 0).set("r", 0).set("w", 0); }
    public static void dayDoneAdd(String k) { String t = today(); Obj x = S.obj("dayDone"); if (x == null || !x.str("d").equals(t)) { x = new Obj().set("d", t).set("n", 0).set("r", 0).set("w", 0); S.put("dayDone", x); } x.add(k, 1); }
    /** 当前课的字都学过了，就自动进入下一节还有未点亮字的课 */
    public static boolean autoAdvance() {
        if (set().isFalse("auto")) return false;
        boolean moved = false; int guard = 0;
        while (newQueue().isEmpty() && progress() < BASE_LESSONS - 1 && guard++ < BASE_LESSONS) { S.add("progress", 1); moved = true; }
        if (moved) save(); return moved;
    }
    public static final int CAP_MAX = 60, MIN_NEW = 5;
    public static int dailyCap() { int v = set().i("dailyCap"); if (v > 0) return v; int g = curGrade(); return g <= 1 ? 25 : g <= 2 ? 30 : 36; }
    static int reviewDay() { return set().has("reviewDay") ? set().i("reviewDay") : 0; }
    /** 复习日只复习不学新字；可没有什么可复习的时候（比如第一天）照常学新字 */
    public static boolean isReviewDay() {
        int v = reviewDay(); if (!(v >= 0 && weekday() == v)) return false;
        return !dueList().isEmpty() || !slipList().isEmpty() || !weakList(Collections.<String>emptySet()).isEmpty();
    }
    public static String reviewDayName() { int v = reviewDay(); return v < 0 || v > 6 ? "" : "周" + "日一二三四五六".charAt(v); }
    /** 听写写错、还没在认字里再练过的字 */
    public static List<String> slipList() { String t = today(); List<String> o = new ArrayList<>(); for (String c : learnedList()) { Obj k = cards().obj(c); if (k.isTrue("ws") && k.str("ws").compareTo(t) < 0) o.add(c); } return o; }
    /** 不牢的字：还没到复习日子，但等级低或错过的 */
    public static List<String> weakList(Set<String> excl) {
        List<String> o = new ArrayList<>(); for (String c : learnedList()) { Obj k = cards().obj(c); if (!excl.contains(c) && (k.i("l") <= 3 || k.num("w") > 0)) o.add(c); }
        Collections.sort(o, new Comparator<String>() { public int compare(String a, String b) { Obj x = cards().obj(a), y = cards().obj(b); int d = x.i("l") - y.i("l"); return d != 0 ? d : Double.compare(y.num("w"), x.num("w")); } });
        return o;
    }

    public static class Plan {
        public List<String> due, nw, slip, weak, pzx; public int cap, xtra, later; public boolean review, part; public String game;
        public int work() { return due.size() + slip.size() + weak.size(); }
    }
    /** 今天学什么：几个新字、复习哪些、带什么小游戏。总题量不超过上限 */
    public static Plan plan() {
        autoAdvance();
        Plan P = new Plan(); boolean rd = isReviewDay(); List<String> all = dueList(); int cap = dailyCap(), npd = set().i("newPerDay"), mr = set().i("maxReview");
        List<String> due = head(all, mr); int n = rd ? 0 : npd;
        // 要复习的字积压多了就少学点新字，但至少留家长选的一半
        if (due.size() >= 15) n = (int) Math.ceil(n / 2.0); else if (due.size() >= 10) n = (int) Math.ceil(n * .7);
        int least = Math.min(MIN_NEW, Math.min(npd, level() == 0 ? 3 : 99));
        if (!rd) n = Math.max(n, least);
        if (level() == 0) n = Math.min(n, 3);
        Set<String> inDue = new HashSet<>(due); List<String> slip = new ArrayList<>(); for (String c : slipList()) if (!inDue.contains(c) && slip.size() < 3) slip.add(c);
        int dw = DictL.dailyDictWant();
        int keep = Math.min(due.size(), Math.max(0, 8 - slip.size()));
        boolean autoCap = !(set().num("dailyCap") > 0);
        if (autoCap) cap = Math.max(cap, Math.min(CAP_MAX, n * 4 + due.size() + slip.size() + dw * 2));
        int room = cap - dw * 2 - slip.size();
        n = Math.max(0, Math.min(n, Math.floorDiv(room - keep, 4)));
        if (!rd && (autoCap || cap >= 30)) n = Math.max(n, least);   // 家长把题量压到 20 题时照家长的
        if (!rd && n == 0 && npd > 0 && due.size() < room) n = 1;
        Obj dd = dayDone(); int used = Math.min(n, dd.i("n")) * 4 + dd.i("r");
        n = Math.max(0, n - dd.i("n"));
        if (dd.has("N") && (dd.i("n") > 0 || dd.i("r") > 0) && dd.num("npd") == set().num("newPerDay")) n = Math.min(n, Math.max(0, dd.i("N") - dd.i("n")));
        // 2.6 的新题顶替旧题，总量不变
        String game = rd ? "" : Words.todayGame();
        boolean sentOn = !rd && n > 0 && !set().isFalse("sent") && Sent.sentFor(dailyNew(n)) != null;
        int xtra = (game.equals("word") ? 2 : 0) + (sentOn ? 2 : 0);
        due = head(due, Math.max(rd || cap < 30 ? 0 : Math.max(0, 5 - dd.i("r")), room - used - n * 4 - xtra));
        List<String> pzx = new ArrayList<>(); boolean anyPz = false; for (String c : due) if (Words.pzOK(c)) anyPz = true;
        if (game.equals("pin") && !anyPz) {
            Set<String> skip = new HashSet<>(due); skip.addAll(slip); skip.addAll(dailyNew(n));
            List<String> pool = new ArrayList<>(); for (String c : Words.pzPool()) if (!skip.contains(c)) pool.add(c);
            pool = shuffle(pool); sortByLv(pool); pzx = head(pool, 2);
            int over = used + n * 4 + due.size() + xtra + pzx.size() - room;
            if (over > 0) due = head(due, Math.max(Math.min(due.size(), 5), due.size() - over));
        }
        List<String> weak = new ArrayList<>();
        if (rd) { inDue.addAll(due); inDue.addAll(slip); weak = head(weakList(inDue), Math.max(0, Math.min(15, room - used - due.size()))); }
        P.due = due; P.nw = dailyNew(n); P.cap = cap; P.slip = slip; P.weak = weak; P.review = rd; P.game = game; P.xtra = xtra + pzx.size(); P.pzx = pzx;
        P.later = Math.max(0, Math.min(all.size(), mr) - due.size()); P.part = dd.i("n") > 0 || dd.i("r") > 0 || dd.i("w") > 0;
        return P;
    }
    static void sortByLv(List<String> a) { Collections.sort(a, new Comparator<String>() { public int compare(String x, String y) { return lv(x) - lv(y); } }); }
    /** 孩子最近 7 天实际一题用几秒（没有记录按 22 秒） */
    public static double secPerQ() {
        double a = 0, s = 0; String t = today(); Obj log = S.obj("log");
        for (int i = 0; i < 7; i++) { Obj L = log.obj(addDays(t, -i)); if (L != null && L.num("a") > 0) { a += L.num("a"); s += L.num("s"); } }
        return a >= 50 ? clamp(s / a, 10, 25) : 22;
    }
    public static int dayMinutes(Plan p, int dn) { return Math.max(2, (int) Math.ceil(((p.nw.size() * 4 + p.due.size() + p.slip.size() + p.weak.size() + p.xtra) + dn * 2) * secPerQ() / 60)); }

    /* ---------- 孩子自己选择多学 ---------- */
    public static final int EXTRA_MAX = 2, EXTRA_N = 3;
    public static class Extra { public List<String> nw; public Lesson ahead; }
    static Lesson aheadLesson() { for (int i = maxUnlocked() + 1; i < BASE_LESSONS; i++) for (String c : LESSONS.get(i).chars) if (lv(c) == 0) return LESSONS.get(i); return null; }
    public static int extraLeft() { Obj e = S.obj("extra"); return e != null && e.str("d").equals(today()) ? Math.max(0, EXTRA_MAX - e.i("n")) : EXTRA_MAX; }
    public static Extra extraPlan() {
        if (set().isFalse("more") || extraLeft() <= 0) return null;
        Extra x = new Extra(); x.nw = head(newQueue(), EXTRA_N);
        if (x.nw.isEmpty()) { x.ahead = aheadLesson(); if (x.ahead != null) { for (String c : x.ahead.chars) if (lv(c) == 0 && x.nw.size() < EXTRA_N) x.nw.add(c); } }
        return x.nw.isEmpty() ? null : x;
    }
    public static void noteAhead(Lesson L) { if (L != null && !(S.has("aheadMax") && S.i("aheadMax") >= L.idx)) S.set("aheadMax", L.idx); }
    public static void extraUsed() { String t = today(); Obj e = S.obj("extra"); if (e == null || !e.str("d").equals(t)) { e = new Obj().set("d", t).set("n", 0); S.put("extra", e); } e.add("n", 1); }

    /* ========== 小测验 ========== */
    public static final String[] GRADE_NAMES = {"", "一", "二", "三", "四", "五", "六"};
    public static int gradeOf(String bid) { char c = bid == null || bid.isEmpty() ? 'x' : bid.charAt(0); return c >= '0' && c <= '9' ? c - '0' : 0; }
    public static int curGrade() { Lesson L = lessonAt(progress()); int g = gradeOf((L == null ? LESSONS.get(0) : L).book); return g == 0 ? 1 : g; }
    public static List<Integer> gradesAvail() { List<Integer> g = new ArrayList<>(); for (Book b : BOOKS) { int n = gradeOf(b.id); if (n > 0 && !g.contains(n)) g.add(n); } return g; }
    public static List<String> testPool(String kind) {
        if (kind.equals("learned")) {
            List<String> L = learnedList(); String t = today(); final Map<String, Double> sc = new HashMap<>();
            for (String c : L) { Obj k = cards().obj(c); sc.put(c, (k.num("w") - k.num("r") * .3) * 2 + (6 - k.num("l")) + (k.isTrue("d") && k.str("d").compareTo(t) <= 0 ? 3 : 0) + rnd() * 2); }
            Collections.sort(L, new Comparator<String>() { public int compare(String a, String b) { return Double.compare(sc.get(b), sc.get(a)); } });
            return head(L, 15);
        }
        int g = Integer.parseInt(kind.substring(1)); List<List<String>> groups = new ArrayList<>();
        for (Lesson L : LESSONS) if (!L.custom && gradeOf(L.book) == g) {
            List<String> q = new ArrayList<>(); for (String c : L.chars) if (CH.containsKey(c) && CH.get(c).lesson == L.idx) q.add(c);
            q = shuffle(q); if (!q.isEmpty()) groups.add(q);
        }
        List<String> out = new ArrayList<>(); int G = groups.size();
        if (G >= 20) for (int i = 0; i < 20; i++) {
            int a = i * G / 20, b = Math.max(a + 1, (i + 1) * G / 20); List<String> q = groups.get(a + rnd(b - a));
            if (!out.contains(q.get(0))) out.add(q.get(0));
        }
        for (int r = 0; out.size() < 20 && r < 40 && G > 0; r++) for (List<String> q : groups) if (out.size() < 20 && r < q.size() && !out.contains(q.get(r))) out.add(q.get(r));
        return shuffle(out);
    }
    public static String testKindName(String kind) { return kind.equals("learned") ? "学过的字" : GRADE_NAMES[clamp(gradeOf(kind.substring(Math.min(1, kind.length()))), 0, 6)] + "年级的字"; }
    public static class TestRes { public List<String> known = new ArrayList<>(), weak = new ArrayList<>(); }
    /** 测验结束：学过但答错的提前复习；没学过但认识的直接点亮；该复习又答对的算复习过 */
    public static TestRes applyTest(LinkedHashMap<String, Boolean> res, String kind) {
        String t = today(); TestRes out = new TestRes(); int right = 0; StringBuilder wrong = new StringBuilder();
        for (Map.Entry<String, Boolean> e : res.entrySet()) {
            String c = e.getKey(); boolean ok = e.getValue(); Obj k = cards().obj(c); boolean learned = k != null && k.i("l") > 0;
            if (ok) right++; else wrong.append(c);
            if (learned && !ok) { k.set("l", Math.max(1, k.i("l") - 1)).set("d", addDays(t, 1)); out.weak.add(c); }
            else if (learned && k.isTrue("d") && k.str("d").compareTo(t) <= 0) grade(c, true);
            else if (!learned && ok) { Obj kk = cardOf(c); kk.set("l", 3).set("d", addDays(t, 4)); if (!kk.isTrue("s")) kk.set("s", t); kk.set("p", 1); out.known.add(c); }
            else if (!learned) out.weak.add(c);
        }
        List<Object> T = S.list("tests");
        T.add(0, new Obj().set("d", t).set("k", kind).set("n", res.size()).set("ok", right).set("wrong", wrong.toString()).set("known", out.known.size()));
        while (T.size() > 40) T.remove(T.size() - 1);
        stat().add("tests", 1); return out;
    }
    /** 快速摸底：学校已经教过的课里，还没点亮、也没摸底过的字 */
    public static List<String> placeQueue() {
        Set<String> seen = new HashSet<>(); List<String> out = new ArrayList<>();
        for (Lesson L : LESSONS) if (!L.custom && L.idx < progress()) for (String c : L.chars) if (seen.add(c)) { Obj k = cards().obj(c); if (k == null || (k.i("l") == 0 && !k.isTrue("p"))) out.add(c); }
        return out;
    }
    public static String priorRangeLabel(String bid) {
        List<Book> bs = new ArrayList<>(); for (Book b : BOOKS) { if (b.id.equals(bid)) break; bs.add(b); }
        return bs.size() == 1 ? bs.get(0).name : bs.size() > 1 ? bs.get(0).name + "～" + bs.get(bs.size() - 1).name : "";
    }
    public static class Prior { public List<String> chars = new ArrayList<>(); public List<Lesson> lessons = new ArrayList<>(); }
    public static Prior priorLessonsUnlit(int idx) {
        Prior p = new Prior(); Set<String> seen = new HashSet<>();
        for (int i = 0; i < idx && i < BASE_LESSONS; i++) { Lesson L = LESSONS.get(i); boolean has = false; for (String c : L.chars) if (lv(c) == 0) { has = true; if (seen.add(c)) p.chars.add(c); } if (has) p.lessons.add(L); }
        return p;
    }
    public static int masterBefore(int idx) {
        List<String> cs = priorLessonsUnlit(idx).chars; String t = today();
        for (String c : cs) { Obj k = cardOf(c); k.set("l", MAX_LEVEL).set("d", ""); if (!k.isTrue("s")) k.set("s", t); k.set("p", 1); }
        if (!cs.isEmpty()) { checkBadges(); save(); }
        return cs.size();
    }
    public static int knownCount() { return learnedList().size(); }
    public static int planetCount() { int n = 0; for (String c : learnedList()) if (lv(c) >= MAX_LEVEL) n++; return n; }
    /** 连续天数：每 7 天可以漏一天，漏的那天之后火苗还在 */
    public static int streakNow() { if (!S.isTrue("lastDone")) return 0; int g = diffDays(S.str("lastDone"), today()); return g <= 1 || (g == 2 && Reward.graceOK(null)) ? S.i("streak") : 0; }
    public static String nextLabel(String c) {
        Obj k = cards().obj(c); if (k == null || k.i("l") == 0) return "还没点亮"; if (!k.isTrue("d")) return "已掌握";
        int d = diffDays(today(), k.str("d")); return d <= 0 ? "今天" : d == 1 ? "明天" : d + " 天后";
    }

    /* ========== 学习记录 ========== */
    public static Obj logToday() { Obj log = S.obj("log"); String t = today(); Obj L = log.obj(t); if (L == null) { L = new Obj().set("a", 0).set("ok", 0).set("n", 0).set("s", 0).set("x", 0); log.put(t, L); } return L; }
    public static void logAdd(Object... kv) { Obj L = logToday(); for (int i = 0; i < kv.length; i += 2) L.add((String) kv[i], ((Number) kv[i + 1]).doubleValue()); }
    /** 记下答错的字（家长周报用）：[次数, 错在哪, 和哪个字分不清] */
    public static void logWrong(String c, String kind, String o) {
        if (c == null || c.isEmpty()) return;
        Obj w = logToday().sub("wc"); List<Object> e = w.arr(c); if (e == null) { e = new ArrayList<>(); e.add(0d); e.add(kind); e.add(""); w.put(c, e); }
        e.set(0, Obj.num(e.get(0)) + 1); e.set(1, kind); if (o != null && !o.isEmpty() && !o.equals(c)) e.set(2, o);
    }
    public static String wrongKind(String t) {
        if (t == null) return "see";
        switch (t) { case "read": return "read"; case "tone": case "poly": return "sound"; case "fill": case "homo": return "use"; case "pz": return "part"; case "strk": case "nth": return "shape"; default: return "see"; }
    }

    /* ========== 勋章、外星朋友、军衔 ========== */
    public static boolean lit(Lesson L) { for (String c : L.chars) if (lv(c) == 0) return false; return true; }
    public static boolean bookDone(String bid) { boolean any = false; for (Book b : BOOKS) if (b.id.equals(bid)) any = true; if (!any) return false; for (Lesson L : LESSONS) if (L.book.equals(bid) && !lit(L)) return false; return true; }
    public static int lessonsLit() { int n = 0; for (Lesson L : LESSONS) if (!L.custom && lit(L)) n++; return n; }
    public static class Badge {
        public final String id, name, desc, tier, glyph; final String key; final int need;
        Badge(String id, String name, String desc, String tier, String glyph, String key, int need) { this.id = id; this.name = name; this.desc = desc; this.tier = tier; this.glyph = glyph; this.key = key; this.need = need; }
    }
    public static final List<Badge> BADGES = new ArrayList<>();
    private static void bd(String id, String name, String desc, String tier, String glyph, String key, int need) { BADGES.add(new Badge(id, name, desc, tier, glyph, key, need)); }
    static {
        bd("first", "第一次发射", "完成第一次识字任务", "bronze", "1", "sessions", 1);
        bd("s3", "连续 3 天", "连续 3 天完成任务", "bronze", "3天", "best", 3);
        bd("s7", "坚持一周", "连续 7 天完成任务", "silver", "7天", "best", 7);
        bd("s30", "月度宇航员", "连续 30 天完成任务", "gold", "30天", "best", 30);
        int[] kn = {50, 100, 300, 500, 1000, 1500, 2000, 2500}; String[] kt = {"bronze", "silver", "silver", "gold", "gold", "gold", "gold", "star"};
        for (int i = 0; i < kn.length; i++) bd("k" + kn[i], "认识 " + kn[i] + " 字", "点亮 " + kn[i] + " 颗星星", kt[i], "" + kn[i], "known", kn[i]);
        bd("p1", "第一颗星球", "有一个字长成星球（完全记住）", "star", "球", "planets", 1);
        bd("p50", "星球收藏家", "50 个字长成星球", "star", "50", "planets", 50);
        bd("p200", "星系领航员", "200 个字长成星球", "star", "200", "planets", 200);
        bd("c10", "十连击", "一次任务里连续答对 10 个", "silver", "×10", "combo", 10);
        bd("perfect", "满分任务", "一次任务全部答对（至少 10 题）", "gold", "满", "perfect", 1);
        bd("lesson", "点亮一课", "一课的字全部点亮", "bronze", "课", "lessons", 1);
        bd("place", "摸底完成", "完成一次快速摸底", "bronze", "探", "place", 1);
        bd("dict1", "听写小能手", "完成一次听写", "bronze", "写", "dicts", 1);
        bd("dict10", "小小书法家", "完成 10 次听写", "silver", "书", "dicts", 10);
        bd("test1", "测验小勇士", "完成一次小测验", "bronze", "测", "tests", 1);
        bd("test10", "闯关高手", "完成 10 次小测验", "silver", "闯", "tests", 10);
        bd("lvt1", "火箭测高", "测一次“我认识多少字”", "bronze", "高", "lvt", 1);
        bd("story1", "小读者", "自己读完一个小故事", "bronze", "读", "stories", 1);
        bd("story8", "故事大王", "读完 8 个不同的小故事", "gold", "书", "stories", 8);
        bd("early", "早起的鸟儿", "早上 8 点前完成任务", "silver", "早", "early", 1);
        String[] bk = {"1a", "1b", "2a", "2b", "3a", "3b", "4a", "4b", "5a", "5b"};
        for (String b : bk) { String g = GRADE_NAMES[b.charAt(0) - '0'], u = b.endsWith("a") ? "上" : "下"; bd("b" + b, g + "年级" + u + "册通关", g + "年级" + u + "册的字全部点亮", "gold", g + u, "book:" + b, 1); }
    }
    static int badgeVal(String key) {
        if (key.startsWith("book:")) return bookDone(key.substring(5)) ? 1 : 0;
        switch (key) {
            case "best": return Math.max(stat().i("bestStreak"), streakNow()); case "known": return knownCount(); case "planets": return planetCount();
            case "combo": return stat().i("bestCombo"); case "lessons": return lessonsLit();
            case "lvt": return S.arr("levels") == null ? 0 : S.arr("levels").size(); case "stories": return S.obj("stories") == null ? 0 : S.obj("stories").size();
            default: return stat().i(key);
        }
    }
    public static List<Badge> checkBadges() {
        List<Badge> got = new ArrayList<>(); Obj have = S.obj("badges"); Map<String, Integer> v = new HashMap<>();
        for (Badge b : BADGES) if (!have.isTrue(b.id)) { Integer x = v.get(b.key); if (x == null) { x = badgeVal(b.key); v.put(b.key, x); } if (x >= b.need) { have.set(b.id, today()); got.add(b); } }
        return got;
    }
    public static int badgeCount() { int n = 0; for (Badge b : BADGES) if (S.obj("badges").isTrue(b.id)) n++; return n; }

    public static final String[] ALIEN_NAMES = {"小绿", "泡泡", "豆豆", "喵星星", "跳跳", "咕噜", "闪闪", "团团", "星星王"};
    public static final int[] ALIEN_THR = {20, 50, 100, 160, 240, 350, 500, 700, 950};
    /** 来做客的外星朋友有几个 */
    public static int visitors(int stars) { int n = 0; while (n < ALIEN_THR.length && stars >= ALIEN_THR[n]) n++; return n; }
    /** 离下一个外星朋友走了百分之几 */
    public static int fuelPct() { int st = S.i("stars"), n = visitors(st); if (n >= ALIEN_THR.length) return 100; int prev = n > 0 ? ALIEN_THR[n - 1] : 0; return (int) Math.round((double) (st - prev) / (ALIEN_THR[n] - prev) * 100); }

    public static final int[] RANK_MIN = {0, 100, 400, 1000, 1800, 2500};
    public static final String[] RANK_NAME = {"见习宇航员", "星空探险员", "银河领航员", "星系舰长", "宇宙开拓者", "汉字总舰长"};
    public static int knownOf(Obj k) { int n = 0; Obj cs = k.obj("cards"); if (cs != null) for (Object o : cs.values()) if (o instanceof Obj && ((Obj) o).num("l") > 0) n++; return n; }
    public static int rankOf(int n) { int r = 0; for (int i = 0; i < RANK_MIN.length; i++) if (n >= RANK_MIN[i]) r = i; return r; }
    public static Set<Integer> litLessonSet() { Set<Integer> s = new java.util.TreeSet<>(); for (int i = 0; i < BASE_LESSONS; i++) { Lesson L = LESSONS.get(i); if (!L.chars.isEmpty() && lit(L)) s.add(i); } return s; }
    /** 全部点亮的单元：键是 “册|单元” */
    public static Map<String, List<Lesson>> litUnitSet() {
        LinkedHashMap<String, List<Lesson>> g = new LinkedHashMap<>(), out = new LinkedHashMap<>();
        for (int i = 0; i < BASE_LESSONS; i++) { Lesson L = LESSONS.get(i); String k = L.book + "|" + L.unit; List<Lesson> l = g.get(k); if (l == null) { l = new ArrayList<>(); g.put(k, l); } l.add(L); }
        for (Map.Entry<String, List<Lesson>> e : g.entrySet()) { boolean all = true; for (Lesson L : e.getValue()) if (!lit(L)) { all = false; break; } if (all) out.put(e.getKey(), e.getValue()); }
        return out;
    }

    /* ========== 读音和识别 ========== */
    public static boolean audioOn() { return set().isTrue("audio") && host.ttsReady(); }
    public static boolean asrOn() { return set().isTrue("asr") && host.asrSupported(); }
    /** 读一个字：天，天空的天 */
    public static String promptOf(String c) { List<String> ws = info(c).words; if (ws.isEmpty() || ws.get(0).isEmpty()) return c; String w = ws.get(0); return w.length() <= 3 ? c + "，" + w + "的" + c : c + "，" + w; }
    /** 只要前半句：天 */
    public static String saySelf(String c) { return promptOf(c).split("，")[0]; }
    /** 读字题让孩子读组词：两个字的词比单个字好认得多 */
    public static String readWord(String c) { for (String x : info(c).words) if (x.length() >= 2 && x.length() <= 4 && x.indexOf('，') < 0) return x; return ""; }
    static final String[] DIGIT = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
    /** 去掉声调，ü 写成 v */
    public static String toneless(String p) {
        if (p == null) return ""; StringBuilder b = new StringBuilder();
        for (char ch : p.toLowerCase(java.util.Locale.ROOT).toCharArray()) b.append("ǖǘǚǜü".indexOf(ch) >= 0 ? 'v' : ch);
        String n = Normalizer.normalize(b, Normalizer.Form.NFD); b.setLength(0);
        for (char ch : n.toCharArray()) if (ch >= 'a' && ch <= 'z') b.append(ch);
        return b.toString();
    }
    public static List<String> readingsOf(String c) { Zi x = info(c); List<String> r = new ArrayList<>(); String a = toneless(x.py); if (!a.isEmpty()) r.add(a); for (String l : x.alt) { String t = toneless(l.split(" ")[0]); if (!t.isEmpty()) r.add(t); } return r; }
    public static class Heard { public boolean ok; public String heard = ""; }
    /** 识别出的字里有目标字，或者读音（不管声调）和目标字一样，就算读对 */
    public static Heard asrMatch(String target, List<String> texts) {
        List<String> want = readingsOf(target); Heard h = new Heard();
        for (String raw : texts) {
            String t = raw == null ? "" : raw.replace("10", "十"); StringBuilder b = new StringBuilder(); for (char ch : t.toCharArray()) if (ch >= '0' && ch <= '9') b.append(DIGIT[ch - '0']); else b.append(ch); t = b.toString();
            List<String> hs = hanOnly(t); h.heard = t.replaceAll("[，。！？、,.!?\\s]", "");
            if (hs.contains(target)) { h.ok = true; return h; }
            for (String x : hs) if (CH.containsKey(x)) for (String r : readingsOf(x)) if (want.contains(r)) { h.ok = true; return h; }
        }
        h.heard = texts.isEmpty() || texts.get(0) == null ? "" : texts.get(0).replaceAll("[，。！？,.!?]", ""); return h;
    }
    public static String asrErrText(String e) {
        if (e.equals("perm") || e.equals("9")) return "要先允许使用麦克风：请在平板“设置 → 应用 → 米迪认字 → 权限”里打开麦克风。现在请大人判断。";
        if (e.equals("none")) return "这台设备没有语音识别服务，请大人判断。";
        if (e.equals("1") || e.equals("2") || e.equals("4")) return "语音识别要联网，请检查网络，或者请大人判断。";
        if (e.equals("8")) return "米迪正忙，等一下再按。";
        if (e.equals("audio")) return "麦克风被别的应用占用了，请关掉别的应用再试，或者请大人判断。";
        if (e.equals("nospeech")) return "米迪没听到声音，按一下麦克风，大声读出来吧。";
        return "米迪没听清，再大声读一次吧。";
    }

    /* ========== 干扰项 ========== */
    static final String[] SIMILAR = {
        "人入八大", "日目白田", "大太天夫", "土士王工", "木本禾米", "鸟乌马", "己已", "口日田中", "子了", "几九儿", "今会令", "小少水", "问间门们", "左右石在", "来米", "手毛",
        "目自白", "见贝只", "他她地也", "云去会", "爸把巴吧", "青清晴睛请情", "马妈吗", "早草", "红江工", "刀力方", "出山", "二三", "四西回", "五王", "十千干", "白百",
        "羊美", "禾和秋", "开井", "午牛年", "东车", "头买", "看着", "鸭鸡", "笑哭", "拍打", "跑跳", "冬条", "雨两", "林森木", "明朋月", "休体",
        "从众", "男田力", "尖尘小", "未末", "万方", "住往注", "睛晴", "拔拨", "哪那", "很跟根", "读续", "他地池驰", "己已巳", "洋样", "饭饮", "处外",
        "历厉", "辨辩", "狼浪", "情晴请清", "包抱跑泡饱", "方放房访", "皮被披波破", "工功攻", "冷今令", "底低", "游泳", "快块", "哥歌", "晚挽", "湖胡", "蜂峰锋",
        "慕墓幕", "园圆", "鸟岛", "坐座", "直真", "凉晾", "燕热", "季李", "戒戎", "扬杨场", "荒慌谎", "赠增曾", "诵涌通", "郊效较", "钓钩", "怜冷铃",
        "遥摇谣", "燥躁澡", "峻俊骏", "俏峭梢哨", "涣焕唤换", "哺捕铺浦", "纲钢刚岗", "侍待诗持", "拆折诉", "辩辨瓣辫", "仑伦论沦", "测侧厕", "搏博膊", "历厉励", "帐账胀张", "检捡险验",
        "缓暖援", "赔倍培陪", "睁挣筝净", "眨泛乏", "娇骄桥轿", "悔梅海侮", "拂佛沸费", "仰抑迎柳", "拆析折", "壁璧臂避", "瑕暇遐霞", "饶浇绕烧", "漂飘瓢", "梢稍捎哨", "厉历励", "骗偏篇遍",
        "催摧璀", "谦歉嫌赚", "浸侵寝", "汛迅讯", "驰弛池", "斩渐暂", "疆僵姜", "噪燥躁", "榜膀傍", "愉偷喻愈", "钓钧", "馅陷焰", "喘瑞端", "诡跪脆", "怯却劫", "瞄描锚猫",
        "梢悄消硝", "纺访仿防", "廷庭挺蜓", "框眶筐",
    };
    public static List<String> simOf(String c) { List<String> o = new ArrayList<>(); for (String g : SIMILAR) if (g.contains(c)) for (String x : chars(g)) if (!x.equals(c) && !o.contains(x)) o.add(x); return o; }
    static List<String> allCh() { return new ArrayList<>(CH.keySet()); }
    private static void addTo(List<String> out, String c, List<String> from, int lim) { for (String x : from) if (out.size() < lim && !x.equals(c) && !out.contains(x)) out.add(x); }
    public static List<String> distract(String c, int n) {
        int L = level(), maxSim = L >= 2 ? n : L == 0 ? 0 : lv(c) >= 3 ? n : 1; List<String> out = new ArrayList<>();
        addTo(out, c, shuffle(simOf(c)), maxSim); addTo(out, c, head(shuffle(learnedList()), 60), n); addTo(out, c, head(shuffle(unlockedChars()), 60), n); addTo(out, c, head(shuffle(allCh()), 80), n);
        return out;
    }
    static final Pattern PYP = Pattern.compile("^(zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw]?)(.*)$");
    /** 拼音拆成 [整个去声调, 声母, 韵母] */
    public static String[] pyParts(String p) { String b = plainPy(p == null ? "" : p); Matcher m = PYP.matcher(b); return m.matches() ? new String[]{b, m.group(1), m.group(2)} : new String[]{b, "", b}; }
    /** 进阶以上的干扰项：同音或只差声调的字、长得像的字、韵母或声母相同的字，从孩子可能学过的字里挑 */
    public static List<String> hardDistract(String c, int n, String t) {
        Zi me = info(c); String[] P = pyParts(me.py); List<String> sim = simOf(c); int g = curGrade(); List<String> pool = learnedList(); pool.addAll(unlockedChars());
        for (Zi z : CH.values()) if (z.book != null && gradeOf(z.book) <= g) pool.add(z.c);
        Set<String> seen = new HashSet<>(); List<Object[]> sc = new ArrayList<>();
        for (String x : pool) {
            if (x.equals(c) || !CH.containsKey(x) || !seen.add(x)) continue;
            String xp = info(x).py; if (xp.isEmpty() || ("py".equals(t) && xp.equals(me.py))) continue;   // 看拼音找字：读音完全一样的字不能当干扰项
            String[] Q = pyParts(xp); double s = 0;
            if (sim.contains(x)) s += 6;
            if (Q[0].equals(P[0])) s += 5; else if (Q[2].equals(P[2])) s += 2; else if (!Q[1].isEmpty() && Q[1].equals(P[1])) s += 1.5;
            if (s > 0) sc.add(new Object[]{s + rnd() * 1.5, x});
        }
        Collections.sort(sc, new Comparator<Object[]>() { public int compare(Object[] a, Object[] b) { return Double.compare((Double) b[0], (Double) a[0]); } });
        List<String> out = new ArrayList<>(); for (Object[] z : sc) if (out.size() < n) out.add((String) z[1]);
        for (String x : distract(c, n)) if (out.size() < n && !out.contains(x)) out.add(x);
        return out;
    }
    static final String[] PIC_CONFLICT = {"鸟鸭鸡", "云雨", "水海", "木禾草竹", "米禾", "蛋鸡", "奶牛", "书画笔"};
    static boolean conflict(String a, String b) { for (String g : PIC_CONFLICT) if (g.contains(a) && g.contains(b)) return true; return false; }
    public static List<String> picDistract(String c, int n) {
        String e = info(c).emoji; List<String> mine = new ArrayList<>(), rest = new ArrayList<>();
        for (String x : CH.keySet()) { String ex = info(x).emoji; if (!x.equals(c) && !ex.isEmpty() && !ex.equals(e) && !conflict(c, x)) (lv(x) > 0 ? mine : rest).add(x); }
        List<String> o = shuffle(mine); o.addAll(shuffle(rest)); return head(o, n);
    }
    public static String pickType(String c) {
        List<String> t = new ArrayList<>(); int L = level();
        if (audioOn()) { t.add("listen"); t.add("listen"); } else t.add("py");   // 没有声音时：看拼音找字
        t.add("read"); boolean em = !info(c).emoji.isEmpty();
        if (em && L <= 1) t.add("pic"); if (em && L == 0) t.add("pic");
        t.addAll(hardTypes(c)); return pick(t);
    }

    /* ========== 难度：0 轻松 · 1 标准 · 2 进阶 · 3 挑战 · 4 大师 ========== */
    public static final String[] LEVELS = {"轻松", "标准", "进阶", "挑战", "大师"};
    public static final String[] LEVEL_TIPS = {"每天最多 3 个新字，做题时一直显示拼音，干扰项不用长得像的字，多出看图题。适合刚开始认字、容易着急的孩子。",
        "一年级默认的玩法：听音找字、读组词、看图找字。",
        "干扰项都是长得像的字；加上“组词补字”“看字选拼音（分声调）”，二年级以上还有“多音字”；读字题读错不再示范。",
        "和进阶一样，但难题出得更多。",
        "在挑战的基础上，再加四种新题：同音字选词（听起来一样，写法不同）、字族辨字（清晴请情里找一个）、数一数这个字有几笔、红色的是第几笔。适合认字很快、觉得挑战也简单的孩子。只能家长手动选。"};
    public static boolean levelAuto() { if (S == null || set() == null || !set().has("level")) return true; double v = set().num("level"); return !(v >= 0 && v <= 4); }
    public static int level() { if (!levelAuto()) return set().i("level"); int g = curGrade(); return g <= 2 ? 1 : g <= 4 ? 2 : 3; }
    public static int levelOf(Obj k) { Obj sv = S; S = k; int l = level(); S = sv; return l; }
    public static List<String> hardTypes(String c) {
        int L = level(); List<String> t = new ArrayList<>(); if (L < 2) return t;
        for (int i = 0; i < (L >= 3 ? 2 : 1); i++) { if (!fillWords(c).isEmpty()) t.add("fill"); if (toneOpts(info(c).py).size() >= 3) t.add("tone"); if (polyList(c).size() > 1 && curGrade() >= 2) t.add("poly"); }
        if (L >= 4) {
            if (homoPlan(c) != null) { t.add("homo"); t.add("homo"); }
            if (DictL.writeIdx(c) >= 0) { t.add("strk"); t.add("nth"); }
            if (audioOn() && Fam.of(c) != null) { t.add("fam"); t.add("fam"); }
        }
        return t;
    }
    static List<String> homoChars(String c) {
        String b = plainPy(info(c).py); List<String> o = new ArrayList<>(); if (b.isEmpty()) return o;
        for (Zi x : CH.values()) if (!x.c.equals(c) && !x.py.isEmpty() && plainPy(x.py).equals(b) && (lv(x.c) > 0 || x.book != null)) o.add(x.c);
        return o;
    }
    private static Set<String> ALLW;
    public static Set<String> allWords() { if (ALLW == null) { ALLW = new HashSet<>(); for (Zi z : CH.values()) ALLW.addAll(z.words); } return ALLW; }
    static String sub1(String w, String c, String x) { int i = w.indexOf(c); return i < 0 ? w : w.substring(0, i) + x + w.substring(i + c.length()); }
    /** 组词补字的干扰项：填进去也成词的不要，不然有两个对的 */
    public static List<String> fillDistract(String c, String w, int n) { List<String> o = new ArrayList<>(); for (String x : hardDistract(c, n + 12, "fill")) if (!allWords().contains(sub1(w, c, x)) && o.size() < n) o.add(x); return o; }
    public static class Homo { public String word; public List<String> opts; }
    public static Homo homoPlan(final String c) {
        List<String> ws = fillWords(c); if (ws.isEmpty()) return null;
        String w = pick(ws); List<String> hs = new ArrayList<>(); for (String h : shuffle(homoChars(c))) if (!allWords().contains(sub1(w, c, h))) hs.add(h);
        final String py = CH.containsKey(c) ? CH.get(c).py : "";
        Collections.sort(hs, new Comparator<String>() { public int compare(String a, String b) { int d = (lv(b) > 0 ? 1 : 0) - (lv(a) > 0 ? 1 : 0); return d != 0 ? d : (CH.get(b).py.equals(py) ? 1 : 0) - (CH.get(a).py.equals(py) ? 1 : 0); } });
        if (hs.size() < 2) return null; Homo h = new Homo(); h.word = w; h.opts = head(hs, 3); return h;
    }
    public static List<String> numOpts(int n) { List<String> o = new ArrayList<>(); o.add("" + n); for (int d : new int[]{1, -1, 2, -2, 3}) if (o.size() < 4 && n + d > 0) o.add("" + (n + d)); return shuffle(o); }
    /** 组词补字：含这个字的两到四个字的词，这个字只出现一次 */
    public static List<String> fillWords(String c) { List<String> o = new ArrayList<>(); for (String w : info(c).words) { List<String> a = chars(w); if (a.size() >= 2 && a.size() <= 4 && Collections.frequency(a, c) == 1) o.add(w); } return o; }
    static final String TKEY = "aoeiuü"; static final String[] TMARK = {"āáǎà", "ōóǒò", "ēéěè", "īíǐì", "ūúǔù", "ǖǘǚǜ"};
    public static String plainPy(String p) { StringBuilder b = new StringBuilder(); for (char ch : p.toCharArray()) { char r = ch; for (int k = 0; k < 6; k++) if (TMARK[k].indexOf(ch) >= 0) r = TKEY.charAt(k); b.append(r); } return b.toString(); }
    /** 0-3 是一到四声，4 是没标声调 */
    public static int toneIdx(String p) { for (char ch : p.toCharArray()) for (String m : TMARK) if (m.indexOf(ch) >= 0) return m.indexOf(ch); return 4; }
    public static String withTone(String b, int t) {
        int i = b.indexOf('a'); if (i < 0) i = b.indexOf('e'); if (i < 0) i = b.indexOf("ou");
        if (i < 0) for (int j = b.length() - 1; j >= 0; j--) if ("iuüo".indexOf(b.charAt(j)) >= 0) { i = j; break; }
        return i < 0 ? b : b.substring(0, i) + TMARK[TKEY.indexOf(b.charAt(i))].charAt(t) + b.substring(i + 1);
    }
    public static List<String> toneOpts(String py) {
        List<String> o = new ArrayList<>(); if (py == null || py.isEmpty() || py.matches(".*\\s.*")) return o;
        String b = plainPy(py); List<String> all = new ArrayList<>(); for (int t = 0; t < 4; t++) all.add(withTone(b, t));
        if (!all.contains(py) && !py.equals(b)) return o;
        for (String x : all) if (!x.equals(py) && !o.contains(x)) o.add(x);
        return o;
    }
    /** 多音字：每种读音配一个词 [拼音, 词] */
    public static List<String[]> polyList(String c) {
        Zi x = info(c); List<String[]> out = new ArrayList<>(); if (!x.py.isEmpty() && !x.words.isEmpty()) out.add(new String[]{x.py, x.words.get(0)});
        for (String a : x.alt) { String[] m = a.trim().split("\\s+"); if (m.length < 2 || !chars(m[1]).contains(c)) continue; boolean dup = false; for (String[] o : out) if (o[0].equals(m[0])) dup = true; if (!dup) out.add(new String[]{m[0], m[1]}); }
        return out;
    }
    /** 形近字：只挑读音不同、在字表里的，学过的优先 */
    public static String similarOf(String c) {
        List<String> o = new ArrayList<>(), known = new ArrayList<>(); for (String x : simOf(c)) if (CH.containsKey(x) && !toneless(info(x).py).equals(toneless(info(c).py))) { o.add(x); if (lv(x) > 0) known.add(x); }
        if (o.isEmpty()) return ""; List<String> pool = known.isEmpty() ? o : known; return pool.get((S.i("stars") + c.charAt(0)) % pool.size());
    }
    /** 学过、听写写对过的字 */
    public static boolean canWrite(String c) { Obj w = S.obj("wr"), k = w == null ? null : w.obj(c); return k != null && k.num("r") > 0 && k.num("l") >= 1; }
}
