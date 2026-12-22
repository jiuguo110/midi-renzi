/* ========== 工具 ========== */
function $(s) { return document.querySelector(s); }
function $$(s) { return Array.prototype.slice.call(document.querySelectorAll(s)); }
function pad(n) { return (n < 10 ? '0' : '') + n; }
function ymd(d) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); }
function today() { return ymd(new Date()); }
function addDays(s, n) { const a = s.split('-').map(Number); return ymd(new Date(a[0], a[1] - 1, a[2] + n)); }
function diffDays(a, b) { const x = a.split('-').map(Number), y = b.split('-').map(Number); return Math.round((Date.UTC(y[0], y[1] - 1, y[2]) - Date.UTC(x[0], x[1] - 1, x[2])) / 864e5); }
function shuffle(a) { a = a.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); const t = a[i]; a[i] = a[j]; a[j] = t; } return a; }
function pick(a) { return a[Math.floor(Math.random() * a.length)]; }
function clamp(v, a, b) { return Math.max(a, Math.min(b, v)); }
function esc(s) { return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]; }); }
function hanOnly(t) { const out = []; Array.from(t || '').forEach(function (c) { if (/[㐀-鿿]/.test(c) && out.indexOf(c) < 0) out.push(c); }); return out; }
let timers = [];
function later(f, ms) { timers.push(setTimeout(f, ms)); }
function clearTimers() { timers.forEach(clearTimeout); timers = []; if (typeof asrStop === 'function') asrStop(); }

/* ========== 字库和课本 ========== */
const CH = {};          // 字 -> 拼音、组词、图片、记一记、多音字、第一次出现的课
const LESSONS = [];     // 所有课，按课本顺序
CHAR_RAW.split('\n').forEach(function (line) {
  if (!line) return;
  const p = line.split('|');
  CH[p[0]] = { c: p[0], py: p[1] || '', words: p[2] ? p[2].split(',') : [], emoji: p[3] || '', story: p[4] || '', alt: p[5] ? p[5].split(';') : [], wpy: p[6] ? p[6].split(',') : [] };
});
BOOKS.forEach(function (b) {
  b.units.forEach(function (u) {
    u.lessons.forEach(function (l) {
      const L = { id: b.id + '-' + LESSONS.length, book: b.id, bookName: b.name, unit: u.name, name: l[0], chars: Array.from(l[1]), idx: LESSONS.length };
      LESSONS.push(L);
      L.chars.forEach(function (c) { if (CH[c] && CH[c].lesson === undefined) { CH[c].lesson = L.idx; CH[c].book = b.id; } });
    });
  });
});
const BASE_LESSONS = LESSONS.length;
const TEXT_CHARS = Object.keys(CH).length;
function rebuildCustom() {
  LESSONS.length = BASE_LESSONS;
  (S.custom || []).forEach(function (g, i) {
    const chars = hanOnly(g.chars);
    chars.forEach(function (c) { if (!CH[c]) CH[c] = { c: c, py: '', words: [], emoji: '', story: '', alt: [] }; });
    LESSONS.push({ id: 'c-' + i, book: 'custom', bookName: '自定义字组', unit: '自定义字组', name: g.name || ('字组' + (i + 1)), chars: chars, idx: LESSONS.length, custom: true, ci: i });
  });
}
function allBooks() { const l = BOOKS.map(function (b) { return { id: b.id, name: b.name }; }); if (S.custom.length) l.push({ id: 'custom', name: '自定义字组' }); return l; }
function lessonsOf(bid) { return LESSONS.filter(function (L) { return L.book === bid; }); }
function info(c) { const b = CH[c] || { c: c, py: '', words: [], emoji: '', story: '', alt: [] }; const e = S.edits[c]; return e ? Object.assign({}, b, e) : b; }
/* 组词的拼音：内置词用整理好的拼音（多音字按词读），家长改过的词按单字拼音拼起来 */
function wordPy(c, w) {
  const b = CH[c], i = b ? b.words.indexOf(w) : -1;
  if (i >= 0 && b.wpy && b.wpy[i]) return b.wpy[i];
  return Array.from(w).map(function (ch) { return /[\u3400-\u9fff]/.test(ch) ? info(ch).py : ''; }).filter(Boolean).join(' ');
}
/* 拼音显示：learn 学习和看字时显示（题目里不显示）；all 全部显示；off 不显示 */
function pyShow(where) { const m = S.settings.pinyin; if (m !== 'off' && where === 'quiz' && level() === 0) return true; return m === 'all' || (m === 'learn' && where === 'learn'); }
function lessonLabel(i) { const L = LESSONS[i]; return L ? L.bookName + ' · ' + L.name : ''; }

/* ========== 保存 ========== */
const KEY = 'midi-renzi-v1', OLDKEY = 'shizi-garden-v1';
const NSTORE = window.AndroidStore || null;
/* 多个孩子：W.kids 里每个孩子一份完整进度，S 是正在学习的那个孩子 */
let S = null, W = null, storageOK = true;
const KID_COLORS = ['#FF8FB1', '#4CC9F0', '#3DDC97', '#FFB347', '#B79CFF', '#FF6B6B'];
function kidId() { return 'k' + Date.now().toString(36) + Math.floor(Math.random() * 1e4).toString(36); }
function fresh() {
  return {
    v: 1, name: '', progress: 0, onboarded: false, id: kidId(), color: 0,
    settings: { newPerDay: 5, maxReview: 20, audio: true, rate: 0.8, sfx: true, preview: false, pinyin: 'learn', asr: true, dailyDict: 2, reviewDay: 0 },
    cards: {}, stars: 0, streak: 0, lastDone: '', log: {}, badges: {}, paint: '',
    stat: { sessions: 0, bestStreak: 0, bestCombo: 0, perfect: 0, place: 0, early: 0 },
    custom: [], edits: {}, wishes: [], redeems: [], spent: 0
  };
}
function merge(o) {
  const b = fresh();
  for (const k in o) b[k] = o[k];
  b.settings = Object.assign(fresh().settings, o.settings || {});
  b.stat = Object.assign(fresh().stat, o.stat || {});
  ['cards', 'log', 'badges', 'edits'].forEach(function (k) { if (!b[k] || typeof b[k] !== 'object' || Array.isArray(b[k])) b[k] = {}; });
  if (!Array.isArray(b.custom)) b.custom = [];
  b.progress = clamp(+b.progress || 0, 0, BASE_LESSONS - 1);
  if (!b.id) b.id = kidId();
  if (!(b.color >= 0)) b.color = 0;
  if (!b.syncAt) b.syncAt = today();
  if (!b.wcSince) b.wcSince = today();   // 2.5 起记录答错的字
  if (!Array.isArray(b.wishes)) b.wishes = [];   // 2.5 心愿单
  if (!Array.isArray(b.redeems)) b.redeems = [];
  b.spent = Math.max(0, +b.spent || 0);
  return b;
}
function load() {
  let raw = null;
  if (NSTORE) { try { raw = NSTORE.get() || null; } catch (e) { } }
  try { if (!raw) raw = localStorage.getItem(KEY); localStorage.setItem(KEY + '-t', '1'); localStorage.removeItem(KEY + '-t'); } catch (e) { storageOK = false; }
  if (NSTORE) storageOK = true;
  let o = null;
  if (raw) { try { o = JSON.parse(raw); } catch (e) { } }
  if (o && Array.isArray(o.kids) && o.kids.length) {
    W = { v: 2, cur: 0, kids: o.kids.map(merge) };
    W.cur = clamp(+o.cur || 0, 0, W.kids.length - 1);
    S = W.kids[W.cur];
  } else {
    // 1.x / 2.0 的存档只有一个孩子：原样变成第一个账号
    S = o && typeof o === 'object' ? merge(o) : fresh();
    W = { v: 2, cur: 0, kids: [S] };
    if (!o) migrateOld();
    else save();
  }
  if (!S.id) S.id = kidId();
  rebuildCustom();
}
/* 切换、添加、删除孩子 */
function switchKid(i) {
  if (!W.kids[i]) return;
  save(); W.cur = i; S = W.kids[i]; rebuildCustom(); save();
  REST.warned = REST.warnSay = false;   // “再玩一分钟”的提醒每个孩子各算各的
}
function addKid() {
  const keep = ['audio', 'rate', 'sfx', 'asr', 'pinyin'], k = fresh();
  keep.forEach(function (x) { k.settings[x] = S.settings[x]; });
  k.id = kidId();
  const used = W.kids.map(function (x) { return x.color; });
  k.color = KID_COLORS.findIndex(function (c, i) { return used.indexOf(i) < 0; }); if (k.color < 0) k.color = W.kids.length % KID_COLORS.length;
  save(); W.prevCur = W.cur; W.kids.push(k); W.cur = W.kids.length - 1; S = k; rebuildCustom(); save();
  return k;
}
function removeKid(i) {
  if (W.kids.length <= 1 || !W.kids[i]) return false;
  const curId = S.id;
  W.kids.splice(i, 1);
  let j = W.kids.findIndex(function (x) { return x.id === curId; }); if (j < 0) j = 0;
  W.cur = j; S = W.kids[j]; rebuildCustom(); save();
  return true;
}
function kidName(k) { return k.name || '小朋友'; }
function kidAva(k, cls) { return '<span class="ava' + (cls ? ' ' + cls : '') + '" style="--kc:' + KID_COLORS[(k.color || 0) % KID_COLORS.length] + '">' + esc(Array.from(k.name || '米')[0]) + '</span>'; }
function save() {
  if (W) W.kids[W.cur] = S;
  const j = JSON.stringify(W || S);
  if (NSTORE) { try { NSTORE.set(j); } catch (e) { } }
  try { localStorage.setItem(KEY, j); } catch (e) { if (!NSTORE) storageOK = false; }
}
/* 从上一版“识字小花园”搬进度 */
function migrateOld() {
  let o = null;
  try { o = JSON.parse(localStorage.getItem(OLDKEY) || 'null'); } catch (e) { }
  if (!o || !o.chars) return;
  S.name = o.name || '';
  if (o.settings) { S.settings.audio = o.settings.audio !== false; S.settings.rate = o.settings.rate || 0.8; }
  S.stars = o.stars || 0; S.streak = o.streak || 0; S.lastDone = o.lastDone || '';
  const extra = []; let maxL = 0;
  Object.keys(o.chars).forEach(function (c) {
    const x = o.chars[c];
    if (x.level > 0) S.cards[c] = { l: x.level, d: x.due || today(), r: x.right || 0, w: x.wrong || 0, s: x.since || '' };
    if (CH[c] && CH[c].lesson !== undefined) { if (x.level > 0) maxL = Math.max(maxL, CH[c].lesson); } else extra.push(c);
  });
  if (extra.length) S.custom.push({ name: '以前添加的字', chars: extra.join('') });
  S.progress = maxL; S.onboarded = true;
  save();
}

/* ========== 星星等级和复习 ========== */
const INTERVALS = [0, 1, 2, 4, 7, 15, 30], MAX_LEVEL = 6;
const STAGE = ['星尘', '小星星', '小星星', '亮星星', '亮星星', '大星星', '星球'];
const STAGE_LV = [0, 1, 3, 5, 6];
function lv(c) { const k = S.cards[c]; return k ? k.l : 0; }
function cardOf(c) { return S.cards[c] || (S.cards[c] = { l: 0, d: '', r: 0, w: 0, s: '' }); }
function grade(c, ok) {
  const k = cardOf(c), t = today();
  if (ok) { k.l = Math.min(MAX_LEVEL, k.l + 1); k.d = addDays(t, INTERVALS[k.l]); }
  else { k.l = Math.max(1, k.l - 2); k.d = addDays(t, 1); }
}
function learnNew(c) { const k = cardOf(c); if (k.l === 0) { k.l = 1; k.d = addDays(today(), 1); k.s = today(); return true; } return false; }
function maxUnlocked() { return Math.min(BASE_LESSONS - 1, S.progress + (S.settings.preview ? 1 : 0)); }
function lessonOpen(L) { return L.custom || L.idx <= maxUnlocked(); }
function unlockedChars() {
  const seen = {}, out = [];
  LESSONS.forEach(function (L) { if (lessonOpen(L)) L.chars.forEach(function (c) { if (!seen[c]) { seen[c] = 1; out.push(c); } }); });
  return out;
}
/* 新字队列：优先当前课（含预习下一课），再补前面摸底标过“不认识”的漏字，再接自定义字组；
   跳过的整课不挡路，由家长在“课本进度”里按需补学、摸底或设为满级星球 */
/* 今天学的新字：这一课（和预习的下一课）剩的不够 n 个，就从后面的课接着补，不让孩子一天只有一两个新字。
   家长关了“自动进入下一课”就不补 */
function dailyNew(n) {
  const q = newQueue(), seen = {};
  if (q.length < n && S.settings.auto !== false) {
    q.forEach(function (c) { seen[c] = 1; });
    for (let i = maxUnlocked() + 1; i < BASE_LESSONS && q.length < n; i++) LESSONS[i].chars.forEach(function (c) { if (!seen[c] && lv(c) === 0) { seen[c] = 1; q.push(c); } });
  }
  return q.slice(0, n);
}
function newQueue() {
  const seen = {}, out = [], hi = maxUnlocked();
  function push(c) { if (!seen[c] && lv(c) === 0) { seen[c] = 1; out.push(c); } }
  for (let i = S.progress; i <= hi; i++) LESSONS[i].chars.forEach(push);
  for (let i = 0; i < S.progress; i++) LESSONS[i].chars.forEach(function (c) {
    const k = S.cards[c];
    if (k && k.l === 0 && k.p) push(c);
  });
  for (let i = BASE_LESSONS; i < LESSONS.length; i++) LESSONS[i].chars.forEach(push);
  return out;
}
/* 每两周提醒家长对一下学校进度 */
function syncDue() { return !!(S.onboarded && S.syncAt && diffDays(S.syncAt, today()) >= 14); }
function learnedList() { return Object.keys(S.cards).filter(function (c) { return S.cards[c].l > 0; }); }
function dueList() {
  const t = today();
  return learnedList().filter(function (c) { return S.cards[c].d && S.cards[c].d <= t; })
    .sort(function (a, b) {
      // 昨天刚学的、刚答错的（1～2 级）最容易忘，先复习；其他的谁拖得最久谁先来。
      // 以前只按日期排：积压几十个时，新学的字排在最后，好几天都轮不到第一次复习
      const x = S.cards[a], y = S.cards[b], fx = x.l <= 2 ? 0 : 1, fy = y.l <= 2 ? 0 : 1;
      return fx - fy || (x.d < y.d ? -1 : x.d > y.d ? 1 : x.l - y.l);
    });
}
/* 今天的航线已经做掉多少（中途退出再进来时要扣掉，不然又给一整份）：n 新字、r 复习、w 写字 */
function dayDone() { const x = S.dayDone; return x && x.d === today() && S.lastDone !== today() ? x : { n: 0, r: 0, w: 0 }; }
function dayDoneAdd(k) { const t = today(); if (!S.dayDone || S.dayDone.d !== t) S.dayDone = { d: t, n: 0, r: 0, w: 0 }; S.dayDone[k]++; }
/* 当前课的字都学过了，就自动进入下一节还有未点亮字的课（跳过已学完的课；家长可在“课本进度”里关掉） */
function autoAdvance() {
  if (S.settings.auto === false) return false;
  let moved = false, guard = 0;
  while (!newQueue().length && S.progress < BASE_LESSONS - 1 && guard++ < BASE_LESSONS) { S.progress++; moved = true; }
  if (moved) save();
  return moved;
}
/* 每天的题量上限：按年级，家长可改。新字一个算 4 题（认、练一练、找字、读），复习字一题，听写一题算 2 题 */
const CAP_MAX = 60;   // “自动”时一天最多这么多题（孩子实际一题约 14 秒，60 题大约 14 分钟）
const MIN_NEW = 5;    // 每天至少学几个新字（家长选 3 个就是 3 个）
function dailyCap() { const v = +S.settings.dailyCap; if (v > 0) return v; const g = curGrade(); return g <= 1 ? 25 : g <= 2 ? 30 : 36; }
/* 复习日：每周一天不学新字，只复习、多写几个、把不牢的字擦亮（家长可选周六/周日/关） */
/* 复习日：这天只复习不学新字。可没有什么可复习的时候（比如周日刚装好、第一天），照常学新字，不然孩子第一天就没事做 */
function isReviewDay() {
  const v = S.settings.reviewDay == null ? 0 : +S.settings.reviewDay;
  if (!(v >= 0 && new Date().getDay() === v)) return false;
  return dueList().length > 0 || slipList().length > 0 || weakList({}).length > 0;
}
function reviewDayName() { const v = S.settings.reviewDay == null ? 0 : +S.settings.reviewDay; return v < 0 ? '' : '周' + '日一二三四五六'.charAt(v); }
/* 听写写错、还没在认字里再练过的字（写错的第二天出“长得像的字”来辨一辨） */
function slipList() { const t = today(); return learnedList().filter(function (c) { const k = S.cards[c]; return k.ws && k.ws < t; }); }
/* 不牢的字：还没到复习日子，但等级低或错过的 */
function weakList(excl) {
  return learnedList().filter(function (c) { const k = S.cards[c]; return !excl[c] && (k.l <= 3 || k.w > 0); })
    .sort(function (a, b) { const x = S.cards[a], y = S.cards[b]; return (x.l - y.l) || (y.w - x.w); });
}
function plan() {
  autoAdvance();
  const rd = isReviewDay(), all = dueList();
  let cap = dailyCap();
  let due = all.slice(0, S.settings.maxReview);
  let n = rd ? 0 : S.settings.newPerDay;
  // 要复习的字积压多了就少学点新字，但至少留家长选的一半（以前一律压到 2 个，积压不散就天天只有 2 个新字）
  if (due.length >= 15) n = Math.ceil(n / 2); else if (due.length >= 10) n = Math.ceil(n * .7);
  const least = Math.min(MIN_NEW, S.settings.newPerDay, level() === 0 ? 3 : 99);   // 保证的新字数，积压再多也不少于它
  if (!rd) n = Math.max(n, least);
  if (level() === 0) n = Math.min(n, 3);
  const inDue = {}; due.forEach(function (c) { inDue[c] = 1; });
  const slip = slipList().filter(function (c) { return !inDue[c]; }).slice(0, 3);
  const dw = typeof dailyDictWant === 'function' ? dailyDictWant() : 0;
  // 先保证至少 8 个复习字（昨天写错要辨一辨的也算，不够 8 个就全留），剩下的给新字；超出上限的复习字顺延到明天
  const keep = Math.min(due.length, Math.max(0, 8 - slip.length));
  // “自动”：新字 + 到期的复习字（不超过“每天最多复习”）+ 写字，加起来有多少做多少，最多 CAP_MAX 题
  const autoCap = !(+S.settings.dailyCap > 0);
  if (autoCap) cap = Math.max(cap, Math.min(CAP_MAX, n * 4 + due.length + slip.length + dw * 2));
  const room = cap - dw * 2 - slip.length;
  n = Math.max(0, Math.min(n, Math.floor((room - keep) / 4)));
  if (!rd && (autoCap || cap >= 30)) n = Math.max(n, least);   // 家长把题量压到 20 题时照家长的
  if (!rd && n === 0 && S.settings.newPerDay > 0 && due.length < room) n = 1;
  const dd = dayDone(), used = Math.min(n, dd.n) * 4 + dd.r;   // 今天这一趟已经做掉的
  n = Math.max(0, n - dd.n);
  if (dd.N != null && (dd.n || dd.r) && dd.npd === S.settings.newPerDay) n = Math.min(n, Math.max(0, dd.N - dd.n));
  // 2.6 的新题顶替旧题，总量不变：词语小游戏、读一读的短句各占 2 道复习题的位置（拼字只是换题型，不占）
  const game = !rd && typeof todayGame === 'function' ? todayGame() : '';
  const sentOn = !rd && n > 0 && S.settings.sent !== false && typeof sentFor === 'function' && !!sentFor(dailyNew(n));   // 有合适的句子才让位置
  const xtra = (game === 'word' ? 2 : 0) + (sentOn ? 2 : 0);
  due = due.slice(0, Math.max(rd || cap < 30 ? 0 : Math.max(0, 5 - dd.r), room - used - n * 4 - xtra));   // 题量再紧也至少复习 5 个（家长压到 20 题时除外）
  // 拼字日：复习字里一个能拼的都没有，就从学过的能拼的字里挑 1～2 个（等级低的先），占复习题的位置，总题量不变
  let pzx = [];
  if (game === 'pin' && typeof pzOK === 'function' && !due.some(pzOK)) {
    const skip = {}; due.concat(slip, dailyNew(n)).forEach(function (c) { skip[c] = 1; });
    pzx = shuffle(pzPool().filter(function (c) { return !skip[c]; })).sort(function (a, b) { return lv(a) - lv(b); }).slice(0, 2);
    const over = used + n * 4 + due.length + xtra + pzx.length - room;
    if (over > 0) due = due.slice(0, Math.max(Math.min(due.length, 5), due.length - over));   // 只在超出题量时让位置，家长设的上限不破
  }
  let weak = [];
  if (rd) { due.forEach(function (c) { inDue[c] = 1; }); slip.forEach(function (c) { inDue[c] = 1; }); weak = weakList(inDue).slice(0, Math.max(0, Math.min(15, room - used - due.length))); }
  return { due: due, nw: dailyNew(n), cap: cap, slip: slip, weak: weak, review: rd, game: game, xtra: xtra + pzx.length, pzx: pzx, later: Math.max(0, Math.min(all.length, S.settings.maxReview) - due.length), part: !!(dd.n || dd.r || dd.w) };
}
/* 今天的航线大约几分钟：按孩子最近 7 天实际一题用几秒算（没有记录按 22 秒），听写一题算两题 */
function secPerQ() {
  let a = 0, s = 0; const t = today();
  for (let i = 0; i < 7; i++) { const L = S.log[addDays(t, -i)]; if (L && L.a) { a += L.a; s += L.s || 0; } }
  return a >= 50 ? clamp(s / a, 10, 25) : 22;
}
function dayMinutes(p, dn) { return Math.max(2, Math.ceil(((p.nw.length * 4 + p.due.length + p.slip.length + p.weak.length + (p.xtra || 0)) + (dn || 0) * 2) * secPerQ() / 60)); }
/* 孩子自己选择多学：每天最多 EXTRA_MAX 次，每次 EXTRA_N 个字；
   这一课的新字学完了，就从后面最近的一课里取（提前探险），课本进度不变 */
const EXTRA_MAX = 2, EXTRA_N = 3;
function aheadLesson() {
  for (let i = maxUnlocked() + 1; i < BASE_LESSONS; i++) { const L = LESSONS[i]; if (L.chars.some(function (c) { return lv(c) === 0; })) return L; }
  return null;
}
function extraLeft() { const e = S.extra || {}; return e.d === today() ? Math.max(0, EXTRA_MAX - (e.n || 0)) : EXTRA_MAX; }
function extraPlan() {
  if (S.settings.more === false || extraLeft() <= 0) return null;
  let nw = newQueue().slice(0, EXTRA_N), L = null;
  if (!nw.length) { L = aheadLesson(); if (L) nw = L.chars.filter(function (c) { return lv(c) === 0; }).slice(0, EXTRA_N); }
  return nw.length ? { nw: nw, ahead: L } : null;
}
function noteAhead(L) { if (L && !(S.aheadMax >= L.idx)) S.aheadMax = L.idx; }
function extraUsed() { const t = today(); if (!S.extra || S.extra.d !== t) S.extra = { d: t, n: 0 }; S.extra.n++; }
/* ========== 小测验 ==========
   learned：学过的字，优先抽错过的、等级低的、快忘的；gN：N 年级课本里的字（包括还没在应用里学的） */
const GRADE_NAMES = ['', '一', '二', '三', '四', '五', '六'];
function gradeOf(bid) { return +String(bid).charAt(0) || 0; }
function curGrade() { const L = LESSONS[S.progress] || LESSONS[0]; return gradeOf(L.book) || 1; }
function gradesAvail() { const g = []; BOOKS.forEach(function (b) { const n = gradeOf(b.id); if (n && g.indexOf(n) < 0) g.push(n); }); return g; }
function testPool(kind) {
  if (kind === 'learned') {
    const L = learnedList(), t = today();
    const score = function (c) { const k = S.cards[c]; return (k.w - k.r * .3) * 2 + (6 - k.l) + (k.d && k.d <= t ? 3 : 0) + Math.random() * 2; };
    return L.sort(function (a, b) { return score(b) - score(a); }).slice(0, 15);
  }
  const g = +String(kind).slice(1), groups = [];
  LESSONS.forEach(function (L) {
    if (!L.custom && gradeOf(L.book) === g) {
      const qs = shuffle(L.chars.filter(function (c) { return CH[c] && CH[c].lesson === L.idx; }));
      if (qs.length) groups.push(qs);
    }
  });
  const out = [], G = groups.length;
  if (G >= 20) {
    for (let i = 0; i < 20; i++) {
      const a = Math.floor(i * G / 20), b = Math.max(a + 1, Math.floor((i + 1) * G / 20));
      const q = groups[a + Math.floor(Math.random() * (b - a))];
      if (q && q[0] && out.indexOf(q[0]) < 0) out.push(q[0]);
    }
  }
  let r = 0;
  while (out.length < 20 && r < 40 && G) {
    groups.forEach(function (q) { if (out.length < 20 && q[r] && out.indexOf(q[r]) < 0) out.push(q[r]); });
    r++;
  }
  return shuffle(out);
}
function testKindName(kind) { return kind === 'learned' ? '学过的字' : GRADE_NAMES[+String(kind).slice(1)] + '年级的字'; }
/* 测验结束：学过但答错的提前复习；没学过但认识的直接点亮；该复习又答对的算复习过 */
function applyTest(res, kind) {
  const t = today(), out = { known: [], weak: [] };
  Object.keys(res).forEach(function (c) {
    const ok = res[c], k = S.cards[c], learned = k && k.l > 0;
    if (learned && !ok) { k.l = Math.max(1, k.l - 1); k.d = addDays(t, 1); out.weak.push(c); }
    else if (learned && ok && k.d && k.d <= t) grade(c, true);
    else if (!learned && ok) { const kk = cardOf(c); kk.l = 3; kk.d = addDays(t, 4); kk.s = kk.s || t; kk.p = 1; out.known.push(c); }
    else if (!learned && !ok) out.weak.push(c);
  });
  const right = Object.keys(res).filter(function (c) { return res[c]; });
  if (!Array.isArray(S.tests)) S.tests = [];
  S.tests.unshift({ d: t, k: kind, n: Object.keys(res).length, ok: right.length, wrong: Object.keys(res).filter(function (c) { return !res[c]; }).join(''), known: out.known.length });
  S.tests = S.tests.slice(0, 40);
  S.stat.tests = (S.stat.tests || 0) + 1;
  return out;
}
/* 快速摸底：学校已经教过的课里，还没点亮、也没摸底过的字 */
function placeQueue() {
  const seen = {}, out = [];
  LESSONS.forEach(function (L) {
    if (!L.custom && L.idx < S.progress) L.chars.forEach(function (c) {
      if (seen[c]) return; seen[c] = 1;
      const k = S.cards[c];
      if (!k || (k.l === 0 && !k.p)) out.push(c);
    });
  });
  return out;
}
/* 某一册/某一课之前的未点亮字（帮高年级孩子或跳课家长一键设为满级星球） */
function priorBooks(bid) {
  const out = [];
  for (let i = 0; i < BOOKS.length; i++) { if (BOOKS[i].id === bid) break; out.push(BOOKS[i]); }
  return out;
}
function priorRangeLabel(bid) {
  const bs = priorBooks(bid);
  return bs.length === 1 ? bs[0].name : bs.length > 1 ? bs[0].name + '～' + bs[bs.length - 1].name : '';
}
function priorLessonsUnlit(idx) {
  const seen = {}, chars = [], lessons = [];
  for (let i = 0; i < idx && i < BASE_LESSONS; i++) {
    const L = LESSONS[i]; let has = false;
    L.chars.forEach(function (c) {
      if (lv(c) === 0) { has = true; if (!seen[c]) { seen[c] = 1; chars.push(c); } }
    });
    if (has) lessons.push(L);
  }
  return { chars: chars, lessons: lessons };
}
function priorUnlitChars(bid) {
  const first = lessonsOf(bid)[0];
  return first ? priorLessonsUnlit(first.idx).chars : [];
}
function masterBefore(idx) {
  const cs = priorLessonsUnlit(idx).chars, t = today();
  cs.forEach(function (c) { const k = cardOf(c); k.l = MAX_LEVEL; k.d = ''; k.s = k.s || t; k.p = 1; });
  if (cs.length) { checkBadges(); save(); }
  return cs.length;
}
function masterPrior(bid) {
  const first = lessonsOf(bid)[0];
  return first ? masterBefore(first.idx) : 0;
}
function knownCount() { return learnedList().length; }
function planetCount() { return learnedList().filter(function (c) { return S.cards[c].l >= MAX_LEVEL; }).length; }
/* 连续天数：每 7 天可以漏一天（graceOK 在 reward.js），漏的那天之后火苗还在 */
function streakNow() { if (!S.lastDone) return 0; const g = diffDays(S.lastDone, today()); return g <= 1 || (g === 2 && graceOK()) ? S.streak : 0; }
function nextLabel(c) {
  const k = S.cards[c];
  if (!k || k.l === 0) return '还没点亮';
  if (!k.d) return '已掌握';
  const d = diffDays(today(), k.d);
  return d <= 0 ? '今天' : d === 1 ? '明天' : d + ' 天后';
}

/* ========== 学习记录 ========== */
function logAdd(f) {
  const t = today(), L = S.log[t] || (S.log[t] = { a: 0, ok: 0, n: 0, s: 0, x: 0 });
  for (const k in f) L[k] = (L[k] || 0) + f[k];
}

/* 记下答错的字（家长周报“反复出错的字”用）：[次数, 错在哪, 和哪个字分不清] */
function logWrong(c, kind, o) {
  if (!c) return;
  const t = today(), L = S.log[t] || (S.log[t] = { a: 0, ok: 0, n: 0, s: 0, x: 0 });
  const w = L.wc || (L.wc = {}), e = w[c] || (w[c] = [0, kind, '']);
  e[0]++; e[1] = kind; if (o && o !== c) e[2] = o;
}
function wrongKind(t) { return { read: 'read', tone: 'sound', poly: 'sound', fill: 'use', homo: 'use', pz: 'part', strk: 'shape', nth: 'shape' }[t] || 'see'; }

/* ========== 勋章 ========== */
function bookDone(bid) {
  const b = BOOKS.filter(function (x) { return x.id === bid; })[0]; if (!b) return false;
  return LESSONS.filter(function (L) { return L.book === bid; }).every(function (L) { return L.chars.every(function (c) { return lv(c) > 0; }); });
}
function lessonsLit() { return LESSONS.filter(function (L) { return !L.custom && L.chars.every(function (c) { return lv(c) > 0; }); }).length; }
const BADGES = [
  { id: 'first', name: '第一次发射', desc: '完成第一次识字任务', tier: 'bronze', glyph: '1', test: function (x) { return x.sessions >= 1; } },
  { id: 's3', name: '连续 3 天', desc: '连续 3 天完成任务', tier: 'bronze', glyph: '3天', test: function (x) { return x.best >= 3; } },
  { id: 's7', name: '坚持一周', desc: '连续 7 天完成任务', tier: 'silver', glyph: '7天', test: function (x) { return x.best >= 7; } },
  { id: 's30', name: '月度宇航员', desc: '连续 30 天完成任务', tier: 'gold', glyph: '30天', test: function (x) { return x.best >= 30; } },
  { id: 'k50', name: '认识 50 字', desc: '点亮 50 颗星星', tier: 'bronze', glyph: '50', test: function (x) { return x.known >= 50; } },
  { id: 'k100', name: '认识 100 字', desc: '点亮 100 颗星星', tier: 'silver', glyph: '100', test: function (x) { return x.known >= 100; } },
  { id: 'k300', name: '认识 300 字', desc: '点亮 300 颗星星', tier: 'silver', glyph: '300', test: function (x) { return x.known >= 300; } },
  { id: 'k500', name: '认识 500 字', desc: '点亮 500 颗星星', tier: 'gold', glyph: '500', test: function (x) { return x.known >= 500; } },
  { id: 'k1000', name: '认识 1000 字', desc: '点亮 1000 颗星星', tier: 'gold', glyph: '1000', test: function (x) { return x.known >= 1000; } },
  { id: 'k1500', name: '认识 1500 字', desc: '点亮 1500 颗星星', tier: 'gold', glyph: '1500', test: function (x) { return x.known >= 1500; } },
  { id: 'k2000', name: '认识 2000 字', desc: '点亮 2000 颗星星', tier: 'gold', glyph: '2000', test: function (x) { return x.known >= 2000; } },
  { id: 'k2500', name: '认识 2500 字', desc: '点亮 2500 颗星星', tier: 'star', glyph: '2500', test: function (x) { return x.known >= 2500; } },
  { id: 'p1', name: '第一颗星球', desc: '有一个字长成星球（完全记住）', tier: 'star', glyph: '球', test: function (x) { return x.planets >= 1; } },
  { id: 'p50', name: '星球收藏家', desc: '50 个字长成星球', tier: 'star', glyph: '50', test: function (x) { return x.planets >= 50; } },
  { id: 'p200', name: '星系领航员', desc: '200 个字长成星球', tier: 'star', glyph: '200', test: function (x) { return x.planets >= 200; } },
  { id: 'c10', name: '十连击', desc: '一次任务里连续答对 10 个', tier: 'silver', glyph: '×10', test: function (x) { return x.combo >= 10; } },
  { id: 'perfect', name: '满分任务', desc: '一次任务全部答对（至少 10 题）', tier: 'gold', glyph: '满', test: function (x) { return x.perfect >= 1; } },
  { id: 'lesson', name: '点亮一课', desc: '一课的字全部点亮', tier: 'bronze', glyph: '课', test: function (x) { return x.lessons >= 1; } },
  { id: 'place', name: '摸底完成', desc: '完成一次快速摸底', tier: 'bronze', glyph: '探', test: function (x) { return x.place >= 1; } },
  { id: 'dict1', name: '听写小能手', desc: '完成一次听写', tier: 'bronze', glyph: '写', test: function (x) { return x.dicts >= 1; } },
  { id: 'dict10', name: '小小书法家', desc: '完成 10 次听写', tier: 'silver', glyph: '书', test: function (x) { return x.dicts >= 10; } },
  { id: 'test1', name: '测验小勇士', desc: '完成一次小测验', tier: 'bronze', glyph: '测', test: function (x) { return x.tests >= 1; } },
  { id: 'test10', name: '闯关高手', desc: '完成 10 次小测验', tier: 'silver', glyph: '闯', test: function (x) { return x.tests >= 10; } },
  { id: 'lvt1', name: '火箭测高', desc: '测一次“我认识多少字”', tier: 'bronze', glyph: '高', test: function (x) { return x.lvt >= 1; } },
  { id: 'story1', name: '小读者', desc: '自己读完一个小故事', tier: 'bronze', glyph: '读', test: function (x) { return x.stories >= 1; } },
  { id: 'story8', name: '故事大王', desc: '读完 8 个不同的小故事', tier: 'gold', glyph: '书', test: function (x) { return x.stories >= 8; } },
  { id: 'early', name: '早起的鸟儿', desc: '早上 8 点前完成任务', tier: 'silver', glyph: '早', test: function (x) { return x.early >= 1; } },
  { id: 'b1a', name: '一年级上册通关', desc: '一年级上册的字全部点亮', tier: 'gold', glyph: '一上', test: function () { return bookDone('1a'); } },
  { id: 'b1b', name: '一年级下册通关', desc: '一年级下册的字全部点亮', tier: 'gold', glyph: '一下', test: function () { return bookDone('1b'); } },
  { id: 'b2a', name: '二年级上册通关', desc: '二年级上册的字全部点亮', tier: 'gold', glyph: '二上', test: function () { return bookDone('2a'); } },
  { id: 'b2b', name: '二年级下册通关', desc: '二年级下册的字全部点亮', tier: 'gold', glyph: '二下', test: function () { return bookDone('2b'); } },
  { id: 'b3a', name: '三年级上册通关', desc: '三年级上册的字全部点亮', tier: 'gold', glyph: '三上', test: function () { return bookDone('3a'); } },
  { id: 'b3b', name: '三年级下册通关', desc: '三年级下册的字全部点亮', tier: 'gold', glyph: '三下', test: function () { return bookDone('3b'); } },
  { id: 'b4a', name: '四年级上册通关', desc: '四年级上册的字全部点亮', tier: 'gold', glyph: '四上', test: function () { return bookDone('4a'); } },
  { id: 'b4b', name: '四年级下册通关', desc: '四年级下册的字全部点亮', tier: 'gold', glyph: '四下', test: function () { return bookDone('4b'); } },
  { id: 'b5a', name: '五年级上册通关', desc: '五年级上册的字全部点亮', tier: 'gold', glyph: '五上', test: function () { return bookDone('5a'); } },
  { id: 'b5b', name: '五年级下册通关', desc: '五年级下册的字全部点亮', tier: 'gold', glyph: '五下', test: function () { return bookDone('5b'); } }
];
function checkBadges() {
  const x = { sessions: S.stat.sessions, best: Math.max(S.stat.bestStreak, streakNow()), known: knownCount(), planets: planetCount(), combo: S.stat.bestCombo, perfect: S.stat.perfect, lessons: lessonsLit(), place: S.stat.place, early: S.stat.early, tests: S.stat.tests || 0, dicts: S.stat.dicts || 0, lvt: (S.levels || []).length, stories: Object.keys(S.stories || {}).length };
  const got = [];
  BADGES.forEach(function (b) { if (!S.badges[b.id] && b.test(x)) { S.badges[b.id] = today(); got.push(b); } });
  return got;
}
function visitorsFor(stars) { return ALIENS.filter(function (a) { return stars >= a.thr; }); }
function nextVisitor() { return ALIENS.filter(function (a) { return S.stars < a.thr; })[0]; }
/* 宇航员头衔（按真实认识的字数晋升）与星座/单元完成快照 */
const RANKS = [
  { min: 0, name: '见习宇航员', c: '#4CC9F0' },
  { min: 100, name: '星空探险员', c: '#3DDC97' },
  { min: 400, name: '银河领航员', c: '#FFD23F' },
  { min: 1000, name: '星系舰长', c: '#FF9A4D' },
  { min: 1800, name: '宇宙开拓者', c: '#B28DFF' },
  { min: 2500, name: '汉字总舰长', c: '#FF6B8B' }
];
function knownOf(k) { const cs = (k && k.cards) || {}; return Object.keys(cs).filter(function (c) { return cs[c].l > 0; }).length; }
function rankOf(n) { let r = RANKS[0]; RANKS.forEach(function (x) { if (n >= x.min) r = x; }); return r; }
function nextRankOf(n) { for (let i = 0; i < RANKS.length; i++) if (n < RANKS[i].min) return RANKS[i]; return null; }
function litLessonSet() {
  const s = {};
  for (let i = 0; i < BASE_LESSONS; i++) {
    const L = LESSONS[i];
    if (L.chars.length && L.chars.every(function (c) { return lv(c) > 0; })) s[i] = 1;
  }
  return s;
}
function litUnitSet() {
  const groups = {}, out = {};
  for (let i = 0; i < BASE_LESSONS; i++) {
    const L = LESSONS[i], key = L.book + '|' + L.unit;
    if (!groups[key]) groups[key] = { bookName: L.bookName, unit: L.unit, ls: [] };
    groups[key].ls.push(L);
  }
  Object.keys(groups).forEach(function (k) {
    if (groups[k].ls.every(function (L) { return L.chars.every(function (c) { return lv(c) > 0; }); })) out[k] = groups[k];
  });
  return out;
}

/* ========== 读音 ========== */
const NTTS = window.AndroidTTS || null;
const WTTS = ('speechSynthesis' in window) && typeof SpeechSynthesisUtterance !== 'undefined';
let zhVoice = null, voicesSeen = false;
function pickVoice() {
  if (!WTTS) return;
  let vs = []; try { vs = speechSynthesis.getVoices() || []; } catch (e) { }
  if (!vs.length) return;
  voicesSeen = true;
  zhVoice = vs.filter(function (v) { return /zh[-_]?CN|cmn/i.test(v.lang); })[0] || vs.filter(function (v) { return /^zh/i.test(v.lang) && !/HK|TW|yue/i.test(v.lang); })[0] || vs.filter(function (v) { return /^zh/i.test(v.lang); })[0] || null;
}
if (WTTS) { pickVoice(); try { speechSynthesis.onvoiceschanged = pickVoice; } catch (e) { } }
function nStatus() { try { return NTTS.status(); } catch (e) { return 'fail'; } }
function ttsReady() { if (NTTS) { const s = nStatus(); return s === 'ok' || s === 'init'; } return WTTS && !(voicesSeen && !zhVoice); }
function audioOn() { return S.settings.audio && ttsReady(); }
function speak(text) {
  if (!audioOn() || !text) return;
  if (NTTS) { try { NTTS.speak(String(text), Number(S.settings.rate) || 0.8); } catch (e) { } return; }
  try { speechSynthesis.cancel(); const u = new SpeechSynthesisUtterance(text); u.lang = 'zh-CN'; u.rate = S.settings.rate; if (zhVoice) u.voice = zhVoice; speechSynthesis.speak(u); } catch (e) { }
}
function promptOf(c) { const w = info(c).words[0]; return w ? (w.length <= 3 ? c + '，' + w + '的' + c : c + '，' + w) : c; }
function sayChar(c) { speak(promptOf(c)); }
function primeSpeech() { try { if (!NTTS && WTTS && audioOn()) { const u = new SpeechSynthesisUtterance(' '); u.volume = 0; speechSynthesis.speak(u); } } catch (e) { } }

/* ========== 语音识别：米迪听孩子读 ==========
   安卓应用里用平板自带的语音识别服务（AndroidASR），网页里用浏览器的语音识别。
   识别结果转成拼音再比较：读对了就自动算对；没对上不算错，请大人判断。 */
const NASR = window.AndroidASR || null;
const WASR = window.SpeechRecognition || window.webkitSpeechRecognition || null;
let asrCb = null, wrec = null;
function asrSupported() { if (NASR) { try { return !!NASR.available(); } catch (e) { return false; } } return !!WASR; }
function asrOn() { return S.settings.asr && asrSupported(); }
function asrKind() { if (NASR) { try { return NASR.kind ? NASR.kind() : 'system'; } catch (e) { return 'system'; } } return WASR ? 'web' : 'none'; }
/* 读字题让孩子读组词：两个字的词比单个字好认得多 */
function readWord(c) { const w = info(c).words.filter(function (x) { return x.length >= 2 && x.length <= 4 && x.indexOf('，') < 0; })[0]; return w || ''; }
function asrStart(cb) {
  asrCb = cb;
  try { if (NTTS) NTTS.stop(); else if (WTTS) speechSynthesis.cancel(); } catch (e) { }
  if (NASR) { try { NASR.start(); } catch (e) { window.asrError('start'); } return; }
  if (!WASR) { window.asrError('none'); return; }
  try {
    wrec = new WASR(); wrec.lang = 'zh-CN'; wrec.maxAlternatives = 5; wrec.interimResults = false; wrec.continuous = false;
    let got = false;
    wrec.onstart = function () { window.asrState('listening'); };
    wrec.onspeechend = function () { window.asrState('processing'); };
    wrec.onresult = function (e) { got = true; const t = [], r = e.results[0]; for (let i = 0; i < r.length; i++) t.push(r[i].transcript); window.asrResult(JSON.stringify(t)); };
    wrec.onerror = function (e) { got = true; window.asrError(String(e.error || 'error')); };
    wrec.onend = function () { if (!got) window.asrError('nomatch'); };
    wrec.start();
  } catch (e) { window.asrError('start'); }
}
function asrStop() {
  if (!asrCb) return;
  asrCb = null;
  try { if (NASR) NASR.stop(); else if (wrec) wrec.abort(); } catch (e) { }
}
window.asrState = function (s) { if (asrCb) asrCb({ state: s }); };
window.asrResult = function (j) { let t = []; try { t = JSON.parse(j) || []; } catch (e) { } const cb = asrCb; asrCb = null; if (cb) cb({ state: 'result', texts: t }); };
window.asrError = function (code) { const cb = asrCb; asrCb = null; if (cb) cb({ state: 'error', err: String(code) }); };
const DIGIT = { '0': '零', '1': '一', '2': '二', '3': '三', '4': '四', '5': '五', '6': '六', '7': '七', '8': '八', '9': '九' };
function toneless(p) { return String(p || '').toLowerCase().replace(/[ǖǘǚǜü]/g, 'v').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-z]/g, ''); }
function readingsOf(c) { const x = info(c), r = [toneless(x.py)]; (x.alt || []).forEach(function (a) { r.push(toneless(a.split(' ')[0])); }); return r.filter(Boolean); }
/* 识别出的字里有目标字，或者读音（不管声调）和目标字一样，就算读对 */
function asrMatch(target, texts) {
  const want = readingsOf(target);
  for (let k = 0; k < texts.length; k++) {
    const t = String(texts[k] || '').replace(/10/g, '十').replace(/[0-9]/g, function (d) { return DIGIT[d]; });
    const hs = hanOnly(t);
    const clean = t.replace(/[，。！？、,.!?\s]/g, '');
    if (hs.indexOf(target) >= 0) return { ok: true, heard: clean };
    for (let i = 0; i < hs.length; i++) if (CH[hs[i]] && readingsOf(hs[i]).some(function (r) { return want.indexOf(r) >= 0; })) return { ok: true, heard: clean };
  }
  return { ok: false, heard: String(texts[0] || '').replace(/[，。！？,.!?]/g, '') };
}
function asrErrText(e) {
  if (e === 'perm' || e === '9' || e === 'not-allowed' || e === 'service-not-allowed') return '要先允许使用麦克风：请在平板“设置 → 应用 → 米迪认字 → 权限”里打开麦克风。现在请大人判断。';
  if (e === 'none') return '这台设备没有语音识别服务，请大人判断。';
  if (e === '1' || e === '2' || e === '4' || e === 'network') return '语音识别要联网，请检查网络，或者请大人判断。';
  if (e === '8') return '米迪正忙，等一下再按。';
  if (e === 'audio') return '麦克风被别的应用占用了，请关掉别的应用再试，或者请大人判断。';
  if (e === 'nospeech') return '米迪没听到声音，按一下麦克风，大声读出来吧。';
  return '米迪没听清，再大声读一次吧。';
}

/* ========== 干扰项 ========== */
const SIMILAR = ['人入八大', '日目白田', '大太天夫', '土士王工', '木本禾米', '鸟乌马', '己已', '口日田中', '子了', '几九儿', '今会令', '小少水', '问间门们', '左右石在', '来米', '手毛', '目自白', '见贝只', '他她地也', '云去会', '爸把巴吧', '青清晴睛请情', '马妈吗', '早草', '红江工', '刀力方', '出山', '二三', '四西回', '五王', '十千干', '白百', '羊美', '禾和秋', '开井', '午牛年', '东车', '头买', '看着', '鸭鸡', '笑哭', '拍打', '跑跳', '冬条', '雨两', '林森木', '明朋月', '休体', '从众', '男田力', '尖尘小', '未末', '万方', '住往注', '睛晴', '拔拨', '哪那', '很跟根', '读续', '他地池驰', '己已巳', '洋样', '饭饮', '处外', '历厉', '辨辩', '狼浪', '情晴请清', '包抱跑泡饱', '方放房访', '皮被披波破', '工功攻', '冷今令', '底低', '游泳', '快块', '哥歌', '晚挽', '湖胡', '蜂峰锋', '慕墓幕', '园圆', '鸟岛', '坐座', '直真', '凉晾', '燕热', '季李', '戒戎', '扬杨场', '荒慌谎', '赠增曾', '诵涌通', '郊效较', '钓钩', '怜冷铃', '遥摇谣', '燥躁澡', '峻俊骏', '俏峭梢哨', '涣焕唤换', '哺捕铺浦', '纲钢刚岗', '侍待诗持', '拆折诉', '辩辨瓣辫', '仑伦论沦', '测侧厕', '搏博膊', '历厉励', '帐账胀张', '检捡险验', '缓暖援', '赔倍培陪', '睁挣筝净', '眨泛乏', '娇骄桥轿', '悔梅海侮', '拂佛沸费', '仰抑迎柳', '拆析折', '壁璧臂避', '瑕暇遐霞', '饶浇绕烧', '漂飘瓢', '梢稍捎哨', '厉历励', '骗偏篇遍', '催摧璀', '谦歉嫌赚', '浸侵寝', '汛迅讯', '驰弛池', '斩渐暂', '疆僵姜', '噪燥躁', '榜膀傍', '愉偷喻愈', '钓钧', '馅陷焰', '喘瑞端', '诡跪脆', '怯却劫', '瞄描锚猫', '梢悄消硝', '纺访仿防', '廷庭挺蜓', '框眶筐'];
function simOf(c) { const out = []; SIMILAR.forEach(function (g) { if (g.indexOf(c) >= 0) Array.from(g).forEach(function (x) { if (x !== c && out.indexOf(x) < 0) out.push(x); }); }); return out; }
function distract(c, n) {
  const L = level(), used = [c], out = [], maxSim = L >= 2 ? n : L === 0 ? 0 : lv(c) >= 3 ? n : 1;
  function add(x, lim) { if (out.length < lim && used.indexOf(x) < 0) { out.push(x); used.push(x); } }
  shuffle(simOf(c)).forEach(function (x) { add(x, maxSim); });
  shuffle(learnedList()).slice(0, 60).forEach(function (x) { add(x, n); });
  shuffle(unlockedChars()).slice(0, 60).forEach(function (x) { add(x, n); });
  shuffle(Object.keys(CH)).slice(0, 80).forEach(function (x) { add(x, n); });
  return out;
}
/* 进阶以上的干扰项：同音或只差声调的字、长得像的字、韵母或声母相同的字，从孩子可能学过的字里挑 */
function pyParts(p) { const b = plainPy(p || ''); const m = b.match(/^(zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw]?)(.*)$/); return { b: b, i: m ? m[1] : '', f: m ? m[2] : b }; }
function hardDistract(c, n, t) {
  const me = info(c), P = pyParts(me.py), sim = simOf(c), g = curGrade();
  const pool = learnedList().concat(unlockedChars()).concat(Object.keys(CH).filter(function (x) { return CH[x].book && gradeOf(CH[x].book) <= g; }));
  const seen = {}, scored = [];
  pool.forEach(function (x) {
    if (seen[x] || x === c || !CH[x]) return; seen[x] = 1;
    const xp = info(x).py; if (!xp) return;
    if (t === 'py' && xp === me.py) return;          // 看拼音找字：读音完全一样的字不能当干扰项
    const Q = pyParts(xp); let sc = 0;
    if (sim.indexOf(x) >= 0) sc += 6;
    if (Q.b === P.b) sc += 5; else if (Q.f === P.f) sc += 2; else if (Q.i && Q.i === P.i) sc += 1.5;
    if (sc > 0) scored.push([sc + Math.random() * 1.5, x]);
  });
  scored.sort(function (a, b) { return b[0] - a[0]; });
  const out = scored.slice(0, n).map(function (z) { return z[1]; });
  distract(c, n).forEach(function (x) { if (out.length < n && out.indexOf(x) < 0) out.push(x); });
  return out;
}
const PIC_CONFLICT = ['鸟鸭鸡', '云雨', '水海', '木禾草竹', '米禾', '蛋鸡', '奶牛', '书画笔'];
function conflict(a, b) { return PIC_CONFLICT.some(function (g) { return g.indexOf(a) >= 0 && g.indexOf(b) >= 0; }); }
function picDistract(c, n) {
  const e = info(c).emoji;
  const pool = Object.keys(CH).filter(function (x) { const ex = info(x).emoji; return x !== c && ex && ex !== e && !conflict(c, x); });
  const mine = shuffle(pool.filter(function (x) { return lv(x) > 0; })), rest = shuffle(pool.filter(function (x) { return lv(x) === 0; }));
  return mine.concat(rest).slice(0, n);
}
function pickType(c) {
  const t = [], L = level();
  if (audioOn()) t.push('listen', 'listen'); else t.push('py');   // 没有声音时：看拼音找字
  t.push('read');
  if (info(c).emoji && L <= 1) t.push('pic');
  if (info(c).emoji && L === 0) t.push('pic');
  return pick(t.concat(hardTypes(c)));
}
/* ========== 难度 ==========
   0 轻松 · 1 标准 · 2 进阶 · 3 挑战。没设时按课本年级：一二年级标准，三四年级进阶，五年级挑战 */
const LEVELS = ['轻松', '标准', '进阶', '挑战', '大师'];
const LEVEL_TIPS = ['每天最多 3 个新字，做题时一直显示拼音，干扰项不用长得像的字，多出看图题。适合刚开始认字、容易着急的孩子。',
  '一年级默认的玩法：听音找字、读组词、看图找字。',
  '干扰项都是长得像的字；加上“组词补字”“看字选拼音（分声调）”，二年级以上还有“多音字”；读字题读错不再示范。',
  '和进阶一样，但难题出得更多。',
  '在挑战的基础上，再加四种新题：同音字选词（听起来一样，写法不同）、字族辨字（清晴请情里找一个）、数一数这个字有几笔、红色的是第几笔。适合认字很快、觉得挑战也简单的孩子。只能家长手动选。'];
function level() { const v = S && S.settings ? S.settings.level : undefined; if (v >= 0 && v <= 4) return v; const g = curGrade(); return g <= 2 ? 1 : g <= 4 ? 2 : 3; }
function levelAuto() { return !(S.settings.level >= 0 && S.settings.level <= 4); }
function hardTypes(c) {
  const L = level(), t = [];
  if (L < 2) return t;
  const n = L >= 3 ? 2 : 1;
  for (let i = 0; i < n; i++) {
    if (fillWords(c).length) t.push('fill');
    if (toneOpts(info(c).py).length >= 3) t.push('tone');
    if (polyList(c).length > 1 && curGrade() >= 2) t.push('poly');
  }
  // 大师：同音字选词、数笔画、第几笔（笔画题只出有笔顺数据、至少 3 笔的字）
  if (L >= 4) {
    if (homoPlan(c)) t.push('homo', 'homo');
    if (typeof writeIdx === 'function' && writeIdx(c) != null) t.push('strk', 'nth');
    if (audioOn() && typeof famOf === 'function' && famOf(c)) t.push('fam', 'fam');
  }
  return t;
}
/* 同音字选词：读音一样（不管声调）、写法不同的字放进同一个词里，只有一个对 */
function homoChars(c) {
  const b = plainPy(info(c).py); if (!b) return [];
  return Object.keys(CH).filter(function (x) { return x !== c && CH[x].py && plainPy(CH[x].py) === b && (lv(x) > 0 || CH[x].book); });
}
let ALLW = null;
function allWords() { if (!ALLW) { ALLW = {}; Object.keys(CH).forEach(function (x) { CH[x].words.forEach(function (w) { ALLW[w] = 1; }); }); } return ALLW; }
/* 组词补字的干扰项：填进去也成词的不要（“月亮”缺“月”，不能放“明”），不然有两个对的 */
function fillDistract(c, w, n) { const all = allWords(); return hardDistract(c, n + 12, 'fill').filter(function (x) { return !all[w.replace(c, x)]; }).slice(0, n); }
function homoPlan(c) {
  const ws = fillWords(c); if (!ws.length) return null;
  const all = allWords();
  const w = pick(ws), hs = shuffle(homoChars(c)).filter(function (h) { return !all[w.replace(c, h)]; });
  // 先挑认识的、同声调的
  hs.sort(function (a, b) { return (lv(b) > 0) - (lv(a) > 0) || (CH[b].py === CH[c].py) - (CH[a].py === CH[c].py); });
  return hs.length >= 2 ? { word: w, opts: hs.slice(0, 3) } : null;
}
function strokeN(c) { const d = window.MIDI_STROKES && MIDI_STROKES[c]; return d ? d.strokes.length : 0; }
function numOpts(n) { const o = [n]; [1, -1, 2, -2, 3].forEach(function (d) { if (o.length < 4 && n + d > 0) o.push(n + d); }); return shuffle(o).map(String); }
/* 第几笔：整个字画成灰白色，第 k 笔画成红色 */
function nthSVG(c, k) {
  const d = MIDI_STROKES[c];
  return '<svg viewBox="0 0 1024 1024" aria-hidden="true"><g transform="translate(0,900) scale(1,-1)">' + d.strokes.map(function (p, i) { return '<path d="' + p + '" fill="' + (i === k ? '#FF5D73' : '#3B4290') + '"/>'; }).join('') + '</g></svg>';
}
/* 组词补字：含这个字的两到四个字的词 */
function fillWords(c) { return info(c).words.filter(function (w) { const a = Array.from(w); return a.length >= 2 && a.length <= 4 && a.indexOf(c) >= 0 && a.filter(function (x) { return x === c; }).length === 1; }); }
/* 声调：把拼音换成其他声调，做“看字选拼音”的干扰项 */
const TONE_MARKS = { a: 'āáǎà', o: 'ōóǒò', e: 'ēéěè', i: 'īíǐì', u: 'ūúǔù', 'ü': 'ǖǘǚǜ' };
function plainPy(p) { return p.replace(/[āáǎàōóǒòēéěèīíǐìūúǔùǖǘǚǜ]/g, function (ch) { for (const k in TONE_MARKS) if (TONE_MARKS[k].indexOf(ch) >= 0) return k; return ch; }); }
function withTone(b, t) {   // t: 0-3 是一到四声
  let i = b.indexOf('a'); if (i < 0) i = b.indexOf('e'); if (i < 0) i = b.indexOf('ou');
  if (i < 0) { for (let j = b.length - 1; j >= 0; j--) if ('iuüo'.indexOf(b[j]) >= 0) { i = j; break; } }
  if (i < 0) return b;
  return b.slice(0, i) + TONE_MARKS[b[i]][t] + b.slice(i + 1);
}
function toneOpts(py) {
  if (!py || /\s/.test(py)) return [];
  const b = plainPy(py), all = [0, 1, 2, 3].map(function (t) { return withTone(b, t); });
  if (all.indexOf(py) < 0 && py !== b) return [];
  return all.filter(function (x, i, a) { return x !== py && a.indexOf(x) === i; });
}
/* 多音字：每种读音配一个词 */
function polyList(c) {
  const x = info(c), out = [];
  if (x.py && x.words[0]) out.push({ py: x.py, w: x.words[0] });
  (x.alt || []).forEach(function (a) { const m = String(a).trim().split(/\s+/); if (m.length >= 2 && Array.from(m[1]).indexOf(c) >= 0 && !out.some(function (o) { return o.py === m[0]; })) out.push({ py: m[0], w: m[1] }); });
  return out;
}
