package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

/** 页面最上面一条：回去、标题、右边一块。 */
final class Top {
    private Top() { }
    static Box bar(String title, String sub, View right, Runnable back) {
        float h = phone ? 48 : 60; View b = id(on(say(row("jc noshr w" + n(h) + " h" + n(h) + " r" + n(h) + " bg#232A6E b3#3B44A0", pic(Art.HOME, "w" + n(h * .46)).tint(0xFF9AA3E0)), "回去"), back), "quit");
        return row("g" + (phone ? 8 : 14), b, col("f1", text(title, "f" + n(sub == null ? clamp(24, W * .05, 36) : clamp(20, W * .046, 28)) + " fw9 one"), sub == null ? null : text(sub, "f14 c#9AA3E0 one")), right);
    }
    static View pill(String ic, String t) { return row("g6 noshr r99 bg#232A6E b3#3B44A0 p6,16 pl10", Art.pic(ic, "w" + (phone ? 22 : 28)), text(t, "f" + (phone ? 18 : 24) + " fw9 one")); }
    /** 能上下拖的一整页：头不动，内容最宽 mxw */
    private static android.widget.ScrollView sv;
    static int scrollY() { return sv == null ? 0 : sv.getScrollY(); }
    static void scrollTo(final int y) { final android.widget.ScrollView s = sv; if (s != null) s.post(() -> s.scrollTo(0, y)); }
    static Box page(Box bar, int mxw, View... kids) { Box in = col("ix g14 p14,0 pb24 mxw" + mxw + " sc w*", kids); return St.apply(col("ix p" + (land && H <= 760 ? 10 : 14) + "," + (phone ? 14 : 18) + " pb0", bar, sv = scroll(col("ic", in), "f1")), "w* h*"); }
}
