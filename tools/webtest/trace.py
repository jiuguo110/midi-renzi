# 网页自动走查（Playwright）
import sys
from playwright.sync_api import sync_playwright
import os, pathlib
path=pathlib.Path(os.path.dirname(os.path.abspath(__file__)),'..','..','dist','米迪认字.html').resolve().as_uri()
W,H,N=int(sys.argv[1]),int(sys.argv[2]),sys.argv[3]
mock="""window.__store='';window.__said=[];window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:(t)=>{window.__said.push(t)},stop:()=>{}};window.AndroidStore={get:()=>window.__store,set:j=>{window.__store=j}};"""
errs=[]
def trace_char(pg, scribble=False):
    box=pg.query_selector('#tink').bounding_box()
    if scribble:
        for k in range(0,int(box['height']),12):
            pg.mouse.move(box['x']+4,box['y']+k+4); pg.mouse.down(); pg.mouse.move(box['x']+box['width']-4,box['y']+k+4,steps=6); pg.mouse.up()
        return
    pts=pg.evaluate("(()=>{const t=__midi.tr;const o=[];for(let i=0;i<t.pts.length;i+=2)o.push([t.pts[i]/t.dpr,t.pts[i+1]/t.dpr]);return o})()")
    rows={}
    for x,y in pts: rows.setdefault(round(y/10),[]).append(x)
    for r,xs in sorted(rows.items()):
        xs.sort(); seg=[xs[0],xs[0]]
        segs=[]
        for x in xs[1:]:
            if x-seg[1]>8: segs.append(seg); seg=[x,x]
            else: seg[1]=x
        segs.append(seg)
        for a,b2 in segs:
            pg.mouse.move(box['x']+a,box['y']+r*10); pg.mouse.down(); pg.mouse.move(box['x']+b2+1,box['y']+r*10,steps=3); pg.mouse.up()
with sync_playwright() as p:
    b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader'])
    pg=b.new_page(viewport={'width':W,'height':H}); pg.on('pageerror',lambda e:errs.append(str(e)))
    # 2.4 起要会写的字用笔顺描红；这里挡掉笔画数据，测没有笔画数据时退回的手指描红
    pg.route('**/strokes.js', lambda r: r.abort())
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(400)
    pg.fill('#w-name','迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=mclose]'): pg.click('[data-a=mclose]')
    # 第一课的字只要求认（找一找），换到有写字表的课（日月水火）
    pg.evaluate("__midi.run(\"S.progress=LESSONS.findIndex(L=>L.chars.indexOf('日')>=0);save();showHome()\")")
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    pg.click('[data-a=lnext]',force=True); pg.wait_for_timeout(600); pg.screenshot(path=f'T_{N}_0.png')
    trace_char(pg,True); pg.wait_for_timeout(300); pg.screenshot(path=f'T_{N}_messy.png')
    print('messy rejected:', not pg.evaluate('__midi.tr.done'), 'messy flag', pg.evaluate('__midi.tr.messy'))
    pg.click('[data-a=tclear]',force=True)
    trace_char(pg); pg.wait_for_timeout(400); pg.screenshot(path=f'T_{N}_done.png')
    print('traced ok:', pg.evaluate('__midi.tr.done'))
    pg.wait_for_timeout(2400); print('moved on:', pg.evaluate('__midi.cur().k'), pg.evaluate("__midi.cur().phase||''"))
    print('errors',errs)
