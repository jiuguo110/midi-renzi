// 安卓平板模拟器上的自动测试（GitHub Actions 用）：装好调试包后，用 Playwright 的安卓接口连到 App 里的网页，
// 像孩子和家长一样点一遍主要流程和新功能，每一步记通过/失败，关键画面横屏、竖屏各截一张。
// 用法：node emu.cjs 输出目录      （需要 adb 连着模拟器，App 用 MIDI_DEBUG=1 bash build.sh 打包并装好）
// 局限：模拟器上的语音识别（arm64 库）和读音（模拟器自带的语音）测不准，测试里关掉语音识别、只看界面；最后还要在 MatePad 上实测。
const { _android } = require('playwright');
const fs = require('fs'), path = require('path');
const OUT = path.resolve(process.argv[2] || 'emutest-out'); fs.mkdirSync(OUT, { recursive: true });
const PKG = 'cn.midi.renzi';
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
const tests = []; let T = null, device = null, page = null, rotMap = null;
const logs = [];
function check(ok, name) { T.checks.push({ ok: !!ok, name }); console.log((ok ? '  ok  ' : '  BAD ') + name); return ok; }
async function ev(code) { return page.evaluate((c) => window.__midi.run(c), code); }
async function shell(cmd) { return String(await device.shell(cmd)); }
/* 按返回键。模拟器的桌面偶尔弹“Pixel Launcher 没有响应”，会把返回键吃掉，先把这种系统弹窗关掉 */
async function focus() { return (await shell('dumpsys window | grep -m1 mCurrentFocus')).trim(); }
async function back() {
  await shell('am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS');
  const f = await focus();
  if (f && f.indexOf(PKG) < 0 && !/=null/.test(f)) {   // 系统弹窗（比如模拟器桌面“没有响应”）挡在前面，返回键会被它吃掉：先按掉它
    logs.push('note 按返回键前，前台是系统窗口：' + f);
    await shell('input keyevent 4'); await sleep(800);
  }
  await shell('input keyevent 4');
}
/* 横屏 L / 竖屏 P：关掉自动旋转后设 user_rotation；平板的自然方向可能是横的，所以第一次先试出对应关系 */
async function rotate(o) {
  await shell('settings put system accelerometer_rotation 0');
  if (!rotMap) {
    await shell('settings put system user_rotation 0'); await sleep(1500);
    const land = await page.evaluate(() => innerWidth > innerHeight);
    rotMap = land ? { L: 0, P: 1 } : { L: 1, P: 0 };
  }
  await shell('settings put system user_rotation ' + rotMap[o]);
  // 等 App 真的转过来、重新排好版再截图
  for (let i = 0; i < 20; i++) { await sleep(400); if (await page.evaluate(() => innerWidth > innerHeight) === (o === 'L')) break; }
  await sleep(1200);
}
/* 分三台模拟器同时跑（CI 里 EMU_PART=1/2/3，本机不设就全跑）：每台都先起名字进基地，再各做一份。
   第 1 台：每天的航线 + 退出再打开（查名字和打卡）；第 2 台：星空古诗、小测验、家长区那几步，读过的诗关掉再开还在不在，在“中断和返回”里查；
   没列出来的步骤（more.cjs 里第二批的检查）都在第 3 台 */
const PART = process.env.EMU_PART || '';
const PARTOF = {
  '每天的航线（认新字、打陨石、读一读、写一写、开宝箱）': '1', '退出再打开，进度还在': '1',
  '我的星空和古诗儿歌': '2', '小测验、奖章、心愿': '2', '家长区和本周周报': '2', '周报存成图片（存到相册）': '2', '错字练字纸（存到相册）': '2',
  '设置和休息提醒': '2', '中断和返回：休息时按返回键、读诗读到一半关掉 App': '2',
};
let stepN = 0;
let shotN = { '2': 40, '3': 70 }[PART] || 0;   // 三台的截图编号错开，合在一起不重名
async function shot(name, both) {
  const os = both ? ['L', 'P'] : [null];
  for (const o of os) {
    if (o) await rotate(o);
    const f = String(++shotN).padStart(2, '0') + '_' + name + (o ? '_' + (o === 'L' ? '横屏' : '竖屏') : '') + '.png';
    await device.screenshot({ path: path.join(OUT, f) }); T.shots.push(f);
  }
  if (both) await rotate('L');
}
async function step(name, fn) {
  const idx = ++stepN, common = idx <= 2;   // 前两步（启动、起名字）两台都做
  if (PART && !common && (PARTOF[name] || '3') !== PART) return;
  T = { name, idx, ok: true, secs: 0, checks: [], problems: [], log: '', shots: [] }; tests.push(T);
  const t0 = Date.now(), n0 = logs.length;
  console.log('== ' + name);
  // 上一步没走完停在别的画面，就先回首页，免得一步出错连着后面都错（回去了会记在日志里）
  try { const sc = page && await page.evaluate(() => window.__midi && window.__midi.run("screen")); if (sc && ['home', 'welcome', 'parent'].indexOf(sc) < 0) { logs.push('note 上一步停在 ' + sc + '，先回首页'); await page.evaluate(() => window.__midi.run("(typeof session!=='undefined'&&session&&typeof quitSession==='function')?quitSession():showHome()")); await sleep(800); } } catch (e) { }
  try {
    try { await fn(); } catch (e) {
      if (!/has been closed/.test(String(e && e.message))) throw e;
      T.log += '网页连接断了（' + String(e.message).split('\n')[0] + '），重新连上再做一次\n';
      logs.push('note 网页连接断了，重新连接');
      await sleep(3000); await reconnect(); T.checks = [];
      await fn();
    }
  } catch (e) {
    T.problems.push('出错：' + String(e && e.message || e).split('\n')[0]);
    T.log += String(e && e.stack || e) + '\n';
    try { const f = String(++shotN).padStart(2, '0') + '_出错时.png'; await device.screenshot({ path: path.join(OUT, f) }); T.shots.push(f); } catch (e2) { }
  }
  const errs = logs.slice(n0).filter((l) => /^(pageerror|error)/.test(l));
  if (errs.length) T.problems.push('页面报错 ' + errs.length + ' 条：' + errs[0].slice(0, 200));
  T.log += logs.slice(n0).join('\n');
  T.ok = !T.problems.length && T.checks.every((c) => c.ok);
  T.secs = Math.round((Date.now() - t0) / 1000);
  console.log(T.ok ? 'PASS' : 'FAIL', name, T.problems.join(' | '));
}
/* 连上 App 里的网页。模拟器刚开机时 App 偶尔会把网页重建一次，原来的连接就断了，这时重新连一次 */
async function attach(ms) {
  const wv = await device.webView({ pkg: PKG }, { timeout: ms || 60000 });
  page = await wv.page();
  page.on('console', (m) => logs.push((m.type() === 'error' ? 'error ' : m.type() + ' ') + m.text()));
  page.on('pageerror', (e) => logs.push('pageerror ' + e.message));
}
/* 断开以后重新连：先换一个新的设备连接再找网页；还找不到就把 App 关掉重开（进度存在平板上，不会丢） */
async function reconnect() {
  try { await device.close(); } catch (e) { }
  device = (await _android.devices())[0];
  try { await attach(20000); return; } catch (e) { logs.push('note 找不到网页，重开 App'); }
  await shell('am force-stop ' + PKG); await shell('am start -W -n ' + PKG + '/.MainActivity');
  try { await device.close(); } catch (e) { }
  device = (await _android.devices())[0];
  await attach(60000);
  await page.waitForSelector('.h2,#w-name', { timeout: 30000 });
}
async function waitSel(sel, ms) { await page.waitForSelector(sel, { timeout: ms || 15000 }); }
async function click(sel) { await page.click(sel, { force: true, timeout: 10000 }); await sleep(350); }
async function mediaHas(word) { const r = await shell('content query --uri content://media/external/images/media --projection _display_name'); return r.indexOf(word) >= 0; }
async function toastText() { return page.evaluate(() => (document.querySelector('#toast') || {}).textContent || ''); }
async function gate() { await waitSel('#gate'); const a = await ev('gateAns'); await page.fill('#gate', String(a)); await click('[data-a=gateok]'); await sleep(400); }

/* 一天的航线：按 __midi.cur() 的题目点对的答案，碰到点不了的题（手写听写、米迪认错了）直接算过 */
async function playDaily() {
  let i = 0, seen = {};
  for (; i < 90; i++) {
    const st = await page.evaluate(() => { const s = window.__midi.cur(); return s ? { k: s.k, t: s.t || '', c: s.c, ans: s.ans || '', ph: s.phase || '' } : null; });
    if (!st) break;
    const key = st.k + '-' + st.t;
    if (!seen[key] && Object.keys(seen).length < 6) { seen[key] = 1; await sleep(600); await shot('航线_' + key); }
    if (st.k === 'learn') { await click((await page.$('[data-a=lnext]')) ? '[data-a=lnext]' : '[data-a=next]'); }
    else if (st.k === 'dict') { await ev("(()=>{const st=cur();if(st.t==='pin'){st.done=true;session.dres['py:'+st.c]='ok';next();}else{(DW.cells||[]).forEach(c=>c.drawn=true);if(st.auto&&st.cr){st.cr.forEach(r=>{r.done=true;r.mist=0});hwCheck();}else{session.dres[st.c]='ok';next();}}})()"); await sleep(1800); }
    else if (st.t === 'read') { await click('[data-a=rok]'); await sleep(1900); }
    else if (st.k === 'judge') { await click('[data-a=jok]'); await sleep(500); }
    else if (st.t === 'teach') { await ev('result(cur(),true);next()'); await sleep(300); }
    else if (st.k === 'sent') { if (await page.$('[data-a=sntok]')) await click('[data-a=sntok]'); else await ev('sentDone(cur())'); await sleep(1900); }
    else if (st.k === 'word') { await ev('wordWin(cur())'); await sleep(2600); }
    else if (st.k === 'quiz' && st.t === 'pz') { const x = await ev('cur().pz'); await click('[data-a=pza][data-v="' + x.sem + '"]'); await click('[data-a=pzb][data-v="' + x.ph + '"]'); await sleep(2600); }
    else {
      const a = st.ans || st.c, sel = '.opt[data-o="' + a + '"]';
      if (await page.$(sel)) { await click(sel); await sleep(1800); } else { await ev('next()'); await sleep(300); }
    }
    // 卡在同一题（动画、点不到）就跳过
    const st2 = await page.evaluate(() => { const s = window.__midi.session(); return s ? s.i : -1; });
    if (st2 >= 0 && await page.evaluate(() => !!(window.__midi.cur() && window.__midi.cur().done))) { await ev('next()'); await sleep(300); }
  }
  return i;
}

(async () => {
  const devs = await _android.devices(); device = devs[0];
  if (!device) throw new Error('没有找到模拟器');
  await shell('pm grant ' + PKG + ' android.permission.RECORD_AUDIO');
  await shell('settings put global hide_error_dialogs 1'); await shell('settings put secure anr_show_background 0');   // 模拟器自己的“没有响应”弹窗不弹，免得挡住 App
  await sleep(10000);   // 模拟器刚开机时系统还在忙，等一会儿再开 App，少出偶发的断线
  await shell('am force-stop ' + PKG); await shell('pm clear ' + PKG);
  await shell('pm grant ' + PKG + ' android.permission.RECORD_AUDIO');
  await shell('am start -W -n ' + PKG + '/.MainActivity');
  await attach(90000);
  const info = { model: (await shell('getprop ro.product.model')).trim(), sdk: (await shell('getprop ro.build.version.sdk')).trim(), size: (await shell('wm size')).trim().replace('Physical size: ', '') };
  console.log('设备', info);

  await step('启动和欢迎页', async () => {
    await waitSel('#w-name', 60000); await rotate('L');
    check(await page.evaluate(() => !!window.__midi), '网页打开了');
    check(await page.evaluate(() => !!window.AndroidStore && !!window.AndroidTTS), '安卓接口连上了（存档、读音）');
    await shot('欢迎页', true);
  });
  await step('起名字，进入基地', async () => {
    await page.fill('#w-name', '测试'); await click('[data-a=wgo]'); await sleep(800);
    if (await page.$('[data-a=mclose]')) await click('[data-a=mclose]');
    await waitSel('.h2'); check(true, '首页出来了');
    await ev("S.settings.asr=false;save()");   // 模拟器上的语音识别测不准，改成大人判断
    await shot('首页', true);
  });
  await step('每天的航线（认新字、打陨石、读一读、写一写、开宝箱）', async () => {
    await click('[data-a=start]'); await sleep(4200);
    const n = await playDaily();
    await sleep(1500); check(await page.$('.fin'), '做完 ' + n + ' 步，出现完成画面');
    await shot('航线完成', true);
    if (await page.$('[data-a=chest]')) { await click('[data-a=chest]'); await sleep(1500); }
    check(await ev('S.lastDone===today()'), '今天算打卡了');
    await click('[data-a=home]'); await sleep(800); check(await page.$('.h2'), '回到首页');
  });
  await step('我的星空和古诗儿歌', async () => {
    await click('[data-a=map]'); await sleep(900);
    check(await page.$('.pshelf'), '星空里有“古诗和儿歌”');
    await shot('星空', true);
    await click('.pshelf [data-a=poemopen][data-id=p0]'); await sleep(1200);
    check(await ev("screen==='story'&&STY.poem"), '打开《咏鹅》');
    await shot('古诗跟读', true);
    const n = await ev('STY.s.lines.length');
    for (let k = 0; k < n; k++) { await click('[data-a=stok]'); await sleep(900); }
    await sleep(800); check(await page.$('.fin.stry'), '读完一首诗');
    check(await ev("!!(S.poems&&S.poems.p0)"), '记下读过了');
    await shot('古诗读完');
    await click('[data-a=sthome]'); await sleep(600);
    const sc0 = await ev('screen');
    await back();
    for (let w = 0; w < 10 && await ev("screen!=='home'"); w++) await sleep(300);
    if (!check(await ev("screen==='home'"), '按返回键回到首页')) T.log += '按返回键之前在 ' + sc0 + '，之后在 ' + (await ev('screen')) + '\n';
  });
  await step('小测验、奖章、心愿', async () => {
    await click('[data-a=testpick]'); await sleep(600); check(await page.$('.tkinds'), '小测验选项'); await shot('小测验');
    await click('[data-a=mclose]'); await click('[data-a=badges]'); await sleep(700); await shot('奖章');
    await back(); await sleep(700); check(await ev("screen==='home'"), '返回首页');
  });
  await step('家长区和本周周报', async () => {
    await click('[data-a=parent]'); await gate();
    check(await ev("screen==='parent'"), '答对乘法题进入家长区');
    await shot('家长区本周', true);
  });
  await step('周报存成图片（存到相册）', async () => {
    await click('[data-a=weekimg]'); await sleep(1500);
    check(await page.$('.weekimg'), '画出周报图片'); await shot('周报图片');
    await click('[data-a=weeksave]'); await sleep(500);
    check((await toastText()).indexOf('保存好了') >= 0, '提示“保存好了”：' + await toastText());
    check(await mediaHas('米迪认字周报'), '相册里有这张图');
  });
  await step('错字练字纸（存到相册）', async () => {
    await ev("S.wr=S.wr||{};'木口目'.split('').forEach(c=>{S.wr[c]={l:0,d:today(),r:0,w:2}});save();showParent('dicts')"); await sleep(700);
    await click('[data-a=sheetgo][data-k=wrong]');
    await waitSel('.sheetprev img', 30000); await sleep(500);
    check(true, '排出练字纸'); await shot('练字纸', true);
    await click('[data-a=sheetsave]'); await sleep(600);
    check(await mediaHas('练字纸'), '相册里有练字纸');
  });
  await step('设置和休息提醒', async () => {
    await ev("showParent('set')"); await sleep(600); await shot('设置');
    check(await ev('useMax()===20&&restMin()===10'), '默认每次 20 分钟、休息 10 分钟');
    await ev('S.useAcc=20*60+5;save();showHome()'); await sleep(1200);
    check(await page.$('#restov'), '到时间出现休息画面');
    await shot('休息画面', true);
    await click('[data-a=restkey]'); await gate(); await sleep(600);
    check(!(await page.$('#restov')) && await ev("screen==='home'"), '大人提前结束休息');
  });
  await step('中断和返回：休息时按返回键、读诗读到一半关掉 App', async () => {
    await ev('S.useAcc=0;S.restUntil=0;save();showHome()'); await sleep(600);
    await ev("S.useAcc=20*60+5;save()"); await click('[data-a=map]'); await sleep(7000);   // 星空页上到点，计时器 5 秒看一次
    check(await page.$('#restov'), '在星空页到时间也会休息');
    await back(); await sleep(800);
    check(await page.$('#restov'), '休息时按返回键，休息画面还在');
    await click('[data-a=restkey]'); await gate(); await sleep(600);
    check(!(await page.$('#restov')), '大人结束休息');
    await ev("showMap('1a')"); await sleep(600); await click('.pshelf [data-a=poemopen][data-id=p1]'); await sleep(900);
    await click('[data-a=stok]'); await sleep(900);
    await shell('am force-stop ' + PKG); await shell('am start -W -n ' + PKG + '/.MainActivity');
    await attach(60000);
    await waitSel('.h2', 30000);
    check(await ev("screen==='home'"), '读到一半关掉，再打开回到首页，不卡住');
    check(await ev("!!(S.poems&&S.poems.p0)"), '关掉再打开，读过的诗还在');
    await shot('中断后重开');
  });
  await step('退出再打开，进度还在', async () => {
    await shell('am force-stop ' + PKG); await shell('am start -W -n ' + PKG + '/.MainActivity');
    await attach(60000);
    await waitSel('.h2', 30000);
    check(await ev("S.name==='测试'&&S.lastDone===today()"), '名字、今天的打卡都还在');
    await shot('重新打开');
  });
  if (fs.existsSync(path.join(__dirname, 'more.cjs'))) await require('./more.cjs')({ step, check, ev, shot, click, sleep, waitSel, gate, shell, page: () => page, device });
  const lc = await shell('logcat -d -t 300 *:E');
  fs.writeFileSync(path.join(OUT, 'logcat.txt'), lc);
  fs.writeFileSync(path.join(OUT, 'android.json'), JSON.stringify({ suite: 'android', device: info, tests }, null, 1));
  console.log('通过 ' + tests.filter((t) => t.ok).length + ' / ' + tests.length);
  process.exit(0);
})().catch((e) => {
  console.error(e);
  fs.writeFileSync(path.join(OUT, 'android.json'), JSON.stringify({ suite: 'android', fatal: String(e && e.stack || e), tests }, null, 1));
  process.exit(0);
});
