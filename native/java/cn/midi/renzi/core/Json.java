package cn.midi.renzi.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 读写 JSON。自己写是为了保持字段顺序，也为了能在电脑上不带安卓就测。 */
public final class Json {
    private final String s; private int p;
    private Json(String s) { this.s = s; }

    /** 解析失败抛 IllegalArgumentException */
    public static Object parse(String t) {
        if (t == null) throw new IllegalArgumentException("null");
        Json j = new Json(t); j.ws(); Object v;
        try { v = j.val(); j.ws(); } catch (IndexOutOfBoundsException e) { throw new IllegalArgumentException("提前结束"); }
        if (j.p != t.length()) throw new IllegalArgumentException("多余的内容 " + j.p);
        return v;
    }
    private void ws() { while (p < s.length() && " \t\r\n\uFEFF".indexOf(s.charAt(p)) >= 0) p++; }
    private IllegalArgumentException bad() { return new IllegalArgumentException("JSON 不对，位置 " + p); }
    private Object val() {
        char c = s.charAt(p);
        if (c == '{') {
            Obj o = new Obj(); p++; ws();
            if (s.charAt(p) == '}') { p++; return o; }
            while (true) {
                ws(); if (s.charAt(p) != '"') throw bad();
                String k = string(); ws(); if (s.charAt(p++) != ':') throw bad();
                ws(); o.put(k, val()); ws();
                char d = s.charAt(p++); if (d == '}') return o; if (d != ',') throw bad();
            }
        }
        if (c == '[') {
            List<Object> a = new ArrayList<>(); p++; ws();
            if (s.charAt(p) == ']') { p++; return a; }
            while (true) { ws(); a.add(val()); ws(); char d = s.charAt(p++); if (d == ']') return a; if (d != ',') throw bad(); }
        }
        if (c == '"') return string();
        if (s.startsWith("true", p)) { p += 4; return Boolean.TRUE; }
        if (s.startsWith("false", p)) { p += 5; return Boolean.FALSE; }
        if (s.startsWith("null", p)) { p += 4; return null; }
        int a = p; while (p < s.length() && "+-0123456789.eE".indexOf(s.charAt(p)) >= 0) p++;
        if (a == p) throw bad();
        try { return Double.valueOf(s.substring(a, p)); } catch (NumberFormatException e) { throw bad(); }
    }
    private String string() {
        p++; int a = p; StringBuilder b = null;
        while (true) {
            char c = s.charAt(p);
            if (c == '"') { String r = b == null ? s.substring(a, p) : b.append(s, a, p).toString(); p++; return r; }
            if (c < 0x20) throw bad();
            if (c == '\\') {
                if (b == null) b = new StringBuilder();
                b.append(s, a, p); p++; char e = s.charAt(p++);
                switch (e) {
                    case 'n': b.append('\n'); break; case 't': b.append('\t'); break; case 'r': b.append('\r'); break;
                    case 'b': b.append('\b'); break; case 'f': b.append('\f'); break;
                    case 'u': try { b.append((char) Integer.parseInt(s.substring(p, p + 4), 16)); } catch (NumberFormatException x) { throw bad(); } p += 4; break;
                    case '"': case '\\': case '/': b.append(e); break;
                    default: throw bad();
                }
                a = p;
            } else p++;
        }
    }

    public static String write(Object v) { StringBuilder b = new StringBuilder(); put(b, v); return b.toString(); }
    private static void put(StringBuilder b, Object v) {
        if (v == null) b.append("null");
        else if (v instanceof Map) {
            b.append('{'); boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) { if (!first) b.append(','); first = false; str(b, String.valueOf(e.getKey())); b.append(':'); put(b, e.getValue()); }
            b.append('}');
        } else if (v instanceof Iterable) {
            b.append('['); boolean first = true;
            for (Object x : (Iterable<?>) v) { if (!first) b.append(','); first = false; put(b, x); }
            b.append(']');
        } else if (v instanceof Number) b.append(num(((Number) v).doubleValue()));
        else if (v instanceof Boolean) b.append(v);
        else str(b, String.valueOf(v));
    }
    /** 和 JS 一样写数字：整数不带 .0 */
    public static String num(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) return "null";
        if (d == Math.rint(d) && Math.abs(d) < 1e15) return Long.toString((long) d);
        return new BigDecimal(Double.toString(d)).toPlainString();
    }
    private static void str(StringBuilder b, String s) {
        b.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': b.append("\\\""); break; case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break; case '\r': b.append("\\r"); break; case '\t': b.append("\\t"); break;
                case '\b': b.append("\\b"); break; case '\f': b.append("\\f"); break;
                default: if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c);
            }
        }
        b.append('"');
    }
}
