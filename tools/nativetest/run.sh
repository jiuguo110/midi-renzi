#!/usr/bin/env bash
# 模拟器开好以后跑。PART=一天的任务 / 各个画面：装调试包点一遍，分两台同时跑；PART=升级：从 2.6.2 原地升级，并比打开快慢、占内存。结果放在 native-out/
set -eo pipefail
mkdir -p native-out
# 模拟器的桌面偶尔弹“Pixel Launcher 没有响应”，挡住我们的画面。不让系统弹这种窗；真的闪退看崩溃记录
adb shell settings put global hide_error_dialogs 1; adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null
if [ "$PART" = 升级 ]; then python3 -u tools/nativetest/upgrade.py 2>&1 | tee native-out/log_upgrade.txt
else adb install -r midi-native-debug.apk; python3 -u tools/nativetest/emu.py 2>&1 | tee native-out/log.txt; fi
