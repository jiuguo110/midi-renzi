#!/usr/bin/env bash
# GitHub Actions 里模拟器开好以后跑这个：装调试包，再用 emu.cjs 点一遍。装不上也写一份结果，报告里能看到原因。
mkdir -p emu-out
adb wait-for-device
adb shell getprop ro.product.cpu.abilist
if ! adb install -r midi-debug.apk > emu-out/install.txt 2>&1; then
  cat emu-out/install.txt
  python3 -c "import json;print(json.dumps({'suite':'android','fatal':'装 App 失败：'+open('emu-out/install.txt',encoding='utf-8',errors='replace').read(),'tests':[]},ensure_ascii=False))" > emu-out/android.json
  exit 0
fi
node tools/emutest/emu.cjs emu-out
