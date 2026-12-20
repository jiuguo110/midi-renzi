# 再学几颗 / 提前探险 / 小测验（学过的字、年级的字）/ 家长区测验记录
import os, pathlib, json, sys, re
from playwright.sync_api import sync_playwright
from newsteps import is_new, finish
path = pathlib.Path(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
VW, VH = (int(sys.argv[1]), int(sys.argv[2])) if len(sys.argv) > 2 else (800, 1280)
tag = sys.argv[3] if len(sys.argv) > 3 else 'P'
errs, bad = [], []
def check(ok, what):
    print(('  ok  ' if ok else '  BAD ') + what)
    if not ok: bad.append(what)
INIT = ("window.AndroidStore={get:()=>sessionStorage.getItem('s')||'',set:j=>sessionStorage.setItem('s',j)};"
        "window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:()=>{},stop:()=>{}};"
        "window.__asr='ok';window.AndroidASR={available:()=>true,kind:()=>'offline',stop:()=>{},start:()=>{setTimeout(()=>asrState('listening'),30);setTimeout(()=>{const w=(()=>{const s=__midi.cur();return s.k==='sent'?s.line:(__midi.readWord(s.c)||s.c)})();asrResult(JSON.stringify(window.__asr==='ok'?[w]:['苹果']))},300)}};")
def ev(pg, code): return pg.evaluate('c=>__midi.run(c)', code)
def gate(pg):
    pg.wait_for_selector('#gate'); a, b2 = map(int, re.search(r'(\d+) × (\d+)', pg.inner_text('.modal')).groups()); pg.fill('#gate', str(a * b2)); pg.click('[data-a=gateok]'); pg.wait_for_timeout(400)
def run(pg, wrong_every=0):
    """把当前任务做完。wrong_every=n：每 n 题故意答错一次（先点错的，再点对的）"""
    kinds, q = set(), 0
    for i in range(120):
        s = pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c,done:!!s.done}:null})()")
        if not s: break
        kinds.add(s['k'] + ':' + s['t'])
        if is_new(s): finish(pg); continue
        if s['k'] == 'learn':
            pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]', force=True); pg.wait_for_timeout(250); continue
        q += 1; miss = wrong_every and q % wrong_every == 0
        if s['t'] in ('pic', 'listen', 'py'):
            sel = '.candy' if pg.query_selector('.candy') else '.opt'
            if miss:
                other = pg.evaluate(f"[...document.querySelectorAll('{sel}')].map(b=>b.dataset.o).find(o=>o!=={json.dumps(s['c'])})")
                ev(pg, f"chooseOpt(document.querySelector('{sel}[data-o=\"{other}\"]'))"); pg.wait_for_timeout(500)
            ev(pg, f"chooseOpt(document.querySelector('{sel}[data-o=\"{s['c']}\"]'))"); pg.wait_for_timeout(1900)
        elif s['t'] == 'read':
            pg.evaluate("m=>window.__asr=m", 'bad' if miss else 'ok')
            for t in range(4):
                if not pg.query_selector('#mic'): break
                pg.click('#mic', force=True); pg.wait_for_timeout(700)
                if pg.evaluate("__midi.cur()&&__midi.cur().done") or pg.evaluate("__midi.cur()&&__midi.cur().c")!=s['c']: break
            if pg.query_selector('[data-a=next]') and pg.evaluate("__midi.cur()&&__midi.cur().done"): pg.click('[data-a=next]', force=True)
            pg.wait_for_timeout(2200)
        elif s['t'] == 'teach':
            pg.click('[data-a=tno]', force=True); pg.wait_for_timeout(300); pg.click(f'.tpick[data-o="{s["c"]}"]', force=True); pg.wait_for_timeout(2700)
        elif s['k'] == 'dict':
            ev(pg, "(()=>{const st=cur();if(st.t==='pin'){const P=pyParts(st.ans),t=toneIdx(st.ans);document.querySelector('.dpb[data-a=dpi][data-v=\"'+P.i+'\"]').click();document.querySelector('.dpb[data-a=dpf][data-v=\"'+P.f+'\"]').click();document.querySelector('.dpb[data-a=dpt][data-v=\"'+t+'\"]').click();document.querySelector('[data-a=dpok]').click();}else if(st.auto){st.cr.forEach(r=>{r.done=true;r.mist=0});hwCheck();}else{(DW.cells||[]).forEach(c=>c.drawn=true);dictDone();dictOK();}})()")
            pg.wait_for_timeout(1700)
        else: break
    pg.wait_for_timeout(600)
    return kinds
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': VW, 'height': VH}); pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.add_init_script(INIT); pg.goto(path); pg.wait_for_timeout(500)
    pg.fill('#w-name', '迪迪'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    if pg.query_selector('.modal [data-a=mclose]'): pg.click('.modal [data-a=mclose]')
    ev(pg, "S.settings.reviewDay=-1;save();showHome()"); pg.wait_for_timeout(300)   # 不管今天星期几：复习日不学新字，走查时关掉
    print('1) 每天的航线')
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600); run(pg)
    if pg.query_selector('[data-a=chest]'): pg.click('[data-a=chest]'); pg.wait_for_timeout(1200)
    pg.click('[data-a=home]'); pg.wait_for_timeout(500)
    m = pg.query_selector('.h2more [data-a=extra]')
    check(bool(m), '航线做完后有“还想学”按钮：' + (m.inner_text() if m else ''))
    pg.screenshot(path=f'F_{tag}1_done.png')
    print('2) 再学两次，第三次没有了')
    known0 = ev(pg, 'learnedList().length')
    pg.click('.h2more [data-a=extra]'); pg.wait_for_timeout(700); k = run(pg)
    check('learn:' in k and pg.inner_text('.fint') in ('又点亮了新星星！', '探险成功！'), '第 1 次多学：' + pg.inner_text('.fint') + ' ' + str(sorted(k)))
    check(not pg.query_selector('[data-a=chest]'), '多学不再开宝箱')
    pg.screenshot(path=f'F_{tag}2_extra.png')
    more = pg.query_selector('.fin [data-a=extra]'); check(bool(more), '结束页有“再点亮”')
    more.click(); pg.wait_for_timeout(700); run(pg)
    check(not pg.query_selector('.fin [data-a=extra]'), '第 2 次后结束页没有“再点亮”')
    pg.click('[data-a=home]'); pg.wait_for_timeout(400)
    check(not pg.query_selector('.h2more [data-a=extra]') and ev(pg, 'extraLeft()') == 0, '首页也没有了（今天用完 2 次）')
    check(ev(pg, 'learnedList().length') > known0, f'多学点亮了新字：{known0} → {ev(pg, "learnedList().length")}')
    print('3) 关掉自动进下一课：这一课学完后提前探险，课本进度不变')
    ev(pg, "S.settings.auto=false; S.extra=null; S.lastDone=''; S.progress=0; LESSONS[1].chars.forEach(c=>{const k=cardOf(c); if(!k.l){k.l=2;k.d=addDays(today(),3)}}); LESSONS[0].chars.forEach(c=>{const k=cardOf(c); if(!k.l){k.l=2;} k.d=addDays(today(),3)}); Object.keys(S.cards).forEach(c=>{S.cards[c].d=addDays(today(),3)}); save(); showHome()")
    pg.wait_for_timeout(400); pg.screenshot(path=f'F_{tag}3_ahead_home.png')
    lbl = pg.inner_text('.h2go'); check('提前探险' in lbl, '首页大按钮是“提前探险”：' + lbl.replace('\n', ' '))
    prog0 = ev(pg, 'S.progress')
    pg.click('.h2go [data-a=extra]'); pg.wait_for_timeout(700); run(pg)
    check(pg.inner_text('.fint') == '探险成功！' and ev(pg, 'S.progress') == prog0, '探险成功，课本进度还是第 %d 课' % prog0)
    pg.click('[data-a=home]'); pg.wait_for_timeout(300); pg.click('[data-a=map]'); pg.wait_for_timeout(600)
    sec = pg.query_selector('.cs.ahead'); check(bool(sec), '星空里出现“提前探险”的星座')
    if sec: sec.scroll_into_view_if_needed(); pg.wait_for_timeout(200)
    pg.screenshot(path=f'F_{tag}4_map.png')
    pg.click('[data-a=home]'); pg.wait_for_timeout(300)
    print('4) 小测验：学过的字（每 3 题错 1 题）')
    pg.click('[data-a=testpick]'); pg.wait_for_timeout(300); pg.screenshot(path=f'F_{tag}5_pick.png')
    pg.click('[data-a=tstart][data-k=learned]'); pg.wait_for_timeout(700)
    pool = ev(pg, 'session.steps.map(s=>s.c)'); types = ev(pg, 'session.steps.map(s=>s.t)')
    check(len(pool) >= 5 and len(set(pool)) == len(pool), f'{len(pool)} 题，不重复，题型 {sorted(set(types))}')
    run(pg, wrong_every=3)
    t0 = ev(pg, 'S.tests[0]')
    check(pg.inner_text('.fint') == '测验完成！' and t0['n'] == len(pool) and t0['ok'] < t0['n'], f"记录：答对 {t0['ok']} / {t0['n']}，错 {t0['wrong']}")
    check(all(ev(pg, f"S.cards['{c}'].d") == ev(pg, 'addDays(today(),1)') for c in t0['wrong']), '答错的字明天复习')
    check(ev(pg, 'session.steps.length') == len(pool), '测验答错不会插入重做题')
    pg.screenshot(path=f'F_{tag}6_testfin.png')
    print('5) 小测验：二年级的字（全对）')
    pg.click('[data-a=home]'); pg.wait_for_timeout(300); pg.click('[data-a=testpick]'); pg.wait_for_timeout(300)
    l0 = ev(pg, 'learnedList().length')
    pg.click('[data-a=tstart][data-k=g2]'); pg.wait_for_timeout(700)
    pool = ev(pg, 'session.steps.map(s=>s.c)')
    les = sorted(set(ev(pg, f"{json.dumps(pool, ensure_ascii=False)}.map(c=>CH[c].lesson)")))
    check(len(pool) == 20 and ev(pg, f"{json.dumps(pool, ensure_ascii=False)}.every(c=>gradeOf(CH[c].book)===2)"), f'20 题都是二年级的字，分布在 {len(les)} 课（{les[0]}–{les[-1]}）')
    run(pg)
    t1 = ev(pg, 'S.tests[0]')
    check(t1['ok'] == 20 and t1['known'] == 20 and ev(pg, 'learnedList().length') == l0 + 20, '全对：20 个二年级的字直接点亮')
    check(ev(pg, f"S.cards['{pool[0]}'].l") == 3, '直接点亮的字是“亮星星”（3 级）')
    pg.screenshot(path=f'F_{tag}7_testfin2.png')
    print('6) 家长区测验记录')
    pg.click('[data-a=home]'); pg.wait_for_timeout(300); pg.click('[data-a=parent]'); gate(pg)
    pg.click('[data-a=ptab][data-t=tests]'); pg.wait_for_timeout(300)
    rows = pg.query_selector_all('.parent .tbl tbody tr')
    check(len(rows) == 2, '测验记录 2 行'); pg.screenshot(path=f'F_{tag}8_parent.png', full_page=True)
    pg.click('[data-a=ptab][data-t=progress]'); pg.wait_for_timeout(200)
    check(bool(pg.query_selector('[data-a=morex]')), '课本进度里有“孩子自己选择多学”开关')
    pg.click('[data-a=morex][data-v="0"]'); ev(pg, "S.extra=null; S.lastDone=today(); save()")
    pg.click('[data-a=home]'); pg.wait_for_timeout(300)
    check(not pg.query_selector('[data-a=extra]'), '家长关掉后首页没有“还想学”')
    check(ev(pg, "S.badges.test1") is not None, '拿到“测验小勇士”奖章')
    print('errors', errs[:5]); print('BAD', bad)
