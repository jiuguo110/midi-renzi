package cn.midi.renzi.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import cn.midi.renzi.core.Core;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

/** 音效：全部现场合成（和网页版一样的频率、长短、大小），第一次打开时算好存成小文件，以后直接放。 */
public final class Sfx {
    private Sfx() { }
    static final int SR = 22050; private static SoundPool pool; private static final Map<String, Integer> ID = new HashMap<>(); static String lastPlayed = "";
    static final String[] ALL = {"laser", "boom", "ok", "no", "star", "combo", "beep", "go", "launch", "warp", "win", "click"};
    public static void init(final Context c) {
        if (pool != null) return; pool = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build(); final File dir = new File(c.getCacheDir(), "sfx1");
        Thread t = new Thread(() -> { try { dir.mkdirs(); for (String k : ALL) { File f = new File(dir, k + ".wav"); if (!f.exists()) { File tmp = new File(dir, k + ".tmp"); try (FileOutputStream o = new FileOutputStream(tmp)) { o.write(wav(make(k))); } tmp.renameTo(f); } SoundPool p = pool; if (p == null) return; int id = p.load(f.getPath(), 1); synchronized (ID) { ID.put(k, id); } } } catch (Exception e) { /* 没有音效也能玩 */ } }); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }
    public static void play(String k) { if (Core.S == null || !Core.set().isTrue("sfx")) return; lastPlayed = k; Integer id; synchronized (ID) { id = ID.get(k); } if (pool != null && id != null) pool.play(id, 1, 1, 1, 0, 1); }
    public static void release() { if (pool != null) { pool.release(); pool = null; synchronized (ID) { ID.clear(); } } }

    static float[] make(String k) {
        switch (k) {
            case "laser": return tone(null, 1500, 160, .2, 'q', .07, 0); case "boom": return tone(noise(null, .5, 2000, 70, .32), 130, 40, .35, 's', .25, 0); case "ok": return tone(tone(null, 880, 0, .12, 's', .16, 0), 1320, 0, .2, 's', .14, .1); case "no": return tone(null, 250, 170, .25, 't', .14, 0); case "star": return tone(null, 1700, 2400, .08, 's', .06, 0);
            case "combo": { float[] a = null; int[] f = {880, 1108, 1320, 1760}; for (int i = 0; i < 4; i++) a = tone(a, f[i], 0, .12, 't', .1, i * .07); return a; } case "beep": return tone(null, 660, 0, .14, 'q', .07, 0); case "go": return tone(null, 990, 0, .35, 'q', .08, 0); case "launch": return tone(noise(null, 1.8, 180, 3000, .22), 80, 300, 1.6, 'w', .05, 0); case "warp": return tone(null, 220, 1400, .45, 's', .06, 0);
            case "win": { float[] a = null; int[] f = {523, 659, 784, 1047, 1319}; for (int i = 0; i < 5; i++) a = tone(a, f[i], 0, .3, 't', .12, i * .1); return a; } default: return tone(null, 520, 0, .05, 's', .05, 0);
        }
    }
    private static float[] room(float[] a, int n) { if (a != null && a.length >= n) return a; float[] b = new float[n]; if (a != null) System.arraycopy(a, 0, b, 0, a.length); return b; }
    /** 一个音：f0 滑到 f1，15 毫秒起音，再指数衰减。形状 s 正弦 q 方波 t 三角 w 锯齿 */
    private static float[] tone(float[] a, double f0, double f1, double dur, char ty, double vol, double delay) {
        int s = (int) (delay * SR), n = (int) (dur * SR); a = room(a, s + n + 200); double ph = 0; for (int i = 0; i < n; i++) { double t = (double) i / SR, f = f1 > 0 ? f0 * Math.pow(f1 / f0, t / dur) : f0; ph += f / SR; double x = ph - Math.floor(ph), v = ty == 's' ? Math.sin(2 * Math.PI * x) : ty == 'q' ? (x < .5 ? 1 : -1) : ty == 't' ? (x < .25 ? 4 * x : x < .75 ? 2 - 4 * x : 4 * x - 4) : 2 * x - 1, g = t < .015 ? .0001 * Math.pow(vol / .0001, t / .015) : vol * Math.pow(.0001 / vol, (t - .015) / (dur - .015)); a[s + i] += v * g; } return a;
    }
    /** 噪声过低通，截止频率从 f0 滑到 f1 */
    private static float[] noise(float[] a, double dur, double f0, double f1, double vol) {
        int n = (int) (dur * SR); a = room(a, n + 200); java.util.Random r = new java.util.Random(7); double x1 = 0, x2 = 0, y1 = 0, y2 = 0;
        for (int i = 0; i < n; i++) { double t = (double) i / SR, f = Math.min(SR * .45, f0 * Math.pow(f1 / f0, t / dur)), w = 2 * Math.PI * f / SR, al = Math.sin(w) / 2 * Math.pow(10, -1 / 20.0), cw = Math.cos(w), b1 = 1 - cw, b0 = b1 / 2, a0 = 1 + al, x = r.nextDouble() * 2 - 1, y = (b0 * x + b1 * x1 + b0 * x2 + 2 * cw * y1 - (1 - al) * y2) / a0; x2 = x1; x1 = x; y2 = y1; y1 = y; a[i] += y * vol * Math.pow(.0001 / vol, t / dur); } return a;
    }
    static byte[] wav(float[] a) {
        int n = a.length * 2; java.nio.ByteBuffer b = java.nio.ByteBuffer.allocate(44 + n).order(java.nio.ByteOrder.LITTLE_ENDIAN); b.put("RIFF".getBytes()).putInt(36 + n).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1).putInt(SR).putInt(SR * 2).putShort((short) 2).putShort((short) 16).put("data".getBytes()).putInt(n); for (float v : a) b.putShort((short) (Math.max(-1, Math.min(1, v)) * 32767)); return b.array();
    }
}
