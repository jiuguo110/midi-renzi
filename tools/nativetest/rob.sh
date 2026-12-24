#!/usr/bin/env bash
# 在电脑上跑原生画面的测试（Robolectric + 真的 Skia 画图），不用模拟器。截图在 $OUT（默认 native-out/画面）。
# 用法：BT=… ANDROID_JAR=… bash tools/nativetest/rob.sh 'Par#settings' 'Flow#fresh' 'Shots#kids@横' …     （@ 后面是筛选：横 / 竖 / 手机 / 小手机，或乱点的种子）
#   RT  放下载的库的目录，默认 ~/.cache/midi-rob；第一次要联网
set -euo pipefail
cd "$(dirname "$0")/../.."; ROOT=$PWD; export LC_ALL=C.UTF-8; unset JAVA_TOOL_OPTIONS || true
RT="${RT:-$HOME/.cache/midi-rob}"; OUT="${OUT:-$ROOT/native-out/画面}"; T=$(mktemp -d); trap 'rm -rf "${T:?}"' EXIT; mkdir -p "$OUT" "$T/ui" "$T/t" "$T/cfg/com/android/tools"
AA=13-robolectric-9030017; ALL="$RT/deps/android-all-$AA.jar"
if [ ! -d "$RT/lib" ] || [ ! -f "$ALL" ]; then
  # 几台机器同时下载，Maven 中央库有时会嫌太快（429），等一会再试。先下到临时目录，下全了才放进缓存
  get() { local i; for i in 1 2 3 4 5; do mvn -q "$@" && return 0; echo "第 $i 次没下载成，等 $((i * 15)) 秒再试" >&2; sleep $((i * 15)); done; return 1; }
  D=org.apache.maven.plugins:maven-dependency-plugin:3.8.1; mkdir -p "$RT"; rm -rf "${RT:?}/lib" "${RT:?}/deps" "${RT:?}/new"; mkdir -p "$RT/new/deps"
  get -f tools/nativetest/pom.xml $D:copy-dependencies -DoutputDirectory="$RT/new/lib"
  for a in android-all:$AA android-all-instrumented:$AA-i7; do get $D:copy -Dartifact="org.robolectric:$a" -DoutputDirectory="$RT/new/deps"; done
  mv "$RT/new/lib" "$RT/new/deps" "$RT/"; rmdir "$RT/new"
fi
cat > "$T/AndroidManifest.xml" <<'X'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="cn.midi.renzi"><application android:theme="@android:style/Theme.Material.NoActionBar"><activity android:name=".MainActivity" android:exported="true"/></application></manifest>
X
"$BT/aapt2" link -o "$T/res.apk" -I "$ANDROID_JAR" --manifest "$T/AndroidManifest.xml" -A native/assets --min-sdk-version 21 --target-sdk-version 33
printf '%s\n' "android_merged_assets=$ROOT/native/assets" "android_merged_manifest=$T/AndroidManifest.xml" "android_custom_package=cn.midi.renzi" "android_resource_apk=$T/res.apk" > "$T/cfg/com/android/tools/test_config.properties"
J="javac -encoding UTF-8 -nowarn -Xlint:-options -source 8 -target 8"; LIBS=$(printf '%s:' "$RT"/lib/*.jar)
$J -cp "$ALL" -d "$T/ui" $(find native/java app/src/main/java/com native/test/stub -name '*.java') app/src/main/java/cn/midi/renzi/{AsrCore,Endpointer}.java 2>&1 | grep -v "^Note\|bootstrap\|warning" || true
$J -cp "$T/ui:$LIBS$ALL" -d "$T/t" native/test/shots/*.java 2>&1 | grep -v "^Note\|bootstrap\|warning" || true
# 同时跑 JOBS 项，跑完一项马上补下一项。SHARD=2/3：分给三台机器跑时，这台只跑第 2 份（轮流分，三份加起来正好是全部）
one() {
  k=$1; x=$2; n=${x%@*}; o=; [ "$n" != "$x" ] && o=${x#*@}; t=$(date +%s); r=0
  java -Xmx3g -Donly="$o" -Dshots="$OUT" -Drobolectric.offline=true -Drobolectric.dependency.dir="$RT/deps" -Drobolectric.logging.enabled=false -Dfile.encoding=UTF-8 \
    --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED \
    -cp "$T/t:$T/ui:$T/cfg:$LIBS$ALL" cn.midi.renzi.ui.One "cn.midi.renzi.ui.$n" > "$T/$k.log" 2>&1 || r=1
  echo "$x 用了 $(($(date +%s) - t)) 秒" >> "$T/$k.log"; return $r
}
export -f one; export T OUT RT ALL LIBS; rc=0; k=0; me=${SHARD:-1/1}; of=${me#*/}; me=${me%/*}; L=()
for x in "$@"; do [ $((k % of + 1)) = "$me" ] && L+=("$k" "$x"); k=$((k + 1)); done
printf '%s\0' "${L[@]}" | xargs -0 -n 2 -P "${JOBS:-4}" bash -c 'one "$@"' _ || rc=1
echo "这一份 $((${#L[@]} / 2)) 项，全部 $k 项"
cat "$T"/*.log | grep -v "^WARNING\|^\[Robolectric\]\|^\sat org\.\(junit\|robolectric\)\|^\sat java\.base" | cut -c1-600; exit $rc
