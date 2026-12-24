#!/usr/bin/env bash
# 打安装包（不用 Gradle，只用安卓 SDK 的命令行工具）。
#   BT / ANDROID_JAR          build-tools 目录、platform 里的 android.jar；不写就找 ~/Library/Android/sdk
#   MIDI_OFFICIAL=1           打“正式版”：包名 cn.midi.renzi，名字“米迪认字”，直接盖在孩子平板上的旧版上，进度都在。发新版本就用它
#   KEYSTORE / KEYSTORE_PASS / KEY_ALIAS / KEY_PASS  签名钥匙。试用版没写就在本地生成一把 midi-trial.jks（不提交）；
#                             正式版没写就读 keystore.properties，找不到原来的钥匙会直接停下，不会生成新的（新钥匙装不到旧版上，进度会丢）
#   MIDI_DEBUG=1              给模拟器测试用：多一个测试接口，不带 arm64 的识别库
# 默认打“试用版”：包名 cn.midi.renzi.yuansheng，名字“米迪原生试用”，和孩子平板上的“米迪认字”装在一起，互不影响。
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
BT="${BT:-$HOME/Library/Android/sdk/build-tools/35.0.0}"; ANDROID_JAR="${ANDROID_JAR:-$HOME/Library/Android/sdk/platforms/android-35/android.jar}"
[ -x "$BT/aapt2" ] && [ -f "$ANDROID_JAR" ] || { echo "没找到安卓 SDK，请写 BT 和 ANDROID_JAR"; exit 1; }
# 正式版的版本号：每次发新版，OFFICIAL_CODE 加 1
OFFICIAL_CODE=26; OFFICIAL_NAME=3.0.0
if [ "${MIDI_OFFICIAL:-}" = 1 ]; then VERSION_CODE="${VERSION_CODE:-$OFFICIAL_CODE}"; VERSION_NAME="${VERSION_NAME:-$OFFICIAL_NAME}"; OUT_NAME="${OUT_NAME:-米迪认字.apk}"; fi
VERSION_CODE="${VERSION_CODE:-1}"; VERSION_NAME="${VERSION_NAME:-试用$VERSION_CODE}"
SRC="$ROOT/app/src/main"; N="$ROOT/native"; OUT="$ROOT/build-out/native"; APK="$ROOT/${OUT_NAME:-米迪原生试用.apk}"
rm -rf "${OUT:?}"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/assets"
if [ "${MIDI_OFFICIAL:-}" = 1 ]; then LABEL="米迪认字"; REN=(); else LABEL="米迪原生试用"; REN=(--rename-manifest-package cn.midi.renzi.yuansheng); fi

if [ "${MIDI_OFFICIAL:-}" = 1 ]; then
  if [ -z "${KEYSTORE:-}" ] && [ -f "$ROOT/keystore.properties" ]; then
    prop() { sed -n "s/^[[:space:]]*$1[[:space:]]*=//p" "$ROOT/keystore.properties" | head -1 | tr -d '\r'; }
    KEYSTORE="$(prop storeFile)"; KEYSTORE_PASS="$(prop storePassword)"; KEY_ALIAS="$(prop keyAlias)"; KEY_PASS="$(prop keyPassword)"
    case "$KEYSTORE" in /*) ;; *) KEYSTORE="$ROOT/$KEYSTORE" ;; esac
  fi
  [ -n "${KEYSTORE:-}" ] && [ -f "$KEYSTORE" ] || { echo "正式版要用原来的签名钥匙，没有找到，先停下（用新钥匙打的包装不到旧版上，孩子的进度会丢）"; exit 1; }
fi
KS="${KEYSTORE:-$ROOT/midi-trial.jks}"; PASS="${KEYSTORE_PASS:-android}"; ALIAS="${KEY_ALIAS:-midi}"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storetype PKCS12 -alias "$ALIAS" -keyalg RSA -keysize 2048 -validity 36500 -storepass "$PASS" -keypass "$PASS" -dname "CN=Midi Trial" >/dev/null

# 清单、图标、识别模型在 app/src/main，字库在 native/assets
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
