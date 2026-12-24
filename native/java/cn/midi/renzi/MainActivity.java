package cn.midi.renzi;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.WindowManager;

import cn.midi.renzi.ui.App;
import cn.midi.renzi.ui.Ears;
import cn.midi.renzi.ui.Sfx;
import cn.midi.renzi.ui.Store;
import cn.midi.renzi.ui.Voice;

/** 米迪认字（安卓原生版）。画面都在 ui 包里，这里只接系统的事：打开、切后台、返回键、权限、选文件。
 *  类名和网页版一样，升级后桌面图标和“打开”都还指到这里。 */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(null); getWindow().setStatusBarColor(0xFF0D1135); getWindow().setNavigationBarColor(0xFF0D1135); getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        try { App.start(this); } catch (java.io.IOException e) { throw new RuntimeException(e); }
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) try { Class.forName("cn.midi.renzi.ui.Bridge").getMethod("start").invoke(null); } catch (ReflectiveOperationException e) { /* 测试接口只在调试包里有 */ }
    }
    @Override protected void onResume() { super.onResume(); getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); App.resume(); }   // 用的时候屏幕不自己灭
    @Override protected void onPause() { super.onPause(); getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); App.pause(); }
    /** 只开一个米迪：再次打开时回到已经开着的这一个 */
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); }
    @Override public void onBackPressed() { if (!App.back()) super.onBackPressed(); }
    @Override protected void onActivityResult(int q, int r, Intent d) { super.onActivityResult(q, r, d); Store.result(q, r, d); }
    @Override public void onRequestPermissionsResult(int q, String[] p, int[] r) { super.onRequestPermissionsResult(q, p, r); if (q == 7) Ears.permission(r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED); }
    @Override protected void onDestroy() { Voice.release(); Ears.release(); Sfx.release(); super.onDestroy(); }
}
