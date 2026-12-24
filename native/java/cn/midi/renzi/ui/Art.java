package cn.midi.renzi.ui;

import android.graphics.Canvas;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Lib;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** 所有矢量图：从 assets/n/art.txt 读（由 tools/build_native_art.js 从网页版的图导出）。 */
final class Art {
    private Art() { }
    private static final Map<String, String> M = new HashMap<>();
    static void load(Lib.Opener op) throws IOException { if (!M.isEmpty()) return; for (String l : new String(Lib.readAll(op.open("art.txt")), Lib.UTF8).split("\n")) { int t = l.indexOf('\t'); if (t > 0) M.put(l.substring(0, t), l.substring(t + 1)); } }
    static String s(String k) { String v = M.get(k); if (v == null) throw new IllegalArgumentException("没有这张图：" + k); return v; }
    static boolean has(String k) { return M.containsKey(k); }
    static Pic pic(String k, String style) { return Ui.pic(s(k), style); }

    static final String NEXT = "<svg viewBox=\"0 0 24 24\"><path d=\"M5 12h12M12 6l6 6-6 6\" fill=\"none\" stroke=\"#fff\" stroke-width=\"3.2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>";
    static final String HOME = "<svg viewBox=\"0 0 24 24\"><path d=\"M3 11l9-7 9 7v9h-6v-6H9v6H3z\" fill=\"currentColor\"/></svg>";

    /** 米迪：会浮、会眨眼，戴着现在的帽子 */
    static class Midi extends Pic {
        private Svg hat, cap; String mood;
        Midi(String mood) { super(Ui.ctx, s("midi." + mood)); this.mood = mood; hat(); blinks(); }
        void hat() { String h = Core.S == null ? "" : Core.S.str("hat"); hat = h.isEmpty() || !has("t." + h) ? null : Svg.of(s("t." + h), -1); invalidate(); }
        /** 小老师的博士帽，换表情就摘掉 */
        void cap(String svg) { cap = Svg.of(svg, -1); invalidate(); }
        void mood(String m) { cap = null; if (!m.equals(mood)) { mood = m; set(s("midi." + m)); } hat(); }
        @Override protected void onDraw(Canvas c) { super.onDraw(c); if (hat != null) { float w = getWidth(), h = getHeight(), hw = w * .44f; c.save(); c.translate(w * .28f, -h * .06f); hat.draw(c, hw, hw * hat.vh / hat.vw, null); c.restore(); } if (cap != null) { float w = getWidth(), hw = w * .56f; c.save(); c.translate(w * .22f, -getHeight() * .08f); cap.draw(c, hw, hw * cap.vh / cap.vw, null); c.restore(); } }
    }
    static Midi midi(String mood, String style) { Midi m = St.apply(new Midi(mood), style); return Ui.bob(m); }
}
