package cn.midi.renzi.core;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** 小工具：日期、随机、拆字。随机数和时间可以在测试里换掉，好和存好的答案核对。 */
public final class U {
    private U() { }

    /* ---------- 时间 ---------- */
    /** 测试用：把“现在”往前后拨几毫秒 */
    public static long timeShift = 0;
    /** 测试用：把“现在”定死在这一刻（0 = 不定） */
    public static long fixed = 0;
    public static long now() { return (fixed > 0 ? fixed : System.currentTimeMillis()) + timeShift; }
    public static Calendar cal() { Calendar c = Calendar.getInstance(); c.setTimeInMillis(now()); return c; }
    public static String pad(int n) { return (n < 10 ? "0" : "") + n; }
    public static String today() { Calendar c = cal(); return c.get(Calendar.YEAR) + "-" + pad(c.get(Calendar.MONTH) + 1) + "-" + pad(c.get(Calendar.DAY_OF_MONTH)); }
    /** 从午夜算起的分钟 */
    public static int minuteOfDay() { Calendar c = cal(); return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE); }
    public static int hour() { return cal().get(Calendar.HOUR_OF_DAY); }
    /** 0 = 周日 … 6 = 周六，和 JS 一样 */
    public static int weekday() { return cal().get(Calendar.DAY_OF_WEEK) - 1; }
    /** 1970-01-01 起第几天（按公历日期算，不受时区和夏令时影响） */
    public static int dayNo(String d) {
        String[] a = d.split("-"); int y = Integer.parseInt(a[0]), m = Integer.parseInt(a[1]), dd = Integer.parseInt(a[2]);
        y -= m <= 2 ? 1 : 0; int era = Math.floorDiv(y, 400), yoe = y - era * 400;
        int doy = (153 * (m + (m > 2 ? -3 : 9)) + 2) / 5 + dd - 1, doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
        return era * 146097 + doe - 719468;
    }
    public static String ofDay(int z) {
        z += 719468; int era = Math.floorDiv(z, 146097), doe = z - era * 146097;
        int yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365, doy = doe - (365 * yoe + yoe / 4 - yoe / 100), mp = (5 * doy + 2) / 153;
        int d = doy - (153 * mp + 2) / 5 + 1, m = mp + (mp < 10 ? 3 : -9), y = yoe + era * 400 + (m <= 2 ? 1 : 0);
        return y + "-" + pad(m) + "-" + pad(d);
    }
    public static String addDays(String s, int n) { return ofDay(dayNo(s) + n); }
    public static int diffDays(String a, String b) { return dayNo(b) - dayNo(a); }
    /** 本地日期是第几天（小游戏按天轮换用） */
    public static int localDay() { return dayNo(today()); }
    /** 0 = 周一 … 6 = 周日 */
    public static int dow(String d) { return Math.floorMod(dayNo(d) + 3, 7); }
    public static String md(String d) { return Integer.parseInt(d.substring(5, 7)) + "月" + Integer.parseInt(d.substring(8)) + "日"; }

    /* ---------- 随机 ---------- */
    /** 不为 null 时用固定种子（测试用，算法是 mulberry32，和对照脚本里的 JS 一样） */
    public static int[] seed = null;
    public static double rnd() {
        if (seed == null) return Math.random();
        int a = seed[0] += 0x6D2B79F5;
        int t = (a ^ (a >>> 15)) * (1 | a);
        t = (t + ((t ^ (t >>> 7)) * (61 | t))) ^ t;
        return ((t ^ (t >>> 14)) & 0xFFFFFFFFL) / 4294967296.0;
    }
    public static int rnd(int n) { return (int) Math.floor(rnd() * n); }
    public static <T> List<T> shuffle(Collection<T> src) {
        List<T> a = new ArrayList<>(src);
        for (int i = a.size() - 1; i > 0; i--) Collections.swap(a, i, rnd(i + 1));
        return a;
    }
    public static <T> T pick(List<T> a) { return a.get(rnd(a.size())); }
    public static String pick(String[] a) { return a[rnd(a.length)]; }
    public static double clamp(double v, double a, double b) { return Math.max(a, Math.min(b, v)); }
    public static int clamp(int v, int a, int b) { return Math.max(a, Math.min(b, v)); }

    /* ---------- 字 ---------- */
    /** 拆成一个个字（和 JS 的 Array.from 一样，按码点） */
    public static List<String> chars(String s) {
        List<String> o = new ArrayList<>();
        if (s != null) for (int i = 0; i < s.length(); ) { int n = Character.charCount(s.codePointAt(i)); o.add(s.substring(i, i + n)); i += n; }
        return o;
    }
    public static boolean isHan(String ch) { return ch.length() == 1 && ch.charAt(0) >= 0x3400 && ch.charAt(0) <= 0x9FFF; }
    public static List<String> hanOnly(String t) { List<String> o = new ArrayList<>(); for (String c : chars(t)) if (isHan(c) && !o.contains(c)) o.add(c); return o; }
    public static String join(Collection<?> a, String sep) { StringBuilder b = new StringBuilder(); boolean f = true; for (Object x : a) { if (!f) b.append(sep); f = false; b.append(x); } return b.toString(); }
    public static <T> List<T> head(List<T> a, int n) { return new ArrayList<>(a.subList(0, Math.max(0, Math.min(n, a.size())))); }
    public static List<String> listOf(String... x) { List<String> o = new ArrayList<>(); Collections.addAll(o, x); return o; }
}
