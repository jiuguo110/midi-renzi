# 多个孩子：老存档升级、添加、切换、互不影响、删除、备份恢复、重新打开还在
import os, pathlib, json, sys
from playwright.sync_api import sync_playwright
path = pathlib.Path(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'dist', '米迪认字.html').resolve().as_uri()
W_, H_ = (int(sys.argv[1]), int(sys.argv[2])) if len(sys.argv) > 2 else (800, 1280)
tag = sys.argv[3] if len(sys.argv) > 3 else 'P'
errs, bad = [], []
def check(ok, what):
    print(('  ok  ' if ok else '  BAD ') + what)
    if not ok: bad.append(what)
OLD = {'v': 1, 'name': '迪迪', 'progress': 6, 'onboarded': True, 'stars': 54, 'streak': 2, 'lastDone': '2026-12-14',
       'cards': {'天': {'l': 3, 'd': '2026-12-20', 'r': 3, 'w': 0, 's': '2026-12-01'}, '地': {'l': 2, 'd': '2026-12-15', 'r': 2, 'w': 1, 's': '2026-12-02'}},
       'settings': {'newPerDay': 5, 'audio': True, 'rate': 0.65, 'asr': True, 'pinyin': 'all'}, 'treasure': ['h1'], 'hat': 'h1'}
INIT = ("window.AndroidStore={get:()=>sessionStorage.getItem('s')||'',set:j=>sessionStorage.setItem('s',j)};"
        "window.AndroidTTS={status:()=>'ok',engine:()=>'x',speak:()=>{},stop:()=>{}};")
def gate(pg):
    pg.wait_for_selector('#gate'); import re; a,b2=map(int,re.search(r'(\d+) × (\d+)',pg.inner_text('.modal')).groups()); pg.fill('#gate', str(a*b2)); pg.click('[data-a=gateok]'); pg.wait_for_timeout(400)
def ev(pg, code): return pg.evaluate('c=>__midi.run(c)', code)
def store(pg): return json.loads(pg.evaluate("sessionStorage.getItem('s')"))
with sync_playwright() as p:
    b = p.chromium.launch(args=['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'])
    pg = b.new_page(viewport={'width': W_, 'height': H_}); pg.on('pageerror', lambda e: errs.append(str(e)))
    pg.add_init_script(INIT)
    pg.goto(path); pg.evaluate("sessionStorage.setItem('s', %s)" % json.dumps(json.dumps(OLD, ensure_ascii=False)))
    pg.reload(); pg.wait_for_timeout(700)
    print('1) 老存档升级')
    st = store(pg)
    check(isinstance(st.get('kids'), list) and len(st['kids']) == 1, '存成多账号格式，1 个孩子')
    k0 = st['kids'][0]
    check(k0['name'] == '迪迪' and k0['stars'] == 54 and k0['cards']['天']['l'] == 3 and k0['hat'] == 'h1', '名字、星星、字卡、帽子都在')
    check(pg.inner_text('.whob .ava') == '迪' and not pg.query_selector('.whob .swap'), '首页头像是“迪”，只有一个孩子时没有切换标记')
    pg.screenshot(path=f'A_{tag}1_home.png')
    print('2) 添加第二个孩子')
    pg.click('[data-a=who]'); pg.wait_for_timeout(300); pg.screenshot(path=f'A_{tag}2_who.png')
    pg.click('[data-a=addkid]'); gate(pg)
    check(bool(pg.query_selector('#w-name')) and bool(pg.query_selector('[data-a=wcancel]')), '进入新孩子设置页，有“不添加了”')
    check(ev(pg, "S.settings.rate") == 0.65 and ev(pg, "S.settings.pinyin") == 'all', '读音速度、拼音设置照着第一个孩子')
    pg.click('[data-a=wgo]'); pg.wait_for_timeout(300)
    check(bool(pg.query_selector('#w-name')), '没填名字不能出发')
    pg.fill('#w-name', '哥哥'); pg.select_option('#w-book', '2a'); pg.wait_for_timeout(100)
    pg.click('[data-a=wgo]'); pg.wait_for_timeout(500)
    if pg.query_selector('.modal [data-a=mclose]'): pg.click('.modal [data-a=mclose]'); pg.wait_for_timeout(200)
    check(pg.inner_text('.whob .ava') == '哥' and pg.inner_text('.spill b') == '0' and bool(pg.query_selector('.whob .swap')), '首页换成“哥”，0 颗星星，出现切换标记')
    check(ev(pg, "LESSONS[S.progress].book") == '2a', '哥哥的课本进度是二年级上册')
    pg.screenshot(path=f'A_{tag}3_home2.png')
    # 哥哥学一点：直接标记一个字认识 + 星星
    ev(pg, "cardOf('山').l=2; S.stars=7; save()")
    print('3) 切回迪迪，互不影响')
    pg.click('[data-a=who]'); pg.wait_for_timeout(300); pg.screenshot(path=f'A_{tag}4_who2.png')
    pg.click('[data-a=pickkid][data-i="0"]'); pg.wait_for_timeout(500)
    check(pg.inner_text('.whob .ava') == '迪' and pg.inner_text('.spill b') == '54', '迪迪 54 颗星星')
    check(ev(pg, "lv('山')") == 0 and ev(pg, "lv('天')") == 3, '哥哥学的字不会出现在迪迪这里')
    check(ev(pg, "LESSONS[S.progress].book") == '1a', '迪迪还是一年级上册')
    print('4) 重新打开应用')
    pg.reload(); pg.wait_for_timeout(700)
    check(pg.inner_text('.whob .ava') == '迪' and ev(pg, "W.kids.length") == 2, '记得上次是迪迪，2 个孩子都在')
    ev(pg, "switchKid(1)"); pg.reload(); pg.wait_for_timeout(600)
    check(pg.inner_text('.whob .ava') == '哥' and ev(pg, "lv('山')") == 2, '切到哥哥后重开，还是哥哥，进度在')
    print('5) 家长区孩子账号')
    pg.click('[data-a=parent]'); gate(pg); pg.click('[data-a=ptab][data-t=kids]'); pg.wait_for_timeout(300)
    check(len(pg.query_selector_all('.kidrow')) == 2, '列出 2 个孩子'); pg.screenshot(path=f'A_{tag}5_kids.png', full_page=True)
    pg.click('[data-a=pswitch]'); pg.wait_for_timeout(300)
    check(ev(pg, "kidName(S)") == '迪迪', '家长区切到迪迪')
    # 全部备份
    pg.click('[data-a=ptab][data-t=set]'); pg.wait_for_timeout(200)
    check(bool(pg.query_selector('[data-a=expall]')), '有“复制全部孩子的备份码”')
    pg.click('[data-a=expall]'); pg.wait_for_timeout(300); allcode = pg.input_value('#bk-out')
    pg.click('[data-a=exp]'); pg.wait_for_timeout(300); onecode = pg.input_value('#bk-out')
    check(len(json.loads(allcode)['kids']) == 2 and json.loads(onecode)['name'] == '迪迪', '备份码：全部 2 个 / 单个是迪迪')
    # 删除哥哥
    pg.click('[data-a=ptab][data-t=kids]'); pg.wait_for_timeout(200)
    pg.click('[data-a=pdel][data-i="1"]'); pg.wait_for_timeout(200); pg.click('[data-a=mok]'); pg.wait_for_timeout(300)
    check(ev(pg, "W.kids.length") == 1 and ev(pg, "kidName(S)") == '迪迪' and not pg.query_selector('[data-a=pdel]'), '删掉哥哥，只剩迪迪，最后一个不能删')
    # 用全部备份恢复
    pg.click('[data-a=ptab][data-t=set]'); pg.wait_for_timeout(200)
    pg.fill('#bk-in', allcode); pg.click('[data-a=imp]'); pg.wait_for_timeout(200); pg.click('[data-a=mok]'); pg.wait_for_timeout(300)
    check(ev(pg, "W.kids.length") == 2 and ev(pg, "W.kids[1].cards['山'].l") == 2, '全部备份码恢复出 2 个孩子')
    # 单人备份码恢复到当前孩子，不影响别人
    ev(pg, "switchKid(1)"); pg.click('[data-a=ptab][data-t=set]'); pg.wait_for_timeout(200)
    pg.fill('#bk-in', onecode); pg.click('[data-a=imp]'); pg.wait_for_timeout(200); pg.click('[data-a=mok]'); pg.wait_for_timeout(300)
    check(ev(pg, "W.kids.length") == 2 and ev(pg, "S.stars") == 54, '单人备份码只替换当前孩子')
    print('6) 添加后又“不添加了”')
    pg.click('[data-a=home]'); pg.wait_for_timeout(300)
    pg.click('[data-a=who]'); pg.click('[data-a=addkid]'); gate(pg)
    check(ev(pg, "W.kids.length") == 3, '临时多了一个')
    pg.click('[data-a=wcancel]'); pg.wait_for_timeout(400)
    check(ev(pg, "W.kids.length") == 2 and bool(pg.query_selector('.h2')), '“不添加了”回到首页，还是 2 个')
    print('7) 新孩子走一次完整航线')
    pg.click('[data-a=who]'); pg.click('[data-a=addkid]'); gate(pg)
    pg.fill('#w-name', '妹妹'); pg.click('[data-a=wgo]'); pg.wait_for_timeout(400)
    if pg.query_selector('.modal [data-a=mclose]'): pg.click('.modal [data-a=mclose]')
    pg.click('[data-a=start]'); pg.wait_for_timeout(3600)
    for i in range(80):
        s = pg.evaluate("(()=>{const s=__midi.cur();return s?{k:s.k,t:s.t||'',c:s.c}:null})()")
        if not s: break
        if s['k'] == 'learn': pg.click('[data-a=lnext]' if pg.query_selector('[data-a=lnext]') else '[data-a=next]', force=True); pg.wait_for_timeout(250)
        elif s['t'] in ('pic', 'listen', 'py'):
            if pg.query_selector('.feedw'): ev(pg, f"chooseOpt(document.querySelector('.candy[data-o=\"{s['c']}\"]'))")
            else: pg.click(f'.opt[data-o="{s["c"]}"]', force=True)
            pg.wait_for_timeout(1900)
        elif s['t'] == 'read':
            if pg.query_selector('[data-a=help]'): pg.click('[data-a=help]', force=True)
            pg.click('[data-a=rok]', force=True); pg.wait_for_timeout(2200)
        elif s['k'] == 'dict':
            ev(pg, "(()=>{const st=cur();if(st.t==='pin'){const P=pyParts(st.ans),t=toneIdx(st.ans);document.querySelector('.dpb[data-a=dpi][data-v=\"'+P.i+'\"]').click();document.querySelector('.dpb[data-a=dpf][data-v=\"'+P.f+'\"]').click();document.querySelector('.dpb[data-a=dpt][data-v=\"'+t+'\"]').click();document.querySelector('[data-a=dpok]').click();}else if(st.auto){st.cr.forEach(r=>{r.done=true;r.mist=0});hwCheck();}else{(DW.cells||[]).forEach(c=>c.drawn=true);dictDone();dictOK();}})()")
            pg.wait_for_timeout(1700)
        else: break
    pg.wait_for_timeout(500)
    if pg.query_selector('[data-a=chest]'): pg.click('[data-a=chest]'); pg.wait_for_timeout(1500)
    sm = ev(pg, "S.stars"); ev(pg, "showHome()"); pg.wait_for_timeout(300)
    check(sm > 0 and ev(pg, "W.kids[0].stars") == 54, f'妹妹得了 {sm} 颗星星，迪迪还是 54')
    pg.screenshot(path=f'A_{tag}6_who3.png') if False else None
    pg.click('[data-a=who]'); pg.wait_for_timeout(300); pg.screenshot(path=f'A_{tag}6_who3.png')
    print('errors', errs[:5]); print('BAD', bad)
