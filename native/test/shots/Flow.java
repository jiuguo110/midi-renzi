package cn.midi.renzi.ui;

import cn.midi.renzi.core.*;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** 一天的任务从头点到尾。 */
@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Flow {
    static Obj learned(int upto, int lv) { Obj k = Rob.kid("迪迪").set("progress", upto); for (int i = 0; i <= upto; i++) for (String c : Lib.LESSONS.get(i).chars) k.sub("cards").put(c, new Obj().set("l", lv).set("d", "2026-12-23").set("s", "2026-12-20").set("r", 3).set("w", 0)); return k; }
    private void days(String size, String name, int prog, int n, double bad) throws Exception {
        Rob r = new Rob().open(size, Rob.world(Rob.kid("迪迪"))); if (prog > 0) { Core.useWorld(Rob.world(learned(prog, 3))); Core.save(); App.clear(); Home.show(); Rob.wait(200); }
        java.util.TreeMap<String, Integer> ov = new java.util.TreeMap<>(); for (int d = 0; d < n; d++) {
            U.fixed += 864e5; Rest.reset(); App.clear(); Home.show(); Rob.wait(400); Auto a = new Auto(r, bad); a.shots = d == 0 ? name : null; StringBuilder why = new StringBuilder(); for (int g = 0; g < 20 /* 答错多了米迪会说“休息一下”回首页，一天歇五六次也正常 */ && !App.screen.equals("done"); g++) { int b = a.steps; r.tap("gobtn"); Rob.wait(3200); why.append(App.screen).append(Sess.cur == null ? " 没有任务" : " " + Sess.cur.mode + " " + Sess.cur.steps.size() + " 步"); a.run(); why.append("，做了 ").append(a.steps - b).append("；"); } Assert.assertEquals("第 " + (d + 1) + " 天没做完：" + why + Json.write(Core.S.sub("log").obj(U.today())), "done", App.screen); Rob.wait(700); if (d == 0) r.shot(name + "_完成"); Assert.assertEquals(U.today(), Core.S.str("lastDone")); int st = Core.S.i("streak"); Assert.assertEquals(d + 1, st);
            r.tap("chest"); Rob.wait(900); if (d == 0) r.shot(name + "_宝箱"); r.tap("home"); Assert.assertEquals("home", App.screen); System.out.println(name + " 第 " + (d + 1) + " 天：" + a.steps + " 步 " + a.seen + " 星星 " + Core.S.i("stars") + " 认识 " + Core.knownCount()); for (java.util.Map.Entry<String, Integer> e : a.over.entrySet()) ov.merge(e.getKey(), e.getValue(), Math::max);
        }
        r.close(); System.out.println(name + " 要上下拖才看得全：" + ov); if (size.contains("land") || size.equals(Rob.TALL)) Assert.assertTrue("平板上要拖：" + ov, ov.isEmpty());
    }
    @Test public void fresh() throws Exception { days(Rob.LAND, "新孩子横", 0, 3, .1); }
    @Test public void mid() throws Exception { days(Rob.TALL, "学过竖", 40, 3, .25); }
    @Test public void midLand() throws Exception { days(Rob.LAND, "学过横", 60, 3, .25); }
    @Test public void midDock() throws Exception { days(Rob.DOCK, "学过任务栏", 60, 3, .25); }
    @Test public void phone() throws Exception { days(Rob.PHONE, "手机", 90, 2, .3); }
}
