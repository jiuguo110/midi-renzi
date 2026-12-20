# 真平板尺寸扫描：孩子用的每个画面都不该上下滚动（星空、奖章、外星朋友、家长区是长列表，可以滚）
# 用法：python3 scan_land.py 1137 679 PL   （华为 MatePad 11 横屏去掉状态栏后的网页尺寸；竖屏是 712 1106 PP）
# 走查常用的 1280×800 比真平板横屏高 121px，那里不滚不代表平板上不滚
import sys, os, pathlib
from playwright.sync_api import sync_playwright
path = pathlib.Path(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
W, H, N = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3]
mock = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'v26b.py'), encoding='utf-8').read().split('mock = """')[1].split('"""')[0]
res = []
errs = []
LIST = ('星空', '奖章', '外星朋友', '家长区')
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': W, 'height': H})
    pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name', '迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    if pg.query_selector('.modal [data-a=mclose]'): pg.click('.modal [data-a=mclose]')
    ev = lambda c: pg.evaluate('c=>__midi.run(c)', c)
    def meas(name, wait=700, shot=False):
        pg.wait_for_timeout(wait)
        r = pg.evaluate("""()=>{const se=document.scrollingElement;let inner=[];
          document.querySelectorAll('main *, .modal *').forEach(e=>{const cs=getComputedStyle(e);if((cs.overflowY==='auto'||cs.overflowY==='scroll')&&e.scrollHeight>e.clientHeight+2)inner.push((e.className||e.tagName)+':'+(e.scrollHeight-e.clientHeight))});
          return {page:se.scrollHeight-innerHeight, inner:inner.slice(0,3)}}""")
        res.append((name, r['page'], r['inner']))
        if r['page'] > 2 or shot: pg.screenshot(path=f'S_{N}_{len(res):02d}.png', full_page=True)
        print('%-28s 页面多出 %4d  %s' % (name, r['page'], ' '.join(r['inner'])))
    # 先学一些字，像用了几周
    ev("""(()=>{S.settings.reviewDay=-1;const cs=Object.keys(CH).slice(0,140);cs.forEach((c,i)=>{const k=cardOf(c);k.l=1+i%5;k.d=addDays(today(),i%3);k.s=addDays(today(),-3)});
      S.progress=Math.max(S.progress||0,8);for(let d=1;d<9;d++){S.log[addDays(today(),-d)]={a:20,r:17,n:3}};S.streak=5;save();showHome()})()""")
    meas('首页（还没出发）')
    for g in ['pin', 'word']:
        ev("todayGame=()=>'%s';startDaily()" % g); pg.wait_for_timeout(3500)
        n = ev('session.steps.length')
        seen = set()
        for i in range(n):
            k = ev("(()=>{const s=session.steps[%d];return s.k+'/'+(s.t||'')})()" % i)
            if k in seen: continue
            seen.add(k)
            ev("clearTimers();session.i=%d;showStep()" % i); meas('航线(%s) %d %s' % (g, i, k), 1200)
        ev("quitSession()"); pg.wait_for_timeout(300)
    for wr in ['anti', 'abb', 'sent']:
        ev("(()=>{todayGame=()=>'word';const r0=window.__wr0||(window.__wr0=wordRound);wordRound=function(){return r0('%s')};startDaily()})()" % wr); pg.wait_for_timeout(3500)
        i = ev("session.steps.findIndex(s=>s.k==='word')")
        if i >= 0: ev("clearTimers();session.i=%d;showStep()" % i); meas('词语小游戏 ' + wr, 1200)
        ev("quitSession()"); pg.wait_for_timeout(300)
    ev("S.lastDone=today();save();showHome()"); meas('首页（航线做完）')
    ev("startFree();session.tired=true;next()"); pg.wait_for_timeout(6000); meas('首页（累了停下）', 300)
    ev("S.lastDone='';save();showHome()")
    for name, code in [('星空', "showMap()"), ('奖章', "showBadges()"), ('外星朋友', "showFriends()"), ('谁在学习', "showWho()"),
                       ('小测验选择', "showTestPick()"), ('听写选择', "showDictPick()"), ('我的心愿', "showWishes()"),
                       ('小故事', "openStory(STORIES[0].id)"), ('古诗', "openPoem(POEMS[0].id)"),
                       ('古诗读完', "(()=>{openPoem(POEMS[0].id);STY.done=STY.done.map(()=>true);poemFinish()})()"),
                       ('开宝箱', "openChest()"), ('识字量测试', "startLevelTest()"), ('小测验', "startTest('learned')"),
                       ('休息', "showRest(()=>{},'rest')"), ('该睡觉', "showRest(()=>{},'night')")]:
        try:
            ev("try{if(REST.on)endRest()}catch(e){};if(session)quitSession();showHome()"); pg.wait_for_timeout(300)
            ev(code); meas(name, 1500)
        except Exception as e:
            print(name, '出错', str(e)[:120])
    ev("try{if(REST.on)endRest()}catch(e){};showHome()")
    for t in ['week', 'wish', 'stats', 'progress', 'chars', 'tests', 'dicts', 'kids', 'set', 'help']:
        ev("showParent('%s')" % t); meas('家长区 ' + t, 500)
    for n, v, _ in res:
        if n.startswith(LIST): continue
        print(('  ok  ' if v <= 2 else '  BAD ') + '%s 一屏放下%s' % (n, '' if v <= 2 else '（多出 %dpx，要上下拖）' % v))
    print('errors', errs)
