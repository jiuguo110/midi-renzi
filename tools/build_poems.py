# 检查古诗儿歌的读音（字表里没有的字、多音字），生成 src/poems.js。内容在 tools/poems_raw.py。
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, '..')
sys.path.insert(0, HERE)
from poems_raw import POEMS
src = open(os.path.join(ROOT, 'src', 'data.js'), encoding='utf-8').read()
raw = src[src.index('CHAR_RAW = `') + 12:]; raw = raw[:raw.index('`')]
PY, ALT = {}, {}
for l in raw.strip().split('\n'):
    f = l.split('|')
    if len(f) > 1: PY[f[0]] = f[1]
    if len(f) > 5 and f[5]: ALT[f[0]] = f[5]
han = lambda s: [c for c in s if re.match(r'[\u3400-\u9fff]', c)]
out, bad = [], 0
for i, (book, kind, title, author, lines, py) in enumerate(POEMS):
    cs = [c for l in lines for c in han(l)]
    miss = sorted({c for c in cs if c not in PY and c not in py}, key=cs.index)
    poly = sorted({c for c in cs if c in ALT and c not in py}, key=cs.index)
    print(f'{book} {kind}《{title}》{len(cs)} 字' + (f'  缺读音：{"".join(miss)}' if miss else '') + (f'  多音字按主读音：{"、".join(c + PY[c] for c in poly)}' if poly else ''))
    if miss: bad += 1
    # 没在字表里的字，读音一起放进去（标拼音用）
    out.append({'id': 'p' + str(i), 'book': book, 'kind': kind, 'title': title, 'author': author, 'lines': lines, 'py': py})
js = ('/* 自动生成：python3 tools/build_poems.py（内容在 tools/poems_raw.py）。古诗和儿歌跟读，只收公版内容 */\n'
      'const POEMS = ' + json.dumps(out, ensure_ascii=False, separators=(',', ':')) + ';\n')
open(os.path.join(ROOT, 'src', 'poems.js'), 'w', encoding='utf-8').write(js)
print('共', len(out), '首' + ('，有缺读音的字，请补 py' if bad else ''))
sys.exit(1 if bad else 0)
