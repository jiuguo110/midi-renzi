# 生成 src/write.js：把每册写字表（会写的字）分到每一课。
# 写字表的字是按课文顺序排的；一个字如果在本册某一课的识字表里，就用那一课做“锚点”，
# 锚点只往后走（最多一次跳 4 课，防止个别字把位置带偏）；前面册次学过的字跟着当前的课走。
# 用法：python3 tools/build_write.py
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from books_raw import BOOKS
from write_raw import WRITE, SPLIT_1A, SPLIT_1B

known = set()            # 识字表里出现过的字（有拼音、组词数据）
for bid, name, units in BOOKS:
    for un, ls in units:
        for ln, cs in ls: known.update(cs)

out = []                 # 和 core.js 里 LESSONS 的顺序一致：每课一个字符串
report = []
for bid, name, units in BOOKS:
    lessons = [cs for un, ls in units for ln, cs in ls]
    where = {}
    for i, cs in enumerate(lessons):
        for c in cs: where.setdefault(c, i)
    names = [ln for un, ls in units for ln, cs in ls]
    per = [''] * len(lessons)
    if bid in ('1a', '1b'):
        w, k = WRITE[bid], 0
        if bid == '1a':
            assert sum(n for _, n in SPLIT_1A) == len(w)
            for nm, n in SPLIT_1A:
                i = next(j for j, x in enumerate(names) if x == nm or x.startswith(nm + ' '))
                per[i] = w[k:k + n]; k += n
        else:
            assert sum(SPLIT_1B) == len(w) and len(SPLIT_1B) == len(lessons)
            for i, n in enumerate(SPLIT_1B): per[i] = w[k:k + n]; k += n
        out.extend(per)
        report.append('%s %s：%d 字分到 %d 课（按课本分课）' % (bid, name, len(w), sum(1 for x in per if x)))
        continue
    # 去掉没有数据的字和重复的字
    chars, dropped = [], []
    for c in WRITE.get(bid, ''):
        if c not in known: dropped.append(c)
        elif c not in chars: chars.append(c)
    seen = chars
    # 锚点：字在本册某课的识字表里。取锚点课号的“最长不下降子序列”当骨架（课文顺序不会倒退），
    # 骨架之间的字按位置均匀分到两头锚点之间的课
    A = [where.get(c) for c in chars]
    idx = [i for i, a in enumerate(A) if a is not None]
    import bisect
    tails, tail_i, prev = [], [], {}
    for i in idx:
        a = A[i]; k = bisect.bisect_right(tails, a)
        if k == len(tails): tails.append(a); tail_i.append(i)
        else: tails[k] = a; tail_i[k] = i
        prev[i] = tail_i[k - 1] if k > 0 else None
    keep, i = [], (tail_i[-1] if tail_i else None)
    while i is not None: keep.append(i); i = prev[i]
    keep.reverse()
    fixed = {i: A[i] for i in keep}
    pts = [(-1, 0)] + [(i, fixed[i]) for i in keep] + [(len(chars), len(lessons) - 1)]
    for (i0, l0), (i1, l1) in zip(pts, pts[1:]):
        for i in range(i0 + 1, i1):
            frac = (i - i0) / (i1 - i0)
            per[min(len(lessons) - 1, int(round(l0 + (l1 - l0) * frac)))] += chars[i]
        if 0 <= i1 < len(chars): per[l1] += chars[i1]
    out.extend(per)
    report.append('%s %s：%d 字分到 %d 课，跳过 %s' % (bid, name, len(seen), sum(1 for x in per if x), ''.join(dropped) or '无'))

js = ('/* 自动生成：python3 tools/build_write.py。每课要会写的字（写字表），顺序和 LESSONS 一致 */\n'
      'const WRITE_LESSONS = ' + json.dumps(out, ensure_ascii=False, separators=(',', ':')) + ';\n')
open(os.path.join(HERE, '..', 'src', 'write.js'), 'w', encoding='utf-8').write(js)
print('\n'.join(report))
