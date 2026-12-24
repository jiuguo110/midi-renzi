package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.view.View;

import cn.midi.renzi.core.Rest;

/** 休息画面、睡觉时间画面：盖在孩子的画面上面，家长确认的弹窗还在它上面。 */
final class RestUi {
    private RestUi() { }
    private static Txt clock; private static boolean over;
    private static final Runnable SEC = new Runnable() { public void run() { if (!Rest.on || !Rest.mode.equals("rest")) return; int l = Rest.left(); if (clock != null) clock.html(Rest.mmss(l)); if (l <= 0) { draw(); Voice.say("休息好啦！我们继续吧。"); } else App.H.postDelayed(this, 1000); } };
    static void show(String mode) { App.closeModal(); App.toast.setAlpha(0); draw(); App.rest.setVisibility(View.VISIBLE); App.H.removeCallbacks(SEC); if (mode.equals("rest")) App.H.postDelayed(SEC, 1000); }
    static void draw() {
        boolean night = Rest.mode.equals("night"); over = !night && Rest.left() <= 0; clock = null; Art.Midi m = Art.midi(over ? "joy" : "happy", "w" + n(Math.min(land ? 150 : 200, W * .4)) + " sc"); Box in = col("ic g14 p20", over ? m : box("over", m, floaty(text("Z<small>z</small>", "f44 fw9 c#9FD8FF sc se mt4 at104,14"), 8, 6, 2600, 0)));
        if (night) { in.addView(text("该睡觉啦", "f40 fw9 c#FFD23F")); in.addView(text("现在是睡觉时间，米迪也要睡觉了。<br>明天再来玩吧！", "f22 fw7 tc lh1.5")); in.addView(id(btn("ghost sm", "大人允许今晚再用一会儿", RestUi::key), "restkey")); }
        else if (over) { in.addView(text("休息好啦！", "f40 fw9 c#FFD23F")); in.addView(text("眼睛舒服多了，我们继续吧。", "f22 fw7 tc")); in.addView(id(on(say(row("jc g14 mnw260 h120 p0,44 r60 b6#fff bg#FF6B6B sh10#B83E4E glow50#FF6B6B73", Art.pic("ico.play", "w48"), text("继续", "f48 fw9 c#fff one")), "继续"), () -> { Sfx.play("ok"); Rest.end(); }), "restgo")); }
        else { in.addView(text("休息一下吧", "f40 fw9 c#FFD23F")); in.addView(text("玩了好一会儿啦！站起来动一动，<br>看看窗外远处的树和天空。", "f22 fw7 tc lh1.5")); clock = text(Rest.mmss(Rest.left()), "f64 fw9 c#fff ls3"); in.addView(clock); in.addView(id(btn("ghost sm", "大人提前结束休息", RestUi::key), "restkey")); }
        Box bg = col("jc ic bg#0B1038>#1B1450", in); bg.setClickable(true); App.rest.removeAllViews(); App.rest.addView(scroll(bg, ""), new android.widget.FrameLayout.LayoutParams(-1, -1));
    }
    private static void key() { Gate.ask(Rest.mode.equals("night") ? "已经过了睡觉时间，让孩子今晚再用一会儿" : "提前结束休息，让孩子接着用", Rest::end); }
}
