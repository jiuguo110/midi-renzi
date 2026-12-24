package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;
import static cn.midi.renzi.ui.Ui.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.widget.ImageView;

import cn.midi.renzi.core.Reward;
import cn.midi.renzi.core.U;

import java.util.ArrayList;
import java.util.List;

/** 奖状：A4 横版的一张图，写着孩子的名字和理由，能存进相册拿去打印。 */
final class Cert {
    private Cert() { }
    static void show(String k, String b) {
        Reward.Cert r = Reward.certReason(k, b); if (r == null) { App.toast("先认几个字，再来领奖状"); return; }
        final Bitmap bm = draw(r); ImageView im = new ImageView(ctx); im.setImageBitmap(bm); im.setAdjustViewBounds(true); im.setScaleType(ImageView.ScaleType.FIT_XY); say(im, "奖状：" + r.text); St.apply(im, "w* ar1.4134 noshr"); boolean can = Store.hasFileBackup();
        App.modal(true, text("奖状 · " + r.label, "f22 fw8 tc"), im, text(can ? "保存到相册后可以拿去打印，贴在墙上。" : "这台平板的系统版本不能直接保存，请截图后打印。", "f14 c#AAB3E0 tc"), box("wrap jc g12", id(btn("go", can ? "保存到相册" : "知道了", () -> { if (!can) { App.closeModal(); return; } boolean ok = Store.saveImage(bm, "米迪认字奖状-" + kidName(S) + "-" + U.today() + ".png"); App.toast(ok ? "保存好了：相册 → 米迪认字" : "没保存成功，请截图"); if (ok) App.closeModal(); }), "certsave"), id(btn("ghost", "关闭", App::closeModal), "mclose"))); Voice.say("恭喜你，得到一张奖状！");
    }
    private static void star(Canvas g, Paint p, float x, float y, float r, int c) { Path a = new Path(); for (int i = 0; i < 10; i++) { double t = -Math.PI / 2 + i * Math.PI / 5; float q = i % 2 == 1 ? r * .45f : r, u = x + q * (float) Math.cos(t), v = y + q * (float) Math.sin(t); if (i == 0) a.moveTo(u, v); else a.lineTo(u, v); } a.close(); p.setStyle(Paint.Style.FILL); p.setColor(c); g.drawPath(a, p); }
    /** 一行放不下就换行；标点不放在行首 */
    static List<String> wrap(Paint p, String s, float max) { List<String> l = new ArrayList<>(); String cur = ""; for (String c : U.chars(s)) if (p.measureText(cur + c) > max && !cur.isEmpty()) { if ("，。！、".contains(c)) { l.add(cur + c); cur = ""; } else { l.add(cur); cur = c; } } else cur += c; if (!cur.isEmpty()) l.add(cur); return l; }
    static Bitmap draw(Reward.Cert r) {
        int w = 1600, h = 1132; Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas g = new Canvas(b); Paint p = new Paint(1); Typeface f = Typeface.create("serif", Typeface.NORMAL), fb = Typeface.create("serif", Typeface.BOLD); g.drawColor(0xFFFFF8E7);
        p.setStyle(Paint.Style.STROKE); p.setColor(0xFFC0392B); p.setStrokeWidth(22); g.drawRect(30, 30, w - 30, h - 30, p); p.setColor(0xFFE0A93B); p.setStrokeWidth(6); g.drawRect(62, 62, w - 62, h - 62, p); for (int[] q : new int[][]{{110, 110}, {w - 110, 110}, {110, h - 110}, {w - 110, h - 110}}) star(g, p, q[0], q[1], 26, 0xFFE0A93B); for (int i = 0; i < 9; i++) star(g, p, 560 + i * 60, 96, i % 2 == 1 ? 9 : 13, 0xFFF2C14E);
        p.setStyle(Paint.Style.FILL); p.setColor(0xFFC0392B); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(fb); p.setTextSize(150); g.drawText("奖　状", w / 2f, 300, p); p.setTextAlign(Paint.Align.LEFT); p.setColor(0xFF2B1D0E); p.setTextSize(66); g.drawText(kidName(S) + " 小朋友：", 200, 440, p);
        p.setTypeface(f); p.setTextSize(58); int i = 0; for (String l : wrap(p, "　　" + r.text + "特发此状，继续加油！", w - 400)) g.drawText(l, 200, 540 + i++ * 88, p); p.setTextAlign(Paint.Align.RIGHT); p.setTypeface(fb); p.setTextSize(54); g.drawText("米迪认字", w - 220, h - 250, p); String[] d = U.today().split("-"); p.setTypeface(f); p.setTextSize(46); g.drawText(d[0] + " 年 " + Integer.parseInt(d[1]) + " 月 " + Integer.parseInt(d[2]) + " 日", w - 200, h - 150, p);
        float x = w - 330, y = h - 268; p.setStyle(Paint.Style.STROKE); p.setColor(0x99D6362B); p.setStrokeWidth(7); g.drawCircle(x, y, 70, p); p.setStrokeWidth(2.5f); g.drawCircle(x, y, 60, p); star(g, p, x, y, 40, 0x99D6362B);   // 红色圆章盖在“米迪认字”上，不压日期
        g.save(); g.translate(150, h - 400); Svg.of(Art.s("midi.joy"), -1).draw(g, 300, 300, null); g.restore(); return b;
    }
}
