# 检查小故事用字（到这个单元为止学过的字占多少、哪些字要标拼音），生成 src/stories.js。
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, '..')
sys.path.insert(0, HERE)
from stories_raw import STORIES
src = open(os.path.join(ROOT, 'src', 'data.js'), encoding='utf-8').read()
i = src.index('BOOKS = ') + 8; B = json.loads(src[i:src.index('\n', i)].rstrip(';'))
raw = src[src.index('CHAR_RAW = `') + 12:]; raw = raw[:raw.index('`')]
PY = {l.split('|')[0]: l.split('|')[1] for l in raw.strip().split('\n') if l.strip()}
learned, upto = set(), {}
for b in B:
    for u in b['units']:
        for l in u['lessons']: learned |= set(l[1])
        upto[(b['id'], u['name'])] = set(learned)
han = lambda s: [c for c in s if re.match(r'[\u3400-\u9fff]', c)]
out, bad = [], 0
for book, unit, title, lines, py in STORIES:
    known = upto[(book, unit)]
    cs = [c for l in lines for c in han(l)]
    unk = sorted({c for c in cs if c not in known}, key=cs.index)
    miss = [c for c in unk if c not in PY and c not in py]
    cov = sum(1 for c in cs if c in known) / len(cs)
    print(f'{book} {unit} 《{title}》 {len(cs)} 字，学过 {cov:.0%}，要标拼音：{"".join(unk) or "无"}' + (f'  缺读音：{"".join(miss)}' if miss else ''))
    if miss: bad += 1
    out.append({'id': book + '-' + str(len(out)), 'book': book, 'unit': unit, 'title': title, 'lines': lines, 'py': py})
js = ('/* 自动生成：python3 tools/build_stories.py（内容在 tools/stories_raw.py）。小故事阅读：每个单元一篇原创短文 */\n'
      'const STORIES = ' + json.dumps(out, ensure_ascii=False, separators=(',', ':')) + ';\n')
open(os.path.join(ROOT, 'src', 'stories.js'), 'w', encoding='utf-8').write(js)
print('共', len(out), '篇' + ('，有缺读音的字，请补 py' if bad else ''))
