/* ========== 孩子看到的画面 ========== */
const app = document.getElementById('app');
const maskEl = document.getElementById('mask');
let screen = 'home', session = null, pendingOk = null, mapBook = null, toastT = 0;
const PRAISE = ['太棒了！', '打中啦！', '真厉害！', '好眼力！', '你记住了！', '完美！'];
const VOICE_PRAISE = ['太棒了', '打中啦', '真厉害', '好眼力', '你真棒'];

function stCls(c, locked) { const l = lv(c); return 'st l' + l + (locked ? ' locked' : ''); }
function starBtn(c, locked, i) {
  const b = '<button class="' + stCls(c, locked) + '" style="--dl:' + ((i || 0) % 7 * .37).toFixed(2) + 's" data-a="look" data-c="' + esc(c) + '" aria-label="' + esc(c) + ' ' + esc(info(c).py) + ' ' + STAGE[lv(c)] + '">' + esc(c) + '</button>';
  return pyShow('learn') ? '<span class="stw"><small class="pyl">' + esc(info(c).py) + '</small>' + b + '</span>' : b;
}
function stageLegend() { return '<div class="legend">' + STAGE_LV.map(function (l) { return '<div class="stw"><span class="st l' + l + '" style="--z:42px">字</span><small>' + STAGE[l] + '</small></div>'; }).join('') + '</div>'; }
function topBar(title, sub, right) {
  return '<header class="top"><div class="brand">' + LOGO + '<div><h1>' + title + '</h1>' + (sub ? '<p>' + sub + '</p>' : '') + '</div></div>' + (right || '') + '</header>';
}

/* ---------- 第一次打开：设置名字和课本进度 ---------- */
function bookSelect(id, val) { return '<select id="' + id + '">' + BOOKS.map(function (b) { return '<option value="' + b.id + '"' + (b.id === val ? ' selected' : '') + '>' + b.name + '</option>'; }).join('') + '</select>'; }
function lessonSelect(id, bid, val) {
  return '<select id="' + id + '">' + lessonsOf(bid).map(function (L) { return '<option value="' + L.idx + '"' + (L.idx === val ? ' selected' : '') + '>' + esc(L.unit + ' · ' + L.name) + '（' + L.chars.length + '字）</option>'; }).join('') + '</select>';
}
function showWelcome() {
  clearTimers(); screen = 'welcome'; engineScene('home');
  const cur = LESSONS[S.progress] || LESSONS[0];
  app.innerHTML = topBar('米迪认字', '和米迪一起，把认识的字变成星星') +
    '<main class="wrap"><div class="home"><section class="panel hero">' + mascotSVG('happy') +
    '<p class="bubble">你好呀！我是米迪，从米迪星来的小宇航员。我们一起去汉字宇宙收集星星吧！</p></section>' +
    '<section class="panel sec"><h3>请家长先设置一下</h3>' +
    '<label class="fld" for="w-name"><span>孩子的名字</span><input id="w-name" maxlength="12" placeholder="例如：小宝" autocomplete="off" value="' + esc(S.name) + '"></label>' +
    '<div class="fld"><span>学校里已经学到哪一课？</span>' + bookSelect('w-book', cur.book) + '<span id="w-lw">' + lessonSelect('w-lesson', cur.book, cur.idx) + '</span>' +
    '<small class="muted">内置统编版 2024 修订版一、二年级四册识字表，共 ' + TEXT_CHARS + ' 个字。新字只会从已经学过的课里出。</small></div>' +
    '<div class="row"><button class="btn go big" data-a="wgo">出发</button></div></section></div>' +
    (storageOK ? '' : '<p class="warn">这个浏览器不能自动保存进度。建议换用平板自带浏览器、Chrome 或 QQ 浏览器打开。</p>') + '</main>';
}
function welcomeDone() {
  S.name = $('#w-name').value.trim().slice(0, 12);
  S.progress = +$('#w-lesson').value || 0; S.onboarded = true; save();
  const q = placeQueue();
  if (q.length >= 8) {
    pendingOk = function () { startPlace(); };
    modal('<h3>先做个快速摸底吗？</h3>' + mascotSVG('wow').replace('class="midi', 'style="width:120px" class="midi') +
      '<p>学校已经学过的课里有 <b>' + q.length + '</b> 个字。孩子读，大人按“认识/不认识”，认识的直接点亮，每次 20 个，大约 2 分钟。</p>' +
      '<div class="row"><button class="btn mint" data-a="mok">现在摸底</button><button class="btn ghost" data-a="mclose">以后再说</button></div>', true);
  }
  showHome();
}

/* ---------- 太空基地（首页） ---------- */
/* ---------- 首页：今日航线（2.0） ---------- */
const ICO = {
  star: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2l2.9 6.3 6.8.7-5.1 4.6 1.5 6.7L12 16.9 5.9 20.3l1.5-6.7L2.3 9l6.8-.7z" fill="#FFD23F" stroke="#E0A800" stroke-width="1.2" stroke-linejoin="round"/></svg>',
  starW: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2l2.9 6.3 6.8.7-5.1 4.6 1.5 6.7L12 16.9 5.9 20.3l1.5-6.7L2.3 9l6.8-.7z" fill="#fff" stroke="#151A4F" stroke-width="1.4" stroke-linejoin="round"/></svg>',
  rock: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="13" r="7" fill="#8E7CC3" stroke="#C9BFF0" stroke-width="1.5"/><circle cx="9" cy="11" r="1.6" fill="#6A58A8"/><circle cx="13" cy="15" r="1.2" fill="#6A58A8"/><path d="M16 6l4-3M17 9l4-1" stroke="#FFD23F" stroke-width="2" stroke-linecap="round"/></svg>',
  mic: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="2.5" width="7" height="12" rx="3.5" fill="#3DDC97"/><path d="M5 11a7 7 0 0014 0M12 18v3.5" stroke="#3DDC97" stroke-width="2" fill="none" stroke-linecap="round"/></svg>',
  chest: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="10" width="18" height="10" rx="2" fill="#C47A2C" stroke="#FFD23F" stroke-width="1.5"/><path d="M3 10q9-8 18 0" fill="#E09A45" stroke="#FFD23F" stroke-width="1.5"/><rect x="10.5" y="11" width="3" height="4" rx="1" fill="#FFD23F"/></svg>',
  check: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="#0D3B2A" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg>',
  play: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 4.5v15l13-7.5z" fill="#fff"/></svg>',
  lock: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="10" width="14" height="10" rx="2" fill="none" stroke="currentColor" stroke-width="2"/><path d="M8 10V7a4 4 0 018 0v3" fill="none" stroke="currentColor" stroke-width="2"/></svg>',
  sky: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="6" cy="7" r="2" fill="#FFD23F"/><circle cx="17" cy="5" r="1.6" fill="#FFD23F"/><circle cx="12" cy="13" r="2.4" fill="#FFD23F"/><circle cx="19" cy="17" r="1.8" fill="#FFD23F"/><circle cx="5" cy="18" r="1.4" fill="#FFD23F"/><path d="M6 7l6 6 5-8M12 13l7 4M12 13l-7 5" stroke="#FFE9A8" stroke-width="1" opacity=".7"/></svg>',
  medal: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 2h8l-2 6h-4z" fill="#4CC9F0"/><circle cx="12" cy="15" r="6.5" fill="#FFD23F" stroke="#E0A800" stroke-width="1.4"/><path d="M12 11.5l1.1 2.3 2.5.3-1.9 1.7.5 2.5-2.2-1.3-2.2 1.3.5-2.5-1.9-1.7 2.5-.3z" fill="#fff"/></svg>'
};
function stationsHTML(state) {
  // state: 0..4 已完成的站数；当前站 = state
  const st = [['认新字', ICO.starW], ['打陨石', ICO.rock], ['读一读', ICO.mic], ['开宝箱', ICO.chest]];
  return '<div class="route" aria-label="今日航线">' +
    '<svg class="rpath" viewBox="0 0 720 300" preserveAspectRatio="none" aria-hidden="true"><path d="M70 220 C 170 100, 250 100, 290 170 S 430 270, 490 150 S 610 50, 650 90" fill="none" stroke="#3B44A0" stroke-width="10" stroke-linecap="round" stroke-dasharray="2 22"/></svg>' +
    st.map(function (x, i) {
      const cls = i < state ? 'done' : i === state ? 'now' : '';
      return '<div class="stn s' + i + ' ' + cls + '"><span class="ball">' + (i < state ? ICO.check : x[1]) + '</span><b>' + x[0] + '</b></div>';
    }).join('') +
    (state < 4 ? '<span class="rk s' + state + '" aria-hidden="true">' + ROCKET_IC + '</span>' : '') + '</div>';
}
function homeSay() { const b = $('#hsay'); if (b) speak(b.getAttribute('data-say')); }
function showHome() {
  clearTimers(); session = null;
  if (!S.onboarded) return showWelcome();
  screen = 'home'; engineScene('home');
  const p = plan(), t = today(), done = S.lastDone === t, nq = newQueue().length;
  const steps = p.nw.length * 3 + p.due.length;
  const nm = S.name ? esc(S.name) : '';
  let mood = 'happy', say, act, label, sub = '', state = 0;
  if (!done && (p.due.length || p.nw.length)) {
    say = (nm ? nm + '，' : '') + (p.nw.length ? '今天有 ' + p.nw.length + ' 颗新星星等你点亮！' : '今天有 ' + p.due.length + ' 颗星星要去救一救！');
    act = 'start'; label = '出发'; sub = '大约 ' + Math.max(2, Math.ceil(steps * 22 / 60)) + ' 分钟 · 4 站';
  } else if (!done) {
    mood = 'wow'; say = '学过的字都点亮啦！请爸爸妈妈在家长区把课本进度往后调一调。';
    act = learnedList().length ? 'free' : ''; label = '打陨石';
  } else {
    mood = 'joy'; state = 4; say = '今天的航线完成啦！' + (nm ? nm + '，' : '') + '你真棒！明天见！';
    act = learnedList().length ? 'free' : ''; label = '再玩一会'; sub = nq ? '' : '';
  }
  const nv = nextVisitor(), got = visitorsFor(S.stars), prev = got.length ? got[got.length - 1].thr : 0;
  const fpct = nv ? Math.round((S.stars - prev) / (nv.thr - prev) * 100) : 100;
  const nb = BADGES.filter(function (b) { return S.badges[b.id]; }).length;
  app.innerHTML = '<main class="h2">' +
    '<header class="h2top"><div class="me"><span class="ava">' + (nm ? esc(Array.from(S.name)[0]) : '米') + '</span><span class="spill">' + ICO.star + '<b>' + S.stars + '</b></span></div>' +
    '<button class="pbtn" data-a="parent" aria-label="家长区">' + ICO.lock + '家长</button></header>' +
    '<section class="h2hero"><button class="mascot-btn" data-a="hsay" aria-label="点米迪，再听一遍">' + mascotSVG(mood) + '</button>' +
    '<div class="h2bub" id="hsay" data-say="' + say.replace(/<[^>]+>/g, '') + '"><p>' + say + '</p><small>' + SPK + '点米迪，再听一遍</small></div></section>' +
    stationsHTML(state) +
    (act ? '<div class="h2go"><button class="gobtn" data-a="' + act + '">' + ICO.play + '<span>' + label + '</span></button>' + (sub ? '<small>' + sub + '</small>' : '') + '</div>' : '<div class="h2go"></div>') +
    (done && nq ? '<div class="h2more"><button class="btn mint" data-a="start">再学几颗新星星</button></div>' : '') +
    '<nav class="dock">' +
    '<button class="tile" data-a="map">' + ICO.sky + '<b>我的星空</b></button>' +
    '<button class="tile" data-a="friends">' + alienSVG(Math.max(0, got.length - 1)) + '<b>外星朋友</b><span class="fuel"><i style="width:' + fpct + '%"></i></span></button>' +
    '<button class="tile" data-a="badges">' + ICO.medal + '<b>奖章 ' + nb + '</b></button></nav>' +
    (storageOK ? '' : '<p class="warn">这个浏览器不能自动保存进度，关掉就没了。请家长在“家长 → 设置”里复制备份码。</p>') + '</main>';
  later(homeSay, 600);
}
function showFriends() {
  const got = visitorsFor(S.stars), nv = nextVisitor();
  modal('<h3>外星朋友</h3><div class="fgrid">' + ALIENS.map(function (a, i) {
    const ok = S.stars >= a.thr;
    return '<div class="fr' + (ok ? '' : ' no') + '">' + alienSVG(i) + '<b>' + (ok ? esc(a.name) : '？') + '</b>' + (ok ? '' : '<small>' + a.thr + ' 颗星星</small>') + '</div>';
  }).join('') + '</div>' + (nv ? '<p class="muted">再得 ' + (nv.thr - S.stars) + ' 颗星星，「' + esc(nv.name) + '」就来做客啦！</p>' : '') + '<div class="row"><button class="btn go" data-a="mclose">好的</button></div>', true);
}

/* ---------- 任务 ---------- */
function newSession(mode, steps) {
  return { mode: mode, steps: steps, i: 0, stars: 0, combo: 0, best: 0, answers: 0, correct: 0, newDone: [], grew: [], wrong: [], t0: Date.now(), startStars: S.stars, placeKnown: 0 };
}
function countdown(cb) {
  const ov = document.createElement('div'); ov.className = 'count3'; document.body.appendChild(ov);
  const seq = ['3', '2', '1', '出发！']; let i = 0;
  rocketMode('center');
  (function step() {
    if (i >= seq.length) { ov.parentNode.removeChild(ov); cb(); return; }
    ov.innerHTML = '<b>' + seq[i] + '</b>'; sfx(i < 3 ? 'beep' : 'go');
    if (i === 3) { sfx('launch'); rocketMode('launch'); fxWarp(1300, 1); }
    i++; setTimeout(step, i === 4 ? 900 : 560);
  })();
}
function startDaily() {
  const p = plan();
  if (!p.due.length && !p.nw.length) { toast('现在没有要点亮的星星'); return showHome(); }
  const steps = [];
  p.nw.forEach(function (c) { steps.push({ k: 'learn', c: c }); });
  p.nw.forEach(function (c) { steps.push({ k: 'quiz', c: c, t: audioOn() ? 'listen' : (info(c).emoji ? 'pic' : 'read'), g: false }); });
  shuffle(p.due).forEach(function (c) { steps.push({ k: 'quiz', c: c, t: pickType(c), g: true }); });
  shuffle(p.nw).forEach(function (c) { steps.push({ k: 'quiz', c: c, t: 'read', g: false, fin: true }); });
  session = newSession('daily', steps);
  primeSpeech(); ac(); screen = 'session'; app.innerHTML = '';
  countdown(function () { engineScene('session'); showStep(); });
}
function startFree() {
  const pool = shuffle(learnedList()).slice(0, 10);
  if (!pool.length) { toast('还没有点亮的星星'); return; }
  session = newSession('free', pool.map(function (c) { return { k: 'quiz', c: c, t: audioOn() ? pick(['listen', 'listen', 'read']) : pickType(c), g: false, six: true }; }));
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
function startPlace() {
  const q = placeQueue().slice(0, 20);
  if (!q.length) { toast('没有需要摸底的字'); return showHome(); }
  session = newSession('place', q.map(function (c) { return { k: 'judge', c: c }; }));
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); showStep();
}
function cur() { return session && session.steps[session.i]; }
function hud() {
  const pct = Math.round(session.i / Math.max(1, session.steps.length) * 100);
  return '<div class="hud"><button class="btn sm ghost" data-a="quit">退出</button><div class="track" aria-hidden="true"><i id="tfill" style="width:' + pct + '%"></i><span class="mk" id="tmk" style="left:' + pct + '%">' + ROCKET_IC + '</span><span class="goal">' + PLANET_IC + '</span></div>' +
    '<span class="combo" id="combo">' + (session.combo >= 2 ? '连击 ×' + session.combo : '') + '</span><span class="starc" id="scount">★ ' + session.stars + '</span></div>';
}
function updHud() {
  const pct = Math.round((session.i + 1) / Math.max(1, session.steps.length) * 100);
  const f = $('#tfill'), m = $('#tmk'), s = $('#scount'), c = $('#combo');
  if (f) f.style.width = pct + '%'; if (m) m.style.left = pct + '%';
  if (s) s.textContent = '★ ' + session.stars;
  if (c) c.textContent = session.combo >= 2 ? '连击 ×' + session.combo : '';
}
function bumpStars() { const s = $('#scount'); if (!s) return; s.classList.remove('bump'); void s.offsetWidth; s.classList.add('bump'); }
function wordsHTML(c) { const w = info(c).words; return w.length ? '<div class="words">' + w.map(function (x) { return '<button class="word" data-a="word" data-w="' + esc(x) + '">' + (S.settings.pinyin !== 'off' ? '<small>' + esc(wordPy(c, x)) + '</small>' : '') + esc(x) + '</button>'; }).join('') + '</div>' : ''; }
function extraHTML(c) {
  const x = info(c);
  return (x.emoji ? '<div class="emo" aria-hidden="true">' + esc(x.emoji) + '</div>' : '') + wordsHTML(c) +
    (x.alt && x.alt.length ? '<p class="alt">多音字：' + x.alt.map(esc).join('，') + '</p>' : '') +
    (x.story ? '<p class="story"><b>记一记：</b>' + esc(x.story) + '</p>' : '');
}
function sayBtn(c, label, huge) { return audioOn() ? '<button class="say' + (huge ? ' huge' : '') + '" data-a="say" data-c="' + esc(c) + '">' + SPK + label + '</button>' : '<p class="hint">请大人读：' + esc(promptOf(c)) + '</p>'; }
function showStep() {
  clearTimers();
  const st = cur(); if (!st) return finish();
  const c = st.c, x = info(c);
  let body = '';
  if (st.k === 'learn') {
    body = '<p class="kick">发现新星星</p><div class="lcols"><div class="col"><div class="py">' + esc(x.py) + '</div><div class="holo"><span>' + esc(c) + '</span></div></div>' +
      '<div class="col">' + sayBtn(c, '听读音', true) + extraHTML(c) + '</div></div><button class="btn go big" data-a="next">收进星图</button>';
    later(function () { sayChar(c); }, 400);
  } else if (st.k === 'judge') {
    body = '<p class="kick">快速摸底 · 第 ' + (session.i + 1) + ' / ' + session.steps.length + ' 个</p><p class="ask">这个字认识吗？</p>' + quizPy(c) + '<div class="holo"><span>' + esc(c) + '</span></div>' + wordToRead(c) +
      '<div class="judge" id="after">' + micHTML() + '<p class="hint">' + (asrOn() ? '也可以请孩子读，大人按：' : '请孩子读出来，大人按：') + '</p><div class="row center"><button class="btn mint big" data-a="jok">认识</button><button class="btn ghost big" data-a="jno">不认识</button></div></div>';
  } else {
    if (st.t === 'pic' && (!x.emoji || picDistract(c, 3).length < 1)) st.t = audioOn() ? 'listen' : 'read';
    if (st.t === 'listen' && !audioOn()) st.t = x.emoji ? 'pic' : 'read';
    if (st.t === 'read') {
      body = '<p class="kick">星际通话</p><p class="ask">' + (asrOn() ? '读给米迪听' : '读给爸爸妈妈听') + '</p>' + quizPy(c) + '<div class="holo"><span>' + esc(c) + '</span></div>' + wordToRead(c) +
        '<div id="after" class="stage" style="padding:0">' + micHTML() + '<p class="hint">' + (asrOn() ? '也可以请大人听，再按：' : '孩子读完，请大人按：') + '</p><div class="row center"><button class="btn mint big" data-a="rok">读对了</button><button class="btn ghost big" data-a="rno">还不会</button></div></div>';
    } else {
      if (!st.v) st.v = Math.random() < .5 ? 'rock' : 'ufo';
      if (!st.opts) st.opts = shuffle([c].concat(st.t === 'pic' ? picDistract(c, 3) : distract(c, st.six ? 5 : 3)));
      const rock = st.v === 'rock';
      const head = st.t === 'listen'
        ? '<p class="kick">' + (rock ? '陨石挑战' : '飞碟救援') + '</p><p class="ask">' + (rock ? '听一听，打中这个字的陨石！' : '听一听，这个字在哪个飞碟上？') + '</p>' + sayBtn(c, '再听一遍', false)
        : '<p class="kick">雷达识图</p><p class="ask">雷达发现了它，它是哪个字？</p><div class="radar" aria-hidden="true"><span>' + esc(x.emoji) + '</span></div>';
      body = head + '<div class="field' + (st.opts.length > 4 ? ' six' : '') + '">' + st.opts.map(function (o, i) {
        const op = pyShow('quiz') ? '<small class="opy">' + esc(info(o).py) + '</small>' : '';
        return rock ? '<button class="opt rock r' + (i % 4) + '" style="--d:' + (i * .41).toFixed(2) + 's" data-a="opt" data-o="' + esc(o) + '">' + op + '<b>' + esc(o) + '</b></button>'
          : '<button class="opt ufo" style="--d:' + (i * .37).toFixed(2) + 's" data-a="opt" data-o="' + esc(o) + '"><span class="dome">' + op + '<b>' + esc(o) + '</b></span><span class="saucer"><i></i><i></i><i></i></span></button>';
      }).join('') + '</div><p class="fb" id="fb" aria-live="polite"></p>' + (st.t === 'listen' ? '<button class="link" data-a="nosound">听不到声音？</button>' : '');
      if (st.t === 'listen') later(function () { sayChar(c); }, 450);
    }
  }
  app.innerHTML = hud() + '<main class="stage">' + body + '</main>';
}
function result(st, ok) {
  if (st.done) return; st.done = true;
  const k = cardOf(st.c);
  session.answers++;
  if (ok) {
    k.r++; session.correct++; session.stars++; S.stars++; session.combo++;
    session.best = Math.max(session.best, session.combo);
    if ([3, 5, 8, 12, 16, 20].indexOf(session.combo) >= 0) { session.stars++; S.stars++; session.comboMsg = '连击 ×' + session.combo + ' 多给 1 颗星'; sfx('combo'); } else session.comboMsg = '';
  } else {
    k.w++; session.combo = 0; session.comboMsg = '';
    if (session.wrong.indexOf(st.c) < 0) session.wrong.push(st.c);
  }
  if (st.g) { grade(st.c, ok); if (ok && session.grew.indexOf(st.c) < 0) session.grew.push(st.c); }
  if (st.fin && learnNew(st.c)) { session.newDone.push(st.c); session.stars++; S.stars++; }
  if (!ok && !st.r) {
    const pos = Math.min(session.steps.length, session.i + 3);
    session.steps.splice(pos, 0, { k: 'quiz', c: st.c, t: audioOn() ? 'listen' : (info(st.c).emoji ? 'pic' : 'read'), g: false, r: true });
  }
  save(); updHud();
}
function hitOpt(el, withStars, done) {
  const p = fxPoint(el);
  sfx('laser');
  fxLaser(p.x, p.y, function () {
    sfx('boom'); fxBoom(p.x, p.y); el.classList.add('hit'); rocketHappy();
    if (withStars) fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars);
    if (done) done();
  });
}
function chooseOpt(el) {
  const st = cur(); if (!st || el.classList.contains('hit')) return;
  const ok = el.getAttribute('data-o') === st.c, fb = $('#fb');
  if (st.done) { if (ok) { hitOpt(el, false); later(next, 650); } return; }
  if (ok) {
    el.classList.add('ok'); result(st, true); hitOpt(el, true); sfx('ok');
    fb.className = 'fb good'; fb.innerHTML = esc(pick(PRAISE)) + (session.comboMsg ? '<span class="cb">' + esc(session.comboMsg) + '</span>' : '');
    later(function () { speak(pick(VOICE_PRAISE)); }, 300);
    later(next, 1450);
  } else {
    el.classList.add('no'); result(st, false); sfx('no'); rocketSad();
    $$('.opt').forEach(function (b) { if (b.getAttribute('data-o') === st.c) b.classList.add('ok', 'show'); });
    const x = info(st.c);
    fb.className = 'fb soft'; fb.textContent = '差一点！是“' + st.c + '”' + (x.py ? '（' + x.py + '）' : '') + '，点它发射激光';
    later(function () { sayChar(st.c); }, 500);
  }
}
/* 麦克风按钮 */
const MIC = '<svg class="ic" viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="2.5" width="7" height="12" rx="3.5" fill="currentColor"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3.5M8.5 21.5h7" stroke="currentColor" stroke-width="2" fill="none" stroke-linecap="round"/></svg>';
function quizPy(c) { return pyShow('quiz') ? '<div class="py">' + esc(info(c).py) + '</div>' : ''; }
function wordToRead(c) {
  const w = readWord(c);
  if (!asrOn() || !w) return '';
  const hl = Array.from(w).map(function (ch) { return ch === c ? '<em>' + esc(ch) + '</em>' : esc(ch); }).join('');
  return '<div class="rw"><small>按麦克风，大声读这个词：</small><b>' + hl + '</b>' + (pyShow('quiz') ? '<i>' + esc(wordPy(c, w)) + '</i>' : '') + '</div>';
}
const WAVE = '<span class="wave" aria-hidden="true">' + '<i></i>'.repeat(9) + '</span>';
function micInner(label) { return '<span class="mico">' + MIC + '</span>' + WAVE + '<span id="micl">' + label + '</span>'; }
function micHTML() { return asrOn() ? '<div class="micwrap"><span class="halo" aria-hidden="true"></span><button class="mic" id="mic" data-a="mic">' + micInner('按一下，大声读') + '</button></div><p class="asr" id="asrmsg" aria-live="polite"></p>' : ''; }
/* 语音动效：录音时声波跟着音量跳，米迪在想时变成跳动的小点 */
const VOICE = { lv: 0, last: 0, raf: 0, t0: 0 };
window.asrLevel = function (v) { v = +v || 0; VOICE.lv = Math.max(VOICE.lv * 0.6, v); VOICE.last = performance.now(); };
function voiceLoop() {
  const m = $('#mic');
  if (!m || !m.classList.contains('listen')) { VOICE.raf = 0; return; }
  const now = performance.now(), t = (now - VOICE.t0) / 1000;
  const live = now - VOICE.last < 400;
  const lv = live ? VOICE.lv : 0.18 + 0.08 * Math.sin(t * 3);   // 没有音量数据时（系统识别）做个呼吸效果
  VOICE.lv *= 0.88;
  const bars = m.querySelectorAll('.wave i');
  for (let i = 0; i < bars.length; i++) {
    const mid = 1 - Math.abs(i - (bars.length - 1) / 2) / ((bars.length + 1) / 2);   // 中间高、两边低
    const wob = 0.55 + 0.45 * Math.sin(t * (7 + i * 1.3) + i * 1.7);
    bars[i].style.transform = 'scaleY(' + (0.16 + Math.min(1, lv * 1.35) * (0.35 + 0.65 * mid) * wob).toFixed(3) + ')';
  }
  const w = m.parentNode; if (w && w.classList.contains('micwrap')) w.style.setProperty('--lv', Math.min(1, lv * 1.4).toFixed(3));
  m.style.transform = 'scale(' + (1 + Math.min(1, lv) * 0.06).toFixed(3) + ')';
  VOICE.raf = requestAnimationFrame(voiceLoop);
}
function setMic(state) {
  const m = $('#mic'), l = $('#micl'); if (!m) return;
  m.classList.toggle('on', state === 'listening' || state === 'processing' || state === 'loading');
  m.classList.toggle('listen', state === 'listening');
  m.classList.toggle('think', state === 'processing' || state === 'loading');
  const w = m.parentNode; if (w && w.classList.contains('micwrap')) { w.classList.toggle('live', state === 'listening'); if (state !== 'listening') w.style.setProperty('--lv', 0); }
  if (state !== 'listening') m.querySelectorAll('.wave i').forEach(function (b) { b.style.transform = ''; });
  m.style.transform = '';
  if (state === 'listening' && !VOICE.raf) { VOICE.t0 = performance.now(); VOICE.lv = 0; VOICE.raf = requestAnimationFrame(voiceLoop); }
  l.textContent = state === 'loading' ? '米迪在准备耳朵…' : state === 'listening' ? '米迪在听，请读…' : state === 'processing' ? '米迪在想…' : '按一下，大声读';
}
function asrMsg(t, good) { const e = $('#asrmsg'); if (e) { e.textContent = t; e.className = 'asr' + (good ? ' good' : ''); } }
function micTap() {
  const st = cur(); if (!st || st.done) return;
  const m = $('#mic');
  if (m && m.classList.contains('on')) { asrStop(); setMic('idle'); return; }
  setMic('listening'); asrMsg('');
  asrStart(function (ev) {
    if (cur() !== st || st.done) return;
    if (ev.state === 'listening' || ev.state === 'processing' || ev.state === 'loading') { setMic(ev.state); return; }
    setMic('idle');
    if (ev.state === 'result') {
      const r = asrMatch(st.c, ev.texts);
      if (r.ok) { if (st.k === 'judge') { asrMsg('米迪听到了：' + r.heard, true); judgeAnswer(true); } else readAnswer(true, r.heard); }
      else { sfx('no'); asrMsg(r.heard ? '米迪听到的是“' + r.heard + '”，好像不太对。再读一次，或者请大人判断。' : '米迪没听清，再大声读一次吧。'); }
    } else asrMsg(asrErrText(ev.err));
  });
}
function readAnswer(ok, heard) {
  const st = cur(); if (!st || st.done) return;
  result(st, ok);
  const box = $('#after'), x = info(st.c), h = $('.holo');
  if (ok) {
    sfx('ok'); const p = fxPoint(h); fxBoom(p.x, p.y, true); sfx('boom'); fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars); rocketHappy();
    box.innerHTML = (heard ? '<p class="asr good">米迪听到你读了：' + esc(heard) + '</p>' : '') + '<p class="fb good">' + esc(pick(PRAISE)) + (session.comboMsg ? '<span class="cb">' + esc(session.comboMsg) + '</span>' : '') + '</p><div class="py">' + esc(x.py) + '</div>';
    later(function () { sayChar(st.c); }, 300); later(next, 1900);
  } else {
    rocketSad();
    box.innerHTML = '<p class="fb soft">没关系，我们一起记一记</p><div class="py">' + esc(x.py) + '</div>' + sayBtn(st.c, '听读音', false) + extraHTML(st.c) + '<button class="btn go big" data-a="next">下一个</button>';
    later(function () { sayChar(st.c); }, 300);
  }
}
function judgeAnswer(ok) {
  const st = cur(); if (!st || st.done) return; st.done = true;
  const k = cardOf(st.c);
  if (ok) {
    k.l = 3; k.d = addDays(today(), 1 + Math.floor(Math.random() * 6)); k.s = today(); k.r++;
    session.placeKnown++; session.stars++; S.stars++; session.newDone.push(st.c);
    const p = fxPoint($('.holo')); fxBoom(p.x, p.y); sfx('ok'); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars);
  } else { k.p = 1; sfx('click'); }
  save(); updHud(); later(next, ok ? 500 : 250);
}
function next() { clearTimers(); if (!session) return; session.i++; if (session.i < session.steps.length && session.mode !== 'place') { fxWarp(320, .45); } showStep(); }
function endLog() {
  const secs = Math.min(1800, Math.round((Date.now() - session.t0) / 1000));
  logAdd({ a: session.answers, ok: session.correct, n: session.newDone.length, s: secs, x: 1 });
}
function quitSession() {
  if (session) { endLog(); checkBadges(); save(); }
  session = null; showHome();
}
function finish() {
  clearTimers(); screen = 'done';
  const t = today(), h = new Date().getHours();
  endLog();
  if (session.mode === 'daily') {
    session.stars += 3; S.stars += 3;
    if (S.lastDone !== t) { S.streak = (S.lastDone && diffDays(S.lastDone, t) === 1) ? S.streak + 1 : 1; S.lastDone = t; }
    S.stat.bestStreak = Math.max(S.stat.bestStreak, S.streak);
    if (h < 8) S.stat.early++;
  }
  if (session.mode === 'place') S.stat.place++;
  S.stat.sessions++;
  S.stat.bestCombo = Math.max(S.stat.bestCombo, session.best);
  if (session.mode !== 'place' && session.answers >= 10 && session.correct === session.answers) S.stat.perfect++;
  const badges = checkBadges();
  save();
  const newVis = visitorsFor(S.stars).slice(visitorsFor(session.startStars).length);
  const grew = session.grew.filter(function (c) { return session.newDone.indexOf(c) < 0; });
  function minis(list) { return '<div class="minis">' + list.map(function (c) { return '<span class="mini">' + (pyShow('learn') ? '<small>' + esc(info(c).py) + '</small>' : '') + esc(c) + '</span>'; }).join('') + '</div>'; }
  engineScene('done'); fxConfetti(); sfx('win');
  const title = session.mode === 'place' ? '摸底完成！' : session.mode === 'daily' ? '任务完成！' : '挑战完成！';
  const more = session.mode === 'place' && placeQueue().length ? '<button class="btn mint" data-a="place">再摸底 20 个</button>' : '';
  app.innerHTML = '<main class="stage done">' + planetSVG('planet') + '<h2>' + title + '</h2><p class="got">★ +' + session.stars + '</p>' +
    (session.mode === 'daily' ? '<p class="muted">已经连续 ' + streakNow() + ' 天完成任务</p>' : '') +
    badges.map(function (b) { return '<div class="newthing">' + medalSVG(b, true) + '<div>获得新勋章：' + esc(b.name) + '<br><small class="muted">' + esc(b.desc) + '</small></div></div>'; }).join('') +
    newVis.map(function (a) { return '<div class="newthing">' + alienSVG(ALIENS.indexOf(a)) + '<div>外星朋友「' + a.name + '」来基地做客啦！</div></div>'; }).join('') +
    (session.newDone.length ? '<div class="grp"><h3>' + (session.mode === 'place' ? '直接点亮的字' : '新点亮的星星') + '</h3>' + minis(session.newDone) + '</div>' : '') +
    (grew.length ? '<div class="grp"><h3>变亮了的星星</h3>' + minis(grew) + '</div>' : '') +
    (session.wrong.length ? '<div class="grp"><h3>还要多看看（明天还会见到它们）</h3>' + minis(session.wrong) + '</div>' : '') +
    '<div class="row center">' + more + '<button class="btn go big" data-a="home">返回基地</button></div></main>';
  session = null;
}

/* ---------- 星图 ---------- */
function showMap(bid) {
  clearTimers(); screen = 'map'; engineScene('map');
  const L0 = LESSONS[S.progress];
  mapBook = bid || mapBook || (L0 ? L0.book : '1a');
  const units = [], byUnit = {};
  lessonsOf(mapBook).forEach(function (L) { if (!byUnit[L.unit]) { byUnit[L.unit] = []; units.push(L.unit); } byUnit[L.unit].push(L); });
  let n = 0;
  app.innerHTML = topBar('我的星图', '每个字是一颗星，越熟越亮，最后变成星球', '<button class="btn sm ghost" data-a="home">返回基地</button>') +
    '<main class="wrap">' + stageLegend() + '<nav class="tabs">' + allBooks().map(function (b) { return '<button class="tab' + (b.id === mapBook ? ' on' : '') + '" data-a="mapbook" data-b="' + b.id + '">' + b.name + '</button>'; }).join('') + '</nav>' +
    units.map(function (u) {
      return '<section class="unit"><h3>' + esc(u) + '</h3>' + byUnit[u].map(function (L) {
        const open = lessonOpen(L), lit = L.chars.filter(function (c) { return lv(c) > 0; }).length;
        return '<div class="lesson' + (open ? '' : ' locked') + (L.idx === S.progress ? ' cur' : '') + '"><div class="ln"><span>' + esc(L.name) + (L.idx === S.progress ? ' · 学到这里' : '') + '</span><small>' + (open ? lit + ' / ' + L.chars.length + ' 颗点亮' : '还没学到') + '</small></div><div class="lst">' +
          L.chars.map(function (c) { return starBtn(c, !open, n++); }).join('') + '</div></div>';
      }).join('') + '</section>';
    }).join('') + '</main>';
}
/* ---------- 勋章 ---------- */
function showBadges() {
  clearTimers(); screen = 'badges'; engineScene('badges');
  app.innerHTML = topBar('我的勋章', '完成任务、坚持打卡、点亮更多星星，就能拿到勋章', '<button class="btn sm ghost" data-a="home">返回基地</button>') +
    '<main class="wrap"><div class="medals">' + BADGES.map(function (b) {
      const on = !!S.badges[b.id];
      return '<div class="panel medal' + (on ? '' : ' off') + '">' + medalSVG(b, on) + '<b>' + esc(b.name) + '</b><small>' + esc(b.desc) + (on ? '<br>' + esc(S.badges[b.id]) : '') + '</small></div>';
    }).join('') + '</div><h3 style="margin:24px 0 12px">外星朋友</h3><div class="medals">' + ALIENS.map(function (a, i) {
      const on = S.stars >= a.thr;
      return '<div class="panel medal' + (on ? '' : ' off') + '">' + (on ? alienSVG(i) : '<svg viewBox="0 0 100 100" aria-hidden="true"><circle cx="50" cy="56" r="30" fill="#2A305A"/><text x="50" y="68" text-anchor="middle" font-size="34" font-weight="900" fill="#5A6194">?</text></svg>') + '<b>' + (on ? a.name : '神秘朋友') + '</b><small>' + a.thr + ' 颗星星</small></div>';
    }).join('') + '</div></main>';
}
/* ---------- 看一个字 ---------- */
function lookModal(c) {
  const x = info(c), L = LESSONS[CH[c] ? CH[c].lesson : -1];
  modal('<div class="holo" style="--s:min(54vw,210px)"><span>' + esc(c) + '</span></div><div class="py">' + esc(x.py) + '</div>' + sayBtn(c, '听读音', false) + extraHTML(c) +
    '<p class="small muted">' + STAGE[lv(c)] + ' · 下次复习：' + nextLabel(c) + (L ? ' · ' + esc(L.bookName + ' ' + L.name) : '') + '</p><div class="row"><button class="btn ghost" data-a="mclose">关上</button></div>', true);
  later(function () { sayChar(c); }, 250);
}

/* ---------- 弹窗、提示 ---------- */
function modal(html, center) { maskEl.innerHTML = '<div class="modal' + (center ? ' center' : '') + '" role="dialog" aria-modal="true">' + html + '</div>'; maskEl.hidden = false; }
function closeModal() { maskEl.hidden = true; maskEl.innerHTML = ''; }
function confirmBox(msg, okText, fn) { pendingOk = fn; modal('<p style="font-size:19px">' + esc(msg) + '</p><div class="row"><button class="btn go" data-a="mok">' + esc(okText) + '</button><button class="btn ghost" data-a="mclose">取消</button></div>', true); }
function toast(t) { const el = $('#toast'); el.textContent = t; el.classList.add('on'); clearTimeout(toastT); toastT = setTimeout(function () { el.classList.remove('on'); }, 2400); }
