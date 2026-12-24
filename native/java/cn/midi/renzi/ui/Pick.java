package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import java.util.List;

/** 大人用的选项：点一下弹出一张单子，选中的打勾。代替网页的下拉框。 */
final class Pick {
    private Pick() { }
    interface On { void pick(int i); }
    /** 显示现在选的是什么，点了弹出单子 */
    static Box field(final String title, final List<String> opts, final int cur, final On on) {
        String now = cur >= 0 && cur < opts.size() ? opts.get(cur) : "请选择"; Box b = row("g8 jb bg#0B0F30 b2#313A78 r12 p10,12 mnh48", text(now, "f17 f1"), text("▾", "f17 c#AAB3E0")); return say(Ui.on(b, () -> open(title, opts, cur, on)), title + "：" + now);
    }
    static void open(String title, List<String> opts, int cur, final On on) {
        Box l = col("g6"); View sel = null;
        for (int i = 0; i < opts.size(); i++) { final int k = i; Box b = row("g8 jb r12 p10,14 mnh48 " + (i == cur ? "bg#313A78 b2#FFD54A" : "bg#FFFFFF0F"), text(opts.get(i), "f17 f1"), i == cur ? text("✓", "f18 fw9 c#FFD54A") : null); say(Ui.on(b, () -> { App.closeModal(); on.pick(k); }), opts.get(i)); l.addView(b); if (i == cur) sel = b; }
        App.modal(false, text(title, "f22 fw8"), l, btn("ghost", "取消", App::closeModal)); if (sel != null) { final View s = sel; s.post(() -> { android.graphics.Rect r = new android.graphics.Rect(0, 0, s.getWidth(), px(260)); s.requestRectangleOnScreen(r, true); }); }
    }
}
