package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 家长区“本周”和周报图片用的数字和文字。对应 src/parent.js 的 weekInfo。 */
public final class Week {
    public static class Day { public String d; public boolean on, fut, today, pre; }
    /** 答错的字：几次、错在哪、和哪个字分不清 */
    public static class Wrong { public int n; public String kind, other = ""; }
    public static class Data { public List<Day> days = new ArrayList<>(); public int studied, a, ok, s, nw, dn, dok; public LinkedHashMap<String, Wrong> wc = new LinkedHashMap<>(); }
    public String t, ws, we, accTip; public Data cur, prev; public List<String> missed = new ArrayList<>(), wl = new ArrayList<>(), plan = new ArrayList<>(); public int acc = -1, pacc = -1, mins; public Lib.Lesson L;

    public static String startOf(String d) { return addDays(d, -dow(d)); }
    static Data data(String ws) {
        Data r = new Data(); String t = today(), we = addDays(ws, 6); Obj log = S.obj("log");
        for (int i = 0; i < 7; i++) {
            Day x = new Day(); x.d = addDays(ws, i); x.fut = x.d.compareTo(t) > 0; x.today = x.d.equals(t); Obj L = log.obj(x.d); r.days.add(x); if (L == null) continue;
            if (x.on = L.isTrue("x")) r.studied++;
            r.a += L.i("a"); r.ok += L.i("ok"); r.s += L.i("s"); r.nw += L.i("n"); Obj wc = L.obj("wc"); if (wc == null) continue;
            for (String c : wc.keySet()) { List<Object> e = wc.arr(c); if (e == null || e.size() < 2) continue; Wrong m = r.wc.get(c); if (m == null) { m = new Wrong(); r.wc.put(c, m); } m.n += Obj.num(e.get(0)); m.kind = String.valueOf(e.get(1)); if (e.size() > 2 && Obj.truthy(e.get(2))) m.other = String.valueOf(e.get(2)); }
        }
        if (S.arr("dicts") != null) for (Object o : S.arr("dicts")) { Obj x = (Obj) o; if (x.str("d").compareTo(ws) >= 0 && x.str("d").compareTo(we) <= 0) { r.dn += x.i("n"); r.dok += x.i("ok"); } }
        return r;
    }
    public static String why(Wrong e) {
        switch (e.kind == null ? "" : e.kind) { case "see": return e.other.isEmpty() ? "认错了" : "和“" + e.other + "”分不清"; case "read": return "读错了"; case "sound": return "读音选错了"; case "use": return "组词时用错了字"; case "write": return "听写写错了"; case "shape": return "笔画数错了"; case "part": return "偏旁拼错了"; default: return ""; }
    }
    public static Week info() {
        final Week w = new Week(); w.t = today(); w.ws = startOf(w.t); w.we = addDays(w.ws, 6); final Data cur = w.cur = data(w.ws); w.prev = data(addDays(w.ws, -7)); w.L = curLesson();
        String first = w.t; for (String d : S.obj("log").keySet()) if (d.compareTo(first) < 0) first = d;   // 第一次用之前的日子不算“没学”
        int tr = 0;
        for (int i = 0; i < 7; i++) { Day x = cur.days.get(i); x.pre = x.d.compareTo(first) < 0; if (!x.on && !x.fut && !x.today && !x.pre) w.missed.add("周" + "一二三四五六日".charAt(i)); Obj l = S.obj("log").obj(x.d); if (l != null) tr += l.i("tr"); }
        if (cur.a > 0) w.acc = (int) Math.round((double) cur.ok / cur.a * 100); if (w.prev.a > 0) w.pacc = (int) Math.round((double) w.prev.ok / w.prev.a * 100);
        if (cur.studied > 0) w.mins = (int) Math.round((double) cur.s / cur.studied / 60);
        List<String> wl = new ArrayList<>(cur.wc.keySet()); Collections.sort(wl, new Comparator<String>() { public int compare(String a, String b) { return cur.wc.get(b).n - cur.wc.get(a).n; } }); w.wl = wl = head(wl, 6);
        List<String> see = new ArrayList<>(); StringBuilder wr = new StringBuilder(); for (String c : wl) { Wrong e = cur.wc.get(c); if ("see".equals(e.kind) && !e.other.isEmpty()) see.add("“" + c + "”和“" + e.other + "”"); if ("write".equals(e.kind)) wr.append("“" + c + "”"); }
        // 下周米迪会怎么安排：只写真的会做的事
        if (!wl.isEmpty()) w.plan.add("答错的字第二天会再出现。");
        if (!see.isEmpty()) w.plan.add(join(see, "、") + "这几对容易混，打陨石时会把它们放在一起考。");
        if (wr.length() > 0) w.plan.add("写错的" + wr + "，第二天在写一写里再写，打陨石里也会辨一辨。");
        if (!reviewDayName().isEmpty()) w.plan.add(reviewDayName() + "是复习日，不学新字，把不牢的字擦亮。");
        if (cur.studied > 0 && cur.studied < 4 && !cur.days.get(6).fut) w.plan.add("这周只学了 " + cur.studied + " 天。每天学 10 分钟，比隔几天学一次记得牢。");
        if (tr > 0) w.plan.add("这周有 " + tr + " 次米迪看孩子连着答错，请孩子先休息了。如果常这样，可以在设置里少学几个新字。");
        if (w.plan.isEmpty()) w.plan.add("照常就好。");
        w.accTip = w.acc < 0 ? "这周还没答题" : w.acc >= 80 ? "80% 以上，节奏合适" : w.acc >= 65 ? "有点吃力，答错的字会更快再出现" : "比较吃力，可以在设置里少学几个新字"; return w;
    }
    public static String trend(int a, int b, String unit) { int d = a - b; return d > 0 ? "比上周多 " + d + unit : d < 0 ? "比上周少 " + -d + unit : "和上周一样"; }
}
