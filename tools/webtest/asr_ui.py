# 网页自动走查（Playwright）
import re
from playwright.sync_api import sync_playwright
from newsteps import is_new, finish
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
mock="""window.__store='';window.__next=['天'];window.__mode='result';
window.AndroidTTS={status:()=>'ok',engine:()=>'华为语音',speak:()=>{},stop:()=>{}};
window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};
window.AndroidASR={available:()=>true,kind:()=>'offline',stop:()=>{},start:()=>{setTimeout(()=>asrState('loading'),20);setTimeout(()=>asrState('listening'),80);setTimeout(()=>{ if(window.__mode==='result') asrResult(JSON.stringify(window.__next)); else asrError(window.__mode); },200);}};"""
errs=[]
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    pg=b.new_page(viewport={'width':800,'height':1280})
    pg.on('pageerror',lambda e:errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name','小宝'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(300)
    # 直接测试匹配函数
    # 进入摸底不可用（第一课），改成直接构造读字题：开始每日任务并跳到读字题
    pg.click('[data-a=start]'); pg.wait_for_timeout(3300)
    pg.screenshot(path='A_learn_py.png')
    # 跳过前面步骤，直到读字题
    for i in range(30):
        if pg.query_selector('#mic'): break
        if is_new(pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||''}:null})()")): finish(pg); continue
        if pg.query_selector('.nextb[data-a=lnext]'): pg.click('.nextb[data-a=lnext]', force=True); pg.wait_for_timeout(150); continue
        if pg.query_selector('.nextb[data-a=next]'): pg.click('.nextb[data-a=next]', force=True); pg.wait_for_timeout(150); continue
        if pg.query_selector('.opt'):
            c=pg.evaluate("document.querySelector('.earb')?document.querySelector('.earb').dataset.c:null")
            pg.click('.opt[data-o="%s"]'%c if c else '.opt', force=True); pg.wait_for_timeout(1700); continue
        pg.wait_for_timeout(200)
    target=pg.evaluate('__midi.readWord(__midi.cur().c)||__midi.cur().c'); print('read target', target)
    pg.screenshot(path='A_read_mic.png')
    def tap(mode, nxt):
        pg.evaluate("([m,n])=>{window.__mode=m;window.__next=n}", [mode,nxt]); pg.click('#mic'); pg.wait_for_timeout(500)
        return (pg.inner_text('#bbub')+' / '+(pg.inner_text('#asrmsg') if pg.query_selector('#asrmsg') else ''))[:120].replace('\n',' ')
    print('wrong   ->', tap('result', ['苹果']))
    pg.screenshot(path='A_wrong.png')
    print('perm    ->', tap('perm', []))
    print('nomatch ->', tap('7', []))
    py=pg.evaluate("info(document.querySelector('.rcard').textContent.trim()).py") if False else None
    homo = pg.evaluate("""(t)=>{const want=readingsOf(t); const c=Object.keys(CH).find(x=>x!==t && readingsOf(x).some(r=>want.indexOf(r)>=0)); return c||t;}""", target) if False else None
    print('right   ->', tap('result', ['。'+target+'。']))
    pg.wait_for_timeout(300); pg.screenshot(path='A_right.png')
    b.close()
print(errs or 'no errors')
