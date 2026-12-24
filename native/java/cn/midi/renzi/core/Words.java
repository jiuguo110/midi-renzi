package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;
import static cn.midi.renzi.core.U.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 词语小游戏（找朋友、连一连、排句子）和拼字的出题。对应 src/words.js。单数天拼字，双数天词语游戏。 */
public final class Words {
    private Words() { }
    static final String[] ANTONYM = "大小 多少 上下 左右 前后 来去 出入 开关 黑白 长短 高矮 快慢 冷热 远近 早晚 哭笑 买卖 正反 东西 南北 古今 老少 真假 对错 新旧 里外 轻重 粗细 深浅 方圆 甜苦 胖瘦 有无 男女 是非 问答 升降 干湿".split(" ");
    static final String[] ABB = "绿油油 白花花 红通通 亮晶晶 金灿灿 黑乎乎 胖乎乎 毛茸茸 笑眯眯 静悄悄 香喷喷 暖洋洋 慢吞吞 气呼呼 甜丝丝 圆溜溜 热乎乎 水汪汪 光闪闪 蓝盈盈".split(" ");
    /** 排句子：本项目原创，挑词序只有一种说法的 */
    static final String[] SENT_CARDS = {"小鸟/在/树上/唱歌", "我/爱/我的/家", "小鱼/在/水里/游", "妈妈/给我/买了/一本书", "我们/一起/去/上学", "天上/有/一个/大月亮", "小狗/跑到/门口/等我", "秋天/的/树叶/黄了", "弟弟/在/画/一朵花", "我/会/写/自己的名字", "雪花/从/天上/飘下来", "小猫/在/草地上/睡觉", "爷爷/在/公园里/下棋", "太阳/从/东方/升起来", "青蛙/在/河边/唱歌", "我/每天/早上/读书"};

    /** 今天“打陨石”里玩哪一种：pin 拼字 / word 词语小游戏 / 空 都不玩 */
    public static String todayGame() {
        boolean pin = !set().isFalse("pin") && pzReady(), w = !set().isFalse("wgame") && knownCount() >= 20;   // 认识 20 个字以后才玩词语小游戏
        return localDay() % 2 != 0 ? (pin ? "pin" : w ? "word" : "") : (w ? "word" : pin ? "pin" : "");
    }
    static double knownRatio(String s) { int n = 0, k = 0; for (String c : chars(s)) if (isHan(c)) { n++; if (lv(c) > 0) k++; } return n == 0 ? 0 : (double) k / n; }
    /** 认识的字多的题先出 */
    static List<String> pickBy(String[] list, int n) {
        List<Object[]> sc = new ArrayList<>(); for (String x : shuffle(listOf(list))) sc.add(new Object[]{x, knownRatio(x.replace("/", ""))});
        Collections.sort(sc, new Comparator<Object[]>() { public int compare(Object[] a, Object[] b) { return Double.compare((Double) b[1], (Double) a[1]); } });
        List<String> o = new ArrayList<>(); for (Object[] x : sc) if (o.size() < n) o.add((String) x[0]); return o;
    }
    public static class Round {
        public String t;                                   // anti / abb / sent
        public List<String> pairs, tiles;                  // 找朋友
        public List<String> items, right;                  // 连一连：整个词；右边的尾巴
        public List<String> cards; public List<Integer> pool, built = new ArrayList<>();   // 排句子
        public List<Integer> got = new ArrayList<>(); public int sel = -1;
    }
    public static Round wordRound(String kind) {
        if (kind == null) kind = new String[]{"anti", "abb", "sent"}[Math.floorDiv(localDay(), 2) % 3];
        Round r = new Round(); r.t = kind;
        if (kind.equals("anti")) { r.pairs = pickBy(ANTONYM, 4); r.tiles = shuffle(chars(join(r.pairs, ""))); }
        else if (kind.equals("abb")) {
            r.items = new ArrayList<>(); Set<String> tails = new HashSet<>(); for (String x : pickBy(ABB, ABB.length)) if (r.items.size() < 4 && tails.add(x.substring(1))) r.items.add(x);
            List<String> t = new ArrayList<>(); for (String x : r.items) t.add(x.substring(1)); r.right = shuffle(t);
        } else { r.cards = listOf(pickBy(SENT_CARDS, 1).get(0).split("/")); List<Integer> ix = new ArrayList<>(); for (int i = 0; i < r.cards.size(); i++) ix.add(i); r.pool = shuffle(ix); }
        return r;
    }
    public static String say(Round w) { return w.t.equals("anti") ? "找朋友！意思相反的两个字是好朋友，比如大和小。点一个字，再点它的好朋友。" : w.t.equals("abb") ? "连一连！比如绿油油。先点左边的字，再点右边和它连在一起的。" : "排句子！按顺序点词卡，排成一句通顺的话。"; }
    /** 一个词里有没学过的字，就把整个词的拼音标上（家长关了拼音就不标） */
    public static String pyIfNew(String t) {
        List<String> p = new ArrayList<>(); boolean unk = false; for (String c : chars(t)) if (isHan(c)) { p.add(info(c).py); if (lv(c) == 0) unk = true; }
        return unk && pyShow("learn") ? join(p, " ") : "";
    }

    /* ---------- 拼字 ---------- */
    static boolean rare(String s) { for (char c : s.toCharArray()) if (c >= 0x3400 && c <= 0x4DBF) return true; return false; }
    /** 形旁要有名字，声旁要是字表里的字 */
    public static boolean pzOK(String c) { String[] p = FAM.get(c); return p != null && CH.containsKey(c) && FAM_MEAN.containsKey(p[0]) && !FAM_MEAN.get(p[0]).isEmpty() && CH.containsKey(p[1]) && !p[1].equals(c) && !rare(p[0] + p[1]); }
    public static List<String> pzPool() { List<String> o = new ArrayList<>(); for (String c : FAM.keySet()) if (lv(c) > 0 && pzOK(c)) o.add(c); return o; }
    public static boolean pzReady() { int n = 0; for (String c : FAM.keySet()) if (lv(c) > 0 && pzOK(c) && ++n >= 4) return true; return false; }
    public static class Pz { public String sem, ph, a, b; public List<String> so, po; public boolean ok() { return sem.equals(a) && ph.equals(b); } }
    private static List<String> three(List<String> all, String me) { List<String> o = new ArrayList<>(); for (String s : all) if (!s.equals(me)) o.add(s); o = head(shuffle(o), 2); o.add(me); return shuffle(o); }
    public static Pz pzMake(String c) {
        String[] p = FAM.get(c); List<String> sems = new ArrayList<>(), phs = new ArrayList<>();
        for (String x : pzPool()) { String[] q = FAM.get(x); if (!sems.contains(q[0])) sems.add(q[0]); if (!phs.contains(q[1])) phs.add(q[1]); }
        Pz z = new Pz(); z.sem = p[0]; z.ph = p[1]; z.so = three(sems, p[0]); z.po = three(phs, p[1]); return z;
    }
}
