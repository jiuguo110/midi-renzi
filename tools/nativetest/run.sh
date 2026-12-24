#!/usr/bin/env bash
# 模拟器开好以后跑：装上调试包，点一遍，结果放在 native-out/
set -eo pipefail
mkdir -p native-out; adb install -r midi-native-debug.apk; python3 -u tools/nativetest/emu.py 2>&1 | tee native-out/log.txt
