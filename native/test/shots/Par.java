package cn.midi.renzi.ui;

import static org.junit.Assert.*;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import cn.midi.renzi.core.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 家长区每个按钮点了以后存档对不对；再加一个“乱点”测试：随便点，看会不会闪退、会不会卡住。 */
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Par {
    private Rob r;
    private void open(String tab) throws Exception { r = new Rob().open(Rob.LAND, Rob.world(Rob.kid("迪迪"))); Obj k = Shots.rich(); Shots.logs(k); Core.useWorld(Rob.world(k)); Core.save(); Home.show(); Rob.wait(300); Parent.show(tab); Rob.wait(400); }
    private static void type(String tag, String t) { ((EditText) Rob.f(tag)).setText(t); }
    private static Obj saved() { Obj w = (Obj) Json.parse(Store.get()); return (Obj) w.arr("kids").get(w.i("cur")); }
    private void check(String tag, String key, Object want) { r.tap(tag); Rob.wait(100); Object v = saved().obj("settings").get(key); assertEquals(tag + " → " + key, want instanceof Number ? (Object) ((Number) want).doubleValue() : want, v instanceof Number ? (Object) ((Number) v).doubleValue() : v); }
    @Test public void settings() throws Exception {
        open("set"); type("s-name", " 小米 "); assertEquals("小米", saved().str("name"));
        check("lvl1", "level", 0); check("lvl5", "level", 4); r.tap("lvl0"); Rob.wait(100); assertFalse(saved().obj("settings").has("level"));
        check("npd0", "newPerDay", 3); check("npd3", "newPerDay", 10); check("mrv2", "maxReview", 30); check("dcap1", "dailyCap", 20); check("dcap3", "dailyCap", 40); r.tap("dcap0"); Rob.wait(100); assertFalse(saved().obj("settings").has("dailyCap"));
        check("usemax0", "useMax", 0); check("usemax3", "useMax", 30); check("restmin0", "restMin", 5); check("nightat2", "nightAt", 1230); check("rday0", "reviewDay", -1); check("rday1", "reviewDay", 6); check("audio_1", "audio", false); check("audio_0", "audio", true); check("rate0", "rate", .65); check("rate2", "rate", 1); check("sfx_1", "sfx", false); check("sfx_0", "sfx", true); check("trace_1", "trace", false); check("ddict0", "dailyDict", 0); check("ddict2", "dailyDict", 4);
        check("pym1", "pinyin", "all"); check("pym2", "pinyin", "off"); check("pym0", "pinyin", "learn"); check("asr_1", "asr", false); check("asr_0", "asr", true); for (String k : new String[]{"wgame", "pin", "sent", "poems", "pos", "tired"}) { check(k + "_1", k, false); check(k + "_0", k, true); }
        // 复制备份码，清空，再粘贴回来，要和原来一模一样
        String before = Json.write(saved()); r.tap("exp"); Rob.wait(100); String clip = ((android.content.ClipboardManager) r.a.getSystemService("clipboard")).getPrimaryClip().getItemAt(0).getText().toString(); assertEquals(before, clip);
        r.tap("wipe"); r.tap("mclose"); assertEquals(before, Json.write(saved())); r.tap("wipe"); r.tap("mok"); Rob.wait(300); assertEquals("welcome", App.screen); assertEquals(0, Core.knownCount()); Core.S.set("onboarded", true); Parent.show("set"); Rob.wait(200); type("bk-in", "乱写的"); r.tap("imp"); Rob.wait(50); assertFalse(App.modalOpen()); type("bk-in", clip); r.tap("imp"); r.tap("mok"); Rob.wait(200); assertEquals(54, Core.knownCount()); Obj a = (Obj) Json.parse(clip), b = saved(); a.remove("id"); b.remove("id"); a.remove("color"); b.remove("color"); assertEquals(Json.write(a), Json.write(b)); r.close();
    }
    @Test public void wishes() throws Exception {
        open("wish"); r.tap("wadd"); r.tap("wsave"); assertTrue("没写名字不能存", App.modalOpen()); type("wn", "去动物园"); type("wc", "0"); r.tap("wsave"); assertTrue(App.modalOpen()); type("wc", "120"); r.tap("wic_park"); r.tap("wsave"); Rob.wait(100); List<Object> w = saved().arr("wishes"); assertEquals(4, w.size()); Obj x = (Obj) w.get(3); assertEquals("去动物园", x.str("name")); assertEquals(120, x.i("cost")); assertEquals("park", x.str("ic"));
        r.tap("wpre0"); Rob.wait(100); assertEquals(5, saved().arr("wishes").size()); r.tap("wed_w1"); type("wn", "看两集动画片"); r.tap("wsave"); Rob.wait(100); assertEquals("看两集动画片", ((Obj) saved().arr("wishes").get(0)).str("name")); r.tap("wdel_w2"); r.tap("mok"); Rob.wait(100); assertEquals(4, saved().arr("wishes").size()); r.tap("wdone0"); Rob.wait(100); assertEquals(U.today(), ((Obj) saved().arr("redeems").get(0)).str("done"));
        // 孩子那边：选目标、换
        Wish.show(); Rob.wait(300); r.tap("wish_w3"); Rob.wait(200); assertEquals("w3", saved().str("goal")); assertNull(App.root.findViewWithTag("wbuy")); r.tap("wish_w1"); Rob.wait(200); int left = Reward.starsLeft(); r.tap("wbuy"); type("gate", "1"); r.tap("gateok"); assertTrue("答错了不能换", App.modalOpen()); type("gate", "" + Gate.ans); r.tap("gateok"); Rob.wait(200); assertEquals(left - 60, Reward.starsLeft()); assertEquals(3, saved().arr("redeems").size()); r.close();
    }
    @Test public void progress() throws Exception {
        open("progress"); r.tap("auto1"); Rob.wait(100); assertTrue(saved().obj("settings").isFalse("auto")); r.tap("auto0"); r.tap("prev0"); Rob.wait(100); assertTrue(saved().obj("settings").isTrue("preview")); r.tap("more1"); Rob.wait(100); assertTrue(saved().obj("settings").isFalse("more"));
        Parent.setProgress(20); Rob.wait(100); r.tap("jskip"); Rob.wait(100); assertEquals(20, saved().i("progress")); r.tap("catchup"); Rob.wait(100); assertEquals(9, saved().i("progress")); Parent.setProgress(20); Rob.wait(100); r.tap("jmaster"); Rob.wait(100); assertTrue(Core.priorLessonsUnlit(20).chars.isEmpty()); Parent.setProgress(3); Rob.wait(100); assertTrue("调回已经学完的课要停掉自动进课", saved().obj("settings").isFalse("auto"));
        type("c-name", "课外书"); type("c-chars", "苹果 香蕉，苹果！"); r.tap("cadd"); Rob.wait(100); assertEquals("苹果香蕉", ((Obj) saved().arr("custom").get(0)).str("chars")); r.tap("pt_chars"); Rob.wait(200); r.tap("bkcustom"); Rob.wait(200); r.tap("kc蕉"); type("ed-py", "jiāo"); type("ed-w", "香蕉，芭蕉"); r.tap("edsave"); Rob.wait(100); assertEquals("jiāo", Core.info("蕉").py); assertEquals(2, Core.info("蕉").words.size()); r.tap("kc香"); r.tap("edknow"); Rob.wait(100); assertEquals(3, Core.lv("香")); r.tap("kc香"); r.tap("edreset"); r.tap("mok"); Rob.wait(100); assertEquals(0, Core.lv("香"));
        type("q-search", "花鑫"); Rob.wait(100); assertNotNull(App.root.findViewWithTag("kc花")); assertNull(App.root.findViewWithTag("kc鑫")); r.tap("pt_progress"); Rob.wait(100); r.tap("cdel0"); r.tap("mok"); Rob.wait(100); assertTrue(saved().arr("custom").isEmpty()); r.close();
    }
    @Test public void kids() throws Exception {
        open("kids"); r.tap("padd"); Rob.wait(300); assertEquals("welcome", App.screen); type("w-name", "朵朵"); r.tap("wgo"); Rob.wait(300); assertEquals(2, Core.kids().size()); assertEquals("朵朵", saved().str("name")); assertEquals(0, Core.knownCount()); Parent.show("kids"); Rob.wait(200); r.tap("psw0"); Rob.wait(200); assertEquals(54, Core.knownCount()); r.tap("pdel1"); r.tap("mok"); Rob.wait(200); assertEquals(1, Core.kids().size()); assertEquals("迪迪", saved().str("name")); r.close();
    }

    /* ---------- 乱点 ---------- */
    private static void hits(View v, List<View> o) { if (v.getVisibility() != View.VISIBLE) return; if (v.isClickable() && v.isEnabled() && v.hasOnClickListeners() && v.getWidth() > 0) o.add(v); if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) hits(((ViewGroup) v).getChildAt(i), o); }
    private void monkey(String size, long seed) throws Exception {
        Random q = new Random(seed); r = new Rob().open(size, Rob.world(Rob.kid("迪迪"))); Obj k = Shots.rich(); Shots.logs(k); if (big > 0) { Obj m = Flow.learned(big, 3); m.set("wishes", k.get("wishes")).set("stars", 500).set("log", k.get("log")); k = m; } Core.useWorld(Rob.world(k, Rob.kid("朵朵"))); Core.save(); Home.show(); Rob.wait(300); java.util.Map<String, Integer> seen = new java.util.TreeMap<>(); long t0 = System.currentTimeMillis(); int n = 0, stuck = 0; String last = "";
        while (System.currentTimeMillis() - t0 < 50000) {
            List<View> hs = new ArrayList<>(); View top = App.modalOpen() ? App.mask : App.rest.getVisibility() == View.VISIBLE ? App.rest : App.page; hits(top, hs); if (top == App.mask) hs.remove(App.mask); seen.merge(App.screen + (Sess.cur != null && Sess.cur.step() != null ? "·" + Sess.cur.step().k + "·" + Sess.cur.step().t : ""), 1, Integer::sum);
            if (hs.isEmpty()) { if (++stuck > 40) throw new AssertionError("没有能点的东西：" + App.screen + "，上一下点的是 " + last); Rob.wait(400); continue; } stuck = 0; View v = hs.get(q.nextInt(hs.size())); last = v.getTag() + "（" + v.getContentDescription() + "）"; String tg = String.valueOf(v.getTag()); if (tg.equals("quit") && q.nextInt(6) > 0 || tg.equals("wipe") || tg.equals("gateok")) { if (tg.equals("gateok")) type("gate", "" + Gate.ans); else continue; }
            if (App.screen.equals("home") && q.nextInt(2) == 0 && App.find("gobtn") != null && top == App.page) { ((View) App.find("gobtn")).performClick(); } else if (q.nextInt(App.screen.equals("session") ? 200 : 25) == 0) { App.back(); } else try { v.performClick(); } catch (RuntimeException e) { throw new RuntimeException("点了 " + last + " 出错，在 " + App.screen, e); } n++; Rob.wait(q.nextInt(4) == 0 ? 1500 : 330); if (q.nextInt(60) == 0) { U.fixed += 864e5; Rest.reset(); }
            if (n % 40 == 0) { Json.parse(Store.get()); if (Core.S.num("stars") < 0) throw new AssertionError("星星成负数了"); }
        }
        System.out.println("乱点 " + n + " 下，到过 " + seen); r.close();
    }
    /** 学得多的孩子：各种题都会出。-Donly=种子 */
    @Test public void monkeyBig() throws Exception { int k = Integer.parseInt(System.getProperty("only", "5").replaceAll("\\D", "") + ""); big = 40 + k * 23 % 120; monkey(new String[]{Rob.LAND, Rob.TALL, Rob.PHONE, Rob.SMALL}[k % 4], k); }
    private int big;
    @Test public void monkey1() throws Exception { monkey(Rob.LAND, 1); } @Test public void monkey2() throws Exception { monkey(Rob.TALL, 2); } @Test public void monkey3() throws Exception { monkey(Rob.PHONE, 3); } @Test public void monkey4() throws Exception { monkey(Rob.LAND, 4); }
}
