import cn.midi.renzi.core.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** 核对逻辑：native/test/golden/ 里存着随机存档和每一步的标准答案（最早一批由 2.6.2 算出来），用同样的存档、日期、随机种子重跑，逐项比。
 *  用法：java Duizhao <答案文件> <native/assets/n 目录> [新答案文件]
 *  写了第三个参数就是“更新答案”：故意改了规则以后，把这一次算出来的存成新答案（平时用 tools/duizhao/run.sh）。 */
public class Duizhao {
    /** 没有要做的就回首页（画面那边的事），首页会先看要不要休息，那会动到存档 */
    static Object orHome(Sess s) { if (s != null) return started(s); Rest.reset(); Rest.view = (Rest.View) java.lang.reflect.Proxy.newProxyInstance(Duizhao.class.getClassLoader(), new Class<?>[]{Rest.View.class}, (o, m, a) -> m.getReturnType() == String.class ? "no" : null); if (!Rest.gate(() -> { }) && Core.S.isTrue("onboarded")) Core.plan(); /* 首页要排今天的任务，会顺便往后跳课；还没设置过的孩子是去欢迎页，不排 */ Rest.reset(); return null; }
    static String raw; static boolean tts, asr; static String saved; static Map<String, int[]> tally = new TreeMap<>(); static int bad;
    static Object x(Object... a) { List<Object> l = new ArrayList<>(); for (Object o : a) l.add(o); return l; }
    static Object norm(Object o) {
        if (o == null || Boolean.FALSE.equals(o) && false) return null;
        if (o instanceof Number) return ((Number) o).doubleValue();
        if (o instanceof Object[]) return norm(Arrays.asList((Object[]) o));
        if (o instanceof Map) { TreeMap<String, Object> m = new TreeMap<>(); for (Map.Entry<?, ?> e : ((Map<?, ?>) o).entrySet()) { Object v = norm(e.getValue()); if (v != null) m.put(String.valueOf(e.getKey()), v); } return m; }
        if (o instanceof Collection) { List<Object> l = new ArrayList<>(); for (Object v : (Collection<?>) o) l.add(norm(v)); return l; }
        return o;
    }
    static String diff(String at, Object a, Object b) {
        if (a instanceof Map && b instanceof Map) { Set<Object> ks = new TreeSet<Object>(((Map<?, ?>) a).keySet()); ks.addAll(((Map<?, ?>) b).keySet()); for (Object k : ks) { String d = diff(at + "." + k, ((Map<?, ?>) a).get(k), ((Map<?, ?>) b).get(k)); if (d != null) return d; } return null; }
        if (a instanceof List && b instanceof List) { List<?> p = (List<?>) a, q = (List<?>) b; for (int i = 0; i < Math.max(p.size(), q.size()); i++) { String d = diff(at + "[" + i + "]", i < p.size() ? p.get(i) : "（没有）", i < q.size() ? q.get(i) : "（没有）"); if (d != null) return d; } return null; }
        if (a instanceof Double && b instanceof Double && Math.abs((Double) a - (Double) b) < 1e-9) return null;
        return Objects.equals(a, b) ? null : at + "：答案 " + a + "，现在 " + b;
    }
    static Object plan() { Core.Plan p = Core.plan(); Obj o = new Obj(); o.put("due", p.due); o.put("nw", p.nw); o.put("cap", p.cap); o.put("slip", p.slip); o.put("weak", p.weak); o.put("review", p.review); o.put("game", p.game); o.put("xtra", p.xtra); o.put("pzx", p.pzx); o.put("later", p.later); o.put("part", p.part); return x(o, Core.progress(), Core.dayMinutes(p, DictL.dailyDictWant())); }
    static void nz(Obj o, String k, Object v) { if (v != null && !"".equals(v) && !Boolean.FALSE.equals(v)) o.put(k, v); }
    static Object step(Step s) {
        Obj o = new Obj(); nz(o, "k", s.k); nz(o, "t", s.t); nz(o, "c", s.c); nz(o, "g", s.g); nz(o, "fin", s.fin); nz(o, "slip", s.slip); nz(o, "weak", s.weak); nz(o, "hard", s.hard); nz(o, "r", s.r); nz(o, "six", s.six); nz(o, "v", s.v); if (s.lvb >= 0) o.put("lvb", s.lvb);
        nz(o, "opts", s.opts); nz(o, "ans", s.ans); nz(o, "word", s.word); nz(o, "wrongC", s.wrongC); nz(o, "fph", s.fph); if (s.k0 > 0) o.put("k0", s.k0); nz(o, "line", s.line); if (s.recent > 0) o.put("recent", s.recent); nz(o, "nw", s.nw);
        if (s.w != null) { Obj w = new Obj(); w.put("t", s.w.t); w.put("pairs", s.w.pairs); w.put("tiles", s.w.tiles); w.put("items", s.w.items); w.put("right", s.w.right); w.put("cards", s.w.cards); w.put("pool", s.w.pool); o.put("w", w); }
        if (s.pz != null) { Obj w = new Obj(); w.put("sem", s.pz.sem); w.put("ph", s.pz.ph); w.put("so", s.pz.so); w.put("po", s.pz.po); w.put("a", s.pz.a); w.put("b", s.pz.b); o.put("pz", w); }
        return o;
    }
    static Object find(Step.Find f) { Obj o = new Obj(); o.put("groups", f.groups); o.put("left", f.left); return o; }
    static Object started(Sess s) { if (s == null) return null; Obj o = new Obj(); List<Object> l = new ArrayList<>(); for (Step t : s.steps) l.add(step(t)); o.put("five", s.five); o.put("steps", l); o.put("W", Core.WD); return o; }
    static Object run(String op, List<Object> a) {
        Sess s = Sess.cur; Step st = s == null ? null : s.step(); String a0 = a.isEmpty() || a.get(0) == null ? "" : a.get(0) instanceof String ? (String) a.get(0) : ""; boolean b0 = !a.isEmpty() && Boolean.TRUE.equals(a.get(0));
        switch (op) {
            case "load": Core.load(); return Core.WD;
            case "plan": return plan();
            case "info": {
                List<String> ce = new ArrayList<>(); for (Reward.Cert c : Reward.certReasons()) ce.add(c.text);
                return x(Core.level(), Core.curGrade(), Core.dueList(), Core.slipList(), U.head(Core.weakList(new HashSet<String>()), 30), U.head(Core.newQueue(), 40), Core.isReviewDay(), Core.reviewDayName(), Core.streakNow(), Core.knownCount(), Core.planetCount(), Core.lessonsLit(), Reward.starsLeft(), Reward.avgStars(), Reward.wishSay(), Core.syncDue(), Words.todayGame(), Core.secPerQ(), DictL.dailyDictWant(), DictL.mustWrite("人"), Reward.practiceLeft(), Core.extraLeft(), Sess.levelDue(), Rest.nightDue(), Rest.restDue(), ce, U.head(Core.placeQueue(), 30), Core.litLessonSet(), Core.priorLessonsUnlit(Core.progress()).chars.size());
            }
            case "week": { Week w = Week.info(); Obj o = new Obj(); o.put("ws", w.ws); o.put("missed", w.missed); o.put("acc", w.acc < 0 ? null : w.acc); o.put("pacc", w.pacc < 0 ? null : w.pacc); o.put("accTip", w.accTip); o.put("mins", w.mins); o.put("wl", w.wl); o.put("plan", w.plan); o.put("st", w.cur.studied); o.put("nw", w.cur.nw); o.put("dn", w.cur.dn); o.put("dok", w.cur.dok); return o; }
            case "char": { String c = a0; Fam f = Fam.of(c); Core.Homo h = Core.homoPlan(c); return x(Core.distract(c, 3), Core.hardDistract(c, 3, "py"), Core.picDistract(c, 3), Core.hardTypes(c), Core.pickType(c), Core.similarOf(c), f == null ? null : x(f.ph, f.all), h == null ? null : x(h.word, h.opts), find(Sess.findPuzzle(c)), DictL.mustWrite(c), Core.canWrite(c), Core.info(c).py, Core.info(c).words, Core.nextLabel(c)); }
            case "start": {
                Sess.cur = null; String k = a1(a);
                switch (a0) { case "daily": return orHome(Sess.daily()); case "extra": { Core.Extra e = Core.extraPlan(); return e == null ? orHome(null) : started(Sess.extra(e)); } case "test": return started(Sess.test(k)); case "rescue": return started(Sess.rescue()); case "free": return started(Sess.free()); case "place": return orHome(Sess.place()); case "level": return started(Sess.level0()); default: return started(Sess.dict(k)); }
            }
            case "find": st.phase = "find"; st.fd = Sess.findPuzzle(st.c); return find(st.fd);
            case "bonus": s.bonus(); return Core.WD;
            case "judge": s.judge(st, b0); return Core.WD;
            case "played": s.played(a0); return Core.WD;
            case "pin": { DictL.pinOptions(st); Obj o = new Obj(); o.put("ini", st.pinIni); o.put("fin", st.pinFin); return o; }
            case "dmark": DictL.mark(st, b0); return Core.WD;
            case "drec": DictL.record(st, ((List<?>) a.get(0)).toArray(new String[0])); return Core.WD;
            case "show": s.prep(st); return step(st);
            case "result": { if (a.get(1) != null) st.wo = (String) a.get(1); s.result(st, b0); Obj o = new Obj(); o.put("W", Core.WD); o.put("n", s.steps.size()); o.put("combo", s.combo); o.put("msg", s.comboMsg); o.put("stars", s.stars); o.put("tired", s.tired); return o; }
            case "next": s.advance(); return s.steps.size();
            case "finish": {
                Obj o = new Obj(); if (s.mode.equals("level")) { s.finishLevel(); o.put("W", Core.WD); o.put("say", s.say); return o; }
                Sess.End e = s.finish(); o.put("W", Core.WD); o.put("say", s.say); o.put("title", e.title); o.put("stars", s.stars); o.put("lit", e.lit); o.put("par", e.parentChar == null ? "" : e.parentChar); o.put("prize", s.prize == null ? "" : s.prize[0]); return o;
            }
            case "redeem": Reward.redeem(); return Core.WD;
            case "addkid": Core.addKid(); return Core.WD;
            case "switch": Core.switchKid(0); return Core.WD;
            case "remove": Core.removeKid(0); return Core.WD;
            case "master": Core.masterBefore((int) Obj.num(a.get(0))); return Core.WD;
            case "saved": Core.save(); return Json.parse(saved);
            default: throw new IllegalArgumentException(op);
        }
    }
    static String a1(List<Object> a) { return a.size() > 1 && a.get(1) != null ? (String) a.get(1) : ""; }
    public static void main(String[] v) throws Exception {
        final File dir = new File(v[1]); Lib.Opener op = new Lib.Opener() { public InputStream open(String n) throws IOException { return new FileInputStream(new File(dir, n)); } };
        Lib.load(op); Lib.loadStrokes(op);
        Core.host = new Core.Host() { public String loadRaw() { return raw; } public void saveRaw(String j) { saved = j; } public boolean ttsReady() { return tts; } public boolean asrSupported() { return asr; } public void toast(String t) { } };
        int line = 0, ops = 0; if (v.length > 2) neu = Files.newBufferedWriter(Paths.get(v[2])); if (v[0].endsWith("-b.jsonl")) { pure(v[0]); return; }
        BufferedReader in = Files.newBufferedReader(Paths.get(v[0])); for (String l; (l = in.readLine()) != null; ) {
            line++; Obj r = (Obj) Json.parse(l); raw = r.str("raw"); tts = r.isTrue("tts"); asr = r.isTrue("asr"); Sess.cur = null; boolean fail = false;
            for (Object oo : r.arr("ops")) {
                Obj o = (Obj) oo; String n = o.str("op"); ops++; U.seed = new int[]{(int) o.num("seed")};
                U.fixed = (long) prev(r, o); Object got; String d;
                try { got = run(n, o.arr("a")); if (neu != null) o.put("out", Json.parse(Json.write(norm(got)))); d = diff("", norm(o.get("out")), norm(got)); } catch (Exception e) { d = "出错 " + e; if (bad < 5) e.printStackTrace(); }
                int[] t = tally.get(n); if (t == null) tally.put(n, t = new int[2]); t[0]++;
                if (d != null) { t[1]++; bad++; fail = true; if (bad <= 25) System.out.println("第 " + line + " 份存档 " + n + Json.write(o.get("a")) + " " + d); }
                if (fail && neu == null) break;   // 后面的都会跟着不一样，看下一份
            }
            save(r);
        }
        System.out.println("一共 " + line + " 份存档，" + ops + " 步，不一样的 " + bad + " 份"); for (Map.Entry<String, int[]> e : tally.entrySet()) System.out.println("  " + e.getKey() + "：" + e.getValue()[0] + " 步" + (e.getValue()[1] > 0 ? "，不一样 " + e.getValue()[1] : ""));
        end();
    }
    static Writer neu;
    static void save(Obj r) throws IOException { if (neu != null) neu.write(Json.write(r) + "\n"); }
    static void end() throws IOException { if (neu != null) { neu.close(); System.out.println("已经存成新答案"); } System.exit(bad > 0 && neu == null ? 1 : 0); }
    static double prev(Obj r, Obj o) { return o.num("t"); }
    static List<float[]> pts(List<Object> a) { List<float[]> o = new ArrayList<>(); for (Object p : a) o.add(new float[]{(float) Obj.num(((List<?>) p).get(0)), (float) Obj.num(((List<?>) p).get(1))}); return o; }
    @SuppressWarnings("unchecked") static List<String> strs(List<?> a) { return (List<String>) a; }
    /** 单项的答案：判笔画、占格、读音、读句子、日期 */
    static void pure(String f) throws IOException {
        raw = ""; Core.load(); int n = 0;
        BufferedReader in = Files.newBufferedReader(Paths.get(f)); for (String l; (l = in.readLine()) != null; ) {
            Obj o = (Obj) Json.parse(l); String k = o.str("f"), c = o.str("c"), d = null; n++; int[] t = tally.get(k); if (t == null) tally.put(k, t = new int[2]); t[0]++;
            if (k.equals("ink")) { Ink.R r = Ink.stroke(pts(o.arr("pts")), Lib.glyph(c).medians, o.i("num"), o.num("leni"), o.isTrue("outline")); d = diff(c + o.i("num"), x(o.isTrue("ok"), o.isTrue("back")), x(r.ok, r.back)); o.put("ok", r.ok); o.put("back", r.back); }
            else if (k.equals("pos")) { DictL.Pos p = DictL.posHint(c, pts(o.arr("pts"))); d = diff(c, x(o.str("k"), o.str("txt")), x(p == null ? "" : p.k, p == null ? "" : p.txt)); o.put("k", p == null ? "" : p.k); o.put("txt", p == null ? "" : p.txt); }
            else if (k.equals("asr")) { Core.Heard h = Core.asrMatch(c, strs(o.arr("texts"))); List<String> py = new ArrayList<>(); for (String w : Core.info(c).words) py.add(Core.wordPy(c, w)); String[] ks = {"ok", "heard", "rd", "sim", "fill", "tone", "poly", "py", "say", "wi"}; List<?> now = (List<?>) norm(x(h.ok, h.heard, Core.readingsOf(c), Core.simOf(c), Core.fillWords(c), Core.toneOpts(Core.info(c).py), Core.polyList(c), py, Core.promptOf(c), DictL.writeIdx(c))); d = diff(c, norm(x(o.isTrue("ok"), o.str("heard"), o.get("rd"), o.get("sim"), o.get("fill"), o.get("tone"), o.get("poly"), o.get("py"), o.get("say"), o.has("wi") ? o.num("wi") : -1)), now); for (int i = 0; i < ks.length; i++) o.put(ks[i], now.get(i)); }
            else if (k.equals("line")) { Sent.Match m = Sent.match(o.str("line"), strs(o.arr("texts"))); List<Integer> g = new ArrayList<>(); for (int i = 0; i < m.gold.length; i++) if (m.gold[i]) g.add(i); d = diff(o.str("line"), norm(x(o.num("r"), o.get("gold"), o.str("heard"))), norm(x(m.ratio, g, m.heard))); o.put("r", m.ratio); o.put("gold", g); o.put("heard", m.heard); }
            else { String a = o.str("d"), e = U.addDays(a, o.i("n")); d = diff(a, x(o.str("e"), o.num("diff"), o.str("ws"), o.str("md")), x(e, (double) U.diffDays(a, e), Week.startOf(a), U.md(a))); o.put("e", e); o.put("diff", U.diffDays(a, e)); o.put("ws", Week.startOf(a)); o.put("md", U.md(a)); }
            if (d != null) { t[1]++; if (++bad <= 25) System.out.println(k + " " + d); } save(o);
        }
        System.out.println("一共 " + n + " 条，不一样的 " + bad + " 条"); for (Map.Entry<String, int[]> e : tally.entrySet()) System.out.println("  " + e.getKey() + "：" + e.getValue()[0] + " 条" + (e.getValue()[1] > 0 ? "，不一样 " + e.getValue()[1] : "")); end();
    }
}
