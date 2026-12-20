// 第二批（2.6）在模拟器上的检查：emu.cjs 跑完主要流程后调用。每课短句、词语小游戏、拼字、累了就停、新玩法开关。
module.exports = async function (t) {
  const { step, check, ev, shot, click, sleep } = t, page = t.page;
  const jump = async (k) => { const i = await ev("session.steps.findIndex(s=>" + k + ")"); if (i < 0) return false; await ev('clearTimers();session.i=' + i + ';showStep()'); await sleep(900); return true; };
  await step('读一读里的短句', async () => {
    await ev("(()=>{S.progress=0;Object.keys(S.cards).forEach(c=>delete S.cards[c]);S.lastDone='';S.useAcc=0;S.settings.sent=true;save();startDaily()})()"); await sleep(4500);
    check(await jump("s.k==='sent'"), '航线里有用今天新字的短句');
    await shot('短句', true);
    await click('[data-a=sntok]'); await sleep(1800);
    check(await ev("cur()&&cur().k!=='sent'"), '读好了进下一步');
    await ev('quitSession()'); await sleep(500);
  });
  await step('打陨石里的词语小游戏和拼字', async () => {
    await ev("S.settings.reviewDay=-1;save()");   // 不管今天星期几：复习日只复习、不玩小游戏，这一步关掉复习日
    await ev("(()=>{const cs=[];LESSONS.slice(0,30).forEach(L=>L.chars.forEach(c=>cs.push(c)));cs.forEach(c=>{const k=cardOf(c);k.l=2;k.d=today();k.s=addDays(today(),-5)});S.progress=30;save()})()");
    for (const kind of ['anti', 'abb', 'sent']) {
      await ev("todayGame=()=>'word';(()=>{const r0=window.__wr0||(window.__wr0=wordRound);wordRound=function(){return r0('" + kind + "')}})()");
      await ev('startDaily()'); await sleep(4500);
      check(await jump("s.k==='word'"), '词语小游戏 ' + kind);
      await shot('词语游戏_' + kind, kind === 'anti');
      await ev('quitSession()'); await sleep(500);
    }
    await ev("todayGame=()=>'pin'");
    for (let t = 0; t < 6; t++) {   // 要复习的字是随机挑的，碰巧没有能拼的就再开一次
      await ev('startDaily()'); await sleep(4500);
      if (await ev("session.steps.some(s=>s.k==='quiz'&&s.t==='pz')")) break;
      await ev('quitSession()'); await sleep(500);
    }
    check(await jump("s.k==='quiz'&&s.t==='pz'"), '拼字题');
    await shot('拼字', true);
    const sem = await ev('cur().pz.sem'), ph = await ev('cur().pz.ph');
    await click('[data-a=pza][data-v="' + sem + '"]'); await click('[data-a=pzb][data-v="' + ph + '"]'); await sleep(700);
    check(await page().$('.pz-ans.on'), '拼出字来');
    await shot('拼字完成');
    await ev('quitSession()'); await sleep(500);
  });
  await step('累了就停（不加新画面）', async () => {
    await ev('startDaily()'); await sleep(4500); await jump("s.k==='quiz'&&s.g");
    for (let k = 0; k < 3; k++) { await ev('(()=>{const st=cur();session.shownAt=Date.now();result(st,false);next()})()'); await sleep(300); }
    await sleep(600); await shot('累了就停');
    check((await page().innerText('#bbub')).indexOf('休息一下') >= 0, '米迪说休息一下吧');
    await sleep(5000);
    check(await ev("screen==='home'"), '自己回到首页');
  });
  await step('家长区的新玩法开关', async () => {
    await ev("showParent('set')"); await sleep(600);
    await page().evaluate(() => { const h = [...document.querySelectorAll('h3')].find((x) => x.textContent.indexOf('2.6') >= 0); if (h) h.scrollIntoView(); });
    await sleep(400); await shot('新玩法开关', true);
    check(await page().$$eval('[data-a=onoff]', (a) => new Set(a.map((b) => b.dataset.k)).size) >= 6, '6 个开关都在');
  });
};
