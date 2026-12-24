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
    static android.widget.ScrollView sv(android.view.View v) { if (v instanceof android.widget.ScrollView) return (android.widget.ScrollView) v; if (v instanceof android.view.ViewGroup) for (int i = 0; i < ((android.view.ViewGroup) v).getChildCount(); i++) { android.widget.ScrollView s = sv(((android.view.ViewGroup) v).getChildAt(i)); if (s != null) return s; } return null; }
}
