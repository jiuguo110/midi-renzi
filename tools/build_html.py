"""把 src/ 下的样式、数据和脚本合成一个离线网页：dist/米迪认字.html（同时复制到安卓 assets）。"""
import os, shutil
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = lambda *p: open(os.path.join(ROOT, *p), encoding='utf-8').read()
app = '\n'.join(S('src', f) for f in ['data.js', 'write.js', 'stories.js', 'poems.js', 'sentences.js', 'art.js', 'core.js', 'engine.js', 'ui.js', 'dict.js', 'story.js', 'rest.js', 'sent.js', 'words.js', 'reward.js', 'print.js', 'parent.js'])
pixi = S('vendor', 'pixi.min.js') + '\n' + S('vendor', 'hanzi-writer.min.js')
html = S('src', 'shell.html').replace('/*__CSS__*/', S('src', 'style.css')).replace('/*__PIXI__*/', pixi).replace('/*__APP__*/', app)
out = os.path.join(ROOT, 'dist', '米迪认字.html')
open(out, 'w', encoding='utf-8').write(html)
assets = os.path.join(ROOT, 'app', 'src', 'main', 'assets')
os.makedirs(assets, exist_ok=True)
shutil.copy(out, os.path.join(assets, 'index.html'))
for extra in ['strokes.js', 'family.js']:   # 听写的笔画数据、字族数据，网页版也要放在旁边
    if os.path.exists(os.path.join(assets, extra)): shutil.copy(os.path.join(assets, extra), os.path.join(ROOT, 'dist', extra))
print('ok', len(html.encode()) // 1024, 'KB')
