package cn.midi.renzi.ui;

import android.view.View;
import android.view.ViewGroup;

/** 一行字写完一个控件的样子，省得每个画面都写一大段。单位都是 dp。
 *  自己的大小：w120 h60 w50%（宽占几成） w*（撑满） mnw mxw mnh mxh f1（占剩下的） ar1.5（宽高比） m8 m8,16 mt mb ml mr sc/ss/se/sx（自己怎么对齐） at30,40（在叠放里的百分比位置）
 *  排列：row col wrap grid3 over · g10 间距 · ic is ie ix 交叉方向 · jc js je jb 主方向 · p10 p10,20 pt pb pl pr
 *  样子：bg#色 bg#上>#下 r16 圆角 b2#色 边 d2#色 虚线边 sh6#色 底下的厚度 glow30#色 光 ring8#色 外圈
 *  文字：f20 字号 fw8 粗细 c#色 lh1.3 行高 tc 居中 ls2 字距 one 一行 em#色 <em> 的颜色 sm16#色 <small> 的大小和颜色 tsh2#色 字的影子 */
final class St {
    private St() { }
    static Box.Lp lp(View v) { ViewGroup.LayoutParams p = v.getLayoutParams(); if (p instanceof Box.Lp) return (Box.Lp) p; Box.Lp n = new Box.Lp(); if (p != null) { n.width = p.width; n.height = p.height; } v.setLayoutParams(n); return n; }
    static Bg bg(View v) { if (v.getBackground() instanceof Bg) return (Bg) v.getBackground(); Bg b = new Bg(); v.setBackground(b); return b; }
    static float f(String s) { return Float.parseFloat(s); }
    static <T extends View> T apply(T v, String style) {
        Box.Lp p = lp(v); Box b = v instanceof Box ? (Box) v : null; Txt t = v instanceof Txt ? (Txt) v : null; boolean text = false;
        for (String s : style.split(" ")) {
            if (s.isEmpty()) continue; char c = s.charAt(0); int h = s.indexOf('#'); boolean num = s.length() > 1 && (Character.isDigit(s.charAt(1)) || s.charAt(1) == '.' || s.charAt(1) == '-');
            try {
                switch (s) {
                    case "row": b.dir = Box.ROW; if (b.ai == 'x') b.ai = 'c'; continue; case "col": b.dir = Box.COL; continue; case "wrap": b.dir = Box.WRAP; if (b.ai == 'x') b.ai = 'c'; continue; case "over": b.dir = Box.OVER; continue;
                    case "ic": case "is": case "ie": case "ix": b.ai = s.charAt(1); continue; case "jc": case "js": case "je": case "jb": case "ja": b.jc = s.charAt(1); continue;
                    case "sc": case "ss": case "se": case "sx": p.self = s.charAt(1); continue; case "w*": p.width = -1; continue; case "h*": p.height = -1; continue; case "noshr": p.shrink = false; continue;
                    case "one": t.one(); continue; case "tc": t.center(); continue; case "tl": t.left(); continue; case "kai": continue;
                }
                if (h > 0) {
                    String k = s.substring(0, h), col = s.substring(h); int i = 0; while (i < k.length() && !Character.isDigit(k.charAt(i))) i++; float n = i < k.length() ? Ui.px(f(k.substring(i))) : 0; k = k.substring(0, i);
                    switch (k) {
                        case "bg": { int g = col.indexOf('>'); Bg x = bg(v); if (g < 0) x.fill(Ui.color(col)); else x.fill(Ui.color(col.substring(0, g)), Ui.color(col.substring(g + 1))); continue; }
                        case "b": case "d": bg(v).border(n, Ui.color(col), k.equals("d")); continue; case "sh": bg(v).shadow(n, Ui.color(col)); continue; case "glow": bg(v).glow(n, Ui.color(col)); continue; case "ring": bg(v).ring(n, Ui.color(col)); continue;
                        case "c": t.setTextColor(Ui.color(col)); continue; case "em": t.em = Ui.color(col); continue; case "sm": t.smallC = Ui.color(col); if (n > 0) t.smallPx = n; continue; case "tsh": t.setShadowLayer(.01f, 0, n, Ui.color(col)); continue;
                    }
                }
                if (s.startsWith("grid")) { b.dir = Box.GRID; b.cols = Integer.parseInt(s.substring(4)); continue; }
                if (s.startsWith("at")) { int k = s.indexOf(','); p.ax = f(s.substring(2, k)) / 100; p.ay = f(s.substring(k + 1)) / 100; continue; }
                if (s.startsWith("ar")) { p.ratio = f(s.substring(2)); continue; }
                if (s.startsWith("mnw")) { p.minW = Ui.px(f(s.substring(3))); continue; } if (s.startsWith("mxw")) { p.maxW = Ui.px(f(s.substring(3))); continue; } if (s.startsWith("mnh")) { p.minH = Ui.px(f(s.substring(3))); continue; } if (s.startsWith("mxh")) { p.maxH = Ui.px(f(s.substring(3))); continue; }
                if (s.startsWith("fw")) { t.setTypeface(Ui.face(Integer.parseInt(s.substring(2)))); continue; } if (s.startsWith("lh")) { t.lh = f(s.substring(2)); continue; } if (s.startsWith("ls")) { t.spacing(f(s.substring(2))); continue; }
                if (c == 'w' && s.endsWith("%")) { p.pct = f(s.substring(1, s.length() - 1)) / 100; continue; }
                if (c == 'w' && num) { p.width = Ui.px(f(s.substring(1))); continue; } if (c == 'h' && num) { p.height = Ui.px(f(s.substring(1))); continue; }
                if (c == 'f' && num) { if (t != null && f(s.substring(1)) > 9) t.size(f(s.substring(1))); else if (f(s.substring(1)) <= 9) p.grow = f(s.substring(1)); continue; }
                if (c == 'g' && num) { int k = s.indexOf(','); b.gap = Ui.px(f(k < 0 ? s.substring(1) : s.substring(k + 1))); b.rgap = k < 0 ? b.gap : Ui.px(f(s.substring(1, k))); continue; }
                if (c == 'r' && num) { bg(v).radius(Ui.px(f(s.substring(1)))); continue; }
                if (c == 'p' || c == 'm') {
                    char q = s.charAt(1); int l = c == 'p' ? v.getPaddingLeft() : p.leftMargin, tt = c == 'p' ? v.getPaddingTop() : p.topMargin, r = c == 'p' ? v.getPaddingRight() : p.rightMargin, bb = c == 'p' ? v.getPaddingBottom() : p.bottomMargin;
                    if (q == 't') tt = Ui.px(f(s.substring(2))); else if (q == 'b') bb = Ui.px(f(s.substring(2))); else if (q == 'l') l = Ui.px(f(s.substring(2))); else if (q == 'r') r = Ui.px(f(s.substring(2)));
                    else { int k = s.indexOf(','); tt = bb = Ui.px(f(k < 0 ? s.substring(1) : s.substring(1, k))); l = r = k < 0 ? tt : Ui.px(f(s.substring(k + 1))); }
                    if (c == 'p') v.setPadding(l, tt, r, bb); else p.setMargins(l, tt, r, bb); continue;
                }
                throw new IllegalArgumentException();
            } catch (RuntimeException e) { throw new IllegalArgumentException("看不懂的样式：" + s + "（" + style + "）", e); }
        }
        return v;
    }
}
