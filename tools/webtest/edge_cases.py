# 边界情况：没有声音、自由练习、返回键、摸底、按钮大小
import sys, json
from playwright.sync_api import sync_playwright
from newsteps import is_new, finish
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
errs=[]; small=set()
AUDIT="""(()=>{const out=[];document.querySelectorAll('.s2main button,.s2foot button,.h2 button,.dock button,.feedw button,.candies button').forEach(b=>{
  if(b.closest('.modal')||b.matches('.pbtn,.spill,.helpb,.link,.storyb,.tbtn,.homeb,.btn.sm,.wcard,.tab'))return;const r=b.getBoundingClientRect();if(r.width&&r.height&&Math.min(r.width,r.height)<88)out.push((b.dataset.a||b.className)+':'+Math.round(r.width)+'x'+Math.round(r.height));});return out})()"""
def go(pg, name):
    for x in pg.evaluate(AUDIT): small.add(name+' '+x)
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    for W,H in [(800,1280),(390,844)]:
        # 1) 完全没有声音（没有 TTS，也没有浏览器朗读）
        pg=b.new_page(viewport={'width':W,'height':H}); pg.on('pageerror',lambda e:errs.append('noaudio '+str(e)))
        pg.add_init_script("window.__store='';window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};try{delete window.speechSynthesis;Object.defineProperty(window,'speechSynthesis',{value:undefined})}catch(e){};window.SpeechSynthesisUtterance=undefined;")
        pg.goto(path); pg.wait_for_timeout(500)
        pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
        if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
        go(pg,'home'); pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
        kinds=set()
        for i in range(80):
            st=pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c,v:s.v||''}:null})()")
            if not st: break
            kinds.add(st['k']+':'+st['t']); go(pg, st['k']+':'+st['t'])
            if is_new(st): finish(pg)
            elif st['k']=='learn': pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]',force=True); pg.wait_for_timeout(250)
            elif st['t'] in ('pic','listen','py'): pg.click(f'.opt[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(1900)
            elif st['t']=='read':
                if pg.query_selector('[data-a=help]'): pg.click('[data-a=help]',force=True)
                pg.click('[data-a=rok]',force=True); pg.wait_for_timeout(2200)
            elif st['t']=='teach': pg.click('[data-a=tno]',force=True); pg.wait_for_timeout(300); pg.click(f'.tpick[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(2700)
        print(W,'no-audio kinds', sorted(kinds), 'finished', bool(pg.query_selector('.fin')))
        go(pg,'finish')
        # 2) 返回键
        print('  back on finish ->', pg.evaluate('appBack()'), 'screen home?', bool(pg.query_selector('.h2')))
        # 3) 自由练习（再玩一会）+ 中途返回键
        pg.click('[data-a=free]'); pg.wait_for_timeout(900); go(pg,'free')
        r=pg.evaluate('appBack()'); print('  back in free ->', r, 'confirm modal', bool(pg.query_selector('.modal')))
        pg.click('[data-a=mok]'); pg.wait_for_timeout(500); print('  quit -> home', bool(pg.query_selector('.h2')))
        # 4) 星空、外星朋友、奖章、家长区的返回键
        for a in ['map','badges']:
            pg.click(f'[data-a={a}]'); pg.wait_for_timeout(500); r=pg.evaluate('appBack()'); pg.wait_for_timeout(300)
            print('  back from',a,'->',r, bool(pg.query_selector('.h2')))
        pg.click('[data-a=friends]'); pg.wait_for_timeout(300); print('  back closes modal ->', pg.evaluate('appBack()'), not pg.is_visible('.modal') if pg.query_selector('.modal') else True)
        pg.close()
    # 5) 摸底（选第 4 课）
    pg=b.new_page(viewport={'width':800,'height':1280}); pg.on('pageerror',lambda e:errs.append('place '+str(e)))
    pg.add_init_script("window.__store='';window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:()=>{},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};")
    pg.goto(path); pg.wait_for_timeout(400); pg.fill('#w-name','迪迪'); pg.select_option('#w-book','1a')
    v=pg.evaluate("[...document.querySelectorAll('#w-lesson option')].find(o=>o.textContent.includes('日月')).value"); pg.select_option('#w-lesson', value=v)
    pg.click('[data-a=wgo]'); pg.wait_for_timeout(400); pg.click('[data-a=mok]'); pg.wait_for_timeout(400); pg.screenshot(path='E_judge.png')
    n=0
    while pg.query_selector('[data-a=jok]') and n<30: pg.click('[data-a=jok]' if n%2 else '[data-a=jno]',force=True); pg.wait_for_timeout(700); n+=1
    pg.wait_for_timeout(600); pg.screenshot(path='E_placefin.png'); print('place judged',n,'fin',bool(pg.query_selector('.fin')))
    print('small buttons', sorted(small)[:20]); print('errors', errs[:6])
