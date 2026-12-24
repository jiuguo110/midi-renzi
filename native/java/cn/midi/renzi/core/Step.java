package cn.midi.renzi.core;

import java.util.List;

/** 一次任务里的一步：认新字、做题、听写、读一句话、词语小游戏、摸底。字段名和网页版的 step 一样。 */
public class Step {
    /** learn 认新字 · quiz 做题 · dict 听写 · sent 读一句话 · word 词语小游戏 · judge 摸底 */
    public String k;
    /** quiz: listen py pic read teach fill tone poly homo fam strk nth pz；dict: pin py ch wd copy */
    public String t = "";
    public String c = "";
    public boolean g, fin, slip, weak, hard, r, six;
    /** rock 陨石 / ufo 飞碟 / feed 喂外星朋友 */
    public String v = "";
    public int lvb = -1;

    public List<String> opts; public String ans, word, wrongC, fph; public int k0;
    public Words.Round w; public Words.Pz pz; public Find fd;
    public String line; public List<String> nw; public boolean[] gold; public boolean listening;

    /** 画面走到哪一步了：空 / trace / find / check / copy / mark / done / judged / 1 / 2 */
    public String phase = "";
    public String wo; public boolean done; public int tries;

    /* 听写 */
    public int recent; public boolean peeked; public Boolean auto; public Cr[] cr;
    public List<String> pinIni, pinFin; public String pi, pf; public int pt = -1; public List<Integer> bad;
    /** 一个格子写得怎么样 */
    public static class Cr { public boolean done, hint; public int mist; public String res = ""; public java.util.ArrayList<float[]> pts = new java.util.ArrayList<>(); }
    public static class Find { public List<List<String>> groups; public int left; }

    public Step(String k, String c, String t) { this.k = k; this.c = c; this.t = t; }
    public Step(String k, String c) { this(k, c, ""); }
    public boolean is(String kk, String tt) { return k.equals(kk) && t.equals(tt); }
    /** 听写要写的字：词语是几个字，单字是一个 */
    public List<String> dictWord() { return t.equals("wd") ? U.chars(word) : U.listOf(c); }
}
