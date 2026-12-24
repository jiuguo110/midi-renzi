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
}
