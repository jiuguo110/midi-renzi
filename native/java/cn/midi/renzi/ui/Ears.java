package cn.midi.renzi.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;

import cn.midi.renzi.AsrCore;
import cn.midi.renzi.Endpointer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** 听孩子读：先用自带的离线识别（sherpa-onnx + Paraformer），用不了再用平板自带的；都没有就由大人判断。
 *  录音、断句、识别和网页版用的是同一套代码和同一个模型。 */
public final class Ears {
    private Ears() { }
    static final String TAG = "MidiASR";
    /** state: loading 准备 · listening 在听 · processing 在想 · result 有结果（texts） · error 出错（err） */
    public interface Cb { void on(String state, List<String> texts, String err); }
    private static Activity act; private static volatile AsrCore core; private static volatile int off, rec; private static Thread loader; private static SpeechRecognizer sys; private static Cb cb; private static boolean pend;
    /** 0～1，做声波动效用 */
    static volatile float level; static volatile long levelAt;

    /** 离线识别：0 还没开始，1 正在加载，2 可以用，-1 用不了 */
    static String kind() { return off != -1 ? "offline" : SpeechRecognizer.isRecognitionAvailable(act) ? "system" : "none"; }
    static boolean available() { return act != null && !kind().equals("none"); }
    public static void init(Activity a) {
        act = a; if (off == 2 || off == 1) return; off = 1; loader = new Thread(Ears::load); loader.setPriority(Thread.MIN_PRIORITY); loader.start(); testDir();
    }
    private static void load() {
        long t0 = SystemClock.elapsedRealtime();
        try {
            boolean has = false; String[] l = act.getAssets().list("asr"); if (l != null) for (String x : l) if (x.equals("model.int8.onnx")) has = true; if (!has) { off = -1; return; }
            File dir = new File(act.getFilesDir(), "asr"), ok = new File(dir, "ok-1");   // 模型第一次用时从安装包复制出来（约 79MB，只复制一次）
            if (!ok.exists()) { dir.mkdirs(); copy("asr/model.int8.onnx", new File(dir, "model.int8.onnx")); copy("asr/tokens.txt", new File(dir, "tokens.txt")); new FileOutputStream(ok).close(); }
            com.k2fsa.sherpa.onnx.LibraryLoader.setAutoLoadEnabled(false); System.loadLibrary("onnxruntime"); System.loadLibrary("sherpa-onnx-jni");
            core = new AsrCore(new File(dir, "model.int8.onnx").getAbsolutePath(), new File(dir, "tokens.txt").getAbsolutePath(), 2); off = 2; Log.i(TAG, "offline asr ready in " + (SystemClock.elapsedRealtime() - t0) + "ms");
        } catch (Throwable t) { off = -1; Log.e(TAG, "offline asr failed", t); }
    }
    private static void copy(String n, File out) throws IOException { File tmp = new File(out.getPath() + ".tmp"); try (InputStream in = act.getAssets().open(n); OutputStream os = new FileOutputStream(tmp)) { byte[] b = new byte[1 << 16]; int k; while ((k = in.read(b)) > 0) os.write(b, 0, k); } if (!tmp.renameTo(out)) throw new IOException("rename"); }

    private static void post(final String st, final List<String> tx, final String err) { act.runOnUiThread(() -> { Cb c = cb; if (c == null) return; if (st.equals("result") || st.equals("error")) cb = null; c.on(st, tx, err); }); }
    private static void state(String s) { post(s, null, ""); } private static void fail(String e) { post("error", null, e); }
    static void start(Cb c) {
        cb = c; Voice.stop();
        if (Build.VERSION.SDK_INT >= 23 && act.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED && !fakeMic().exists()) { pend = true; act.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7); return; }
        if (off != -1) { final int id = ++rec; new Thread(() -> listen(id)).start(); } else system();
    }
    static void stop() { cb = null; rec++; if (sys != null) sys.cancel(); }
    /** 切到后台：不再听，画面回到“没在听”。正在问麦克风权限时系统也会让我们暂停一下，这时不能停，不然点了允许也没人接着听 */
    static void pause() { if (pend) return; Cb c = cb; stop(); if (c != null) c.on("error", null, "aborted"); }
    public static void permission(boolean ok) { boolean p = pend; pend = false; if (!p) return; if (ok) { Cb c = cb; if (c != null) start(c); } else fail("perm"); }
    public static void release() { stop(); if (sys != null) { sys.destroy(); sys = null; } act = null; }

    private static float loud(short[] b, int n) { double s = 0; for (int i = 0; i < n; i++) s += (double) b[i] * b[i]; return (float) Math.max(0, Math.min(1, (20 * Math.log10(Math.sqrt(s / Math.max(1, n)) + 1) - 32) / 40)); }
    private static void listen(int id) {
        try {
            if (off == 1) { state("loading"); loader.join(); } if (id != rec) return;
            if (off != 2 || core == null) { act.runOnUiThread(Ears::system); return; }
            int sr = 16000, len = 0, st = Endpointer.GOING; short[] buf = new short[800], all = new short[sr * 9]; Endpointer ep = new Endpointer(sr); File fake = fakeMic(); FakeMic fm = null; AudioRecord ar = null;
            if (fake.exists()) { fm = new FakeMic(readWav(fake), sr, true); fake.delete(); }
            else { ar = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT), sr * 2)); if (ar.getState() != AudioRecord.STATE_INITIALIZED) { ar.release(); if (id == rec) fail("audio"); return; } ar.startRecording(); }
            if (id == rec) state("listening");
            while (id == rec && st == Endpointer.GOING) { int n = fm != null ? fm.read(buf) : ar.read(buf, 0, buf.length); if (n <= 0) break; int c = Math.min(n, all.length - len); System.arraycopy(buf, 0, all, len, c); len += c; st = ep.feed(buf, n); level = Math.max(level * .6f, loud(buf, n)); levelAt = SystemClock.uptimeMillis(); if (len >= all.length) st = Endpointer.DONE; }
            if (ar != null) { ar.stop(); ar.release(); } if (id != rec) return; if (!ep.heardSpeech()) { fail("nospeech"); return; }
            state("processing"); float[] f = new float[len]; for (int i = 0; i < len; i++) f[i] = all[i] / 32768f; long t0 = SystemClock.elapsedRealtime(); String t = core.recognize(f, sr); Log.i(TAG, "result \"" + t + "\" audio=" + len * 1000L / sr + "ms decode=" + (SystemClock.elapsedRealtime() - t0) + "ms"); if (id == rec) post("result", Collections.singletonList(t), "");
        } catch (Throwable t) { Log.e(TAG, "record failed", t); if (id == rec) fail("start"); }
    }
    /** 平板自带的语音识别（备用） */
    private static void system() {
        if (act == null) return; if (!SpeechRecognizer.isRecognitionAvailable(act)) { fail("none"); return; }
        try {
            if (sys == null) {
                sys = SpeechRecognizer.createSpeechRecognizer(act); sys.setRecognitionListener(new RecognitionListener() {
                    public void onReadyForSpeech(Bundle b) { state("listening"); } public void onBeginningOfSpeech() { } public void onRmsChanged(float v) { } public void onBufferReceived(byte[] b) { } public void onEndOfSpeech() { state("processing"); } public void onError(int e) { fail("" + e); }
                    public void onResults(Bundle b) { ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); post("result", r == null ? new ArrayList<String>() : r, ""); } public void onPartialResults(Bundle b) { } public void onEvent(int t, Bundle b) { }
                });
            } else sys.cancel();
            Intent it = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); it.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); it.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN"); it.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5); it.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false); it.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, act.getPackageName()); sys.startListening(it);
        } catch (Exception e) { fail("start"); }
    }

    /* ---------- 自动测试用：adb 推送 asrtest/mic.wav 就用它代替麦克风，用一次就删掉 ---------- */
    static File testDir() { File d = act.getExternalFilesDir("asrtest"); return d != null ? d : new File(act.getFilesDir(), "asrtest"); }
    private static File fakeMic() { return new File(testDir(), "mic.wav"); }
    static short[] readWav(File f) throws IOException {
        byte[] b = new byte[(int) f.length()]; try (FileInputStream in = new FileInputStream(f)) { int o = 0, n; while (o < b.length && (n = in.read(b, o, b.length - o)) > 0) o += n; } int p = 12, data = 44, size = b.length - 44;
        while (p + 8 <= b.length) { int sz = (b[p + 4] & 255) | (b[p + 5] & 255) << 8 | (b[p + 6] & 255) << 16 | (b[p + 7] & 255) << 24; if (b[p] == 'd' && b[p + 1] == 'a' && b[p + 2] == 't' && b[p + 3] == 'a') { data = p + 8; size = Math.min(sz, b.length - data); break; } p += 8 + sz + (sz & 1); }
        short[] s = new short[size / 2]; for (int i = 0; i < s.length; i++) s[i] = (short) ((b[data + 2 * i] & 255) | (b[data + 2 * i + 1] << 8)); return s;
    }
    static final class FakeMic {
        final short[] d; final int sr, lead; final boolean real; int pos; final Random r = new Random(1); FakeMic(short[] d, int sr, boolean real) { this.d = d; this.sr = sr; this.real = real; lead = sr * 4 / 10; }
        int read(short[] b) { for (int i = 0; i < b.length; i++) { int k = pos++ - lead, v = k >= 0 && k < d.length ? d[k] : 0; b[i] = (short) Math.max(-32768, Math.min(32767, v + r.nextInt(61) - 30)); } if (real) try { Thread.sleep(b.length * 1000L / sr); } catch (InterruptedException e) { /* 不用管 */ } return b.length; }
    }
}
