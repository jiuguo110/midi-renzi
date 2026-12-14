#!/usr/bin/env python3
"""在平板上自动测试“米迪听你读”（离线语音识别），不用人开口。

做法：
  1. 用 Mac 自带的中文语音（say）把组词读成音频，再把音调调高做出“像孩子”的声音；
  2. 用 adb 推到平板：/sdcard/Android/data/cn.midi.renzi/files/asrtest/batch/
  3. 用测试参数启动应用，应用在平板上逐个识别（和孩子读时用同一套断句和识别），结果写进 results.tsv；
  4. 拉回结果，用和应用里一样的规则判断“读对了”没有，算出判对率和误判率。

需要：Mac 上有 adb、ffmpeg；平板用 USB 连好，并装了 1.3 及以上版本。
用法：python3 tools/asr_device_test.py            # 默认 24 个字
      python3 tools/asr_device_test.py --n 20     # 少测一些，快一点
"""
import argparse, hashlib, os, random, re, shutil, subprocess, sys, tempfile, time, unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PKG = 'cn.midi.renzi'
REMOTE = '/sdcard/Android/data/%s/files/asrtest' % PKG
# 每种声音再做几种变化：原声、调高音调（像孩子）、调高音调并放慢（像孩子一个字一个字读）
STYLES = [('', 'anull'), ('-孩子', 'asetrate=16000*1.3,aresample=16000,atempo=0.85'),
          ('-孩子慢读', 'asetrate=16000*1.45,aresample=16000,atempo=0.62')]
DIGIT = dict(zip('0123456789', '零一二三四五六七八九'))


def sh(cmd, **kw):
    return subprocess.run(cmd, shell=isinstance(cmd, str), check=True, capture_output=True, text=True, **kw).stdout


def load_chars():
    src = open(os.path.join(ROOT, 'src', 'data.js'), encoding='utf-8').read()
    raw = src[src.index('const CHAR_RAW = `') + 18:]
    raw = raw[:raw.index('`')]
    ch = {}
    for line in raw.strip().split('\n'):
        p = line.split('|')
        if len(p) < 2:
            continue
        ch[p[0]] = {'py': p[1], 'words': p[2].split(',') if len(p) > 2 and p[2] else [],
                    'alt': p[5].split(';') if len(p) > 5 and p[5] else []}
    books = re.findall(r'\["[^"]*","([^"]+)"\]', src[:src.index('const CHAR_RAW')])
    order = []
    for g in books:
        for c in g:
            if c in ch and c not in order:
                order.append(c)
    return ch, order


def read_word(ch, c):   # 和网页 readWord() 一样
    for w in ch[c]['words']:
        if 2 <= len(w) <= 4 and '，' not in w:
            return w
    return ''


def toneless(p):
    p = re.sub('[ǖǘǚǜü]', 'v', (p or '').lower())
    p = ''.join(x for x in unicodedata.normalize('NFD', p) if unicodedata.category(x) != 'Mn')
    return re.sub('[^a-z]', '', p)


def readings(ch, c):
    x = ch[c]
    r = [toneless(x['py'])] + [toneless(a.split(' ')[0]) for a in x['alt']]
    return [y for y in r if y]


def match(ch, target, text):   # 和网页 asrMatch() 一样
    t = text.replace('10', '十')
    t = re.sub('[0-9]', lambda m: DIGIT[m.group(0)], t)
    hs = [c for c in t if '㐀' <= c <= '鿿']
    if target in hs:
        return True
    want = readings(ch, target)
    return any(h in ch and any(r in want for r in readings(ch, h)) for h in hs)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--n', type=int, default=24, help='测试多少个字')
    ap.add_argument('--keep', action='store_true', help='保留生成的音频')
    a = ap.parse_args()
    for tool in ('adb', 'ffmpeg', 'say'):
        if not shutil.which(tool):
            sys.exit('找不到 %s' % tool)
    if 'device' not in sh('adb devices').split('\n', 1)[1]:
        sys.exit('adb 没看到平板')
    # 找能用的普通话声音。新版语音要用完整名字，比如“Eddy (中文（中国大陆）)”；存成文件是空的声音不用
    names = []
    for line in sh(['say', '-v', '?']).splitlines():
        m = re.match(r'^(.*?)\s{2,}(zh_CN|zh_TW)\s', line)
        if m and (m.group(2) == 'zh_CN' or m.group(1).strip() == 'Meijia'):
            names.append(m.group(1).strip())
    voices = []
    for v in names:
        f = os.path.join(tempfile.gettempdir(), 'midi-probe.aiff')
        try:
            sh(['say', '-v', v, '-o', f, '天空'])
            if os.path.getsize(f) > 8000:
                voices.append(v)
        except subprocess.CalledProcessError:
            pass
    if not voices:
        sys.exit('这台 Mac 没有能用的中文语音')

    ch, order = load_chars()
    pool = [c for c in order if read_word(ch, c)]
    rnd = random.Random(7)
    step = max(1, len(pool) // a.n)
    chars = pool[::step][:a.n]

    tmp = tempfile.mkdtemp(prefix='midi-asr-')
    out = os.path.join(tmp, 'batch')
    os.makedirs(out)
    cache = os.path.join(tempfile.gettempdir(), 'midi-asr-cache')   # 生成过的音频留着，下次直接用
    os.makedirs(cache, exist_ok=True)
    items = {}   # 文件名 -> (目标字, 读的词, 类型, 声音)
    print('生成测试音频：%d 个字，声音 %s，每种 %d 个变化…' % (len(chars), '、'.join(voices), len(STYLES)))
    k = 0
    stuck = set()
    for c in chars:
        w = read_word(ch, c)
        other = rnd.choice([x for x in pool if x != c and not match(ch, c, read_word(ch, x))])
        jobs = [('ok', v, st, w) for v in voices for st in STYLES] + \
               [('wrong', v, rnd.choice(STYLES), read_word(ch, other)) for v in voices]
        for kind, v, (tag, af), text in jobs:
            name = 't%04d.wav' % k
            k += 1
            key = os.path.join(cache, hashlib.md5(('%s|%s|%s' % (v, af, text)).encode()).hexdigest() + '.wav')
            if v in stuck:
                continue
            if not os.path.exists(key):
                aiff = os.path.join(tmp, 'a.aiff')
                try:
                    sh(['say', '-v', v, '-o', aiff, text], timeout=20)
                except subprocess.TimeoutExpired:   # 个别声音偶尔会卡住，跳过这个声音
                    print('  声音 %s 卡住了，跳过' % v)
                    stuck.add(v)
                    continue
                sh(['ffmpeg', '-y', '-loglevel', 'error', '-i', aiff, '-ar', '16000', '-ac', '1', '-af',
                    'aresample=16000,' + af + ',volume=0.6', '-sample_fmt', 's16', key + '.tmp.wav'])
                os.rename(key + '.tmp.wav', key)
            shutil.copy(key, os.path.join(out, name))
            items[name] = (c, text, kind, v + tag)

    print('推送到平板并识别…')
    sh(['adb', 'shell', 'rm', '-rf', REMOTE + '/batch', REMOTE + '/results.tsv'])
    sh(['adb', 'shell', 'mkdir', '-p', REMOTE + '/batch'])
    sh(['adb', 'push', out + '/.', REMOTE + '/batch/'])
    sh('adb logcat -c')
    sh(['adb', 'shell', 'am', 'start', '-S', '-n', PKG + '/.MainActivity', '--ez', 'asrbatch', 'true'])
    t0 = time.time()
    while time.time() - t0 < 900:
        log = sh('adb logcat -d -s MidiASR:*')
        if 'BATCH_DONE' in log or 'batch failed' in log:
            break
        time.sleep(3)
    print(sh('adb logcat -d -s MidiASR:*').strip())
    res = os.path.join(tmp, 'results.tsv')
    sh(['adb', 'pull', REMOTE + '/results.tsv', res])
    sh(['adb', 'shell', 'rm', '-rf', REMOTE + '/batch', REMOTE + '/results.tsv'])

    stat = {}
    bad = []
    ms = []
    for line in open(res, encoding='utf-8'):
        f = line.rstrip('\n').split('\t')
        name, text, dec = f[0], f[1], int(f[2])
        c, said, kind, v = items[name]
        ok = match(ch, c, text)
        if f[3] == '1':
            ms.append(dec)
        style = '原声' if '-' not in v else v.split('-', 1)[1]
        grp = '读对的词（%s）' % style if kind == 'ok' else '故意读错（误判成对）'
        s = stat.setdefault(grp, [0, 0])
        s[0] += ok
        s[1] += 1
        if (kind == 'ok') != ok:
            bad.append('%s 目标“%s” 读“%s” 听到“%s” %s' % (v, c, said, text, '没判对' if kind == 'ok' else '误判成对'))
    print('\n=== 结果（判成“读对了”的比例）===')
    for g, (n, t) in stat.items():
        print('%-16s %3d / %3d = %5.1f%%' % (g, n, t, 100.0 * n / t))
    if ms:
        ms.sort()
        print('平板上识别一个词用时：中位数 %d 毫秒，最慢 %d 毫秒' % (ms[len(ms) // 2], ms[-1]))
    print('\n不一致的（最多 40 条）：')
    for b in bad[:40]:
        print('  ' + b)
    if a.keep:
        print('\n音频保留在', out)
    else:
        shutil.rmtree(tmp)


if __name__ == '__main__':
    main()
