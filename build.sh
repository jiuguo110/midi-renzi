#!/usr/bin/env bash
# 不用 Gradle，直接用安卓 SDK 的命令行工具打包米迪认字。
# 需要：JDK（javac）、zip、Android SDK 的 build-tools 和 platform（android.jar）。
#   BT          build-tools 目录（里面有 aapt2、d8、zipalign、apksigner）
#   ANDROID_JAR platform 里的 android.jar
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
VERSION_CODE="${VERSION_CODE:-17}"
VERSION_NAME="${VERSION_NAME:-2.2-beta1}"
SRC="$ROOT/app/src/main"
OUT="$ROOT/build-out"
APK="$ROOT/米迪认字.apk"

rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes"

# 0. 网页：用 src/ 里的源文件合成 dist/米迪认字.html，并复制进 app/src/main/assets/index.html
python3 "$ROOT/tools/build_html.py"

# 1. 签名钥匙：第一次打包时生成，以后一直用同一把（丢了就不能覆盖安装）
if [ ! -f "$ROOT/midi.jks" ]; then
  keytool -genkeypair -keystore "$ROOT/midi.jks" -storetype PKCS12 -alias midi -keyalg RSA -keysize 2048 \
    -validity 36500 -storepass midi2026 -keypass midi2026 -dname "CN=Midi Renzi" >/dev/null
fi

# 2. 清单：补上包名
sed "s#<manifest #<manifest package=\"$PKG\" #" "$SRC/AndroidManifest.xml" > "$OUT/AndroidManifest.xml"

# 3. 资源和网页
"$BT/aapt2" compile --dir "$SRC/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" --manifest "$OUT/AndroidManifest.xml" \
  -A "$SRC/assets" -0 onnx --java "$OUT/gen" --auto-add-overlay \
  --min-sdk-version 21 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  "$OUT/res.zip"

# 4. 编译 Java，转成 dex
javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" $(find "$SRC/java" "$OUT/gen" -name '*.java')
"$BT/d8" --release --min-api 21 --lib "$ANDROID_JAR" --output "$OUT" $(find "$OUT/classes" -name '*.class')

# 5. 合成、对齐、签名
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT" && zip -q -j unsigned.apk classes.dex)
# 离线语音识别的运行库（sherpa-onnx + onnxruntime，arm64）
if [ -d "$SRC/jniLibs" ]; then
  mkdir -p "$OUT/native" && cp -r "$SRC/jniLibs" "$OUT/native/lib"
  (cd "$OUT/native" && zip -q -r ../unsigned.apk lib)
fi
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$ROOT/midi.jks" --ks-pass pass:midi2026 --key-pass pass:midi2026 --ks-key-alias midi \
  --out "$OUT/signed.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$OUT/signed.apk"
mv -f "$OUT/signed.apk" "$APK"   # 先用英文名签名再改名，避免某些系统把中文文件名写成问号
echo "打包完成：$APK"
