# 一次跑完所有网页走查，整理成报告（GitHub Actions 用，本机也能跑）：
#   python3 run_all.py 输出目录
# 每个脚本算一项测试：脚本里 "  ok  " / "  BAD " 开头的行是一个个检查点；脚本报错退出、BAD 行、页面 JS 报错都算失败。
# 输出：输出目录/web.json（每项测试、检查点、日志、截图文件名）和截图。
import json, os, re, shutil, subprocess, sys, time, glob
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else 'webtest-out')
os.makedirs(OUT, exist_ok=True)
SIZES = [('800', '1280', 'P'), ('1280', '800', 'L'), ('390', '844', 'M')]
NAME = {'P': '平板竖屏', 'L': '平板横屏', 'M': '手机', 'PL': '华为平板横屏', 'PP': '华为平板竖屏'}
# (脚本, 名字, 尺寸列表)
TESTS = [
    ('v26.py', '2.6 新功能：周报图片、练字纸、休息提醒、古诗跟读', SIZES),
    ('v26b.py', '2.6 第二批：短句、词语游戏、拼字、累了就停、占格提示、题量不变、家长都能关', SIZES),
    ('v26q.py', '2.6 全面检查：降级、离线、多孩子、存档、跨午夜、家长锁、边界、流畅度', SIZES[:1]),
    ('session_walkthrough.py', '一天的完整航线', SIZES[:2]),
    ('accounts.py', '多个孩子', SIZES[:1]),
    ('features.py', '再学几颗、提前探险、小测验', SIZES[:1]),
    ('edge_cases.py', '没声音、自由练习、摸底、返回键、按钮大小', [()]),
    ('games.py', '小游戏', [('1280', '800', 'L')]),
    ('trace.py', '手指描一描', [('390', '844', 'M')]),
    ('starmap.py', '星空', [()]),
    ('morph.py', '字从图画里变出来', [()]),
    ('asr_ui.py', '读给米迪听（语音识别界面）', [()]),
    ('home_sizes.py', '首页各种屏幕尺寸', [()]),
    ('rescue.py', '救星星、复习积压时的新字数', [('800', '1280', 'P'), ('1280', '800', 'L'), ('390', '844', 'M')]),
    ('scan_land.py', '真平板尺寸：每个画面一屏放下', [('1137', '679', 'PL'), ('712', '1106', 'PP')]),
    ('v25.py', '2.5：识字量测试、家长周报、字族、小故事', SIZES),
    ('wish.py', '2.5：心愿单、连续天数、奖状', SIZES),
    ('three_days.py', '老存档升级 + 连续 3 天', [()]),
]
if os.environ.get('ONLY'): TESTS = [t for t in TESTS if t[0] in os.environ['ONLY'].split(',')]
# 分组并行（CI 用）：SHARD=1/5 只跑第 1 组。按每项大概要几秒，把 (脚本, 尺寸) 平均分到几组，每组总时间差不多
EST = {'features.py': 185, 'three_days.py': 150, 'v26b.py': 105, 'edge_cases.py': 92, 'scan_land.py': 88, 'session_walkthrough.py': 60,
       'v26.py': 50, 'v26q.py': 50, 'accounts.py': 48, 'games.py': 40, 'starmap.py': 26, 'wish.py': 25, 'v25.py': 24, 'asr_ui.py': 22,
       'home_sizes.py': 22, 'trace.py': 15, 'morph.py': 12}   # 2026-12-20 在 GitHub 上实测的秒数
JOBS = [(i, t, sz) for i, t in enumerate(TESTS) for sz in t[2]]
if os.environ.get('SHARD'):
    k, n = map(int, os.environ['SHARD'].split('/'))
    load = [0] * n; mine = []
    for j in sorted(JOBS, key=lambda j: -EST.get(j[1][0], 10)):
        g = load.index(min(load)); load[g] += EST.get(j[1][0], 10)
        if g == k - 1: mine.append(j)
    JOBS = sorted(mine, key=lambda j: j[0])
    print('第 %d/%d 组：%s' % (k, n, ', '.join(j[1][0] + (' ' + j[2][2] if j[2] else '') for j in JOBS)), flush=True)
ERR = re.compile(r"^(errors|BAD)\s+(\[.*\])\s*$")
res = []
for idx, (script, title, sizes), sz in JOBS:
    if True:
        if not os.path.exists(os.path.join(HERE, script)): continue
        tag = (' · ' + NAME[sz[2]]) if sz else ''
        work = os.path.join(OUT, 'run'); shutil.rmtree(work, ignore_errors=True); os.makedirs(work)
        if script == 'three_days.py' and os.path.exists(os.path.join(HERE, 'old14.html')): shutil.copy(os.path.join(HERE, 'old14.html'), work)
        t0 = time.time()
        try:
            p = subprocess.run([sys.executable, os.path.join(HERE, script)] + list(sz), cwd=work, capture_output=True, text=True, timeout=900)
            out, code = p.stdout + ('\n' + p.stderr if p.stderr.strip() else ''), p.returncode
        except subprocess.TimeoutExpired as e:
            out, code = (e.stdout or '') if isinstance(e.stdout, str) else '', 'timeout'
        checks, problems = [], []
        for line in out.splitlines():
            if line.startswith('  ok  '): checks.append({'ok': True, 'name': line[6:].strip()})
            elif line.startswith('  BAD '): checks.append({'ok': False, 'name': line[6:].strip()})
            m = ERR.match(line.strip())
            if m and m.group(2) not in ('[]',): problems.append(line.strip())
        if code != 0: problems.append('脚本退出码 %s' % code)
        if 'Traceback' in out: problems.append('脚本出错（见日志）')
        shots = []
        for f in sorted(glob.glob(os.path.join(work, '*.png'))):
            nm = re.sub(r'[^\w.-]', '_', script[:-3] + ('_' + sz[2] if sz else '') + '__' + os.path.basename(f))
            shutil.move(f, os.path.join(OUT, nm)); shots.append(nm)
        ok = not problems and all(c['ok'] for c in checks)
        res.append({'idx': idx * 10 + (sizes.index(sz) if sz in sizes else 0), 'script': script, 'name': title + tag, 'ok': ok, 'secs': round(time.time() - t0), 'checks': checks, 'problems': problems, 'log': out[-6000:], 'shots': shots})
        print(('PASS ' if ok else 'FAIL ') + title + tag, '(%ds)' % res[-1]['secs'], flush=True)
        for pr in problems: print('   ', pr)
shutil.rmtree(os.path.join(OUT, 'run'), ignore_errors=True)
json.dump({'suite': 'web', 'tests': res}, open(os.path.join(OUT, 'web.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
print('通过 %d / %d' % (sum(r['ok'] for r in res), len(res)))
