# 网页自动走查（Playwright）：2.5 新功能——家长周报、识字量测试、字族识字、小故事阅读
# 用法：python3 v25.py 800 1280 P   （也跑 1280 800 L、390 844 M）
import sys, os, pathlib, random
from playwright.sync_api import sync_playwright
path = pathlib.Path(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
W, H, N = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3]
mock = """window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};
window.__reply=null;window.AndroidASR={available:()=>true,kind:()=>'offline',stop:()=>{},start:()=>{setTimeout(()=>asrState('listening'),30);setTimeout(()=>{asrResult(JSON.stringify(window.__reply?window.__reply():['苹果']))},250)}};"""
U1 = '天地人你我他一二三四五上下口耳目手足站坐日月山川水火田禾六七八九十'
errs, bad = [], []
def check(ok, msg):
    print(('  ok  ' if ok else '  BAD ') + msg)
    if not ok: bad.append(msg)
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': W, 'height': H})
    pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name', '迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    ev = lambda c: pg.evaluate('c=>__midi.run(c)', c)
    scroll = lambda: pg.evaluate('document.documentElement.scrollHeight-innerHeight')
    ev("(()=>{'%s'.split('').forEach(c=>{const k=cardOf(c);k.l=3;k.d=addDays(today(),3);k.s=addDays(today(),-3)});S.lastDone=today();save();showHome()})()" % U1)
    print('1) 识字量测试')
    check(bool(pg.query_selector('[data-a=lvgo]')), '首页有“我认识多少字？”提醒')
    ev('showTestPick()'); pg.wait_for_timeout(300)
    pg.click('[data-a=tstart][data-k=level]'); pg.wait_for_timeout(700)
    n0 = ev('Object.keys(S.cards).length')
    for i in range(120):
        s = ev("(()=>{const s=cur();return s?{c:s.c,b:s.lvb}:null})()")
        if not s: break
        if s['b'] < 2: pg.click('.opt[data-o="%s"]' % s['c'], force=True)
        else: pg.click('.opt:not([data-o="%s"])' % s['c'], force=True)
        pg.wait_for_timeout(120); ev('next()'); pg.wait_for_timeout(60)
    pg.wait_for_timeout(800); pg.screenshot(path=f'V_{N}_level.png')
    lv = ev('JSON.stringify(S.levels)')
    check('"n"' in lv and bool(pg.query_selector('.lvfin')), '结果页和记录：' + lv)
    check(ev('Object.keys(S.cards).length') == n0, '测试没改认字进度')
    check(scroll() <= 2, '结果页不用上下拖')
    print('2) 家长周报')
    ev("showParent('week')"); pg.wait_for_timeout(400); pg.screenshot(path=f'V_{N}_week.png', full_page=True)
    check(bool(pg.query_selector('.wk-head')) and bool(pg.query_selector('.wk-level svg')), '本周页有天数和识字量曲线')
    check(pg.evaluate('document.documentElement.scrollWidth-innerWidth') <= 1, '本周页没有横向溢出')
    print('3) 字族识字')
    ev("'清请'.split('').forEach(c=>{const k=cardOf(c);k.l=2;k.d=addDays(today(),3)});save()")
    ev("(()=>{session=newSession('free',[{k:'learn',c:'晴'}]);screen='session';app.innerHTML='';engineScene('session');showStep()})()"); pg.wait_for_timeout(700)
    pg.screenshot(path=f'V_{N}_family.png')
    check(bool(pg.query_selector('.famw')) and len(pg.query_selector_all('.fm.got')) >= 2, '认“晴”时有青字一家，认识的亮着')
    check(scroll() <= 2, '认新字页不用上下拖')
    print('4) 小故事阅读')
    ev("showMap('1a')"); pg.wait_for_timeout(500)
    el = pg.query_selector('.stcard [data-a=storyopen]'); check(bool(el), '星空里第一单元下面有故事入口')
    el.scroll_into_view_if_needed(); el.click(); pg.wait_for_timeout(600); pg.screenshot(path=f'V_{N}_story.png')
    check(scroll() <= 2, '故事页不用上下拖')
    for k in range(ev('STY.s.lines.length')):
        line = ev('STY.s.lines[%d]' % k)
        pg.evaluate("()=>{window.__reply=()=>['%s']}" % line)
        pg.click('[data-a=stmic]'); pg.wait_for_timeout(1500)
    pg.wait_for_timeout(500); pg.screenshot(path=f'V_{N}_storyfin.png')
    check(bool(pg.query_selector('.fin.stry')) and '"1a-0"' in ev('JSON.stringify(S.stories)'), '读完一个故事，记下来了')
    check('story1' in ev('JSON.stringify(S.badges||{})'), '拿到“小读者”奖章')
    pg.click('[data-a=sthome]'); pg.wait_for_timeout(300); check(ev('screen') == 'map', '回到星空')
    print('errors', errs[:5]); print('BAD', bad)
