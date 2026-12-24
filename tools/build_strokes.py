# 生成笔画数据 native/assets/n/strokes.bin：听写时按笔画自动判断对错、检查笔顺。
# 只放写字表里的字（约 2000 个）。数据来自 hanzi-writer-data（Make Me A Hanzi，Arphic Public License，见 vendor/ARPHICPL-hanzi-writer-data.txt）。
# 用法：npm pack hanzi-writer-data && tar xzf hanzi-writer-data-*.tgz && python3 tools/build_strokes.py package
import json, os, struct, sys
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
# 开头是目录（字、位置、长度），后面每个字一段文字：每笔一行轮廓，空一行，每笔一行中线点
recs, off, head = [], 0, []
for c, d in out.items():
    assert len(c) == 1 and ord(c) < 0x10000 and len(d['strokes']) == len(d['medians'])
    t = ('\n'.join(d['strokes']) + '\n\n' + '\n'.join(' '.join('%g,%g' % (x, y) for x, y in m) for m in d['medians'])).encode()
    head.append(struct.pack('>HII', ord(c), off, len(t))); recs.append(t); off += len(t)
b = struct.pack('>I', len(out)) + b''.join(head) + b''.join(recs)
open(os.path.join(ROOT, 'native', 'assets', 'n', 'strokes.bin'), 'wb').write(b)
print('笔画数据', len(out), '字，', round(len(b) / 1e6, 2), 'MB；缺', ''.join(miss) or '无')
