package cn.midi.renzi.ui;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import cn.midi.renzi.core.Core;

import java.util.List;
import java.util.Locale;

/** 用平板自带的“文字转语音”读汉字。 */
public final class Voice {
    private Voice() { }
    private static TextToSpeech tts; private static String pend; static String last = "";
    /** init 正在准备 · ok 可以读中文 · nolang 没有中文 · fail 没有语音引擎 */
    static volatile String status = "init";
    public static void init(Context c) {
        status = "init"; tts = new TextToSpeech(c.getApplicationContext(), s -> {
            if (s != TextToSpeech.SUCCESS || tts == null) { status = "fail"; return; } int r = tts.setLanguage(Locale.SIMPLIFIED_CHINESE); if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) r = tts.setLanguage(Locale.CHINESE);
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) { status = "nolang"; return; } status = "ok"; String p = pend; pend = null; if (p != null) raw(p);
        });
    }
    static boolean ready() { return status.equals("ok") || status.equals("init"); }
    private static void raw(String t) { if (tts == null) return; double r = Core.S == null ? .8 : Core.set().num("rate"); tts.setSpeechRate((float) (r > 0 ? r : .8)); tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "midi"); }
    /** 读一句话（会打断正在读的） */
    public static void say(String t) { if (t == null || t.isEmpty() || !Core.audioOn()) return; last = t; if (status.equals("ok")) raw(t); else if (status.equals("init")) pend = t; }
    static void sayChar(String c) { say(Core.promptOf(c)); }
    public static void stop() { pend = null; if (tts != null) tts.stop(); }
    static String engine() { try { String d = tts.getDefaultEngine(); List<TextToSpeech.EngineInfo> l = tts.getEngines(); for (TextToSpeech.EngineInfo e : l) if (e.name != null && e.name.equals(d)) return e.label; return d == null ? "" : d; } catch (Exception e) { return ""; } }
    public static void release() { if (tts != null) { tts.shutdown(); tts = null; } }
}
