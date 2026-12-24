# 检查小故事用字（到这个单元为止学过的字占多少、哪些字要标拼音），写进 native/assets/n/data.json。
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, '..')
sys.path.insert(0, HERE)
from stories_raw import STORIES
import ziku
B = ziku.get('books')
PY = {l.split('|')[0]: l.split('|')[1] for l in ziku.rows() if l.strip()}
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
ziku.put('stories', out)
print('共', len(out), '篇' + ('，有缺读音的字，请补 py' if bad else ''))
