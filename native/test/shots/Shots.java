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
}
