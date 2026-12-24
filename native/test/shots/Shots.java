package cn.midi.renzi.ui;

import cn.midi.renzi.core.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Shots {
    static final String[][] SIZES = {{"横", Rob.LAND}, {"竖", Rob.TALL}, {"手机", Rob.PHONE}, {"小手机", Rob.SMALL}};
    @Test public void home() throws Exception {
        for (String[] z : SIZES) { Rob r = new Rob().open(z[1], Rob.world(Rob.kid("迪迪"))); Rob.wait(2000); r.shot("首页_" + z[0]); r.close(); }
    }
    @Test public void welcome() throws Exception { for (String[] z : SIZES) { Rob r = new Rob().open(z[1], null); Rob.wait(2000); r.shot("欢迎_" + z[0]); r.close(); } }
    @Test public void learn() throws Exception {
        for (String[] z : SIZES) {
            Rob r = new Rob().open(z[1], Rob.world(Rob.kid("迪迪").set("progress", 3))); r.tap("gobtn"); Rob.wait(3200); r.shot("认新字_" + z[0]); r.tap("nextb"); Rob.wait(700); r.shot("认新字2_" + z[0]); r.close();
        }
    }
    /** 每种题都画一张 */
    @Test public void quiz() throws Exception {
        String[][] q = {{"listen", "rock"}, {"listen", "ufo"}, {"listen", "feed"}, {"py", "rock"}, {"pic", "ufo"}, {"fill", "rock"}, {"tone", "ufo"}, {"poly", "rock"}, {"fam", "rock"}, {"homo", "ufo"}, {"strk", "rock"}, {"nth", "ufo"}, {"read", ""}, {"teach", ""}, {"six", "rock"}};
        String only = System.getProperty("only", ""); for (String[] z : SIZES) {
            if (!only.isEmpty() && !only.contains(z[0])) continue; Obj k = Rob.kid("迪迪"); k.obj("settings").set("pinyin", "all"); Rob r = new Rob().open(z[1], Rob.world(k));
            for (String[] t : q) { Step s = new Step("quiz", t[0].equals("poly") ? "长" : t[0].equals("fam") ? "请" : t[0].equals("pic") ? "鱼" : t[0].equals("homo") ? "在" : "花", t[0].equals("six") ? "fill" : t[0]); s.v = t[1]; s.six = t[0].equals("six"); Sess.cur = new Sess("free", new java.util.ArrayList<>(java.util.Arrays.asList(s))); Play.step(); Rob.wait(700); r.shot("题_" + t[0] + t[1] + "_" + z[0]); }
            Step j = new Step("judge", "花"); Sess.cur = new Sess("place", new java.util.ArrayList<>(java.util.Arrays.asList(j))); Play.step(); Rob.wait(700); r.shot("题_judge_" + z[0]); r.close();
        }
    }
    /** 星空、奖章、心愿、小测验、故事、古诗、奖状 */
    static Obj rich() {
        Obj k = Rob.kid("迪迪").set("progress", 9).set("stars", 180).set("streak", 6).set("lastDone", "2026-12-22").set("hat", "hat-crown").set("paint", "paint-mint"); k.set("treasure", new java.util.ArrayList<Object>(java.util.Arrays.asList("hat-crown", "hat-cat", "stk-moon", "paint-mint", "paint-gold")));
        Obj cs = new Obj(), wr = new Obj(); int i = 0; for (Lib.Lesson L : Lib.LESSONS) if (L.idx < 10 || L.idx == 14) for (String c : L.chars) { if (L.idx == 9 && i % 2 == 0) { i++; continue; } if (L.idx == 14 && i % 3 != 0) { i++; continue; } cs.set(c, new Obj().set("l", 1 + i % 6).set("d", i % 6 == 5 ? "" : i % 9 == 0 ? "2026-12-20" : "2027-02-01").set("s", "2026-12-01").set("r", 3).set("w", 0)); if (i % 4 == 0) wr.set(c, new Obj().set("l", 2).set("r", 2).set("w", 0).set("d", "2027-01-01")); i++; }
        k.set("wishes", new java.util.ArrayList<Object>(java.util.Arrays.asList(new Obj().set("id", "w1").set("name", "看一集动画片").set("cost", 60).set("ic", "tv"), new Obj().set("id", "w2").set("name", "去公园玩").set("cost", 150).set("ic", "park"), new Obj().set("id", "w3").set("name", "买一本新书").set("cost", 300).set("ic", "book")))).set("goal", "w1"); k.set("cards", cs).set("wr", wr).set("badges", new Obj().set("first", "2026-12-01").set("s3", "2026-12-03").set("k50", "2026-12-10")); k.obj("stat").set("bestStreak", 9).set("sessions", 20); k.set("levels", new java.util.ArrayList<Object>(java.util.Arrays.asList(new Obj().set("d", "2026-11-20").set("n", 120), new Obj().set("d", "2026-12-20").set("n", 210)))); return k;
    }
    @Test public void kids() throws Exception {
        String only = System.getProperty("only", ""); for (String[] z : SIZES) {
            if (!only.isEmpty() && !only.equals(z[0])) continue; Rob r = new Rob().open(z[1], Rob.world(Rob.kid("迪迪"))); Core.useWorld(Rob.world(rich())); Core.save(); Home.show(); Rob.wait(500); r.shot("首页满_" + z[0]);
            r.tap("map"); Rob.wait(700); r.shot("星空_" + z[0]); android.widget.ScrollView s = sv(App.page); s.scrollTo(0, 1500); Rob.wait(100); r.shot("星空2_" + z[0]); s.scrollTo(0, 99999); Rob.wait(100); r.shot("星空3_" + z[0]); Sky.look("日"); Rob.wait(200); r.shot("看字_" + z[0]); App.closeModal();
            Badges.show("medals"); Rob.wait(300); r.shot("奖章_" + z[0]); r.tap("tab_friends"); Rob.wait(300); r.shot("朋友_" + z[0]); r.tap("tr_hat-cat"); Rob.wait(100); sv(App.page).scrollTo(0, 99999); Rob.wait(100); r.shot("朋友2_" + z[0]); if (!Core.S.str("hat").equals("hat-cat")) throw new AssertionError("帽子没换");
            Wish.show(); Rob.wait(300); r.shot("心愿_" + z[0]); Tests.pick(); Rob.wait(300); r.shot("小测验_" + z[0]); App.closeModal(); Cert.show("known", null); Rob.wait(300); r.shot("奖状_" + z[0]); App.closeModal();
            Lib.Story lg = Lib.STORIES.get(0); for (Lib.Story x : Lib.STORIES) if (cn.midi.renzi.core.U.join(x.lines, "").length() > cn.midi.renzi.core.U.join(lg.lines, "").length()) lg = x; StoryUi.story(lg.id, "map"); Rob.wait(500); r.shot("故事_" + z[0]); Core.set().set("asr", false); App.redraw.run(); r.tap("sok"); Rob.wait(500); r.shot("故事2_" + z[0]); StoryUi.poem(Lib.POEMS.get(0).id, "home"); Rob.wait(500); r.shot("古诗_" + z[0]); while (!StoryUi.cur.fin) { r.tap("sok"); Rob.wait(500); } Rob.wait(900); r.shot("古诗完_" + z[0]); r.tap("home"); Rob.wait(200); if (!App.screen.equals("home")) throw new AssertionError(App.screen); r.close();
        }
    }
    /** 整页（滚动区里的全部）画成一张长图 */
    static void full(String name) throws Exception { android.view.View v = sv(App.page).getChildAt(0); android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(v.getWidth() / 2, v.getHeight() / 2, android.graphics.Bitmap.Config.ARGB_8888); android.graphics.Canvas c = new android.graphics.Canvas(b); c.drawColor(0xFF0D1135); c.scale(.5f, .5f); v.draw(c); try (java.io.FileOutputStream o = new java.io.FileOutputStream(Rob.OUT + "/" + name + ".png")) { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, o); } }
    /** 家长区 10 页、弹窗、周报图片、练字纸 */
    @Test public void parent() throws Exception {
        String only = System.getProperty("only", ""); for (String[] z : SIZES) {
            if (!only.isEmpty() && !only.equals(z[0])) continue; Rob r = new Rob().open(z[1], Rob.world(Rob.kid("迪迪"))); Obj k = rich(); logs(k); Core.useWorld(Rob.world(k, Rob.kid("朵朵"))); Core.S.set("syncAt", "2026-12-01"); Core.save(); Home.show(); Rob.wait(300); r.tap("parent"); Rob.wait(300); r.shot("家长门_" + z[0]); ((android.widget.EditText) Rob.f("gate")).setText("" + Gate.ans); r.tap("gateok"); Rob.wait(300); r.shot("家长_" + z[0]);
            for (String t : new String[]{"week", "wish", "stats", "progress", "chars", "tests", "dicts", "kids", "set", "help"}) { r.tap("pt_" + t); Rob.wait(300); full("家长_" + t + "_" + z[0]); }
            Parent.edit("花"); Rob.wait(200); r.shot("家长_改字_" + z[0]); App.closeModal(); r.tap("pt_wish"); Rob.wait(200); r.tap("wadd"); Rob.wait(200); r.shot("家长_写心愿_" + z[0]); App.closeModal(); r.tap("pt_week"); Rob.wait(200); r.tap("weekimg"); Rob.wait(200); r.shot("家长_周报_" + z[0]); App.closeModal(); Parent.setProgress(30); Rob.wait(200); r.shot("家长_跳课_" + z[0]); App.closeModal();
            if (z[0].equals("横")) { save(Print.week(), "周报图片"); java.util.List<String> cs = U.chars("花日月水火姓校山石"); save(Print.sheet(cs, 0, 1, "这周答错的字"), "练字纸"); } r.close();
        }
    }
    static void save(android.graphics.Bitmap b, String n) throws Exception { try (java.io.FileOutputStream o = new java.io.FileOutputStream(Rob.OUT + "/" + n + ".png")) { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, o); } }
    static java.util.List<Object> l(Object... o) { return new java.util.ArrayList<>(java.util.Arrays.asList(o)); }
    static void logs(Obj k) {
        Obj lg = new Obj(); for (int i = 0; i < 60; i++) { if (i % 6 == 4) continue; String d = U.addDays("2026-12-23", -i); lg.set(d, new Obj().set("a", 12 + i * 7 % 30).set("ok", 9 + i * 7 % 24).set("n", i % 4).set("s", 500 + i * 13 % 300).set("x", 1)); } lg.obj("2026-12-22").set("wc", new Obj().set("石", l(3, "see", "右")).set("手", l(2, "write", "")).set("人", l(1, "see", "入")).set("鱼", l(1, "sound", ""))); k.set("log", lg).set("wcSince", "2026-11-01");
        k.set("tests", l(new Obj().set("d", "2026-12-20").set("k", "g1").set("n", 20).set("ok", 14).set("wrong", "花鸟鱼虫飞").set("known", 3), new Obj().set("d", "2026-12-10").set("k", "learned").set("n", 15).set("ok", 15).set("wrong", "").set("known", 0)));
        k.set("dicts", l(new Obj().set("d", "2026-12-21").set("s", "daily").set("n", 6).set("ok", 4).set("wrong", "手火").set("cs", "手火日月").set("peek", 1).set("py", 1).set("pyok", 1), new Obj().set("d", "2026-12-15").set("s", "lesson").set("n", 8).set("ok", 8).set("wrong", ""))); k.obj("cards").obj("日").set("w", 4); k.obj("cards").obj("火").set("w", 7);
        k.set("redeems", l(new Obj().set("name", "吃一个冰淇淋").set("ic", "ice").set("cost", 80).set("d", "2026-12-22"), new Obj().set("name", "看 20 分钟动画").set("ic", "tv").set("cost", 50).set("d", "2026-12-10").set("done", "2026-12-11"))).set("spent", 130).set("stars", 310); k.obj("wr").set("手", new Obj().set("l", 0).set("r", 1).set("w", 2).set("d", "2026-12-24"));
    }
    static android.widget.ScrollView sv(android.view.View v) { if (v instanceof android.widget.ScrollView) return (android.widget.ScrollView) v; if (v instanceof android.view.ViewGroup) for (int i = 0; i < ((android.view.ViewGroup) v).getChildCount(); i++) { android.widget.ScrollView s = sv(((android.view.ViewGroup) v).getChildAt(i)); if (s != null) return s; } return null; }
}
