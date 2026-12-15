# 网页自动走查（Playwright）
import sys
from playwright.sync_api import sync_playwright
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
mock="""window.__store='';window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:()=>{},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};"""
errs=[]
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    for (w,h,n) in [(800,1280,'P'),(390,844,'M'),(1280,800,'L')]:
        pg=b.new_page(viewport={'width':w,'height':h}); pg.on('pageerror',lambda e:errs.append(str(e)))
        pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(400)
        pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
        if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
        pg.evaluate("""()=>{const S=__midi.S();const cs='天地人你我他一二三四五上下口耳目';const lv=[1,2,3,4,5,6,2,3,1,4,5,6,1,2,3,4];
          for(let i=0;i<cs.length;i++){S.cards[cs[i]]={l:lv[i],d:i%4==0?'2020-01-01':'2099-01-01',s:'2026-12-01',r:3,w:0};} S.progress=3;}""")
        pg.click('[data-a=map]'); pg.wait_for_timeout(700); pg.evaluate("scrollTo(0,0)"); pg.wait_for_timeout(200)
        pg.screenshot(path=f'MAP_{n}.png')
    print('errors',errs)
