# 网页自动走查（Playwright）
import sys
from playwright.sync_api import sync_playwright
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
W,H,N=int(sys.argv[1]),int(sys.argv[2]),sys.argv[3]
mock="""window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};"""
errs=[];seen={}
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    pg=b.new_page(viewport={'width':W,'height':H}); pg.on('pageerror',lambda e:errs.append(str(e)))
    pg.on('console',lambda m: errs.append(m.text) if m.type=='error' else None)
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(400)
    pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
    pg.evaluate("""()=>{const S=__midi.S();const cs='天地人你我他';for(const c of cs){S.cards[c]={l:3,d:'2020-01-01',s:'2026-12-01',r:3,w:0};}S.lastDone='2020-01-01';}""")
    pg.click('[data-a=home]') if pg.query_selector('[data-a=home]') else None
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    pg.evaluate("""()=>{let k=0;__midi.session().steps.forEach(s=>{if(s.k==='quiz'&&s.t==='listen'){s.v=(k++%2)?'rock':'feed';}})}""")
    kinds=pg.evaluate("__midi.session().steps.map(s=>s.k+':'+(s.t||'')+':'+(s.v||''))"); print('steps',kinds)
    teachN=0; feedN=0
    for i in range(80):
        st=pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c,v:s.v||''}:null})()")
        if not st: break
        pg.wait_for_timeout(300)
        if st['k']=='learn': pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]',force=True)
        elif st['t']=='teach':
            pg.screenshot(path=f'G_{N}_teach{teachN}.png')
            if teachN%2==0:
                pg.click('[data-a=tno]',force=True); pg.wait_for_timeout(500); pg.screenshot(path=f'G_{N}_teachpick.png')
                pg.click(f'.tpick[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(600); pg.screenshot(path=f'G_{N}_teachwin.png'); pg.wait_for_timeout(2300)
            else:
                pg.click('[data-a=tyes]',force=True); pg.wait_for_timeout(600); pg.screenshot(path=f'G_{N}_teachyes.png'); pg.click('[data-a=next]',force=True)
            teachN+=1
        elif st['v']=='feed' and st['t']=='listen':
            pg.screenshot(path=f'G_{N}_feed{feedN}.png')
            if feedN==0:
                w=pg.query_selector(f'.candy:not([data-o="{st["c"]}"])'); w.click(force=True); pg.wait_for_timeout(600); pg.screenshot(path=f'G_{N}_feedwrong.png')
            cb=pg.query_selector(f'.candy[data-o="{st["c"]}"]').bounding_box(); mb=pg.query_selector('#mouth').bounding_box()
            pg.mouse.move(cb['x']+cb['width']/2,cb['y']+cb['height']/2); pg.mouse.down()
            for k in range(1,11): pg.mouse.move(cb['x']+cb['width']/2+(mb['x']+mb['width']/2-cb['x']-cb['width']/2)*k/10, cb['y']+cb['height']/2+(mb['y']+mb['height']*.6-cb['y']-cb['height']/2)*k/10); pg.wait_for_timeout(20)
            pg.mouse.up(); pg.wait_for_timeout(500)
            if feedN==0: pg.screenshot(path=f'G_{N}_feedeat.png')
            pg.wait_for_timeout(1500); feedN+=1
        elif st['t'] in ('listen','pic'):
            pg.click(f'.opt[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(1700)
        elif st['k']=='dict':
            pg.evaluate("__midi.run('next()')"); pg.wait_for_timeout(300)
        elif st['t']=='read':
            if pg.query_selector('[data-a=help]'): pg.click('[data-a=help]')
            pg.click('[data-a=rok]',force=True); pg.wait_for_timeout(2200)
    print('teach',teachN,'feed',feedN,'loops',i, 'fin', bool(pg.query_selector('.fin')))
    print('said', [x for x in pg.evaluate('window.__said') if '老师' in x or '好吃' in x or '想吃' in x][:6])
    print('errors',errs[:5])
