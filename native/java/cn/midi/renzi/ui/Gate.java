package cn.midi.renzi.ui;

import static cn.midi.renzi.ui.Ui.*;

import android.widget.EditText;

import cn.midi.renzi.core.U;

/** 家长确认：答对一道乘法题。 */
final class Gate {
    private Gate() { }
    static int ans;
    /** note：为什么要大人确认；空的就是进家长区 */
    static void ask(String note, final Runnable ok) {
        int a = 6 + U.rnd(4), b = 6 + U.rnd(4); ans = a * b; final EditText in = input("", "填数字", 3, true); in.setTag("gate"); St.apply(in, "w160 sc"); in.setGravity(android.view.Gravity.CENTER); in.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, px(24));
        final Runnable go = () -> { if (in.getText().toString().trim().equals("" + ans)) { App.closeModal(); ok.run(); } else { in.setText(""); App.toast("不对哦，再算一算"); } };
        in.setOnEditorActionListener((v, k, e) -> { go.run(); return true; });
        App.modal(true, text(note.isEmpty() ? "家长区" : "请大人确认", "f22 fw8 tc"), note.isEmpty() ? null : text(note, "f15 tc"), text("请大人回答：" + a + " × " + b + " = ?", "f19 tc"), in, box("wrap g12 jc", id(btn("go", note.isEmpty() ? "进入" : "确认", go), "gateok"), id(btn("ghost", "取消", App::closeModal), "mclose")));
        in.postDelayed(() -> { in.requestFocus(); ((android.view.inputmethod.InputMethodManager) App.act.getSystemService(android.app.Activity.INPUT_METHOD_SERVICE)).showSoftInput(in, 0); }, 200);
    }
}
