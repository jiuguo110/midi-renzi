# 网页自动走查（Playwright）：一天的完整航线
import sys
from playwright.sync_api import sync_playwright
from newsteps import is_new, finish
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
W,H,N=int(sys.argv[1]),int(sys.argv[2]),sys.argv[3]
mock="""window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};
window.__asr='ok';window.AndroidASR={available:()=>true,kind:()=>'offline',stop:()=>{},start:()=>{setTimeout(()=>asrState('listening'),30);setTimeout(()=>{const w=(()=>{const s=__midi.cur();return s.k==='sent'?s.line:(__midi.readWord(s.c)||s.c)})();asrResult(JSON.stringify(window.__asr==='ok'?[w]:['苹果']))},300)}};"""
errs=[];shots={}
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    pg=b.new_page(viewport={'width':W,'height':H})
    pg.on('pageerror',lambda e:errs.append(str(e)))
    pg.on('console',lambda m: errs.append(m.text) if m.type=='error' else None)
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(600)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    wrongDone=False; readFail=False
    for i in range(60):
        st=pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c}:null})()")
        if not st: break
        key=st['k']+'-'+st['t']
        if key not in shots: pg.wait_for_timeout(500); pg.screenshot(path=f'S_{N}_{key}.png'); shots[key]=1
        if is_new(st): finish(pg)
        elif st['k']=='learn':
            pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]',force=True)
        elif st['t'] in ('listen','pic'):
            if not wrongDone:
                o=pg.query_selector(f'.opt:not([data-o="{st["c"]}"])'); o.click(force=True); pg.wait_for_timeout(700)
                pg.screenshot(path=f'S_{N}_wrong.png'); wrongDone=True
            pg.click(f'.opt[data-o="{st["c"]}"]',force=True); pg.wait_for_timeout(1700)
        elif st['t']=='read':
            if not readFail:
                pg.evaluate("window.__asr='bad'")
                for k in range(3):
                    pg.click('#mic',force=True); pg.wait_for_timeout(700)
                    if k==0: pg.screenshot(path=f'S_{N}_readmiss.png')
                pg.screenshot(path=f'S_{N}_readfail.png'); readFail=True
                pg.click('[data-a=next]',force=True); pg.wait_for_timeout(400)
                pg.evaluate("window.__asr='ok'")
            else:
                pg.click('#mic',force=True); pg.wait_for_timeout(2300)
        elif st['k']=='dict':
            pg.evaluate("""__midi.run("(()=>{const st=cur();if(st.t==='pin'){const P=pyParts(st.ans),t=toneIdx(st.ans);document.querySelector('.dpb[data-a=dpi][data-v=\\\"'+P.i+'\\\"]').click();document.querySelector('.dpb[data-a=dpf][data-v=\\\"'+P.f+'\\\"]').click();document.querySelector('.dpb[data-a=dpt][data-v=\\\"'+t+'\\\"]').click();document.querySelector('[data-a=dpok]').click();}else if(st.auto){st.cr.forEach(r=>{r.done=true;r.mist=0});hwCheck();}else{(DW.cells||[]).forEach(c=>c.drawn=true);dictDone();dictOK();}})()")""")
            pg.wait_for_timeout(1700)
        pg.wait_for_timeout(150)
    pg.wait_for_timeout(1500); pg.screenshot(path=f'S_{N}_finish.png'); pg.click('[data-a=chest]',force=True); pg.wait_for_timeout(1200); pg.click('[data-a=qreveal]',force=True) if pg.query_selector('[data-a=qreveal]') else None; pg.wait_for_timeout(300); pg.screenshot(path=f'S_{N}_chest.png'); pg.click('[data-a=home]',force=True); pg.wait_for_timeout(800); pg.screenshot(path=f'S_{N}_home2.png')
    said=pg.evaluate("window.__said.slice(0,12)")
    print('steps done',i,'shots',list(shots)); print('said',said[:8]); print('errors',errs[:5])
