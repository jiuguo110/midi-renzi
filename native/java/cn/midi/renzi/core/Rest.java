package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.U.*;

/** 使用时长、休息提醒、晚上几点以后不能用。对应 src/rest.js。画面由 View 去画。 */
public final class Rest {
    private Rest() { }
    public static final String WARN = "再玩一分钟，就要休息啦";
    public interface View { void speak(String t); void toast(String t, int ms); /** mode: rest / night */ void show(String mode); void hide(); void home(); void later(Runnable r, int ms); /** kid 孩子的画面 · busy 做题或读故事 · no 家长区、欢迎页、切到后台 */ String place(); }
    public static View view; public static boolean on; static Runnable cont; static long last; static boolean warned, warnSay; public static String mode = "rest";
    public static void reset() { on = false; cont = null; last = 0; warned = warnSay = false; mode = "rest"; }

    static int opt(String k, int d) { return S != null && set().has(k) ? set().i(k) : d; }
    public static int nightAt() { return opt("nightAt", 0); }
    public static int useMax() { return opt("useMax", 20); }
    public static int restMin() { return opt("restMin", 10); }
    /** 现在是哪一晚：午夜到早上 6 点算前一天晚上 */
    static String nightKey() { return minuteOfDay() < 360 ? addDays(today(), -1) : today(); }
    public static boolean nightDue() { if (S == null || !S.isTrue("onboarded")) return false; int m = nightAt(), t = minuteOfDay(); return m != 0 && (t >= m || t < 360) && !S.str("nightOK").equals(nightKey()); }
    public static boolean restDue() { if (S == null || !S.isTrue("onboarded")) return false; if (S.isTrue("restUntil") && now() < S.num("restUntil")) return true; return useMax() > 0 && S.num("useAcc") >= useMax() * 60; }
    /** 该休息了就先盖上休息画面，休息完再 c。返回 true 表示已经拦下 */
    public static boolean gate(final Runnable c) {
        if (on) { if (c != null) cont = c; return true; }
        if (nightDue()) { show(c, "night"); return true; }
        if (restDue()) { show(c, "rest"); return true; }
        if (warnSay) { warnSay = false; view.speak(WARN); view.later(new Runnable() { public void run() { if (!on) c.run(); } }, 2600); return true; }
        return false;
    }
    /** 每 5 秒来一次 */
    public static void tick() {
        long t = now(); double gap = last > 0 ? (t - last) / 1000.0 : 0; last = t; if (S == null) return;
        if (on) { if (mode.equals("night") && !nightDue()) end(); return; }
        if (S.isTrue("useAt") && t - S.num("useAt") >= restMin() * 60000.0) { S.set("useAcc", 0); warned = false; }   // 离开得够久，算休息过了
        if (S.isTrue("restUntil") && t >= S.num("restUntil")) S.set("restUntil", 0);
        String p = view.place(); if (p.equals("no") || gap <= 0 || gap > 20) return;
        S.add("useAcc", gap).set("useAt", t); double mx = useMax() * 60, a = S.num("useAcc"); boolean busy = p.equals("busy");
        if (mx > 0 && !warned && a >= mx - 60 && a < mx) { warned = true; view.toast(WARN, 5000); if (busy) warnSay = true; else view.speak(WARN); }
        // 不在做题、不在读故事：到点直接休息，休息完回首页
        Runnable h = new Runnable() { public void run() { view.home(); } };
        if (!busy && nightDue()) show(h, "night"); else if (!busy && restDue()) show(h, "rest");
    }
    public static int left() { return (int) Math.max(0, Math.ceil((S.num("restUntil") - now()) / 1000)); }
    public static String mmss(int t) { return t / 60 + ":" + pad(t % 60); }
    static void show(Runnable c, String m) {
        if (on) return; on = true; cont = c; warned = warnSay = false; mode = m;
        if (m.equals("rest")) { if (!S.isTrue("restUntil") || now() >= S.num("restUntil")) S.set("restUntil", now() + restMin() * 60000L); S.set("useAcc", 0); save(); }
        view.show(m);
        view.speak(m.equals("night") ? "现在是睡觉时间啦，米迪也要睡觉了。明天再来玩吧！" : "玩了好一会儿啦！眼睛累了，我们休息 " + Math.max(1, Math.round(left() / 60.0)) + " 分钟。站起来动一动，看看窗外远处。");
    }
    public static void end() {
        if (!on) return; on = false;
        if (mode.equals("night")) { mode = "rest"; if (nightDue()) S.set("nightOK", nightKey()); save(); }   // 大人允许了：今晚不再拦
        else { S.set("restUntil", 0).set("useAcc", 0).set("useAt", now()); save(); }
        view.hide(); Runnable c = cont; cont = null; if (c != null) c.run(); else view.home();
    }
}
