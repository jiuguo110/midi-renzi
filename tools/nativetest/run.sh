#!/usr/bin/env bash
# 模拟器开好以后跑。PART=点一遍：装调试包点一遍；PART=升级：从网页版原地升级，并比打开快慢、占内存。结果放在 native-out/
set -eo pipefail
mkdir -p native-out
if [ "$PART" = 升级 ]; then python3 -u tools/nativetest/upgrade.py 2>&1 | tee native-out/log_upgrade.txt
else adb install -r midi-native-debug.apk; python3 -u tools/nativetest/emu.py 2>&1 | tee native-out/log.txt; fi
