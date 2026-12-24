package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.U.today;
import static cn.midi.renzi.ui.Ui.*;

import android.view.View;
import android.widget.EditText;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Lib;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.Sess;
import cn.midi.renzi.core.U;
import cn.midi.renzi.core.Week;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 家长区：本周、心愿单、学习统计、课本进度、字表、测验记录、听写本、孩子账号、设置、使用建议。 */
final class Parent {
    private Parent() { }
    private static String tab = "week", chBook, chQ = ""; private static Box chList; private static final String[][] TABS = {{"week", "本周"}, {"wish", "心愿单"}, {"stats", "学习统计"}, {"progress", "课本进度"}, {"chars", "字表"}, {"tests", "测验记录"}, {"dicts", "听写本"}, {"kids", "孩子账号"}, {"set", "设置"}, {"help", "使用建议"}};
    static void enter() { Gate.ask("", () -> show(null)); }
    /** 同一页里改了设置再画一遍，停在原来的位置 */
    static void show(String t) {
        App.clear(); Voice.stop(); Sess.cur = null; int y = App.screen.equals("parent") && (t == null || t.equals(tab)) ? Top.scrollY() : 0; if (t != null) tab = t; App.space.scene("parent"); Box nav = box("wrap g8"); for (final String[] x : TABS) nav.addView(id(Sky.tab(x[1], x[0].equals(tab), false, () -> show(x[0])), "pt_" + x[0]));
        Box in = col("g16", nav, syncDue() ? sync() : null); List<View> b = new ArrayList<>();
        switch (tab) { case "week": week(b); break; case "wish": wish(b); break; case "stats": stats(b); break; case "progress": lessons(b); break; case "chars": chars(b); break; case "tests": tests(b); break; case "dicts": dicts(b); break; case "kids": kidsTab(b); break; case "set": ParSet.build(b); break; default: help(b); } for (View v : b) if (v != null) in.addView(v);
        App.show("parent", Top.page(Top.bar("家长区", (S.isTrue("name") ? S.str("name") + " · " : "") + "认识 " + knownCount() + " 个字", id(btn("ghost sm|noshr", "返回基地", Home::show), "phome"), Home::show), 1180, in), () -> show(null)); if (y > 0) Top.scrollTo(y);
    }

    /* ---------- 小零件 ---------- */
    static Box panel(View... k) { return col("g12 p18 " + Badges.PANEL, k); }
    static Txt h3(String t) { return text(t, "f19 fw8"); }
    static Txt small(String t) { return text(t, "f14 c#AAB3E0 lh1.55 em#fff"); }
    static String md(String d) { return Integer.parseInt(d.substring(5, 7)) + "月" + Integer.parseInt(d.substring(8)) + "日"; }
    static int writeCount() { int n = 0; if (S.obj("wr") != null) for (String c : S.obj("wr").keySet()) { Obj k = S.obj("wr").obj(c); if (k != null && k.num("r") > 0 && k.num("l") >= 1) n++; } return n; }
    private static Box tile(String t, String v, String sub, String color) { return col("g2 r16 bg#FFFFFF0D p12,14", text(t, "f13 c#AAB3E0"), text(v, "f30 fw9 lh1.2 one sm15#AAB3E0 c" + color), sub.isEmpty() ? null : text(sub, "f14 c#AAB3E0 lh1.45")); }
    private static Box tiles(View... k) { return box("grid" + (phone ? 2 : k.length) + " g12", k); }
    /** 一行：左边说明，右边控件。右边宽、屏幕窄时换到下一行 */
    static Box line(String label, String note, View ctl, boolean wide) { Txt t = text("<b>" + label + "</b>" + (note == null ? "" : " <small>（" + note + "）</small>"), "f16 lh1.45 sm13#AAB3E0"); return phone && wide ? col("is g8 p8,0", t, ctl) : row("jb g16 p8,0", St.apply(t, "f1"), St.apply(ctl, "noshr")); }
    /** 单选：一排按钮，选中的蓝色 */
    interface On { void pick(int i); }
    static Box seg(String key, String[] t, int cur, final On on) {
        Box b = box("wrap r14 bg#0B0F30 b2#313A78 p2"); for (int i = 0; i < t.length; i++) { final int k = i; b.addView(id(on(say(row("jc r12 mnh44 mnw52 p6,14" + (i == cur ? " bg#338CED" : ""), text(t[i], "f16 fw8 one")), t[i] + (i == cur ? "，已选" : "")), () -> on.pick(k)), key + i)); } return b;
    }
    static Box onoff(String key, boolean v, final Runnable yes, final Runnable no) { return seg(key, new String[]{"开", "关"}, v ? 0 : 1, i -> (i == 0 ? yes : no).run()); }
    static Runnable put(final String k, final Object v) { return () -> { set().set(k, v); save(); show(null); }; }
    /** 字块：颜色是记得多牢，点了可以改 */
    static View kc(final String c, int l, boolean lock) { String bg = l <= 0 ? "#FFFFFF0F" : l <= 2 ? "#1757AC" : l <= 4 ? "#2370CD" : l == 5 ? "#338CED" : "#6AABF1"; View v = on(say(row("jc r12 w46 h46 bg" + bg, text(c, "f24 one" + (l >= 6 ? " c#0B1A3A" : ""))), c), () -> edit(c)); if (lock) v.setAlpha(.4f); v.setTag("kc" + c); return v; }
    private static Box chips(List<String> cs, boolean lv) { Box b = box("wrap g6"); for (String c : cs) b.addView(kc(c, lv ? lv(c) : 0, false)); return b; }
    private static Obj log(String d) { Obj o = S.obj("log").obj(d); return o == null ? new Obj() : o; }
    private static String cut(String d) { return d.substring(5).replace("-", "月") + "日"; }

    /** 每两周对一下学校进度 */
    private static View sync() {
        return St.apply(panel(h3("学校学到哪一课了？"), small("米迪现在教到 <em>" + curLesson().bookName + " · " + curLesson().unit + " · " + curLesson().name + "</em>。和学校差不多就点“一样”；学校快了或慢了，去“课本进度”里调一下。每两周问一次。"), box("wrap g12", id(btn("mint", "一样，不用改", () -> { S.set("syncAt", today()); save(); show(null); App.toast("好的，两周后再问"); }), "syncok"), id(btn("ghost", "去调整", () -> { S.set("syncAt", today()); save(); show("progress"); }), "syncgo"))), "b2#FFD23F");
    }

    /* ---------- 本周 ---------- */
    static String wishWeek(String ws, String we) {
        List<String> wk = new ArrayList<>(), pd = new ArrayList<>(); for (Object o : Reward.redeems()) { Obj r = (Obj) o; if (r.str("d").compareTo(ws) >= 0 && r.str("d").compareTo(we) <= 0) wk.add(r.str("name")); } for (Obj r : Reward.pending()) pd.add(r.str("name")); if (wk.isEmpty() && pd.isEmpty()) return "";
        return (wk.isEmpty() ? "" : "这周用星星换了：" + U.join(wk, "、") + "。") + (pd.isEmpty() ? "都兑现了。" : "还有 " + pd.size() + " 个没兑现：" + U.join(pd, "、") + "。");
    }
    private static void week(List<View> o) {
        final Week w = Week.info(); final Week.Data cur = w.cur, pv = w.prev; boolean hp = pv.studied > 0; Box dots = row("g8 noshr");
        for (int i = 0; i < 7; i++) { Week.Day x = cur.days.get(i); dots.addView(col("ic g4", gap("w30 h30 r30 " + (x.on ? "bg#3DDC97" : x.fut || x.pre ? "b2#2C3488" : x.today ? "b3#FFD23F" : "d3#5A63B8")), text("" + "一二三四五六日".charAt(i), "f13 c#AAB3E0"))); }
        o.add(box("wrap jb g12,16 p18 " + Badges.PANEL, col("g2", text(md(w.ws) + " – " + md(w.we), "f13 c#AAB3E0"), text("这周学了 " + cur.studied + " 天", "f24 fw9"), small(!w.missed.isEmpty() ? U.join(w.missed, "、") + "没学" : cur.studied > 0 ? "到今天为止每天都学了" : "这周还没开始")), dots));
        o.add(box("wrap jb g12 p18 " + Badges.PANEL, St.apply(small("把这周的情况存成一张图片，用微信发给不在身边的家人。"), "f1 mnw220"), id(btn("mint sm", "存成图片", Print::showWeek), "weekimg")));
        o.add(tiles(tile("新认识的字", "" + cur.nw, (hp ? Week.trend(cur.nw, pv.nw, " 个") + "<br>" : "") + "学到" + w.L.bookName + "“" + w.L.name + "”", "#FFD23F"), tile("会写的字", "" + writeCount(), cur.dn > 0 ? "这周听写 " + cur.dn + " 个，写对 " + cur.dok + " 个" : "这周还没听写", "#4CC9F0"), tile("答题答对", w.acc < 0 ? "—" : w.acc + "%", (w.acc >= 0 && w.pacc >= 0 ? "上周 " + w.pacc + "%<br>" : "") + w.accTip, "#3DDC97"), tile("每天用时", w.mins + "<small> 分钟</small>", cur.studied > 0 ? "学了的日子平均" : "这周还没学", "#FF8FB1")));
        List<Object> H = S.arr("levels");
        if (H == null || H.isEmpty()) o.add(panel(text("识字量", "f17 fw8"), small("还没测过。孩子可以在首页“小测验”里点“我认识多少字？”，大约 5 分钟，每月测一次就能画出曲线。")));
        else { List<Obj> h = new ArrayList<>(); for (Object x : H.subList(Math.max(0, H.size() - 6), H.size())) h.add((Obj) x); Obj a = h.get(h.size() - 1), b = h.size() > 1 ? h.get(h.size() - 2) : null; o.add(panel(text("识字量（每月测一次）", "f17 fw8"), small("最近一次：" + a.str("d") + "，大约 <em>" + a.i("n") + "</em> 个字" + (b == null ? "" : "，比上次" + (a.i("n") >= b.i("n") ? "多 " + (a.i("n") - b.i("n")) : "少 " + (b.i("n") - a.i("n"))) + " 个")), new Charts.Level(h))); }
        String ws = wishWeek(w.ws, w.we); if (!ws.isEmpty()) o.add(panel(text("心愿单", "f17 fw8"), small(ws), Reward.pending().isEmpty() ? null : box("wrap", btn("ghost sm", "去兑现", () -> show("wish")))));
        if (!w.wl.isEmpty()) {
            Box g = box("wrap g10"); for (final String c : w.wl) { Week.Wrong e = cur.wc.get(c); g.addView(on(say(row("g10 r16 bg#FFFFFF0F b2#6E7CDC59 p8,14 mnh64", text(c, "f40 one"), text(Week.why(e) + "<br>" + e.n + " 次", "f13 c#C9CFF5 lh1.45")), c + "，" + Week.why(e)), () -> Voice.sayChar(c))); } final List<String> cs = new ArrayList<>(w.wl); for (String c : cur.wc.keySet()) if (!cs.contains(c)) cs.add(c);
            o.add(panel(text("这周反复出错的字", "f17 fw8"), g, box("wrap", id(btn("ghost sm", "把这些字排成练字纸", () -> Print.week(cs)), "sheetweek"))));
        } else { boolean old = false; if (S.isTrue("wcSince")) for (Week.Day x : cur.days) if (x.d.compareTo(S.str("wcSince")) < 0 && log(x.d).i("a") > 0) old = true; o.add(panel(text("这周反复出错的字", "f17 fw8"), small(cur.a == 0 ? "这周还没有答题记录。" : old ? "从 " + Integer.parseInt(S.str("wcSince").substring(5, 7)) + " 月 " + Integer.parseInt(S.str("wcSince").substring(8)) + " 日起记录答错的字（更新到这个版本的那天），之后答错的字会列在这里。" : "这周没有答错的字，真棒。"))); }
        Box pl = col("g6 p18 r24 bg#FFF8E7 b2#F1E2BC", text("下周米迪会这样安排", "f17 fw8 c#151A4F")); for (String x : w.plan) pl.addView(row("is g8", gap("w8 h8 r8 mt8 noshr bg#E0A800"), text(x, "f16 c#151A4F lh1.6 f1"))); pl.addView(text("不用您做什么。想多练可以在“听写本”里选写错过的字。", "f14 c#5A63B8 lh1.5")); o.add(pl);
        List<Reward.Cert> rs = Reward.certReasons(); if (!rs.isEmpty()) { Box b = box("wrap g10"); for (final Reward.Cert r : rs) b.addView(id(btn("ghost sm", r.label, () -> Cert.show(r.k, r.b)), "cert_" + r.k)); o.add(panel(text("奖状", "f17 fw8"), small("生成一张写着孩子名字的奖状，保存后可以打印。挑一个理由："), b)); }
    }

    /* ---------- 心愿单 ---------- */
    private static void wish(List<View> o) {
        int left = Reward.starsLeft(), avg = Reward.avgStars(); Box rows = col("g8"); List<String> have = new ArrayList<>();
        for (Object x : Reward.wishes()) { final Obj w = (Obj) x; have.add(w.str("name")); rows.addView(row("g12 r16 bg#FFFFFF0A p8,10", Art.pic("wish." + w.str("ic"), "w42 h42 noshr"), col("f1", text(w.str("name"), "f17 fw7"), text(w.i("cost") + " 颗星 · " + Reward.daysTxt(w.i("cost")) + (w.str("id").equals(S.str("goal")) ? " · 孩子正在攒" : ""), "f13 c#9AA3E0")), id(btn("ghost sm|noshr", "改", () -> wishEdit(w)), "wed_" + w.str("id")), id(btn("danger sm|noshr", "删", () -> App.confirm("删掉心愿“" + w.str("name") + "”？", "删掉", () -> { Reward.delWish(w.str("id")); show("wish"); })), "wdel_" + w.str("id")))); }
        Box pre = box("wrap g10"); int np = 0; for (final Object[] p : Reward.PRESET) { if (have.contains(p[0])) continue; final int cost = Reward.round10(avg * (Integer) p[2]); pre.addView(id(on(say(row("g8 r99 bg#232A6E b2#3B44A0 p6,14 mnh48", Art.pic("wish." + p[1], "w30 h30"), text((String) p[0], "f15 fw7"), text(cost + " 颗", "f13 c#FFD23F one")), (String) p[0]), () -> { Reward.addWish((String) p[0], (String) p[1], cost); show("wish"); App.toast("加上了：" + p[0]); }), "wpre" + np++)); }
        o.add(panel(h3("心愿单"), small("孩子用星星换您定的奖励。现在可以用 <em>" + left + "</em> 颗星（一共得过 " + S.i("stars") + " 颗，换掉了 " + S.i("spent") + " 颗）。平均每天大约得 <em>" + avg + "</em> 颗星，价格可以按“攒几天”来定。"), have.isEmpty() ? small("还没有心愿。先加一两个孩子最想要的，太多了反而不珍惜。") : rows, box("wrap", id(btn("mint", "＋ 自己写一个", () -> wishEdit(null)), "wadd")), np > 0 ? small("常用的，点一下就加上（价格已按孩子平均每天的星星算好，加完可以改）：") : null, np > 0 ? pre : null));
        Box pd = col("g8"); List<String> dn = new ArrayList<>(); int i = 0; for (Object x : Reward.redeems()) { final Obj r = (Obj) x; if (r.isTrue("done")) { dn.add(0, md(r.str("done")) + " " + r.str("name")); continue; } pd.addView(row("g12 r16 bg#FFFFFF0A p8,10", Art.pic("wish." + r.str("ic"), "w42 h42 noshr"), col("f1", text(r.str("name"), "f17 fw7"), text(md(r.str("d")) + "换的 · " + r.i("cost") + " 颗星", "f13 c#9AA3E0")), id(btn("go sm|noshr", "已兑现", () -> { r.set("done", today()); save(); show("wish"); App.toast("好的，已兑现"); }), "wdone" + i++))); }
        if (i > 0) o.add(panel(h3("等您兑现"), pd)); if (!dn.isEmpty()) o.add(panel(h3("兑现过的"), small(U.join(U.head(dn, 8), "　"))));
        o.add(panel(text("小建议", "f17 fw8"), dot("星星主要来自每天完成任务，所以心愿奖励的是“坚持”，不是哪道题答对。"), dot("价格别定太低，一周能换一两次比较合适；换了就尽快兑现，孩子才会相信。"), dot("不要因为没学就扣星星，也不要拿心愿当惩罚。"), dot("“再玩一会”、小测验、重读故事这些练习，每天合起来最多得 " + Reward.PRACTICE_CAP + " 颗星，免得为了星星反复刷；每天的任务和听写不受限制。")));
    }
    private static View dot(String t) { return row("is g8", gap("w6 h6 r6 mt8 noshr bg#FFD23F"), St.apply(small(t), "f1")); }
    private static void wishEdit(final Obj w) {
        final EditText nm = input(w == null ? "" : w.str("name"), "比如：周末去动物园", 16, false), ct = input("" + (w == null ? Reward.round10(Reward.avgStars() * 5) : w.i("cost")), "", 5, true); id(nm, "wn"); id(ct, "wc"); final String[] ic = {w == null ? "gift" : w.str("ic")}; Box g = box("grid4 g10 sc"); final List<Box> bs = new ArrayList<>();
        for (int i = 0; i < Reward.WISH_IC.length; i++) { final String k = Reward.WISH_IC[i]; final Box b = row("jc w62 h62 r16 bg#232A6E b3" + (k.equals(ic[0]) ? "#FFD23F" : "#3B44A0"), Art.pic("wish." + k, "w42 h42")); bs.add(b); g.addView(id(on(say(b, Reward.WISH_IC_NAME[i]), () -> { ic[0] = k; for (Box q : bs) St.apply(q, "b3" + (q == b ? "#FFD23F" : "#3B44A0")); }), "wic_" + k)); }
        App.modal(false, text(w == null ? "写一个心愿" : "改心愿", "f22 fw8 sc"), text("心愿", "f15 fw8"), nm, text("要多少颗星星 <small>平均每天大约得 " + Reward.avgStars() + " 颗</small>", "f15 fw8 sm13#AAB3E0"), ct, small("选一个图（孩子不认字也看得懂）"), g, box("wrap jc g12", id(btn("go", "保存", () -> {
            String t = nm.getText().toString().trim(); int c; try { c = Integer.parseInt(ct.getText().toString().trim()); } catch (NumberFormatException e) { c = 0; } if (t.isEmpty()) { App.toast("写一下心愿是什么"); return; } if (c <= 0) { App.toast("星星数要填一个数字"); return; }
            if (w == null) Reward.addWish(t, ic[0], c); else { w.set("name", t).set("cost", c).set("ic", ic[0]); save(); } App.closeModal(); show("wish");
        }), "wsave"), id(btn("ghost", "取消", App::closeModal), "mclose")));
    }

    /* ---------- 学习统计 ---------- */
    private static void stats(List<View> o) {
        String t = today(); Obj L0 = log(t); int wd = 0, ws = 0, wa = 0, wo = 0; for (int i = 0; i < 7; i++) { Obj L = log(U.addDays(t, -i)); if (L.isTrue("x")) wd++; ws += L.i("s"); wa += L.i("a"); wo += L.i("ok"); } List<String> un = unlockedChars();
        o.add(tiles(tile("今天答题", "" + L0.i("a"), L0.i("a") > 0 ? "正确率 " + Math.round((double) L0.i("ok") / L0.i("a") * 100) + "%" : "今天还没练", "#fff"), tile("最近 7 天", wd + " 天", "共 " + Math.round(ws / 60.0) + " 分钟" + (wa > 0 ? " · 正确率 " + Math.round((double) wo / wa * 100) + "%" : ""), "#fff"), tile("认识的字", "" + knownCount(), "已学课文里共 " + un.size() + " 个字", "#fff"), tile("完全记住（星球）", "" + planetCount(), "连续打卡 " + streakNow() + " 天", "#fff")));
        int[] ok = new int[14], no = new int[14]; String[] tp = new String[14], dl = new String[14]; final Charts.Table tb = new Charts.Table(5).head("日期", "答对", "答错", "分钟", "新点亮");
        for (int i = 0; i < 14; i++) { String d = U.addDays(t, i - 13); Obj L = log(d); ok[i] = L.i("ok"); no[i] = Math.max(0, L.i("a") - ok[i]); tp[i] = cut(d) + "：答对 " + ok[i] + "，答错 " + no[i] + "，学了 " + Math.round(L.i("s") / 60f) + " 分钟，新点亮 " + L.i("n") + " 字"; dl[i] = i == 13 ? "今天" : "" + Integer.parseInt(d.substring(8)); }
        for (int i = 13; i >= 0; i--) { String d = U.addDays(t, i - 13); tb.add(d, ok[i], no[i], Math.round(log(d).i("s") / 60f), log(d).i("n")); } final View tw = tb.wrap(); tw.setVisibility(View.GONE); final Txt more = text("▸ 查看数据表", "f14 c#AAB3E0 p6,0"); id(on(more, () -> { boolean s = tw.getVisibility() == View.GONE; tw.setVisibility(s ? View.VISIBLE : View.GONE); more.html(s ? "▾ 收起数据表" : "▸ 查看数据表"); }), "dtab");
        Box daily = panel(text("近 14 天答题", "f17 fw8"), text("点柱子看当天详情", "f13 c#AAB3E0"), Charts.legend(new String[]{"答对", "答错"}, new int[]{Charts.OK, Charts.NO}), new Charts.Days(ok, no, tp, dl), more, tw);
        int[] cn = new int[5]; for (String c : un) cn[Charts.stageIdx(lv(c))]++; String[] cs = new String[5]; for (int i = 0; i < 5; i++) cs[i] = Charts.STAGES[i] + " " + cn[i]; Box dist = panel(text("已学课文的字，点亮到哪一步了", "f17 fw8"), text("共 " + un.size() + " 个字，越往右越熟", "f13 c#AAB3E0"), Charts.stack(cn, Charts.RAMP), Charts.legend(cs, Charts.RAMP));
        Box bk = panel(text("各册认识了多少", "f17 fw8"), text("统编版小学语文一至五年级识字表", "f13 c#AAB3E0")); for (Lib.Book b : Lib.BOOKS) { int[] n = count(b.id, 0); bk.addView(Charts.bar(b.name, n[0], n[1])); }
        String st = U.addDays(Week.startOf(t), -77); int[] h = new int[84]; String[] hs = new String[84]; for (int i = 0; i < 84; i++) { String d = U.addDays(st, i); h[i] = d.compareTo(t) > 0 ? -1 : log(d).i("a"); hs[i] = d + "：答了 " + h[i] + " 题"; } Box lg = row("g4", text("少", "f12 c#AAB3E0")); for (int a : new int[]{0, 1, 10, 20, 40}) lg.addView(gap("w12 h12 r3 bg" + Charts.hex(Charts.Heat.col(a)))); lg.addView(text("多", "f12 c#AAB3E0"));
        Box heat = panel(text("学习日历", "f17 fw8"), text("最近 12 周，每格一天，颜色越亮答题越多", "f13 c#AAB3E0"), new Charts.Heat(h, hs), lg);
        if (W >= 860) o.add(row("is g16", col("f1 g16", daily, dist), col("f1 g16", bk, heat))); else o.addAll(Arrays.asList(daily, dist, bk, heat));
        List<String> hd = new ArrayList<>(); for (String c : cards().keySet()) if (cards().obj(c).num("w") > 0) hd.add(c); Collections.sort(hd, (a, b) -> Double.compare(cards().obj(b).num("w") - cards().obj(b).num("r") * .3, cards().obj(a).num("w") - cards().obj(a).num("r") * .3)); hd = U.head(hd, 10);
        if (hd.isEmpty()) o.add(panel(h3("最难记的字"), small("还没有答错过的字。"))); else { Charts.Table q = new Charts.Table(5).head("字", "拼音", "对 / 错", "现在", "下次复习"); for (String c : hd) { Obj k = cards().obj(c); q.add(kc(c, k.i("l"), false), info(c).py, k.i("r") + " / " + k.i("w"), STAGE[k.i("l")], nextLabel(c)); } o.add(panel(h3("最难记的字"), q.wrap(), small("这些字可以在生活里多找一找，或者写在卡片上贴在家里。"))); }
    }
    /** 某一册（或某个年级）：[点亮了几个, 一共几个] */
    private static int[] count(String book, int grade) { int k = 0, n = 0; for (Lib.Zi z : Lib.CH.values()) if (z.book != null && (book != null ? z.book.equals(book) : gradeOf(z.book) == grade)) { n++; if (lv(z.c) > 0) k++; } return new int[]{k, n}; }

    /* ---------- 课本进度 ---------- */
    private static void lessons(List<View> o) {
        final Lib.Lesson L = lessonAt(progress()); final int pq = placeQueue().size(); final Prior pu = priorLessonsUnlit(progress()); int left = 0; for (String c : L.chars) if (lv(c) == 0) left++; final List<String> bn = new ArrayList<>(), ln = new ArrayList<>(); int bi = 0, li = 0; for (Lib.Book b : Lib.BOOKS) { if (b.id.equals(L.book)) bi = bn.size(); bn.add(b.name); } final List<Lib.Lesson> ls = lessonsOf(L.book); for (Lib.Lesson x : ls) { if (x.idx == L.idx) li = ln.size(); ln.add(x.unit + " · " + x.name + "（" + x.chars.size() + "字）"); }
        Box note = pu.chars.isEmpty() ? null : col("g10 r14 bg#FFD23F17 b2#FFD23F52 p12,14", text("前面还有 <b>" + pu.lessons.size() + " 课（" + pu.chars.size() + " 字）</b> 未点亮（最早：" + pu.lessons.get(0).bookName + " · " + pu.lessons.get(0).name + "）。", "f15 lh1.45"), box("wrap g10", id(btn("sm", "去补学", () -> { Lib.Lesson f = pu.lessons.get(0); S.set("progress", f.idx); save(); show("progress"); App.toast("已切到 " + f.bookName + " · " + f.name); }), "catchup"), pq > 0 ? btn("ghost sm", "快速摸底（" + pq + "）", Play::place) : null,
            id(btn("mint sm", "前面全部设为满级星球（" + pu.chars.size() + " 字）", () -> App.confirm("把 " + L.bookName + " · " + L.name + " 之前还没点亮的 " + pu.chars.size() + " 个字（共 " + pu.lessons.size() + " 课）直接设为满级星球（已掌握，不安排每天复习）？以后想抽查可以用“小测验”。", "设为满级星球", () -> { int k = masterBefore(progress()); show("progress"); App.toast("已将 " + k + " 个字设为满级星球"); })), "mprior")));
        o.add(panel(h3("学校里学到哪一课了？"), small("新字会从当前选定的这一课开始出。开着“自动进入下一课”时，学完一课会自动往后走；往后跳课时可以按需跳过或把前面设为满级星球，往回调到已学完的课会自动暂停自动进课。"), text("册", "f15 fw8"), id(Pick.field("课本", bn, bi, i -> setProgress(lessonsOf(Lib.BOOKS.get(i).id).get(0).idx)), "p-book"), text("课", "f15 fw8"), id(Pick.field("学到哪一课", ln, li, i -> setProgress(ls.get(i).idx)), "p-lesson"),
            line("学完一课自动进入下一课", null, onoff("auto", !set().isFalse("auto"), put("auto", true), put("auto", false)), false), line("预习下一课", null, onoff("prev", set().isTrue("preview"), put("preview", true), put("preview", false)), false), line("孩子自己选择多学", "做完今天的航线后，每天最多再学 " + EXTRA_MAX + " 次，每次 " + EXTRA_N + " 个字；这一课学完了就提前学下一课", onoff("more", !set().isFalse("more"), put("more", true), put("more", false)), false),
            text("现在：<b>" + L.bookName + " · " + L.unit + " · " + L.name + "</b>（" + (left > 0 ? "本课还有 " + left + " 字未点亮" : "本课已全部点亮") + "）。", "f15 lh1.45 r12 bg#45E3B51F b1#45E3B566 p10,14"), note));
        Box pb = id(btn("mint", "开始摸底（还有 " + pq + " 个）", Play::place), "place"); if (pq == 0) { pb.setEnabled(false); pb.setAlpha(.45f); } o.add(panel(h3("快速摸底"), small("把学校已经教过、但还没点亮的字快速过一遍：孩子读，大人按“认识/不认识”。认识的直接变成亮星星，不认识的留在学习队列里。每次 20 个。"), box("wrap", pb)));
        Box cs = col("g0"); final List<Object> cu = S.list("custom"); for (int i = 0; i < cu.size(); i++) { final int k = i; final Obj g = (Obj) cu.get(i); cs.addView(line(g.str("name"), U.hanOnly(g.str("chars")).size() + " 字", id(btn("danger sm", "删除", () -> App.confirm("删除字组“" + g.str("name") + "”？已经学过的进度会保留。", "删除", () -> { cu.remove(k); rebuildCustom(); save(); show("progress"); })), "cdel" + i), false)); }
        final EditText nm = input("", "例如：课外书生字", 20, false), ch = area("", "例如：秋季苹果", 2); id(nm, "c-name"); id(ch, "c-chars");
        o.add(panel(h3("自定义字组"), small("课外书、六年级生字、或者孩子总是认错的字，都可以建一个字组。字组里的字会和课本的字一起学。"), cu.isEmpty() ? null : cs, text("字组名字", "f15 fw8"), nm, text("字（可以连着打，标点和空格会自动去掉）", "f15 fw8"), ch, box("wrap", id(btn("", "添加字组", () -> { List<String> c = U.hanOnly(ch.getText().toString()); String t = nm.getText().toString().trim(); if (c.isEmpty()) { App.toast("请先输入字"); return; } cu.add(new Obj().set("name", t.isEmpty() ? "字组" + (cu.size() + 1) : t).set("chars", U.join(c, ""))); rebuildCustom(); save(); App.toast("已添加 " + c.size() + " 个字"); show("progress"); }), "cadd")), small("内置字库里没有的字，拼音和组词是空的，可以到“字表”里补上。")));
    }
    static EditText area(String v, String hint, int lines) { EditText e = input(v, hint, 0, false); e.setSingleLine(false); e.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE); e.setMinLines(lines); e.setMaxLines(6); e.setGravity(android.view.Gravity.TOP); return e; }
    /** 换到第几课：往回调到已经全部点亮的课会暂停自动进课；往后跳时问前面没点亮的字怎么办 */
    static void setProgress(int idx) {
        int prev = progress(); S.set("syncAt", today()); S.set("progress", U.clamp(idx, 0, Lib.BASE_LESSONS - 1)); final Lib.Lesson L = lessonAt(progress()); boolean all = true; for (String c : L.chars) if (lv(c) == 0) all = false;
        if (progress() < prev && all) { String tip = "已调回 " + L.bookName + " · " + L.name; if (!set().isFalse("auto")) { set().set("auto", false); tip = "这一课已全部点亮，已暂停“自动进入下一课”，保持与学校同步"; } save(); show("progress"); App.toast(tip); return; } save(); show("progress");
        Prior pu = priorLessonsUnlit(progress()); if (progress() <= prev || pu.chars.isEmpty()) { App.toast("已更新课本进度"); return; } int pq = placeQueue().size();
        App.modal(true, text("前面的字怎么处理？", "f22 fw8"), text("<b>" + L.bookName + " · " + L.name + "</b> 之前还有 <b>" + pu.lessons.size() + " 课（" + pu.chars.size() + " 字）</b>没点亮。", "f17 tc lh1.5"), col("g10 w*", id(DictUi.kind("都会了，设为满级星球", "直接标为已掌握，不安排每天复习；以后想抽查用“小测验”", false, () -> { int k = masterBefore(progress()); App.closeModal(); show("progress"); App.toast("已将 " + k + " 个字设为满级星球"); }), "jmaster"), id(DictUi.kind("先跳过，直接学这一课", "今天直接从 " + L.name + " 开始，前面的课留着以后补", false, () -> { App.closeModal(); App.toast("已切到 " + L.name + "，前面未学的课可随时回来补"); }), "jskip"), pq > 0 ? id(DictUi.kind("先做快速摸底（" + pq + " 字）", "孩子读，大人按认识/不认识；不认识的自动排进学习队列", false, () -> { App.closeModal(); Play.place(); }), "jplace") : null));
    }

    /* ---------- 字表 ---------- */
    private static void chars(List<View> o) {
        if (chBook == null || lessonsOf(chBook).isEmpty()) chBook = lessonAt(progress()) == null ? "1a" : lessonAt(progress()).book; final EditText q = input(chQ, "搜一个字", 0, false); id(q, "q-search"); q.addTextChangedListener(new Welcome.Typed(t -> { chQ = t; list(); })); chList = col("g0"); list(); int[] c = Charts.RAMP.clone(); c[0] = 0xFF2B305C;
        o.add(panel(row("jb g12", h3("字表"), St.apply(q, "w" + (phone ? 160 : 220))), Sky.books(chBook, b -> { chBook = b; chQ = ""; show("chars"); }), Charts.legend(Charts.STAGES, c), small("点一个字可以修改拼音、组词、记忆小故事，或者直接标记认识。"), chList));
    }
    private static void list() {
        chList.removeAllViews(); List<String> q = U.hanOnly(chQ);
        for (String c : q) { if (!Lib.CH.containsKey(c)) { chList.addView(St.apply(small("“" + c + "”不在字库里，可以在“课本进度 → 自定义字组”里添加。"), "p8,0")); continue; } Lib.Lesson L = lessonAt(Lib.CH.get(c).lesson); chList.addView(row("g14 p8,0", kc(c, lv(c), false), text(info(c).py + " · " + (L == null ? "" : L.bookName + " " + L.name) + " · " + STAGE[lv(c)], "f15 f1 lh1.4"))); } if (!q.isEmpty()) return;
        for (Lib.Lesson L : lessonsOf(chBook)) { boolean op = lessonOpen(L); Box b = box("wrap g6"); for (String c : L.chars) b.addView(kc(c, lv(c), !op)); Txt t = text("<b>" + L.name + "</b>" + (op ? "" : "<br><small>还没学到</small>"), "f15 lh1.4 sm13#AAB3E0"); chList.addView(phone ? col("g8 p10,0", t, b) : row("is g14 p10,0", St.apply(t, "w150 noshr"), St.apply(b, "f1"))); chList.addView(gap("h1 bg#313A7899")); }
    }
    static void edit(final String c) {
        final Lib.Zi x = info(c); Obj k = cards().obj(c); final EditText py = input(x.py, "", 20, false), w = input(U.join(x.words, "，"), "", 0, false), s = area(x.story, "", 2), e = input(x.emoji, "", 0, false); id(py, "ed-py"); id(w, "ed-w"); id(s, "ed-s"); id(e, "ed-e");
        App.modal(false, text(c, "f54 sc lh1.1"), text("拼音（带声调）", "f15 fw8"), py, text("组词（用逗号或空格隔开，第一个用来读音提示）", "f15 fw8"), w, text("记一记（小故事，可以不填）", "f15 fw8"), s, text("图片（一个表情符号，可以不填）", "f15 fw8"), e, small(STAGE[lv(c)] + (k != null ? " · 对 " + k.i("r") + " 次，错 " + k.i("w") + " 次" : "") + " · 下次复习：" + nextLabel(c)),
            box("wrap jc g12", id(btn("go", "保存", () -> { Core.editChar(c, py.getText().toString(), w.getText().toString(), s.getText().toString(), e.getText().toString()); App.closeModal(); App.toast("已保存"); show(null); }), "edsave"), id(btn("ghost", "取消", App::closeModal), "mclose")),
            box("wrap jc g12", id(btn("ghost sm", "标记为认识", () -> { Obj q = cardOf(c); if (q.i("l") < 3) { q.set("l", 3).set("d", U.addDays(today(), 4)); if (!q.isTrue("s")) q.set("s", today()); } save(); App.closeModal(); App.toast("已标记为认识"); show(null); }), "edknow"), id(btn("danger sm", "重新学这个字", () -> App.confirm("把“" + c + "”变回星尘，重新学？", "重新学", () -> { cards().remove(c); save(); show(null); })), "edreset")));
    }

    /* ---------- 听写本、测验记录 ---------- */
    private static void dicts(List<View> o) {
        List<Object> T = S.arr("dicts") == null ? new ArrayList<>() : S.arr("dicts"); List<String> wr = DictL.dictPool("wrong"); int good = 0, tried = 0, all = 0; for (String c : DictL.writableSet()) { all++; if (DictL.wrLv(c) >= 3) good++; if (S.obj("wr") != null && S.obj("wr").obj(c) != null) tried++; } Obj last = T.isEmpty() ? null : (Obj) T.get(0);
        o.add(tiles(tile("听写次数", "" + T.size(), last == null ? "还没听写过" : "最近一次 " + cut(last.str("d")), "#fff"), tile("最近一次写对", last == null ? "—" : pct(last) + "%", last == null ? "" : last.i("ok") + " / " + last.i("n") + (last.i("peek") > 0 ? " · 偷看 " + last.i("peek") + " 次" : ""), "#fff"), tile("会写的字", "" + good, "学到的课里要会写 " + all + " 个，写过 " + tried + " 个", "#fff")));
        Box b = box("wrap g10"); for (final String[] x : DictL.dictScopes()) b.addView(id(btn(x[0].equals("wrong") ? "mint" : "", x[1], () -> Play.dict(x[0])), "dk_" + x[0]));
        o.add(panel(h3("开始听写"), small("米迪报字或词，孩子用手指写在田字格里。每写一笔都会和这个字这一笔的样子、顺序比对，写错了马上提示，写完自动判断：写对、写出来但不熟（错笔多、看了提示或偷看）、不会写（点“不会写”，米迪示范后照着写一遍）。不熟和不会写的字过一两天会再听写，连续写对几次就算会写了。一年级上册还有拼音听写：“拼一拼”选声母、韵母、声调（自动判断）；在四线三格里手写的拼音，写完和答案对一对，孩子或大人判断。<br>难度“轻松”“标准”时一二年级可以“偷看一下”；二年级以上（或进阶以上）报词语。<br>写字表来自统编版课本（每册“写字表”）；一年级按课分好，二年级以上按课文顺序自动分到每一课，个别字可能差一两课。"), b));
        if (!wr.isEmpty()) o.add(panel(h3("错字本（" + wr.size() + "）"), chips(wr, false), box("wrap", btn("mint", "再听写这些字", () -> Play.dict("wrong"))))); o.add(Print.panel());
        if (T.isEmpty()) { o.add(panel(h3("听写记录"), small("还没有听写记录。"))); return; } Charts.Table t = new Charts.Table(4).head("日期", "范围", "写对", "写错的字"); for (Object x : T) { Obj r = (Obj) x; t.add(r.str("d"), text(DictL.scopeName(r.str("s")) + (r.i("py") > 0 ? "<br><small>含拼音 " + r.i("pyok") + "/" + r.i("py") + "</small>" : ""), "f15 lh1.4 sm13#AAB3E0"), score(r, false), wrongs(r, false)); } o.add(panel(h3("听写记录"), t.wrap()));
    }
    private static int pct(Obj r) { return (int) Math.round((double) r.i("ok") / Math.max(1, r.i("n")) * 100); }
    private static View score(Obj r, boolean p) { return row("g8", St.apply(new Wish.Pct(pct(r) / 100f, 0x1AFFFFFF, r.i("ok") > 0 ? 0xFF3DDC97 : 0), "w54 h8"), text(r.i("ok") + " / " + r.i("n") + (p ? "（" + pct(r) + "%）" : ""), "f15 one")); }
    private static View wrongs(Obj r, boolean lv) { return r.str("wrong").isEmpty() ? text("全对", "f15 c#AAB3E0 one") : St.apply(chips(U.chars(r.str("wrong")), lv), "mxw" + (phone ? 220 : 460)); }
    private static void tests(List<View> o) {
        List<Object> T = S.arr("tests") == null ? new ArrayList<>() : S.arr("tests"), H = S.arr("levels"); int nL = learnedList().size(); Obj last = T.isEmpty() ? null : (Obj) T.get(0);
        o.add(tiles(tile("测验次数", "" + T.size(), last == null ? "还没测过" : "最近一次 " + cut(last.str("d")), "#fff"), tile("最近一次正确率", last == null ? "—" : pct(last) + "%", last == null ? "" : testKindName(last.str("k")) + " · " + last.i("ok") + " / " + last.i("n"), "#fff")));
        if (H != null && !H.isEmpty()) { Charts.Table t = new Charts.Table(3).head("日期", "大约认识", "测了几个字"); for (int i = H.size() - 1; i >= 0; i--) { Obj x = (Obj) H.get(i); t.add(x.str("d"), x.i("n") + " 字", x.i("q") > 0 ? "" + x.i("q") : ""); } o.add(panel(h3("识字量测试"), small("按课本 10 册分档抽测，听音在长得像的字里找，结果已经扣掉了蒙对的可能，是个大概数。"), t.wrap())); }
        Box b = box("wrap g10", id(btn("", "我认识多少字？（约 5 分钟）", Play::level), "ts_level")), ln = id(btn("mint", "学过的字（" + Math.min(15, nL) + " 题）", () -> Play.test("learned")), "ts_learned"); if (nL < 5) { ln.setEnabled(false); ln.setAlpha(.45f); } b.addView(ln); for (final int g : gradesAvail()) b.addView(id(btn("", GRADE_NAMES[g] + "年级的字（20 题）", () -> Play.test("g" + g)), "ts_g" + g));
        o.add(panel(h3("开始一次测验"), small("孩子自己在首页点“小测验”也可以。题目有听音找字、看拼音找字、读组词（有语音识别时）。孩子那边不显示分数，答错时米迪会把正确的字指给他看。<br>测完后：学过但答错的字会提前复习；课本里还没在应用中学过、但孩子认识的字，会直接点亮，以后不用再从头学。"), b));
        Box gr = panel(text("各年级课本的字，点亮了多少", "f17 fw8"), text("包括每天学的、摸底和测验时直接点亮的", "f13 c#AAB3E0")); for (int g : gradesAvail()) { int[] n = count(null, g); gr.addView(Charts.bar(GRADE_NAMES[g] + "年级", n[0], n[1])); } o.add(gr);
        if (T.isEmpty()) { o.add(panel(h3("测验记录"), small("还没有测验记录。"))); return; } Charts.Table t = new Charts.Table(5).head("日期", "测的范围", "答对", "新点亮", "答错的字"); for (Object x : T) { Obj r = (Obj) x; t.add(r.str("d"), testKindName(r.str("k")), score(r, true), r.i("known"), wrongs(r, true)); } o.add(panel(h3("测验记录"), t.wrap(), small("点答错的字可以看它现在的等级和下次复习时间。")));
    }

    /* ---------- 孩子账号 ---------- */
    private static void kidsTab(List<View> o) {
        Box l = col("g0"); for (int i = 0; i < kids().size(); i++) {
            final int k = i; final Obj c = kid(i); boolean me = i == cur(); if (i > 0) l.addView(gap("h1 bg#313A78")); Box bt = row("g8 noshr", me ? null : id(btn("sm", "切换到 TA", () -> { switchKid(k); show("kids"); App.toast("已切换到 " + kidName(S)); }), "psw" + i), kids().size() > 1 ? id(btn("danger sm", "删除", () -> App.confirm("删除“" + kidName(c) + "”的账号？TA 的星星、进度和收藏都会删掉，不能撤回。删除前可以先复制 TA 的备份码。", "删除", () -> { removeKid(k); show("kids"); App.toast("已删除"); })), "pdel" + i) : null);
            l.addView(box("wrap jb g8,12 p12,0", row("g12 f1 mnw240", Home.ava(c, 48), text("<b>" + kidName(c) + "</b>" + (me ? " <small>（正在学习）</small>" : "") + "<br><small>" + LEVELS[levelOf(c)] + " · 认识 " + knownOf(c) + " 字 · " + c.i("stars") + " 颗星星" + (c.i("spent") > 0 ? "（可用 " + Reward.starsLeft(c) + "）" : "") + " · " + lessonLabel(c.i("progress")) + "</small>", "f17 f1 lh1.5 sm13#AAB3E0")), bt));
        }
        o.add(panel(h3("孩子账号"), small("每个孩子的课本进度、星星、宝箱收藏和复习安排都是分开的。孩子在首页点自己的头像就能切换。读音、语音识别这些设置，新添加的孩子会照着现在这个孩子的来。"), l, box("wrap", id(btn("mint", "＋ 添加一个孩子", () -> { Core.addKid(); Welcome.show(); }), "padd")), small("改名字：先切换到这个孩子，再到“设置”里改。")));
    }

    /* ---------- 使用建议 ---------- */
    private static void help(List<View> o) {
        String[][] t = {{"每天固定时间，十分钟就停", "比如放学后或睡前。时间短、天天有，比一次练很久记得牢。"}, {"跟着课本进度走", "每学完一课，就到“课本进度”里往后调一课。每天的新字只从学过的课里出；孩子做完当天的航线，还想学的话可以自己点“再点亮几颗”，这一课学完了就提前学下一课（可以在“课本进度”里关掉）。"}, {"第一次用先做快速摸底", "学校已经教过的字，认识的直接点亮，不用从头学，省下的时间留给真正不会的字。"}, {"读字题要大人陪着", "“读给爸爸妈妈听”和“快速摸底”需要大人听孩子读再按按钮。拿不准就按“还不会”，这个字会更早再出现。"}, {"不用担心忘记", "学过的字会在 1、2、4、7、15、30 天后再出现；答错就缩短间隔，第二天再见。"}, {"多表扬，别批评", "答错时孩子要点一下正确的字才能继续，这本身就是一次记忆。大人别说“怎么又忘了”，说“这颗星星还不够亮，明天再点亮它”。"}, {"看“最难记的字”", "统计里列出了错得最多的字，可以写成卡片贴在家里，或者在路牌、包装盒上找一找。"}, {"读音不对就换语音或关掉", "读音来自平板自带的“文字转语音”。读得不准可以在平板设置里换一个中文语音，或者在这里关掉读音，听音题会换成读字题。"}};
        for (String[] x : t) o.add(row("ix r12 bg#171C45D1", gap("w5 bg#FFD54A noshr"), col("f1 g4 p12,16", text(x[0], "f16 fw8"), text(x[1], "f16 lh1.55 c#D8DCF7"))));
        o.add(small("字表来源：统编版小学语文（人教社）一至五年级共十册书后识字表，共 " + Lib.TEXT_CHARS + " 字（一上 280、一下 410、二上 460、二下 450、三上 250、三下 250、四上 250、四下 250、五上 200、五下 200，不含各册重复出现的多音字）。拼音和组词按课本及常用读音整理，可在“字表”里修改。"));
    }
}
