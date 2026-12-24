#!/usr/bin/env bash
# 核对逻辑（复习算法、每天的安排、出题、听写判断、存档……）有没有算错：和 native/test/golden/ 里存好的答案逐步比。只要 JDK 和 python3。
#   bash tools/duizhao/run.sh         核对。有一处不一样就算没过，会写出是哪一步、答案是什么、现在是什么
#   bash tools/duizhao/run.sh 更新    故意改了规则，看过不一样的地方都是想要的，再用这个把现在的结果存成新答案
# 每个答案文件名就是时区，按那个时区跑。-a 是整份存档走流程，-b 是单项（判笔画、占格、读音、读句子、日期）。
set -euo pipefail
cd "$(dirname "$0")/../.."
export LC_ALL=C.UTF-8; unset JAVA_TOOL_OPTIONS
UP=0; [ "${1:-}" = 更新 ] && UP=1; G=native/test/golden; T=$(mktemp -d); trap 'rm -rf "${T:?}"' EXIT; mkdir "$T/c"
javac -encoding UTF-8 -nowarn -Xlint:-options -source 8 -target 8 -d "$T/c" native/java/cn/midi/renzi/core/*.java native/test/Duizhao.java
XZ='import lzma,shutil,sys; a,b,m=sys.argv[1:]; o=lzma.open; f=o(a) if m=="d" else open(a,"rb"); g=open(b,"wb") if m=="d" else o(b,"wb",preset=9); shutil.copyfileobj(f,g); g.close()'
one() {
  local n=$1 z=${1%-*}; python3 -c "$XZ" "$G/$n.jsonl.xz" "$T/$n.jsonl" d
  if [ $UP = 1 ]; then mkdir -p "$T/new"; TZ=${z/_//} java -cp "$T/c" Duizhao "$T/$n.jsonl" native/assets/n "$T/new/$n.jsonl" && python3 -c "$XZ" "$T/new/$n.jsonl" "$G/$n.jsonl.xz" c
  else TZ=${z/_//} java -cp "$T/c" Duizhao "$T/$n.jsonl" native/assets/n; fi
}
N=(); P=(); rc=0; for f in "$G"/*.jsonl.xz; do n=$(basename "$f" .jsonl.xz); N+=("$n"); one "$n" > "$T/$n.log" 2>&1 & P+=($!); done
[ ${#N[@]} -gt 0 ] || { echo "没有答案文件"; exit 1; }
for i in "${!P[@]}"; do wait "${P[$i]}" || rc=1; echo "== ${N[$i]}"; cut -c1-600 "$T/${N[$i]}.log"; done
exit $rc
