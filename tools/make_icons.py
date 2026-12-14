"""用应用里的米迪矢量图生成应用图标（需要 playwright）。用法：python3 tools/make_icons.py"""
import os, re, json
from playwright.sync_api import sync_playwright
from PIL import Image
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'app', 'src', 'main', 'res')
art = open(os.path.join(ROOT, 'src', 'art.js'), encoding='utf-8').read()
BG = '''<div style="position:absolute;inset:0;background:radial-gradient(circle at 30% 22%,#7B5CFF 0,transparent 55%),radial-gradient(circle at 80% 85%,#FF5F8F 0,transparent 50%),linear-gradient(160deg,#3A2F9E,#141A55 60%,#0B0F35)"></div>
<svg style="position:absolute;inset:0" viewBox="0 0 512 512">
<g fill="#fff"><circle cx="70" cy="90" r="5"/><circle cx="440" cy="70" r="4"/><circle cx="460" cy="300" r="3"/><circle cx="50" cy="330" r="3.5"/><circle cx="110" cy="450" r="4"/><circle cx="400" cy="440" r="3"/></g>
<path fill="#FFD54A" d="M430 140l8 18 18 8-18 8-8 18-8-18-18-8 18-8zM86 190l6 13 13 6-13 6-6 13-6-13-13-6 13-6z"/>
<path d="M60 380c-30 30 60 40 200 0s230-110 200-130" stroke="#FFD54A" stroke-width="14" fill="none" stroke-linecap="round" opacity=".9"/></svg>'''
def page(body, size, transparent):
    return '<html><body style="margin:0;background:%s"><div style="position:relative;width:%dpx;height:%dpx;overflow:hidden">%s</div><script>%s</script></body></html>' % ('transparent' if transparent else '#000', size, size, body, art.replace('const ', 'var ').replace('let ', 'var '))
MID = '<div id="m" style="position:absolute;left:%s;top:%s;width:%s"></div><script>document.addEventListener("DOMContentLoaded",function(){});</script>'
with sync_playwright() as p:
    b = p.chromium.launch(); pg = b.new_page()
    def render(html, size, out, transparent=False):
        pg.set_viewport_size({'width': size, 'height': size}); pg.set_content(html)
        pg.evaluate('''([css])=>{var m=document.getElementById("m"); if(m){m.innerHTML=mascotSVG("happy").replace('viewBox="0 0 200 230"','viewBox="'+css+'"');m.firstChild.style.width="100%";m.firstChild.style.height="auto";}}''', [VB])
        pg.screenshot(path=out, omit_background=transparent, clip={'x': 0, 'y': 0, 'width': size, 'height': size})
    VB = '8 10 184 218'
    # 普通图标：圆角方形 + 星空 + 米迪
    render(page('<div style="position:absolute;inset:0;border-radius:110px;overflow:hidden">' + BG + MID % ('15%', '8%', '70%') + '</div>', 512, True), 512, '/tmp/legacy.png', True)
    # 自适应图标背景、前景（前景在中间安全区）
    render(page(BG, 432, False), 432, '/tmp/bg.png')
    render(page(MID % ('27%', '22%', '46%'), 432, True), 432, '/tmp/fg.png', True)
    b.close()
for name, src in [('ic_launcher', '/tmp/legacy.png'), ('ic_launcher_background', '/tmp/bg.png'), ('ic_launcher_foreground', '/tmp/fg.png')]:
    im = Image.open(src).convert('RGBA')
    base = 48 if name == 'ic_launcher' else 108
    for d, m in {'mdpi': 1, 'hdpi': 1.5, 'xhdpi': 2, 'xxhdpi': 3, 'xxxhdpi': 4}.items():
        o = os.path.join(RES, 'mipmap-' + d); os.makedirs(o, exist_ok=True)
        im.resize((int(base * m), int(base * m)), Image.LANCZOS).save(os.path.join(o, name + '.png'))
Image.open('/tmp/legacy.png').save(os.path.join(ROOT, 'tools', 'icon-512.png'))
print('icons ok')
