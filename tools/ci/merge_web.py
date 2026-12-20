# 把分组并行跑的网页走查结果合成一份（CI 的“测试报告”用）
# 用法：python3 tools/ci/merge_web.py web-parts web-out
#   web-parts/web-out-1/web.json、web-parts/web-out-2/web.json …… → web-out/web.json，截图一起拷过去
import glob, json, os, shutil, sys

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
tests = []
for part in sorted(glob.glob(os.path.join(src, '*'))):
    f = os.path.join(part, 'web.json')
    if os.path.exists(f):
        tests += json.load(open(f, encoding='utf-8')).get('tests', [])
    for g in glob.glob(os.path.join(part, '*')):
        if os.path.basename(g) != 'web.json' and os.path.isfile(g):
            shutil.copy(g, out)
tests.sort(key=lambda t: t.get('idx', 0))
json.dump({'suite': 'web', 'tests': tests}, open(os.path.join(out, 'web.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
print('合并了 %d 项，通过 %d 项' % (len(tests), sum(t['ok'] for t in tests)))
