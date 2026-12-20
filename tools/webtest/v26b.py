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
    # 刚装好那天正好是复习日：没有可复习的字，照常学新字，首页有“出发”
    ev("S.settings.reviewDay=new Date().getDay();save();showHome()"); pg.wait_for_timeout(300)
    check(not ev("isReviewDay()") and ev("plan().nw.length") > 0 and bool(pg.query_selector('[data-a=start]')), '第一天赶上复习日：照常学新字，有“出发”')
    ev("S.settings.reviewDay=-1;save()")   # 不管今天星期几：复习日不学新字、不出新玩法，走查时关掉
    print('1) 每课短句（读一读）')
    # 有合适的句子才让出 2 道复习题的位置
    check(ev("plan().xtra === (sentFor(plan().nw) ? 2 : 0)"), '有合适的句子才占复习题的位置')
    check(ev("(()=>{const o=lv;lv=c=>0;const r=sentFor(['天']);lv=o;return !r})()"), '一课的字大多没学（满句拼音）就不出')
    ev("'人你我他'.split('').forEach(c=>{const k=cardOf(c);k.l=1;k.d=addDays(today(),1);k.s=addDays(today(),-1)});save()")
    check(ev("!sentFor(['力','尖'])"), '句子里一个今天的新字都没有就不出')
    ev("startDaily()"); pg.wait_for_timeout(3800)
    check(jump("s.k==='sent'"), '一课的字学了一半以上：航线里有一句话')
    check(ev("cur().nw.some(c=>cur().line.indexOf(c)>=0)"), '句子里有今天的新字：%s / %s' % (ev('cur().line'), ''.join(ev('cur().nw'))))
    check(ev("Array.from(cur().line).filter(isHan).filter(c=>!(lv(c)>0)&&cur().nw.indexOf(c)<0).length*2 <= Array.from(cur().line).filter(isHan).length"), '没学过的字不超过一半')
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
        if kind == 'abb':
            need = ev("cur().w.items.some(x=>Array.from(x[0]+x[1]).some(c=>!(lv(c)>0)))")
            check(not need or bool(pg.query_selector('.wg-abb .wg-t small')), '连一连：没学过的字标拼音')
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
    ev("quitSession()"); pg.wait_for_timeout(300)
    # 复习字一个都拼不了：从学过的能拼的字里另挑 1～2 道，题量不变
    r = ev("(()=>{const o=dueList;dueList=()=>o().filter(c=>!pzOK(c));const p=plan();startDaily();dueList=o;return [p.pzx.length,p.pzx.every(pzOK),session.steps.filter(s=>s.k==='quiz'&&s.t==='pz').length]})()"); pg.wait_for_timeout(3800)
    check(r[0] >= 1 and r[1] and r[2] == r[0], '复习字都拼不了时另挑能拼的字：%s' % r)
    ev("quitSession()"); pg.wait_for_timeout(300)
    for t in range(6):
        ev("startDaily()"); pg.wait_for_timeout(3800)
        if ev("session.steps.some(s=>s.k==='quiz'&&s.t==='pz')"): break
        ev("quitSession()"); pg.wait_for_timeout(300)
    check(jump("s.k==='quiz'&&s.t==='pz'"), '跳到拼字题')
    pg.screenshot(path=f'B_{N}_pin.png'); check(scroll() <= 2, '拼字页不用上下拖')
    sm = small(); check(not sm, '拼字页按钮都够大%s' % (sm or ''))
    c, sem, ph = ev('cur().c'), ev('cur().pz.sem'), ev('cur().pz.ph')
    w0 = ev("S.cards['%s'].w" % c)
    so = ev('cur().pz.so'); wrong = [v for v in so if v != sem][0]
    pg.click('[data-a=pza][data-v="%s"]' % wrong); pg.wait_for_timeout(300)
    check(ev("S.cards['%s'].w" % c) == w0 + 1, '第一次拼错算一次答错（复习会早点再来）')
    check('想一想' in pg.inner_text('#bbub'), '拼错了话框里也有提示（关了读音也看得到）')
    pg.click('[data-a=pza][data-v="%s"]' % sem); pg.click('[data-a=pzb][data-v="%s"]' % ph); pg.wait_for_timeout(500)
    check(bool(pg.query_selector('.pz-ans.on')), '拼对了显示“%s”' % c); pg.screenshot(path=f'B_{N}_pin_done.png')
    i0 = ev('session.i'); pg.wait_for_timeout(2800); check(ev('session.i') == i0 + 1, '拼完进下一题')
    ev("quitSession()")
    # 听写点“擦掉重写”：已经写对的那一格还显示着，只擦没写完的
    ev("quitSession()"); pg.wait_for_timeout(200)
    pg.evaluate("()=>new Promise(r=>__midi.run('loadStrokes')(r))")
    ev("(()=>{session=newSession('dict',[{k:'dict',t:'wd',c:'西',word:'东西',auto:true}]);session.dscope='all';session.dres={};session.dpeek=0;screen='session';showStep()})()")
    pg.wait_for_timeout(900)
    ev("(()=>{const st=cur();st.cr[0].done=true;dictRedo()})()"); pg.wait_for_timeout(900)
    from PIL import Image; import io
    def ink(sel):   # 格子里深色笔画的像素数
        im = Image.open(io.BytesIO(pg.query_selector(sel).screenshot())).convert('L')
        return sum(1 for v in im.getdata() if v < 90)
    i0, i1 = ink('#dhw0'), ink('#dhw1')
    check(ev("cur().cr[0].done") and i0 > 2000 and i1 < 300, '擦掉重写：写对的那一格还在，没写的那格是空的（%d/%d）' % (i0, i1))
    ev("quitSession()"); pg.wait_for_timeout(300)
    print('5) 累了就停')
    ev("S.settings.pin=true;S.settings.wgame=true;save()")
    ev("startDaily()"); pg.wait_for_timeout(3800)
    jump("s.k==='quiz'&&s.g")
    for k in range(3):
        ev("(()=>{const st=cur();session.shownAt=Date.now();result(st,false);next()})()"); pg.wait_for_timeout(200)
    pg.wait_for_timeout(500); pg.screenshot(path=f'B_{N}_tired.png')
    check('休息一下' in pg.inner_text('#bbub'), '连错 3 题，米迪在这一题的画面上说休息一下（不加新画面）')
    pg.wait_for_timeout(4800)
    check(ev('screen') == 'home' and '累了' in pg.inner_text('.h2bub') and '休息' in pg.inner_text('.h2bub'), '过几秒回到首页，米迪请孩子先休息一下')
    # 航线已经做完、在“再玩一会”里累了：回首页不再摆着大大的“再玩一会”
    ev("(()=>{S.lastDone=today();save();startFree();session.tired=true;next()})()"); pg.wait_for_timeout(5200)
    check(ev('screen') == 'home' and '休息' in pg.inner_text('.h2bub') and pg.query_selector('.h2go .gobtn') is None and pg.query_selector('.h2more') is None, '做完航线后累了：首页请孩子休息，不催“再玩一会”，也不摆“还想学”')
    ev('showHome()'); pg.wait_for_timeout(300)
    check(pg.query_selector('.h2go .gobtn') is not None, '再回首页时一切照常')
    ev("S.lastDone='';save()")
    check(ev("(S.log[today()]||{}).tr") >= 1, '记下这天累了（周报里会提）')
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
        # 在格子里画出来：写偏了有虚线框“应该在这里”、橙色框和箭头
        for t in range(8):
            ev("startDaily()"); pg.wait_for_timeout(3800)
            if jump("s.k==='dict'&&s.t!=='copy'"): break
            ev("quitSession()"); pg.wait_for_timeout(300)
        if ev("!!cur()&&cur().k==='dict'"):
            pg.wait_for_timeout(800)
            ev("(()=>{const st=cur(),w=st.t==='wd'?Array.from(st.word):[st.c],m=c=>[].concat.apply([],MIDI_STROKES[c].medians).map(p=>({x:p[0]+230,y:p[1]}));st.cr.forEach((r,i)=>{r.done=true;r.mist=0;r.pts=m(w[i])});hwCheck()})()")
            pg.wait_for_timeout(600); pg.screenshot(path=f'B_{N}_posmark.png')
            check(bool(pg.query_selector('.posmk .pmref')) and bool(pg.query_selector('.posmk .pmme')) and bool(pg.query_selector('.posmk .pmarr')), '写偏了：格子里画出“应该在这里”、写的范围和箭头')
            check('应该在这里' in pg.evaluate("document.querySelector('.posmk').textContent"), '虚线框上写着“应该在这里”')
            ev("quitSession()"); pg.wait_for_timeout(300)
        else: print('  （航线里没有听写，跳过画框检查）')
    else: print('  （没有笔画数据，跳过）')
    print('7) 家长区：新玩法都能关')
    ev("showParent('set')"); pg.wait_for_timeout(300)
    tg = pg.evaluate("()=>[...document.querySelectorAll('.setrow.tg')].map(e=>{const s=e.querySelector('.seg').getBoundingClientRect(),l=e.querySelector('label').getBoundingClientRect();return [Math.round(s.right),s.top<l.bottom]})")
    check(len(tg) >= 6 and len(set(x[0] for x in tg)) == 1 and all(x[1] for x in tg), '设置里的开/关都靠右对齐，不掉到下一行')
    ks = pg.evaluate("[...new Set([...document.querySelectorAll('[data-a=onoff]')].map(b=>b.dataset.k))]")
    check(set(ks) >= {'wgame', 'pin', 'sent', 'poems', 'pos', 'tired'}, '开关齐全：%s' % ks)
    el = pg.query_selector('text=2.6 新玩法'); el.scroll_into_view_if_needed() if el else None; pg.wait_for_timeout(200)
    pg.screenshot(path=f'B_{N}_settings.png')
    print('8) 首页没有加新按钮、航线还是原来的站')
    ev('showHome()'); pg.wait_for_timeout(400)
    check(pg.evaluate("document.querySelectorAll('.dock .tile').length") == 4, '首页下面还是 4 个按钮')
    check(pg.evaluate("document.querySelectorAll('.stations .stn, .stn').length") in (0, 4, 5), '航线还是 4～5 站')
    print('errors', errs[:5]); print('BAD', bad)
