# 把两台模拟器（EMU_PART=1、2）的结果合成一份（CI 的“测试报告”用）
# 用法：python3 tools/ci/merge_emu.py emu-parts emu-out
#   emu-parts/emu-out-1/android.json、emu-parts/emu-out-2/android.json → emu-out/android.json，截图、安装包大小、日志一起拷过去
# 两台都做的前两步（启动、起名字）只留一份；哪台没通过就留哪台的。
import glob, json, os, shutil, sys

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
tests, device, fatal, logcat = {}, None, [], []
for part in sorted(glob.glob(os.path.join(src, '*'))):
    name = os.path.basename(part)
    f = os.path.join(part, 'android.json')
    if os.path.exists(f):
        d = json.load(open(f, encoding='utf-8'))
        device = device or d.get('device')
        if d.get('fatal'): fatal.append('%s：%s' % (name, d['fatal']))
        for t in d.get('tests', []):
            k = t.get('idx') or t['name']
            if k not in tests or (tests[k]['ok'] and not t['ok']): tests[k] = t
    for g in glob.glob(os.path.join(part, '*')):
        b = os.path.basename(g)
        if b == 'logcat.txt': logcat.append('==== %s ====\n' % name + open(g, encoding='utf-8', errors='replace').read())
        elif b != 'android.json' and os.path.isfile(g): shutil.copy(g, out)
res = {'suite': 'android', 'device': device, 'tests': sorted(tests.values(), key=lambda t: t.get('idx', 0))}
if fatal: res['fatal'] = '\n'.join(fatal)
json.dump(res, open(os.path.join(out, 'android.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
if logcat: open(os.path.join(out, 'logcat.txt'), 'w', encoding='utf-8').write('\n'.join(logcat))
print('合并了 %d 步，通过 %d 步' % (len(tests), sum(t['ok'] for t in tests.values())))
