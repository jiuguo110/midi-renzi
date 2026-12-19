# 把模拟器测试和网页走查的结果整理成测试报告（GitHub Actions 用）。
#   python3 report.py 输出目录 --web 网页结果目录 --emu 模拟器结果目录 --base 截图网址前缀 --full 完整报告网址 --run 运行页面网址 --sha 提交
# 输出：
#   输出目录/full/report.html   完整报告（全部步骤、日志、原图），作为 Actions 的附件保存
#   输出目录/branch/report.md   完整报告（手机上在 GitHub 里直接看，图片缩小过），推到 ci-reports 分支
#   输出目录/branch/img/*.jpg   缩小的截图
#   输出目录/comment.md         贴在 PR 下面的摘要
import argparse, html, json, os, shutil
from urllib.parse import quote
from PIL import Image
ap = argparse.ArgumentParser()
ap.add_argument('out'); ap.add_argument('--web'); ap.add_argument('--emu'); ap.add_argument('--base', default='img/')
ap.add_argument('--full', default=''); ap.add_argument('--run', default=''); ap.add_argument('--sha', default='')
a = ap.parse_args()
OUT = a.out; FULL = os.path.join(OUT, 'full'); BR = os.path.join(OUT, 'branch'); IMG = os.path.join(BR, 'img')
for d in (FULL, IMG): os.makedirs(d, exist_ok=True)
def load(d, name):
    f = os.path.join(d or '', name)
    if d and os.path.exists(f): return json.load(open(f, encoding='utf-8')), d
    return None, d
emu, emud = load(a.emu, 'android.json'); web, webd = load(a.web, 'web.json')
def small(src_dir, f, width):
    """缩小成 jpg 放进 branch/img，返回文件名"""
    src = os.path.join(src_dir, f)
    if not os.path.exists(src): return None
    nm = os.path.splitext(f)[0] + '.jpg'
    try:
        im = Image.open(src).convert('RGB')
        if im.width > width: im = im.resize((width, round(im.height * width / im.width)))
        im.save(os.path.join(IMG, nm), quality=72, optimize=True)
        shutil.copy(src, os.path.join(FULL, f))
        return nm
    except Exception:
        return None
def count(s): return (sum(1 for t in s['tests'] if t['ok']), len(s['tests'])) if s else (0, 0)
ce, cw = count(emu), count(web)
mark = lambda ok: '✓' if ok else '✗'
dev = (emu or {}).get('device') or {}
apk = json.load(open(os.path.join(a.emu, 'apksize.json'))) if a.emu and os.path.exists(os.path.join(a.emu, 'apksize.json')) else None
MB = lambda n: '%.1f MB' % (n / 1048576)
SZ = lambda b: ('%.1f MB' % (b / 1048576)) if b >= 104858 else ('%d KB' % round(b / 1024))
apktxt = ('安装包 %s（main 上是 %s，%s%s），最低安卓 API %s（安卓 5.0）' % (MB(apk['new']), MB(apk['old']), '多了 ' if apk['new'] >= apk['old'] else '少了 ', SZ(abs(apk['new'] - apk['old'])), apk.get('minSdk', '?'))) if apk and apk.get('old') else (('安装包 %s' % MB(apk['new'])) if apk else '')
devtxt = ('%s，%s，安卓 API %s' % (dev.get('model', ''), dev.get('size', ''), dev.get('sdk', ''))) if dev else ''
# ---------- 截图缩小 ----------
for t in (emu or {}).get('tests', []): t['img'] = [small(emud, f, 720) for f in t['shots']]
for t in (web or {}).get('tests', []): t['img'] = [small(webd, f, 1080 if f.endswith('_raw.png') else 480) for f in t['shots']]
# ---------- 完整报告（markdown，推到分支，手机上看） ----------
md = ['# 米迪认字 自动测试完整报告', '', '提交 `%s`%s' % (a.sha[:7], ('　[这次运行](%s)' % a.run) if a.run else ''), '']
md.append('**平板模拟器**：%s / %s 通过%s　**网页走查**：%s / %s 通过' % (ce[0], ce[1], ('（' + devtxt + '）') if devtxt else '', cw[0], cw[1]))
md.append(''); md.append(apktxt) if apktxt else None
md.append(''); md.append('> 模拟器上的语音识别（arm64 库）和读音（模拟器自带语音）测不准，测试里改成大人判断；最后还要在 MatePad 上实测。'); md.append('')
if emu and emu.get('fatal'): md += ['## 模拟器测试没跑完', '', '```', emu['fatal'][-3000:], '```', '']
for title, s in (('平板模拟器', emu), ('网页走查（电脑浏览器模拟平板和手机）', web)):
    if not s: md += ['## ' + title, '', '没有结果（这一部分没跑起来，看运行日志）。', '']; continue
    md += ['## ' + title, '']
    for t in s['tests']:
        md.append('### %s %s（%ds）' % (mark(t['ok']), t['name'], t.get('secs', 0)))
        md.append('')
        for c in t['checks']: md.append('- %s %s' % (mark(c['ok']), c['name']))
        for p in t['problems']: md.append('- ✗ %s' % p)
        if not t['checks'] and not t['problems']: md.append('- ✓ 跑完没有报错')
        md.append('')
        imgs = [i for i in t.get('img', []) if i]
        if imgs: md.append(' '.join('<img src="img/%s" width="%d">' % (quote(i), 360 if title == '平板模拟器' else 240) for i in imgs)); md.append('')
        if not t['ok'] and t.get('log'): md += ['<details><summary>日志</summary>', '', '```', t['log'][-4000:], '```', '', '</details>', '']
open(os.path.join(BR, 'report.md'), 'w', encoding='utf-8').write('\n'.join(md))
# ---------- 完整报告（HTML，附件） ----------
h = ['<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>米迪认字 测试报告</title>',
     '<style>body{font:16px/1.6 system-ui,"PingFang SC",sans-serif;max-width:1100px;margin:auto;padding:16px;color:#14183A}h3{margin:22px 0 6px}.ok{color:#1a8f55}.no{color:#c0392b}'
     'img{max-width:100%;border:1px solid #ccd;border-radius:8px;margin:4px}.shots{display:flex;flex-wrap:wrap;gap:6px}.shots img{width:340px}pre{background:#f4f5fb;padding:10px;overflow:auto;font-size:12px;max-height:420px}</style>',
     '<h1>米迪认字 自动测试报告</h1><p>提交 %s　平板模拟器 %d/%d 通过 %s　网页走查 %d/%d 通过</p>' % (html.escape(a.sha[:7]), ce[0], ce[1], html.escape(devtxt), cw[0], cw[1]),
     '<p>模拟器上的语音识别和读音测不准，最后还要在 MatePad 上实测。</p>']
for title, s in (('平板模拟器', emu), ('网页走查', web)):
    h.append('<h2>%s</h2>' % title)
    if not s: h.append('<p>没有结果。</p>'); continue
    if s.get('fatal'): h.append('<pre>%s</pre>' % html.escape(s['fatal']))
    for t in s['tests']:
        h.append('<h3 class="%s">%s %s（%ds）</h3><ul>' % ('ok' if t['ok'] else 'no', mark(t['ok']), html.escape(t['name']), t.get('secs', 0)))
        for c in t['checks']: h.append('<li class="%s">%s %s</li>' % ('ok' if c['ok'] else 'no', mark(c['ok']), html.escape(c['name'])))
        for p in t['problems']: h.append('<li class="no">✗ %s</li>' % html.escape(p))
        h.append('</ul><div class="shots">' + ''.join('<a href="%s"><img src="%s" loading="lazy"></a>' % (quote(f), quote(f)) for f in t['shots']) + '</div>')
        if t.get('log'): h.append('<details%s><summary>日志</summary><pre>%s</pre></details>' % ('' if t['ok'] else ' open', html.escape(t['log'])))
if emud and os.path.exists(os.path.join(emud, 'logcat.txt')):
    shutil.copy(os.path.join(emud, 'logcat.txt'), FULL); h.append('<p><a href="logcat.txt">安卓系统错误日志 logcat</a></p>')
open(os.path.join(FULL, 'report.html'), 'w', encoding='utf-8').write('\n'.join(h))
# ---------- PR 下面的摘要 ----------
cm = ['<!-- midi-ci-report -->', '## 自动测试报告 · `%s`' % a.sha[:7], '']
allok = emu and web and ce[0] == ce[1] and cw[0] == cw[1] and not emu.get('fatal')
cm.append(('**全部通过** ✓' if allok else '**有没通过的** ✗') + '　平板模拟器 %d/%d · 网页走查 %d/%d' % (ce[0], ce[1], cw[0], cw[1]))
if devtxt: cm.append(''); cm.append('模拟器：' + devtxt)
if apktxt: cm.append(''); cm.append(apktxt)
cm += ['', '| 平板模拟器 | 结果 |', '|---|---|']
for t in (emu or {}).get('tests', []): cm.append('| %s | %s |' % (t['name'], mark(t['ok'])))
if not emu: cm.append('| 没跑起来 | ✗ |')
elif emu.get('fatal'): cm.append('| 中途出错停下 | ✗ |')
cm += ['', '| 网页走查 | 结果 |', '|---|---|']
for t in (web or {}).get('tests', []): cm.append('| %s | %s |' % (t['name'], mark(t['ok'])))
if not web: cm.append('| 没跑起来 | ✗ |')
bad = [t for s in (emu, web) if s for t in s['tests'] if not t['ok']]
if bad:
    cm += ['', '### 没通过的', '']
    for t in bad[:8]:
        why = '；'.join([c['name'] for c in t['checks'] if not c['ok']][:3] + t['problems'][:2])
        cm.append('<details><summary>✗ %s：%s</summary>' % (html.escape(t['name']), html.escape(why[:300])))
        cm.append('')
        ims = [i for i in t.get('img', []) if i][-2:]
        if ims: cm.append(' '.join('<img src="%s%s" width="300">' % (a.base, quote(i)) for i in ims)); cm.append('')
        if t.get('log'): cm += ['```', t['log'][-1500:], '```']
        cm += ['', '</details>', '']
if emu:
    cm += ['', '### 平板上的画面（横屏、竖屏）', '']
    for t in emu['tests']:
        ims = [i for i in t.get('img', []) if i]
        if not ims: continue
        cm.append('**%s**' % t['name']); cm.append('')
        cm.append(' '.join('<img src="%s%s" width="%d">' % (a.base, quote(i), 260 if '竖屏' in i else 400) for i in ims[:4])); cm.append('')
cm += ['', '完整报告（全部步骤、截图和日志）：' + ('[在手机上看](%s)' % a.full if a.full else '') + ('　[下载 HTML 版](%s)' % a.run if a.run else ''), '',
       '模拟器上的语音识别和读音测不准，最后还要在 MatePad 上实测。']
open(os.path.join(OUT, 'comment.md'), 'w', encoding='utf-8').write('\n'.join(cm))
open(os.path.join(OUT, 'allok'), 'w').write('1' if allok else '0')
print('\n'.join(cm[:6]))
