/* 对照第一步：在网页版的原代码（src/*.js，一个字不改）上跑随机存档，把每一步的结果记下来。
   第二步由 native/test/Duizhao.java 读同一份记录，在原生版的逻辑上重跑，逐项比。
   用法：node tools/duizhao/gen.js <装了 jsdom 的 node_modules 目录> <输出文件> [多少份存档] [种子] */
'use strict';
const fs = require('fs'), path = require('path');
const [, , NM, OUT, N0, SEED0] = process.argv, N = +(N0 || 200);
const { JSDOM } = require(path.join(NM, 'jsdom'));
const ROOT = path.join(__dirname, '..', '..'), rd = f => fs.readFileSync(path.join(ROOT, f), 'utf8');
const dom = new JSDOM(rd('src/shell.html').replace(/<script[\s\S]*<\/script>/g, ''), { runScripts: 'outside-only', url: 'https://x.test/', pretendToBeVisual: false });
const w = dom.window;
function mb(a) { return function () { a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; }
w.__mb = mb; w.__raw = null; w.__saved = null; w.__tts = true; w.__asr = true;
w.AndroidStore = { get: () => w.__raw, set: j => { w.__saved = j; } };
w.eval(`
  window.__now = Date.now();
  (function () { const D = Date; const F = function (...a) { if (!new.target) return new D(__now).toString(); return a.length ? new D(...a) : new D(__now); }; F.prototype = D.prototype; F.now = function () { return __now; }; F.UTC = D.UTC; F.parse = D.parse; window.Date = F; })();
  window.scrollTo = function () { }; window.setTimeout = function () { return 0; }; window.setInterval = function () { return 0; }; window.clearTimeout = window.clearInterval = function () { };
  window.requestAnimationFrame = function () { return 0; }; window.matchMedia = function () { return { matches: false }; };
`);
w.eval(rd('app/src/main/assets/family.js'));
w.eval(rd('app/src/main/assets/strokes.js'));
const order = rd('tools/build_html.py').match(/\['data\.js'[^\]]*\]/)[0].match(/[\w.]+\.js/g);
w.eval('(function () {\n' + order.map(f => rd('src/' + f)).join('\n') + `
  ttsReady = function () { return window.__tts; }; asrSupported = function () { return window.__asr; };
  loadStrokes = function (cb) { cb && cb(); }; canAuto = function () { return false; };
  speak = function () { }; hwInit = cellsInit = fourInit = function () { }; fxPoint = function () { return { x: 0, y: 0 }; };
  // 网页版的小毛病：选项是拼音或数字时，也会把“容易混的字”换进选项里。原生版改掉了，这里跳过这种题
  const wc0 = withConfused; withConfused = function (st, c) { if (['tone', 'poly', 'strk', 'nth'].indexOf(st.t) < 0) wc0(st, c); };
  // 排序时每次比较都取一次随机数，次数和浏览器的排序方法有关：先算好每个字的分再排
  const tp0 = testPool; testPool = function (kind) {
    if (kind !== 'learned') return tp0(kind);
    const t = today(), L = learnedList(), sc = {}; L.forEach(function (c) { const k = S.cards[c]; sc[c] = (k.w - k.r * .3) * 2 + (6 - k.l) + (k.d && k.d <= t ? 3 : 0) + Math.random() * 2; });
    return L.sort(function (a, b) { return sc[b] - sc[a]; }).slice(0, 15);
  };
  window.__E = function (__c) { return eval(__c); };
})();`);
const E = w.__E, J = x => JSON.parse(JSON.stringify(x === undefined ? null : x));

/* ---------- 随机存档 ---------- */
const R = mb(+(SEED0 || 1)), ri = (a, b) => a + Math.floor(R() * (b - a + 1)), one = a => a[Math.floor(R() * a.length)], maybe = p => R() < p;
const LES = E('LESSONS.slice(0, BASE_LESSONS).map(function (L) { return L.chars; })'), BASE = LES.length, ALL = E('Object.keys(CH)');
const pad = n => (n < 10 ? '0' : '') + n, ymd = ms => { const d = new Date(ms); return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); };
const DAY = 864e5;
function kid(now) {
  const day = n => { const d = new Date(now); d.setDate(d.getDate() + n); return ymd(+d); };
  const o = { v: 1, onboarded: maybe(.95), name: one(['米米', '', '小明']), id: 'k' + ri(1, 1e6).toString(36), color: ri(0, 5) };
  const prog = one([0, 0, ri(0, 20), ri(0, 60), ri(0, BASE - 1), ri(0, BASE - 1), BASE - 1]); o.progress = maybe(.02) ? 9999 : prog;
  const st = { newPerDay: one([5, 5, 0, 3, 8, 10, 15]), maxReview: one([20, 20, 10, 40, 60]), audio: maybe(.9), rate: .8, sfx: true, preview: maybe(.2), pinyin: one(['learn', 'all', 'off']), asr: maybe(.7), dailyDict: one([0, 2, 2, 3, 4]), reviewDay: one([0, 0, -1, ri(0, 6)]) };
  if (maybe(.4)) st.level = one([0, 1, 2, 3, 4, -1]); if (maybe(.2)) st.dailyCap = one([20, 25, 30, 40, 60]); if (maybe(.1)) st.auto = false; if (maybe(.1)) st.more = false;
  ['pin', 'wgame', 'sent', 'tired', 'pos'].forEach(k => { if (maybe(.1)) st[k] = false; });
  if (maybe(.3)) st.useMax = one([0, 10, 20, 30]); if (maybe(.3)) st.restMin = one([5, 10, 20]); if (maybe(.3)) st.nightAt = one([0, 1200, 1260, 1290]);
  if (maybe(.05)) delete st.dailyDict; o.settings = st;
  const cards = {}, dens = one([.0, .3, .9, .97, 1]);
  LES.forEach((cs, i) => cs.forEach(c => {
    const near = i <= prog; if (!(near ? maybe(dens) : maybe(.01))) return;
    const l = maybe(.03) ? 0 : ri(1, 6), k = { l: l, d: maybe(.08) ? '' : day(maybe(dens > .9 ? .08 : .25) ? ri(-20, 0) : ri(1, 30)), r: ri(0, 12), w: maybe(.3) ? ri(1, 6) : 0, s: maybe(.05) ? '' : day(-ri(0, maybe(.2) ? 4 : 60)) };
    if (l === 0) { if (maybe(.5)) k.p = 1; k.d = ''; } if (maybe(.03)) k.ws = day(-ri(0, 3)); if (maybe(.05)) k.cf = one(ALL); cards[c] = k;
  }));
  o.cards = cards; const cs = Object.keys(cards);
  if (maybe(.7)) { o.wr = {}; const W = E('writableSet'); const wl = LES.slice(0, prog + 1).flat(); wl.forEach(c => { if (maybe(.25)) o.wr[c] = { l: ri(0, 5), d: maybe(.1) ? '' : day(ri(-8, 15)), r: ri(0, 5), w: maybe(.3) ? ri(1, 3) : 0 }; }); }
  o.stars = ri(0, 1500); o.spent = maybe(.3) ? ri(0, 500) : 0; o.streak = ri(0, 40); o.lastDone = maybe(.1) ? '' : day(-ri(0, 4)); if (maybe(.3)) o.graceAt = day(-ri(0, 12));
  o.log = {}; for (let i = 0; i < 40; i++) if (maybe(.6)) { const a = ri(5, 60), L = { a: a, ok: ri(0, a), n: ri(0, 6), s: a * ri(8, 30), x: maybe(.95) ? 1 : 0 }; if (maybe(.4)) { L.wc = {}; for (let j = ri(1, 4); j--;) L.wc[one(cs.length ? cs : ALL)] = [ri(1, 3), one(['see', 'read', 'sound', 'use', 'write', 'shape', 'part']), maybe(.5) ? one(ALL) : '']; } if (maybe(.1)) L.ps = ri(1, 30); if (maybe(.1)) L.tr = 1; o.log[day(-i)] = L; }
  o.badges = {}; ['first', 's3', 'k50', 'k100', 'story1', 'dict1'].forEach(b => { if (maybe(.5)) o.badges[b] = day(-9); });
  o.stat = { sessions: ri(0, 100), bestStreak: ri(0, 40), bestCombo: ri(0, 20), perfect: ri(0, 2), place: ri(0, 2), early: ri(0, 2) }; if (maybe(.5)) o.stat.dicts = ri(1, 12);
  if (maybe(.3)) o.dayDone = { d: day(-ri(0, 1)), n: ri(0, 5), r: ri(0, 12), w: ri(0, 2) }; if (o.dayDone && maybe(.7)) { o.dayDone.N = ri(0, 8); o.dayDone.npd = st.newPerDay; }
  if (maybe(.2)) o.extra = { d: day(-ri(0, 1)), n: ri(0, 2) }; if (maybe(.2)) o.aheadMax = Math.min(BASE - 1, prog + ri(0, 4));
  if (maybe(.2)) o.custom = [{ name: maybe(.5) ? '家里的' : '', chars: '龘饕猫 a' + one(ALL) + one(ALL) }]; if (maybe(.2)) { o.edits = {}; const c = one(cs.length ? cs : ALL); o.edits[c] = { words: ['测试' + c, c + '子'], story: '改过的故事' }; if (maybe(.5)) o.edits[c].py = 'mā'; }
  if (maybe(.4)) { o.wishes = [{ id: 'w1', name: '去公园', ic: 'park', cost: ri(10, 900) }, { id: 'w2', name: '看书', ic: 'book', cost: 50 }]; o.goal = one(['w1', 'w2', '', 'zz']); }
  if (maybe(.4)) o.levels = [{ d: day(-ri(20, 60)), n: ri(1, 200) * 10, q: 30 }]; if (maybe(.3)) o.treasure = maybe(.2) ? E('TREASURE.map(function (t) { return t.id; })') : ['hat-crown', 'stk-moon'];
  if (maybe(.3)) o.syncAt = day(-ri(1, 30)); if (maybe(.2)) o.nightOK = day(-ri(0, 1)); if (maybe(.2)) { o.useAcc = ri(0, 1500); o.useAt = now - ri(0, 2e6); } if (maybe(.05)) o.restUntil = now + ri(-5e5, 5e5);
  if (maybe(.1)) o.someNewField = { a: [1, 2, { b: null }], t: '以后的版本加的' };
  if (maybe(.1)) { delete o.stat; delete o.wishes; delete o.custom; delete o.edits; }   // 老版本没有的字段
  return o;
}
function save0(now) {
  if (maybe(.03)) return ''; if (maybe(.02)) return '{坏掉的'; if (maybe(.15)) { const k = kid(now); if (maybe(.5)) delete k.id; return JSON.stringify(k); }   // 1.x 只有一个孩子
  const n = one([1, 1, 2, 3]), ks = []; for (let i = 0; i < n; i++) ks.push(kid(now)); return JSON.stringify({ v: 2, cur: maybe(.05) ? 9 : ri(0, n - 1), kids: ks });
}
/* ---------- 一步步做，记下结果 ---------- */
const out = fs.openSync(OUT, 'w'); let nops = 0;
const STEP = 'k t c g fin slip weak hard r six v lvb opts ans word wrongC fph k0 line recent nw'.split(' ');
w.__step = st => { const o = {}; STEP.forEach(k => { const v = st[k]; if (v !== undefined && v !== null && v !== '' && v !== false && !(k === 'lvb' && v < 0)) o[k] = v; }); if (st.w) o.w = J({ t: st.w.t, pairs: st.w.pairs, tiles: st.w.tiles, items: st.w.items && st.w.items.map(x => x.join('')), right: st.w.right, cards: st.w.cards, pool: st.w.pool }); if (st.pz) o.pz = J(st.pz); return o; };
function run() {
  const now = Date.UTC(2026, ri(0, 11), ri(1, 28), ri(0, 23), ri(0, 59), ri(0, 59)); w.__now = now; w.__tts = maybe(.92); w.__asr = maybe(.7);
  const raw = save0(now), rec = { now, tts: w.__tts, asr: w.__asr, raw, ops: [] };
  const op = (name, args, code) => { const seed = ri(1, 2e9), t = w.__now; w.Math.random = mb(seed); let v; try { v = E(code); } catch (e) { e.message += '\n在 ' + name + ' ' + JSON.stringify(args); throw e; } rec.ops.push({ op: name, a: args, seed, out: J(v), t }); nops++; return v; };
  w.__raw = raw; w.localStorage.clear(); const q = JSON.stringify;
  op('load', [], 'load(); W');
  op('plan', [], '(function () { const p = plan(); return [p, S.progress, dayMinutes(p, dailyDictWant())]; })()');
  op('info', [], '[level(), curGrade(), dueList(), slipList(), weakList({}).slice(0, 30), newQueue().slice(0, 40), isReviewDay(), reviewDayName(), streakNow(), knownCount(), planetCount(), lessonsLit(), starsLeft(), avgStars(), wishSay(), syncDue(), todayGame(), secPerQ(), dailyDictWant(), mustWrite("人"), practiceLeft(), extraLeft(), levelDue(), nightDue(), restDue(), certReasons().map(function (c) { return c.text; }), placeQueue().slice(0, 30), Object.keys(litLessonSet()).map(Number), priorLessonsUnlit(S.progress).chars.length]');
  op('week', [], '(function () { const w = weekInfo(); return { ws: w.ws, missed: w.missed, acc: w.acc, pacc: w.pacc, accTip: w.accTip, mins: w.mins, wl: w.wl, plan: w.plan, st: w.cur.studied, nw: w.cur.nw, dn: w.cur.dn, dok: w.cur.dok }; })()');
  const cs = []; for (let i = 0; i < 6; i++) cs.push(one(maybe(.5) ? LES[Math.min(BASE - 1, ri(0, 80))] : ALL));
  cs.forEach(c => op('char', [c], `(function (c) { const f = famOf(c), h = homoPlan(c); return [distract(c, 3), hardDistract(c, 3, 'py'), picDistract(c, 3), hardTypes(c), pickType(c), similarOf(c), f && [f.ph, f.all], h && [h.word, h.opts], findPuzzle(c), mustWrite(c), canWrite(c), info(c).py, info(c).words, nextLabel(c)]; })(${q(c)})`));
  const kinds = ['daily', 'daily', 'daily', 'extra', 'test', 'test', 'rescue', 'free', 'place', 'dict', 'level'];
  for (let r = ri(1, 3); r--;) { play(one(kinds), op); if (maybe(.3)) { w.__now += ri(1, 3) * DAY; op('plan', [], '(function () { const p = plan(); return [p, S.progress, dayMinutes(p, dailyDictWant())]; })()'); } }
  if (maybe(.3)) op('redeem', [], '(function () { const x = goalWish(); if (!x || starsLeft() < x.cost) return W; S.spent = (S.spent || 0) + x.cost; if (!Array.isArray(S.redeems)) S.redeems = []; S.redeems.push({ id: kidId(), wid: x.id, name: x.name, ic: x.ic, cost: x.cost, d: today(), done: "" }); S.redeems = S.redeems.slice(-60); save(); return W; })()');
  if (maybe(.3)) op('addkid', [], 'addKid(); W'); if (maybe(.3)) op('switch', [0], 'switchKid(0); W'); if (maybe(.2)) op('remove', [0], 'removeKid(0); W');
  if (maybe(.2)) { const i = ri(1, BASE - 1); op('master', [i], `masterBefore(${i}); W`); }
  op('saved', [], 'save(); JSON.parse(window.__saved)');
  fs.writeSync(out, JSON.stringify(rec) + '\n');
}
function dm(op, ok) { op('dmark', [ok], `dictMark(cur(), ${ok}); W`); }
function play(mode, op) {
  const q = JSON.stringify; let arg = null; const list = 'session && screen === "session" ? { five: !!session.five, steps: session.steps.map(__step), W: W } : null';
  E('session = null; screen = "home"; REST.on = false; REST.warnSay = false');
  const go = { daily: 'startDaily()', extra: 'startExtra()', rescue: 'startRescue()', free: 'startFree()', place: 'startPlace()', level: 'startLevelTest()' };
  if (mode === 'test') { arg = one(['learned', 'g1', 'g2', 'g3', 'g4', 'g5']); go.test = `startTest(${q(arg)})`; }
  if (mode === 'dict') { arg = one(['lesson', 'unit', 'wrong']); go.dict = `startDict2(${q(arg)})`; }
  // 开始时画面会先出第一题，那会动到第一步：先不让它画
  E('window.__ss = showStep; showStep = function () { }; countdown = function () { }');
  const ok = op('start', [mode, arg], `${go[mode]}; ${list}`); E('showStep = window.__ss'); if (!ok) return;
  const good = one([.5, .8, .95, 1]); let guard = 0;
  while (E('!!cur()') && guard++ < 90) {
    const k = E('cur().k'), t = E('cur().t') || '';
    if (k === 'learn') { if (maybe(.5)) op('find', [], '(function () { const st = cur(); st.phase = "find"; st.fd = findPuzzle(st.c); return st.fd; })()'); if (maybe(.5)) op('bonus', [], 'S.stars++; session.stars++; save(); W'); }
    else if (k === 'judge') { const y = maybe(good); op('judge', [y], `judgeAnswer(${y}); W`); }
    else if (k === 'sent' || k === 'word') op('played', [k === 'sent' ? 'sents' : 'wgames'], `giveStars(1, false); S.stat.${k === 'sent' ? 'sents' : 'wgames'} = (S.stat.${k === 'sent' ? 'sents' : 'wgames'} || 0) + 1; save(); W`);
    else if (k === 'dict') {
      if (t === 'copy') op('bonus', [], 'S.stars++; session.stars++; save(); W');
      else if (t === 'pin') { op('pin', [], '(function () { const st = cur(); st.pin = pinOptions(st.ans); return st.pin; })()'); dm(op, maybe(good)); }
      else if (t === 'py' || maybe(.3)) dm(op, maybe(good));
      else { const n = E('cur().t === "wd" ? Array.from(cur().word).length : 1'), res = []; for (let i = 0; i < n; i++) res.push(maybe(good) ? 'ok' : one(['peek', 'no'])); op('drec', [res], `dictRecord(cur(), ${q(res)}); W`); }
    } else {
      const st = op('show', [], 'showStep(); __step(cur())'), right = maybe(good), wo = st.opts && !right ? st.opts.filter(o => o !== (st.ans || st.c))[0] : null; w.__now += one([900, 4000, 9000]);
      op('result', [right, wo], `(function () { const st = cur(); ${wo ? 'st.wo = ' + q(wo) + ';' : ''} result(st, ${right}); return { W: W, n: session.steps.length, combo: session.combo, msg: session.comboMsg || '', stars: session.stars, tired: !!session.tired }; })()`);
    }
    if (op('next', [], 'session.i++; if (session.mode === "level" && session.i >= session.steps.length) levelMore(); session.steps.length')) { }
  }
  op('finish', [], `(function () { const m = session.mode; finish(); const q = function (s) { return Array.from(document.querySelectorAll(s)).map(function (x) { return x.textContent; }); };
    return m === 'level' ? { W: W, say: session.say } : { W: W, say: session.say, title: q('.fint')[0], stars: session.stars, lit: q('.litc'), par: q('.qc')[0] || '', prize: session.prize ? session.prize.id : '' }; })()`);
}

for (let i = 0; i < N; i++) run();
fs.closeSync(out); console.log('存档', N, '份，一共', nops, '步 →', OUT);
