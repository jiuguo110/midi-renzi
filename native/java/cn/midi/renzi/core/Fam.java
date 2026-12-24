package cn.midi.renzi.core;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.core.Lib.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 字族：形旁管意思，声旁管读音（清 晴 请 情）。 */
public final class Fam {
    public String ph, sem, mean; public List<String> all;
    private static Map<String, List<String>> G;
    static Map<String, List<String>> groups() {
        if (G == null) { G = new HashMap<>(); for (Map.Entry<String, String[]> e : FAM.entrySet()) if (CH.containsKey(e.getKey())) { List<String> l = G.get(e.getValue()[1]); if (l == null) { l = new ArrayList<>(); G.put(e.getValue()[1], l); } l.add(e.getKey()); } }
        return G;
    }
    static String fin(String p) { return toneless(p).replaceFirst("^(zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw])", ""); }
    /** 这个字所在的字族；不到 3 个字、或者读音不像的返回 null */
    public static Fam of(final String c) {
        String[] pc = FAM.get(c); final String ph = pc != null ? pc[1] : groups().containsKey(c) ? c : null;
        if (ph == null || !groups().containsKey(ph)) return null;
        List<String> a = new ArrayList<>(groups().get(ph)); if (CH.containsKey(ph) && !a.contains(ph)) a.add(0, ph);
        List<String> all = new ArrayList<>(); for (String x : a) if (CH.containsKey(x) && !info(x).py.isEmpty()) all.add(x);
        Collections.sort(all, new Comparator<String>() { int o(String x) { return x.equals(ph) ? -1 : CH.get(x).lesson < 0 ? 9999 : CH.get(x).lesson; } public int compare(String x, String y) { return o(x) - o(y); } });
        if (all.size() < 3) return null;
        if (all.size() > 6) {   // 最多 6 个：本字一定在；先留认识的，再按课本先后
            List<String> keep = new ArrayList<>(); keep.add(c);
            for (String x : all) if (!x.equals(c) && (x.equals(ph) || lv(x) > 0)) keep.add(x);
            for (String x : all) if (!x.equals(c) && !x.equals(ph) && lv(x) == 0) keep.add(x);
            keep = U.head(keep, 6); List<String> l = new ArrayList<>(); for (String x : all) if (keep.contains(x)) l.add(x); all = l;
        }
        String p = info(ph).py; if (p.isEmpty() && pc == null) p = info(c).py;
        String f = p.isEmpty() ? "" : fin(p); if (f.isEmpty()) return null;
        int same = 0; for (String x : all) if (fin(info(x).py).equals(f)) same++;
        if (same < Math.ceil(all.size() * .6)) return null;   // 只显示读音真的像的字族
        Fam r = new Fam(); r.ph = ph; r.sem = pc == null ? "" : pc[0]; r.mean = FAM_MEAN.containsKey(r.sem) ? FAM_MEAN.get(r.sem) : ""; r.all = all; return r;
    }
}
