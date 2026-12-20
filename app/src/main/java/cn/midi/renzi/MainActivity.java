package cn.midi.renzi;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowManager;
import android.util.Log;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.k2fsa.sherpa.onnx.LibraryLoader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 米迪认字：用 WebView 打开 assets/index.html。
 * 给网页提供两个接口：
 *   AndroidTTS   —— 调用平板自带的“文字转语音”读汉字（WebView 里没有网页朗读功能）
 *   AndroidASR   —— 听孩子读得对不对：优先用应用里自带的离线识别（sherpa-onnx + Paraformer），
 *                   不行再用平板自带的语音识别；都没有时网页会自动改成大人判断
 *   AndroidStore —— 把学习进度存在应用自己的存储里，清理浏览器也不会丢
 */
public class MainActivity extends Activity {

    private WebView web;
    private TextToSpeech tts;
    private SharedPreferences prefs;
    private SpeechRecognizer asr;
    private boolean asrPending = false;
    /* 离线识别：0 还没开始，1 正在加载，2 可以用，-1 用不了 */
    private volatile AsrCore offline;
    private volatile int offState = 0;
    private volatile int recId = 0;
    private Thread offLoader;

    /** init：正在准备；ok：可以读中文；nolang：语音引擎没有中文；fail：没有可用的语音引擎 */
    private volatile String ttsStatus = "init";
    private volatile String pendingText = null;
    private volatile float pendingRate = 0.8f;

    /* 公共目录自动备份（Documents/米迪认字/midi-renzi-backup.json，卸载应用后保留） */
    private static final int REQ_PICK_BACKUP = 19;
    private static final String BACKUP_NAME = "midi-renzi-backup.json";
    private final Object backupLock = new Object();
    private String pendingBackup = null;
    private boolean backupRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0D1135"));
        prefs = getSharedPreferences("midi", MODE_PRIVATE);
        String existing = prefs.getString("state", "");
        if (existing != null && existing.length() > 2) scheduleAutoBackup(existing);

        // 只有自动测试打的调试包（build.sh 加 MIDI_DEBUG=1）才打开网页调试，模拟器测试要靠它点按钮；正式包不受影响
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) WebView.setWebContentsDebuggingEnabled(true);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0D1135"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100); // 不跟随系统字体大小，避免排版被撑乱

        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new TtsBridge(), "AndroidTTS");
        web.addJavascriptInterface(new StoreBridge(), "AndroidStore");
        web.addJavascriptInterface(new AsrBridge(), "AndroidASR");

        initTts();
        loadOffline();
        testDir();   // 建好测试文件夹，方便用 adb 推送测试音频
        if (getIntent() != null && getIntent().getBooleanExtra("asrbatch", false)) runBatch();

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
        } else {
            web.loadUrl("file:///android_asset/index.html");
        }
    }

    private void initTts() {
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status != TextToSpeech.SUCCESS) {
                    ttsStatus = "fail";
                    return;
                }
                int r = tts.setLanguage(Locale.SIMPLIFIED_CHINESE);
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    r = tts.setLanguage(Locale.CHINESE);
                }
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsStatus = "nolang";
                    return;
                }
                ttsStatus = "ok";
                String p = pendingText;
                pendingText = null;
                if (p != null) doSpeak(p, pendingRate);
            }
        });
    }

    private void doSpeak(String text, float rate) {
        if (tts == null) return;
        tts.setSpeechRate(rate);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shizi");
    }

    class TtsBridge {
        @JavascriptInterface
        public String status() {
            return ttsStatus;
        }

        @JavascriptInterface
        public String engine() {
            try {
                if (tts == null) return "";
                String def = tts.getDefaultEngine();
                List<TextToSpeech.EngineInfo> list = tts.getEngines();
                for (TextToSpeech.EngineInfo e : list) {
                    if (e.name != null && e.name.equals(def)) return e.label;
                }
                return def == null ? "" : def;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void speak(String text, float rate) {
            if ("ok".equals(ttsStatus)) {
                doSpeak(text, rate);
            } else if ("init".equals(ttsStatus)) {
                pendingText = text;
                pendingRate = rate;
            }
        }

        @JavascriptInterface
        public void stop() {
            if (tts != null) tts.stop();
        }
    }

    class StoreBridge {
        @JavascriptInterface
        public String get() {
            return prefs.getString("state", "");
        }

        @JavascriptInterface
        public void set(String json) {
            prefs.edit().putString("state", json).apply();
            if (json != null && json.length() > 2) scheduleAutoBackup(json);
        }

        @JavascriptInterface
        public boolean hasFileBackup() {
            return Build.VERSION.SDK_INT >= 29;
        }

        /** 奖状图片（PNG 的 base64）存进相册：图片/米迪认字。成功返回 "ok"，安卓 10 以下返回 "" */
        @JavascriptInterface
        public String saveImage(String b64, String name) {
            if (Build.VERSION.SDK_INT < 29 || b64 == null) return "";
            try {
                byte[] bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name == null || name.isEmpty() ? "米迪认字奖状.png" : name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/米迪认字");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return "";
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    if (os == null) return "";
                    os.write(bytes); os.flush();
                }
                return "ok";
            } catch (Throwable e) {
                return "";
            }
        }

        @JavascriptInterface
        public void pickBackup() {
            runOnUiThread(new Runnable() {
                public void run() { openBackupPicker(); }
            });
        }
    }

    private void scheduleAutoBackup(final String json) {
        if (Build.VERSION.SDK_INT < 29) return;
        synchronized (backupLock) {
            pendingBackup = json;
            if (backupRunning) return;
            backupRunning = true;
        }
        new Thread(new Runnable() {
            public void run() {
                while (true) {
                    String data;
                    synchronized (backupLock) {
                        data = pendingBackup;
                        pendingBackup = null;
                        if (data == null) { backupRunning = false; return; }
                    }
                    writePublicBackup(data);
                }
            }
        }).start();
    }

    private void writePublicBackup(String json) {
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            ContentResolver cr = getContentResolver();
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            Uri uri = null;
            String saved = prefs.getString("backup_uri", "");
            if (saved != null && !saved.isEmpty()) {
                try {
                    uri = Uri.parse(saved);
                    try (OutputStream os = cr.openOutputStream(uri, "wt")) {
                        if (os != null) { os.write(bytes); os.flush(); return; }
                    }
                } catch (Throwable ignore) {
                    uri = null;
                }
            }
            Uri collection = MediaStore.Files.getContentUri("external");
            String relDir = Environment.DIRECTORY_DOCUMENTS + "/米迪认字";
            String[] proj = new String[]{ MediaStore.MediaColumns._ID };
            String sel = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?";
            try (Cursor c = cr.query(collection, proj, sel, new String[]{ BACKUP_NAME, relDir + "%" }, null)) {
                if (c != null && c.moveToFirst()) {
                    uri = ContentUris.withAppendedId(collection, c.getLong(0));
                    try (OutputStream os = cr.openOutputStream(uri, "wt")) {
                        if (os != null) {
                            os.write(bytes);
                            os.flush();
                            prefs.edit().putString("backup_uri", uri.toString()).apply();
                            return;
                        }
                    } catch (Throwable ignore) {
                        uri = null;
                    }
                }
            }
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, BACKUP_NAME);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, relDir);
            uri = cr.insert(collection, cv);
            if (uri != null) {
                try (OutputStream os = cr.openOutputStream(uri, "wt")) {
                    if (os != null) {
                        os.write(bytes);
                        os.flush();
                        prefs.edit().putString("backup_uri", uri.toString()).apply();
                    }
                }
            }
        } catch (Throwable ignore) {
            /* 自动备份失败不影响主存档 */
        }
    }

    private void openBackupPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    i.putExtra(DocumentsContract.EXTRA_INITIAL_URI,
                        Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADocuments%2F%E7%B1%B3%E8%BF%AA%E8%AE%A4%E5%AD%97"));
                } catch (Throwable ignore) { }
            }
            startActivityForResult(i, REQ_PICK_BACKUP);
        } catch (Throwable e) {
            js("window.onBackupFile&&onBackupFile(null)");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_PICK_BACKUP) return;
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        new Thread(new Runnable() {
            public void run() {
                try (InputStream is = getContentResolver().openInputStream(uri)) {
                    if (is == null) { js("window.onBackupFile&&onBackupFile(null)"); return; }
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n, total = 0;
                    while ((n = is.read(buf)) > 0) {
                        total += n;
                        if (total > 4 * 1024 * 1024) { js("window.onBackupFile&&onBackupFile(null)"); return; }
                        bos.write(buf, 0, n);
                    }
                    String text = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                    if (uri.toString().contains("midi-renzi-backup")) {
                        try {
                            getContentResolver().takePersistableUriPermission(uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            prefs.edit().putString("backup_uri", uri.toString()).apply();
                        } catch (Throwable ignore) { }
                    }
                    js("window.onBackupFile&&onBackupFile(" + JSONObject.quote(text) + ")");
                } catch (Throwable e) {
                    js("window.onBackupFile&&onBackupFile(null)");
                }
            }
        }).start();
    }

    /* ---------- 语音识别 ---------- */
    class AsrBridge {
        @JavascriptInterface
        public boolean available() {
            return offState != -1 || SpeechRecognizer.isRecognitionAvailable(MainActivity.this);
        }

        @JavascriptInterface
        public String kind() {
            if (offState != -1) return "offline";
            return SpeechRecognizer.isRecognitionAvailable(MainActivity.this) ? "system" : "none";
        }

        @JavascriptInterface
        public void start() {
            runOnUiThread(new Runnable() { public void run() { startAsr(); } });
        }

        @JavascriptInterface
        public void stop() {
            runOnUiThread(new Runnable() { public void run() { stopAsr(); } });
        }
    }

    private void js(final String code) {
        web.post(new Runnable() { public void run() { web.evaluateJavascript(code, null); } });
    }

    private void startAsr() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            asrPending = true;
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
            return;
        }
        if (offState != -1) { startOffline(); return; }
        startSystem();
    }

    private void stopAsr() {
        recId++;
        if (asr != null) asr.cancel();
    }

    /* ---------- 离线识别 ---------- */
    private void loadOffline() {
        offState = 1;
        offLoader = new Thread(new Runnable() {
            public void run() {
                long t0 = SystemClock.elapsedRealtime();
                try {
                    String[] list = getAssets().list("asr");
                    boolean has = false;
                    if (list != null) for (String x : list) if ("model.int8.onnx".equals(x)) has = true;
                    if (!has) { offState = -1; return; }
                    // 模型第一次用时从安装包复制出来（约 79MB，只复制一次）
                    File dir = new File(getFilesDir(), "asr");
                    File ok = new File(dir, "ok-1");
                    if (!ok.exists()) {
                        dir.mkdirs();
                        copyAsset("asr/model.int8.onnx", new File(dir, "model.int8.onnx"));
                        copyAsset("asr/tokens.txt", new File(dir, "tokens.txt"));
                        new FileOutputStream(ok).close();
                    }
                    LibraryLoader.setAutoLoadEnabled(false);
                    System.loadLibrary("onnxruntime");
                    System.loadLibrary("sherpa-onnx-jni");
                    offline = new AsrCore(new File(dir, "model.int8.onnx").getAbsolutePath(),
                            new File(dir, "tokens.txt").getAbsolutePath(), 2);
                    offState = 2;
                    Log.i(TAG, "offline asr ready in " + (SystemClock.elapsedRealtime() - t0) + "ms");
                } catch (Throwable t) {
                    offState = -1;
                    Log.e(TAG, "offline asr failed", t);
                }
            }
        });
        offLoader.setPriority(Thread.MIN_PRIORITY);
        offLoader.start();
    }

    /* ---------- 音量、测试用的工具 ---------- */
    static final String TAG = "MidiASR";

    /** 把一块录音的音量换成 0~1，给网页做声波动效 */
    static String level(short[] b, int n) {
        double sum = 0;
        for (int i = 0; i < n; i++) sum += (double) b[i] * b[i];
        double rms = Math.sqrt(sum / Math.max(1, n));
        double db = 20 * Math.log10(rms + 1);
        double v = (db - 32) / 40;
        v = Math.max(0, Math.min(1, v));
        return String.format(Locale.US, "%.2f", v);
    }

    private File testDir() {
        File d = getExternalFilesDir("asrtest");
        return d != null ? d : new File(getFilesDir(), "asrtest");
    }

    /** 读 16kHz、单声道、16 位的 wav */
    static short[] readWav(File f) throws IOException {
        byte[] b = new byte[(int) f.length()];
        FileInputStream in = new FileInputStream(f);
        int off = 0, n;
        while (off < b.length && (n = in.read(b, off, b.length - off)) > 0) off += n;
        in.close();
        int p = 12, data = 44, size = b.length - 44;
        while (p + 8 <= b.length) {
            int sz = (b[p + 4] & 255) | (b[p + 5] & 255) << 8 | (b[p + 6] & 255) << 16 | (b[p + 7] & 255) << 24;
            if (b[p] == 'd' && b[p + 1] == 'a' && b[p + 2] == 't' && b[p + 3] == 'a') { data = p + 8; size = Math.min(sz, b.length - data); break; }
            p += 8 + sz + (sz & 1);
        }
        short[] s = new short[size / 2];
        for (int i = 0; i < s.length; i++) s[i] = (short) ((b[data + 2 * i] & 255) | (b[data + 2 * i + 1] << 8));
        return s;
    }

    /** 假麦克风：先 0.4 秒轻微底噪，再放测试音频，之后一直是底噪；按真实速度出数据 */
    static class FakeMic {
        final short[] d; final int sr; final boolean realtime; int pos; final int lead; final Random r = new Random(1);
        FakeMic(short[] d, int sr) { this(d, sr, true); }
        FakeMic(short[] d, int sr, boolean realtime) { this.d = d; this.sr = sr; this.realtime = realtime; lead = sr * 4 / 10; }
        int read(short[] b) {
            for (int i = 0; i < b.length; i++) {
                int k = pos - lead;
                int v = (k >= 0 && k < d.length) ? d[k] : 0;
                b[i] = (short) Math.max(-32768, Math.min(32767, v + r.nextInt(61) - 30));
                pos++;
            }
            if (realtime) try { Thread.sleep(b.length * 1000L / sr); } catch (InterruptedException e) { }
            return b.length;
        }
    }

    /** 批量测试：adb 推送 asrtest/batch/*.wav，用 --ez asrbatch true 启动；结果写到 asrtest/results.tsv */
    private void runBatch() {
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (offLoader != null) offLoader.join();
                    File dir = new File(testDir(), "batch");
                    File[] fs = dir.listFiles();
                    if (fs == null || offline == null) { Log.i(TAG, "BATCH_DONE 0 (no files or no model)"); return; }
                    Arrays.sort(fs);
                    PrintWriter out = new PrintWriter(new File(testDir(), "results.tsv"), "UTF-8");
                    int cnt = 0;
                    for (File f : fs) {
                        if (!f.getName().endsWith(".wav")) continue;
                        short[] d = readWav(f);
                        FakeMic fm = new FakeMic(d, 16000, false);
                        Endpointer ep = new Endpointer(16000);
                        short[] buf = new short[800], all = new short[16000 * 9];
                        int len = 0, st = Endpointer.GOING;
                        while (st == Endpointer.GOING) {
                            fm.read(buf);
                            int c = Math.min(buf.length, all.length - len);
                            System.arraycopy(buf, 0, all, len, c);
                            len += c;
                            st = ep.feed(buf, buf.length);
                            if (len >= all.length) st = Endpointer.DONE;
                        }
                        String text = "";
                        long t0 = SystemClock.elapsedRealtime();
                        if (ep.heardSpeech()) {
                            float[] x = new float[len];
                            for (int i = 0; i < len; i++) x[i] = all[i] / 32768f;
                            text = offline.recognize(x, 16000);
                        }
                        long ms = SystemClock.elapsedRealtime() - t0;
                        out.println(f.getName() + "\t" + text + "\t" + ms + "\t" + (ep.heardSpeech() ? 1 : 0) + "\t" + (len * 1000 / 16000));
                        cnt++;
                    }
                    out.close();
                    Log.i(TAG, "BATCH_DONE " + cnt);
                } catch (Throwable t) {
                    Log.e(TAG, "batch failed", t);
                }
            }
        }).start();
    }

    private void copyAsset(String name, File out) throws IOException {
        InputStream in = getAssets().open(name);
        File tmp = new File(out.getPath() + ".tmp");
        OutputStream os = new FileOutputStream(tmp);
        byte[] b = new byte[1 << 16];
        int n;
        while ((n = in.read(b)) > 0) os.write(b, 0, n);
        os.close();
        in.close();
        if (!tmp.renameTo(out)) throw new IOException("rename");
    }

    private void startOffline() {
        if (tts != null) tts.stop();
        final int id = ++recId;
        new Thread(new Runnable() { public void run() { recordAndRecognize(id); } }).start();
    }

    private void recordAndRecognize(int id) {
        try {
            if (offState == 1) {
                js("window.asrState&&asrState('loading')");
                if (offLoader != null) offLoader.join();
            }
            if (id != recId) return;
            if (offState != 2 || offline == null) {   // 离线识别用不了，改用平板自带的
                runOnUiThread(new Runnable() { public void run() { startSystem(); } });
                return;
            }
            int sr = 16000;
            short[] buf = new short[800];          // 每 50 毫秒一块
            short[] all = new short[sr * 9];
            int len = 0, st = Endpointer.GOING;
            Endpointer ep = new Endpointer(sr);
            // 测试用：如果用 adb 推送了 asrtest/mic.wav，就用它代替麦克风（用一次就删掉）
            File fake = new File(testDir(), "mic.wav");
            short[] fakeData = null;
            if (fake.exists()) { fakeData = readWav(fake); fake.delete(); Log.i(TAG, "use test audio " + fakeData.length); }
            AudioRecord ar = null;
            if (fakeData == null) {
                int min = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                ar = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, sr,
                        AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, sr * 2));
                if (ar.getState() != AudioRecord.STATE_INITIALIZED) {
                    ar.release();
                    if (id == recId) js("window.asrError&&asrError('audio')");
                    return;
                }
                ar.startRecording();
            }
            if (id == recId) js("window.asrState&&asrState('listening')");
            FakeMic fm = fakeData == null ? null : new FakeMic(fakeData, sr);
            while (id == recId && st == Endpointer.GOING) {
                int n = fm != null ? fm.read(buf) : ar.read(buf, 0, buf.length);
                if (n <= 0) break;
                int c = Math.min(n, all.length - len);
                System.arraycopy(buf, 0, all, len, c);
                len += c;
                st = ep.feed(buf, n);
                js("window.asrLevel&&asrLevel(" + level(buf, n) + ")");
                if (len >= all.length) st = Endpointer.DONE;
            }
            if (ar != null) { ar.stop(); ar.release(); }
            if (id != recId) return;
            if (!ep.heardSpeech()) { Log.i(TAG, "no speech"); js("window.asrError&&asrError('nospeech')"); return; }
            js("window.asrState&&asrState('processing')");
            float[] f = new float[len];
            for (int i = 0; i < len; i++) f[i] = all[i] / 32768f;
            long t0 = SystemClock.elapsedRealtime();
            String text = offline.recognize(f, sr);
            Log.i(TAG, "result \"" + text + "\" audio=" + (len * 1000 / sr) + "ms decode=" + (SystemClock.elapsedRealtime() - t0) + "ms");
            if (id != recId) return;
            JSONArray a = new JSONArray();
            a.put(text);
            js("window.asrResult&&asrResult(" + JSONObject.quote(a.toString()) + ")");
        } catch (Throwable t) {
            Log.e(TAG, "record failed", t);
            if (id == recId) js("window.asrError&&asrError('start')");
        }
    }

    /* ---------- 平板自带的语音识别（备用） ---------- */
    private void startSystem() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { js("window.asrError&&asrError('none')"); return; }
        if (tts != null) tts.stop();
        try {
            if (asr == null) {
                asr = SpeechRecognizer.createSpeechRecognizer(this);
                asr.setRecognitionListener(asrListener);
            } else {
                asr.cancel();
            }
            Intent it = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            it.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            it.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN");
            it.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
            it.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            it.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
            asr.startListening(it);
        } catch (Exception e) {
            js("window.asrError&&asrError('start')");
        }
    }

    private final RecognitionListener asrListener = new RecognitionListener() {
        public void onReadyForSpeech(Bundle b) { js("window.asrState&&asrState('listening')"); }
        public void onBeginningOfSpeech() { }
        public void onRmsChanged(float v) { }
        public void onBufferReceived(byte[] b) { }
        public void onEndOfSpeech() { js("window.asrState&&asrState('processing')"); }
        public void onError(int e) { js("window.asrError&&asrError('" + e + "')"); }
        public void onResults(Bundle b) {
            ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            JSONArray a = new JSONArray();
            if (r != null) for (String x : r) a.put(x);
            js("window.asrResult&&asrResult(" + JSONObject.quote(a.toString()) + ")");
        }
        public void onPartialResults(Bundle b) { }
        public void onEvent(int t, Bundle b) { }
    };

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code != 7) return;
        boolean ok = res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED;
        if (ok && asrPending) startAsr();
        else if (!ok) js("window.asrError&&asrError('perm')");
        asrPending = false;
    }

    /** 返回键交给网页处理：先关弹窗、再退出练习、再回首页，最后才退出应用 */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.appBack ? window.appBack() : 'exit'", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String v) {
                if (v == null || v.contains("exit")) MainActivity.super.onBackPressed();
            }
        });
    }

    /** 只开一个米迪：从桌面、安装完的“打开”、通知等再次打开时回到已经开着的这一个，
     *  不叠出第二个页面（两个页面同时存档会互相覆盖孩子的进度）。 */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("asrbatch", false)) runBatch();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    /* ---------- 防止休眠锁屏 ----------
     * 应用在前台时屏幕一直亮着、不会自动锁屏；切到别的应用、回到桌面或按电源键后，平板照常休眠。 */
    private void stayAwake() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onResume() {
        super.onResume();
        stayAwake();
    }

    @Override
    protected void onPause() {
        super.onPause();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (tts != null) tts.stop();
        stopAsr();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (asr != null) asr.destroy();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
