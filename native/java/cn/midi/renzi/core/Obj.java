package cn.midi.renzi.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** 存档里的一个 {…}。保持字段顺序，不认识的字段原样留着，写回去时一个不少。数字一律是 Double。 */
public class Obj extends LinkedHashMap<String, Object> {
    public boolean has(String k) { return get(k) != null; }
    /** 和 JS 的 +x || 0 一样：没有、不是数字都算 0 */
    public double num(String k) { return num(get(k)); }
    public int i(String k) { return (int) num(k); }
    public String str(String k) { Object v = get(k); return v == null ? "" : v instanceof Double ? Json.num((Double) v) : String.valueOf(v); }
    public boolean isFalse(String k) { return Boolean.FALSE.equals(get(k)); }
    public boolean isTrue(String k) { return truthy(get(k)); }
    public Obj obj(String k) { Object v = get(k); return v instanceof Obj ? (Obj) v : null; }
    @SuppressWarnings("unchecked")
    public List<Object> arr(String k) { Object v = get(k); return v instanceof List ? (List<Object>) v : null; }
    public Obj set(String k, Object v) { put(k, v instanceof Number ? (Object) ((Number) v).doubleValue() : v); return this; }
    public Obj add(String k, double n) { put(k, num(k) + n); return this; }
    /** 没有就建一个空的 {} */
    public Obj sub(String k) { Obj o = obj(k); if (o == null) { o = new Obj(); put(k, o); } return o; }
    public List<Object> list(String k) { List<Object> l = arr(k); if (l == null) { l = new ArrayList<>(); put(k, l); } return l; }

    public static double num(Object v) {
        if (v instanceof Double) return Double.isNaN((Double) v) ? 0 : (Double) v;
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v instanceof Boolean) return (Boolean) v ? 1 : 0;
        if (v instanceof String) { try { return Double.parseDouble(((String) v).trim()); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }
    public static boolean truthy(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean) return (Boolean) v;
        if (v instanceof Double) return (Double) v != 0 && !Double.isNaN((Double) v);
        if (v instanceof String) return ((String) v).length() > 0;
        return true;
    }
}
