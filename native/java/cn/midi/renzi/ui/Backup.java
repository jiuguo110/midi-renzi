package cn.midi.renzi.ui;

import static cn.midi.renzi.core.Core.*;

import cn.midi.renzi.core.Core;
import cn.midi.renzi.core.Json;
import cn.midi.renzi.core.Obj;

/** 从备份码或备份文件恢复。先问一声再换。 */
final class Backup {
    private Backup() { }
    static void restore(String raw, final boolean welcome) {
        if (raw == null || raw.isEmpty()) { App.toast("读取备份文件失败"); return; } Object o; try { o = Json.parse(raw.trim()); } catch (RuntimeException e) { o = null; } final Obj b = o instanceof Obj ? (Obj) o : null;
        if (b != null && b.arr("kids") != null && !b.arr("kids").isEmpty()) { App.confirm("这是 " + b.arr("kids").size() + " 个孩子的备份码。用它替换这台设备上所有孩子的进度？", "恢复", () -> { useWorld(b); rebuildCustom(); save(); App.toast("已恢复"); if (welcome) Home.show(); else Parent.show("kids"); }); return; }
        if (b == null || b.obj("cards") == null) { App.toast("备份码不对，请完整复制"); return; }
        App.confirm(kids().size() > 1 ? "用备份码替换“" + kidName(S) + "”现在的进度？" : "用备份码替换现在的进度？", "恢复", () -> { importKid(b); App.toast("已恢复"); if (welcome) Home.show(); else Parent.show("stats"); });
    }
}
