# 生成笔画数据 app/src/main/assets/strokes.js（build_html.py 会复制到 dist/）：听写时按笔画自动判断对错、检查笔顺。
# 只放写字表里的字（约 2000 个）。数据来自 hanzi-writer-data（Make Me A Hanzi，Arphic Public License，见 vendor/ARPHICPL-hanzi-writer-data.txt）。
# 用法：npm pack hanzi-writer-data && tar xzf hanzi-writer-data-*.tgz && python3 tools/build_strokes.py package
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, '..')
sys.path.insert(0, HERE)
from write_raw import WRITE
src = sys.argv[1] if len(sys.argv) > 1 else 'package'
chars = []
for w in WRITE.values():
    for c in w:
        if c not in chars: chars.append(c)
out, miss = {}, []
for c in chars:
    p = os.path.join(src, c + '.json')
    if not os.path.exists(p): miss.append(c); continue
    d = json.load(open(p, encoding='utf-8'))
    out[c] = {'strokes': d['strokes'], 'medians': d['medians']}
js = ('/* 自动生成：python3 tools/build_strokes.py。听写用的笔画数据（hanzi-writer-data / Make Me A Hanzi，Arphic Public License） */\n'
      'window.MIDI_STROKES = ' + json.dumps(out, ensure_ascii=False, separators=(',', ':')) + ';\n')
for p in [os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'strokes.js')]:
    open(p, 'w', encoding='utf-8').write(js)
print('笔画数据', len(out), '字，', round(len(js.encode()) / 1e6, 2), 'MB；缺', ''.join(miss) or '无')
