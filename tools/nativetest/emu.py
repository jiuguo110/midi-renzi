"""模拟器上装好原生版，真的点一遍。结果写到 native-out/（result.json、截图）。
PART=一天的任务：只跑从“出发”到“开宝箱”和重新打开；PART=各个画面：跑其余的；不写就全跑。两份加起来正好是全部。"""
import json, os, re, sys, time, traceback
sys.path.insert(0, os.path.dirname(__file__))
from bridge import App, adb, PKG

OUT = 'native-out'; os.makedirs(OUT, exist_ok=True); a = App(); res = []; num = {}


PART = os.environ.get('PART', ''); DAY = '一天的任务'; assert PART in ('', DAY, '各个画面'), PART


def test(name, part='各个画面'):
    def d(f):
        if PART and part != PART: return
        t = time.time()
        try: note = f() or ''; ok = True
        except Exception as e: note = f'{type(e).__name__}: {e}'; ok = False; traceback.print_exc(); a.shot(f'{OUT}/失败_{name}.png')
        res.append({'name': name, 'ok': ok, 'note': note, 'sec': round(time.time() - t, 1)}); print('✓' if ok else '✗', name, note, flush=True)
    return d


def med(l): return sorted(l)[len(l) // 2]


def kid(**k):
    return {'v': 2, 'cur': 0, 'kids': [dict({'name': '迪迪', 'onboarded': True, 'cards': {}, 'wcSince': '2026-01-01', 'settings': {'asr': False, 'poems': True}}, **k)]}


def load(w): a.ask('load ' + json.dumps(w, ensure_ascii=False)); a.wait(lambda o: o['screen'] == 'home', what='回到首页')


if PART == DAY: a.start(); a.wait(lambda o: o['screen'] in ('home', 'welcome'), 60, '第一次打开'); time.sleep(2)


@test('启动')
def _():
    a.start(); a.wait(lambda o: o['screen'] in ('home', 'welcome'), 60, '第一次打开'); time.sleep(2); t = []
    for i in range(5): a.stop(); time.sleep(1); t.append(a.start())
    num['冷启动毫秒'] = med(t); a.wait(lambda o: o['screen'] == 'welcome', what='欢迎页'); time.sleep(1.5); a.shot(f'{OUT}/欢迎页.png'); return f'冷启动 {t}'


@test('首页')
def _():
    load(kid()); time.sleep(1); a.shot(f'{OUT}/首页.png')
    m = adb('shell', 'dumpsys', '-t', '60', 'meminfo', a.pkg, timeout=90); x = re.search(r'TOTAL PSS:\s*(\d+)', m); num['内存MB'] = int(x.group(1)) // 1024 if x else -1
    adb('shell', 'dumpsys', 'gfxinfo', a.pkg, 'reset'); time.sleep(5); g = adb('shell', 'dumpsys', 'gfxinfo', a.pkg); num['画一帧毫秒(中位)'] = int((re.search(r'50th percentile: (\d+)ms', g) or [0, -1])[1]); return str(num)


@test('认新字')
def _():
    a.tap('gobtn'); a.wait(lambda o: o['screen'] == 'session' and o.get('k') == 'learn' and a.find(o, 'nextb'), what='认新字'); time.sleep(4.5); a.shot(f'{OUT}/认新字.png'); a.tap('bigchar'); a.tap('word'); n = 0; seen = set()
    while True:
        o = a.look()
        if o['screen'] != 'session' or o.get('k') != 'learn': break
        c, ph = o['c'], o['phase']; seen.add(c)
        if ph == '': a.tap('nextb'); a.wait(lambda q: q.get('phase') != '' or q.get('c') != c, what='下一步')
        elif ph == 'trace':
            a.wait(lambda q: a.ask('stroke')['p'], 40, '演示完笔顺'); 
            if n == 0: a.shot(f'{OUT}/描笔顺.png')
            k = a.write(); n += 1; assert k > 0; a.wait(lambda q: q.get('c') != c or q.get('k') != 'learn' or q['screen'] != 'session', 8, '描完自动下一个')
        else:
            a.wait(lambda q: not q.get('soon'), what='新画面 0.3 秒里不理点击')
            for v in [v for v in o['v'] if v['tag'] == 'fch' + c]: adb('shell', 'input', 'tap', v['x'], v['y']); time.sleep(.2)
            a.wait(lambda q: q.get('c') != c or q.get('k') != 'learn' or q['screen'] != 'session', 8, '找完自动下一个')
    return f'学了 {len(seen)} 个字，描了 {n} 个'


def step(o, wrong):
    """做完现在这一步，和孩子一样真的点屏幕。wrong：故意先答错"""
    k, t, c, ph, i = o['k'], o['t'], o['c'], o['phase'], o['i']; tap = lambda x: a.tap(x); key = f'{k}_{t}_{ph}'
    if key not in SEEN: SEEN.add(key); time.sleep(1); a.shot(f'{OUT}/一天_{len(SEEN):02d}_{key}.png')
    if k == 'learn':
        if ph == '': tap('nextb')
        elif ph == 'trace': a.wait(lambda q: a.ask('stroke')['p'], 40, '演示完笔顺'); a.write()
        else:
            a.wait(lambda q: not q.get('soon'), what='新画面 0.3 秒里不理点击')
            for v in [v for v in o['v'] if v['tag'] == 'fch' + c]: adb('shell', 'input', 'tap', v['x'], v['y']); time.sleep(.25)
    elif k == 'sent': tap('sok') if a.find(o, 'sok') else tap('nextb')
    elif k == 'word':
        for x in o['hint']: tap(x); time.sleep(.5)
        return
    elif k == 'dict':
        if t == 'pin': [tap(x) for x in o['pin']]; tap('dpok')
        elif ph == 'copy': tap('dnext')
        elif wrong and t != 'copy': tap('giveup')
        else: a.wait(lambda q: a.ask('stroke')['p'], 40, '可以写'); a.write()
    elif t == 'read':
        if a.find(o, 'help'): tap('help')
        tap('rok')
    elif t == 'teach': tap('tno'); tap('tpick' + c)
    elif t == 'pz': tap('pza' + o['sem']); tap('pzb' + o['ph'])
    else:
        if wrong:
            a.wait(lambda q: not q.get('soon'), what='新画面 0.3 秒里不理点击')
            v = next(v for v in o['v'] if v['tag'].startswith('opt') and v['tag'] != 'opt' + o['ans']); adb('shell', 'input', 'tap', v['x'], v['y']); q = a.wait(lambda q: q.get('done'), what='答错记上'); time.sleep(.5)
        tap('opt' + o['ans'])
    a.wait(lambda q: q['screen'] != 'session' or q.get('i') != i or q.get('phase') in ('trace', 'find', 'copy') and q.get('phase') != ph, 12, f'做完 {key}')


SEEN = set()


@test('一天的任务', DAY)
def _():
    cs = '日月水火山石田禾对云雨风花鸟虫一二三上口目耳手足站坐天地人你我他'; load(kid(progress=12, cards={c: {'l': 3, 'd': '2026-01-01', 's': '2026-01-01', 'r': 3, 'w': 0} for c in cs})); a.tap('gobtn'); a.wait(lambda o: o['screen'] == 'session' and o.get('k'), what='出发'); n = 0; t0 = time.time()
    while time.time() - t0 < 900:
        o = a.look()
        if o['screen'] == 'done': break
        if o['screen'] == 'home': a.tap('gobtn'); a.wait(lambda o: o['screen'] == 'session', what='接着做'); continue
        if a.find(o, 'cover'): time.sleep(1); continue
        n += 1; step(o, n % 6 == 0)
    a.wait(lambda o: o['screen'] == 'done', what='完成页'); time.sleep(1.5); a.shot(f'{OUT}/完成页.png'); a.tap('chest'); time.sleep(2.5); a.shot(f'{OUT}/开宝箱.png'); st = a.look()['stars']; a.tap('home'); a.wait(lambda o: o['screen'] == 'home', what='回首页'); return f'{n} 步，{len(SEEN)} 种画面，{st} 颗星，用了 {time.time() - t0:.0f} 秒'


@test('重新打开进度还在', DAY)
def _():
    s0 = a.look()['stars']; a.stop(); time.sleep(1); a.start(); o = a.wait(lambda o: o['screen'] == 'home', 30, '首页'); assert o['stars'] == s0 and s0 > 0, (o['stars'], s0); return f'{s0} 颗星'


def gate():
    a.wait(lambda o: o['modal'] and a.find(o, 'gateok'), what='家长门'); time.sleep(1.5);   # 光标自己会进输入框；等键盘弹完、弹窗停稳再输入
    adb('shell', 'input', 'text', a.look()['gate']); time.sleep(.3); a.tap('gateok')


CS = '天地人你我他一二三四五上下口耳目手足站坐日月水火山石田禾对云雨风花鸟虫六七八九十'


@test('其他画面：星空、故事、奖章、心愿、小测验')
def _():
    load(kid(progress=6, stars=300, treasure=['hat-crown', 'paint-mint'], badges={'first': '2026-12-01'}, wishes=[{'id': 'w1', 'name': '去公园玩', 'cost': 100, 'ic': 'park'}], goal='w1', cards={c: {'l': 1 + i % 6, 'd': '2030-01-01', 's': '2026-01-01', 'r': 3, 'w': 0} for i, c in enumerate(CS)})); time.sleep(1)
    a.tap('map'); a.wait(lambda o: o['screen'] == 'map'); time.sleep(1.2); a.shot(f'{OUT}/星空.png'); v = next(v for v in a.look()['v'] if v['tag'].startswith('poem_')); a.tap(v['tag']); a.wait(lambda o: o['screen'] == 'story'); time.sleep(1); a.shot(f'{OUT}/古诗.png'); adb('shell', 'input', 'keyevent', 4); a.wait(lambda o: o['screen'] == 'map', what='按返回键回星空')
    v = a.wait(lambda o: any(v['tag'].startswith('star') for v in o['v'])); v = next(v for v in v['v'] if v['tag'].startswith('star')); a.tap(v['tag']); a.wait(lambda o: o['modal'], what='看一个字'); time.sleep(.8); a.shot(f'{OUT}/看一个字.png'); a.tap('mclose'); a.tap('home') if a.find(a.look(), 'home') else a.tap('quit'); a.wait(lambda o: o['screen'] == 'home')
    a.tap('badges'); a.wait(lambda o: o['screen'] == 'badges'); time.sleep(1); a.shot(f'{OUT}/奖章.png'); a.tap('tab_friends'); time.sleep(1.2); a.shot(f'{OUT}/朋友与装扮.png'); a.tap('quit'); a.tap('wish'); a.wait(lambda o: o['screen'] == 'wish'); time.sleep(1); a.shot(f'{OUT}/心愿.png'); a.tap('wbuy'); gate(); a.wait(lambda o: o['modal'] and not a.find(o, 'gateok'), what='换到啦'); time.sleep(1); a.shot(f'{OUT}/换心愿.png'); a.tap('mclose'); a.tap('quit')
    a.wait(lambda o: o['screen'] == 'home'); time.sleep(.6); a.tap('testpick'); a.tap('t_learned'); a.wait(lambda o: o['screen'] == 'session', what='小测验'); time.sleep(1); a.shot(f'{OUT}/小测验.png')


@test('麦克风：点允许以后接着听')
def _():
    w = kid(progress=6, cards={c: {'l': 3, 'd': '2030-01-01', 's': '2026-01-01', 'r': 3, 'w': 0} for c in CS}); w['kids'][0]['settings'] = {'asr': True}; load(w); time.sleep(1); a.tap('map'); a.wait(lambda o: o['screen'] == 'map'); time.sleep(1); v = next(v for v in a.look()['v'] if v['tag'].startswith('poem_')); a.tap(v['tag']); a.wait(lambda o: o['screen'] == 'story'); time.sleep(1); o = a.look()
    if not a.find(o, 'smic'): return '这个模拟器没有语音识别，跳过'
    assert not a.find(o, 'sok'); a.tap('smic'); time.sleep(2); adb('shell', 'uiautomator', 'dump', '/sdcard/u.xml'); x = adb('shell', 'cat', '/sdcard/u.xml'); m = re.search(r'text="(?:While using the app|仅使用期间允许|使用时允许|仅在使用中允许|使用期间允许|允许)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', x); assert m, '没有弹出麦克风权限'; q = list(map(int, m.groups())); adb('shell', 'input', 'tap', (q[0] + q[2]) // 2, (q[1] + q[3]) // 2)
    a.wait(lambda o: a.find(o, 'sok') or a.find(o, say='读给米迪听') is None, 60, '听完有回应'); a.shot(f'{OUT}/麦克风.png'); adb('shell', 'input', 'keyevent', 4); return '允许以后接着听，听不到也有提示'


@test('家长区')
def _():
    load(kid(progress=6, cards={c: {'l': 3, 'd': '2030-01-01', 's': '2026-01-01', 'r': 3, 'w': 0} for c in CS})); time.sleep(1); a.tap('parent'); gate(); a.wait(lambda o: o['screen'] == 'parent'); time.sleep(1); bad = []; tm = {}
    for t, n in (('week', '本周'), ('wish', '心愿单'), ('stats', '学习统计'), ('progress', '课本进度'), ('chars', '字表'), ('tests', '测验记录'), ('dicts', '听写本'), ('kids', '孩子账号'), ('set', '设置'), ('help', '使用建议')): a.tap('pt_' + t); time.sleep(1); a.shot(f'{OUT}/家长区_{n}.png')
    a.tap('pt_set'); time.sleep(.5); a.tap('npd0'); time.sleep(.5); assert a.ask('state')['kids'][0]['settings']['newPerDay'] == 3; a.tap('pt_week'); a.tap('weekimg'); a.wait(lambda o: o['modal'], what='周报图片'); time.sleep(1); a.shot(f'{OUT}/周报.png'); a.tap('imgsave'); time.sleep(1.5); q = adb('shell', 'content', 'query', '--uri', 'content://media/external/images/media', '--projection', '_display_name:relative_path'); assert '周报' in q, '相册里没有周报图片：' + q[:200] + str(a.look().get('modal'))


@test('转屏')
def _():
    load(kid()); adb('shell', 'settings', 'put', 'system', 'accelerometer_rotation', 0)
    for r, n in ((1, '竖'), (0, '横')): adb('shell', 'settings', 'put', 'system', 'user_rotation', r); time.sleep(2.5); a.wait(lambda o: a.find(o, 'gobtn'), what='转屏后的首页'); a.shot(f'{OUT}/首页_{n}.png')


log = adb('logcat', '-d', '-b', 'crash'); open(f'{OUT}/crash.txt', 'w').write(log)
res.append({'name': '没有闪退', 'ok': a.pkg not in log and 'cn.midi.renzi' not in log, 'note': '', 'sec': 0})
num['要滑一下才点得到'] = sorted(set(a.moved)); json.dump({'res': res, 'num': num}, open(f'{OUT}/result.json', 'w'), ensure_ascii=False, indent=1); print(json.dumps(num, ensure_ascii=False)); sys.exit(0 if all(r['ok'] for r in res) else 1)
