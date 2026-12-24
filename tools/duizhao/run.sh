#!/usr/bin/env bash
# 网页版和原生版的逻辑对照。用法：bash tools/duizhao/run.sh <装了 jsdom 和 hanzi-writer 的 node_modules> [每路多少份] [几路并行] [起始种子]
set -e
cd "$(dirname "$0")/../.."
export LC_ALL=C.UTF-8; unset JAVA_TOOL_OPTIONS
NM=${1:?要写 node_modules 目录}; N=${2:-60}; P=${3:-4}; S=${4:-1}
T=$(mktemp -d); mkdir -p "$T/c"
javac -encoding UTF-8 -Xlint:-options -source 8 -target 8 -d "$T/c" native/java/cn/midi/renzi/core/*.java native/test/Duizhao.java
TZS=(America/Los_Angeles Asia/Shanghai Europe/London America/New_York); pids=(); rc=0
for i in $(seq 1 "$P"); do
  ( export TZ=${TZS[$(( (i - 1) % 4 ))]}; node tools/duizhao/gen.js "$NM" "$T/$i.jsonl" "$N" $((S + i * 7919)) && java -cp "$T/c" Duizhao "$T/$i.jsonl" native/assets/n && node tools/duizhao/gen2.js "$NM" "$T/$i.b" "$N" $((S + i)) && java -cp "$T/c" Duizhao "$T/$i.b" native/assets/n ) > "$T/$i.log" 2>&1 & pids+=($!)
done
for i in "${!pids[@]}"; do wait "${pids[$i]}" || rc=1; echo "== 第 $((i + 1)) 路（${TZS[$(( i % 4 ))]}）"; cut -c1-600 "$T/$((i + 1)).log"; done
rm -rf "$T"; exit $rc
