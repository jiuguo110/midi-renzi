# 救星星真的能把“快熄灭”的数字降下来；复习积压时新字不再只有 2 个
# 用法：python3 rescue.py 800 1280 P
import sys, os, pathlib
from playwright.sync_api import sync_playwright
here = os.path.dirname(os.path.abspath(__file__))
path = pathlib.Path(here, '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
W, H, N = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3]
mock = open(os.path.join(here, 'v26b.py'), encoding='utf-8').read().split('mock = """')[1].split('"""')[0]
errs, bad = [], []
def check(ok, name):
    print(('  ok  ' if ok else '  BAD ') + name)
    if not ok: bad.append(name)
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': W, 'height': H}); pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.add_init_script(mock); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name', '迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    if pg.query_selector('.modal [data-a=mclose]'): pg.click('.modal [data-a=mclose]')
    ev = lambda c: pg.evaluate('c=>__midi.run(c)', c)
    # 像平板上的孩子：学过 119 个字，48 个到了复习日子，今天的航线已经做完
    ev("""(()=>{S.settings.reviewDay=-1;S.settings.tired=false;S.progress=25;S.settings.useMax=0;
      Object.keys(CH).slice(0,119).forEach((c,i)=>{const k=cardOf(c);k.l=3;k.s=addDays(today(),-9);k.d=addDays(today(),i<48?-(i%3):3)});
      S.lastDone=today();save();showMap()})()""")
    pg.wait_for_timeout(500)
    def play(wrong=0):
        for i in range(60):
            if ev("screen") != 'session': break
            ev("(()=>{const s=cur();if(s&&!s.done)result(s,%s);clearTimers();next()})()" % ('false' if i < wrong else 'true')); pg.wait_for_timeout(60)
        pg.wait_for_timeout(500)
    print('1) 救星星')
    check('48 颗星星快熄灭' in pg.inner_text('.rescue') and '先救 15 颗' in pg.inner_text('.rescue'), '星空：48 颗快熄灭，按钮写“先救 15 颗”')
    bb = pg.query_selector('.rescue .btn').bounding_box(); check(bb['height'] >= 88, '救星星按钮不小于 88px：%d' % bb['height'])
    pg.screenshot(path='RS_%s_map.png' % N)
    s0 = ev('S.stars')
    pg.click('.rescue .btn'); pg.wait_for_timeout(900)
    check(ev("session.mode==='rescue'&&session.steps.length===15&&session.steps.every(s=>s.g&&S.cards[s.c].d<=today())"), '抽的 15 个都是快熄灭的字，做了算复习')
    play(2)
    check(ev('dueList().length') == 33, '救完 15 颗，还剩 33 颗（答错的明天再来）：%s' % ev('dueList().length'))
    t = pg.inner_text('.fin'); check('救回 13 颗' in t and '还有 33 颗' in t and '再救 15 颗' in t, '完成页写救回几颗、还剩几颗，可以接着救')
    bb = pg.query_selector('.fin [data-a=rescue]').bounding_box(); check(bb['height'] >= 88, '“再救”按钮不小于 88px：%d' % bb['height'])
    check(ev('S.stars') > s0, '救星星有星星拿')
    pg.screenshot(path='RS_%s_fin.png' % N)
    pg.click('.fin [data-a=home]'); pg.wait_for_timeout(400); ev('showMap()'); pg.wait_for_timeout(300)
    check('33 颗星星快熄灭' in pg.inner_text('.rescue'), '回到星空，数字真的变少了')
    for k in range(3): ev('startRescue()'); pg.wait_for_timeout(300); play()
    check('星空全都亮起来啦' in pg.inner_text('.fin') and not pg.query_selector('.fin [data-a=rescue]'), '全救完：星空全都亮起来')
    ev('showMap()'); pg.wait_for_timeout(300); check(not pg.query_selector('.rescue'), '全救完，星空不再提示')
    print('2) 再玩一会：快熄灭的先来，也算复习')
    ev("(()=>{learnedList().slice(0,6).forEach(c=>{S.cards[c].d=today()});save();startFree()})()"); pg.wait_for_timeout(400)
    check(ev("session.steps.length===10&&session.steps.filter(s=>s.g).length===6"), '10 题里 6 个快熄灭的算复习，其他只是练习')
    play(); check(ev('dueList().length') == 0, '练完不再提示')
    print('3) 复习积压时的新字')
    def nw(npd, due, dd, cap=0):
        return ev("""(()=>{S.settings.newPerDay=%d;S.settings.dailyDict=%d;S.settings.maxReview=30;%s;learnedList().forEach((c,i)=>{S.cards[c].d=addDays(today(),i<%d?0:5)});S.lastDone='';
          const p=plan();return [p.nw.length,p.due.length,p.nw.length*4+p.due.length+p.slip.length+p.xtra+dailyDictWant()*2]})()""" % (npd, dd, 'S.settings.dailyCap=%d' % cap if cap else 'delete S.settings.dailyCap', due))
    avail = ev('newQueue().length'); 
    if avail < 10: ev("S.progress=40"); avail = ev('newQueue().length')
    if avail < 10: ev("(()=>{for(let i=S.progress;i<LESSONS.length&&LESSONS[i].chars.length<10;i++)S.progress=i+1})()")
    for a in [(10, 48, 4), (10, 5, 4), (10, 48, 2), (8, 48, 2), (5, 48, 2), (5, 5, 2), (3, 48, 2)]: print('    选 %d 个、积压 %d、听写 %d →' % a, nw(*a))
    for g in ['pin', 'word']:
      ev("todayGame=()=>'%s'" % g); print('   ', g)
      check(nw(10, 48, 4)[0] == 5, '选 10 个、积压 48：今天 5 个新字（以前 2 个）')
      check(nw(10, 48, 4)[2] <= 60 and nw(10, 5, 4)[2] <= 60, '题量最多 60')
      check(nw(5, 48, 2)[0] == 5 and nw(5, 48, 2)[1] >= 20 and nw(10, 48, 2, 40)[0] == 5 and nw(10, 48, 2, 30)[0] == 5, '积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）')
      check(nw(10, 48, 2, 20)[2] <= 22, '家长自己选了每天最多 20 题，仍然照家长的')
    print('errors', errs[:5]); print('BAD', bad)
