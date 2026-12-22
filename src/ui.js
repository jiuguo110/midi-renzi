/* ========== 孩子看到的画面 ========== */
const app = document.getElementById('app');
const maskEl = document.getElementById('mask');
let screen = 'home', session = null, pendingOk = null, mapBook = null, toastT = 0;
const PRAISE = ['太棒了！', '打中啦！', '真厉害！', '好眼力！', '你记住了！', '完美！'];
const VOICE_PRAISE = ['太棒了', '打中啦', '真厉害', '好眼力', '你真棒'];

function isFading(c) { const k = S.cards[c]; return !!(k && k.l > 0 && k.d && k.d <= today()); }
function canWrite(c) { const k = S.wr && S.wr[c]; return !!(k && k.r > 0 && k.l >= 1); }
function stCls(c, locked) { const l = lv(c); return 'st l' + l + (locked ? ' locked' : '') + (!locked && isFading(c) ? ' fading' : '') + (!locked && l > 0 && canWrite(c) ? ' wr' : ''); }
function starBtn(c, locked, i) {
  const b = '<button class="' + stCls(c, locked) + '" style="--dl:' + ((i || 0) % 7 * .37).toFixed(2) + 's" data-a="look" data-c="' + esc(c) + '" aria-label="' + esc(c) + ' ' + esc(info(c).py) + ' ' + STAGE[lv(c)] + '">' + esc(c) + '</button>';
  return pyShow('learn') ? '<span class="stw"><small class="pyl">' + esc(info(c).py) + '</small>' + b + '</span>' : b;
}
function stageLegend() { return '<div class="legend">' + STAGE_LV.map(function (l) { return '<div class="stw"><span class="st l' + l + '" style="--z:42px">字</span><small>' + STAGE[l] + '</small></div>'; }).join('') + '<div class="stw"><span class="st l3 wr" style="--z:42px">字</span><small>会写了</small></div></div>'; }
function topBar(title, sub, right) {
  return '<header class="top"><div class="brand">' + LOGO + '<div><h1>' + title + '</h1>' + (sub ? '<p>' + sub + '</p>' : '') + '</div></div>' + (right || '') + '</header>';
}

/* ---------- 第一次打开：设置名字和课本进度 ---------- */
function bookSelect(id, val) { return '<select id="' + id + '">' + BOOKS.map(function (b) { return '<option value="' + b.id + '"' + (b.id === val ? ' selected' : '') + '>' + b.name + '</option>'; }).join('') + '</select>'; }
function lessonSelect(id, bid, val) {
  return '<select id="' + id + '">' + lessonsOf(bid).map(function (L) { return '<option value="' + L.idx + '"' + (L.idx === val ? ' selected' : '') + '>' + esc(L.unit + ' · ' + L.name) + '（' + L.chars.length + '字）</option>'; }).join('') + '</select>';
}
/* 10 册两级切换：先选年级（一～五 / 自定义），再选上册 / 下册 */
function bookPickerHTML(curId, act, extraCls) {
  const custom = curId === 'custom', cg = custom ? 0 : (gradeOf(curId) || 1);
  const myL = LESSONS[S.progress] || LESSONS[0];
  const gTabs = gradesAvail().map(function (g) {
    const def = gradeOf(myL.book) === g ? myL.book : (g + 'a');
    return '<button class="tab' + (!custom && cg === g ? ' on' : '') + '" data-a="' + act + '" data-b="' + def + '">' + GRADE_NAMES[g] + '年级</button>';
  }).join('') + (S.custom.length ? '<button class="tab' + (custom ? ' on' : '') + '" data-a="' + act + '" data-b="custom">自定义字组</button>' : '');
  const sTabs = custom ? '' : '<div class="tabs bpick-sub">' + BOOKS.filter(function (b) { return gradeOf(b.id) === cg; }).map(function (b) {
    const lbl = b.id.slice(-1) === 'a' ? '上册' : '下册';
    return '<button class="tab' + (b.id === curId ? ' on' : '') + '" data-a="' + act + '" data-b="' + b.id + '">' + lbl + '</button>';
  }).join('') + '</div>';
  return '<div class="bpick' + (extraCls ? ' ' + extraCls : '') + '"><nav class="tabs">' + gTabs + '</nav>' + sTabs + '</div>';
}
function priorMasterHTML(bid, idx) {
  const L0 = lessonsOf(bid)[0];
  const target = idx >= 0 ? idx : (L0 ? L0.idx : 0);
  const pu = priorLessonsUnlit(target);
  if (!pu.chars.length) return '';
  const defOn = bid !== '1a';
  const sameOnly = bid === '1a';
  const rng = sameOnly ? ('前面 ' + pu.lessons.length + ' 课') : (target === (L0 ? L0.idx : 0) ? ('前面册次（' + priorRangeLabel(bid) + '）') : ('这一课之前的 ' + pu.lessons.length + ' 课'));
  return '<label class="mcheck"><input type="checkbox" id="w-master"' + (defOn ? ' checked' : '') + '><span>把' + esc(rng) + '（共 ' + pu.chars.length + ' 字）直接设为满级星球<small class="muted">算已掌握，不安排每天复习；以后想抽查可以用“小测验”</small></span></label>';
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
    '<div id="w-mw">' + priorMasterHTML(cur.book, cur.idx) + '</div>' +
    '<small class="muted">内置统编版小学语文一至五年级共十册识字表（' + TEXT_CHARS + ' 字）。新字会从你选的这一课开始出。</small></div>' +
    '<div class="row"><button class="btn go big" data-a="wgo">出发</button>' + (W.kids.length > 1 ? '<button class="btn ghost" data-a="wcancel">不添加了</button>' : '<button class="btn ghost" data-a="impf">从备份文件恢复</button><input type="file" id="bk-file" accept=".json,application/json,text/plain" class="hide">') + '</div></section></div>' +
    (storageOK ? '' : '<p class="warn">这个浏览器不能自动保存进度。建议换用平板自带浏览器、Chrome 或 QQ 浏览器打开。</p>') + '</main>';
}
function welcomeDone() {
  S.name = $('#w-name').value.trim().slice(0, 12);
  if (!S.name && W.kids.length > 1) { toast('请填孩子的名字，方便切换'); return; }
  S.progress = +$('#w-lesson').value || 0; S.onboarded = true;
  const mp = $('#w-master');
  if (mp && mp.checked) masterBefore(S.progress);
  else save();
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
  rocket2: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2c3 2 5 6 5 10l-2 4H9l-2-4c0-4 2-8 5-10z" fill="#fff" stroke="#151A4F" stroke-width="1"/><circle cx="12" cy="9" r="2.2" fill="#4CC9F0"/><path d="M9 16l-3 3 1-5M15 16l3 3-1-5" fill="#FF6B6B"/><path d="M10 16l2 5 2-5z" fill="#FFD23F"/></svg>',
  star: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2l2.9 6.3 6.8.7-5.1 4.6 1.5 6.7L12 16.9 5.9 20.3l1.5-6.7L2.3 9l6.8-.7z" fill="#FFD23F" stroke="#E0A800" stroke-width="1.2" stroke-linejoin="round"/></svg>',
  starW: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2l2.9 6.3 6.8.7-5.1 4.6 1.5 6.7L12 16.9 5.9 20.3l1.5-6.7L2.3 9l6.8-.7z" fill="#fff" stroke="#151A4F" stroke-width="1.4" stroke-linejoin="round"/></svg>',
  rock: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="13" r="7" fill="#8E7CC3" stroke="#C9BFF0" stroke-width="1.5"/><circle cx="9" cy="11" r="1.6" fill="#6A58A8"/><circle cx="13" cy="15" r="1.2" fill="#6A58A8"/><path d="M16 6l4-3M17 9l4-1" stroke="#FFD23F" stroke-width="2" stroke-linecap="round"/></svg>',
  mic: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="2.5" width="7" height="12" rx="3.5" fill="#3DDC97"/><path d="M5 11a7 7 0 0014 0M12 18v3.5" stroke="#3DDC97" stroke-width="2" fill="none" stroke-linecap="round"/></svg>',
  chest: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="10" width="18" height="10" rx="2" fill="#C47A2C" stroke="#FFD23F" stroke-width="1.5"/><path d="M3 10q9-8 18 0" fill="#E09A45" stroke="#FFD23F" stroke-width="1.5"/><rect x="10.5" y="11" width="3" height="4" rx="1" fill="#FFD23F"/></svg>',
  check: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="#0D3B2A" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg>',
  play: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 4.5v15l13-7.5z" fill="#fff"/></svg>',
  lock: '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="10" width="14" height="10" rx="2" fill="none" stroke="currentColor" stroke-width="2"/><path d="M8 10V7a4 4 0 018 0v3" fill="none" stroke="currentColor" stroke-width="2"/></svg>',
  sky: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="6" cy="7" r="2" fill="#FFD23F"/><circle cx="17" cy="5" r="1.6" fill="#FFD23F"/><circle cx="12" cy="13" r="2.4" fill="#FFD23F"/><circle cx="19" cy="17" r="1.8" fill="#FFD23F"/><circle cx="5" cy="18" r="1.4" fill="#FFD23F"/><path d="M6 7l6 6 5-8M12 13l7 4M12 13l-7 5" stroke="#FFE9A8" stroke-width="1" opacity=".7"/></svg>',
  pen: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 20l1.2-4.6L15.6 5a2 2 0 012.8 0l.6.6a2 2 0 010 2.8L8.6 18.8z" fill="#4CC9F0" stroke="#fff" stroke-width="1.2" stroke-linejoin="round"/><path d="M14 6.6l3.4 3.4" stroke="#fff" stroke-width="1.2"/><path d="M4 20l1.2-4.6 3.4 3.4z" fill="#FFD23F"/></svg>',
  quiz: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 21V3" stroke="#C9BFF0" stroke-width="2" stroke-linecap="round"/><path d="M5 4h12l-2.5 4L17 12H5z" fill="#FF8FB1" stroke="#fff" stroke-width="1.2" stroke-linejoin="round"/><circle cx="10" cy="8" r="1.6" fill="#fff"/></svg>',
  medal: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 2h8l-2 6h-4z" fill="#4CC9F0"/><circle cx="12" cy="15" r="6.5" fill="#FFD23F" stroke="#E0A800" stroke-width="1.4"/><path d="M12 11.5l1.1 2.3 2.5.3-1.9 1.7.5 2.5-2.2-1.3-2.2 1.3.5-2.5-1.9-1.7 2.5-.3z" fill="#fff"/></svg>',
  fire: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12.5 2c.7 3.8-1.4 6-3 7.8C7.6 11.8 6.5 13.7 6.5 16a5.5 5.5 0 0011 0c0-3.3-2-5.7-3.2-7.4-.2 1.6-.9 2.6-1.9 3.2.4-2.5 1.1-5.9.1-9.8z" fill="#FF7A3D"/><path d="M12 12.2c-1.5 1.5-2.5 2.6-2.5 4.3a2.5 2.5 0 005 0c0-1.6-1.1-2.8-2.5-4.3z" fill="#FFD23F"/></svg>'
};
function stationsHTML(state, five, off0) {
  // state: 0..tot 已完成的站数；当前站 = state
  const st = five
    ? [['认新字', ICO.starW], ['打陨石', ICO.rock], ['读一读', ICO.mic], ['写一写', ICO.pen], ['开宝箱', ICO.chest]]
    : [['认新字', ICO.starW], ['打陨石', ICO.rock], ['读一读', ICO.mic], ['开宝箱', ICO.chest]];
  const tot = st.length;
  const pathD = five
    ? 'M65 216 C 135 95, 185 95, 216 114 S 315 240, 367 222 S 470 105, 518 114 S 610 65, 655 78'
    : 'M70 220 C 170 100, 250 100, 290 170 S 430 270, 490 150 S 610 50, 650 90';
  return '<div class="route' + (five ? ' five' : '') + '" aria-label="今日航线">' +
    '<svg class="rpath" viewBox="0 0 720 300" preserveAspectRatio="none" aria-hidden="true"><path d="' + pathD + '" fill="none" stroke="#3B44A0" stroke-width="10" stroke-linecap="round" stroke-dasharray="2 22"/></svg>' +
    st.map(function (x, i) {
      // 今天没有新字（复习日或新字都学完了）：认新字这一站显示成“休息”，不打勾
      const off = off0 && i === 0;
      const cls = (off ? 'off' : i < state ? 'done' : i === state ? 'now' : '') + (i === tot - 1 ? ' chest-stn' : '');
      return '<div class="stn p' + i + ' ' + cls + '"><span class="ball">' + (!off && i < state ? ICO.check : x[1]) + '</span><b>' + (off ? (off0 === 'rv' ? '复习日' : '没有新字') : x[0]) + '</b></div>';
    }).join('') +
    (state < tot ? '<span class="rk p' + state + '" aria-hidden="true">' + rocketIconSVG(S && S.paint) + '</span>' : '') + '</div>';
}
function homeSay() { const b = $('#hsay'); if (b) speak(b.getAttribute('data-say')); }
function showHome() {
  clearTimers(); session = null;
  if (!S.onboarded) return showWelcome();
  if (restGate(showHome)) return;
  screen = 'home'; engineScene('home');
  const p = plan(), t = today(), done = S.lastDone === t, nq = newQueue().length;
  const dsteps = typeof dailyDictSteps === 'function' ? dailyDictSteps(p.nw) : [];
  const five = dsteps.length > 0, tot = five ? 5 : 4;
  const nm = S.name ? esc(S.name) : '';
  let mood = 'happy', say, act, label, sub = '', state = 0;
  const work = p.due.length + p.slip.length + p.weak.length;
  const graced = !done && S.lastDone && S.streak >= 2 && diffDays(S.lastDone, t) === 2 && graceOK();   // 昨天没来，用掉每周一次的“漏一天”
  if (!done && (work || p.nw.length || (p.part && dsteps.length))) {
    say = (nm ? nm + '，' : '') + (p.review ? '今天是复习日！不学新字，把学过的星星擦亮一遍。' : p.nw.length ? '今天有 ' + p.nw.length + ' 颗新星星等你点亮！' : '今天有 ' + work + ' 颗星星要去救一救！');
    if (p.part) say = (nm ? nm + '，' : '') + '刚才做完的都记住啦，我们接着飞！' + (p.nw.length ? '还有 ' + p.nw.length + ' 颗新星星。' : '');
    state = p.nw.length ? 0 : work ? 1 : 3;   // 没有新字就从“打陨石”开始；只剩写字就从“写一写”开始
    act = 'start'; label = '出发'; sub = '大约 ' + dayMinutes(p, dsteps.length) + ' 分钟 · ' + (p.review ? '复习日' : tot + ' 站');
  } else if (!done) {
    const xp = extraPlan();
    mood = 'wow';
    if (xp && xp.ahead) { say = '这一课的字都点亮啦！想不想提前去下一课探险？'; act = 'extra'; label = '提前探险'; sub = esc(xp.ahead.name) + ' · ' + xp.nw.length + ' 个新字'; }
    else { say = '学过的字都点亮啦！请爸爸妈妈在家长区把课本进度往后调一调。'; act = learnedList().length ? 'free' : ''; label = '打陨石'; }
  } else {
    mood = 'joy'; state = tot; say = '今天的航线完成啦！' + (nm ? nm + '，' : '') + '你真棒！明天见！';
    act = learnedList().length ? 'free' : ''; label = '再玩一会'; sub = nq ? '' : '';
  }
  const nv = nextVisitor(), got = visitorsFor(S.stars), prev = got.length ? got[got.length - 1].thr : 0;
  const fpct = nv ? Math.round((S.stars - prev) / (nv.thr - prev) * 100) : 100;
  const nb = BADGES.filter(function (b) { return S.badges[b.id]; }).length;
  if (graced && say) say = '昨天没来也没关系，火苗还在！' + say;
  const tiredNow = typeof tiredHome !== 'undefined' && tiredHome;   // 刚因为累了停下：米迪请孩子先休息，不催着“再玩一会”
  if (tiredNow) { tiredHome = false; mood = 'happy'; say = (nm ? nm + '，' : '') + '刚才累了吧？先休息一下，喝口水，等会儿再来' + (done ? '玩！' : '接着飞！'); if (done) act = ''; }
  const xp0 = done && !tiredNow ? extraPlan() : null, sk = streakNow();   // 累了就不再摆“还想学”“测识字量”
  app.innerHTML = '<main class="h2">' +
    '<header class="h2top"><div class="me"><button class="whob" data-a="who" aria-label="换一个小朋友">' + kidAva(S) + (W.kids.length > 1 ? '<i class="swap" aria-hidden="true">⇄</i>' : '') + '</button><button class="spill" data-a="friends" aria-label="外星朋友与宝箱装扮">' + ICO.star + '<b>' + starsLeft() + '</b></button>' +
    (sk >= 1 ? '<span class="fpill" aria-label="连续打卡 ' + sk + ' 天">' + ICO.fire + '<b>' + sk + '天</b></span>' : '') + wishPillHTML() + '</div>' +
    '<button class="pbtn' + (syncDue() ? ' dot' : '') + '" data-a="parent" aria-label="家长区">' + ICO.lock + '家长</button></header>' +
    '<section class="h2hero"><button class="mascot-btn" data-a="hsay" aria-label="点米迪，再听一遍">' + wearHat(mascotSVG(mood)) + '</button>' +
    '<div class="h2bub" id="hsay" data-say="' + say.replace(/<[^>]+>/g, '') + '"><p>' + say + '</p><small>' + SPK + '点米迪，再听一遍</small></div></section>' +
    stationsHTML(state, five, !done && !p.nw.length && work && !dayDone().n ? (p.review ? 'rv' : 'none') : '') +
    (act ? '<div class="h2go"><button class="gobtn" data-a="' + act + '">' + ICO.play + '<span>' + label + '</span></button>' + (sub ? '<small>' + sub + '</small>' : '') + '</div>' : '<div class="h2go"></div>') +
    (done && !tiredNow && (xp0 || levelDue()) ? '<div class="h2more">' + (xp0 ? '<button class="btn mint" data-a="extra">' + (xp0.ahead ? '提前探险：' + esc(xp0.ahead.name) : '还想学？再点亮 ' + xp0.nw.length + ' 颗新星星') + '</button>' : '') +
      (levelDue() ? '<button class="btn ghost lvchip" data-a="lvgo">' + ICO.rocket2 + '我认识多少字？</button>' : '') + '</div>' : '') +
    '<nav class="dock">' +
    '<button class="tile" data-a="map">' + ICO.sky + '<b>我的星空</b></button>' +
    '<button class="tile" data-a="testpick">' + ICO.quiz + '<b>小测验</b></button>' +
    '<button class="tile" data-a="dictpick">' + ICO.pen + '<b>听写</b></button>' +
    '<button class="tile" data-a="badges">' + ICO.medal + '<b>奖章 ' + nb + '</b><span class="fuel" aria-hidden="true"><i style="width:' + fpct + '%"></i></span></button></nav>' +
    (storageOK ? '' : '<p class="warn">这个浏览器不能自动保存进度，关掉就没了。请家长在“家长 → 设置”里复制备份码。</p>') + '</main>';
  window.scrollTo(0, 0); app.scrollTop = 0;
  later(homeSay, 600);
}
/* ---------- 谁在学习：切换孩子 ---------- */
function showWho() {
  modal('<h3>谁在学习？</h3><div class="whogrid">' + W.kids.map(function (k, i) {
    const r = rankOf(knownOf(k));
    return '<button class="whok' + (i === W.cur ? ' on' : '') + '" data-a="pickkid" data-i="' + i + '">' + kidAva(k, 'big') + '<b>' + esc(kidName(k)) + '</b><span class="rtag" style="--rc:' + r.c + '">' + esc(r.name) + '</span><small>' + ICO.star + starsLeft(k) + '</small></button>';
  }).join('') + '<button class="whok add" data-a="addkid">' + '<span class="ava big plus">＋</span><b>添加小朋友</b><small>需要家长</small></button></div>' +
    '<div class="row"><button class="btn ghost" data-a="mclose">关闭</button></div>', true);
}
function pickKid(el) {
  const i = +el.getAttribute('data-i'); closeModal();
  if (i === W.cur) return;
  switchKid(i); sfx('ok'); showHome(); toast('你好，' + kidName(S) + '！');
}
function newKidFlow() { addKid(); showWelcome(); }
let badgeTab = 'medals';
function wearIt(el) {
  const h = el.getAttribute('data-h'), sy = window.scrollY || 0;
  S.hat = S.hat === h ? '' : h; save();
  showBadges('friends'); window.scrollTo(0, sy);
}
function paintIt(el) {
  const p = el.getAttribute('data-p'), sy = window.scrollY || 0;
  S.paint = S.paint === p ? '' : p; save();
  if (typeof rocketPaint === 'function') rocketPaint();
  showBadges('friends'); window.scrollTo(0, sy);
}
function showFriends() {
  closeModal(); showBadges('friends');
}

/* ---------- 任务 ---------- */
function newSession(mode, steps) {
  return { mode: mode, steps: steps, i: 0, stars: 0, combo: 0, best: 0, answers: 0, correct: 0, newDone: [], grew: [], wrong: [], conquered: [], dres: {}, dpeek: 0, dscope: mode === 'daily' ? 'daily' : '', t0: Date.now(), startStars: S.stars, startKnown: knownCount(), litL0: litLessonSet(), litU0: litUnitSet(), placeKnown: 0 };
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
  if (!p.due.length && !p.nw.length && !p.slip.length && !p.weak.length && !(p.part && dailyDictSteps([]).length)) { toast('现在没有要点亮的星星'); return showHome(); }
  if (!p.part) S.dayDone = { d: today(), n: 0, r: 0, w: 0, N: p.nw.length, npd: S.settings.newPerDay };   // 今天这一趟定下几个新字，中途退出再进来不会变多
  const steps = [];
  p.nw.forEach(function (c) { const L = CH[c] && LESSONS[CH[c].lesson]; if (L && !L.custom && L.idx > maxUnlocked()) noteAhead(L); });   // 从后面的课补来的新字
  p.nw.forEach(function (c) { steps.push({ k: 'learn', c: c }); });
  p.nw.forEach(function (c) { steps.push({ k: 'quiz', c: c, t: audioOn() ? 'listen' : (info(c).emoji ? 'pic' : 'py'), g: false }); });
  let teach = 0;
  shuffle(p.due).forEach(function (c) {
    // 米迪认错了，你来教：每天最多 2 次，只用在有形近字的复习字上
    if (teach < 2 && similarOf(c) && lv(c) >= 2) { teach++; steps.push({ k: 'quiz', c: c, t: 'teach', g: true }); return; }
    steps.push({ k: 'quiz', c: c, t: pickType(c), g: true });
  });
  // 昨天听写写错的字：用长得像的字来辨一辨；复习日再把不牢的字擦亮一遍
  p.slip.forEach(function (c) { steps.push({ k: 'quiz', c: c, t: fillWords(c).length ? 'fill' : audioOn() ? 'listen' : 'py', g: false, slip: true, hard: true }); });
  p.weak.forEach(function (c) { steps.push({ k: 'quiz', c: c, t: pickType(c), g: false, weak: true }); });
  // 打陨石这一站按天轮换：拼字（把 1～2 道复习题换成拼字题型）或者词语小游戏一关（plan 里已经让出 2 道复习题的时间）
  if (p.game === 'pin') {
    // 先换要算分的复习题；没有能拼的，再换“不牢的字”（今天的新字、昨天写错要辨一辨的字不换）
    let k = 0;
    const pzc = function (want) { steps.forEach(function (s) { if (k < 2 && s.k === 'quiz' && want(s) && s.t !== 'teach' && s.t !== 'pz' && pzOK(s.c)) { s.t = 'pz'; k++; } }); };
    pzc(function (s) { return s.g; });
    pzc(function (s) { return s.weak; });
    // 复习字都拼不了：plan 已经挑好学过的、能拼的字
    if (!k) (p.pzx || []).forEach(function (c) { steps.push({ k: 'quiz', c: c, t: 'pz', g: false, weak: true }); });
  } else if (p.game === 'word') {
    const q = steps.map(function (s, i) { return s.k === 'quiz' && !s.fin ? i : -1; }).filter(function (i) { return i >= 0; });
    const at = q.length ? q[Math.min(q.length - 1, Math.floor(q.length / 2))] + 1 : steps.length;
    steps.splice(at, 0, { k: 'word', w: wordRound() });
  }
  shuffle(p.nw).forEach(function (c) { steps.push({ k: 'quiz', c: c, t: 'read', g: false, fin: true }); });
  const sst = typeof sentFor === 'function' && S.settings.sent !== false ? sentFor(p.nw) : null;   // 读一读的最后：用今天的新字读一句话
  if (sst) steps.push(sst);
  const dsteps = typeof dailyDictSteps === 'function' ? dailyDictSteps(p.nw) : [];
  dsteps.forEach(function (s) { steps.push(s); });
  if (level() >= 4 && typeof loadStrokes === 'function') loadStrokes(function () { });
  session = newSession('daily', steps);
  session.five = dsteps.length > 0;
  if (dsteps.length && typeof loadStrokes === 'function') loadStrokes(function () {});
  primeSpeech(); ac(); screen = 'session'; app.innerHTML = '';
  countdown(function () { engineScene('session'); showStep(); });
}
function startExtra() {
  const xp = extraPlan();
  if (!xp) { toast(extraLeft() ? '现在没有新星星了' : '今天学得够多啦，明天再来！'); return showHome(); }
  const steps = [];
  xp.nw.forEach(function (c) { steps.push({ k: 'learn', c: c }); });
  xp.nw.forEach(function (c) { steps.push({ k: 'quiz', c: c, t: audioOn() ? 'listen' : (info(c).emoji ? 'pic' : 'py'), g: false }); });
  shuffle(xp.nw).forEach(function (c) { steps.push({ k: 'quiz', c: c, t: 'read', g: false, fin: true }); });
  if (xp.ahead) { noteAhead(xp.ahead); save(); }
  if (xp.nw.some(function (c) { return typeof mustWrite === 'function' && mustWrite(c); })) loadStrokes(function () { });
  session = newSession('extra', steps); session.ahead = xp.ahead ? xp.ahead.name : '';
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
/* ---------- 小测验 ---------- */
function showTestPick() {
  const nL = learnedList().length, cg = curGrade();
  const opts = [['level', '我认识多少字？', '测 5 分钟，看看火箭能飞多高', true], ['learned', '学过的字', nL >= 5 ? '从你点亮的 ' + nL + ' 颗星星里抽 ' + Math.min(15, nL) + ' 个' : '先点亮 5 颗星星才能测', nL >= 5]]
    .concat(gradesAvail().map(function (g) { return ['g' + g, GRADE_NAMES[g] + '年级的字', '课本里抽 20 个' + (g === cg ? ' · 你现在学的' : g > cg ? ' · 挑战一下' : ''), true]; }));
  modal('<h3>小测验</h3><p class="muted">测一测，米迪看看你记住了多少！答错的字，米迪会让它早点再来找你。</p><div class="tkinds">' +
    opts.map(function (o) { return '<button class="tkind' + (o[0] === 'learned' || o[0] === 'level' ? ' wide' : '') + (o[0] === 'level' ? ' lvk' : '') + (o[0] === 'g' + cg ? ' cur' : '') + '" data-a="tstart" data-k="' + o[0] + '"' + (o[3] ? '' : ' disabled') + '><b>' + o[1] + '</b><small>' + o[2] + '</small></button>'; }).join('') +
    '</div><div class="row"><button class="btn ghost" data-a="mclose">下次再测</button></div>', true);
  later(function () { speak('小测验！选一个，米迪看看你记住了多少。'); }, 200);
}
/* ========== 识字量测试 ==========
   按课本 10 册分 10 档，每档抽 6 个字，听音在长得像的字里找；连续两档答对不到一半就停。
   估算：每档按答对比例扣掉蒙对的机会（4 选 1 是 25%），乘这一册的字数，加起来。 */
const LV_N = 6;
const LV_MARKS = [{ n: 50, name: '云朵' }, { n: 300, name: '月亮' }, { n: 800, name: '火星' }, { n: 1600, name: '木星' }, { n: 2900, name: '银河' }];
function lvBands() { return BOOKS.map(function (b) { return { id: b.id, name: b.name, chars: Object.keys(CH).filter(function (c) { return CH[c].book === b.id; }) }; }).filter(function (b) { return b.chars.length; }); }
function levelDue() { const H = S.levels || []; if (!H.length) return knownCount() >= 20; return diffDays(H[H.length - 1].d, today()) >= 30; }
function lvSteps(bi) {
  const B = session.lv.bands[bi];
  return shuffle(B.chars.filter(function (c) { return info(c).py; })).slice(0, LV_N).map(function (c) { return { k: 'quiz', c: c, t: audioOn() ? 'listen' : 'py', g: false, r: true, hard: true, v: 'rock', lvb: bi }; });
}
function startLevelTest() {
  const bands = lvBands();
  session = newSession('level', []);
  session.lv = { bands: bands, res: bands.map(function () { return [0, 0]; }), bi: 0, low: 0 };
  session.steps = lvSteps(0);
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
function levelMore() {
  const L = session.lv, r = L.res[L.bi];
  L.low = r[1] && r[0] / r[1] < 0.5 ? L.low + 1 : 0;
  if (L.low >= 2 || L.bi >= L.bands.length - 1) return;   // 不再加题，showStep 会走到 finish
  L.bi++;
  session.steps = session.steps.concat(lvSteps(L.bi));
}
function levelEstimate(L) {
  let n = 0;
  L.res.forEach(function (r, i) { if (!r[1]) return; const p = Math.max(0, (r[0] / r[1] - 0.25) / 0.75); n += p * L.bands[i].chars.length; });
  return Math.round(n / 10) * 10;
}
function lvRocketSVG(n) {
  // 高度尺：底部 0 字，顶部 2900 字，按开平方拉开前面的刻度
  const H = 600, y = function (v) { return 40 + (H - 80) * (1 - Math.sqrt(Math.min(v, 2900) / 2900)); };
  const marks = LV_MARKS.map(function (m) {
    const yy = y(m.n), got = n >= m.n;
    return '<g><circle cx="60" cy="' + yy.toFixed(0) + '" r="' + (got ? 15 : 12) + '" fill="' + (got ? '#FFD23F' : '#2C3488') + '" stroke="' + (got ? '#fff' : '#5A63B8') + '" stroke-width="3"/>' +
      '<text x="88" y="' + (yy + 2).toFixed(0) + '" fill="' + (got ? '#FFD23F' : '#C9CFF5') + '" font-size="24" font-weight="800">' + m.name + '</text>' +
      '<text x="88" y="' + (yy + 26).toFixed(0) + '" fill="#9AA3E0" font-size="17">' + m.n + ' 字</text></g>';
  }).join('');
  const ry = y(n);
  return '<svg class="lvsvg" viewBox="0 0 220 ' + H + '" role="img" aria-label="火箭飞到了 ' + n + ' 个字的高度">' +
    '<line x1="60" y1="40" x2="60" y2="' + (H - 40) + '" stroke="#3B44A0" stroke-width="8" stroke-linecap="round" stroke-dasharray="2 16"/>' +
    '<line x1="60" y1="' + ry.toFixed(0) + '" x2="60" y2="' + (H - 40) + '" stroke="#FFD23F" stroke-width="8" stroke-linecap="round"/>' + marks +
    '<g transform="translate(36,' + (ry - 34).toFixed(0) + ')"><path d="M24 0c11 7 16 21 16 34l-6 13H14l-6-13C8 21 13 7 24 0z" fill="#fff" stroke="#151A4F" stroke-width="2"/><circle cx="24" cy="22" r="6.5" fill="#4CC9F0" stroke="#151A4F" stroke-width="2"/><path d="M14 40l-10 10 3-16M34 40l10 10-3-16" fill="#FF6B6B"/><path d="M18 47l6 14 6-14z" fill="#FFD23F"/></g></svg>';
}
function finishLevel() {
  endLog();
  const L = session.lv, n = levelEstimate(L), H = S.levels || (S.levels = []);
  const prev = H.length ? H[H.length - 1].n : null;
  H.push({ d: today(), n: n, q: session.answers }); S.levels = H.slice(-24);
  giveStars(2); S.stat.sessions++;
  const badges = checkBadges(); save();
  const nextM = LV_MARKS.filter(function (m) { return m.n > n; })[0], gotM = LV_MARKS.filter(function (m) { return m.n <= n; }).pop();
  const mins = Math.max(1, Math.round((Date.now() - session.t0) / 60000));
  engineScene('done'); fxConfetti(); sfx('win');
  const line = gotM ? '火箭飞过了' + gotM.name + '！' : '火箭起飞啦！';
  session.say = '你大约认识' + n + '个字！' + line + (nextM ? '再认识' + (nextM.n - n) + '个字，就能飞到' + nextM.name + '。' : '') ;
  app.innerHTML = '<div class="s2 fin lvfin"><main class="s2main"><div class="lvwrap">' + lvRocketSVG(n) +
    '<div class="lvres"><div class="lvcard"><small>你大约认识</small><b>' + n + '<em>个字</em></b>' +
    (prev != null && n > prev ? '<span class="lvup">比上次多了 ' + (n - prev) + ' 个</span>' : '') + '</div>' +
    (prev != null && n - prev >= 50 ? '<button class="btn go lvcert" data-a="cert" data-k="level">' + ICO.medal + '领奖状</button>' : '') +
    '<div class="lvnote"><b>' + line + '</b>' + (nextM ? '<span>再认识 ' + (nextM.n - n) + ' 个字，就能飞到' + nextM.name + '。</span>' : '<span>你已经飞到银河啦！</span>') + '</div>' +
    '<div class="lvmini"><div><b>' + session.answers + '</b><small>这次测的字</small></div><div><b>' + mins + ' 分钟</b><small>用了多久</small></div></div>' +
    (badges.length ? '<div class="newthing">' + medalSVG(badges[0], true) + '<div>获得新奖章：' + badges.map(function (b) { return esc(b.name); }).join('、') + '</div></div>' : '') +
    '</div></div></main><footer class="s2foot">' + buddy('你认识 ' + n + ' 个字啦！<br><small>下个月再来测</small>', session.say) +
    '<button class="nextb homego" data-a="home" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="#fff"/></svg></button></footer></div>';
  later(function () { speak(session ? session.say : ''); }, 500);
}
function testType(c) {
  const t = [];
  if (audioOn()) t.push('listen', 'listen'); 
  t.push('py');
  if (asrOn()) t.push('read');
  else if (info(c).emoji && level() <= 1) t.push('pic');
  return pick(t.concat(hardTypes(c)));
}
function startTest(kind) {
  const pool = testPool(kind);
  if (pool.length < 3) { toast('字太少，还不能测'); return; }
  if (level() >= 4 && typeof loadStrokes === 'function') loadStrokes(function () { });
  session = newSession('test', pool.map(function (c) { return { k: 'quiz', c: c, t: testType(c), g: false, r: true }; }));
  session.tres = {}; session.kind = kind;
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
/* 救星星：把快熄灭（到了复习日子）的字拿来复习，最久没复习的先来，一次最多 RESCUE_N 个。
   和每天航线里的复习一样算数：答对往后排、星星重新亮起来，答错明天再来。能救的星星有限，得的星星不算进练习上限 */
const RESCUE_N = 15;
function startRescue() {
  const q = dueList().slice(0, RESCUE_N);
  if (!q.length) { toast('星星都亮着呢，不用救'); return showMap(); }
  session = newSession('rescue', shuffle(q).map(function (c) { return { k: 'quiz', c: c, t: pickType(c), g: true }; }));
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
function startFree() {
  // 快熄灭的字先来，做了就算复习过；不够 10 个再从学过的字里随便抽
  const due = {}, dq = dueList().slice(0, 10); dq.forEach(function (c) { due[c] = 1; });
  const pool = shuffle(dq.concat(shuffle(learnedList().filter(function (c) { return !due[c]; })).slice(0, 10 - dq.length)));
  if (!pool.length) { toast('还没有点亮的星星'); return; }
  if (!practiceLeft()) later(function () { toast('今天练习的星星拿满啦，还可以接着练'); }, 900);
  session = newSession('free', pool.map(function (c) { return { k: 'quiz', c: c, t: audioOn() ? pick(['listen', 'listen', 'read']) : pickType(c), g: !!due[c], six: true }; }));
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); fxWarp(600, .8); sfx('warp'); showStep();
}
function startPlace() {
  const q = placeQueue().slice(0, 20);
  if (!q.length) { toast('没有需要摸底的字'); return showHome(); }
  session = newSession('place', q.map(function (c) { return { k: 'judge', c: c }; }));
  primeSpeech(); ac(); screen = 'session'; engineScene('session'); showStep();
}
function cur() { return session && session.steps[session.i]; }
function stationOf(st) { return st.k === 'learn' ? 0 : st.k === 'dict' ? 3 : st.k === 'sent' || (st.k === 'quiz' && st.t === 'read' && st.fin) ? 2 : 1; }
function curStation() {
  if (!session || session.mode !== 'daily') return -1;
  const tot = session.five ? 5 : 4;
  const st = cur(); if (!st) return tot - 1;
  session.maxSt = Math.max(session.maxSt || 0, stationOf(st));
  return session.maxSt;
}
function markDay(stn) { S.dayProg = { d: today(), st: stn }; save(); }
function hud() {
  const sn = curStation();
  let mid;
  if (sn >= 0) {
    const five = !!session.five;
    const names = five ? ['认新字', '打陨石', '读一读', '写一写', '开宝箱'] : ['认新字', '打陨石', '读一读', '开宝箱'];
    const icons = five ? [ICO.starW, ICO.rock, ICO.mic, ICO.pen, ICO.chest] : [ICO.starW, ICO.rock, ICO.mic, ICO.chest];
    const last = names.length - 1;
    const same = session.steps.filter(function (x) { return stationOf(x) === sn; });
    const idx = Math.max(0, same.indexOf(cur()));
    mid = '<div class="s2route" aria-label="第 ' + (sn + 1) + ' 站：' + names[sn] + '">' + names.map(function (nm, i) {
      return '<span class="sb' + (i < sn ? ' done' : i === sn ? ' now' : '') + (i === last ? ' sq' : '') + '">' + (i < sn ? ICO.check : icons[i]) + '</span>' +
        (i === sn ? '<span class="dots">' + same.map(function (_, j) { return '<i class="' + (j < idx ? 'on' : j === idx ? 'cur' : '') + '"></i>'; }).join('') + '</span>' : '');
    }).join('<span class="dash"></span>') + '</div>';
  } else {
    const pct = Math.round(session.i / Math.max(1, session.steps.length) * 100);
    mid = '<div class="s2bar" aria-hidden="true"><i id="tfill" style="width:' + pct + '%"></i></div>';
  }
  return '<header class="s2top"><button class="homeb" data-a="quit" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button>' + mid +
    '<span class="s2stars">' + ICO.star + '<b id="scount">' + starsLeft() + '</b></span></header>';
}
function updHud() {
  const s = $('#scount'); if (s) s.textContent = starsLeft();
  const f = $('#tfill'); if (f) f.style.width = Math.round((session.i + 1) / Math.max(1, session.steps.length) * 100) + '%';
}
/* 米迪陪伴：左下角，气泡说提示；点米迪再说一遍 */
function buddy(text, voice, mood) {
  session.say = voice || text;
  return '<div class="buddy"><button class="bmidi" data-a="bsay" aria-label="点米迪，再听一遍">' + wearHat(mascotSVG(mood || 'happy')) + '</button><p class="bbub" id="bbub">' + text + '</p></div>';
}
function buddySay() { if (session && session.say) speak(session.say); }
function buddyMood(m, text) {
  const b = $('.bmidi'); if (b) b.innerHTML = wearHat(mascotSVG(m));
  if (text != null) { const t = $('#bbub'); if (t) t.innerHTML = text; }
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
/* 字从图画里变出来：图画 → 古人画的样子 → 现在的字 */
const MORPH = {
  '日': ['<circle cx="50" cy="50" r="24" fill="#FFD23F"/><g stroke="#FFD23F" stroke-width="6" stroke-linecap="round"><path d="M50 8v12M50 80v12M8 50h12M80 50h12M20 20l8 8M72 72l8 8M80 20l-8 8M28 72l-8 8"/></g><circle cx="42" cy="46" r="3" fill="#151A4F"/><circle cx="58" cy="46" r="3" fill="#151A4F"/><path d="M42 58q8 6 16 0" stroke="#151A4F" stroke-width="3" fill="none" stroke-linecap="round"/>', '<circle cx="50" cy="50" r="32" fill="none"/><circle cx="50" cy="50" r="5" fill="#FFD23F" stroke="none"/>', '太阳'],
  '月': ['<path d="M62 12a38 38 0 100 76 30 30 0 010-76z" fill="#FFE48A"/><circle cx="44" cy="42" r="3" fill="#C9A43A"/><circle cx="38" cy="60" r="4" fill="#C9A43A"/>', '<path d="M60 14a36 36 0 100 72 28 28 0 010-72z" fill="none"/><path d="M38 50h14"/>', '月亮'],
  '山': ['<path d="M4 88L30 36l14 22 12-40 18 32 22 38z" fill="#5EC98B"/><path d="M56 18l7 13-7 4-6-5z" fill="#fff"/>', '<path d="M14 86V46M50 86V16M86 86V46M14 86h72"/>', '大山'],
  '人': ['<circle cx="50" cy="20" r="10" fill="#FFC9A8"/><path d="M50 32v28M50 60L32 90M50 60l18 30M50 40L30 52M50 40l20 12" stroke="#FF8FB1" stroke-width="7" stroke-linecap="round" fill="none"/>', '<path d="M54 12C50 40 40 66 18 88M50 42c8 18 18 34 32 46"/>', '一个人'],
  '木': ['<rect x="44" y="50" width="12" height="40" rx="3" fill="#B5793A"/><circle cx="50" cy="36" r="26" fill="#5EC98B"/><circle cx="36" cy="44" r="14" fill="#4BB57A"/><circle cx="64" cy="44" r="14" fill="#4BB57A"/>', '<path d="M50 10v80M50 30L24 16M50 30l26-14M50 70L26 90M50 70l24 20"/>', '一棵树'],
  '水': ['<path d="M50 8C40 30 28 44 28 60a22 22 0 0044 0C72 44 60 30 50 8z" fill="#4CC9F0"/><path d="M40 60a10 10 0 0010 10" stroke="#fff" stroke-width="4" fill="none" stroke-linecap="round"/>', '<path d="M50 10c-10 16 10 30 0 46s10 24 0 34M24 30l10 10M18 60l12 6M76 30l-10 10M82 60l-12 6"/>', '流水'],
  '火': ['<path d="M50 8c10 20 30 30 30 54a30 30 0 01-60 0c0-14 8-22 14-30 2 10 6 14 10 16-2-16 0-28 6-40z" fill="#FF6B4A"/><path d="M50 50c6 8 12 14 12 24a12 12 0 01-24 0c0-8 6-14 12-24z" fill="#FFD23F"/>', '<path d="M50 14v42M50 56L26 88M50 56l24 32M26 40l8 14M74 40l-8 14"/>', '火苗'],
  '口': ['<ellipse cx="50" cy="52" rx="34" ry="24" fill="#FF8FB1"/><ellipse cx="50" cy="56" rx="24" ry="14" fill="#7A1F3D"/><ellipse cx="50" cy="64" rx="12" ry="6" fill="#FF5F8F"/>', '<path d="M22 30q28-8 56 0v40q-28 8-56 0z"/>', '张开嘴'],
  '目': ['<path d="M6 50q44-40 88 0-44 40-88 0z" fill="#fff" stroke="#151A4F" stroke-width="3"/><circle cx="50" cy="50" r="16" fill="#4CC9F0"/><circle cx="50" cy="50" r="8" fill="#151A4F"/><circle cx="55" cy="45" r="3" fill="#fff"/>', '<path d="M30 10q20-4 40 0v80q-20 4-40 0zM30 38h40M30 62h40"/>', '眼睛']
};
function morphHTML(c) {
  const m = MORPH[c]; if (!m) return '';
  return '<span class="morph" aria-hidden="true"><svg class="m1" viewBox="0 0 100 100">' + m[0] + '</svg><svg class="m2" viewBox="0 0 100 100"><g fill="none" stroke="#FFD23F" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">' + m[1] + '</g></svg><span class="mcap">' + m[2] + '</span></span>';
}
function wordCards(c) {
  const x = info(c), ws = x.words.slice(0, 3);
  if (!ws.length) return '';
  return '<div class="wcards">' + ws.map(function (w) {
    const hl = Array.from(w).map(function (ch) { return ch === c ? '<em>' + esc(ch) + '</em>' : esc(ch); }).join('');
    return '<button class="wcard" data-a="word" data-w="' + esc(w) + '">' + (S.settings.pinyin !== 'off' ? '<small>' + esc(wordPy(c, w)) + '</small>' : '') + '<b>' + hl + '</b></button>';
  }).join('') + '</div>';
}
/* ========== 字族：形旁管意思，声旁管读音（数据在 family.js，可能没有） ========== */
let FAMG = null;
function famData() { return window.MIDI_FAMILY && MIDI_FAMILY.p ? MIDI_FAMILY : null; }
function famGroups() {
  if (FAMG) return FAMG;
  const F = famData(); FAMG = {}; if (!F) return FAMG;
  Object.keys(F.p).forEach(function (c) { if (CH[c]) (FAMG[F.p[c][1]] || (FAMG[F.p[c][1]] = [])).push(c); });
  return FAMG;
}
const PY_INI = /^(zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw])/;
function pyFinal(p) { return toneless(p).replace(PY_INI, ''); }
/* 这个字所在的字族：{ ph 声旁, sem 形旁, mean 形旁的意思, all 一家人（声旁在字表里就排第一个，其余按课本先后）, alike 读音像不像 } */
function famOf(c) {
  const F = famData(); if (!F) return null;
  const G = famGroups(), pc = F.p[c], ph = pc ? pc[1] : (G[c] ? c : null);
  if (!ph || !G[ph]) return null;
  let all = G[ph].slice();
  if (CH[ph] && all.indexOf(ph) < 0) all.unshift(ph);
  all = all.filter(function (x) { return CH[x] && info(x).py; });
  const order = function (x) { return x === ph ? -1 : (CH[x].lesson == null ? 9999 : CH[x].lesson); };
  all.sort(function (a, b) { return order(a) - order(b); });
  if (all.length < 3) return null;
  // 最多 6 个：本字一定在；先留认识的，再按课本先后
  if (all.length > 6) {
    const keep = [c].concat(all.filter(function (x) { return x !== c && (x === ph || lv(x) > 0); }), all.filter(function (x) { return x !== c && x !== ph && !(lv(x) > 0); })).slice(0, 6);
    all = all.filter(function (x) { return keep.indexOf(x) >= 0; });
  }
  const phPy = info(ph).py || (F.p[c] ? '' : info(c).py), fin = phPy ? pyFinal(phPy) : '';
  const alike = fin ? all.filter(function (x) { return pyFinal(info(x).py) === fin; }).length >= Math.ceil(all.length * .6) : false;
  if (!alike) return null;   // 只显示读音真的像的字族（如 青 清 晴 请），“天 蚕 吞”这种只是长得像的不显示
  const sem = pc ? pc[0] : '';
  return { ph: ph, sem: sem, mean: sem && F.m ? (F.m[sem] || '') : '', all: all, alike: alike };
}
function famHTML(c) {
  const f = famOf(c); if (!f) return '';
  const parts = f.sem ? '<div class="fparts" aria-label="' + esc(c) + '：' + esc(f.sem) + '管意思，' + esc(f.ph) + '管读音">' +
    '<span class="fsem"><b>' + esc(f.sem) + '</b><small>' + (f.mean ? esc(f.mean) + ' · ' : '') + '管意思</small></span><i>+</i>' +
    '<span class="fph"><b>' + esc(f.ph) + '</b><small>' + (f.alike ? '管读音' : '一家人') + '</small></span></div>' : '';
  return '<div class="famw">' + parts + '<div class="frow"><span class="fname"><b>' + esc(f.ph) + '</b>字一家</span><span class="fms">' +
    f.all.map(function (x) { const st = x === c ? 'cur' : lv(x) > 0 ? 'got' : 'new'; return '<button class="fm ' + st + '" data-a="say" data-c="' + esc(x) + '" aria-label="' + esc(x) + (st === 'new' ? '，还没学' : '') + '">' + esc(x) + '</button>'; }).join('') + '</span></div></div>';
}
/* 形近字：用 core.js 的 SIMILAR 表，只挑读音不同、已经学过或在字表里的 */
function similarOf(c) {
  const o = simOf(c).filter(function (x) { return CH[x] && toneless(info(x).py) !== toneless(info(c).py); });
  if (!o.length) return '';
  const known = o.filter(function (x) { return lv(x) > 0; });
  const pool = known.length ? known : o;
  return pool[(S.stars + c.charCodeAt(0)) % pool.length];
}
/* 每天轮换的小游戏：单数天打陨石+喂外星朋友，双数天飞碟+喂外星朋友 */
function gameVariant() { const d = Math.floor(Date.now() / 864e5); return pick(d % 2 ? ['rock', 'feed'] : ['ufo', 'feed']); }
const MOUTH_ALIEN = function (open) {
  return '<svg viewBox="0 0 200 200" aria-hidden="true"><path d="M70 40L56 10M130 40l14-30" stroke="#FF8FB1" stroke-width="6" stroke-linecap="round"/><circle cx="55" cy="8" r="7" fill="#FFD23F"/><circle cx="145" cy="8" r="7" fill="#4CC9F0"/>' +
    '<ellipse cx="100" cy="112" rx="82" ry="76" fill="#FF8FB1" stroke="#fff" stroke-width="5"/><ellipse cx="70" cy="84" rx="14" ry="17" fill="#fff"/><ellipse cx="130" cy="84" rx="14" ry="17" fill="#fff"/><circle class="eye" cx="73" cy="88" r="8" fill="#151A4F"/><circle class="eye" cx="127" cy="88" r="8" fill="#151A4F"/>' +
    '<ellipse class="mouth" cx="100" cy="140" rx="40" ry="' + (open ? 30 : 6) + '" fill="#5A1838"/><ellipse cx="100" cy="156" rx="22" ry="' + (open ? 10 : 0) + '" fill="#FF5F8F"/><ellipse cx="44" cy="118" rx="10" ry="6" fill="#FF5F8F" opacity=".6"/><ellipse cx="156" cy="118" rx="10" ry="6" fill="#FF5F8F" opacity=".6"/></svg>';
};
function showStep() {
  clearTimers();
  const st = cur(); if (!st) return finish();
  session.shownAt = Date.now();
  if (st.k === 'dict') return showDictStep(st);
  if (st.k === 'sent') { const sn0 = curStation(); if (sn0 >= 0) markDay(sn0); session.shownAt = Date.now(); return showSentStep(st); }
  const c = st.c, x = info(c), sn = curStation();
  if (sn >= 0) markDay(sn);
  if (st.k === 'word') return showWordStep(st);
  if (st.k === 'quiz' && st.t === 'pz') return showPinStep(st);
  let body = '', foot = '', bud = '';
  if (st.k === 'learn') {
    rocketMode('hide');
    const mo = morphHTML(c);
    body = '<div class="lcard"><button class="bigchar' + (mo ? ' hasmorph' : '') + '" data-a="' + (mo ? 'remorph' : 'say') + '" data-c="' + esc(c) + '" aria-label="' + esc(c) + '，点一下听读音">' + mo +
      (pyShow('learn') ? '<span class="bpy">' + esc(x.py) + '</span>' : '') + '<span class="bc">' + esc(c) + '</span><span class="spk">' + SPK + '</span></button>' +
      (x.emoji && !mo ? '<div class="emo" aria-hidden="true">' + esc(x.emoji) + '</div>' : '') + (typeof mustWrite === 'function' && mustWrite(c) ? '<span class="wbadge">' + ICO.pen + '要会写</span>' : '') + '</div>' + wordCards(c) +
      (x.alt && x.alt.length ? '<p class="alt">多音字：' + x.alt.map(esc).join('，') + '</p>' : '') +
      (x.story ? '<button class="storyb" data-a="story" data-t="' + esc(x.story) + '">' + SPK + '听米迪讲这个字</button>' : '') + famHTML(c);
    const w0 = x.words[0];
    bud = MORPH[c] && st.phase !== 'trace' ? buddy('看！' + MORPH[c][2] + '<br>变成了“' + esc(c) + '”！', '看，' + MORPH[c][2] + '，变呀变，变成了' + promptOf(c) + '。')
      : buddy('“' + esc(c) + '”' + (w0 ? '，' + esc(w0) + '的' + esc(c) : '') + '！<br><small>点一点字和词，听一听</small>', promptOf(c) + '。点一点字和词，听一听。');
    foot = '<button class="nextb" data-a="lnext" aria-label="下一步"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>';
    const hwOK = typeof mustWrite === 'function' && mustWrite(c) && canAuto([c]);
    if (!st.phase && typeof mustWrite === 'function' && mustWrite(c)) loadStrokes(function () { });
    if (st.phase === 'trace' && hwOK) {
      body = '<div class="tracew"><div class="trace hwt" id="trace"><div class="dhw" id="thw"></div></div>' +
        '<div class="tbar"><button class="tbtn" data-a="say" data-c="' + esc(c) + '">' + SPK + '听一听</button><button class="tbtn" data-a="tdemo">再看一遍笔顺</button></div></div>';
      bud = buddy('看米迪写一遍，<br>再跟着笔顺描！', '这个字要会写哦。看米迪写一遍，再跟着笔顺描一描。');
      foot = '<button class="nextb skip" data-a="next" aria-label="跳过"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>';
      later(function () { speak(session.say); }, 300);
      later(function () { hwTrace(c); }, 60);
    } else if (st.phase === 'find') {
      if (!st.fd) st.fd = findPuzzle(c);
      body = '<div class="findw"><p class="findq">把“<b>' + esc(c) + '</b>”都找出来<small>还有 <span id="fleft">' + st.fd.left + '</span> 个</small></p><div class="finds">' +
        st.fd.groups.map(function (g) { return '<span class="fgrp">' + g.map(function (ch) { return '<button class="fch" data-a="fch" data-o="' + esc(ch) + '">' + esc(ch) + '</button>'; }).join('') + '</span>'; }).join('') + '</div></div>';
      bud = buddy('“' + esc(c) + '”藏在这些词里，<br>把它都找出来！', promptOf(c) + '藏在这些词里，把它都找出来！');
      foot = '<button class="nextb skip" data-a="next" aria-label="跳过"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>';
      later(function () { speak(session.say); }, 300);
    } else if (st.phase === 'trace') {
      body = '<div class="tracew"><div class="trace" id="trace"><canvas id="tguide"></canvas><canvas id="tink"></canvas></div>' +
        '<div class="tbar"><button class="tbtn" data-a="say" data-c="' + esc(c) + '">' + SPK + '听一听</button><button class="tbtn" data-a="tclear">擦掉重来</button></div>' +
        '<div class="tmeter"><i id="tmeter"></i></div></div>';
      bud = buddy('用手指描一描<br>“' + esc(c) + '”', '用手指，把' + c + '描一描。');
      foot = '<button class="nextb skip" data-a="next" aria-label="跳过"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>';
      later(function () { speak(session.say); }, 300);
      later(function () { traceInit(c); }, 30);
    } else later(function () { speak(session.say); }, 400);
  } else if (st.k === 'judge') {
    rocketMode('hide');
    body = '<p class="kick">快速摸底 · 第 ' + (session.i + 1) + ' / ' + session.steps.length + ' 个</p>' + quizPy(c) + '<div class="holo"><span>' + esc(c) + '</span></div>' + wordToRead(c) +
      '<div class="judge" id="after">' + micHTML() + '<p class="hint">' + (asrOn() ? '也可以请孩子读，大人按：' : '请孩子读出来，大人按：') + '</p><div class="row center"><button class="btn mint big" data-a="jok">认识</button><button class="btn ghost big" data-a="jno">不认识</button></div></div>';
    bud = buddy('这个字认识吗？', '这个字认识吗？');
  } else {
    if (st.t === 'pic' && (!x.emoji || picDistract(c, 3).length < 1)) st.t = audioOn() ? 'listen' : 'read';
    if (st.t === 'listen' && !audioOn()) st.t = x.emoji ? 'pic' : 'py';
    if (st.t === 'read') {
      rocketMode('hide');
      const w = readWord(c);
      const hl = w ? Array.from(w).map(function (ch) { return ch === c ? '<em>' + esc(ch) + '</em>' : esc(ch); }).join('') : '<em>' + esc(c) + '</em>';
      body = '<div class="rcard">' + (pyShow('quiz') ? '<small>' + esc(w ? wordPy(c, w) : x.py) + '</small>' : '') + '<b>' + hl + '</b></div>' +
        (asrOn() ? '<div class="rmic" id="after">' + micHTML() + '</div><div class="helpw"><button class="helpb" data-a="help">大人帮忙</button><div class="judge2" id="judge2" hidden><button class="btn mint" data-a="rok">读对了</button><button class="btn ghost" data-a="rno">还不会</button></div></div>'
          : '<div class="judge2"><button class="btn mint big" data-a="rok">读对了</button><button class="btn ghost big" data-a="rno">还不会</button></div>');
      bud = asrOn() ? buddy('按麦克风，<br>读给米迪听！', '按麦克风，读给米迪听：' + (w || c)) : buddy('读给爸爸妈妈听！', '读给爸爸妈妈听');
      later(function () { speak(session.say); }, 400);
    } else if (st.t === 'teach') {
      rocketMode('hide');
      if (!st.wrongC) st.wrongC = similarOf(c) || distract(c, 1)[0];
      body = '<div class="tcard"><span class="tchar">' + esc(c) + '</span></div>' +
        '<div class="tq" id="tq"><button class="yesb" data-a="tyes" aria-label="对">' + '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 10v10H4V10zM7 10l4-7c1.5 0 2.5 1 2 3l-1 4h6a2 2 0 012 2.3l-1.2 6A2 2 0 0116.8 20H7" fill="#fff" stroke="#0D3B2A" stroke-width="1.6" stroke-linejoin="round"/></svg><b>对</b></button>' +
        '<button class="nob" data-a="tno" aria-label="不对"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9" fill="#fff" stroke="#4A2300" stroke-width="1.6"/><path d="M8.5 9.5l7 5M15.5 9.5l-7 5" stroke="#4A2300" stroke-width="2.2" stroke-linecap="round"/></svg><b>不对</b></button></div>';
      bud = '<div class="buddy"><button class="bmidi" data-a="bsay" aria-label="点米迪，再听一遍">' + wearHat(mascotSVG('happy')).replace('<svg', '<svg data-cap="1"') + '<span class="gradcap" aria-hidden="true"><svg viewBox="0 0 60 30"><path d="M4 12L30 2l26 10-26 10z" fill="#151A4F" stroke="#FFD23F" stroke-width="2"/><path d="M50 14v10" stroke="#FFD23F" stroke-width="2"/></svg></span></button><p class="bbub" id="bbub">这个字念“' + esc(st.wrongC) + '”，<br>对不对呀？</p></div>';
      session.say = '小老师，考考你！这个字念' + promptOf(st.wrongC).split('，')[0] + '，对不对呀？';
      later(function () { speak(session.say); }, 450);
    } else if ((st.t === 'listen') && (st.v === 'feed' || (!st.v && session.mode === 'daily' && (st.v = gameVariant()) === 'feed'))) {
      rocketMode('hide');
      if (!st.opts) st.opts = shuffle([c].concat(level() >= 2 ? hardDistract(c, 3, 'listen') : distract(c, 3)));
      withConfused(st, c);
      const ci = ['#4CC9F0', '#3DDC97', '#FFD23F', '#B28DFF'];
      body = '<div class="feedw"><button class="earb small" data-a="say" data-c="' + esc(c) + '" aria-label="再听一遍"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 9a5 5 0 0110 0c0 3-3 4-3 7a3 3 0 01-6 0" fill="none" stroke="#151A4F" stroke-width="2.4" stroke-linecap="round"/><path d="M11 10a2 2 0 014 0c0 1.5-2 2-2 3.5" fill="none" stroke="#151A4F" stroke-width="2" stroke-linecap="round"/></svg></button>' +
        '<div class="feeder" id="mouth">' + MOUTH_ALIEN(true) + '</div></div>' +
        '<div class="candies">' + st.opts.map(function (o, i) { return '<button class="opt candy" style="--cc:' + ci[i % 4] + '" data-a="opt" data-o="' + esc(o) + '">' + (pyShow('quiz') ? '<small class="opy">' + esc(info(o).py) + '</small>' : '') + '<b>' + esc(o) + '</b></button>'; }).join('') + '</div>' +
        '<p class="feedtip">把字糖果拖进嘴里，或者点一下</p>';
      bud = buddy('它饿啦！<br><small>喂它吃米迪说的字</small>', '外星朋友饿啦！它想吃，' + promptOf(c));
      later(function () { speak(session.say); }, 450);
    } else {
      rocketMode('session');
      if (!st.v || st.v === 'feed') st.v = Math.random() < .5 ? 'rock' : 'ufo';
      if (st.t === 'fill' && !st.word) { const fw = fillWords(c); if (fw.length) st.word = pick(fw); else st.t = 'py'; }
      if (st.t === 'fam' && !st.opts) {
        const f = famOf(c), o = f ? f.all.filter(function (z) { return z !== c; }) : [];
        const pickO = shuffle(o.filter(function (z) { return lv(z) > 0; })).concat(shuffle(o.filter(function (z) { return !(lv(z) > 0); }))).slice(0, 3);
        if (pickO.length >= 2 && audioOn()) { st.fph = f.ph; st.opts = shuffle([c].concat(pickO)); } else st.t = 'listen';
      }
      if (st.t === 'homo' && !st.opts) { const hp = homoPlan(c); if (hp) { st.word = hp.word; st.opts = shuffle([c].concat(hp.opts)); } else st.t = fillWords(c).length ? 'fill' : 'py'; }
      if ((st.t === 'strk' || st.t === 'nth') && !st.opts) {
        const sn = strokeN(c);
        if (sn >= 3) { if (st.t === 'nth') st.k0 = 1 + Math.floor(Math.random() * (sn - 1)); const a = st.t === 'nth' ? st.k0 + 1 : sn; st.ans = String(a); st.opts = numOpts(a); }
        else st.t = toneOpts(x.py).length >= 2 ? 'tone' : 'py';
      }
      if (st.t === 'fill' && !st.word) { const fw = fillWords(c); if (fw.length) st.word = pick(fw); else st.t = 'py'; }
      if (st.t === 'tone' && !st.opts) { const to = toneOpts(x.py); if (to.length >= 2) { st.ans = x.py; st.opts = shuffle([x.py].concat(shuffle(to).slice(0, 3))); } else st.t = 'py'; }
      if (st.t === 'poly' && !st.opts) {
        const pl = polyList(c);
        if (pl.length > 1) { const it = pick(pl); st.ans = it.py; st.word = it.w; const o = pl.map(function (z) { return z.py; }).filter(function (v, i, a) { return a.indexOf(v) === i; }); shuffle(toneOpts(it.py)).forEach(function (v) { if (o.length < 4 && o.indexOf(v) < 0) o.push(v); }); st.opts = shuffle(o.slice(0, 4)); }
        else st.t = 'py';
      }
      if (!st.opts && st.t === 'fill') st.opts = shuffle([c].concat(fillDistract(c, st.word, st.six ? 5 : 3)));
      if (!st.opts) st.opts = shuffle([c].concat(st.t === 'pic' ? picDistract(c, 3) : (level() >= 2 || st.hard) ? hardDistract(c, st.six ? 5 : 3, st.t) : distract(c, st.six ? 5 : 3)));
      if (st.t !== 'pic') withConfused(st, c);
      const rock = st.v === 'rock', pyo = st.t === 'tone' || st.t === 'poly' || st.t === 'strk' || st.t === 'nth';
      const hlw = function (w, blank) { return Array.from(w).map(function (ch) { return ch === c ? (blank ? '<span class="blank">？</span>' : '<em>' + esc(ch) + '</em>') : esc(ch); }).join(''); };
      const head = st.t === 'fill' ? '<div class="fillq"><span class="fw">' + hlw(st.word, true) + '</span></div>'
        : st.t === 'homo' ? '<div class="fillq homoq"><span class="fw">' + hlw(st.word, true) + '</span><small>' + esc(wordPy(c, st.word)) + '</small></div>'
        : st.t === 'fam' ? '<p class="ftag"><b>' + esc(st.fph) + '</b>字一家</p><div class="earw"><button class="earb" data-a="say" data-c="' + esc(c) + '" aria-label="再听一遍"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 9a5 5 0 0110 0c0 3-3 4-3 7a3 3 0 01-6 0" fill="none" stroke="#151A4F" stroke-width="2.4" stroke-linecap="round"/><path d="M11 10a2 2 0 014 0c0 1.5-2 2-2 3.5" fill="none" stroke="#151A4F" stroke-width="2" stroke-linecap="round"/></svg></button><span>再听一遍</span></div>'
        : st.t === 'strk' ? '<div class="holo tq2"><span>' + esc(c) + '</span></div>'
        : st.t === 'nth' ? '<div class="nthq">' + nthSVG(c, st.k0) + '</div>'
        : st.t === 'tone' ? '<div class="holo tq2"><span>' + esc(c) + '</span></div>'
        : st.t === 'poly' ? '<div class="fillq polyq"><span class="fw">' + hlw(st.word, false) + '</span></div>'
        : st.t === 'listen'
        ? '<div class="earw"><button class="earb" data-a="say" data-c="' + esc(c) + '" aria-label="再听一遍"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M8 9a5 5 0 0110 0c0 3-3 4-3 7a3 3 0 01-6 0" fill="none" stroke="#151A4F" stroke-width="2.4" stroke-linecap="round"/><path d="M11 10a2 2 0 014 0c0 1.5-2 2-2 3.5" fill="none" stroke="#151A4F" stroke-width="2" stroke-linecap="round"/></svg></button><span>再听一遍</span></div>'
        : st.t === 'py' ? '<div class="pyq">' + esc(x.py) + '</div>'
        : '<div class="radar" aria-hidden="true"><span>' + esc(x.emoji) + '</span></div>';
      body = head + '<div class="field2' + (st.opts.length > 4 ? ' six' : '') + '">' + st.opts.map(function (o, i) {
        const op = pyShow('quiz') && st.t !== 'py' && !pyo ? '<small class="opy">' + esc(info(o).py) + '</small>' : '';
        return rock ? '<button class="opt rock r' + (i % 4) + '" style="--d:' + (i * .41).toFixed(2) + 's" data-a="opt" data-o="' + esc(o) + '">' + op + '<b>' + esc(o) + '</b></button>'
          : '<button class="opt ufo" style="--d:' + (i * .37).toFixed(2) + 's" data-a="opt" data-o="' + esc(o) + '"><span class="dome">' + op + '<b>' + esc(o) + '</b></span><span class="saucer"><i></i><i></i><i></i></span></button>';
      }).join('') + '</div>' + (st.t === 'listen' ? '<button class="link" data-a="nosound">听不到声音？</button>' : '');
      const Q = { listen: [rock ? '哪块陨石是它？' : '它在哪个飞碟上？', '找一找，' + promptOf(c)], py: ['看拼音，<br>找出这个字！', '看拼音，找出这个字！'],
        fill: ['这个词缺了一个字，<br>是哪个？', '这个词缺了一个字，是哪个？看仔细，长得像的字很多哦！'],
        tone: ['这个字念什么？<br><small>看清声调</small>', '这个字念什么？看清楚声调哦！'],
        poly: ['在这个词里，<br>它念什么？', '它是多音字！在这个词里念什么？'],
        fam: ['都是' + esc(st.fph || '') + '字一家，<br>是哪一个？', '它们都是' + esc(st.fph || '') + '字一家的！看偏旁想意思。找一找，' + promptOf(c)],
        homo: ['读音一样，<br>是哪个字？', '这几个字读音一样！' + st.word + '，要填哪一个？'],
        strk: ['“' + esc(c) + '”一共<br>有几笔？', promptOf(c).split('，')[0] + '，一共有几笔？在心里数一数。'],
        nth: ['红色的这一笔，<br>是第几笔？', '红色的这一笔，是第几笔？按笔顺数一数。'] }[st.t] || ['雷达发现了它，<br>是哪个字？', '雷达发现了它，是哪个字？'];
      bud = buddy(Q[0], Q[1]);
      later(function () { speak(session.say); }, 450);
    }
  }
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-' + st.k + (st.t ? ' t-' + st.t : '') + (st.k === 'learn' && !st.phase && body.indexOf('class="famw"') >= 0 ? ' hasfam' : '') + '">' + body + '</main><footer class="s2foot">' + bud + foot + '</footer></div>';
}
/* 上次和哪个字分不清，这次把那个字放进选项里一起考（只换一个干扰项） */
function withConfused(st, c) {
  const k = S.cards[c], cf = k && k.cf;
  if (!cf || cf === c || !st.opts || st.opts.indexOf(cf) >= 0) return;
  if (st.t === 'fill' && allWords()[st.word.replace(c, cf)]) return;   // 填进去也成词，会有两个对的
  const i = st.opts.findIndex(function (o) { return o !== c; });
  if (i >= 0) st.opts[i] = cf;
}
function result(st, ok) {
  if (st.done) return; st.done = true;
  if (session.mode === 'level') {   // 识字量测试：只记这一档答对几个，不动认字进度
    session.answers++; const r = session.lv.res[st.lvb]; r[1]++;
    if (ok) { r[0]++; session.correct++; session.gave = giveStars(1); }
    save(); updHud(); return;
  }
  const k = cardOf(st.c);
  session.answers++;
  if (ok) {
    if (k.cf && st.opts && st.opts.indexOf(k.cf) >= 0) delete k.cf;   // 放在一起也认对了，就不再特意考
    k.r++; session.correct++; session.gave = giveStars(1); session.combo++;
    session.best = Math.max(session.best, session.combo);
    if ([3, 5, 8, 12, 16, 20].indexOf(session.combo) >= 0 && giveStars(1)) { session.comboMsg = '连击 ×' + session.combo + ' 多给 1 颗星'; sfx('combo'); } else session.comboMsg = '';
  } else {
    k.w++; session.combo = 0; session.comboMsg = '';
    if (session.mode !== 'place') logWrong(st.c, wrongKind(st.t), st.t === 'teach' ? st.wrongC : st.wo);
    const cf = st.t === 'teach' ? st.wrongC : st.wo;
    if (cf && cf !== st.c && CH[cf] && wrongKind(st.t) === 'see') k.cf = cf;   // 记下和哪个字分不清，下次把它放进选项里
    if (session.wrong.indexOf(st.c) < 0) session.wrong.push(st.c);
  }
  if (st.g) {
    const prevLv = k.l;
    grade(st.c, ok);
    if (session.mode === 'daily') dayDoneAdd('r');
    if (ok && session.grew.indexOf(st.c) < 0) session.grew.push(st.c);
    if (ok && k.w >= 2 && k.l > prevLv && k.l >= 3 && session.wrong.indexOf(st.c) < 0 && session.conquered.indexOf(st.c) < 0) session.conquered.push(st.c);
  }
  if (st.slip) { delete k.ws; if (!ok) grade(st.c, false); }
  if (st.weak) { if (!ok) grade(st.c, false); if (session.mode === 'daily') dayDoneAdd('r'); }
  if (st.fin && learnNew(st.c)) { if (session.mode === 'daily') dayDoneAdd('n'); session.newDone.push(st.c); session.stars++; S.stars++; }
  if (session.mode === 'test' && !(st.c in session.tres)) session.tres[st.c] = ok;
  if (typeof tiredNote === 'function') tiredNote(ok);
  if (!ok && !st.r) {
    const pos = Math.min(session.steps.length, session.i + 3);
    session.steps.splice(pos, 0, { k: 'quiz', c: st.c, t: audioOn() ? 'listen' : (info(st.c).emoji ? 'pic' : 'py'), g: false, r: true });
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
function feedEat(el, withStars, done) {
  const m = $('#mouth'); if (!m) return hitOpt(el, withStars, done);
  const a = el.getBoundingClientRect(), b = m.getBoundingClientRect();
  const dx = b.left + b.width / 2 - (a.left + a.width / 2), dy = b.top + b.height * .7 - (a.top + a.height / 2);
  el.style.transition = 'transform .45s cubic-bezier(.5,0,.8,.6)'; el.style.transform = 'translate(' + dx + 'px,' + dy + 'px) scale(.2)'; el.classList.add('hit');
  later(function () {
    m.classList.remove('chomp'); void m.offsetWidth; m.classList.add('chomp'); sfx('boom');
    const p = fxPoint(m); fxBoom(p.x, p.y + 20, true);
    if (withStars) fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars);
    if (done) done();
  }, 460);
}
function chooseOpt(el) {
  const st = cur(); if (!st || el.classList.contains('hit')) return;
  if (el.getAttribute('data-dragged') === '1') { el.removeAttribute('data-dragged'); return; }
  const ans = st.ans || st.c, ok = el.getAttribute('data-o') === ans;
  const feed = el.classList.contains('candy');
  if (feed) {
    if (st.done) { if (ok) { feedEat(el, false); buddyMood('joy', '啊呜！好吃！'); later(next, 1100); } else { el.classList.remove('wob'); void el.offsetWidth; el.classList.add('wob'); } return; }
    if (ok) {
      result(st, true); feedEat(el, session.gave > 0); sfx('ok');
      buddyMood('joy', '啊呜！好吃！' + (session.comboMsg ? '<br><small>' + esc(session.comboMsg) + '</small>' : ''));
      later(function () { speak('啊呜，好吃！' + pick(VOICE_PRAISE)); }, 500);
      later(next, 1700);
    } else {
      st.wo = el.getAttribute('data-o'); result(st, false); sfx('no'); el.classList.add('wob');
      const m = $('#mouth'); if (m) { m.classList.remove('nope'); void m.offsetWidth; m.classList.add('nope'); }
      $$('.candy').forEach(function (b) { if (b.getAttribute('data-o') === st.c) b.classList.add('glow'); });
      buddyMood('wow', '这是“' + esc(el.getAttribute('data-o')) + '”，<br>它想吃发光的那个');
      later(function () { speak('这不是我想吃的。我要' + promptOf(st.c)); }, 300);
    }
    return;
  }
  if (st.done) { if (ok) { hitOpt(el, false); buddyMood('joy', '打中啦！'); later(next, 800); } else { el.classList.remove('wob'); void el.offsetWidth; el.classList.add('wob'); } return; }
  if (ok) {
    el.classList.add('ok'); result(st, true); hitOpt(el, session.gave > 0); sfx('ok');
    buddyMood('joy', esc(pick(PRAISE)) + (session.comboMsg ? '<br><small>' + esc(session.comboMsg) + '</small>' : ''));
    later(function () { speak(pick(VOICE_PRAISE)); }, 300);
    later(next, 1450);
  } else {
    // 不出现红叉、不扣星：被点的陨石晃一晃，正确的那块发光，米迪再读一遍
    st.wo = el.getAttribute('data-o'); el.classList.add('wob'); result(st, false); sfx('no');
    $$('.opt').forEach(function (b) { if (b.getAttribute('data-o') === ans) b.classList.add('glow'); });
    buddyMood('wow', (st.t === 'listen' ? '我们再听一次～' : '是发光的这个～') + '<br><small>点发光的那个</small>');
    later(function () { speak(st.t === 'strk' ? '一共' + st.ans + '笔。' : st.t === 'nth' ? '是第' + st.ans + '笔。' : (st.t === 'listen' ? '我们再听一次。' : '是这个：') + (st.t === 'poly' || st.t === 'fill' || st.t === 'homo' ? st.word : promptOf(st.c))); }, 400);
    if (st.t === 'fill' || st.t === 'poly' || st.t === 'homo') later(function () { const f = $('.fillq'); if (f) f.innerHTML = '<span class="fw">' + Array.from(st.word).map(function (ch) { return ch === st.c ? '<em>' + esc(ch) + '</em>' : esc(ch); }).join('') + '</span>' + (st.t === 'poly' ? '<small>' + esc(st.ans) + '</small>' : ''); }, 200);
  }
}
/* 手指描一描：整字描红，描到字的大部分就算完成 */
const TR = {};
function traceInit(c) {
  const box = $('#trace'); if (!box) return;
  const S0 = Math.round(box.getBoundingClientRect().width), dpr = Math.min(2, window.devicePixelRatio || 1);
  const g = $('#tguide'), k = $('#tink');
  [g, k].forEach(function (cv) { cv.width = S0 * dpr; cv.height = S0 * dpr; cv.style.width = cv.style.height = S0 + 'px'; });
  const font = '400 ' + Math.round(S0 * .82 * dpr) + 'px KaiTi, STKaiti, "Kaiti SC", "楷体", "AR PL UKai CN", serif';
  const gx = g.getContext('2d');
  gx.fillStyle = '#FFF8E7'; gx.fillRect(0, 0, g.width, g.height);
  gx.strokeStyle = '#E7C98A'; gx.lineWidth = 2 * dpr; gx.setLineDash([8 * dpr, 8 * dpr]);
  gx.beginPath(); gx.moveTo(g.width / 2, 0); gx.lineTo(g.width / 2, g.height); gx.moveTo(0, g.height / 2); gx.lineTo(g.width, g.height / 2);
  gx.moveTo(0, 0); gx.lineTo(g.width, g.height); gx.moveTo(g.width, 0); gx.lineTo(0, g.height); gx.stroke(); gx.setLineDash([]);
  gx.font = font; gx.textAlign = 'center'; gx.textBaseline = 'middle'; gx.fillStyle = '#D8D2C2'; gx.fillText(c, g.width / 2, g.height * .54);
  // 字形遮罩 + 6×6 分格统计，防止漏掉整笔也提前判定完成
  const m = document.createElement('canvas'); m.width = g.width; m.height = g.height;
  const mx = m.getContext('2d'); mx.font = font; mx.textAlign = 'center'; mx.textBaseline = 'middle'; mx.fillStyle = '#000'; mx.fillText(c, m.width / 2, m.height * .54);
  const md = mx.getImageData(0, 0, m.width, m.height).data, pts = [], step = Math.max(3, Math.round(4 * dpr));
  const GN = 8, cw = m.width / GN, ch = m.height / GN, cellTot = new Array(GN * GN).fill(0), pcell = [];
  for (let y = 0; y < m.height; y += step) for (let x = 0; x < m.width; x += step) if (md[(y * m.width + x) * 4 + 3] > 128) {
    const ci = Math.min(GN - 1, Math.floor(y / ch)) * GN + Math.min(GN - 1, Math.floor(x / cw));
    pts.push(x, y); pcell.push(ci); cellTot[ci]++;
  }
  TR.c = c; TR.k = k; TR.kx = k.getContext('2d'); TR.pts = pts; TR.pcell = pcell; TR.cellTot = cellTot; TR.dpr = dpr; TR.tol = Math.max(4, Math.round(S0 * .02 * dpr)); TR.done = false; TR.last = null; TR.t0 = 0;
  TR.kx.lineCap = TR.kx.lineJoin = 'round'; TR.kx.strokeStyle = '#FFB000'; TR.kx.lineWidth = S0 * .064 * dpr;
  k.onpointerdown = function (e) { if (TR.done) return; k.setPointerCapture(e.pointerId); TR.last = tp(e); dot(TR.last); };
  k.onpointermove = function (e) {
    if (!TR.last || TR.done) return;
    const p = tp(e); TR.kx.beginPath(); TR.kx.moveTo(TR.last[0], TR.last[1]); TR.kx.lineTo(p[0], p[1]); TR.kx.stroke(); TR.last = p;
    const now = performance.now(); if (now - TR.t0 > 120) { TR.t0 = now; traceCheck(true); }
  };
  k.onpointerup = k.onpointercancel = function () { if (!TR.last) return; TR.last = null; traceCheck(false); };
  function tp(e) { const r = k.getBoundingClientRect(); return [(e.clientX - r.left) * dpr, (e.clientY - r.top) * dpr]; }
  function dot(p) { TR.kx.beginPath(); TR.kx.arc(p[0], p[1], TR.kx.lineWidth / 2, 0, 7); TR.kx.fillStyle = '#FFB000'; TR.kx.fill(); }
}
function traceCov() {
  if (!TR.kx || !TR.pts.length) return { cov: 0, cell: 0, prog: 0 };
  const d = TR.kx.getImageData(0, 0, TR.k.width, TR.k.height).data, w = TR.k.width, h = TR.k.height, r0 = TR.tol || 5;
  const cellHit = new Array(TR.cellTot.length).fill(0);
  let hit = 0, exact = 0, ink = 0;
  for (let i = 0, j = 0; i < TR.pts.length; i += 2, j++) {
    const x = TR.pts[i], y = TR.pts[i + 1];
    if (d[(y * w + x) * 4 + 3] > 0) { exact++; hit++; cellHit[TR.pcell[j]]++; continue; }
    // 容忍手指描红时的轻微偏离（约字框的 2%），但漏描的笔画仍会被分格统计拦住
    if ((x >= r0 && d[(y * w + x - r0) * 4 + 3] > 0) || (x + r0 < w && d[(y * w + x + r0) * 4 + 3] > 0) ||
        (y >= r0 && d[((y - r0) * w + x) * 4 + 3] > 0) || (y + r0 < h && d[((y + r0) * w + x) * 4 + 3] > 0)) {
      hit++; cellHit[TR.pcell[j]]++;
    }
  }
  const st = Math.max(3, Math.round(4 * TR.dpr));
  for (let y = 0; y < h; y += st) for (let x = 0; x < w; x += st) if (d[(y * w + x) * 4 + 3] > 0) ink++;
  const tot = TR.pts.length / 2;
  TR.messy = (ink - exact) > tot * 1.8;   // 字外面的墨太多 = 乱涂，不算
  let act = 0, okc = 0;
  for (let c = 0; c < TR.cellTot.length; c++) {
    if (TR.cellTot[c] >= 3) { act++; if (cellHit[c] / TR.cellTot[c] >= 0.45) okc++; }
  }
  const cov = hit / tot, cell = act ? okc / act : cov;
  const done = cov >= 0.85 && cell >= 0.9;
  const prog = done ? 1 : Math.min(0.95, Math.min(cov, cell));
  return { cov: cov, cell: cell, done: done, prog: prog };
}
function traceCheck(live) {
  const r = traceCov(), m = $('#tmeter');
  if (m) m.style.width = (TR.messy ? 0 : Math.min(100, Math.round(r.prog * 100))) + '%';
  if (live) return;
  if (TR.messy && !TR.done) { buddyMood('wow', '描在字上哦～<br><small>擦掉再来一次</small>'); speak('要描在字上哦，擦掉再来一次。'); return; }
  if (r.done && !TR.done) {
    TR.done = true;
    const t = $('#trace'); if (t) t.classList.add('win');
    TR.kx.globalCompositeOperation = 'source-over';
    const p = fxPoint(t); fxBoom(p.x, p.y, true); sfx('ok'); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars);
    S.stars++; if (session) session.stars++; save(); updHud();
    buddyMood('joy', '描得真好！<br>“' + esc(TR.c) + '”亮起来啦！');
    speak('描得真好！');
    const n = $('.nextb.skip'); if (n) n.classList.remove('skip');
    later(next, 2200);
  }
}
function traceClear() { if (TR.kx) { TR.kx.clearRect(0, 0, TR.k.width, TR.k.height); TR.done = false; const m = $('#tmeter'); if (m) m.style.width = '0'; const t = $('#trace'); if (t) t.classList.remove('win'); } }
function remorph(el) { el.classList.remove('hasmorph'); void el.offsetWidth; el.classList.add('hasmorph'); if (MORPH[el.getAttribute('data-c')]) speak(MORPH[el.getAttribute('data-c')][2] + '，变成了' + promptOf(el.getAttribute('data-c'))); }
function learnNext() {
  const st = cur(); if (!st) return;
  // 认完字练一练：要会写的字描笔顺，只要求认的字在词里找一找
  if (st.k === 'learn' && !st.phase && S.settings.trace !== false) { st.phase = typeof mustWrite === 'function' && mustWrite(st.c) ? 'trace' : 'find'; showStep(); return; }
  next();
}
/* 找一找：把新字放进它自己的词里，再混进长得像的字组成的词，孩子把这个字都点出来 */
function findPuzzle(c) {
  const mine = shuffle(fillWords(c)).slice(0, 3).map(function (w) { return Array.from(w); });
  const decoy = [], used = {}; used[c] = 1;
  simOf(c).concat(distract(c, 4)).forEach(function (d) {
    if (decoy.length >= (mine.length ? 2 : 4) || used[d]) return; used[d] = 1;
    const w = info(d).words.filter(function (x) { const a = Array.from(x); return a.length >= 2 && a.length <= 3 && a.indexOf(c) < 0; })[0];
    decoy.push(w && mine.length ? Array.from(w) : [d]);
  });
  const groups = shuffle((mine.length ? mine : [[c], [c]]).concat(decoy));
  let left = 0; groups.forEach(function (g) { g.forEach(function (ch) { if (ch === c) left++; }); });
  return { groups: groups, left: left };
}
function findTap(el) {
  const st = cur(); if (!st || !st.fd || st.done || el.classList.contains('got')) return;
  const o = el.getAttribute('data-o');
  if (o === st.c) {
    el.classList.add('got'); st.fd.left--; sfx('ok');
    const n = $('#fleft'); if (n) n.textContent = st.fd.left;
    if (st.fd.left > 0) { buddyMood('happy', '找到一个！<br><small>还有 ' + st.fd.left + ' 个</small>'); return; }
    st.done = true;
    const f = $('.finds'); if (f) { const p = fxPoint(f); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars); }
    S.stars++; session.stars++; save(); updHud();
    buddyMood('joy', '全找到啦！'); speak('全找到啦！' + pick(VOICE_PRAISE));
    const nb = $('.nextb.skip'); if (nb) nb.classList.remove('skip');
    later(function () { st.done = false; next(); }, 1600);
  } else {
    el.classList.remove('wob'); void el.offsetWidth; el.classList.add('wob'); sfx('no');
    buddyMood('wow', '这是“' + esc(o) + '”，<br><small>再找找“' + esc(st.c) + '”</small>');
    speak('这个是' + promptOf(o).split('，')[0] + '。再找找' + promptOf(st.c).split('，')[0]);
  }
}
/* 米迪认错了，你来教 */
function teachYes() {
  const st = cur(); if (!st || st.done || st.phase) return; st.phase = 1;
  result(st, false);
  buddyMood('wow', '哈哈，米迪说错啦！<br>它念“' + esc(st.c) + '”');
  const t = $('#tq'); if (t) t.innerHTML = '<div class="relearn">' + sayBtn(st.c, '听一听', false) + '</div>';
  speak('哈哈，米迪说错啦，这个字不念' + st.wrongC + '。它念' + promptOf(st.c) + '。');
  const f = $('.s2foot'); if (f && !$('.nextb')) f.insertAdjacentHTML('beforeend', '<button class="nextb" data-a="next" aria-label="下一个"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>');
}
function teachNo() {
  const st = cur(); if (!st || st.done || st.phase) return; st.phase = 2;
  const opts = shuffle([st.c, st.wrongC]);
  const t = $('#tq'); if (t) t.innerHTML = opts.map(function (o) {
    const w = (info(o).words[0] || o);
    const hl = Array.from(w).map(function (ch) { return ch === o ? '<em>' + esc(ch) + '</em>' : esc(ch); }).join('');
    return '<button class="wcard tpick" data-a="tpick" data-o="' + esc(o) + '">' + (pyShow('quiz') ? '<small>' + esc(wordPy(o, w)) + '</small>' : '') + '<b>' + hl + '</b></button>';
  }).join('');
  buddyMood('happy', '小老师，那它念什么？<br><small>点一点，教教米迪</small>');
  speak('小老师，那它念什么？点一点，教教米迪。');
}
function teachPick(el) {
  const st = cur(); if (!st || st.done) return;
  const o = el.getAttribute('data-o'), ok = o === st.c;
  speak(promptOf(o));
  if (ok) {
    result(st, true); el.classList.add('win'); sfx('ok');
    const p = fxPoint(el); fxBoom(p.x, p.y, true); fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars);
    buddyMood('joy', '哦——原来是“' + esc(st.c) + '”！<br>谢谢小老师！');
    later(function () { speak('哦，原来念' + promptOf(st.c).split('，')[0] + '。谢谢小老师！'); }, 900);
    later(next, 2600);
  } else {
    result(st, false); el.classList.add('wob');
    $$('.tpick').forEach(function (b) { if (b.getAttribute('data-o') === st.c) b.classList.add('glow'); });
    buddyMood('wow', '这个念“' + esc(o) + '”～<br><small>它是发光的那个</small>');
  }
}
/* 喂外星朋友：拖动字糖果 */
(function () {
  let drag = null;
  document.addEventListener('pointerdown', function (e) {
    const el = e.target.closest && e.target.closest('.candy'); if (!el || el.classList.contains('hit')) return;
    drag = { el: el, x: e.clientX, y: e.clientY, moved: false };
    el.style.transition = 'none'; el.classList.add('drag');
  });
  document.addEventListener('pointermove', function (e) {
    if (!drag) return;
    const dx = e.clientX - drag.x, dy = e.clientY - drag.y;
    if (Math.abs(dx) + Math.abs(dy) > 12) drag.moved = true;
    if (drag.moved) drag.el.style.transform = 'translate(' + dx + 'px,' + dy + 'px) scale(1.08)';
  });
  function end(e) {
    if (!drag) return;
    const d = drag; drag = null; d.el.classList.remove('drag');
    if (!d.moved) { d.el.style.transform = ''; return; }        // 只是点了一下：交给点击处理
    d.el.setAttribute('data-dragged', '1');
    const m = $('#mouth'), r = m && m.getBoundingClientRect();
    const inMouth = r && e.clientX > r.left && e.clientX < r.right && e.clientY > r.top && e.clientY < r.bottom;
    if (inMouth) { d.el.removeAttribute('data-dragged'); d.el.style.transform = ''; chooseOpt(d.el); }
    else { d.el.style.transition = 'transform .3s'; d.el.style.transform = ''; }
    setTimeout(function () { d.el.removeAttribute('data-dragged'); }, 400);
  }
  document.addEventListener('pointerup', end);
  document.addEventListener('pointercancel', end);
})();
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
      if (r.ok) { if (st.k === 'judge') { asrMsg('米迪听到了：' + r.heard, true); judgeAnswer(true); } else readAnswer(true, r.heard); return; }
      // 没听对：不说“错”，米迪先示范，再请孩子跟着读；第 3 次就先过去，稍后再复习
      st.tries = (st.tries || 0) + 1;
      if (st.k !== 'judge' && st.tries >= (session.mode === 'test' || level() >= 2 ? 2 : 3)) { readAnswer(false); return; }
      if (session.mode === 'test' || level() >= 2) { buddyMood('wow', (r.heard ? '米迪听成了“' + esc(r.heard) + '”<br>' : '') + '<small>再大声读一次</small>'); later(function () { speak('米迪没听清，再大声读一次。'); }, 300); return; }
      const w = readWord(st.c) || st.c;
      if (st.k !== 'judge') buddyMood('wow', (r.heard ? '米迪听成了“' + esc(r.heard) + '”<br>' : '') + '<small>听米迪读，再跟着读一次</small>');
      else asrMsg(r.heard ? '米迪听到的是“' + r.heard + '”，再读一次，或者请大人判断。' : '米迪没听清，再大声读一次吧。');
      later(function () { speak('听我读：' + w + '。你也读一次！'); }, 300);
    } else asrMsg(asrErrText(ev.err));
  });
}
function readAnswer(ok, heard) {
  const st = cur(); if (!st || st.done) return;
  result(st, ok);
  const box = $('#after') || $('.judge2'), x = info(st.c), h = $('.rcard') || $('.holo');
  const help = $('.helpw'); if (help) help.hidden = true;
  if (ok) {
    sfx('ok'); const p = fxPoint(h); fxBoom(p.x, p.y, true); sfx('boom'); fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars); rocketHappy();
    if (h) h.classList.add('win');
    buddyMood('joy', esc(pick(PRAISE)) + (heard ? '<br><small>米迪听到：' + esc(heard) + '</small>' : '') + (session.comboMsg ? '<br><small>' + esc(session.comboMsg) + '</small>' : ''));
    if (box) box.innerHTML = '';
    later(function () { speak(pick(VOICE_PRAISE)); }, 300); later(next, 1900);
  } else {
    buddyMood('happy', '没关系，我们一起记一记');
    if (box) box.innerHTML = '<div class="relearn">' + (pyShow('learn') ? '<div class="py">' + esc(x.py) + '</div>' : '') + sayBtn(st.c, '听读音', false) + '</div>';
    const f = $('.s2foot'); if (f && !$('.nextb')) f.insertAdjacentHTML('beforeend', '<button class="nextb" data-a="next" aria-label="下一个"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12h12M12 6l6 6-6 6" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg></button>');
    later(function () { speak('没关系。' + promptOf(st.c)); }, 300);
  }
}
function judgeAnswer(ok) {
  const st = cur(); if (!st || st.done) return; st.done = true;
  const k = cardOf(st.c);
  if (ok) {
    k.l = 3; k.d = addDays(today(), 1 + Math.floor(Math.random() * 6)); k.s = today(); k.r++;
    session.placeKnown++; session.stars++; S.stars++; session.newDone.push(st.c);
    const p = fxPoint($('.holo')); fxBoom(p.x, p.y); sfx('ok'); buddyMood('joy', '认识！'); fxStarsTo(p.x, p.y, $('#scount'), 1, bumpStars);
  } else { k.p = 1; sfx('click'); }
  save(); updHud(); later(next, ok ? 500 : 250);
}
function next() { clearTimers(); if (!session) return; session.i++; if (session.mode === 'level' && session.i >= session.steps.length) levelMore(); if (session.i < session.steps.length && restGate(showStep)) return; if (session.i < session.steps.length && typeof tiredGate === 'function' && tiredGate()) return; if (session.i < session.steps.length && session.mode !== 'place') { fxWarp(320, .45); } showStep(); }
function endLog() {
  const secs = Math.min(1800, Math.round((Date.now() - session.t0) / 1000));
  if (session.mode === 'level') { logAdd({ s: secs }); return; }   // 识字量测试考的多是没学过的字，不算进每天的答题记录
  logAdd({ a: session.answers, ok: session.correct, n: session.mode === 'place' ? 0 : session.newDone.length, s: secs, x: 1 });
}
function quitSession() {
  if (session) { endLog(); checkBadges(); save(); }
  session = null; showHome();
}
/* ---------- 宝箱惊喜 ---------- */
const TREASURE = [
  { id: 'hat-crown', k: 'hat', name: '金色王冠', c: '#FFD23F' }, { id: 'hat-party', k: 'hat', name: '派对小帽', c: '#FF6B8B' },
  { id: 'hat-cap', k: 'hat', name: '蓝色鸭舌帽', c: '#4CC9F0' }, { id: 'hat-flower', k: 'hat', name: '头顶小花', c: '#FF8FB1' },
  { id: 'hat-wizard', k: 'hat', name: '魔法师帽', c: '#8E7CC3' }, { id: 'hat-chef', k: 'hat', name: '厨师帽', c: '#FFFFFF' },
  { id: 'hat-cat', k: 'hat', name: '猫耳发箍', c: '#FF8FB1' }, { id: 'hat-halo', k: 'hat', name: '星星光环', c: '#FFD23F' },
  { id: 'stk-heart', k: 'sticker', name: '爱心贴纸', c: '#FF6B8B' }, { id: 'stk-moon', k: 'sticker', name: '月亮贴纸', c: '#F5A623' },
  { id: 'stk-comet', k: 'sticker', name: '彗星贴纸', c: '#4CC9F0' }, { id: 'stk-planet', k: 'sticker', name: '星球贴纸', c: '#B28DFF' },
  { id: 'stk-sun', k: 'sticker', name: '太阳贴纸', c: '#FFB000' }, { id: 'stk-rainbow', k: 'sticker', name: '彩虹贴纸', c: '#3DDC97' },
  { id: 'stk-rocket', k: 'sticker', name: '小火箭贴纸', c: '#FF5F7A' }, { id: 'stk-ufo', k: 'sticker', name: '飞碟贴纸', c: '#4CC9F0' },
  { id: 'paint-mint', k: 'paint', name: '薄荷绿火箭', c: '#3DDC97' }, { id: 'paint-gold', k: 'paint', name: '金色火箭', c: '#FFD23F' },
  { id: 'paint-purple', k: 'paint', name: '紫色火箭', c: '#B28DFF' }, { id: 'paint-pink', k: 'paint', name: '粉色火箭', c: '#FF8FB1' },
  { id: 'paint-sky', k: 'paint', name: '天蓝号火箭', c: '#4CC9F0' }, { id: 'paint-flame', k: 'paint', name: '烈焰橙火箭', c: '#FF7A3D' }
];
function hatSVG(id) {
  const t = TREASURE.filter(function (x) { return x.id === id; })[0]; if (!t) return '';
  const c = t.c;
  if (id === 'hat-crown') return '<svg viewBox="0 0 60 40"><path d="M6 34L4 10l14 10L30 4l12 16 14-10-2 24z" fill="' + c + '" stroke="#C99A00" stroke-width="2.5" stroke-linejoin="round"/><circle cx="30" cy="22" r="4" fill="#FF6B8B"/></svg>';
  if (id === 'hat-party') return '<svg viewBox="0 0 60 40"><path d="M16 38L30 2l14 36z" fill="' + c + '" stroke="#fff" stroke-width="2.5" stroke-linejoin="round"/><path d="M21 26h18M24 17h12" stroke="#FFD23F" stroke-width="3"/><circle cx="30" cy="3" r="4" fill="#FFD23F"/></svg>';
  if (id === 'hat-cap') return '<svg viewBox="0 0 60 40"><path d="M10 32a20 20 0 0140 0z" fill="' + c + '" stroke="#fff" stroke-width="2.5"/><path d="M44 32h14" stroke="' + c + '" stroke-width="6" stroke-linecap="round"/></svg>';
  if (id === 'hat-flower') return '<svg viewBox="0 0 60 40"><g fill="' + c + '" stroke="#fff" stroke-width="2"><circle cx="30" cy="12" r="7"/><circle cx="20" cy="20" r="7"/><circle cx="40" cy="20" r="7"/><circle cx="24" cy="31" r="7"/><circle cx="36" cy="31" r="7"/></g><circle cx="30" cy="23" r="6" fill="#FFD23F"/></svg>';
  if (id === 'hat-wizard') return '<svg viewBox="0 0 60 40"><path d="M8 38h44L34 2z" fill="' + c + '" stroke="#fff" stroke-width="2.5" stroke-linejoin="round"/><path d="M30 20l1.5 3 3.3.4-2.4 2.2.6 3.3-3-1.6-3 1.6.6-3.3-2.4-2.2 3.3-.4z" fill="#FFD23F"/></svg>';
  if (id === 'hat-chef') return '<svg viewBox="0 0 60 40"><path d="M16 38V24a10 10 0 018-16 10 10 0 0112 0 10 10 0 018 16v14z" fill="#fff" stroke="#C9CFF5" stroke-width="2.5"/></svg>';
  if (id === 'hat-cat') return '<svg viewBox="0 0 60 40"><path d="M10 34Q30 16 50 34" fill="none" stroke="' + c + '" stroke-width="5" stroke-linecap="round"/><path d="M14 28L12 8l13 13zM46 28L48 8L35 21z" fill="' + c + '" stroke="#fff" stroke-width="2" stroke-linejoin="round"/></svg>';
  if (id === 'hat-halo') return '<svg viewBox="0 0 60 40"><ellipse cx="30" cy="22" rx="22" ry="7" fill="none" stroke="' + c + '" stroke-width="4.5"/><path d="M30 6l1.8 4 4.2.5-3.1 2.8.8 4.2-3.7-2-3.7 2 .8-4.2-3.1-2.8 4.2-.5z" fill="#fff"/></svg>';
  return '';
}
function treasureSVG(t) {
  if (t.k === 'stars') return ICO.star;
  if (t.k === 'hat') return hatSVG(t.id);
  if (t.k === 'paint') return '<svg viewBox="0 0 24 30"><path d="M12 1c3.5 2.5 5.5 7 5.5 11.5L15 18H9l-2.5-5.5C6.5 8 8.5 3.5 12 1z" fill="' + t.c + '" stroke="#fff" stroke-width="1"/><circle cx="12" cy="9" r="2.4" fill="#4CC9F0" stroke="#fff" stroke-width=".8"/><path d="M9 18l-4 4 1.5-7M15 18l4 4-1.5-7" fill="#FF6B6B"/><path d="M10 18l2 7 2-7z" fill="#FFD23F"/></svg>';
  const sh = { 'stk-heart': '<path d="M12 21s-8-5-8-11a4.5 4.5 0 018-3 4.5 4.5 0 018 3c0 6-8 11-8 11z"/>', 'stk-moon': '<path d="M15 3A9 9 0 1 0 21 15A7 7 0 0 1 15 3z"/>', 'stk-comet': '<circle cx="15" cy="9" r="5"/><path d="M11 12L3 20M12 14l-5 7M9 10l-6 5" stroke="' + t.c + '" stroke-width="2" stroke-linecap="round"/>',
    'stk-planet': '<circle cx="12" cy="12" r="6"/><ellipse cx="12" cy="13" rx="11" ry="3" fill="none" stroke="#fff" stroke-width="1.5"/>', 'stk-sun': '<circle cx="12" cy="12" r="5"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M19 5l-2 2M7 17l-2 2" stroke="' + t.c + '" stroke-width="2" stroke-linecap="round"/>',
    'stk-rainbow': '<path d="M3 17a9 9 0 0118 0" fill="none" stroke="#FF6B6B" stroke-width="2.5"/><path d="M6 17a6 6 0 0112 0" fill="none" stroke="#FFD23F" stroke-width="2.5"/><path d="M9 17a3 3 0 016 0" fill="none" stroke="#3DDC97" stroke-width="2.5"/>',
    'stk-rocket': '<path d="M12 3c3 2.5 4 6 3.5 11H8.5C8 9 9 5.5 12 3z"/><path d="M8.5 14l-3 3 1-4.5M15.5 14l3 3-1-4.5" fill="#FFD23F"/><circle cx="12" cy="9.5" r="1.8" fill="#fff"/>',
    'stk-ufo': '<ellipse cx="12" cy="13.5" rx="8" ry="3.2"/><path d="M7.5 12a4.5 4.5 0 019 0z" fill="#FFD23F"/>' };
  return '<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="11.5" fill="#fff" opacity=".95"/><g fill="' + t.c + '">' + (sh[t.id] || '') + '</g></svg>';
}
function drawTreasure() {
  S.treasure = S.treasure || [];
  const left = TREASURE.filter(function (t) { return S.treasure.indexOf(t.id) < 0; });
  if (!left.length) return { k: 'stars', id: 'stars5', name: '5 颗星星', n: 5 };   // 全收齐了：宝箱里换成星星，攒着换心愿
  const t = pick(left);
  S.treasure.push(t.id);
  return t;
}
function wearHat(svg) { return S.hat ? '<span class="hatw">' + svg + '<span class="hat">' + hatSVG(S.hat) + '</span></span>' : svg; }
const CHEST_C = '<svg class="chest" viewBox="0 0 150 120" aria-hidden="true"><g class="lid"><path d="M18 46 L30 8 Q75 -6 120 8 L132 46 Z" fill="#E09A45" stroke="#7A4310" stroke-width="3" stroke-linejoin="round"/><path d="M28 14 Q75 2 122 14" fill="none" stroke="#FFD23F" stroke-width="5"/></g><rect x="12" y="50" width="126" height="64" rx="10" fill="#C47A2C" stroke="#7A4310" stroke-width="3"/><rect x="12" y="50" width="126" height="16" fill="#FFD23F" stroke="#7A4310" stroke-width="3"/><rect x="64" y="58" width="22" height="28" rx="5" fill="#FFD23F" stroke="#7A4310" stroke-width="3"/><circle cx="75" cy="72" r="4" fill="#7A4310"/></svg>';
function openChest() {
  const b = $('.chestb'); if (!b || b.classList.contains('open')) return;
  b.classList.add('open'); sfx('win'); fxConfetti();
  const p = fxPoint(b); fxBoom(p.x, p.y, true);
  const t = session && session.prize; if (!t) return;
  if (t.k === 'hat') { S.hat = t.id; save(); const m = $('.bmidi'); if (m) m.innerHTML = wearHat(mascotSVG('joy')); }
  if (t.k === 'paint') { S.paint = t.id; save(); if (typeof rocketPaint === 'function') rocketPaint(); }
  const r = $('#prize');
  const note = t.k === 'hat' ? '米迪戴上啦！' : t.k === 'paint' ? '火箭换上新涂装啦！' : t.k === 'stars' ? '宝贝都收齐啦，送你星星攒着换心愿' : '收进宝箱收藏';
  if (r) r.innerHTML = '<div class="prize">' + treasureSVG(t) + '<b>' + esc(t.name) + '</b><small>' + note + '</small></div>';
  buddyMood('joy', '哇！是' + esc(t.name) + '！<br><small>明天还有新惊喜</small>');
  speak('哇！是' + t.name + '！');
}
/* 考考爸爸妈妈：结束时孩子拿一个今天的字去考大人 */
function quizParentHTML(c) {
  return '<div class="qpar"><span class="qc">' + esc(c) + '</span><div><b>去考考爸爸妈妈！</b><small>问他们：这个字念什么？组个词？</small>' +
    '<button class="btn mint" data-a="qreveal" data-c="' + esc(c) + '">' + SPK + '揭晓答案</button></div></div>';
}
function qReveal(el) {
  const c = el.getAttribute('data-c'), x = info(c);
  el.outerHTML = '<p class="qans"><b>' + esc(x.py) + '</b>' + (x.words.length ? ' · ' + esc(x.words.slice(0, 2).join('、')) : '') + '</p>';
  speak(promptOf(c));
}
function finish() {
  clearTimers(); screen = 'done';
  if (session.mode === 'level') return finishLevel();
  const t = today(), h = new Date().getHours();
  endLog();
  const daily = session.mode === 'daily';
  if (daily) {
    session.stars += 3; S.stars += 3;
    if (S.lastDone !== t) { S.streak = nextStreak(t); S.lastDone = t; }
    S.stat.bestStreak = Math.max(S.stat.bestStreak, S.streak);
    if (h < 8) S.stat.early++;
    markDay(session.five ? 5 : 4);
    if (session.dres && Object.keys(session.dres).length && typeof applyDict === 'function') applyDict();
    session.prize = drawTreasure();
    if (session.prize.k === 'stars') { S.stars += session.prize.n; session.stars += session.prize.n; }
  }
  if (session.mode === 'place') S.stat.place++;
  if (session.mode === 'extra') { extraUsed(); session.stars += 1; S.stars += 1; }
  let tr = null;
  if (session.mode === 'test') { tr = applyTest(session.tres, session.kind); giveStars(2); }
  let dr = null;
  if (session.mode === 'dict') { dr = applyDict(); session.stars += 2; S.stars += 2; }
  S.stat.sessions++;
  S.stat.bestCombo = Math.max(S.stat.bestCombo, session.best);
  if (session.mode !== 'place' && session.answers >= 10 && session.correct === session.answers) S.stat.perfect++;
  const badges = checkBadges();
  save();
  const newVis = visitorsFor(S.stars).slice(visitorsFor(session.startStars).length);
  const litL1 = litLessonSet(), litU1 = litUnitSet();
  const newUnits = Object.keys(litU1).filter(function (k) { return !session.litU0[k]; }).map(function (k) { return litU1[k]; }).slice(0, 2);
  const newLessons = Object.keys(litL1).filter(function (i) { return !session.litL0[i]; }).map(function (i) { return LESSONS[+i]; }).slice(0, 2);
  const r0 = rankOf(session.startKnown), r1 = rankOf(knownCount()), rankUp = r1.min > r0.min ? r1 : null;
  const conq = (session.conquered || []).slice(0, 4);
  const ach = [];
  if (rankUp) ach.push('<div class="achc gold">' + ICO.medal + '<div><b>恭喜晋升「' + esc(rankUp.name) + '」！</b><small>已经认识 ' + knownCount() + ' 个汉字啦</small></div></div>');
  newUnits.forEach(function (u) {
    const so = typeof storyOf === 'function' ? storyOf(u.ls[0].book, u.unit) : null;
    if (so) ach.push('<div class="achc stry">' + ICO_BOOK + '<div><b>新故事：《' + esc(so.title) + '》</b><small>' + esc(u.unit) + '的字都认识了，自己读一读！</small></div><button class="btn go" data-a="storyopen" data-id="' + esc(so.id) + '">去读</button></div>');
  });
  newUnits.forEach(function (u) { ach.push('<div class="achc unit">' + ICO.sky + '<div><b>' + esc(u.bookName + ' · ' + u.unit) + ' 通关！</b><small>这一整个单元的星星全都点亮啦</small></div></div>'); });
  if (!newUnits.length) newLessons.forEach(function (L) { ach.push('<div class="achc star">' + ICO.sky + '<div><b>点亮新星座：' + esc(L.bookName + ' · ' + L.name) + '</b><small>这一课的字全都认识啦</small></div></div>'); });
  badges.filter(function (b) { return /^b\d[ab]$/.test(b.id); }).slice(0, 1).forEach(function (b) { ach.push('<div class="achc gold">' + ICO.medal + '<div><b>得到一张奖状！</b><small>' + esc(b.name) + '，请爸爸妈妈保存下来打印</small></div><button class="btn go" data-a="cert" data-k="book" data-b="' + b.id.slice(1) + '">看奖状</button></div>'); });
  if (conq.length) ach.push('<div class="achc mint">' + ICO.check + '<div><b>收服难字：' + conq.map(function (c) { return '「' + esc(c) + '」'; }).join('') + '</b><small>以前难住过你，今天一下就认出来啦！</small></div></div>');
  const lit = dr ? dr.ok.slice(0, 12) : session.mode === 'test' ? Object.keys(session.tres).filter(function (c) { return session.tres[c]; }).slice(0, 12) : session.newDone.concat(session.grew.filter(function (c) { return session.newDone.indexOf(c) < 0; })).slice(0, 10);
  const nv = nextVisitor(), got = visitorsFor(S.stars), prev = got.length ? got[got.length - 1].thr : 0;
  const fpct = nv ? Math.round((S.stars - prev) / (nv.thr - prev) * 100) : 100;
  engineScene('done'); if (!daily) { fxConfetti(); sfx('win'); }
  const title = dr ? '听写完成！' : session.mode === 'test' ? '测验完成！' : session.mode === 'place' ? '摸底完成！' : daily ? '今天的航线完成啦！' : session.mode === 'extra' ? (session.ahead ? '探险成功！' : '又点亮了新星星！') : session.mode === 'rescue' ? '救回 ' + session.grew.length + ' 颗星星！' : '挑战完成！';
  const xpn = session.mode === 'extra' ? extraPlan() : null;
  const left = session.mode === 'rescue' ? dueList().length : 0;
  const more = left ? '<button class="btn mint big stfinb" data-a="rescue">再救 ' + Math.min(left, RESCUE_N) + ' 颗</button>' : session.mode === 'place' && placeQueue().length ? '<button class="btn mint" data-a="place">再摸底 20 个</button>'
    : xpn ? '<button class="btn mint" data-a="extra">' + (xpn.ahead ? '继续探险：' + esc(xpn.ahead.name) : '再点亮 ' + xpn.nw.length + ' 颗') + '</button>' : '';
  const fuel = newVis.length
    ? '<div class="fuelc">' + alienSVG(ALIENS.indexOf(newVis[newVis.length - 1])) + '<div><b>新朋友「' + esc(newVis[newVis.length - 1].name) + '」来做客啦！</b><span class="tank full"><i style="width:100%"></i></span></div></div>'
    : nv ? '<div class="fuelc">' + alienSVG(ALIENS.indexOf(nv)) + '<div><b>再得 ' + (nv.thr - S.stars) + ' 颗星星，「' + esc(nv.name) + '」就来做客</b><span class="tank"><i style="width:' + fpct + '%"></i></span></div></div>' : '';
  const bud = '<div class="buddy"><button class="bmidi" data-a="bsay" aria-label="米迪">' + wearHat(mascotSVG('joy')) + '</button><p class="bbub" id="bbub">' + (daily ? '点一点宝箱！' : (S.name ? esc(S.name) : '你') + '真棒！') + '</p></div>';
  const extraSay = rankUp ? '恭喜你晋升为' + rankUp.name + '！' : newUnits.length ? newUnits[0].unit + '全部点亮通关啦！' : newLessons.length ? '点亮了' + newLessons[0].name + '整座星座！' : conq.length ? '太厉害啦，把难字' + conq[0] + '彻底收服啦！' : '';
  session.say = (daily ? '今天的航线完成啦！' + extraSay + '点一点宝箱！' : tr ? '测验完成！你认出了好多字，真棒！' : dr ? '听写完成！' + (dr.ok.length ? '你会写好多字了，真棒！' : '多练练就会写啦！') : session.mode === 'rescue' ? '救回了 ' + session.grew.length + ' 颗星星，真棒！' + (left ? '还有 ' + left + ' 颗，歇一歇再来救。' : '星空全都亮起来啦！') : (extraSay || '真棒！'));
  app.innerHTML = '<div class="s2 fin"><main class="s2main">' +
    '<h2 class="fint">' + title + '</h2><p class="got">' + ICO.star + '+' + session.stars + '</p>' +
    (daily ? '<button class="chestb" data-a="chest" aria-label="打开宝箱">' + CHEST_C + '</button><div id="prize"></div>' : '') +
    (ach.length ? '<div class="achlist">' + ach.join('') + '</div>' : '') +
    (dr ? '<div class="tblock"><p class="tsum">' + (lit.length ? '这些字你都会写啦！' : '写字有点难，多练练就会！') + '</p>' + (lit.length ? '<div class="litrow">' + lit.map(function (c) { return '<span class="litc">' + esc(c) + '</span>'; }).join('') + '</div>' : '') +
      (dr.wrong.length ? '<p class="tsum small">“' + esc(dr.wrong.join('')) + '”还要再练练，米迪过几天再来听写。</p>' : '') + '</div>' : '') +
    (tr ? '<div class="tblock"><p class="tsum">' + (lit.length ? '这些字你都认出来啦！' : '这次的字有点难，没关系！') + '</p>' : '') +
    (lit.length && !dr ? '<div class="litrow">' + lit.map(function (c) { return '<span class="litc">' + esc(c) + '</span>'; }).join('') + '</div>' : '') +
    (tr && tr.known.length ? '<p class="tsum small">还有 ' + tr.known.length + ' 个没学过的字你也认识，直接点亮成星星啦！</p>' : '') +
    (tr && tr.weak.length ? '<p class="tsum small">' + tr.weak.length + ' 个字还要再练练，米迪会让它们早点再来找你。</p>' : '') + (tr ? '</div>' : '') +
    (daily && lit.length ? quizParentHTML(pick(lit)) : '') +
    fuel +
    badges.map(function (b) { return '<div class="newthing">' + medalSVG(b, true) + '<div>获得新奖章：' + esc(b.name) + '<br><small class="muted">' + esc(b.desc) + '</small></div></div>'; }).join('') +
    (session.mode === 'rescue' ? '<p class="tsum small">' + (left ? '还有 ' + left + ' 颗快熄灭的星星' : '星空全都亮起来啦！') + '</p>' : '') +
    (more ? '<div class="row center">' + more + '</div>' : '') +
    '</main><footer class="s2foot">' + bud + '<button class="nextb homego" data-a="home" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="#fff"/></svg></button></footer></div>';
  later(function () { speak(session ? session.say : '真棒'); }, 500);
  if (daily) later(openChest, 6000);
}

/* ---------- 星图 ---------- */
/* 星图：每课是一个星座；星星亮度 = 记得多牢；该复习的星星会变暗闪烁（快熄灭了） */
function constellation(L, open, n0) {
  const cs = L.chars, n = cs.length, rows = n > 8 ? 2 : 1, per = Math.ceil(n / rows);
  const pts = cs.map(function (c, i) {
    const r = Math.floor(i / per), j = i % per, cols = Math.min(per, n - r * per);
    const xr = r % 2 ? (cols - 1 - j) : j;   // 第二行反向，连线像 S 形
    const x = cols === 1 ? 50 : 8 + xr * (84 / (cols - 1));
    const y = (rows === 1 ? 50 : r === 0 ? 30 : 72) + (j % 2 ? -10 : 10) * (rows === 1 ? 1.6 : 1);
    return [x, y];
  });
  const h = rows === 1 ? 150 : 250;
  return '<div class="cst" style="height:' + h + 'px"><svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true"><polyline points="' + pts.map(function (p) { return p[0].toFixed(1) + ',' + p[1].toFixed(1); }).join(' ') + '" fill="none" stroke="' + (open ? 'rgba(255,210,63,.45)' : 'rgba(90,99,184,.6)') + '" stroke-width="2.2" vector-effect="non-scaling-stroke" stroke-dasharray="' + (open ? '0' : '4 6') + '"/></svg>' +
    cs.map(function (c, i) { return '<span class="cpt" style="left:' + pts[i][0].toFixed(1) + '%;top:' + pts[i][1].toFixed(1) + '%">' + starBtn(c, !open && lv(c) === 0, n0 + i) + '</span>'; }).join('') + '</div>';
}
function showMap(bid) {
  clearTimers(); screen = 'map'; engineScene('map');
  const L0 = LESSONS[S.progress];
  mapBook = bid || mapBook || (L0 ? L0.book : '1a');
  if (mapBook === 'custom' && !S.custom.length) mapBook = L0 ? L0.book : '1a';
  const due = dueList().length, lit = learnedList().length;
  let n = 0;
  app.innerHTML = '<div class="m2"><header class="s2top"><button class="homeb" data-a="home" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button><h2 class="m2t">我的星空</h2><span class="s2stars">' + ICO.star + '<b>点亮 ' + lit + ' 颗</b></span></header>' +
    (due ? '<div class="rescue"><span class="fadedemo st l2 fading" aria-hidden="true">字</span><p><b>' + due + ' 颗星星快熄灭了！</b><br><small>复习一下，它们就会重新亮起来</small></p>' + '<button class="btn go" data-a="rescue">' + (due > RESCUE_N ? '先救 ' + RESCUE_N + ' 颗' : '去救它们') + '</button>' + '</div>' : '') +
    bookPickerHTML(mapBook, 'mapbook', 'm2tabs') +
    '<main class="m2list">' + (typeof poemShelfHTML === 'function' ? poemShelfHTML(mapBook) : '') + lessonsOf(mapBook).map(function (L) {
      const open = lessonOpen(L), litN = L.chars.filter(function (c) { return lv(c) > 0; }).length;
      if (!open && litN) {   // 提前探险学过的课：显示学过的星星，没学的还是锁着
        const h2 = '<section class="cs ahead"><div class="csh"><b>' + esc(L.name) + '</b><small>提前探险 · ' + litN + ' / ' + L.chars.length + ' 颗点亮</small></div>' + constellation(L, false, n) + '</section>' + storyCardHTML(L);
        n += L.chars.length; return h2;
      }
      if (!open) return '<section class="cs locked"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="10" width="14" height="10" rx="2" fill="#3B44A0"/><path d="M8 10V7a4 4 0 018 0v3" fill="none" stroke="#3B44A0" stroke-width="2.4"/></svg><div><b>' + esc(L.name) + '</b><small>火箭飞到这里，就能看见这片星空</small></div></section>';
      const h = '<section class="cs' + (L.idx === S.progress ? ' cur' : '') + '"><div class="csh"><b>' + esc(L.name) + '</b><small>' + (L.idx === S.progress ? '正在学 · ' : '') + litN + ' / ' + L.chars.length + ' 颗点亮</small></div>' + constellation(L, open, n) + '</section>' + storyCardHTML(L);
      n += L.chars.length; return h;
    }).join('') + '</main>' + '<footer class="m2leg">' + stageLegend() + '<p><span class="st l2 fading" style="--z:30px">字</span>一闪一闪变暗 = 快熄灭了，该复习啦</p></footer></div>';
  later(function () { speak(due ? '有 ' + due + ' 颗星星快熄灭了，去救救它们吧！' : '这是你的星空，点一颗星星听一听。'); }, 400);
  // 有快熄灭的星星时停在最上面：米迪说“去救救它们吧”，按钮要看得见
  const cur0 = $('.cs.cur'); if (cur0 && !due) later(function () { cur0.scrollIntoView({ block: 'center' }); }, 60);
}
/* ---------- 勋章与外星装扮 ---------- */
function showBadges(tab) {
  clearTimers();
  badgeTab = (tab === 'friends') ? 'friends' : 'medals';
  screen = 'badges'; engineScene('badges');
  const nb = BADGES.filter(function (b) { return S.badges[b.id]; }).length;
  const got = visitorsFor(S.stars), nv = nextVisitor(), prev = got.length ? got[got.length - 1].thr : 0;
  const fpct = nv ? Math.round((S.stars - prev) / (nv.thr - prev) * 100) : 100;
  const nt = (S.treasure || []).length;
  const tabs = '<div class="btabs" role="tablist">' +
    '<button class="tab btab' + (badgeTab === 'medals' ? ' on' : '') + '" data-a="btab" data-t="medals">' + ICO.medal + '<span>我的奖章 <b>' + nb + '/' + BADGES.length + '</b></span></button>' +
    '<button class="tab btab' + (badgeTab === 'friends' ? ' on' : '') + '" data-a="btab" data-t="friends">' + alienSVG(Math.max(0, got.length - 1)) + '<span>朋友与装扮 <b>' + nt + '/' + TREASURE.length + '</b></span></button>' +
    '</div>';
  let body = '';
  if (badgeTab === 'medals') {
    const kn = knownCount(), r = rankOf(kn), nr = nextRankOf(kn), sk = streakNow();
    const rpct = nr ? Math.round((kn - r.min) / (nr.min - r.min) * 100) : 100;
    const rankCard = '<div class="panel rankcard"><div class="rhead"><div><span class="rtag big" style="--rc:' + r.c + '">' + esc(r.name) + '</span>' +
      '<p class="rsub">已认识 <b>' + kn + '</b> 字 · 连续打卡 <b>' + sk + '</b> 天' + (S.stat.bestStreak > sk ? '（最高 ' + S.stat.bestStreak + ' 天）' : '') + '</p></div>' +
      '<span class="rnext">' + (nr ? '再认 ' + (nr.min - kn) + ' 字升「' + esc(nr.name) + '」' : '已达最高头衔！') + '</span></div>' +
      '<span class="tank"><i style="width:' + rpct + '%;background:' + r.c + '"></i></span></div>';
    body = rankCard + '<div class="medals">' + BADGES.map(function (b) {
      const on = !!S.badges[b.id];
      return '<div class="panel medal' + (on ? '' : ' off') + '">' + medalSVG(b, on) + '<b>' + esc(b.name) + '</b><small>' + esc(b.desc) + (on ? '<br>' + esc(S.badges[b.id]) : '') + '</small></div>';
    }).join('') + '</div>';
  } else {
    const hatName = S.hat ? (TREASURE.filter(function (x) { return x.id === S.hat; })[0] || {}).name : '';
    const paintName = S.paint ? (TREASURE.filter(function (x) { return x.id === S.paint; })[0] || {}).name : '';
    const dressCard = '<div class="panel dresscard">' +
      '<div class="dshow"><span class="dmidi">' + wearHat(mascotSVG('joy')) + '</span><span class="drk">' + rocketIconSVG(S.paint) + '</span></div>' +
      '<div class="dinfo"><b>' + (nv ? '再得 ' + (nv.thr - S.stars) + ' 颗星星，「' + esc(nv.name) + '」就来做客啦！' : '9 位外星朋友全都来做客啦！') + '</b>' +
      '<span class="tank"><i style="width:' + fpct + '%"></i></span>' +
      '<small class="muted">当前装扮：' + (hatName ? esc(hatName) : '没戴帽子') + ' · ' + (paintName ? esc(paintName) : '经典红白火箭') + '</small></div></div>';
    body = dressCard +
      '<h3 class="bsec">外星朋友 <small class="muted">' + got.length + ' / ' + ALIENS.length + '</small></h3><div class="fgrid">' + ALIENS.map(function (a, i) {
        const ok = S.stars >= a.thr;
        return '<div class="fr' + (ok ? '' : ' no') + '">' + alienSVG(i) + '<b>' + (ok ? esc(a.name) : '？') + '</b>' + (ok ? '<small>来做客啦</small>' : '<small>' + a.thr + ' 颗星星</small>') + '</div>';
      }).join('') + '</div>' +
      '<h3 class="bsec">宝箱收藏 <small class="muted">' + nt + ' / ' + TREASURE.length + '（点帽子或火箭换装）</small></h3><div class="tgrid">' + TREASURE.map(function (t) {
        const has = (S.treasure || []).indexOf(t.id) >= 0;
        const isHat = t.k === 'hat', isPaint = t.k === 'paint';
        const on = (isHat && S.hat === t.id) || (isPaint && S.paint === t.id);
        const attr = isHat ? ' data-a="wear" data-h="' + t.id + '"' : isPaint ? ' data-a="paint" data-p="' + t.id + '"' : '';
        const tip = isHat ? (on ? '（戴着）' : '（点我戴上）') : isPaint ? (on ? '（用着）' : '（点我换上）') : '';
        return has ? '<button class="tr' + (on ? ' on' : '') + '"' + attr + ' aria-label="' + esc(t.name) + '">' + treasureSVG(t) + '<small>' + esc(t.name) + tip + '</small></button>'
          : '<span class="tr no" aria-label="还没开到">？</span>';
      }).join('') + '</div>';
  }
  const rightPill = badgeTab === 'friends' ? (ICO.star + '<b>' + starsLeft() + '</b>') : (ICO.medal + '<b>' + nb + ' / ' + BADGES.length + '</b>');
  app.innerHTML = '<div class="m2" style="padding-bottom:0;min-height:0"><header class="s2top"><button class="homeb" data-a="home" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button><h2 class="m2t">' + (badgeTab === 'friends' ? '朋友与装扮' : '我的奖章') + '</h2><span class="s2stars">' + rightPill + '</span></header></div>' +
    '<main class="wrap">' + tabs + body + '</main>';
  window.scrollTo(0, 0);
}
/* ---------- 看一个字 ---------- */
function lookModal(c) {
  const x = info(c), L = LESSONS[CH[c] ? CH[c].lesson : -1];
  modal('<div class="holo" style="--s:min(54vw,210px)"><span>' + esc(c) + '</span></div><div class="py">' + esc(x.py) + '</div>' + sayBtn(c, '听读音', false) + extraHTML(c) +
    '<p class="small muted">' + STAGE[lv(c)] + (canWrite(c) ? ' · ✏️ 会写了' : '') + ' · 下次复习：' + nextLabel(c) + (L ? ' · ' + esc(L.bookName + ' ' + L.name) : '') + '</p><div class="row"><button class="btn ghost" data-a="mclose">关上</button></div>', true);
  later(function () { sayChar(c); }, 250);
}

/* ---------- 弹窗、提示 ---------- */
function modal(html, center) { maskEl.innerHTML = '<div class="modal' + (center ? ' center' : '') + '" role="dialog" aria-modal="true">' + html + '</div>'; maskEl.hidden = false; }
function closeModal() { maskEl.hidden = true; maskEl.innerHTML = ''; }
function confirmBox(msg, okText, fn) { pendingOk = fn; modal('<p style="font-size:19px">' + esc(msg) + '</p><div class="row"><button class="btn go" data-a="mok">' + esc(okText) + '</button><button class="btn ghost" data-a="mclose">取消</button></div>', true); }
function toast(t, ms) { const el = $('#toast'); el.textContent = t; el.classList.add('on'); clearTimeout(toastT); toastT = setTimeout(function () { el.classList.remove('on'); }, ms || 2400); }
/* 自动测试用（只读状态） */
window.__midi = { tr: TR, cur: function () { return cur(); }, readWord: readWord, S: function () { return S; }, session: function () { return session; }, run: function (code) { return eval(code); } };
