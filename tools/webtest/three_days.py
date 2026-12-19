# 网页自动走查（Playwright）
# 模拟：1.4 版玩一天 → 升级到 2.0 → 再连续玩 3 天（每天 4 站 + 开宝箱），检查存档、星星、复习、重启后进度
import json, sys
from playwright.sync_api import sync_playwright
import os, pathlib
HERE=os.path.dirname(os.path.abspath(__file__))
NEW=pathlib.Path(HERE,'..','..','dist','米迪认字.html').resolve().as_uri(); OLD=pathlib.Path(HERE,'old14.html').resolve().as_uri()  # 用 git show main:midi-renzi/dist/米迪认字.html > tools/webtest/old14.html 生成
def mock(store, day):
    return ("window.__store=%s;window.__said=[];" % json.dumps(store)) + """window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};
    (function(){const off=%d*864e5;const D=Date;function FD(...a){return a.length?new D(...a):new D(D.now()+off);}FD.prototype=D.prototype;FD.now=()=>D.now()+off;FD.UTC=D.UTC;FD.parse=D.parse;window.Date=FD;})();""" % day
errs=[]
def page(b, url, store, day):
    pg=b.new_page(viewport={'width':800,'height':1280}); pg.on('pageerror',lambda e:errs.append('day%d %s'%(day,e)))
    pg.on('console',lambda m: errs.append('day%d %s'%(day,m.text)) if m.type=='error' else None)
    pg.add_init_script(mock(store, day)); pg.goto(url); pg.wait_for_timeout(600); return pg
def play_new(pg, day):
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    for i in range(120):
        st=pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c,v:s.v||'',ph:s.phase||''}:null})()")
        if not st: break
        pg.wait_for_timeout(150)
        if st['k']=='learn': pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]',force=True); pg.wait_for_timeout(200)
        elif st['t']=='teach': pg.click('[data-a=tno]',force=True); pg.wait_for_timeout(300); pg.click(f'.tpick[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(2700)
        elif st['t'] in ('listen','pic'): pg.click(f'.opt[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(1900)
        elif st['t']=='read':
            if pg.query_selector('[data-a=help]'): pg.click('[data-a=help]',force=True)
            pg.click('[data-a=rok]',force=True); pg.wait_for_timeout(2200)
        elif st['k']=='dict' and st['t']=='copy':
            pg.evaluate("__midi.run('next()')"); pg.wait_for_timeout(300)
        elif st['k']=='dict':
            pg.evaluate("""__midi.run("(()=>{const st=cur();if(st.t==='pin'){const P=pyParts(st.ans),t=toneIdx(st.ans);document.querySelector('.dpb[data-a=dpi][data-v=\\\"'+P.i+'\\\"]').click();document.querySelector('.dpb[data-a=dpf][data-v=\\\"'+P.f+'\\\"]').click();document.querySelector('.dpb[data-a=dpt][data-v=\\\"'+t+'\\\"]').click();document.querySelector('[data-a=dpok]').click();}else if(st.auto){st.cr.forEach(r=>{r.done=true;r.mist=0});hwCheck();}else{(DW.cells||[]).forEach(c=>c.drawn=true);dictDone();dictOK();}})()")""")
            pg.wait_for_timeout(1700)
        else:   # 其他题型（找一找、组词补字等）直接下一题
            pg.evaluate("__midi.run('next()')"); pg.wait_for_timeout(300)
    pg.wait_for_timeout(800); pg.click('[data-a=chest]',force=True); pg.wait_for_timeout(1000)
    pg.screenshot(path=f'D_day{day}_chest.png')
    pg.click('[data-a=home]',force=True); pg.wait_for_timeout(700); pg.screenshot(path=f'D_day{day}_home.png')
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    # 第 0 天：旧版 1.4
    pg=page(b, OLD, '', 0)
    pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    for i in range(80):
        if pg.query_selector('.done'): break
        if pg.query_selector('[data-a=rok]'):
            if not pg.is_visible('[data-a=rok]') and pg.query_selector('[data-a=help]'): pg.click('[data-a=help]')
            pg.click('[data-a=rok]',force=True); pg.wait_for_timeout(2100); continue
        if pg.query_selector('.btn.go[data-a=next]'): pg.click('.btn.go[data-a=next]',force=True); pg.wait_for_timeout(200); continue
        if pg.query_selector('.opt'):
            c=pg.evaluate("document.querySelector('.say')?document.querySelector('.say').dataset.c:null")
            pg.click('.opt[data-o="%s"]'%c if c else '.opt',force=True); pg.wait_for_timeout(1700); continue
        pg.wait_for_timeout(200)
    old=json.loads(pg.evaluate('window.__store')); store=pg.evaluate('window.__store'); pg.close()
    print('1.4 存档: stars',old['stars'],'cards',len(old['cards']),'lastDone',old['lastDone'])
    # 升级后第 0 天打开：进度应原样保留
    pg=page(b, NEW, store, 0); s=pg.evaluate('__midi.S()')
    print('升级后: stars',s['stars'],'cards',len(s['cards']),'same cards', set(s['cards'])==set(old['cards'])); pg.screenshot(path='D_upgrade_home.png'); store=pg.evaluate('window.__store'); pg.close()
    for day in (1,2,3):
        pg=page(b, NEW, store, day); before=pg.evaluate('__midi.S().stars')
        due=pg.evaluate("(()=>{const S=__midi.S();const t=new Date();return Object.keys(S.cards).length})()")
        play_new(pg, day); s=pg.evaluate('__midi.S()'); store=pg.evaluate('window.__store')
        print('第%d天: stars %d→%d, 学过 %d 字, 宝箱 %s, 帽子 %s, streak %s' % (day, before, s['stars'], len([c for c in s['cards'] if s['cards'][c]['l']>0]), s.get('treasure'), s.get('hat'), s.get('streak')))
        pg.close()
        # 重启（同一天再打开）：首页显示完成
        pg=page(b, NEW, store, day); pg.screenshot(path=f'D_day{day}_reopen.png'); print('   重开首页按钮:', pg.inner_text('.gobtn') if pg.query_selector('.gobtn') else '-'); pg.close()
    print('errors', errs[:6])
