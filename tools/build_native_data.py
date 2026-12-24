"""把 src/ 里的字库、课本、故事……和笔画数据转成原生版读的格式，放进 native/assets/n/。
字表只维护一份：改了 src/data.js 等（用各自的 build_*.py 生成）以后再跑这个。
    python3 tools/build_native_data.py
"""
import json, os, re, struct
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'native', 'assets', 'n'); os.makedirs(OUT, exist_ok=True)
rd = lambda *p: open(os.path.join(ROOT, *p), encoding='utf-8').read()
def const(txt, name):
    i = txt.index(name + ' = ') + len(name) + 3
    return json.JSONDecoder().raw_decode(txt[i:])[0]
data = rd('src', 'data.js')
chars = re.search(r'const CHAR_RAW = `(.*?)`;', data, re.S).group(1).strip('\n')
fam = const(rd('app', 'src', 'main', 'assets', 'family.js'), 'window.MIDI_FAMILY')
o = {'books': const(data, 'const BOOKS'), 'write': const(rd('src', 'write.js'), 'const WRITE_LESSONS'),
     'stories': const(rd('src', 'stories.js'), 'const STORIES'), 'poems': const(rd('src', 'poems.js'), 'const POEMS'),
     'sentences': const(rd('src', 'sentences.js'), 'const SENTENCES'), 'family': fam}
def save(name, b):
    p = os.path.join(OUT, name); b = b if isinstance(b, bytes) else b.encode('utf-8')
    if not os.path.exists(p) or open(p, 'rb').read() != b: open(p, 'wb').write(b)
    return len(b)
n1 = save('chars.txt', chars + '\n')
n2 = save('data.json', json.dumps(o, ensure_ascii=False, separators=(',', ':')))
# 笔画：开头是目录（字、位置、长度），后面每个字一段文字：每笔一行轮廓，空一行，每笔一行中线点
S = const(rd('app', 'src', 'main', 'assets', 'strokes.js'), 'window.MIDI_STROKES')
recs, off, head = [], 0, []
for c, d in S.items():
    assert len(c) == 1 and ord(c) < 0x10000 and len(d['strokes']) == len(d['medians'])
    t = ('\n'.join(d['strokes']) + '\n\n' + '\n'.join(' '.join('%g,%g' % (x, y) for x, y in m) for m in d['medians'])).encode()
    head.append(struct.pack('>HII', ord(c), off, len(t))); recs.append(t); off += len(t)
n3 = save('strokes.bin', struct.pack('>I', len(S)) + b''.join(head) + b''.join(recs))
print('原生版数据：字库 %d KB，课本和故事 %d KB，笔画 %d 字 %d KB' % (n1 // 1024, n2 // 1024, len(S), n3 // 1024))
