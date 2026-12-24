package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.List;

/** 星星、心愿单、连续天数、奖状理由。对应 src/reward.js。S.stars 是累计星星，孩子看到的是 starsLeft()。 */
public final class Reward {
    private Reward() { }
    public static final String[] WISH_IC = {"gift", "tv", "park", "book", "toy", "ice", "game", "heart"};
    public static final String[] WISH_IC_NAME = {"礼物", "动画", "出去玩", "书", "玩具", "好吃的", "游戏", "陪伴"};
    /** 常用心愿：名字、图、攒几天 */
    public static final Object[][] PRESET = {{"多讲一个睡前故事", "heart", 1}, {"看 20 分钟动画", "tv", 2}, {"和爸爸妈妈玩一局游戏", "game", 2}, {"吃一个冰淇淋", "ice", 4}, {"周末去公园玩", "park", 7}, {"买一本新绘本", "book", 10}, {"买一个小玩具", "toy", 20}};

    public static int starsLeft(Obj k) { return (int) Math.max(0, k.num("stars") - k.num("spent")); }
    public static int starsLeft() { return starsLeft(S); }
    /** 平均每天得多少颗星：学了不到 3 天时按 25 颗估 */
    public static int avgStars() { int days = 0; Obj log = S.obj("log"); for (String d : log.keySet()) { Obj L = log.obj(d); if (L != null && L.isTrue("x")) days++; } return days >= 3 ? Math.max(5, (int) Math.round(S.num("stars") / days)) : 25; }
    public static int round10(double n) { return Math.max(10, (int) Math.round(n / 10) * 10); }
    public static List<Object> wishes() { return S.list("wishes"); }
    public static Obj wishById(String id) { for (Object w : wishes()) if (((Obj) w).str("id").equals(id)) return (Obj) w; return null; }
    public static Obj goal() { return S.isTrue("goal") ? wishById(S.str("goal")) : null; }
    public static List<Object> redeems() { return S.list("redeems"); }
    public static List<Obj> pending() { List<Obj> o = new ArrayList<>(); for (Object r : redeems()) if (!((Obj) r).isTrue("done")) o.add((Obj) r); return o; }
    public static String daysTxt(double cost) { double d = cost / avgStars(); return d < 1 ? "不到 1 天" : "约 " + Json.num(d < 10 ? Math.round(d * 2) / 2.0 : Math.round(d)) + " 天"; }
    public static String wishSay() {
        Obj w = goal(); int left = starsLeft();
        if (wishes().isEmpty()) return "爸爸妈妈还没有写心愿哦。"; if (w == null) return "选一个心愿，攒星星去换！";
        return left >= w.i("cost") ? "星星够啦！请爸爸妈妈来，换" + w.str("name") + "！" : "再得 " + (w.i("cost") - left) + " 颗星星，就能换" + w.str("name") + "。";
    }
    public static Obj addWish(String name, String ic, int cost) { Obj x = new Obj().set("id", kidId()).set("name", name).set("ic", ic).set("cost", cost); wishes().add(x); if (!S.isTrue("goal")) S.set("goal", x.str("id")); save(); return x; }
    public static void delWish(String id) { List<Object> n = new ArrayList<>(); for (Object w : wishes()) if (!((Obj) w).str("id").equals(id)) n.add(w); S.put("wishes", n); if (S.str("goal").equals(id)) S.set("goal", ""); save(); }
    /** 换目标心愿，返回换到的；星星不够返回 null */
    public static Obj redeem() {
        Obj x = goal(); if (x == null || starsLeft() < x.i("cost")) return null;
        S.add("spent", x.num("cost")); List<Object> R = redeems();
        R.add(new Obj().set("id", kidId()).set("wid", x.str("id")).set("name", x.str("name")).set("ic", x.str("ic")).set("cost", x.num("cost")).set("d", today()).set("done", ""));
        if (R.size() > 60) S.put("redeems", new ArrayList<>(R.subList(R.size() - 60, R.size()))); save(); return x;
    }

    /* ---------- 练习星星每天有上限 ---------- */
    public static final int PRACTICE_CAP = 30;
    public static int practiceLeft() { Obj L = S.obj("log").obj(today()); return Math.max(0, PRACTICE_CAP - (L == null ? 0 : L.i("ps"))); }
    static boolean practiceMode() { return Sess.cur != null && (Sess.cur.mode.equals("free") || Sess.cur.mode.equals("test") || Sess.cur.mode.equals("level")); }
    public static int giveStars(int n) { return giveStars(n, practiceMode()); }
    /** 发 n 颗星星（练习时受每天上限限制），返回真正发了几颗 */
    public static int giveStars(int n, boolean practice) {
        int g = n;
        if (practice) {
            g = Math.min(n, practiceLeft()); if (g > 0) logAdd("ps", g);
            Obj L = S.obj("log").obj(today());
            if (g < n && !(L != null && L.isTrue("psTold"))) { logAdd("psTold", 1); host.toast("今天练习的星星拿满啦，明天再来拿！"); }
        }
        S.add("stars", g); if (Sess.cur != null) Sess.cur.stars += g; return g;
    }

    /* ---------- 连续天数：每 7 天可以漏一天 ---------- */
    public static boolean graceOK(String t) { return !S.isTrue("graceAt") || diffDays(S.str("graceAt"), t == null ? today() : t) >= 7; }
    public static int nextStreak(String t) {
        if (!S.isTrue("lastDone")) return 1; int g = diffDays(S.str("lastDone"), t), k = S.i("streak");
        if (g <= 0) return k == 0 ? 1 : k; if (g == 1) return k + 1; if (g == 2 && graceOK(t)) { S.set("graceAt", t); return k + 1; } return 1;
    }

    /* ---------- 奖状理由 ---------- */
    public static class Cert { public String k, b, label, text; Cert(String k, String b, String label, String text) { this.k = k; this.b = b; this.label = label; this.text = text; } }
    public static List<Cert> certReasons() {
        List<Cert> out = new ArrayList<>(); int n = knownCount();
        if (n > 0) out.add(new Cert("known", null, "认识 " + n + " 个字", "在米迪认字里，已经认识了 " + n + " 个汉字。"));
        List<Book> done = new ArrayList<>(); for (Book b : BOOKS) if (bookDone(b.id)) done.add(b);
        for (Book b : done.subList(Math.max(0, done.size() - 2), done.size())) out.add(new Cert("book", b.id, "学完" + b.name, "认识了" + b.name + "的全部生字，顺利通关！"));
        int best = Math.max(stat().i("bestStreak"), streakNow()); if (best >= 7) out.add(new Cert("streak", null, "连续学习 " + best + " 天", "坚持每天认字，连续学习了 " + best + " 天。"));
        List<Object> H = S.arr("levels");
        if (H != null && !H.isEmpty()) { int a = ((Obj) H.get(H.size() - 1)).i("n"), p = H.size() > 1 ? ((Obj) H.get(H.size() - 2)).i("n") : -1; out.add(new Cert("level", null, "识字量 " + a + " 字", "在识字量测试中，大约认识 " + a + " 个字" + (p >= 0 && a > p ? "，比上次多了 " + (a - p) + " 个" : "") + "。")); }
        return out;
    }
    public static Cert certReason(String k, String b) { List<Cert> r = certReasons(); for (Cert c : r) if (c.k.equals(k) && (b == null || b.equals(c.b))) return c; return r.isEmpty() ? null : r.get(0); }

    /* ---------- 宝箱 ---------- */
    public static final String[][] TREASURE = {
        {"hat-crown", "hat", "金色王冠", "#FFD23F"}, {"hat-party", "hat", "派对小帽", "#FF6B8B"}, {"hat-cap", "hat", "蓝色鸭舌帽", "#4CC9F0"}, {"hat-flower", "hat", "头顶小花", "#FF8FB1"},
        {"hat-wizard", "hat", "魔法师帽", "#8E7CC3"}, {"hat-chef", "hat", "厨师帽", "#FFFFFF"}, {"hat-cat", "hat", "猫耳发箍", "#FF8FB1"}, {"hat-halo", "hat", "星星光环", "#FFD23F"},
        {"stk-heart", "sticker", "爱心贴纸", "#FF6B8B"}, {"stk-moon", "sticker", "月亮贴纸", "#F5A623"}, {"stk-comet", "sticker", "彗星贴纸", "#4CC9F0"}, {"stk-planet", "sticker", "星球贴纸", "#B28DFF"},
        {"stk-sun", "sticker", "太阳贴纸", "#FFB000"}, {"stk-rainbow", "sticker", "彩虹贴纸", "#3DDC97"}, {"stk-rocket", "sticker", "小火箭贴纸", "#FF5F7A"}, {"stk-ufo", "sticker", "飞碟贴纸", "#4CC9F0"},
        {"paint-mint", "paint", "薄荷绿火箭", "#3DDC97"}, {"paint-gold", "paint", "金色火箭", "#FFD23F"}, {"paint-purple", "paint", "紫色火箭", "#B28DFF"}, {"paint-pink", "paint", "粉色火箭", "#FF8FB1"},
        {"paint-sky", "paint", "天蓝号火箭", "#4CC9F0"}, {"paint-flame", "paint", "烈焰橙火箭", "#FF7A3D"}};
    public static final String[] STARS5 = {"stars5", "stars", "5 颗星星", ""};
    public static String[] treasure(String id) { for (String[] t : TREASURE) if (t[0].equals(id)) return t; return null; }
    public static boolean hasTreasure(String id) { return S.arr("treasure") != null && S.arr("treasure").contains(id); }
    /** 开出一件没有的宝贝；全收齐了换成 5 颗星星 */
    public static String[] drawTreasure() {
        List<Object> have = S.list("treasure"); List<String[]> left = new ArrayList<>(); for (String[] t : TREASURE) if (!have.contains(t[0])) left.add(t);
        if (left.isEmpty()) return STARS5; String[] t = pick(left); have.add(t[0]); return t;
    }
}
