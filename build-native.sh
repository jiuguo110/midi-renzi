#!/usr/bin/env bash
# 打原生版的安装包（不用 Gradle，和 build.sh 一样只用安卓 SDK 的命令行工具）。网页版还是用 build.sh，两边互不影响。
#   BT / ANDROID_JAR          和 build.sh 一样
#   KEYSTORE / KEYSTORE_PASS  签名钥匙；没有就在本地生成一把 midi-trial.jks（不提交）。试用版只用试用钥匙，不要用正式钥匙
#   MIDI_DEBUG=1              给模拟器测试用：多一个测试接口，不带 arm64 的识别库
#   MIDI_OFFICIAL=1           用正式的包名（cn.midi.renzi），只用来测“从网页版原地升级”，不发给用户
# 默认打“试用版”：包名 cn.midi.renzi.yuansheng，名字“米迪原生试用”，和孩子平板上的“米迪认字”装在一起，互不影响。
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"; : "${BT:?要写 build-tools 目录}" "${ANDROID_JAR:?要写 android.jar}"
VERSION_CODE="${VERSION_CODE:-1}"; VERSION_NAME="${VERSION_NAME:-试用$VERSION_CODE}"
SRC="$ROOT/app/src/main"; N="$ROOT/native"; OUT="$ROOT/build-out/native"; APK="$ROOT/${OUT_NAME:-米迪原生试用.apk}"
rm -rf "${OUT:?}"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/assets"
if [ "${MIDI_OFFICIAL:-}" = 1 ]; then LABEL="米迪认字"; REN=(); else LABEL="米迪原生试用"; REN=(--rename-manifest-package cn.midi.renzi.yuansheng); fi

KS="${KEYSTORE:-$ROOT/midi-trial.jks}"; PASS="${KEYSTORE_PASS:-android}"; ALIAS="${KEY_ALIAS:-midi}"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storetype PKCS12 -alias "$ALIAS" -keyalg RSA -keysize 2048 -validity 36500 -storepass "$PASS" -keypass "$PASS" -dname "CN=Midi Trial" >/dev/null

# 清单、图标、识别模型和网页版共用；网页（index.html）和它的数据不带
sed -e 's#<manifest #<manifest package="cn.midi.renzi" #' -e "s#@string/app_name#$LABEL#" "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"
cp -r "$N/assets/." "$OUT/assets/"; cp -r "$SRC/assets/asr" "$OUT/assets/asr"
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$ANDROID_JAR" --manifest "$OUT/AndroidManifest.xml" -A "$OUT/assets" -0 onnx -0 bin --auto-add-overlay \
  --min-sdk-version 21 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" ${REN[@]+"${REN[@]}"} \
  $([ "${MIDI_DEBUG:-}" = 1 ] && echo --debug-mode) "$OUT/res.zip"

J=("$N/java" "$SRC/java/com"); [ "${MIDI_DEBUG:-}" = 1 ] && J+=("$N/debug")
javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR:$BT/core-lambda-stubs.jar" -d "$OUT/classes" \
  $(find "${J[@]}" -name '*.java') "$SRC"/java/cn/midi/renzi/{AsrCore,Endpointer}.java
"$BT/d8" --release --min-api 21 --lib "$ANDROID_JAR" --output "$OUT" $(find "$OUT/classes" -name '*.class')
(cd "$OUT" && zip -q -j unsigned.apk classes*.dex)
if [ "${MIDI_DEBUG:-}" != 1 ]; then mkdir -p "$OUT/so" && cp -r "$SRC/jniLibs" "$OUT/so/lib" && (cd "$OUT/so" && zip -q -r ../unsigned.apk lib); fi
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$PASS" --key-pass "pass:${KEY_PASS:-$PASS}" --ks-key-alias "$ALIAS" --out "$OUT/signed.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$OUT/signed.apk"; mv -f "$OUT/signed.apk" "$APK"; echo "打包完成：$APK（$(($(wc -c < "$APK") / 1048576)) MB，程序 $(cat "$OUT"/classes*.dex | wc -c | awk '{printf "%d KB", $1/1024}')）"
