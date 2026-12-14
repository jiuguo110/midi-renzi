# 网页自动走查（Playwright）：字从图画里变出来
from playwright.sync_api import sync_playwright
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
mock="""window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};"""
errs=[]
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    pg=b.new_page(viewport={'width':800,'height':1280}); pg.on('pageerror',lambda e:errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(400)
    pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
    pg.evaluate("""()=>{const S=__midi.S();const all=document.createElement('x');
      // 把“日”之前的字都标成学过，让新字从“日月山川”这一课开始
      const src=window.__store?JSON.parse(window.__store):null;}""")
    # 直接用 newQueue 前的课：找到包含“日”的课号
    idx=pg.evaluate("""()=>{const S=__midi.S();for(let i=0;i<50;i++){S.progress=i; }return 0}""")
    pg.close()
    pg=b.new_page(viewport={'width':800,'height':1280}); pg.on('pageerror',lambda e:errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(400)
    pg.fill('#w-name','迪迪'); pg.select_option('#w-book','1a')
    v=pg.evaluate("[...document.querySelectorAll('#w-lesson option')].find(o=>o.textContent.includes('日月')).value"); pg.select_option('#w-lesson', value=v)
    pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')   # 不摸底
    pg.evaluate("""()=>{const S=__midi.S();'天地人你我他一二三四五上下口耳目手足站坐'.split('').forEach(c=>{S.cards[c]={l:2,d:'2099-01-01',s:'2026-12-01',r:1,w:0}})}""")
    pg.click('[data-a=start]'); pg.wait_for_timeout(3300)
    print('first learn char', pg.evaluate('__midi.cur().c'))
    for t,n in [(300,'a'),(1500,'b'),(1600,'c')]:
        pg.wait_for_timeout(t); pg.screenshot(path=f'MO_{n}.png', clip={'x':150,'y':80,'width':500,'height':560})
    print('said', pg.evaluate('window.__said.slice(-1)'))
    print('errors',errs)
