# 网页自动走查（Playwright）：2.6 第二批——每课短句、词语小游戏、拼字、累了就停、占格和大小提示，以及“题量不变”“家长都能关”
# 用法：python3 v26b.py 800 1280 P   （也跑 1280 800 L、390 844 M）
import sys, os, pathlib
from playwright.sync_api import sync_playwright
path = pathlib.Path(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
W, H, N = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3]
mock = """window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};
window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j},saveImage:()=>'ok',hasFileBackup:()=>true};
window.__reply=null;window.AndroidASR={available:()=>true,kind:()=>'offline',stop:()=>{},start:()=>{setTimeout(()=>asrState('listening'),30);setTimeout(()=>{asrResult(JSON.stringify(window.__reply?window.__reply():['苹果']))},250)}};"""
errs, bad = [], []
def check(ok, msg):
    print(('  ok  ' if ok else '  BAD ') + msg)
    if not ok: bad.append(msg)
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': W, 'height': H})
    pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.on('console', lambda m: errs.append(m.text) if m.type == 'error' and 'strokes.js' not in m.text and 'family.js' not in m.text else None)
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name', '迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    ev = lambda c: pg.evaluate('c=>__midi.run(c)', c)
    scroll = lambda: pg.evaluate('document.documentElement.scrollHeight-innerHeight')
    # 孩子要点的按钮，最短的一边不小于 88（和原来走查用的标准一样；“再听一遍”和点米迪是每道题都有的老按钮，不算在这里）
    small = lambda: pg.evaluate("[...document.querySelectorAll('.s2main button,.s2foot button')].filter(b=>!b.disabled&&!b.closest('.modal')&&!b.matches('.homeb,.link,.btn.sm,.earb,.bmidi')).map(b=>{const r=b.getBoundingClientRect();return [(b.dataset.a||b.className)+(b.textContent||'').trim().slice(0,4),Math.round(Math.min(r.width,r.height))]}).filter(x=>x[1]&&x[1]<88)")
    def jump(k):   # 跳到某一种题（前面的题直接算过，不改进度）
        i = ev("session.steps.findIndex(s=>%s)" % k)
        if i < 0: return False
        ev("clearTimers();session.i=%d;showStep()" % i); pg.wait_for_timeout(700); return True
    print('1) 每课短句（读一读）')
    ev("startDaily()"); pg.wait_for_timeout(3800)
    check(jump("s.k==='sent'"), '一上第一课的航线里有一句话')
    pg.screenshot(path=f'B_{N}_sent.png')
    sm = small(); check(not sm, '短句页按钮都够大%s' % (sm or ''))
    check(ev('stationOf(cur())') == 2, '短句在“读一读”这一站，不是新站')
    check(pg.evaluate("document.querySelectorAll('.sentp .nwc').length") >= 2, '今天学的字标出来了')
    check(scroll() <= 2, '短句页不用上下拖')
    line = ev('cur().line'); pg.evaluate("l=>{window.__reply=()=>[l]}", line)
    i0 = ev('session.i'); pg.click('[data-a=sntmic]'); pg.wait_for_timeout(2400)
    check(ev('session.i') == i0 + 1, '读对了自动进下一步')
    ev("quitSession()"); pg.wait_for_timeout(300)
    ev("S.settings.sent=false;save();startDaily()"); pg.wait_for_timeout(3800)
    check(ev("session.steps.findIndex(s=>s.k==='sent')") < 0, '家长关掉“读一读带一句话”就没有短句')
    ev("quitSession();S.settings.sent=true;save()")
    print('2) 题量不变')
    # 准备：认识一上的字，很多字今天该复习，拼字能用
    ev("(()=>{const cs=[];LESSONS.slice(0,30).forEach(L=>L.chars.forEach(c=>cs.push(c)));cs.forEach((c,i)=>{const k=cardOf(c);k.l=2;k.d=today();k.s=addDays(today(),-5)});S.progress=30;save()})()")
    tot = lambda p: "(()=>{const p=plan();return p.nw.length*4+p.due.length+p.slip.length+p.weak.length+(p.xtra||0)})()"
    ev("S.settings.sent=false;S.settings.wgame=false;S.settings.pin=false;save()"); off = ev(tot(0)); moff = ev('dayMinutes(plan(),0)')
    ev("S.settings.sent=true;S.settings.wgame=true;S.settings.pin=true;save();todayGame=()=>'word'"); on = ev(tot(0)); mon = ev('dayMinutes(plan(),0)')
    cap = ev('dailyCap()')
    check(on <= cap and off <= cap, '新玩法开不开，都不超过每天题量上限 %d（关 %d，开 %d）' % (cap, off, on))
    check(abs(mon - moff) <= 1, '首页写的大约几分钟差不多（关 %d 分钟，开 %d 分钟）' % (moff, mon))
    print('3) 词语小游戏（打陨石这一站，按天轮换）')
    for kind in ['anti', 'abb', 'sent']:
        ev("(()=>{const r0=window.__wr0||(window.__wr0=wordRound);wordRound=function(){return r0('%s')}})()" % kind)
        ev("startDaily()"); pg.wait_for_timeout(3800)
        check(jump("s.k==='word'"), '词语小游戏（%s）在航线里' % kind)
        check(ev('stationOf(cur())') == 1, '在“打陨石”这一站')
        pg.screenshot(path=f'B_{N}_word_{kind}.png')
        sm = small(); check(not sm, '按钮都够大（%s）%s' % (kind, sm or ''))
        check(scroll() <= 2, '不用上下拖（%s）' % kind)
        i0 = ev('session.i')
        if kind == 'anti':
            pairs = ev('cur().w.pairs'); tiles = ev('cur().w.tiles')
            # 先点错一对
            a, c = pairs[0][0], pairs[1][0]
            pg.click('[data-a=wgtap][data-i="%d"]' % tiles.index(a)); pg.click('[data-a=wgtap][data-i="%d"]' % tiles.index(c)); pg.wait_for_timeout(300)
            check(ev('cur().w.got.length') == 0, '点错一对不算，晃一晃')
            for pr in pairs:
                ts = ev('cur().w.tiles'); got = ev('cur().w.got')
                ia = [i for i, x in enumerate(ts) if x == pr[0] and i not in got][0]
                ib = [i for i, x in enumerate(ts) if x == pr[1] and i not in got and i != ia][0]
                pg.click('[data-a=wgtap][data-i="%d"]' % ia); pg.wait_for_timeout(150); pg.click('[data-a=wgtap][data-i="%d"]' % ib); pg.wait_for_timeout(300)
        elif kind == 'abb':
            items = ev('cur().w.items'); right = ev('cur().w.right')
            pg.click('[data-a=wgl][data-i="0"]'); wrong = [i for i, t in enumerate(right) if t != items[0][1]][0]
            pg.click('[data-a=wgr][data-i="%d"]' % wrong); pg.wait_for_timeout(300)
            check(ev('cur().w.got.length') == 0, '连错不算')
            for i, x in enumerate(items):
                pg.click('[data-a=wgl][data-i="%d"]' % i); pg.click('[data-a=wgr][data-i="%d"]' % right.index(x[1])); pg.wait_for_timeout(250)
        else:
            cards = ev('cur().w.cards'); pool = ev('cur().w.pool')
            wrongk = [k for k in pool if cards[k] != cards[0]][0]
            pg.click('[data-a=wgc][data-k="%d"]' % wrongk); pg.wait_for_timeout(300)
            check(ev('cur().w.built.length') == 0, '顺序点错不算')
            for pos in range(len(cards)):
                built = ev('cur().w.built'); k = [k for k in pool if cards[k] == cards[pos] and k not in built][0]
                pg.click('[data-a=wgc][data-k="%d"]' % k); pg.wait_for_timeout(250)
        pg.wait_for_timeout(500); pg.screenshot(path=f'B_{N}_word_{kind}_done.png')
        pg.wait_for_timeout(4500)
        check(ev('session.i') == i0 + 1, '%s 做完进下一题' % kind)
        ev("quitSession()"); pg.wait_for_timeout(200)
    print('4) 拼字（复习题换题型）')
    ev("todayGame=()=>'pin'")
    check(ev('pzReady()'), '认识一上的字以后拼字能用：%d 个字' % ev('pzPool().length'))
    for t in range(6):   # 今天要复习的字是随机挑的，碰巧一个能拼的都没有就再开一次
        ev("startDaily()"); pg.wait_for_timeout(3800)
        npin = ev("session.steps.filter(s=>s.k==='quiz'&&s.t==='pz').length")
        if npin: break
        ev("quitSession()"); pg.wait_for_timeout(300)
    check(1 <= npin <= 2, '1～2 道复习题换成拼字：%d 道' % npin)
    check(jump("s.k==='quiz'&&s.t==='pz'"), '跳到拼字题')
    pg.screenshot(path=f'B_{N}_pin.png'); check(scroll() <= 2, '拼字页不用上下拖')
    sm = small(); check(not sm, '拼字页按钮都够大%s' % (sm or ''))
    c, sem, ph = ev('cur().c'), ev('cur().pz.sem'), ev('cur().pz.ph')
    w0 = ev("S.cards['%s'].w" % c)
    so = ev('cur().pz.so'); wrong = [v for v in so if v != sem][0]
    pg.click('[data-a=pza][data-v="%s"]' % wrong); pg.wait_for_timeout(300)
    check(ev("S.cards['%s'].w" % c) == w0 + 1, '第一次拼错算一次答错（复习会早点再来）')
    pg.click('[data-a=pza][data-v="%s"]' % sem); pg.click('[data-a=pzb][data-v="%s"]' % ph); pg.wait_for_timeout(500)
    check(bool(pg.query_selector('.pz-ans.on')), '拼对了显示“%s”' % c); pg.screenshot(path=f'B_{N}_pin_done.png')
    i0 = ev('session.i'); pg.wait_for_timeout(2800); check(ev('session.i') == i0 + 1, '拼完进下一题')
    ev("quitSession()")
    print('5) 累了就停')
    ev("S.settings.pin=true;S.settings.wgame=true;save()")
    ev("startDaily()"); pg.wait_for_timeout(3800)
    jump("s.k==='quiz'&&s.g")
    for k in range(3):
        ev("(()=>{const st=cur();session.shownAt=Date.now();result(st,false);next()})()"); pg.wait_for_timeout(200)
    pg.wait_for_timeout(500); pg.screenshot(path=f'B_{N}_tired.png')
    check('休息一下' in pg.inner_text('#bbub'), '连错 3 题，米迪在这一题的画面上说休息一下（不加新画面）')
    pg.wait_for_timeout(4800)
    check(ev('screen') == 'home' and '累了' in pg.inner_text('.h2bub'), '过几秒回到首页，米迪说休息好了再来')
    check(ev("(S.log[today()]||{}).tr") == 1, '记下这天累了一次（周报里会提）')
    ev("S.settings.tired=false;save();startDaily()"); pg.wait_for_timeout(3800); jump("s.k==='quiz'&&s.g")
    for k in range(3): ev("(()=>{const st=cur();result(st,false);next()})()"); pg.wait_for_timeout(200)
    check(ev('screen') == 'session' and '休息一下' not in pg.inner_text('#bbub'), '家长关掉“累了就停”就不提醒')
    ev("quitSession();S.settings.tired=true;save()")
    print('6) 占格和大小提示')
    pg.evaluate("()=>new Promise(r=>__midi.run('loadStrokes')(r))"); pg.wait_for_timeout(300)
    if ev('!!window.MIDI_STROKES'):
        res = ev("""(()=>{const c='口',m=[].concat.apply([],MIDI_STROKES[c].medians).map(p=>({x:p[0],y:p[1]}));
          const sc=(f,dx,dy)=>m.map(p=>({x:512+(p.x-512)*f+dx,y:388+(p.y-388)*f+dy}));
          return [posHint(c,m).k,posHint(c,sc(.5,0,0)).k,posHint(c,sc(1.5,0,0)).k,posHint(c,sc(1,250,0)).txt,posHint(c,sc(1,0,-250)).txt,posHint(c,[])]})()""")
        check(res[0] == 'ok', '照标准写：写在中间，大小合适')
        check(res[1] == 'small' and res[2] == 'big', '写小了、写大了都能看出来')
        check('往左' in res[3] and '往上' in res[4], '偏右提示往左、偏下提示往上：%s / %s' % (res[3], res[4]))
        check(res[5] is None, '没有笔画坐标就不说')
        ev("S.settings.pos=false"); check(ev("posWorst(['口'],[{pts:[{x:0,y:0},{x:50,y:50}]}])") is None, '家长关掉占格提示就不说'); ev("S.settings.pos=true")
    else: print('  （没有笔画数据，跳过）')
    print('7) 家长区：新玩法都能关')
    ev("showParent('set')"); pg.wait_for_timeout(300)
    ks = pg.evaluate("[...new Set([...document.querySelectorAll('[data-a=onoff]')].map(b=>b.dataset.k))]")
    check(set(ks) >= {'wgame', 'pin', 'sent', 'poems', 'pos', 'tired'}, '开关齐全：%s' % ks)
    el = pg.query_selector('text=2.6 新玩法'); el.scroll_into_view_if_needed() if el else None; pg.wait_for_timeout(200)
    pg.screenshot(path=f'B_{N}_settings.png')
    print('8) 首页没有加新按钮、航线还是原来的站')
    ev('showHome()'); pg.wait_for_timeout(400)
    check(pg.evaluate("document.querySelectorAll('.dock .tile').length") == 4, '首页下面还是 4 个按钮')
    check(pg.evaluate("document.querySelectorAll('.stations .stn, .stn').length") in (0, 4, 5), '航线还是 4～5 站')
    print('errors', errs[:5]); print('BAD', bad)
