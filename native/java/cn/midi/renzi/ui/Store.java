package cn.midi.renzi.ui;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** 存档。放在应用自己的存储里（和网页版同一个位置、同一种格式），同时自动备份一份到“文档/米迪认字”，卸载了也还在。
 *  试用包备份到另一个文件夹，不会盖掉孩子正在用的那一份。 */
public final class Store {
    private Store() { }
    static final int REQ = 19; private static final String NAME = "midi-renzi-backup.json"; private static Activity act; private static SharedPreferences pf; private static final Object LOCK = new Object(); private static String pend; private static boolean busy; static String folder = "米迪认字";
    public static void init(Activity a) { act = a; pf = a.getSharedPreferences("midi", Activity.MODE_PRIVATE); if (trial()) folder = "米迪原生试用"; String s = get(); if (s.length() > 2) backup(s); }
    /** 是不是和正式版并排装的试用包 */
    static boolean trial() { return act != null && !act.getPackageName().equals("cn.midi.renzi"); }
    public static String get() { String s = pf.getString("state", ""); return s == null ? "" : s; }
    public static void set(String j) { pf.edit().putString("state", j).apply(); if (j.length() > 2) backup(j); }
    static boolean hasFileBackup() { return Build.VERSION.SDK_INT >= 29; }

    private static void backup(String j) {
        if (!hasFileBackup()) return; synchronized (LOCK) { pend = j; if (busy) return; busy = true; }
        new Thread(() -> { while (true) { String d; synchronized (LOCK) { d = pend; pend = null; if (d == null) { busy = false; return; } } try { write(d); } catch (Throwable e) { /* 自动备份失败不影响主存档 */ } } }).start();
    }
    private static boolean into(Uri u, byte[] b) { try (OutputStream o = act.getContentResolver().openOutputStream(u, "wt")) { if (o == null) return false; o.write(b); o.flush(); return true; } catch (Throwable e) { return false; } }
    private static void write(String j) {
        ContentResolver cr = act.getContentResolver(); byte[] b = j.getBytes(StandardCharsets.UTF_8); String sv = pf.getString("backup_uri", ""); if (sv != null && !sv.isEmpty() && into(Uri.parse(sv), b)) return;
        Uri all = MediaStore.Files.getContentUri("external"); String dir = Environment.DIRECTORY_DOCUMENTS + "/" + folder, sel = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?"; Uri u = null;
        try (Cursor c = cr.query(all, new String[]{MediaStore.MediaColumns._ID}, sel, new String[]{NAME, dir + "%"}, null)) { if (c != null && c.moveToFirst()) u = ContentUris.withAppendedId(all, c.getLong(0)); }
        if (u == null || !into(u, b)) { ContentValues v = new ContentValues(); v.put(MediaStore.MediaColumns.DISPLAY_NAME, NAME); v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json"); v.put(MediaStore.MediaColumns.RELATIVE_PATH, dir); u = cr.insert(all, v); if (u == null || !into(u, b)) return; }
        pf.edit().putString("backup_uri", u.toString()).apply();
    }
    /** 图片存进相册：图片/米迪认字。安卓 10 以下返回 false */
    static boolean saveImage(android.graphics.Bitmap bm, String name) {
        if (Build.VERSION.SDK_INT < 29) return false;
        try { ContentValues v = new ContentValues(); v.put(MediaStore.MediaColumns.DISPLAY_NAME, name); v.put(MediaStore.MediaColumns.MIME_TYPE, "image/png"); v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/米迪认字"); Uri u = act.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v); if (u == null) return false; try (OutputStream o = act.getContentResolver().openOutputStream(u)) { return o != null && bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o); } } catch (Throwable e) { return false; }
    }

    /* ---------- 选一个备份文件恢复 ---------- */
    interface Got { void got(String text); } private static Got got;
    static void pick(Got g) {
        got = g; try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*"); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            if (Build.VERSION.SDK_INT >= 26) i.putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADocuments%2F%E7%B1%B3%E8%BF%AA%E8%AE%A4%E5%AD%97")); act.startActivityForResult(i, REQ);
        } catch (Throwable e) { done(null); }
    }
    private static void done(final String t) { act.runOnUiThread(() -> { Got g = got; got = null; if (g != null) g.got(t); }); }
    public static void result(int req, int res, Intent d) {
        if (req != REQ || res != Activity.RESULT_OK || d == null || d.getData() == null) return; final Uri u = d.getData();
        new Thread(() -> { try (InputStream in = act.getContentResolver().openInputStream(u)) {
            if (in == null) { done(null); return; } ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) { o.write(b, 0, n); if (o.size() > 4 << 20) { done(null); return; } }
            // 正式版：以后的自动备份接着写这个文件。试用包只读不写，免得改到孩子正在用的那份
            if (!trial() && u.toString().contains("midi-renzi-backup")) try { act.getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION); pf.edit().putString("backup_uri", u.toString()).apply(); } catch (Throwable e) { /* 没给长期权限也能恢复 */ }
            done(new String(o.toByteArray(), StandardCharsets.UTF_8));
        } catch (Throwable e) { done(null); } }).start();
    }
}
