package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Parent.*;
import static cn.midi.renzi.ui.Ui.*;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.EditText;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.DictL;
import cn.midi.renzi.core.Json;
import cn.midi.renzi.core.Rest;
import cn.midi.renzi.core.U;

import java.util.List;

/** 家长区的“设置”页。 */
final class ParSet {
    private ParSet() { }
    private static View pick(String key, final Object[] vals, Object cur, String[] t, final String field) { int k = -1; for (int i = 0; i < vals.length; i++) if (vals[i].equals(cur)) k = i; return seg(key, t, k, i -> put(field, vals[i]).run()); }
    private static View sw(String key, boolean v) { return onoff(key + "_", v, put(key, true), put(key, false)); }
    private static View sp() { return gap("h1 bg#313A7899"); }
    private static String today1() { Plan p = plan(); int dn = DictL.dailyDictSteps(p.nw).size(); return "<br>今天" + (p.review ? "（复习日）" : "") + "：" + p.nw.size() + " 个新字、" + p.work() + " 个复习" + (dn > 0 ? "、" + dn + " 个写字" : "") + "，大约 <em>" + dayMinutes(p, dn) + " 分钟</em>" + (p.later > 0 ? "；有 " + p.later + " 个复习字顺延到明天" : "") + "。"; }
    static void build(List<View> o) {
        final EditText nm = input(S.str("name"), "", 12, false); id(nm, "s-name"); say(nm, "孩子的名字"); nm.addTextChangedListener(new Welcome.Typed(t -> { S.set("name", t.trim()); save(); })); Integer lv = levelAuto() ? -1 : (Integer) set().i("level"); Integer cap = set().num("dailyCap") > 0 ? set().i("dailyCap") : 0, rd = !set().has("reviewDay") ? 0 : set().i("reviewDay"), dd = !set().has("dailyDict") ? 2 : set().i("dailyDict"); double rt = set().num("rate");
        String kind = Ears.kind(), eng = Voice.engine(), vo = Voice.status.equals("ok") ? "使用平板自带的中文语音" + (eng == null || eng.isEmpty() ? "" : "（" + eng + "）") + "。" : Voice.status.equals("init") ? "语音正在准备，过几秒再按“试听”。" : Voice.status.equals("nolang") ? "平板的语音引擎不支持中文。请在平板“设置”里搜索“文字转语音”，选择或下载中文语音；或者关闭声音。" : "平板没有可用的语音引擎。请关闭声音，听音题会换成读字题。";
        o.add(col("g4 p14,18 " + Badges.PANEL,
            line("孩子的名字", null, St.apply(nm, "w" + (phone ? 170 : 220)), false), sp(),
            line("难度", null, seg("lvl", new String[]{"按年级", "轻松", "标准", "进阶", "挑战", "大师"}, lv + 1, i -> { if (i == 0) set().remove("level"); else set().set("level", i - 1); save(); show(null); App.toast("难度：" + LEVELS[level()]); }), true), small("现在是“" + LEVELS[level()] + "”" + (levelAuto() ? "（按课本年级自动选：一二年级标准，三四年级进阶，五年级挑战）" : "") + "：" + LEVEL_TIPS[level()] + "每个孩子单独设置。"), sp(),
            line("每天新字", null, pick("npd", new Object[]{3, 5, 8, 10}, set().i("newPerDay"), new String[]{"3", "5", "8", "10"}, "newPerDay"), true), line("每天最多复习", null, pick("mrv", new Object[]{10, 20, 30}, set().i("maxReview"), new String[]{"10", "20", "30"}, "maxReview"), true),
            line("每天最多做几题", "新字一个算 4 题，复习字 1 题，听写 1 题算 2 题", seg("dcap", new String[]{"自动", "20", "30", "40"}, cap == 20 ? 1 : cap == 30 ? 2 : cap == 40 ? 3 : cap == 0 ? 0 : -1, i -> { if (i == 0) set().remove("dailyCap"); else set().set("dailyCap", 10 + i * 10); save(); show(null); }), true),
            small("建议选“自动”：每天至少 5 个新字（您选 3 个就是 3 个），到期的字按“每天最多复习”来，一天最多 60 题，大约 10～15 分钟。每天 5 个新字，配每天复习 30 个左右比较合适。选了 20、30、40 题时，复习的字会变少，容易越积越多。做不完的复习字顺延到明天，孩子也可以在“我的星空”里点“救星星”多复习。" + today1()), sp(),
            line("每次最多用", "只算孩子用的时间，家长区不算", pick("usemax", new Object[]{0, 15, 20, 30}, Rest.useMax(), new String[]{"不限", "15 分钟", "20 分钟", "30 分钟"}, "useMax"), true), line("到点休息几分钟", null, pick("restmin", new Object[]{5, 10, 15}, Rest.restMin(), new String[]{"5 分钟", "10 分钟", "15 分钟"}, "restMin"), true), line("晚上几点以后不能用", "到早上 6 点", pick("nightat", new Object[]{0, 1200, 1230, 1260}, Rest.nightAt(), new String[]{"不限", "20:00", "20:30", "21:00"}, "nightAt"), true),
            small(Rest.useMax() > 0 ? "用满 " + Rest.useMax() + " 分钟，米迪会等这一题做完，请孩子休息 " + Rest.restMin() + " 分钟，休息完接着做。放下平板超过 " + Rest.restMin() + " 分钟也算休息过。大人答一道乘法题可以提前结束休息。" + (Rest.nightAt() > 0 ? "晚上 " + Rest.nightAt() / 60 + ":" + U.pad(Rest.nightAt() % 60) + " 以后到早上 6 点不能用，大人答对乘法题可以让孩子当晚再用。" : "") + "时长、休息和晚上的时间每个孩子分开设置。" + (S.num("useAcc") > 0 ? "这一次已经用了 " + Math.round(S.num("useAcc") / 60) + " 分钟。" : "") : "不限时间，只按上面的题量。"), sp(),
            line("复习日", "这一天不学新字，只复习、多写几个、把不牢的字擦亮", pick("rday", new Object[]{-1, 6, 0}, rd, new String[]{"关", "周六", "周日"}, "reviewDay"), true), sp(),
            line("读音", null, sw("audio", set().isTrue("audio")), false), line("读音速度", null, seg("rate", new String[]{"慢", "适中", "正常"}, rt < .75 ? 0 : rt < .9 ? 1 : 2, i -> { set().set("rate", new double[]{.65, .8, 1}[i]); save(); show(null); Voice.say("天，天空的天"); }), true), line("游戏音效", null, onoff("sfx_", set().isTrue("sfx"), () -> { put("sfx", true).run(); Sfx.play("ok"); }, put("sfx", false)), false),
            line("认完新字练一练", "要会写的字看笔顺描一遍，只认的字在词里找一找", sw("trace", !set().isFalse("trace")), false), line("每日航线带听写", "读一读后顺手写几题", pick("ddict", new Object[]{0, 2, 4}, dd, new String[]{"关", "2 题", "4 题"}, "dailyDict"), true), line("拼音", null, pick("pym", new Object[]{"learn", "all", "off"}, set().str("pinyin"), new String[]{"学习时显示", "全部显示", "不显示"}, "pinyin"), true), small("“学习时显示”：新字、星空、星图、组词都标拼音；做题时不显示，等答完再显示，这样孩子是在认字，不是在读拼音。刚开始学、拼音还不熟时可以选“全部显示”。"), sp(),
            line("米迪听你读（语音识别）", null, sw("asr", set().isTrue("asr")), false), row("g14 p6,0", asr(), St.apply(small(kind.equals("none") ? "这台设备没有语音识别服务，读字题请大人判断。" : (kind.equals("offline") ? "使用应用自带的离线语音识别，不用联网。" : "使用平板自带的语音识别服务。") + "读字题里孩子按麦克风读，米迪听出读对了就自动算对；没听对不算错，还可以请大人判断。"), "f1")),
            row("g14 p6,0", id(btn("sm|noshr", Art.pic("spk", "w20").tint(-1), "试听", () -> { if (!audioOn()) App.toast(set().isTrue("audio") ? "这台设备读不了中文" : "读音已关闭"); else Voice.say("天，天空的天"); }), "ttstest"), St.apply(small(vo), "f1"))));
        o.add(col("g4 p14,18 " + Badges.PANEL, h3("2.6 新玩法"), small("都放在原来的航线里按天轮换，不加新的站，每天的题量和时间不变。复习日只复习，这几样都不出。不想要哪个就关掉。"), nw("wgame", "词语小游戏", "找朋友、连一连、排句子，和拼字隔天轮换；认识 20 个字以后才出"), nw("pin", "拼字", "把 1～2 道复习题换成拼字：偏旁加声旁拼成字"), nw("sent", "读一读带一句话", "用当天新字的短句，顶替 2 道复习题；现在有一年级上下册"), nw("poems", "古诗和儿歌", "星空里每册的古诗、儿歌，米迪读一句孩子跟一句"), nw("pos", "写字的占格提示", "听写写完后，在格子里画出该写的位置，米迪说字写大了、小了还是偏了"), nw("tired", "累了就停", "连着答错、乱点时，米迪请孩子先休息，做完的都保存")));
        final boolean many = kids().size() > 1; final EditText in = area("", "", 3); id(in, "bk-in"); say(in, "备份码");
        o.add(panel(h3("备份进度"), Store.hasFileBackup() ? text("已开启自动本地备份：每次保存都会同步一份到平板的「文档 / " + Store.folder + " / midi-renzi-backup.json」，卸载应用不会删除；重装后点“从备份文件恢复”即可找回。", "f15 lh1.55") : null, small("进度只存在这台设备上。卸载应用、换设备之前，也可以复制备份码，用微信发给自己保存好。" + (many ? "“全部孩子”的备份码可以一次恢复所有孩子；“" + kidName(S) + "”的备份码只包含 TA 一个人。" : "")),
            box("wrap g10", id(btn("", "复制" + (many ? "“" + kidName(S) + "”的" : "") + "备份码", () -> { save(); copy(Json.write(S)); }), "exp"), many ? id(btn("", "复制全部孩子的备份码", () -> { save(); copy(Json.write(Core.WD)); }), "expall") : null, id(btn("", "从备份文件恢复", () -> Store.pick(t -> Backup.restore(t, false))), "impf")), text("恢复进度：把备份码粘贴到这里", "f15 fw8"), in,
            box("wrap g10", id(btn("", "恢复", () -> { String t = in.getText().toString().trim(); if (t.isEmpty()) App.toast("请先粘贴备份码"); else Backup.restore(t, false); }), "imp"), id(btn("danger", "清空全部数据", () -> App.confirm(many ? "清空这台设备上所有孩子（" + kids().size() + " 个）的进度、星星和勋章？这一步不能撤回。" : "清空所有进度、星星和勋章？这一步不能撤回。", "清空", () -> { Core.wipe(); Welcome.show(); })), "wipe"))));
    }
    private static View nw(String k, String t, String note) { return line(t, note, sw(k, !set().isFalse(k)), false); }
    private static void copy(String s) { try { ((ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("米迪认字备份码", s)); App.toast("已复制备份码"); } catch (RuntimeException e) { App.toast("备份码太长，复制不了。请用“文档”里的备份文件", 4000); } }
    /** 试一试麦克风 */
    private static View asr() {
        final Txt t = text("试一试", "f15 fw8 one"); final boolean[] on = {false}; final Box b = row("jc g8 mnh44 p6,16 r99 noshr bg#3DDC97 b2#fff", pic(SentUi.MIC, "w22"), t); t.setTextColor(0xFF0D3B2A);
        final Runnable off = () -> { on[0] = false; t.html("试一试"); St.apply(b, "bg#3DDC97"); };
        return id(on(say(b, "试一试麦克风"), () -> { if (!Ears.available()) { App.toast("这台设备没有语音识别服务"); return; } if (on[0]) { Ears.stop(); off.run(); return; } on[0] = true; t.html("在听……"); St.apply(b, "bg#FF8FB1"); Voice.stop(); Ears.start((st, tx, err) -> { if (st.equals("listening")) App.toast("请说一个词，比如“天空”"); else if (st.equals("result")) { off.run(); App.toast("听到了：" + (tx == null || tx.isEmpty() || tx.get(0).isEmpty() ? "（没听清）" : tx.get(0))); } else if (st.equals("error")) { off.run(); App.toast(asrErrText(err)); } }); }), "asrtest");
    }
}
