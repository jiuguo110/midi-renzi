/* ========== 心愿单和奖状 ==========
   心愿单：家长定“多少颗星换什么”，孩子攒星星换现实里的奖励。
   存档：S.wishes [{id, name, ic, cost}]，S.goal 孩子选的心愿，S.spent 换掉的星星，S.redeems [{id, wid, name, ic, cost, d, done}]。
   S.stars 仍是累计得到的星星（外星朋友、奖章按它算），孩子看到的是“可用星星” starsLeft()。 */
const WISH_IC = {
  gift: '<svg viewBox="0 0 48 48" aria-hidden="true"><rect x="8" y="21" width="32" height="21" rx="3" fill="#FF6B8B"/><rect x="5" y="14" width="38" height="9" rx="3" fill="#FF8FB1"/><rect x="21" y="14" width="6" height="28" fill="#FFD23F"/><path d="M24 14c-3-8-12-9-12-3 0 3 6 3 12 3zM24 14c3-8 12-9 12-3 0 3-6 3-12 3z" fill="#FFD23F"/></svg>',
  tv: '<svg viewBox="0 0 48 48" aria-hidden="true"><path d="M17 6l7 7 7-7" stroke="#9AA3E0" stroke-width="3" fill="none" stroke-linecap="round"/><rect x="5" y="13" width="38" height="26" rx="5" fill="#4C5BD4"/><rect x="9" y="17" width="30" height="18" rx="3" fill="#7FE0FF"/><path d="M21 21l8 5-8 5z" fill="#fff"/><path d="M15 39l-3 5M33 39l3 5" stroke="#4C5BD4" stroke-width="3" stroke-linecap="round"/></svg>',
  park: '<svg viewBox="0 0 48 48" aria-hidden="true"><circle cx="37" cy="11" r="6" fill="#FFD23F"/><rect x="21" y="27" width="6" height="15" rx="2" fill="#A0652A"/><circle cx="24" cy="20" r="12" fill="#3DDC97"/><circle cx="17" cy="24" r="7" fill="#2FBF80"/><path d="M3 42h42" stroke="#2FBF80" stroke-width="4" stroke-linecap="round"/></svg>',
  book: '<svg viewBox="0 0 48 48" aria-hidden="true"><path d="M24 12c-5-4-12-5-19-4v29c7-1 14 0 19 4z" fill="#FFB347"/><path d="M24 12c5-4 12-5 19-4v29c-7-1-14 0-19 4z" fill="#FF8F3D"/><path d="M10 16c4 0 7 1 10 2M10 22c4 0 7 1 10 2M28 18c3-1 6-2 10-2M28 24c3-1 6-2 10-2" stroke="#fff" stroke-width="2" stroke-linecap="round" opacity=".8"/></svg>',
  toy: '<svg viewBox="0 0 48 48" aria-hidden="true"><circle cx="13" cy="12" r="6" fill="#C98B4E"/><circle cx="35" cy="12" r="6" fill="#C98B4E"/><circle cx="24" cy="20" r="12" fill="#D9A066"/><ellipse cx="24" cy="38" rx="13" ry="9" fill="#C98B4E"/><ellipse cx="24" cy="24" rx="5" ry="4" fill="#F2D2A9"/><circle cx="19" cy="18" r="2" fill="#3A2410"/><circle cx="29" cy="18" r="2" fill="#3A2410"/><circle cx="24" cy="23" r="1.8" fill="#3A2410"/></svg>',
  ice: '<svg viewBox="0 0 48 48" aria-hidden="true"><path d="M15 24l9 21 9-21z" fill="#E0A45A"/><path d="M17 28l13 6M19 34l9 4M31 28l-12 6" stroke="#B9782F" stroke-width="1.6"/><circle cx="18" cy="20" r="7" fill="#FF8FB1"/><circle cx="30" cy="20" r="7" fill="#7FE0FF"/><circle cx="24" cy="12" r="7" fill="#FFF1C2"/><circle cx="25" cy="4.5" r="2.5" fill="#FF4D6D"/></svg>',
  game: '<svg viewBox="0 0 48 48" aria-hidden="true"><rect x="6" y="10" width="28" height="28" rx="6" fill="#fff" transform="rotate(-10 20 24)"/><circle cx="14" cy="18" r="2.6" fill="#4C5BD4"/><circle cx="21" cy="24" r="2.6" fill="#4C5BD4"/><circle cx="27" cy="30" r="2.6" fill="#4C5BD4"/><rect x="24" y="20" width="20" height="20" rx="5" fill="#FF6B8B" transform="rotate(12 34 30)"/><circle cx="30" cy="26" r="2.2" fill="#fff"/><circle cx="37" cy="33" r="2.2" fill="#fff"/></svg>',
  heart: '<svg viewBox="0 0 48 48" aria-hidden="true"><path d="M24 42S6 31 6 18a9 9 0 0118-4 9 9 0 0118 4c0 13-18 24-18 24z" fill="#FF6B8B"/><path d="M14 16a4 4 0 014-4" stroke="#fff" stroke-width="3" fill="none" stroke-linecap="round" opacity=".7"/></svg>'
};
const WISH_IC_NAME = { gift: '礼物', tv: '动画', park: '出去玩', book: '书', toy: '玩具', ice: '好吃的', game: '游戏', heart: '陪伴' };
// 常用心愿：价格 = 平均每天得的星星 × 天数
const WISH_PRESET = [
  { name: '多讲一个睡前故事', ic: 'heart', days: 1 },
  { name: '看 20 分钟动画', ic: 'tv', days: 2 },
  { name: '和爸爸妈妈玩一局游戏', ic: 'game', days: 2 },
  { name: '吃一个冰淇淋', ic: 'ice', days: 4 },
  { name: '周末去公园玩', ic: 'park', days: 7 },
  { name: '买一本新绘本', ic: 'book', days: 10 },
  { name: '买一个小玩具', ic: 'toy', days: 20 }
];
function wishIc(k) { return WISH_IC[k] || WISH_IC.gift; }
function starsLeft(k) { k = k || S; return Math.max(0, (k.stars || 0) - (k.spent || 0)); }
/* 平均每天得多少颗星：累计星星 ÷ 学过的天数（学了不到 3 天时按 25 颗估） */
function avgStars() {
  const days = Object.keys(S.log || {}).filter(function (d) { return S.log[d] && S.log[d].x; }).length;
  return days >= 3 ? Math.max(5, Math.round(S.stars / days)) : 25;
}
function round10(n) { return Math.max(10, Math.round(n / 10) * 10); }
function wishList() { return Array.isArray(S.wishes) ? S.wishes : (S.wishes = []); }
function wishById(id) { return wishList().filter(function (w) { return w.id === id; })[0] || null; }
function goalWish() { return S.goal ? wishById(S.goal) : null; }
function redeemList() { return Array.isArray(S.redeems) ? S.redeems : (S.redeems = []); }
function pendingRedeems() { return redeemList().filter(function (r) { return !r.done; }); }
function daysTxt(cost) { const d = cost / avgStars(); return d < 1 ? '不到 1 天' : '约 ' + (d < 10 ? Math.round(d * 2) / 2 : Math.round(d)) + ' 天'; }

/* ---------- 首页：星星旁边的心愿进度 ---------- */
function wishPillHTML() {
  if (!wishList().length) return '';
  const w = goalWish();
  if (!w) return '<button class="wpill pick" data-a="wish" aria-label="选一个心愿">' + WISH_IC.gift + '<b>心愿</b></button>';
  const left = starsLeft(), ok = left >= w.cost, pct = Math.min(100, Math.round(left / w.cost * 100));
  return '<button class="wpill' + (ok ? ' ok' : '') + '" data-a="wish" aria-label="' + (ok ? '星星够了，可以换' + esc(w.name) : '再得 ' + (w.cost - left) + ' 颗星星，就能换' + esc(w.name)) + '">' + wishIc(w.ic) +
    '<span class="wbar" aria-hidden="true"><i style="width:' + pct + '%"></i></span>' + (ok ? '<b>能换啦</b>' : '<b>差 ' + (w.cost - left) + '</b>') + '</button>';
}

/* ---------- 孩子的“我的心愿”画面 ---------- */
function wishSay() {
  const w = goalWish(), left = starsLeft();
  if (!wishList().length) return '爸爸妈妈还没有写心愿哦。';
  if (!w) return '选一个心愿，攒星星去换！';
  return left >= w.cost ? '星星够啦！请爸爸妈妈来，换' + w.name + '！' : '再得 ' + (w.cost - left) + ' 颗星星，就能换' + w.name + '。';
}
function showWishes() {
  clearTimers(); closeModal(); session = null; screen = 'wish'; engineScene('badges'); rocketMode('hide');
  const left = starsLeft(), w = goalWish(), pend = pendingRedeems();
  const cards = wishList().map(function (x) {
    const ok = left >= x.cost, pct = Math.min(100, Math.round(left / x.cost * 100)), on = x.id === S.goal;
    return '<button class="wishc' + (on ? ' on' : '') + (ok ? ' ok' : '') + '" data-a="wpick" data-id="' + esc(x.id) + '" aria-label="' + esc(x.name) + '，' + x.cost + ' 颗星星">' +
      '<span class="wic">' + wishIc(x.ic) + '</span><b>' + esc(x.name) + '</b>' +
      '<span class="wcost">' + ICO.star + x.cost + '</span><span class="wbar" aria-hidden="true"><i style="width:' + pct + '%"></i></span>' +
      (on ? '<em class="wtag">' + (ok ? '能换啦' : '我的目标') + '</em>' : '') + '</button>';
  }).join('');
  const say = wishSay();
  app.innerHTML = '<div class="s2 wishs"><header class="s2top"><button class="homeb" data-a="home" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button>' +
    '<div class="stt"><b>我的心愿</b><small>攒星星，换爸爸妈妈准备的奖励</small></div><span class="spill" aria-label="可以用的星星 ' + left + ' 颗">' + ICO.star + '<b>' + left + '</b></span></header>' +
    '<main class="s2main">' + (cards ? '<div class="wgrid">' + cards + '</div>' : '<p class="wnone">爸爸妈妈还没有写心愿。请他们在“家长 → 心愿单”里加一个！</p>') +
    (pend.length ? '<p class="wpend">' + ICO.check + '<span>等爸爸妈妈兑现：' + pend.slice(-4).map(function (r) { return esc(r.name); }).join('、') + '</span></p>' : '') + '</main>' +
    '<footer class="s2foot"><div class="buddy"><button class="bmidi" data-a="wsay" aria-label="听米迪说">' + wearHat(mascotSVG(w && left >= w.cost ? 'joy' : 'happy')) + '</button><p class="bbub" id="bbub">' + esc(say) + '</p></div>' +
    (w && left >= w.cost ? '<button class="wbuy" data-a="wredeem"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg><span>换！</span></button>' : '') + '</footer></div>';
  later(function () { speak(say); }, 300);
}
function wishPick(el) {
  const id = el.getAttribute('data-id'), x = wishById(id); if (!x) return;
  S.goal = id; save(); sfx('ok'); showWishes();
}
function wishRedeem() {
  const w = goalWish(); if (!w) return;
  if (starsLeft() < w.cost) { toast('星星还不够哦'); return; }
  askGate(function () {
    const x = goalWish(); if (!x || starsLeft() < x.cost) return;
    S.spent = (S.spent || 0) + x.cost;
    const R = redeemList(); R.push({ id: kidId(), wid: x.id, name: x.name, ic: x.ic, cost: x.cost, d: today(), done: '' });
    if (R.length > 60) S.redeems = R.slice(-60);
    save(); showWishes();
    modal('<div class="wgot"><span class="wic big">' + wishIc(x.ic) + '</span><h3>换到啦！</h3><b>' + esc(x.name) + '</b><p class="small">用了 ' + x.cost + ' 颗星星。请爸爸妈妈记得兑现哦！</p>' +
      '<div class="row"><button class="btn go" data-a="mclose">好</button></div></div>', true);
    fxConfetti(); sfx('win'); speak('换到啦！' + x.name + '！');
  }, '孩子要用 ' + w.cost + ' 颗星星换“' + w.name + '”，请大人确认');
}

/* ---------- 家长区：心愿单 ---------- */
let wishIcSel = 'gift';
function wishHTML() {
  const avg = avgStars(), left = starsLeft(), L = wishList();
  const have = {}; L.forEach(function (w) { have[w.name] = 1; });
  const rows = L.map(function (w) {
    return '<div class="wrow"><span class="wic">' + wishIc(w.ic) + '</span><div><b>' + esc(w.name) + '</b><small>' + w.cost + ' 颗星 · ' + daysTxt(w.cost) + (w.id === S.goal ? ' · 孩子正在攒' : '') + '</small></div>' +
      '<button class="btn sm ghost" data-a="wedit" data-id="' + esc(w.id) + '">改</button><button class="btn sm ghost danger" data-a="wdel" data-id="' + esc(w.id) + '">删</button></div>';
  }).join('');
  const pre = WISH_PRESET.filter(function (p) { return !have[p.name]; });
  const pend = redeemList().map(function (r, i) { return { r: r, i: i }; }).filter(function (x) { return !x.r.done; });
  const done = redeemList().filter(function (r) { return r.done; }).slice(-8).reverse();
  return '<div class="panel sec"><h3>心愿单</h3><p class="small">孩子用星星换您定的奖励。现在可以用 <b>' + left + '</b> 颗星（一共得过 ' + S.stars + ' 颗，换掉了 ' + (S.spent || 0) + ' 颗）。' +
    '平均每天大约得 <b>' + avg + '</b> 颗星，价格可以按“攒几天”来定。</p>' +
    (rows ? '<div class="wrows">' + rows + '</div>' : '<p class="muted small">还没有心愿。先加一两个孩子最想要的，太多了反而不珍惜。</p>') +
    '<div class="row"><button class="btn mint" data-a="wedit" data-id="">＋ 自己写一个</button></div>' +
    (pre.length ? '<p class="small muted" style="margin:12px 0 6px">常用的，点一下就加上（价格已按孩子平均每天的星星算好，加完可以改）：</p><div class="wpres">' + pre.map(function (p) {
      return '<button class="wpre" data-a="wpre" data-n="' + esc(p.name) + '">' + wishIc(p.ic) + '<span>' + esc(p.name) + '</span><small>' + round10(avg * p.days) + ' 颗</small></button>';
    }).join('') + '</div>' : '') + '</div>' +
    (pend.length ? '<div class="panel sec"><h3>等您兑现</h3><div class="wrows">' + pend.map(function (x) {
      return '<div class="wrow"><span class="wic">' + wishIc(x.r.ic) + '</span><div><b>' + esc(x.r.name) + '</b><small>' + (+x.r.d.slice(5, 7)) + '月' + (+x.r.d.slice(8)) + '日换的 · ' + x.r.cost + ' 颗星</small></div><button class="btn sm go" data-a="wdone" data-i="' + x.i + '">已兑现</button></div>';
    }).join('') + '</div></div>' : '') +
    (done.length ? '<div class="panel sec"><h3>兑现过的</h3><p class="small">' + done.map(function (r) { return (+r.done.slice(5, 7)) + '月' + (+r.done.slice(8)) + '日 ' + esc(r.name); }).join('　') + '</p></div>' : '') +
    '<div class="panel sec"><h4>小建议</h4><ul class="small wtips"><li>星星主要来自每天完成任务，所以心愿奖励的是“坚持”，不是哪道题答对。</li><li>价格别定太低，一周能换一两次比较合适；换了就尽快兑现，孩子才会相信。</li><li>不要因为没学就扣星星，也不要拿心愿当惩罚。</li><li>“再玩一会”、小测验、重读故事这些练习，每天合起来最多得 ' + PRACTICE_CAP + ' 颗星，免得为了星星反复刷；每天的任务和听写不受限制。</li></ul></div>';
}
function wishEdit(id) {
  const w = id ? wishById(id) : null;
  wishIcSel = w ? w.ic : 'gift';
  modal('<div class="wedm"><h3>' + (w ? '改心愿' : '写一个心愿') + '</h3>' +
    '<label class="fld"><span>心愿</span><input id="wn" maxlength="16" value="' + esc(w ? w.name : '') + '" placeholder="比如：周末去动物园"></label>' +
    '<label class="fld"><span>要多少颗星星</span><input id="wc" inputmode="numeric" value="' + (w ? w.cost : round10(avgStars() * 5)) + '"><small class="muted">平均每天大约得 ' + avgStars() + ' 颗</small></label>' +
    '<p class="small" style="margin:8px 0 4px">选一个图（孩子不认字也看得懂）</p><div class="wics">' + Object.keys(WISH_IC).map(function (k) {
      return '<button class="wicb' + (k === wishIcSel ? ' on' : '') + '" data-a="wicpick" data-k="' + k + '" aria-label="' + WISH_IC_NAME[k] + '">' + WISH_IC[k] + '</button>';
    }).join('') + '</div>' +
    '<div class="row"><button class="btn go" data-a="wsave" data-id="' + esc(id || '') + '">保存</button><button class="btn ghost" data-a="mclose">取消</button></div></div>', true);
}
function wishIcPick(el) {
  wishIcSel = el.getAttribute('data-k');
  document.querySelectorAll('.wicb').forEach(function (b) { b.classList.toggle('on', b === el); });
}
function wishSave(el) {
  const id = el.getAttribute('data-id'), n = ($('#wn').value || '').trim(), c = parseInt($('#wc').value, 10);
  if (!n) { toast('写一下心愿是什么'); return; }
  if (!(c > 0) || c > 99999) { toast('星星数要填一个数字'); return; }
  const w = id ? wishById(id) : null;
  if (w) { w.name = n; w.cost = c; w.ic = wishIcSel; }
  else { const x = { id: kidId(), name: n, ic: wishIcSel, cost: c }; wishList().push(x); if (!S.goal) S.goal = x.id; }
  save(); closeModal(); showParent('wish');
}
function wishPreset(el) {
  const p = WISH_PRESET.filter(function (x) { return x.name === el.getAttribute('data-n'); })[0]; if (!p) return;
  const x = { id: kidId(), name: p.name, ic: p.ic, cost: round10(avgStars() * p.days) };
  wishList().push(x); if (!S.goal) S.goal = x.id;
  save(); showParent('wish'); toast('加上了：' + p.name);
}
function wishDel(el) {
  const id = el.getAttribute('data-id'), w = wishById(id); if (!w) return;
  confirmBox('删掉心愿“' + w.name + '”？', '删掉', function () {
    S.wishes = wishList().filter(function (x) { return x.id !== id; });
    if (S.goal === id) S.goal = '';
    save(); showParent('wish');
  });
}
function wishDone(el) {
  const r = redeemList()[+el.getAttribute('data-i')]; if (!r) return;
  r.done = today(); save(); showParent('wish'); toast('好的，已兑现');
}
/* 周报里的一行：这周换了什么、还有什么没兑现 */
function wishWeekHTML(ws) {
  const we = addDays(ws, 6), R = redeemList();
  const wk = R.filter(function (r) { return r.d >= ws && r.d <= we; }), pend = pendingRedeems();
  if (!wk.length && !pend.length) return '';
  return '<div class="panel"><h4>心愿单</h4><p class="small">' + (wk.length ? '这周用星星换了：' + wk.map(function (r) { return esc(r.name); }).join('、') + '。' : '') +
    (pend.length ? '还有 <b>' + pend.length + '</b> 个没兑现：' + pend.map(function (r) { return esc(r.name); }).join('、') + '。' : '都兑现了。') + '</p>' +
    (pend.length ? '<div class="row"><button class="btn sm ghost" data-a="ptab" data-t="wish">去兑现</button></div>' : '') + '</div>';
}

/* ---------- 练习星星每天有上限 ----------
   星星能换心愿以后，“再玩一会”、小测验、识字量测试、重读故事不能无限刷星星：这些每天合起来最多 PRACTICE_CAP 颗，
   拿满了照样能练，只是不再加星星。每天的航线、听写、第一次读故事不受限制。 */
const PRACTICE_CAP = 30;
function practiceMode() { return !!session && ['free', 'test', 'level'].indexOf(session.mode) >= 0; }
function practiceLeft() { const L = S.log[today()]; return Math.max(0, PRACTICE_CAP - ((L && L.ps) || 0)); }
/* 发 n 颗星星（练习时受每天上限限制），返回真正发了几颗 */
function giveStars(n, practice) {
  if (practice === undefined) practice = practiceMode();
  let g = n;
  if (practice) {
    g = Math.min(n, practiceLeft());
    if (g > 0) logAdd({ ps: g });
    if (g < n && !(S.log[today()] || {}).psTold) { logAdd({ psTold: 1 }); toast('今天练习的星星拿满啦，明天再来拿！'); }
  }
  S.stars += g; if (session) session.stars += g;
  return g;
}

/* ---------- 连续天数：每 7 天可以漏一天 ---------- */
function graceOK(t) { return !S.graceAt || diffDays(S.graceAt, t || today()) >= 7; }
/* 今天完成任务时，连续天数怎么算 */
function nextStreak(t) {
  if (!S.lastDone) return 1;
  const g = diffDays(S.lastDone, t);
  if (g <= 0) return S.streak || 1;
  if (g === 1) return (S.streak || 0) + 1;
  if (g === 2 && graceOK(t)) { S.graceAt = t; return (S.streak || 0) + 1; }
  return 1;
}

/* ---------- 奖状 ---------- */
function certReasons() {
  const out = [], n = knownCount();
  if (n > 0) out.push({ k: 'known', label: '认识 ' + n + ' 个字', text: '在米迪认字里，已经认识了 ' + n + ' 个汉字。' });
  BOOKS.filter(function (b) { return typeof bookDone === 'function' && bookDone(b.id); }).slice(-2).forEach(function (b) {
    out.push({ k: 'book', b: b.id, label: '学完' + b.name, text: '认识了' + b.name + '的全部生字，顺利通关！' });
  });
  const best = Math.max(S.stat.bestStreak || 0, streakNow());
  if (best >= 7) out.push({ k: 'streak', label: '连续学习 ' + best + ' 天', text: '坚持每天认字，连续学习了 ' + best + ' 天。' });
  const H = S.levels || [];
  if (H.length) { const a = H[H.length - 1], p = H.length > 1 ? H[H.length - 2] : null; out.push({ k: 'level', label: '识字量 ' + a.n + ' 字', text: '在识字量测试中，大约认识 ' + a.n + ' 个字' + (p && a.n > p.n ? '，比上次多了 ' + (a.n - p.n) + ' 个' : '') + '。' }); }
  return out;
}
function certReason(k, b) { return certReasons().filter(function (r) { return r.k === k && (!b || r.b === b); })[0] || certReasons()[0]; }
function wrapText(g, s, maxW) {
  const lines = []; let cur = '';
  Array.from(s).forEach(function (ch) { if (g.measureText(cur + ch).width > maxW && cur) { lines.push(cur); cur = /[，。！、]/.test(ch) ? '' : ch; if (/[，。！、]/.test(ch)) lines[lines.length - 1] += ch; } else cur += ch; });
  if (cur) lines.push(cur);
  return lines;
}
/* 画一张 1600×1132（A4 横版比例）的奖状，画好后 cb(dataURL) */
function drawCert(r, cb) {
  const W0 = 1600, H0 = 1132, cv = document.createElement('canvas'); cv.width = W0; cv.height = H0;
  const g = cv.getContext('2d'), F = '"KaiTi","STKaiti","Kaiti SC","楷体","Noto Serif CJK SC","Source Han Serif SC",serif';
  g.fillStyle = '#FFF8E7'; g.fillRect(0, 0, W0, H0);
  g.strokeStyle = '#C0392B'; g.lineWidth = 22; g.strokeRect(30, 30, W0 - 60, H0 - 60);
  g.strokeStyle = '#E0A93B'; g.lineWidth = 6; g.strokeRect(62, 62, W0 - 124, H0 - 124);
  const star = function (x, y, R, c) { g.beginPath(); for (let i = 0; i < 10; i++) { const a = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 ? R * 0.45 : R; g.lineTo(x + rr * Math.cos(a), y + rr * Math.sin(a)); } g.closePath(); g.fillStyle = c; g.fill(); };
  [[110, 110], [W0 - 110, 110], [110, H0 - 110], [W0 - 110, H0 - 110]].forEach(function (p) { star(p[0], p[1], 26, '#E0A93B'); });
  for (let i = 0; i < 9; i++) star(560 + i * 60, 96, i % 2 ? 9 : 13, '#F2C14E');
  g.fillStyle = '#C0392B'; g.textAlign = 'center'; g.textBaseline = 'alphabetic';
  g.font = 'bold 150px ' + F; g.fillText('奖　状', W0 / 2, 300);
  g.textAlign = 'left'; g.fillStyle = '#2B1D0E';
  g.font = 'bold 66px ' + F; g.fillText(kidName(S) + ' 小朋友：', 200, 440);
  g.font = '58px ' + F;
  const body = wrapText(g, '　　' + r.text + '特发此状，继续加油！', W0 - 400);
  body.forEach(function (l, i) { g.fillText(l, 200, 540 + i * 88); });
  g.textAlign = 'right'; g.font = 'bold 54px ' + F; g.fillText('米迪认字', W0 - 220, H0 - 250);
  const d = today().split('-');
  g.font = '46px ' + F; g.fillText(d[0] + ' 年 ' + (+d[1]) + ' 月 ' + (+d[2]) + ' 日', W0 - 200, H0 - 150);
  // 红色圆章
  // 红色圆章盖在“米迪认字”上，不压日期
  const sx = W0 - 330, sy = H0 - 268;
  g.save(); g.globalAlpha = 0.6; g.strokeStyle = '#D6362B'; g.lineWidth = 7; g.beginPath(); g.arc(sx, sy, 70, 0, Math.PI * 2); g.stroke();
  g.lineWidth = 2.5; g.beginPath(); g.arc(sx, sy, 60, 0, Math.PI * 2); g.stroke(); star(sx, sy, 40, '#D6362B'); g.restore();
  // 左下角画米迪
  const svg = mascotSVG('joy').replace('<svg', '<svg xmlns="http://www.w3.org/2000/svg" width="300" height="300"');
  const img = new Image(); let doneOnce = false;
  const fin = function () { if (doneOnce) return; doneOnce = true; let u = ''; try { u = cv.toDataURL('image/png'); } catch (e) { } cb(u); };
  img.onload = function () { try { g.drawImage(img, 150, H0 - 400, 300, 300); } catch (e) { } fin(); };
  img.onerror = fin; setTimeout(fin, 1500);
  img.src = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg);
}
let certURL = '';
function showCert(k, b) {
  const r = certReason(k, b); if (!r) { toast('先认几个字，再来领奖状'); return; }
  modal('<h3>奖状</h3><p class="small muted">正在画……</p>', true);
  drawCert(r, function (u) {
    certURL = u; if (maskEl.hidden) return;
    const canSave = !!(window.AndroidStore && AndroidStore.saveImage);
    modal('<h3>奖状 · ' + esc(r.label) + '</h3><img class="certimg" alt="奖状" src="' + u + '">' +
      '<p class="small muted">' + (canSave ? '保存到相册后可以拿去打印，贴在墙上。' : window.AndroidStore ? '这台平板的系统版本不能直接保存，请截图后打印。' : '下载后可以打印出来。') + '</p>' +
      '<div class="row"><button class="btn go" data-a="certsave">' + (canSave ? '保存到相册' : window.AndroidStore ? '知道了' : '下载图片') + '</button><button class="btn ghost" data-a="mclose">关闭</button></div>', true);
    speak('恭喜你，得到一张奖状！');
  });
}
function certSave() {
  if (!certURL) return;
  const name = '米迪认字奖状-' + kidName(S) + '-' + today() + '.png';
  if (window.AndroidStore && AndroidStore.saveImage) {
    let ok = false; try { ok = AndroidStore.saveImage(certURL.split(',')[1], name) === 'ok'; } catch (e) { }
    toast(ok ? '保存好了：相册 → 米迪认字' : '没保存成功，请截图'); if (ok) closeModal(); return;
  }
  if (window.AndroidStore) { closeModal(); return; }
  const a = document.createElement('a'); a.href = certURL; a.download = name; document.body.appendChild(a); a.click(); a.remove();
}
/* 家长区“本周”里的奖状卡片 */
function certPanelHTML() {
  const rs = certReasons(); if (!rs.length) return '';
  return '<div class="panel"><h4>奖状</h4><p class="small">生成一张写着孩子名字的奖状，保存后可以打印。挑一个理由：</p><div class="row wrapr">' +
    rs.map(function (r) { return '<button class="btn sm ghost" data-a="cert" data-k="' + r.k + '"' + (r.b ? ' data-b="' + r.b + '"' : '') + '>' + esc(r.label) + '</button>'; }).join('') + '</div></div>';
}
