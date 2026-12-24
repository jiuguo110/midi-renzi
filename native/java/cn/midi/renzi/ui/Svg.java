package cn.midi.renzi.ui;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 画网页版里那些矢量图（米迪、外星朋友、奖章、图标）。只认得这个项目用到的写法。 */
public final class Svg {
    /** 会动的部件（眼睛、嘴巴、宝箱盖）：画到带 class 的部件时先问一下要怎么变 */
    public interface Mover { void move(String cls, Canvas c); }
    static final class Node { Path path; Paint fill, stroke; float[] grad; Node[] kids; Matrix m; String cls, text; float tx, ty; float op = 1; int fa, sa; }
    float vx, vy, vw = 24, vh = 24; Node root; private final Map<String, String[]> defs = new HashMap<>(); private final int cur; private static final Map<String, Svg> CACHE = new HashMap<>();

    public static Svg of(String src, int currentColor) {
        String k = currentColor + src; Svg s = CACHE.get(k); if (s == null) { if (CACHE.size() > 160) CACHE.clear(); s = new Svg(src, currentColor); CACHE.put(k, s); } return s;
    }

    /* ---------- 读 ---------- */
    private final String src; private int pos;
    private Svg(String src, int cur) { this.src = src; this.cur = cur; root = new Node(); List<Node> l = new ArrayList<>(); readInto(l, new HashMap<String, String>(), 1); root.kids = l.toArray(new Node[0]); }
    private static Map<String, String> attrs(String t) {
        Map<String, String> m = new HashMap<>(); int i = 0;
        while (true) { int e = t.indexOf("=\"", i); if (e < 0) return m; int s = e - 1; while (s >= 0 && t.charAt(s) > ' ') s--; int q = t.indexOf('"', e + 2); String k = t.substring(s + 1, e), v = t.substring(e + 2, q); if (k.equals("style")) { for (String x : v.split(";")) { int c = x.indexOf(':'); if (c > 0) m.put(x.substring(0, c).trim(), x.substring(c + 1).trim()); } } else m.put(k, v); i = q + 1; }
    }
    private static final String[] INHERIT = {"fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "stroke-dasharray", "fill-opacity", "stroke-opacity", "font-size", "font-weight", "text-anchor"};
    private String[] gradOpen; private List<String> stops;
    private void readInto(List<Node> out, Map<String, String> up, float op) {
        while (true) {
            int a = src.indexOf('<', pos); if (a < 0) return; int b = src.indexOf('>', a); String t = src.substring(a + 1, b); pos = b + 1; if (t.charAt(0) == '/') { if (t.endsWith("Gradient")) { defs.put(gradOpen[0], stops.toArray(new String[0])); continue; } if (t.equals("defs") || t.equals("text")) continue; return; }
            boolean self = t.endsWith("/"); if (self) t = t.substring(0, t.length() - 1); int sp = 0; while (sp < t.length() && t.charAt(sp) > ' ') sp++; String tag = t.substring(0, sp); Map<String, String> at = attrs(t.substring(sp) + " ");
            if (tag.equals("defs")) continue;
            if (tag.endsWith("Gradient")) { stops = new ArrayList<>(); gradOpen = new String[]{at.get("id")}; stops.add(tag.charAt(0) + "," + g(at, "x1", "0") + "," + g(at, "y1", "0") + "," + g(at, "x2", "1") + "," + g(at, "y2", "0") + "," + g(at, "cx", "50%") + "," + g(at, "cy", "50%") + "," + g(at, "r", "50%")); continue; }
            if (tag.equals("stop")) { stops.add(g(at, "offset", "0") + "," + g(at, "stop-color", "#000") + "," + g(at, "stop-opacity", "1")); continue; }
            Map<String, String> in = new HashMap<>(); for (String k : INHERIT) { String v = at.containsKey(k) ? at.get(k) : up.get(k); if (v != null) in.put(k, v); }
            if (tag.equals("svg")) { String vb = at.get("viewBox"); if (vb != null) { float[] f = nums(vb); vx = f[0]; vy = f[1]; vw = f[2]; vh = f[3]; } if (!self) readInto(out, in, op); continue; }
            Node n = new Node(); n.cls = at.get("class"); n.op = op * fl(at, "opacity", 1); if (at.containsKey("transform")) n.m = matrix(at.get("transform"));
            if (tag.equals("g")) { if (!self) { List<Node> l = new ArrayList<>(); float o = n.op; n.op = 1; readInto(l, in, o); n.kids = l.toArray(new Node[0]); } out.add(n); continue; }
            if (tag.equals("text")) { int e = src.indexOf('<', pos); n.text = src.substring(pos, e).replace("&amp;", "&"); pos = e; n.tx = fl(at, "x", 0); n.ty = fl(at, "y", 0); }
            else { n.path = shape(tag, at); if (n.path == null) { if (!self) readInto(new ArrayList<Node>(), in, op); continue; } }
            style(n, in); out.add(n);
        }
    }
    private static String g(Map<String, String> m, String k, String d) { String v = m.get(k); return v == null ? d : v; }
    private static float fl(Map<String, String> m, String k, float d) { String v = m.get(k); return v == null ? d : pct(v); }
    private static float pct(String v) { v = v.trim(); return v.endsWith("%") ? Float.parseFloat(v.substring(0, v.length() - 1)) / 100 : v.endsWith("px") ? Float.parseFloat(v.substring(0, v.length() - 2)) : Float.parseFloat(v); }
    private int col(String s) {
        if (s.equals("currentColor")) return cur; if (s.equals("white")) return -1; if (s.startsWith("rgba(")) { String[] a = s.substring(5, s.length() - 1).split(","); return (int) (Float.parseFloat(a[3].trim()) * 255) << 24 | Integer.parseInt(a[0].trim()) << 16 | Integer.parseInt(a[1].trim()) << 8 | Integer.parseInt(a[2].trim()); } return Ui.color(s);
    }
    private void style(Node n, Map<String, String> a) {
        String f = g(a, "fill", "#000"), s = g(a, "stroke", "none");
        if (!f.equals("none")) {
            n.fill = new Paint(Paint.ANTI_ALIAS_FLAG); float o = n.op * fl(a, "fill-opacity", 1);
            if (f.startsWith("url(#")) { shader(n, defs.get(f.substring(5, f.length() - 1)), n.fill); n.fill.setAlpha(Math.round(255 * o)); } else { int c = col(f); n.fill.setColor(c); n.fill.setAlpha(Math.round((c >>> 24) * o)); }
            if (n.text != null) { n.fill.setTextSize(fl(a, "font-size", 16)); int w = a.containsKey("font-weight") ? (int) Float.parseFloat(a.get("font-weight").replace("bold", "700")) : 400; n.fill.setTypeface(Ui.face(Math.max(1, Math.min(9, w / 100)))); String an = g(a, "text-anchor", "start"); n.fill.setTextAlign(an.equals("middle") ? Paint.Align.CENTER : an.equals("end") ? Paint.Align.RIGHT : Paint.Align.LEFT); }
        }
        if (!s.equals("none")) {
            Paint p = n.stroke = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.STROKE); int c = col(s); p.setColor(c); p.setAlpha(Math.round((c >>> 24) * n.op * fl(a, "stroke-opacity", 1))); p.setStrokeWidth(fl(a, "stroke-width", 1)); p.setStrokeMiter(4);
            if ("round".equals(a.get("stroke-linecap"))) p.setStrokeCap(Paint.Cap.ROUND); if ("round".equals(a.get("stroke-linejoin"))) p.setStrokeJoin(Paint.Join.ROUND);
            String d = a.get("stroke-dasharray"); if (d != null) { float[] q = nums(d); if (q.length == 1) q = new float[]{q[0], q[0]}; p.setPathEffect(new DashPathEffect(q, 0)); }
        }
    }
    private void shader(Node n, String[] d, Paint p) {
        if (d == null || n.path == null) return; String[] h = d[0].split(","); int k = d.length - 1; int[] c = new int[k]; float[] o = new float[k]; for (int i = 0; i < k; i++) { String[] s = d[i + 1].split(","); int x = col(s[1]); c[i] = Ui.alpha(x, Float.parseFloat(s[2])); o[i] = pct(s[0]); }
        Shader s = h[0].equals("l") ? new LinearGradient(pct(h[1]), pct(h[2]), pct(h[3]), pct(h[4]), c, o, Shader.TileMode.CLAMP) : new RadialGradient(pct(h[5]), pct(h[6]), pct(h[7]), c, o, Shader.TileMode.CLAMP);
        RectF b = new RectF(); n.path.computeBounds(b, true); Matrix m = new Matrix(); m.setScale(b.width(), b.height()); m.postTranslate(b.left, b.top); s.setLocalMatrix(m); p.setShader(s);
    }
    static float[] nums(String s) {
        List<Float> o = new ArrayList<>(); int i = 0, n = s.length();
        while (i < n) { char c = s.charAt(i); if (!(c >= '0' && c <= '9' || c == '-' || c == '.' || c == '+')) { i++; continue; } int j = i + 1; boolean dot = c == '.'; while (j < n) { char d = s.charAt(j); if (d >= '0' && d <= '9') j++; else if (d == '.' && !dot) { dot = true; j++; } else if ((d == 'e' || d == 'E') && j + 1 < n) j += 2; else break; } o.add(Float.parseFloat(s.substring(i, j))); i = j; }
        float[] f = new float[o.size()]; for (i = 0; i < f.length; i++) f[i] = o.get(i); return f;
    }
    static Matrix matrix(String t) {
        Matrix m = new Matrix(); int i = 0; while (true) { int a = t.indexOf('(', i); if (a < 0) return m; int b = t.indexOf(')', a); String k = t.substring(i, a).replace(",", "").trim(); float[] v = nums(t.substring(a + 1, b)); if (k.equals("translate")) m.preTranslate(v[0], v.length > 1 ? v[1] : 0); else if (k.equals("scale")) m.preScale(v[0], v.length > 1 ? v[1] : v[0]); else if (k.equals("rotate")) { if (v.length > 2) m.preRotate(v[0], v[1], v[2]); else m.preRotate(v[0]); } i = b + 1; }
    }
    private static Path shape(String tag, Map<String, String> a) {
        Path p = new Path();
        switch (tag) {
            case "path": return path(g(a, "d", ""));
            case "circle": p.addCircle(fl(a, "cx", 0), fl(a, "cy", 0), fl(a, "r", 0), Path.Direction.CW); return p;
            case "ellipse": { float x = fl(a, "cx", 0), y = fl(a, "cy", 0), rx = fl(a, "rx", 0), ry = fl(a, "ry", 0); p.addOval(new RectF(x - rx, y - ry, x + rx, y + ry), Path.Direction.CW); return p; }
            case "rect": { float x = fl(a, "x", 0), y = fl(a, "y", 0), w = fl(a, "width", 0), h = fl(a, "height", 0), rx = fl(a, "rx", fl(a, "ry", 0)), ry = fl(a, "ry", rx); rx = Math.min(rx, w / 2); ry = Math.min(ry, h / 2); p.addRoundRect(new RectF(x, y, x + w, y + h), rx, ry, Path.Direction.CW); return p; }
            case "line": p.moveTo(fl(a, "x1", 0), fl(a, "y1", 0)); p.lineTo(fl(a, "x2", 0), fl(a, "y2", 0)); return p;
            case "polyline": case "polygon": { float[] v = nums(g(a, "points", "")); for (int i = 0; i + 1 < v.length; i += 2) if (i == 0) p.moveTo(v[0], v[1]); else p.lineTo(v[i], v[i + 1]); if (tag.equals("polygon")) p.close(); return p; }
            default: return null;
        }
    }
    /** 路径的 d 属性 → Path */
    public static Path path(String d) {
        Path p = new Path(); float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0; char last = 0; int i = 0, n = d.length();
        while (i < n) {
            char c = d.charAt(i); if (!Character.isLetter(c)) { i++; continue; } int j = i + 1; while (j < n && (!Character.isLetter(d.charAt(j)) || d.charAt(j) == 'e')) j++; char C = Character.toUpperCase(c); boolean r = c != C; String seg = d.substring(i + 1, j); float[] v = C == 'A' ? arcNums(seg) : nums(seg); i = j;
            if (C == 'Z') { p.close(); x = sx; y = sy; last = 'Z'; continue; }
            int k = 0; do {
                float ox = r ? x : 0, oy = r ? y : 0;
                switch (C) {
                    case 'M': if (k == 0) { x = ox + v[k]; y = oy + v[k + 1]; p.moveTo(x, y); sx = x; sy = y; } else { x = ox + v[k]; y = oy + v[k + 1]; p.lineTo(x, y); } k += 2; break;
                    case 'L': x = ox + v[k]; y = oy + v[k + 1]; p.lineTo(x, y); k += 2; break; case 'H': x = ox + v[k++]; p.lineTo(x, y); break; case 'V': y = oy + v[k++]; p.lineTo(x, y); break;
                    case 'C': p.cubicTo(ox + v[k], oy + v[k + 1], cx = ox + v[k + 2], cy = oy + v[k + 3], x = ox + v[k + 4], y = oy + v[k + 5]); k += 6; break;
                    case 'S': { float ax = last == 'C' || last == 'S' ? 2 * x - cx : x, ay = last == 'C' || last == 'S' ? 2 * y - cy : y; p.cubicTo(ax, ay, cx = ox + v[k], cy = oy + v[k + 1], x = ox + v[k + 2], y = oy + v[k + 3]); k += 4; break; }
                    case 'Q': p.quadTo(cx = ox + v[k], cy = oy + v[k + 1], x = ox + v[k + 2], y = oy + v[k + 3]); k += 4; break;
                    case 'T': { cx = last == 'Q' || last == 'T' ? 2 * x - cx : x; cy = last == 'Q' || last == 'T' ? 2 * y - cy : y; p.quadTo(cx, cy, x = ox + v[k], y = oy + v[k + 1]); k += 2; break; }
                    case 'A': arc(p, x, y, v[k], v[k + 1], v[k + 2], v[k + 3] != 0, v[k + 4] != 0, ox + v[k + 5], oy + v[k + 6]); x = ox + v[k + 5]; y = oy + v[k + 6]; k += 7; break;
                    default: k = v.length;
                }
                last = C;
            } while (k < v.length);
        }
        return p;
    }
    /** 圆弧里两个 0/1 标记常常和后面的数粘在一起写（“0 014 0”） */
    private static float[] arcNums(String s) {
        List<Float> o = new ArrayList<>(); int i = 0, n = s.length();
        while (i < n) { char c = s.charAt(i); if (!(c >= '0' && c <= '9' || c == '-' || c == '.')) { i++; continue; } int f = o.size() % 7; if (f == 3 || f == 4) { o.add((float) (c - '0')); i++; continue; } int j = i + 1; boolean dot = c == '.'; while (j < n) { char d = s.charAt(j); if (d >= '0' && d <= '9') j++; else if (d == '.' && !dot) { dot = true; j++; } else break; } o.add(Float.parseFloat(s.substring(i, j))); i = j; }
        float[] r = new float[o.size()]; for (i = 0; i < r.length; i++) r[i] = o.get(i); return r;
    }
    private static void arc(Path p, float x0, float y0, float rx, float ry, float rot, boolean large, boolean sweep, float x, float y) {
        if (rx == 0 || ry == 0) { p.lineTo(x, y); return; } double a = Math.toRadians(rot), ca = Math.cos(a), sa = Math.sin(a), dx = (x0 - x) / 2.0, dy = (y0 - y) / 2.0, x1 = ca * dx + sa * dy, y1 = -sa * dx + ca * dy, l = x1 * x1 / (rx * rx) + y1 * y1 / (ry * ry); if (l > 1) { rx *= Math.sqrt(l); ry *= Math.sqrt(l); }
        double q = Math.max(0, ((double) rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1) / (rx * rx * y1 * y1 + ry * ry * x1 * x1)), k = Math.sqrt(q) * (large == sweep ? -1 : 1), cx1 = k * rx * y1 / ry, cy1 = -k * ry * x1 / rx, cx = ca * cx1 - sa * cy1 + (x0 + x) / 2.0, cy = sa * cx1 + ca * cy1 + (y0 + y) / 2.0;
        double t1 = Math.atan2((y1 - cy1) / ry, (x1 - cx1) / rx), t2 = Math.atan2((-y1 - cy1) / ry, (-x1 - cx1) / rx), dt = t2 - t1; if (sweep && dt < 0) dt += 2 * Math.PI; if (!sweep && dt > 0) dt -= 2 * Math.PI; int n = (int) Math.ceil(Math.abs(dt) / (Math.PI / 2) - 1e-6); double st = dt / n, h = 4.0 / 3 * Math.tan(st / 4);
        for (int i = 0; i < n; i++) { double u = t1 + i * st, w = u + st, ax = Math.cos(u) - h * Math.sin(u), ay = Math.sin(u) + h * Math.cos(u), bx = Math.cos(w) + h * Math.sin(w), by = Math.sin(w) - h * Math.cos(w), ex = Math.cos(w), ey = Math.sin(w); p.cubicTo(fx(cx, ca, sa, rx * ax, ry * ay), fy(cy, ca, sa, rx * ax, ry * ay), fx(cx, ca, sa, rx * bx, ry * by), fy(cy, ca, sa, rx * bx, ry * by), i == n - 1 ? x : fx(cx, ca, sa, rx * ex, ry * ey), i == n - 1 ? y : fy(cy, ca, sa, rx * ex, ry * ey)); }
    }
    private static float fx(double c, double ca, double sa, double x, double y) { return (float) (c + ca * x - sa * y); } private static float fy(double c, double ca, double sa, double x, double y) { return (float) (c + sa * x + ca * y); }

    /* ---------- 画 ---------- */
    /** 按比例放进 w×h，居中 */
    public void draw(Canvas c, float w, float h, Mover mv) { float k = Math.min(w / vw, h / vh); c.save(); c.translate((w - vw * k) / 2 - vx * k, (h - vh * k) / 2 - vy * k); c.scale(k, k); draw(c, root, mv); c.restore(); }
    /** 拉满，不管比例（航线的虚线） */
    public void stretch(Canvas c, float w, float h) { c.save(); c.scale(w / vw, h / vh); c.translate(-vx, -vy); draw(c, root, null); c.restore(); }
    private void draw(Canvas c, Node n, Mover mv) {
        boolean sv = n.m != null || (n.cls != null && mv != null); if (sv) { c.save(); if (n.cls != null && mv != null) mv.move(n.cls, c); if (n.m != null) c.concat(n.m); }
        if (n.kids != null) for (Node k : n.kids) draw(c, k, mv); else if (n.text != null) { if (n.stroke != null) { n.stroke.setTextSize(n.fill.getTextSize()); n.stroke.setTypeface(n.fill.getTypeface()); n.stroke.setTextAlign(n.fill.getTextAlign()); c.drawText(n.text, n.tx, n.ty, n.stroke); } if (n.fill != null) c.drawText(n.text, n.tx, n.ty, n.fill); }
        else { if (n.fill != null) c.drawPath(n.path, n.fill); if (n.stroke != null) c.drawPath(n.path, n.stroke); }
        if (sv) c.restore();
    }
}
