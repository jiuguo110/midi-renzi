# 网页自动走查（Playwright）
import sys, re
from playwright.sync_api import sync_playwright
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
W,H,tag=int(sys.argv[1]),int(sys.argv[2]),sys.argv[3]
mock="""window.__spoken=[];window.__store='';window.AndroidTTS={status:()=>'ok',engine:()=>'华为语音',speak:(t,r)=>window.__spoken.push(t),stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};"""
errs=[]
def shot(pg,n): pg.screenshot(path=f'{tag}_{n}.png')
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist'])
    pg=b.new_page(viewport={'width':W,'height':H})
    pg.on('pageerror',lambda e:errs.append('PAGEERR '+str(e)))
    pg.on('console',lambda m:errs.append('CONSOLE '+m.text) if m.type=='error' else None)
    pg.add_init_script(mock)
    pg.goto(path); pg.wait_for_timeout(800)
    print('webgl/fx ok:', pg.evaluate("!!document.getElementById('world')"))
    shot(pg,'01_welcome')
    pg.fill('#w-name','小宝'); pg.select_option('#w-book','1a')
    pg.select_option('#w-lesson', value=pg.evaluate("[...document.querySelectorAll('#w-lesson option')].find(o=>o.textContent.includes('阅读4')).value"))
    pg.click('[data-a=wgo]'); pg.wait_for_timeout(400); shot(pg,'02_placeq')
    pg.click('[data-a=mok]'); pg.wait_for_timeout(300); shot(pg,'03_judge')
    for i in range(20):
        if not pg.query_selector('[data-a=jok]'): break
        pg.click('[data-a=jok]' if i%3 else '[data-a=jno]'); pg.wait_for_timeout(650)
    pg.wait_for_timeout(500); shot(pg,'04_placedone')
    pg.click('[data-a=home]'); pg.wait_for_timeout(500); shot(pg,'05_home')
    pg.click('[data-a=start]'); pg.wait_for_timeout(3300); shot(pg,'06_learn')
    n=0; seen=set()
    while n<80:
        n+=1; pg.wait_for_timeout(120)
        if pg.query_selector('.fin'): break
        if pg.query_selector('[data-a=rok]'):
            if 'read' not in seen: shot(pg,'08_read'); seen.add('read')
            if pg.query_selector('[data-a=help]') and not pg.is_visible('[data-a=rok]'): pg.click('[data-a=help]')
            if n%5==0:
                pg.click('[data-a=rno]'); pg.wait_for_timeout(300); shot(pg,'09_readno'); pg.click('[data-a=next]')
            else: pg.click('[data-a=rok]'); pg.wait_for_timeout(2100)
            continue
        if pg.query_selector('.nextb[data-a=lnext]'): pg.click('.nextb[data-a=lnext]', force=True); pg.wait_for_timeout(200); continue
        if pg.query_selector('.nextb[data-a=next]'): pg.click('.nextb[data-a=next]', force=True); pg.wait_for_timeout(200); continue
        if pg.query_selector('.opt'):
            kind = 'ufo' if pg.query_selector('.ufo') else 'rock'
            sp = pg.evaluate("document.querySelector('.earb')?document.querySelector('.earb').dataset.c:null")
            if kind not in seen: shot(pg,'07_'+kind); seen.add(kind)
            if sp and n%4!=0:
                pg.click('.opt[data-o="%s"]'%sp, force=True); pg.wait_for_timeout(250)
                if 'hit' not in seen: shot(pg,'10_hit'); seen.add('hit')
                pg.wait_for_timeout(1400)
            else:
                pg.click('.opt', force=True); pg.wait_for_timeout(300)
                if pg.query_selector('.opt.glow'):
                    if 'wrong' not in seen: shot(pg,'11_wrong'); seen.add('wrong')
                    pg.click('.opt.glow', force=True); pg.wait_for_timeout(900)
                else: pg.wait_for_timeout(1400)
            continue
    pg.wait_for_timeout(700); shot(pg,'12_done')
    print('done screen:', bool(pg.query_selector('.fin')), 'steps', n)
    print(pg.inner_text('.fin')[:300].replace('\n',' | '))
    pg.click('[data-a=home]'); pg.wait_for_timeout(500); shot(pg,'13_home2')
    pg.click('[data-a=map]'); pg.wait_for_timeout(300); shot(pg,'14_map')
    pg.click('[data-a=home]'); pg.click('[data-a=badges]'); pg.wait_for_timeout(300); shot(pg,'15_badges')
    pg.click('[data-a=home]'); pg.click('[data-a=free]'); pg.wait_for_timeout(500); shot(pg,'16_free')
    pg.click('[data-a=quit]'); pg.click('[data-a=mok]'); pg.wait_for_timeout(300)
    pg.click('[data-a=parent]')
    a,bb=map(int,re.findall(r'(\d+) × (\d+)',pg.inner_text('.modal p'))[0]); pg.fill('#gate',str(a*bb)); pg.keyboard.press('Enter'); pg.wait_for_timeout(300)
    pg.click('.cl[data-i="13"]'); shot(pg,'17_stats')
    for t in ['progress','chars','set','help']:
        pg.click(f'[data-a=ptab][data-t={t}]'); pg.wait_for_timeout(200); shot(pg,'18_'+t)
    pg.click('[data-a=ptab][data-t=progress]'); pg.fill('#c-name','三年级测试'); pg.fill('#c-chars','秋季燕龟鑫'); pg.click('[data-a=cadd]')
    pg.click('[data-a=ptab][data-t=chars]'); pg.fill('#q-search','鑫'); pg.wait_for_timeout(100)
    pg.click('[data-a=edit]'); pg.fill('#ed-py','xīn'); pg.fill('#ed-w','鑫鑫'); pg.click('[data-a=edsave]')
    print('back test:', pg.evaluate('window.appBack()'), pg.evaluate('window.appBack()'))
    st=pg.evaluate('JSON.parse(window.__store)')
    print('stars',st['stars'],'streak',st['streak'],'known',sum(1 for k in st['cards'].values() if k['l']>0),'badges',list(st['badges']),'log',st['log'],'custom',st['custom'],'edits',st['edits'])
    print('spoken sample', pg.evaluate('window.__spoken.slice(0,6)'))
    b.close()
print('\n'.join(errs) or 'no errors')
