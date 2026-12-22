#!/usr/bin/env bash
# 不用 Gradle，直接用安卓 SDK 的命令行工具打包米迪认字。
# 需要：JDK（javac）、zip、Android SDK 的 build-tools 和 platform（android.jar）。
#   BT          build-tools 目录（里面有 aapt2、d8、zipalign、apksigner）
#   ANDROID_JAR platform 里的 android.jar
#   签名配置    优先读取仓库根目录 keystore.properties（不提交），也可用环境变量
#               KEYSTORE / KEYSTORE_PASS / KEY_ALIAS / KEY_PASS 覆盖；
#               未配置时首次打包会在根目录自动生成本地调试钥匙 midi.jks。
#   MIDI_DEBUG=1  打调试包（可以远程调试网页），只给 GitHub Actions 的模拟器测试用，不要发给孩子
# 例：BT=~/Library/Android/sdk/build-tools/35.0.0 ANDROID_JAR=~/Library/Android/sdk/platforms/android-35/android.jar ./build.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
if [ -z "${BT:-}" ]; then
  if [ -d "$HOME/Library/Android/sdk/build-tools/35.0.0" ]; then BT="$HOME/Library/Android/sdk/build-tools/35.0.0"
  else BT="$HOME/sdk/android-15"; fi
fi
if [ -z "${ANDROID_JAR:-}" ]; then
  if [ -f "$HOME/Library/Android/sdk/platforms/android-35/android.jar" ]; then ANDROID_JAR="$HOME/Library/Android/sdk/platforms/android-35/android.jar"
  else ANDROID_JAR="$HOME/sdk/android-35/android.jar"; fi
fi
PKG="cn.midi.renzi"
VERSION_CODE="${VERSION_CODE:-25}"
VERSION_NAME="${VERSION_NAME:-2.6.2}"
SRC="$ROOT/app/src/main"
OUT="$ROOT/build-out"
APK="$ROOT/米迪认字.apk"

rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes"

# 0. 网页：用 src/ 里的源文件合成 dist/米迪认字.html，并复制进 app/src/main/assets/index.html
python3 "$ROOT/tools/build_html.py"

# 1. 签名钥匙：优先读取本地 keystore.properties 或环境变量，首次打包自动生成（正式包请妥善备份同一把钥匙，丢了就不能覆盖安装）
KS_FILE="${KEYSTORE:-}"
KS_PASS="${KEYSTORE_PASS:-}"
KS_ALIAS="${KEY_ALIAS:-}"
KS_KPASS="${KEY_PASS:-}"
if [ -f "$ROOT/keystore.properties" ]; then
  while IFS='=' read -r k v; do
    k="$(printf '%s' "$k" | tr -d '[:space:]')"
    v="$(printf '%s' "$v" | tr -d '\r')"
    case "$k" in
      storeFile)     [ -z "$KS_FILE" ]  && KS_FILE="$v" ;;
      storePassword) [ -z "$KS_PASS" ]  && KS_PASS="$v" ;;
      keyAlias)      [ -z "$KS_ALIAS" ] && KS_ALIAS="$v" ;;
      keyPassword)   [ -z "$KS_KPASS" ] && KS_KPASS="$v" ;;
    esac
  done < "$ROOT/keystore.properties"
fi
KS_FILE="${KS_FILE:-$ROOT/midi.jks}"
case "$KS_FILE" in /*) ;; *) KS_FILE="$ROOT/$KS_FILE" ;; esac
KS_ALIAS="${KS_ALIAS:-midi}"
KS_PASS="${KS_PASS:-android}"
KS_KPASS="${KS_KPASS:-$KS_PASS}"
if [ ! -f "$KS_FILE" ]; then
  echo "未找到签名钥匙，正在本地生成新钥匙：$KS_FILE"
  keytool -genkeypair -keystore "$KS_FILE" -storetype PKCS12 -alias "$KS_ALIAS" -keyalg RSA -keysize 2048 \
    -validity 36500 -storepass "$KS_PASS" -keypass "$KS_KPASS" -dname "CN=Midi Renzi" >/dev/null
fi

# 2. 清单：补上包名
sed "s#<manifest #<manifest package=\"$PKG\" #" "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"

# 3. 资源和网页
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" --manifest "$OUT/AndroidManifest.xml" \
  -A "$SRC/assets" -0 onnx --java "$OUT/gen" --auto-add-overlay \
  --min-sdk-version 21 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  $([ "${MIDI_DEBUG:-}" = "1" ] && echo --debug-mode) "$OUT/res.zip"

# 4. 编译 Java，转成 dex
javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" $(find "$SRC/java" "$OUT/gen" -name '*.java')
"$BT/d8" --release --min-api 21 --lib "$ANDROID_JAR" --output "$OUT" $(find "$OUT/classes" -name '*.class')

# 5. 合成、对齐、签名
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT" && zip -q -j unsigned.apk classes.dex)
# 离线语音识别的运行库（sherpa-onnx + onnxruntime，arm64）
# 调试包（模拟器测试用）不放 arm64 识别库：电脑上的模拟器是 x86_64，放了装不上；识别不可用时 App 会自动改成大人判断
if [ -d "$SRC/jniLibs" ] && [ "${MIDI_DEBUG:-}" != "1" ]; then
  mkdir -p "$OUT/native" && cp -r "$SRC/jniLibs" "$OUT/native/lib"
  (cd "$OUT/native" && zip -q -r ../unsigned.apk lib)
fi
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$KS_FILE" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_KPASS" --ks-key-alias "$KS_ALIAS" \
  --out "$OUT/signed.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$OUT/signed.apk"
mv -f "$OUT/signed.apk" "$APK"   # 先用英文名签名再改名，避免某些系统把中文文件名写成问号
echo "打包完成：$APK"
