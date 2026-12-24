package cn.midi.renzi.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import cn.midi.renzi.MainActivity;
import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Json;
import cn.midi.renzi.core.Obj;
import cn.midi.renzi.core.U;

import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.TimeUnit;

/** 在电脑上跑原生画面（Robolectric + 真的 Skia）：截图、点按钮，不用模拟器。 */
class Rob {
    static final String OUT = System.getProperty("shots", "/tmp/shots"); ActivityController<MainActivity> c; Activity a;
    /** 平板横屏、带任务栏的平板横屏、平板竖屏、手机竖屏、小手机 */
    static final String LAND = "w1137dp-h703dp-land-xhdpi", DOCK = "w1280dp-h740dp-land-xhdpi", TALL = "w712dp-h1130dp-port-xhdpi", PHONE = "w390dp-h844dp-port-xhdpi", SMALL = "w360dp-h640dp-port-xhdpi";
    static Rob ME;
    Rob open(String size, Obj save) { ME = this;
        RuntimeEnvironment.setQualifiers("+" + size); U.fixed = java.util.Date.UTC(126, 11, 23, 18, 0, 0);
        RuntimeEnvironment.getApplication().getSharedPreferences("midi", 0).edit().putString("state", save == null ? "" : Json.write(save)).commit(); c = Robolectric.buildActivity(MainActivity.class).setup(); a = c.get(); wait(100); Voice.status = "ok"; return this;
    }
    void close() { c.pause().stop().destroy(); }
    static void wait(int ms) { ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS); }
    void shot(String name) throws Exception {
        if (!name.startsWith("特效")) App.fx.clear(); View v = App.root; Bitmap b = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888); v.draw(new Canvas(b)); File d = new File(OUT); d.mkdirs(); int w = b.getWidth() / 2, h = b.getHeight() / 2; Bitmap s = Bitmap.createScaledBitmap(b, w, h, true); try (FileOutputStream o = new FileOutputStream(new File(d, name + ".png"))) { s.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }
    static View f(String tag) { View v = App.root.findViewWithTag(tag); if (v == null) { try { ME.shot("失败_" + tag); } catch (Exception e) { /* 截不了就算了 */ } throw new AssertionError("画面上没有 " + tag); } return v; }
    void tap(String tag) { tap(f(tag)); }
    void tap(View v) { wait(320); if (!v.performClick()) throw new AssertionError("点不动"); wait(50); }
    static Obj kid(String name) { Obj k = Core.fresh(); k.set("name", name).set("onboarded", true).set("wcSince", "2026-01-01").set("syncAt", "2026-12-20"); return k; }
    static Obj world(Obj... ks) { java.util.List<Object> l = new java.util.ArrayList<>(); for (Obj k : ks) l.add(k); return new Obj().set("v", 2).set("cur", 0).set("kids", l); }
}
