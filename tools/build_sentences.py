# 检查每课短句的用字（用到了这一课的几个新字、到这一课为止学过的字占多少、哪些字要标拼音），写进 native/assets/n/data.json。
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, '..')
sys.path.insert(0, HERE)
from sentences_raw import SENTENCES
import ziku
B = ziku.get('books')
PY = {l.split('|')[0]: l.split('|')[1] for l in ziku.rows() if l.strip()}
learned, upto, mine = set(), {}, {}
for b in B:
    for u in b['units']:
        for l in u['lessons']:
            learned |= set(l[1]); upto[(b['id'], l[0])] = set(learned); mine[(b['id'], l[0])] = set(l[1])
han = lambda s: [c for c in s if re.match(r'[\u3400-\u9fff]', c)]
out, bad = {}, 0
for book, name, lines in SENTENCES:
    if (book, name) not in upto: print('找不到这一课：', book, name); bad += 1; continue
    known, new = upto[(book, name)], mine[(book, name)]
    cs = [c for l in lines for c in han(l)]
    unk = sorted({c for c in cs if c not in known}, key=cs.index)
    use = sorted({c for c in cs if c in new}, key=cs.index)
    miss = [c for c in unk if c not in PY]
    print(f'{book} {name}：用到本课 {"".join(use) or "（没有！）"}，学过 {sum(c in known for c in cs) / len(cs):.0%}，标拼音 {"".join(unk) or "无"}' + (f'  缺读音 {"".join(miss)}' if miss else ''))
    if miss or not use: bad += 1
    out[book + '|' + name] = lines
ziku.put('sentences', out)
print('共', len(out), '课' + ('，有问题，请看上面' if bad else ''))
