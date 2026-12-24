"""从网页版原地升级到原生版（同一个包名、同一把测试钥匙）：存档一样都不能少。顺便在同一台模拟器上比打开快慢和占内存。"""
import html, json, os, re, struct, subprocess, sys, time
sys.path.insert(0, os.path.dirname(__file__))
from bridge import App, adb

P = 'cn.midi.renzi'; OUT = 'native-out'; a = App(P); res = []; num = {}


def card(l, d='2030-01-01'): return {'l': l, 'd': d if l < 6 else '', 's': '2026-01-01', 'r': 3, 'w': 1}


OLD1 = {'name': '老存档', 'onboarded': True, 'progress': 12, 'stars': 222, 'streak': 4, 'lastDone': '2026-12-20', 'cards': {c: card(1 + i % 6) for i, c in enumerate('天地人你我他一二三四五上下')}, 'log': {'2026-12-20': {'a': 20, 'ok': 18, 'n': 3, 's': 600, 'x': 1}}, 'badges': {'first': '2026-11-01'}, 'settings': {'newPerDay': 3, 'pinyin': 'all'}, '以后才有的字段': {'x': [1, 2.5, '三']}}   # 最早的格式：没有 kids
KIDS = {'v': 2, 'cur': 1, 'kids': [dict(OLD1, id='k1', name='迪迪'), {'id': 'k2', 'name': '朵朵', 'color': 2, 'onboarded': True, 'progress': 40, 'stars': 900, 'spent': 120, 'hat': 'hat-crown', 'paint': 'paint-mint', 'treasure': ['hat-crown', 'paint-mint', 'stk-moon'], 'cards': {c: card(1 + i % 6) for i, c in enumerate('日月水火山石田禾对云雨风花鸟虫六七八九十')}, 'wr': {'日': {'l': 2, 'r': 3, 'w': 1, 'd': '2030-01-01'}}, 'dicts': [{'d': '2026-12-20', 's': 'daily', 'n': 4, 'ok': 3, 'wrong': '火'}], 'tests': [{'d': '2026-12-19', 'k': 'learned', 'n': 15, 'ok': 14, 'wrong': '石', 'known': 0}], 'levels': [{'d': '2026-12-01', 'n': 180, 'q': 40}], 'wishes': [{'id': 'w1', 'name': '去公园玩', 'cost': 200, 'ic': 'park'}], 'goal': 'w1', 'redeems': [{'name': '看动画', 'ic': 'tv', 'cost': 120, 'd': '2026-12-18', 'done': '2026-12-19'}], 'stories': {'s1': {'n': 2, 'd': '2026-12-02'}}, 'custom': [{'name': '课外', 'chars': '苹果蕉'}], 'edits': {'蕉': {'py': 'jiāo', 'words': ['香蕉']}}, 'settings': {'useMax': 30, 'reviewDay': 6, 'asr': False}, 'syncAt': '2026-12-20'}]}


def prefs(j=None):
    f = f'/data/data/{P}/shared_prefs/midi.xml'
    if j is None:
        t = adb('shell', 'run-as', P, 'cat', f); m = re.search(r'<string name="state">(.*?)</string>', t, re.S); return json.loads(html.unescape(m.group(1))) if m else None
    x = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n<string name=\"state\">" + html.escape(json.dumps(j, ensure_ascii=False)) + '</string>\n</map>\n'
    open('/tmp/midi.xml', 'w', encoding='utf-8').write(x); adb('push', '/tmp/midi.xml', '/data/local/tmp/midi.xml'); adb('shell', 'chmod', '644', '/data/local/tmp/midi.xml'); adb('shell', 'run-as', P, 'mkdir', '-p', f'/data/data/{P}/shared_prefs'); adb('shell', 'run-as', P, 'cp', '/data/local/tmp/midi.xml', f)


def go():
    """屏幕上有没有红色的“出发”大按钮。两个版本用同一个办法看，不靠各自的测试接口"""
    b = subprocess.run(['adb', 'exec-out', 'screencap'], capture_output=True, timeout=30).stdout
    if len(b) < 16: return False
    w, h = struct.unpack('<II', b[:8]); o = len(b) - w * h * 4; n = 0
    for y in range(h // 5, h, 40):
        for x in range(0, w, 40):
            r, g, bl = b[o + (y * w + x) * 4:o + (y * w + x) * 4 + 3]
            if r > 235 and 80 < g < 130 and 80 < bl < 130: n += 1
    return n >= 8


def opened(n=5, who='原生版'):
    """开 n 次，每次量到看见首页。模拟器刚装完偶尔会漏掉一次“打开”，桌面还在就再开一次，记在报告里；闪退不算这种，直接算失败"""
    t = []; time.sleep(3)
    for i in range(n):
        adb('shell', 'am', 'force-stop', P); time.sleep(1.5); s = time.time(); adb('shell', 'am', 'start', '-n', f'{P}/cn.midi.renzi.MainActivity')
        again = False
        while not go():
            if not again and time.time() - s > 25 and not adb('shell', 'pidof', P).strip():
                assert P not in adb('logcat', '-d', '-b', 'crash'), who + '闪退了'
                again = True; k = who + '：模拟器漏掉一次打开'; num[k] = num.get(k, 0) + 1; s = time.time(); adb('shell', 'am', 'start', '-n', f'{P}/cn.midi.renzi.MainActivity')
            if time.time() - s > 60: raise AssertionError('60 秒还没看到首页')
        t.append(int((time.time() - s) * 1000)); time.sleep(2)
    return sorted(t)[n // 2], t


def mem():
    # 模拟器忙的时候这条命令会超时，只给半截；给足时间，没拿全就再量
    for i in range(4):
        x = adb('shell', 'dumpsys', '-t', '60', 'meminfo', timeout=90)
        if 'Total PSS by process' in x and 'Total PSS by OOM' in x: break
        time.sleep(5)
    else: raise AssertionError('量不到内存：' + x[:200])
    t = 0
    for l in x.split('Total PSS by process')[1].split('Total PSS by OOM')[0].splitlines():
        m = re.match(r'\s*([\d,]+)K: (\S+)', l)
        if m and (m.group(2).startswith(P) or 'sandboxed_process' in m.group(2)): t += int(m.group(1).replace(',', ''))
    return t // 1024


def lost(x, y, at=''):
    """x 里有的，y 里必须一模一样"""
    if isinstance(x, dict): return [q for k in x for q in (lost(x[k], y[k], f'{at}.{k}') if isinstance(y, dict) and k in y else [f'{at}.{k} 没了'])]
    if isinstance(x, list): return [f'{at} 长度 {len(x)} → {len(y) if isinstance(y, list) else y}'] if not isinstance(y, list) or len(x) != len(y) else [q for i in range(len(x)) for q in lost(x[i], y[i], f'{at}[{i}]')]
    return [] if x == y else [f'{at}: {x!r} → {y!r}']


for name, seed in (('最早的单个孩子存档', OLD1), ('两个孩子', KIDS)):
    t = time.time()
    try:
        print(adb('install', '-r', '-d', 'midi-web-debug.apk').strip()); adb('shell', 'am', 'force-stop', P); prefs(seed); adb('shell', 'pm', 'grant', P, 'android.permission.RECORD_AUDIO')
        web = opened(5 if name == '两个孩子' else 1, '网页版')
        if name == '两个孩子': time.sleep(3); num['网页版：点图标到看见首页(毫秒)'], num['网页版：5 次'] = web; num['网页版：占内存MB'] = mem(); a.shot(f'{OUT}/升级前_网页版.png')
        adb('shell', 'am', 'force-stop', P); time.sleep(1); before = prefs(); o = subprocess.run(['adb', 'install', '-r', 'midi-native-official.apk'], capture_output=True, text=True); assert 'Success' in o.stdout, o.stdout + o.stderr
        nat = opened(5 if name == '两个孩子' else 1)
        if name == '两个孩子': time.sleep(3); num['原生版：点图标到看见首页(毫秒)'], num['原生版：5 次'] = nat; num['原生版：占内存MB'] = mem(); a.shot(f'{OUT}/升级后_原生版.png')
        now = a.ask('state'); bad = lost(before if 'kids' in before else {'kids': [before]}, now); assert not bad, f'{len(bad)} 处不一样：' + '；'.join(bad[:8]); adb('shell', 'am', 'force-stop', P); time.sleep(1); bad = lost(before if 'kids' in before else {'kids': [before]} if 'kids' in prefs() else before, prefs()); assert not bad, '存盘后不一样：' + '；'.join(bad[:5])
        # 万一要退回网页版：存档还得能用
        adb('install', '-r', '-d', 'midi-web-debug.apk'); opened(1, '网页版'); adb('shell', 'am', 'force-stop', P); back = prefs(); bad = lost(before if 'kids' in before or 'kids' not in back else {'kids': [before]}, back); assert not bad, '退回网页版后不一样：' + '；'.join(bad[:5]); ok, note = True, f'{len(json.dumps(before, ensure_ascii=False))} 字的存档，一样不少；退回网页版也能接着用'
    except Exception as e: ok, note = False, f'{type(e).__name__}: {e}'; open(f'{OUT}/logcat_{name}.txt', 'w').write(adb('logcat', '-d', '-t', '3000')); a.shot(f'{OUT}/失败_升级_{name}.png')
    res.append({'name': '原地升级：' + name, 'ok': ok, 'note': note, 'sec': round(time.time() - t, 1)}); print('✓' if ok else '✗', '原地升级：' + name, note, flush=True)
json.dump({'res': res, 'num': num}, open(f'{OUT}/upgrade.json', 'w'), ensure_ascii=False, indent=1); print(json.dumps(num, ensure_ascii=False)); sys.exit(0 if all(r['ok'] for r in res) else 1)
