/* ========== 听写（会写的字） ==========
   一年级上册：拼音听写（手写在四线三格 / 拼一拼）+ 单字听写；
   一年级下册起：单字 → 词语（按难度）。写在 pad 的田字格上，写完叠上正确答案对一对，孩子或大人判断对错。
   会写的进度单独存在 S.wr：{ 字: { l: 0-5, d: 下次听写日期, r: 写对次数, w: 写错次数 } }，和认字的 S.cards 分开。 */
const WGAP = [0, 1, 2, 4, 7, 15];
function wrOf(c) { if (!S.wr) S.wr = {}; return S.wr[c] || (S.wr[c] = { l: 0, d: '', r: 0, w: 0 }); }
function wrLv(c) { return S.wr && S.wr[c] ? S.wr[c].l : 0; }
function writeGrade(c, res) {          // res: ok 写对 · peek 偷看后写对 · no 写错
  const k = wrOf(c), t = today();
  if (res === 'ok') { k.r++; k.l = Math.min(5, k.l + 1); k.d = addDays(t, WGAP[k.l]); }
  else if (res === 'peek') { k.r++; k.d = addDays(t, 2); }
  else { k.w++; logWrong(c, 'write'); k.l = Math.max(0, k.l - 1); k.d = addDays(t, 1); if (S.cards[c] && S.cards[c].l > 0) S.cards[c].ws = t; }   // 写错的字，明天在打陨石里辨一辨长得像的字
}
function lessonWrite(L) { return L && !L.custom && typeof WRITE_LESSONS !== 'undefined' ? (WRITE_LESSONS[L.idx] || '') : ''; }
/* 学校学到的课（含这一课）为止，所有要会写的字 */
function writableSet() { const s = {}; for (let i = 0; i <= S.progress && i < BASE_LESSONS; i++) Array.from(lessonWrite(LESSONS[i])).forEach(function (c) { s[c] = 1; }); return s; }
function dictLesson() { for (let i = Math.min(S.progress, BASE_LESSONS - 1); i >= 0; i--) if (lessonWrite(LESSONS[i])) return LESSONS[i]; return null; }
function dictPool(scope) {
  const t = today();
  if (scope === 'lesson') { const L = dictLesson(); return L ? Array.from(lessonWrite(L)) : []; }
  if (scope === 'wrong') return Object.keys(S.wr || {}).filter(function (c) { const k = S.wr[c]; return k.w > 0 && (k.l < 3 || (k.d && k.d <= t)); });
  // 这个单元：当前课所在单元学到的课；字太少就往前补
  const L0 = LESSONS[Math.min(S.progress, BASE_LESSONS - 1)], a = [];
  LESSONS.forEach(function (L) { if (!L.custom && L.book === L0.book && L.unit === L0.unit && L.idx <= S.progress) Array.from(lessonWrite(L)).forEach(function (c) { if (a.indexOf(c) < 0) a.push(c); }); });
  for (let i = S.progress; i >= 0 && a.length < 8; i--) Array.from(lessonWrite(LESSONS[i])).forEach(function (c) { if (a.indexOf(c) < 0) a.push(c); });
  // 该复习的写字也带上
  Object.keys(S.wr || {}).forEach(function (c) { const k = S.wr[c]; if (k.d && k.d <= t && a.indexOf(c) < 0) a.push(c); });
  return a;
}
function dictWrongList() { return dictPool('wrong'); }
/* 拼音听写用的字：一年级上册学到的课里、读音是一个音节的字 */
function pinyinPool() {
  const out = [];
  for (let i = 0; i <= S.progress && i < BASE_LESSONS; i++) LESSONS[i].chars.forEach(function (c) { const p = info(c).py; if (p && /^[a-zāáǎàōóǒòēéěèīíǐìūúǔùǖǘǚǜü]+$/.test(p) && out.indexOf(c) < 0) out.push(c); });
  return out;
}
function dictPeekOK() { return level() <= 1 && curGrade() <= 2; }
function dailyDictWant() { const n = !audioOn() ? 0 : (S.settings.dailyDict == null ? 2 : +S.settings.dailyDict); return n && typeof isReviewDay === 'function' && isReviewDay() ? n + 2 : n; }
/* 写字表的字在全书第几课；这个字现在要不要会写（写字表里、那一课已经学到） */
let WIDX = null;
function writeIdx(c) {
  if (!WIDX) { WIDX = {}; if (typeof WRITE_LESSONS !== 'undefined') WRITE_LESSONS.forEach(function (w, i) { Array.from(w).forEach(function (ch) { if (!(ch in WIDX)) WIDX[ch] = i; }); }); }
  return WIDX[c];
}
function mustWrite(c) { const i = writeIdx(c); return i != null && i <= Math.max(maxUnlocked(), S.progress, S.aheadMax >= 0 ? S.aheadMax : -1); }
function daysAgo(d) { if (!d) return 99; const a = d.split('-').map(Number), b = today().split('-').map(Number); return Math.round((new Date(b[0], b[1] - 1, b[2]) - new Date(a[0], a[1] - 1, a[2])) / 864e5); }
/* 每日航线第 4 站“写一写”：和“认新字”连起来——
   1. 前一两天刚认识、还没写过的写字表字（昨天学，今天写）；
   2. 写错过或到了复习日子的字；
   3. 其他已经认识的写字表字（会写程度低的先来）。
   只写已经认识的字（先会认，再会写）；今天刚学的字留到明天。一年级上册还没有能写的字时出“拼一拼”。 */
function dailyDictSteps(nw) {
  const want = dailyDictWant() - dayDone().w;   // 中途退出再进来：写过的不再写
  if (want <= 0) return [];
  const ex = {}; (nw || []).forEach(function (c) { ex[c] = 1; });
  const t = today(), L = level(), g = curGrade();
  const curL = LESSONS[Math.min(S.progress, BASE_LESSONS - 1)] || LESSONS[0], book = curL.book;
  const ws = writableSet(), steps = [];
  const ok = Object.keys(S.cards).filter(function (c) { return !ex[c] && lv(c) > 0 && mustWrite(c); });
  if (book === '1a' && (ok.length === 0 || (S.progress < 21 && want >= 2))) {
    const pp = shuffle(pinyinPool()), np = ok.length === 0 ? want : 1;
    pp.slice(0, np).forEach(function (c) { steps.push({ k: 'dict', t: 'pin', c: c, ans: info(c).py }); });
  }
  if (steps.length < want && ok.length) {
    const seen = {}, ago = {};
    ok.forEach(function (c) { ago[c] = daysAgo(S.cards[c].s); });
    const fresh = ok.filter(function (c) { const w = S.wr && S.wr[c]; return ago[c] >= 1 && ago[c] <= 3 && !(w && (w.r || w.w)); })
      .sort(function (a, b) { return ago[a] - ago[b]; });
    fresh.forEach(function (c) { seen[c] = 1; });
    const due = shuffle(ok.filter(function (c) { const k = S.wr && S.wr[c]; return !seen[c] && k && ((k.w > 0 && k.l < 3) || (k.d && k.d <= t)); }));
    due.forEach(function (c) { seen[c] = 1; });
    const rest = shuffle(ok.filter(function (c) { return !seen[c]; })).sort(function (a, b) { return wrLv(a) - wrLv(b); });
    const pool = fresh.concat(due, rest);
    const useWord = (g >= 2 && L >= 1) || L >= 2;
    pool.forEach(function (c) {
      if (steps.length >= want) return;
      let w = null;
      if (useWord) {
        const cand = info(c).words.filter(function (x) { const a = Array.from(x); return a.length >= 2 && a.length <= 3 && a.indexOf(c) >= 0 && a.every(function (ch) { return ws[ch] || ch === c || (lv(ch) > 0 && mustWrite(ch)); }); });
        if (cand.length) w = pick(cand);
      }
      const st = w ? { k: 'dict', t: 'wd', c: c, word: w } : { k: 'dict', t: 'ch', c: c };
      if (ago[c] >= 1 && ago[c] <= 3 && fresh.indexOf(c) >= 0) st.recent = ago[c];
      steps.push(st);
    });
  }
  // 今天刚认识、要会写的字：先照着写一遍（有淡淡的字形，不算听写成绩），明天再正式听写
  const cp = (nw || []).filter(function (c) { return mustWrite(c); }).slice(0, 2).map(function (c) { return { k: 'dict', t: 'copy', c: c }; });
  return cp.concat(steps);
}
function dictPlan(scope) {
  const L = level(), g = curGrade(), book = (LESSONS[Math.min(S.progress, BASE_LESSONS - 1)] || LESSONS[0]).book;
  const n = g <= 1 ? (L >= 2 ? 8 : 5) : (L >= 2 ? 10 : 8), steps = [];
  if (book === '1a' && scope !== 'wrong') {
    const pp = shuffle(pinyinPool()), np = L === 0 ? 3 : 2;
    pp.slice(0, np).forEach(function (c, i) { steps.push({ k: 'dict', t: L === 0 || i % 2 ? 'pin' : 'py', c: c, ans: info(c).py }); });
  }
  const ws = writableSet(), useWord = (g >= 2 && L >= 1) || L >= 2;
  shuffle(dictPool(scope)).forEach(function (c) {
    if (steps.length >= n) return;
    let w = null;
    if (useWord) {
      const cand = info(c).words.filter(function (x) { const a = Array.from(x); return a.length >= 2 && a.length <= 3 && a.indexOf(c) >= 0 && a.every(function (ch) { return ws[ch] || ch === c; }); });
      if (cand.length) w = pick(cand);
    }
    steps.push(w ? { k: 'dict', t: 'wd', c: c, word: w } : { k: 'dict', t: 'ch', c: c });
  });
  return steps;
}
function dictScopes() {
  const L = dictLesson(), wr = dictWrongList().length, book = (LESSONS[Math.min(S.progress, BASE_LESSONS - 1)] || LESSONS[0]).book;
  const o = [];
  if (L) o.push(['lesson', '这一课', esc(L.name) + '：' + esc(lessonWrite(L))]);
  o.push(['unit', '这个单元', book === '1a' ? '拼音和学过的字' : '这个单元要会写的字']);
  if (wr) o.push(['wrong', '写错过的字', wr + ' 个字再写一写']);
  return o;
}
function showDictPick() {
  const o = dictScopes();
  if (!Object.keys(writableSet()).length && (LESSONS[S.progress] || {}).book !== '1a') { toast('还没有要会写的字'); return; }
  modal('<h3>听写</h3><p class="muted">米迪读，你来写！写在格子里，写完和正确的字对一对。</p><div class="tkinds">' +
    o.map(function (x, i) { return '<button class="tkind' + (i === 0 ? ' cur' : '') + '" data-a="dstart" data-k="' + x[0] + '"><b>' + x[1] + '</b><small>' + x[2] + '</small></button>'; }).join('') +
    '</div><div class="row"><button class="btn ghost" data-a="mclose">下次再写</button></div>', true);
  later(function () { speak('听写！米迪读，你来写。'); }, 200);
}
/* 笔画数据（约 5MB）放在单独的 strokes.js 里，第一次听写时才加载 */
let strokesState = '';
function loadStrokes(cb) {
  if (window.MIDI_STROKES || strokesState === 'fail') return cb();
  const s = document.createElement('script'); s.src = 'strokes.js';
  s.onload = function () { strokesState = 'ok'; cb(); }; s.onerror = function () { strokesState = 'fail'; cb(); };
  document.head.appendChild(s);
}
function canAuto(word) { return typeof HanziWriter !== 'undefined' && window.MIDI_STROKES && word.every(function (ch) { return window.MIDI_STROKES[ch]; }); }
function startDict(scope) {
  loadStrokes(function () { startDict2(scope); });
}
function startDict2(scope) {
  const steps = dictPlan(scope);
  if (!steps.length) { toast('这里还没有要写的字'); return; }
  session = newSession('dict', steps); session.dscope = scope; session.dres = {}; session.dpeek = 0;
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
/* ---------- 每一题 ---------- */
const DW = {};   // 当前题的画板
function dictSay(st) {
  if (st.t === 'wd') return st.word + '。' + st.word + '。';
  if (st.t === 'py' || st.t === 'pin') return '写拼音：' + promptOf(st.c) + '。';
  return '写一写：' + promptOf(st.c) + '。';
}
const EAR_SVG = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 9a5 5 0 0110 0c0 3-3 4-3 7a3 3 0 01-6 0" fill="none" stroke="#151A4F" stroke-width="2.4" stroke-linecap="round"/><path d="M11 10a2 2 0 014 0c0 1.5-2 2-2 3.5" fill="none" stroke="#151A4F" stroke-width="2" stroke-linecap="round"/></svg>';
function showDictStep(st) {
  rocketMode('hide');
  if (st.t === 'copy') { if (canAuto([st.c])) return showCopyStep(st); st.phase = 'copy'; }
  const head = (st.t === 'copy' ? '<p class="dtag">' + ICO.pen + '今天新认识的字，照着写一写</p>' : '') + (st.recent ? '<p class="dtag">' + ICO.starW + (st.recent === 1 ? '昨天' : st.recent === 2 ? '前天' : '前几天') + '认识的字，今天会写吗？</p>' : '') + '<div class="dhead"><button class="earb small" data-a="dsay" aria-label="再听一遍">' + EAR_SVG + '</button><span>再听一遍</span>' +
    (dictPeekOK() && st.t !== 'pin' && st.t !== 'copy' && !st.phase ? '<button class="btn ghost sm dpeekb" data-a="dpeek">偷看一下</button>' : '') + '</div>';
  let area = '', acts = '', bud;
  const word = st.t === 'wd' ? Array.from(st.word) : [st.c];
  if (st.t === 'pin') {
    if (!st.pin) st.pin = pinOptions(st.ans);
    const P = st.pin;
    area = '<div class="dpin"><div class="dpshow" id="dpshow">' + esc(pinCompose(st)) + '</div>' +
      '<p class="dplab">声母</p><div class="dprow">' + P.ini.map(function (x) { return '<button class="dpb' + (st.pi === x ? ' on' : '') + '" data-a="dpi" data-v="' + esc(x) + '">' + (x || '没有') + '</button>'; }).join('') + '</div>' +
      '<p class="dplab">韵母</p><div class="dprow">' + P.fin.map(function (x) { return '<button class="dpb' + (st.pf === x ? ' on' : '') + '" data-a="dpf" data-v="' + esc(x) + '">' + esc(x) + '</button>'; }).join('') + '</div>' +
      '<p class="dplab">声调</p><div class="dprow">' + [0, 1, 2, 3, 4].map(function (t) { return '<button class="dpb tone' + (st.pt === t ? ' on' : '') + '" data-a="dpt" data-v="' + t + '">' + ['ā', 'á', 'ǎ', 'à', '轻声'][t] + '</button>'; }).join('') + '</div></div>';
    acts = st.phase === 'judged' ? '<button class="btn go big dgo" data-a="next">下一个</button>' : '<button class="btn go big dgo" data-a="dpok">拼好了</button>';
    bud = buddy('听一听，<br>拼出来！', dictSay(st));
  } else if (st.t === 'py') {
    area = '<div class="dfour" id="dfour"><canvas class="dguide"></canvas><canvas class="dink"></canvas></div>' + (st.phase ? '<p class="dans">' + esc(st.ans) + '</p>' : '');
    bud = buddy(st.phase === 'check' ? '对一对，<br>写对了吗？' : '听一听，<br>把拼音写下来！', st.phase === 'check' ? '对一对，写对了吗？' : dictSay(st));
  } else if (st.auto !== false && canAuto(word)) {
    st.auto = true;
    if (!st.cr) st.cr = word.map(function () { return { done: false, mist: 0, hint: false, res: '' }; });
    area = '<div class="dgrid auto n' + word.length + '">' + word.map(function (ch, i) { return '<div class="dcell" data-i="' + i + '"><div class="dhw" id="dhw' + i + '"></div></div>'; }).join('') + '</div>' +
      (st.phase ? '<p class="dans">' + esc(st.t === 'wd' ? st.word : st.c) + ' <small>' + esc(st.t === 'wd' ? wordPy(st.c, st.word) : info(st.c).py) + '</small></p>' : '');
    bud = buddy(st.phase === 'copy' ? '看米迪写一遍，<br>再照着写！' : st.phase === 'done' ? '写好啦！' : '听一听，<br>一笔一笔写下来！',
      st.phase === 'copy' ? '没关系，看米迪写一遍，再照着写。' : st.phase === 'done' ? '' : dictSay(st));
    acts = st.phase === 'copy' ? '<button class="btn go big dgo" data-a="next">下一个</button>'
      : st.phase === 'done' ? '' : '<button class="btn ghost big" data-a="dredo">擦掉重写</button><button class="btn ghost big" data-a="dgiveup">不会写</button>';
  } else {
    st.auto = false;
    area = '<div class="dgrid n' + word.length + '">' + word.map(function (ch, i) { return '<div class="dcell" data-i="' + i + '"><canvas class="dguide"></canvas><canvas class="dink"></canvas></div>'; }).join('') + '</div>' +
      (st.phase ? '<p class="dans">' + esc(st.t === 'wd' ? st.word : st.c) + ' <small>' + esc(st.t === 'wd' ? wordPy(st.c, st.word) : info(st.c).py) + '</small></p>' : '');
    bud = buddy(st.phase === 'check' ? '对一对，<br>写对了吗？' : st.phase === 'copy' ? '照着写一遍，<br>记住它！' : st.phase === 'mark' ? '点一下<br>写错的字' : '听一听，<br>写下来！',
      st.phase === 'check' ? '对一对，写对了吗？' : st.phase === 'copy' ? '照着写一遍，记住它。' : st.phase === 'mark' ? '点一下写错的字。' : dictSay(st));
  }
  if (st.t !== 'pin' && !st.auto) {
    if (!st.phase) acts = '<button class="btn ghost big" data-a="dclear">擦掉</button><button class="btn go big dgo" data-a="ddone">写好了</button>';
    else if (st.phase === 'check') acts = '<button class="btn ghost big" data-a="dno">写错了</button><button class="btn mint big dgo" data-a="dok">写对了</button>';
    else if (st.phase === 'mark') acts = '<button class="btn go big dgo" data-a="dmark">好了</button>';
    else acts = (st.phase === 'copy' ? '<button class="btn ghost big" data-a="dclear">擦掉</button>' : '') + '<button class="btn go big dgo" data-a="next">下一个</button>';
  }
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-dict t-' + st.t + '">' + head + area + '<div class="dact">' + acts + '</div></main><footer class="s2foot">' + bud + '</footer></div>';
  if (st.t === 'py') fourInit(st); else if (st.auto) hwInit(st, word); else if (st.t !== 'pin') cellsInit(st, word);
  if (!st.phase) later(function () { speak(session.say); }, 450);
  else later(function () { speak(session.say); }, 200);
}
/* ---------- 按笔画自动判断（Hanzi Writer 的 quiz：每写一笔就和这一笔应有的样子、顺序比对） ---------- */
function hwMake(el, ch, outline) {
  const size = Math.round(el.getBoundingClientRect().width);
  return HanziWriter.create(el, ch, {
    width: size, height: size, padding: Math.round(size * .07), showCharacter: false, showOutline: !!outline,
    strokeColor: '#151A4F', outlineColor: '#DDD5C2', highlightColor: '#FFB000', drawingColor: '#151A4F', drawingWidth: Math.max(10, Math.round(size * .05)),
    strokeAnimationSpeed: 1.1, delayBetweenStrokes: 150, renderer: 'svg',
    charDataLoader: function (c, onLoad) { onLoad(window.MIDI_STROKES[c]); }
  });
}
function hwInit(st, word) {
  DW.hw = [];
  const L = level(), hintN = L <= 1 ? 2 : 3;
  $$('.dhw').forEach(function (el, i) {
    const r = st.cr[i];
    // 已经写完的字（包括点“擦掉重写”时已经写对的那几格）直接显示出来，不用再写
    if (st.phase === 'done' || (st.phase === 'copy' && r.res !== 'no') || (!st.phase && r.done)) { const w = hwMake(el, word[i], false); w.showCharacter(); DW.hw.push(w); return; }
    const w = hwMake(el, word[i], st.phase === 'copy');
    DW.hw.push(w);
    if (st.phase === 'copy') { w.animateCharacter({ onComplete: function () { w.quiz({ leniency: 1.5, showHintAfterMisses: 1 }); } }); return; }
    w.quiz({
      leniency: L <= 1 ? 1.4 : 1.0, showHintAfterMisses: hintN, highlightOnComplete: true,
      onMistake: function (d) { r.mist++; if (d.mistakesOnStroke >= hintN) r.hint = true; if (d.mistakesOnStroke === 1) buddyMood('wow', '这一笔不对哦～<br><small>想一想笔顺</small>'); },
      onCorrectStroke: function (d) { buddyMood('happy'); const pp = d && d.drawnPath && d.drawnPath.points; if (pp) (r.pts || (r.pts = [])).push.apply(r.pts, pp); },
      onComplete: function (d) { r.done = true; r.mist = d.totalMistakes; hwCheck(); }
    });
  });
}
function hwCheck() {
  const st = cur(); if (!st || !st.cr || st.phase) return;
  if (!st.cr.every(function (r) { return r.done; })) return;
  st.cr.forEach(function (r) { r.res = (r.mist <= 1 && !r.hint && !st.peeked) ? 'ok' : 'peek'; });
  dictRecord(st, st.cr.map(function (r) { return r.res; }));
  st.phase = 'done';
  const allOk = st.cr.every(function (r) { return r.res === 'ok'; });
  const g = $('.dgrid'); if (g) { const p = fxPoint(g); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), allOk ? 2 : 1, bumpStars); }
  sfx('ok');
  const a = $('.dact'); if (a) a.innerHTML = '';
  const onlyPeek = st.peeked && st.cr.every(function (r) { return r.mist <= 1 && !r.hint; });
  const word = st.t === 'wd' ? Array.from(st.word) : [st.c];
  const pos = posWorst(word, st.cr);   // 占格和大小：挑最需要提醒的一个字
  if (pos && a) a.innerHTML = '<p class="dpos' + (pos.ok ? ' ok' : '') + '">' + (pos.ok ? ICO.check : '') + esc(pos.txt) + '</p>';
  if (pos && !pos.ok) posMark(pos);   // 在格子里画出来：虚线框是该写的地方，橙色框是孩子写的地方
  buddyMood('joy', (allOk ? esc(pick(PRAISE)) : onlyPeek ? '写对啦！<br><small>下次不偷看试试</small>' : '写出来啦！<br><small>有几笔要再练练</small>') + (pos && !pos.ok ? '<br><small>' + esc(pos.txt) + '</small>' : ''));
  speak((allOk ? pick(VOICE_PRAISE) : onlyPeek ? '写对啦！下次不偷看试试。' : '写出来啦！有几笔要再练练，过两天再写一次。') + (pos ? (pos.ok ? '' : pos.txt) : ''));
  later(next, (allOk ? 1500 : 2300) + (pos && !pos.ok ? 2800 : 0));   // 有占格提示时多留一会儿，让孩子看清框
}
function dictRedo() {
  const st = cur(); if (!st || !st.auto || st.phase) return;
  st.cr.forEach(function (r) { if (!r.done) { r.mist = 0; r.hint = false; r.pts = []; } });
  showDictStep(st);
}
function dictGiveUp() {
  const st = cur(); if (!st || !st.auto || st.phase) return;
  st.cr.forEach(function (r) { if (!r.done) r.res = 'no'; else r.res = (r.mist <= 1 && !r.hint && !st.peeked) ? 'ok' : 'peek'; });
  dictRecord(st, st.cr.map(function (r) { return r.res; }));
  sfx('no'); st.phase = 'copy'; showDictStep(st);
  speak('没关系，看米迪写一遍，再照着写。' + (st.t === 'wd' ? st.word : promptOf(st.c)));
}
function dictPeekAuto(st) {
  st.peeked = true; session.dpeek++;
  const pb = $('.dpeekb'); if (pb) pb.remove();
  (DW.hw || []).forEach(function (w) { w.showOutline(); });
  buddyMood('happy', '看清楚了吗？<br><small>马上藏起来</small>');
  later(function () { (DW.hw || []).forEach(function (w) { w.hideOutline(); }); }, 1600);
}
/* 记录每个字：ok 写对 · peek 写出来了但不熟（错笔多、看了提示或偷看） · no 不会写 */
const WRANK = { ok: 0, peek: 1, no: 2 };
function dictRecord(st, res) {
  res = res.slice();
  const word = st.t === 'wd' ? Array.from(st.word) : [st.c];
  if (session.mode === 'daily') dayDoneAdd('w');
  word.forEach(function (ch, i) {
    if (word.indexOf(ch) !== i) return;   // “妈妈”这样的叠字词只记一次，取写得差的那个
    word.forEach(function (c2, j) { if (c2 === ch && WRANK[res[j]] > WRANK[res[i]]) res[i] = res[j]; });
    writeGrade(ch, res[i]);
    if (!(ch in session.dres) || res[i] === 'no' || (res[i] === 'peek' && session.dres[ch] === 'ok')) session.dres[ch] = res[i];
  });
  session.answers++;
  if (res.every(function (x) { return x === 'ok'; })) { session.correct++; session.stars++; S.stars++; session.combo++; session.best = Math.max(session.best, session.combo); }
  else { session.combo = 0; if (res.every(function (x) { return x !== 'no'; })) { session.stars++; S.stars++; } }
  save(); updHud();
}

/* 田字格：每格一个画板。check/copy 时把正确的字画在格子里（半透明），孩子写的在上面 */
function cellsInit(st, word) {
  DW.cells = [];
  $$('.dcell').forEach(function (box, i) {
    const S0 = Math.round(box.getBoundingClientRect().width), dpr = Math.min(2, window.devicePixelRatio || 1);
    const g = box.querySelector('.dguide'), k = box.querySelector('.dink');
    [g, k].forEach(function (cv) { cv.width = S0 * dpr; cv.height = S0 * dpr; cv.style.width = cv.style.height = S0 + 'px'; });
    const gx = g.getContext('2d');
    gx.fillStyle = '#FFFDF6'; gx.fillRect(0, 0, g.width, g.height);
    gx.strokeStyle = '#F2A7A7'; gx.lineWidth = 2 * dpr; gx.setLineDash([8 * dpr, 8 * dpr]);
    gx.beginPath(); gx.moveTo(g.width / 2, 0); gx.lineTo(g.width / 2, g.height); gx.moveTo(0, g.height / 2); gx.lineTo(g.width, g.height / 2); gx.stroke(); gx.setLineDash([]);
    const font = '400 ' + Math.round(S0 * .82 * dpr) + 'px KaiTi, STKaiti, "Kaiti SC", "楷体", "AR PL UKai CN", serif';
    if (st.phase === 'check' || st.phase === 'mark' || st.phase === 'copy' || st.peeking) {
      gx.font = font; gx.textAlign = 'center'; gx.textBaseline = 'middle';
      gx.fillStyle = st.phase === 'copy' ? '#D8D2C2' : 'rgba(255,95,122,.42)';
      gx.fillText(word[i], g.width / 2, g.height * .54);
    }
    const kx = k.getContext('2d'); kx.lineCap = kx.lineJoin = 'round'; kx.strokeStyle = '#151A4F'; kx.lineWidth = S0 * .055 * dpr;
    if (st.ink && st.ink[i] && st.phase !== 'copy') { const im = new Image(); im.onload = function () { kx.drawImage(im, 0, 0, k.width, k.height); }; im.src = st.ink[i]; }
    const cell = { box: box, k: k, kx: kx, dpr: dpr, S0: S0, ch: word[i], font: font, drawn: false };
    if (st.phase === 'mark') { box.classList.add('pickable'); box.onclick = function () { box.classList.toggle('bad'); }; }
    if (!st.phase || st.phase === 'copy') padOn(cell);
    DW.cells.push(cell);
  });
}
function padOn(cell) {
  const k = cell.k; let last = null;
  function tp(e) { const r = k.getBoundingClientRect(); return [(e.clientX - r.left) * cell.dpr, (e.clientY - r.top) * cell.dpr]; }
  k.onpointerdown = function (e) { k.setPointerCapture(e.pointerId); last = tp(e); cell.kx.beginPath(); cell.kx.arc(last[0], last[1], cell.kx.lineWidth / 2, 0, 7); cell.kx.fillStyle = cell.kx.strokeStyle; cell.kx.fill(); cell.drawn = true; };
  k.onpointermove = function (e) { if (!last) return; const p = tp(e); cell.kx.beginPath(); cell.kx.moveTo(last[0], last[1]); cell.kx.lineTo(p[0], p[1]); cell.kx.stroke(); last = p; };
  k.onpointerup = k.onpointercancel = function () { last = null; };
}
/* 四线三格：拼音写在中间格，b d 的竖顶到上格，g y 的尾巴伸到下格 */
function fourInit(st) {
  const box = $('#dfour'); if (!box) return;
  const r = box.getBoundingClientRect(), W0 = Math.round(r.width), H0 = Math.round(r.height), dpr = Math.min(2, window.devicePixelRatio || 1);
  const g = box.querySelector('.dguide'), k = box.querySelector('.dink');
  [g, k].forEach(function (cv) { cv.width = W0 * dpr; cv.height = H0 * dpr; cv.style.width = W0 + 'px'; cv.style.height = H0 + 'px'; });
  const gx = g.getContext('2d'), lines = [.18, .41, .64, .87].map(function (f) { return f * g.height; });
  gx.fillStyle = '#FFFDF6'; gx.fillRect(0, 0, g.width, g.height);
  lines.forEach(function (y, i) { gx.strokeStyle = i === 2 ? '#E57373' : '#9FB8E8'; gx.lineWidth = 2 * dpr; gx.beginPath(); gx.moveTo(0, y); gx.lineTo(g.width, y); gx.stroke(); });
  if (st.phase || st.peeking) {
    const mid = lines[2] - lines[1];
    gx.font = '500 ' + Math.round(mid * 1.9) + 'px "Avenir Next","Helvetica Neue",Arial,sans-serif';
    gx.textAlign = 'center'; gx.textBaseline = 'alphabetic'; gx.fillStyle = 'rgba(255,95,122,.45)';
    gx.fillText(st.ans, g.width / 2, lines[2]);
  }
  const kx = k.getContext('2d'); kx.lineCap = kx.lineJoin = 'round'; kx.strokeStyle = '#151A4F'; kx.lineWidth = (lines[2] - lines[1]) * .14;
  if (st.ink && st.ink[0]) { const im = new Image(); im.onload = function () { kx.drawImage(im, 0, 0, k.width, k.height); }; im.src = st.ink[0]; }
  const cell = { k: k, kx: kx, dpr: dpr, drawn: false };
  if (!st.phase) padOn(cell);
  DW.cells = [cell];
}
function dictInk() { return (DW.cells || []).map(function (c) { try { return c.k.toDataURL('image/png'); } catch (e) { return ''; } }); }
/* 粗略检查：孩子的笔迹盖住了多少正确的字（只用来提醒“再仔细对一对”，对错还是人来判断） */
function dictRough() {
  let worst = 1;
  (DW.cells || []).forEach(function (cell) {
    if (!cell.ch) return;
    const m = document.createElement('canvas'); m.width = cell.k.width; m.height = cell.k.height;
    const mx = m.getContext('2d'); mx.font = cell.font; mx.textAlign = 'center'; mx.textBaseline = 'middle'; mx.fillStyle = '#000'; mx.fillText(cell.ch, m.width / 2, m.height * .54);
    const md = mx.getImageData(0, 0, m.width, m.height).data, kd = cell.kx.getImageData(0, 0, m.width, m.height).data;
    const st = Math.max(3, Math.round(4 * cell.dpr)), r0 = Math.round(m.width * .06);
    let tot = 0, hit = 0;
    for (let y = 0; y < m.height; y += st) for (let x = 0; x < m.width; x += st) {
      if (md[(y * m.width + x) * 4 + 3] < 128) continue; tot++;
      let h = false;
      for (let dy = -r0; dy <= r0 && !h; dy += r0) for (let dx = -r0; dx <= r0 && !h; dx += r0) {
        const xx = x + dx, yy = y + dy; if (xx < 0 || yy < 0 || xx >= m.width || yy >= m.height) continue;
        if (kd[(yy * m.width + xx) * 4 + 3] > 0) h = true;
      }
      if (h) hit++;
    }
    worst = Math.min(worst, tot ? hit / tot : 1);
  });
  return worst;
}
function dictDone() {
  const st = cur(); if (!st || st.phase) return;
  if (!(DW.cells || []).some(function (c) { return c.drawn; })) { buddyMood('wow', '还没写呢～<br><small>用手指写在格子里</small>'); speak('用手指写在格子里哦。'); return; }
  st.ink = dictInk(); st.phase = 'check';
  showDictStep(st);
  if (st.t !== 'py') later(function () {
    const r = dictRough();
    if (r < .35) buddyMood('wow', '好像不太一样，<br><small>仔细对一对</small>');
  }, 120);
}
function dictPeek() {
  const st = cur(); if (!st || st.phase) return;
  if (st.auto) return dictPeekAuto(st);
  st.peeked = true; session.dpeek++;
  st.ink = dictInk(); st.peeking = true; showDictStep(st);
  buddyMood('happy', '看清楚了吗？<br><small>马上藏起来</small>');
  later(function () { st.ink = dictInk(); st.peeking = false; showDictStep(st); }, 1600);
}
function dictClear() { (DW.cells || []).forEach(function (c) { c.kx.clearRect(0, 0, c.k.width, c.k.height); c.drawn = false; }); }
function dictMark(st, ok) {
  // 记录：每个字写对/写错；偷看过的写对算“差一点”
  const word = st.t === 'wd' ? Array.from(st.word) : [st.c];
  const bad = st.bad || (ok ? [] : word.map(function (_, i) { return i; }));
  if (session.mode === 'daily') dayDoneAdd('w');
  word.forEach(function (ch, i) {
    if (st.t === 'py' || st.t === 'pin' || word.indexOf(ch) !== i) return;
    const res = word.some(function (c2, j) { return c2 === ch && bad.indexOf(j) >= 0; }) ? 'no' : st.peeked ? 'peek' : 'ok';
    writeGrade(ch, res);
    if (!(ch in session.dres) || res === 'no') session.dres[ch] = res;
  });
  if (st.t === 'py' || st.t === 'pin') session.dres['py:' + st.ans] = ok ? 'ok' : 'no';
  session.answers++;
  if (ok && !bad.length) { session.correct++; session.stars++; S.stars++; session.combo++; session.best = Math.max(session.best, session.combo); }
  else session.combo = 0;
  save(); updHud();
}
function dictOK() {
  const st = cur(); if (!st || st.phase !== 'check') return;
  dictMark(st, true); st.phase = 'judged';
  const g = $('.dgrid') || $('#dfour'); if (g) { const p = fxPoint(g); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), 2, bumpStars); }
  sfx('ok'); buddyMood('joy', esc(pick(PRAISE)) + (st.peeked ? '<br><small>下次不偷看试试！</small>' : ''));
  speak(pick(VOICE_PRAISE));
  later(next, 1500);
}
function dictNo() {
  const st = cur(); if (!st || st.phase !== 'check') return;
  if (st.t === 'wd') { st.phase = 'mark'; showDictStep(st); return; }
  dictMark(st, false); toCopy(st);
}
function dictMarkDone() {
  const st = cur(); if (!st || st.phase !== 'mark') return;
  st.bad = []; $$('.dcell').forEach(function (b, i) { if (b.classList.contains('bad')) st.bad.push(i); });
  if (!st.bad.length) { st.phase = 'check'; return dictOK(); }
  dictMark(st, false); toCopy(st);
}
function toCopy(st) {
  sfx('no');
  if (st.t === 'py') { st.phase = 'judged'; showDictStep(st); buddyMood('wow', '是“' + esc(st.ans) + '”<br><small>记住它</small>'); speak('是这样写的。' + promptOf(st.c)); return; }
  st.phase = 'copy'; st.ink = null; showDictStep(st);
  speak('没关系，照着写一遍，记住它。' + (st.t === 'wd' ? st.word : promptOf(st.c)));
}
/* ---------- 拼一拼 ---------- */
const INITIALS = ['b', 'p', 'm', 'f', 'd', 't', 'n', 'l', 'g', 'k', 'h', 'j', 'q', 'x', 'zh', 'ch', 'sh', 'r', 'z', 'c', 's', 'y', 'w'];
const FINALS = ['a', 'o', 'e', 'i', 'u', 'ü', 'ai', 'ei', 'ui', 'ao', 'ou', 'iu', 'ie', 'üe', 'er', 'an', 'en', 'in', 'un', 'ün', 'ang', 'eng', 'ing', 'ong', 'ia', 'iao', 'ian', 'iang', 'iong', 'ua', 'uo', 'uai', 'uan', 'uang', 'ue'];
function toneIdx(p) { const m = p.match(/[āáǎàōóǒòēéěèīíǐìūúǔùǖǘǚǜ]/); if (!m) return 4; for (const k in TONE_MARKS) { const j = TONE_MARKS[k].indexOf(m[0]); if (j >= 0) return j; } return 4; }
function pinOptions(ans) {
  const P = pyParts(ans), ini = [P.i], fin = [P.f];
  const near = { b: 'pdm', p: 'bqm', d: 'btn', t: 'dfl', n: 'lm', l: 'nr', g: 'kh', k: 'gh', h: 'fk', j: 'qx', q: 'jx', x: 'jsq', zh: 'zch', ch: 'czh', sh: 'sx', z: 'zhc', c: 'chs', s: 'shx', r: 'l', y: 'w', w: 'y', m: 'n', f: 'h' };
  const pool = shuffle(INITIALS.filter(function (x) { return x !== P.i; }));
  INITIALS.filter(function (x) { return (near[P.i] || '').indexOf(x) >= 0 && x !== P.i && x.length <= 2; }).forEach(function (x) { if (ini.length < 4 && ini.indexOf(x) < 0) ini.push(x); });
  pool.forEach(function (x) { if (ini.length < 4 && ini.indexOf(x) < 0) ini.push(x); });
  if (P.i === '') ini[0] = '';
  const fp = FINALS.filter(function (x) { return x !== P.f && (x[0] === P.f[0] || x.slice(-1) === P.f.slice(-1)); });
  shuffle(fp).concat(shuffle(FINALS)).forEach(function (x) { if (fin.length < 4 && fin.indexOf(x) < 0) fin.push(x); });
  return { ini: shuffle(ini), fin: shuffle(fin) };
}
function pinCompose(st) {
  const i = st.pi == null ? '' : st.pi, f = st.pf || '', t = st.pt == null ? -1 : st.pt;
  if (!f) return (i || '') + ' _';
  const b = i + f;
  return t < 0 || t === 4 ? b : withTone(b, t);
}
function pinSet(el, key) {
  const st = cur(); if (!st || st.phase) return;
  const v = el.getAttribute('data-v'); st[key] = key === 'pt' ? +v : v;
  $$('.dpb[data-a="' + el.getAttribute('data-a') + '"]').forEach(function (b) { b.classList.toggle('on', b === el); });
  const s = $('#dpshow'); if (s) s.textContent = pinCompose(st);
}
function pinOK() {
  const st = cur(); if (!st || st.phase) return;
  if (st.pf == null || st.pt == null) { buddyMood('wow', '声母、韵母、声调<br><small>都要选哦</small>'); speak('声母、韵母、声调都要选哦。'); return; }
  const got = pinCompose(st), ok = got === st.ans;
  dictMark(st, ok); st.phase = 'judged';
  const s = $('#dpshow');
  if (ok) {
    if (s) s.classList.add('win'); sfx('ok');
    const p = fxPoint(s); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), 2, bumpStars);
    buddyMood('joy', esc(pick(PRAISE))); speak(pick(VOICE_PRAISE)); later(next, 1500);
  } else {
    sfx('no'); if (s) { s.innerHTML = '<s>' + esc(got) + '</s> → ' + esc(st.ans); }
    buddyMood('wow', '是“' + esc(st.ans) + '”<br><small>我们记住它</small>'); speak('是这样拼的。' + promptOf(st.c));
    const a = $('.dact'); if (a) a.innerHTML = '<button class="btn go big dgo" data-a="next">下一个</button>';
  }
}
/* ---------- 结束：记录 ---------- */
function applyDict() {
  const res = session.dres, chars = Object.keys(res).filter(function (k) { return k.indexOf('py:') !== 0; });
  const ok = Object.keys(res).filter(function (k) { return res[k] !== 'no'; }), wrong = chars.filter(function (c) { return res[c] === 'no'; });
  const pys = Object.keys(res).filter(function (k) { return k.indexOf('py:') === 0; });
  if (!Array.isArray(S.dicts)) S.dicts = [];
  S.dicts.unshift({ d: today(), s: session.dscope, n: Object.keys(res).length, ok: ok.length, wrong: wrong.join(''), cs: chars.join(''), py: pys.length, pyok: pys.filter(function (k) { return res[k] === 'ok'; }).length, peek: session.dpeek || 0 });
  S.dicts = S.dicts.slice(0, 40);
  S.stat.dicts = (S.stat.dicts || 0) + 1;
  return { ok: chars.filter(function (c) { return res[c] !== 'no'; }), wrong: wrong };
}
function dictScopeName(s) { return { lesson: '这一课', unit: '这个单元', wrong: '写错过的字', daily: '每日航线' }[s] || '听写'; }

/* 认新字的“描一描”：写字表里要会写的字，用笔顺动画演示，再按笔顺一笔一笔描 */
function hwTrace(c) {
  const el = $('#thw'); if (!el) return false;
  const w = hwMake(el, c, true); TR.hw = w; TR.c = c; TR.done = false;
  const go = function () {
    w.quiz({ leniency: 1.5, showHintAfterMisses: 1, highlightOnComplete: true,
      onMistake: function (d) { if (d.mistakesOnStroke === 1) buddyMood('wow', '跟着笔顺描哦～<br><small>发光的是下一笔</small>'); },
      onComplete: function () {
        if (TR.done) return; TR.done = true;
        const t = $('#trace'); if (t) t.classList.add('win');
        const p = fxPoint(t); fxBoom(p.x, p.y, true); sfx('ok'); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars);
        S.stars++; if (session) session.stars++; save(); updHud();
        buddyMood('joy', '笔顺描对啦！<br>明天来写“' + esc(c) + '”！'); speak('笔顺描对啦！明天我们来写一写。');
        const n = $('.nextb.skip'); if (n) n.classList.remove('skip');
        later(next, 2400);
      } });
  };
  w.animateCharacter({ onComplete: go });
  TR.replay = function () { w.cancelQuiz(); w.hideCharacter(); w.animateCharacter({ onComplete: go }); };
  return true;
}

/* 看着写：今天新认识的字，格子里有淡淡的字形，照着一笔一笔写；不记听写成绩 */
function showCopyStep(st) {
  const c = st.c;
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-dict t-copy"><p class="dtag">' + ICO.pen + '今天新认识的字，照着写一写</p>' +
    '<div class="dhead"><button class="earb small" data-a="say" data-c="' + esc(c) + '" aria-label="再听一遍">' + EAR_SVG + '</button><span>再听一遍</span></div>' +
    '<div class="dgrid auto n1"><div class="dcell"><div class="dhw" id="dhw0"></div></div></div><div class="dact"><button class="btn ghost big" data-a="cpredo">重写</button></div></main>' +
    '<footer class="s2foot">' + buddy('照着淡淡的字，<br>一笔一笔写！', '今天认识的' + promptOf(c) + '，照着写一写。') + '<button class="nextb skip" data-a="next" aria-label="跳过"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button></footer></div>';
  later(function () { speak(session.say); }, 400);
  later(function () {
    const el = $('#dhw0'); if (!el) return;
    const w = hwMake(el, c, true); DW.hw = [w];
    w.quiz({ leniency: 1.5, showHintAfterMisses: 2, highlightOnComplete: true,
      onMistake: function (d) { if (d.mistakesOnStroke === 1) buddyMood('wow', '这一笔不对哦～<br><small>照着淡淡的字写</small>'); },
      onComplete: function () {
        if (st.done) return; st.done = true;
        const g = $('.dgrid'); if (g) { const p = fxPoint(g); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars); }
        S.stars++; session.stars++; save(); updHud(); sfx('ok');
        buddyMood('joy', '写得真好！<br><small>明天不看着写试试</small>'); speak('写得真好！明天我们不看着写，试一试。');
        const n = $('.nextb.skip'); if (n) n.classList.remove('skip');
        later(next, 2000);
      } });
  }, 60);
}

/* ---------- 占格和大小提示 ----------
   Hanzi Writer 每写对一笔会给出这一笔的坐标（和笔画数据同一个 1024 方格，y 轴向上）。
   把孩子写的所有点框起来，和这个字标准写法的中线框比：中心偏了多少、整个字大了还是小了。
   只提醒一件最要紧的事（先说大小，再说位置），差得不多就夸“写得正”。坐标看起来不对（比如这个字没有笔画数据）就不说。 */
const POS_TOL = 0.12, SIZE_SMALL = 0.72, SIZE_BIG = 1.28;
function bbox(pts) {
  let x0 = 1e9, y0 = 1e9, x1 = -1e9, y1 = -1e9;
  pts.forEach(function (p) { if (p.x < x0) x0 = p.x; if (p.x > x1) x1 = p.x; if (p.y < y0) y0 = p.y; if (p.y > y1) y1 = p.y; });
  return { x0: x0, y0: y0, x1: x1, y1: y1, w: x1 - x0, h: y1 - y0, cx: (x0 + x1) / 2, cy: (y0 + y1) / 2 };
}
function posHint(c, pts) {
  const d = window.MIDI_STROKES && MIDI_STROKES[c];
  if (!d || !d.medians || !pts || pts.length < 2) return null;
  const ref = bbox([].concat.apply([], d.medians).map(function (p) { return { x: p[0], y: p[1] }; })), me = bbox(pts);
  if (!(me.w >= 0) || me.x0 < -400 || me.x1 > 1450 || me.y0 < -600 || me.y1 > 1400) return null;
  const big = Math.max(ref.w, ref.h, 200), size = Math.max(me.w, me.h) / big;
  if (size < 0.3 || size > 3) return null;   // 差太多，多半是坐标没对上，不乱说
  const dx = (me.cx - ref.cx) / 1024, dy = (me.cy - ref.cy) / 1024;   // dy > 0：写得偏上（坐标 y 轴向上）
  if (size < SIZE_SMALL) return { k: 'small', txt: '字写小了，写大一点，把格子占满一些。', ref: ref, me: me };
  if (size > SIZE_BIG) return { k: 'big', txt: '字写大了，写小一点，别碰到格子边。', ref: ref, me: me };
  const h = Math.abs(dx) > POS_TOL ? (dx > 0 ? '往左一点' : '往右一点') : '', v = Math.abs(dy) > POS_TOL ? (dy > 0 ? '往下一点' : '往上一点') : '';
  if (h || v) return { k: 'pos', txt: '写得有点偏，' + (h && v ? h + '、' + v : h || v) + '，写在格子中间。', ref: ref, me: me };
  return { k: 'ok', ok: true, txt: '写在格子中间，大小也合适。' };
}
/* 写完后 Hanzi Writer 会把字重画成标准大小，孩子看不出自己哪里写小了、写偏了。
   在那一格上盖一层：绿色虚线框“应该在这里”（标准写法的范围），橙色框是孩子刚才写的范围，偏了再画一个箭头指过去。
   坐标换算和 Hanzi Writer 一样：格子四边留 7%，1024 方格，y 轴向上、基线在 900。 */
function posMark(h) {
  const cell = $$('.dcell')[h.i || 0]; if (!cell || !h.ref || !h.me) return;
  const f = 86 / 1024, X = function (x) { return 7 + x * f; }, Y = function (y) { return 7 + (900 - y) * f; };
  const r = h.ref, m = h.me, n = function (v) { return Math.round(v * 10) / 10; };
  const rc = [X(r.cx), Y(r.cy)], mc = [X(m.cx), Y(m.cy)];
  const arrow = h.k === 'pos' ? '<line x1="' + n(mc[0]) + '" y1="' + n(mc[1]) + '" x2="' + n(rc[0]) + '" y2="' + n(rc[1]) + '" class="pmarr" marker-end="url(#pmhead)"/>' : '';
  const old = cell.querySelector('.posmk'); if (old) old.remove();
  cell.insertAdjacentHTML('beforeend', '<svg class="posmk" viewBox="0 0 100 100" aria-hidden="true"><defs><marker id="pmhead" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="5" markerHeight="5" orient="auto"><path d="M0 0L10 5L0 10z" fill="#FF8A00"/></marker></defs>' +
    '<rect class="pmref" x="' + n(X(r.x0) - 2) + '" y="' + n(Y(r.y1) - 2) + '" width="' + n(r.w * f + 4) + '" height="' + n(r.h * f + 4) + '" rx="2"/>' +
    '<rect class="pmme" x="' + n(X(m.x0)) + '" y="' + n(Y(m.y1)) + '" width="' + n(m.w * f) + '" height="' + n(m.h * f) + '" rx="1.5"/>' + arrow +
    '<text class="pmtx" x="' + n(Math.max(4, X(r.x0) - 2)) + '" y="' + n(Math.max(6, Y(r.y1) - 4)) + '">应该在这里</text></svg>');
}
function posWorst(word, cr) {
  if (S.settings.pos === false) return null;
  let best = null;
  const rank = { small: 3, big: 3, pos: 2, ok: 1 };
  (cr || []).forEach(function (r, i) {
    const h = posHint(word[i], r.pts); if (!h) return;
    if (h.k !== 'ok') { const k = S.wr && S.wr[word[i]]; if (k) k.pos = h.k; }
    if (!best || rank[h.k] > rank[best.k]) { best = h; best.i = i; }
  });
  if (best && best.k !== 'ok') logAdd({ pos: 1 });
  return best;
}
