package cn.midi.renzi.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 字库、课本、故事、字族、笔画数据。都是只读的（自定义字组会往里加字和课）。 */
public final class Lib {
    private Lib() { }
    public static final Charset UTF8 = Charset.forName("UTF-8");

    /** 一个字：拼音、组词、图片、记一记、多音字、第一次出现的课 */
    public static class Zi {
        public String c = "", py = "", emoji = "", story = "", book = null;
        public List<String> words = Collections.emptyList(), alt = Collections.emptyList(), wpy = Collections.emptyList();
        public int lesson = -1;
    }
    public static class Lesson {
        public String id, book, bookName, unit, name; public List<String> chars; public int idx; public boolean custom;
    }
    public static class Book { public String id, name; }
    /** 小故事、古诗 */
    public static class Story { public String id, book, unit, title, kind, author; public List<String> lines = new ArrayList<>(); public Map<String, String> py = new HashMap<>(); }

    public static final Map<String, Zi> CH = new LinkedHashMap<>();
    public static final List<Lesson> LESSONS = new ArrayList<>();
    public static final List<Book> BOOKS = new ArrayList<>();
    public static final List<String> WRITE = new ArrayList<>();
    public static final List<Story> STORIES = new ArrayList<>(), POEMS = new ArrayList<>();
    public static final Map<String, List<String>> SENTENCES = new HashMap<>();
    /** 字 → [形旁, 声旁]；形旁 → 意思 */
    public static final Map<String, String[]> FAM = new LinkedHashMap<>();
    public static final Map<String, String> FAM_MEAN = new HashMap<>();
    public static int BASE_LESSONS, TEXT_CHARS;

    public interface Opener { InputStream open(String name) throws IOException; }

    public static byte[] readAll(InputStream in) throws IOException {
        try { ByteArrayOutputStream o = new ByteArrayOutputStream(1 << 16); byte[] b = new byte[1 << 16]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toByteArray(); }
        finally { in.close(); }
    }
    static List<String> split(String s, char d) {
        List<String> o = new ArrayList<>(); int a = 0, i;
        while ((i = s.indexOf(d, a)) >= 0) { o.add(s.substring(a, i)); a = i + 1; }
        o.add(s.substring(a)); return o;
    }
    static List<String> splitOrEmpty(List<String> p, int i, char d) { return p.size() > i && p.get(i).length() > 0 ? split(p.get(i), d) : Collections.<String>emptyList(); }
    static String at(List<String> p, int i) { return p.size() > i ? p.get(i) : ""; }

    @SuppressWarnings("unchecked")
    public static synchronized void load(Opener op) throws IOException {
        if (TEXT_CHARS > 0) return;
        for (String line : split(new String(readAll(op.open("chars.txt")), UTF8), '\n')) {
            if (line.isEmpty()) continue;
            List<String> p = split(line, '|'); Zi z = new Zi();
            z.c = p.get(0); z.py = at(p, 1); z.words = splitOrEmpty(p, 2, ','); z.emoji = at(p, 3); z.story = at(p, 4); z.alt = splitOrEmpty(p, 5, ';'); z.wpy = splitOrEmpty(p, 6, ',');
            CH.put(z.c, z);
        }
        Obj d = (Obj) Json.parse(new String(readAll(op.open("data.json")), UTF8));
        for (Object bo : d.arr("books")) {
            Obj b = (Obj) bo; Book bk = new Book(); bk.id = b.str("id"); bk.name = b.str("name"); BOOKS.add(bk);
            for (Object uo : b.arr("units")) for (Object lo : ((Obj) uo).arr("lessons")) {
                List<Object> l = (List<Object>) lo; Lesson L = new Lesson();
                L.id = bk.id + "-" + LESSONS.size(); L.book = bk.id; L.bookName = bk.name; L.unit = ((Obj) uo).str("name"); L.name = (String) l.get(0);
                L.chars = U.chars((String) l.get(1)); L.idx = LESSONS.size(); LESSONS.add(L);
                for (String c : L.chars) { Zi z = CH.get(c); if (z != null && z.lesson < 0) { z.lesson = L.idx; z.book = bk.id; } }
            }
        }
        BASE_LESSONS = LESSONS.size(); TEXT_CHARS = CH.size();
        for (Object w : d.arr("write")) WRITE.add((String) w);
        for (String k : new String[]{"stories", "poems"}) for (Object so : d.arr(k)) {
            Obj s = (Obj) so; Story t = new Story();
            t.id = s.str("id"); t.book = s.str("book"); t.unit = s.str("unit"); t.title = s.str("title"); t.kind = s.str("kind"); t.author = s.str("author");
            for (Object l : s.arr("lines")) t.lines.add((String) l);
            Obj py = s.obj("py"); if (py != null) for (String c : py.keySet()) t.py.put(c, py.str(c));
            (k.equals("poems") ? POEMS : STORIES).add(t);
        }
        Obj se = d.obj("sentences"); for (String k : se.keySet()) { List<String> l = new ArrayList<>(); for (Object x : se.arr(k)) l.add((String) x); SENTENCES.put(k, l); }
        Obj f = d.obj("family"), fp = f.obj("p"), fm = f.obj("m");
        for (String c : fp.keySet()) { List<Object> a = fp.arr(c); FAM.put(c, new String[]{(String) a.get(0), (String) a.get(1)}); }
        if (fm != null) for (String k : fm.keySet()) FAM_MEAN.put(k, fm.str(k));
    }

    /* ---------- 笔画数据（听写和描笔顺用，1024 方格，y 轴向上，基线在 900） ---------- */
    public static class Glyph {
        public String[] strokes;      // 每一笔的轮廓（SVG 路径）
        public float[][] medians;     // 每一笔的中线点 x,y,x,y…
    }
    private static byte[] SB; private static final Map<String, int[]> SIDX = new HashMap<>(); private static final Map<String, Glyph> SCACHE = new HashMap<>();
    public static synchronized void loadStrokes(Opener op) {
        if (SB != null) return;
        try {
            byte[] b = readAll(op.open("strokes.bin")); int n = i32(b, 0), base = 4 + n * 10;
            for (int i = 0; i < n; i++) { int p = 4 + i * 10; SIDX.put(String.valueOf((char) ((b[p] & 255) << 8 | (b[p + 1] & 255))), new int[]{base + i32(b, p + 2), i32(b, p + 6)}); }
            SB = b;
        } catch (IOException e) { SB = new byte[0]; }
    }
    private static int i32(byte[] b, int p) { return (b[p] & 255) << 24 | (b[p + 1] & 255) << 16 | (b[p + 2] & 255) << 8 | (b[p + 3] & 255); }
    public static boolean hasStrokes(String c) { return SB != null && SIDX.containsKey(c); }
    public static synchronized Glyph glyph(String c) {
        Glyph g = SCACHE.get(c); if (g != null) return g;
        int[] at = SB == null ? null : SIDX.get(c); if (at == null) return null;
        String t = new String(SB, at[0], at[1], UTF8); int m = t.indexOf("\n\n");
        g = new Glyph(); g.strokes = split(t.substring(0, m), '\n').toArray(new String[0]);
        List<String> ms = split(t.substring(m + 2), '\n'); g.medians = new float[ms.size()][];
        for (int i = 0; i < ms.size(); i++) { String[] q = ms.get(i).split("[ ,]"); g.medians[i] = new float[q.length]; for (int j = 0; j < q.length; j++) g.medians[i][j] = Float.parseFloat(q[j]); }
        if (SCACHE.size() > 200) SCACHE.clear();
        SCACHE.put(c, g); return g;
    }
    public static int strokeN(String c) { Glyph g = glyph(c); return g == null ? 0 : g.strokes.length; }
}
