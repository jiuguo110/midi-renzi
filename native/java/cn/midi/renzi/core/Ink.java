package cn.midi.renzi.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 判断孩子写的一笔对不对。算法照搬 Hanzi Writer 3.7.3（MIT 许可，见 vendor/）的 strokeMatches，点用 1024 方格坐标。 */
public final class Ink {
    private Ink() { }
    public static class R { public boolean ok, back; double dist; }
    private static final class P { final double x, y; P(double x, double y) { this.x = x; this.y = y; } }
    static double dist(P a, P b) { return Math.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y)); }
    static double len(List<P> p) { double s = 0; for (int i = 1; i < p.size(); i++) s += dist(p.get(i), p.get(i - 1)); return s; }
    /** p3 在 p1→p2 的延长线上，离 p2 有 d 远 */
    static P ext(P a, P b, double d) { double vx = b.x - a.x, vy = b.y - a.y, n = d / Math.sqrt(vx * vx + vy * vy); return new P(b.x + n * vx, b.y + n * vy); }
    static double frechet(List<P> c1, List<P> c2) {
        List<P> L = c1.size() >= c2.size() ? c1 : c2, T = c1.size() >= c2.size() ? c2 : c1; int m = T.size(); double[] prev = new double[m];
        for (int i = 0; i < L.size(); i++) {
            double[] cur = new double[m];
            for (int j = 0; j < m; j++) {
                double d = dist(L.get(i), T.get(j));
                cur[j] = i == 0 && j == 0 ? d : j == 0 ? Math.max(prev[0], d) : i == 0 ? Math.max(cur[j - 1], d) : Math.max(Math.min(Math.min(prev[j], prev[j - 1]), cur[j - 1]), d);
            }
            prev = cur;
        }
        return prev[m - 1];
    }
    static List<P> subdivide(List<P> c) {
        List<P> o = new ArrayList<>(); o.add(c.get(0));
        for (int k = 1; k < c.size(); k++) {
            P p = c.get(k), q = o.get(o.size() - 1); double s = dist(p, q);
            if (s > .05) { int n = (int) Math.ceil(s / .05); double e = s / n; for (int i = 0; i < n; i++) o.add(ext(p, q, -1 * e * (i + 1))); } else o.add(p);
        }
        return o;
    }
    static List<P> outline(List<P> c) {
        int N = 30; double seg = len(c) / (N - 1); List<P> o = new ArrayList<>(); o.add(c.get(0)); int at = 1;
        for (int i = 0; i < N - 2; i++) {
            P last = o.get(o.size() - 1); double left = seg;
            while (true) {
                if (at >= c.size()) { o.add(last); break; }   // 只会因为小数误差走到这里
                double d = dist(last, c.get(at));
                if (d < left) { left -= d; last = c.get(at++); } else { o.add(ext(last, c.get(at), left - d)); break; }
            }
        }
        o.add(c.get(c.size() - 1)); return o;
    }
    static List<P> normalize(List<P> c) {
        List<P> o = outline(c); double mx = 0, my = 0; for (P p : o) { mx += p.x; my += p.y; } mx /= o.size(); my /= o.size();
        P a = o.get(0), b = o.get(o.size() - 1); double s = Math.sqrt(((a.x - mx) * (a.x - mx) + (a.y - my) * (a.y - my) + (b.x - mx) * (b.x - mx) + (b.y - my) * (b.y - my)) / 2);
        List<P> r = new ArrayList<>(); for (P p : o) r.add(new P((p.x - mx) / s, (p.y - my) / s)); return subdivide(r);
    }
    static boolean shape(List<P> a, List<P> b, double len) {
        List<P> x = normalize(a), y = normalize(b); double min = Double.POSITIVE_INFINITY;
        for (double t : new double[]{Math.PI / 16, Math.PI / 32, 0, -Math.PI / 32, -Math.PI / 16}) {
            List<P> r = new ArrayList<>(); double c = Math.cos(t), s = Math.sin(t); for (P p : y) r.add(new P(c * p.x - s * p.y, s * p.x + c * p.y));
            double d = frechet(x, r); if (d < min) min = d;
        }
        return min <= .4 * len;
    }
    static boolean direction(List<P> p, List<P> s) {
        double sum = 0; int n = 0;
        for (int i = 1; i < p.size(); i++) {
            double ex = p.get(i).x - p.get(i - 1).x, ey = p.get(i).y - p.get(i - 1).y, best = Double.NEGATIVE_INFINITY;
            for (int j = 1; j < s.size(); j++) { double sx = s.get(j).x - s.get(j - 1).x, sy = s.get(j).y - s.get(j - 1).y, q = (sx * ex + sy * ey) / Math.sqrt(sx * sx + sy * sy) / Math.sqrt(ex * ex + ey * ey); if (Double.isNaN(q)) { best = q; break; } best = Math.max(best, q); }
            sum += best; n++;
        }
        return sum / n > 0;
    }
    static R match(List<P> pts, List<P> s, int num, double leni, boolean outline, boolean backwards) {
        R r = new R(); double tot = 0; for (P p : pts) { double m = Double.POSITIVE_INFINITY; for (P q : s) m = Math.min(m, dist(q, p)); tot += m; } r.dist = tot / pts.size();
        if (r.dist > 350 * (outline || num > 0 ? .5 : 1) * leni) return r;
        r.ok = dist(s.get(0), pts.get(0)) <= 250 * leni && dist(s.get(s.size() - 1), pts.get(pts.size() - 1)) <= 250 * leni && direction(pts, s) && shape(pts, s, leni) && leni * (len(pts) + 25) / (len(s) + 25) >= .35;
        if (backwards && !r.ok) { List<P> rv = new ArrayList<>(pts); Collections.reverse(rv); r.back = match(rv, s, num, leni, outline, false).ok; }
        return r;
    }
    static List<P> of(float[] a) { List<P> o = new ArrayList<>(); for (int i = 0; i + 1 < a.length; i += 2) o.add(new P(a[i], a[i + 1])); return o; }
    /** user 是孩子写的一笔，medians 是这个字每一笔的中线，num 是该写第几笔（从 0 数），outline 是格子里有没有淡淡的字形 */
    public static R stroke(List<float[]> user, float[][] medians, int num, double leni, boolean outline) {
        List<P> p = new ArrayList<>(); for (float[] u : user) if (p.isEmpty() || p.get(p.size() - 1).x != u[0] || p.get(p.size() - 1).y != u[1]) p.add(new P(u[0], u[1]));
        if (p.size() < 2) return new R();
        R r = match(p, of(medians[num]), num, leni, outline, true); if (!r.ok) return r;
        // 后面还没写的笔里有更像的，多半是写错了笔顺：收紧标准再看一次
        double close = r.dist; for (int i = num + 1; i < medians.length; i++) { R q = match(p, of(medians[i]), i, leni, outline, false); if (q.ok && q.dist < close) close = q.dist; }
        if (close < r.dist) return match(p, of(medians[num]), num, leni * (.6 * (close + r.dist) / (2 * r.dist)), outline, true);
        return r;
    }
}
