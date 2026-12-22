/* ========== 家长区 ========== */
let gateAns = 0, pTab = 'week', charBook = null, charQ = '';
const RAMP = ['#1757ac', '#2370cd', '#338ced', '#6aabf1', '#b6d5f8'];   // 星尘 → 星球（同一色相，由暗到亮）
const STAGE_NAMES = ['星尘（还没点亮）', '小星星', '亮星星', '大星星', '星球'];
function stageIdx(l) { return l <= 0 ? 0 : l <= 2 ? 1 : l <= 4 ? 2 : l === 5 ? 3 : 4; }

let gateNext = null;
function askGate(next, note) {
  if (typeof note !== 'string') note = '';   // 从按钮点进来时第二个参数是点击事件
  gateNext = typeof next === 'function' ? next : null;
  const a = 6 + Math.floor(Math.random() * 4), b = 6 + Math.floor(Math.random() * 4); gateAns = a * b;
  modal('<h3>' + (note ? '请大人确认' : '家长区') + '</h3>' + (note ? '<p class="small">' + esc(note) + '</p>' : '') + '<p>请大人回答：' + a + ' × ' + b + ' = ?</p><input id="gate" inputmode="numeric" autocomplete="off" aria-label="答案"><div class="row"><button class="btn go" data-a="gateok">' + (note ? '确认' : '进入') + '</button><button class="btn ghost" data-a="mclose">取消</button></div>', true);
  later(function () { const i = $('#gate'); if (i) i.focus(); }, 60);
}
function showParent(tab) {
  clearTimers(); screen = 'parent'; engineScene('parent');
  pTab = tab || pTab;
  const tabs = [['week', '本周'], ['wish', '心愿单'], ['stats', '学习统计'], ['progress', '课本进度'], ['chars', '字表'], ['tests', '测验记录'], ['dicts', '听写本'], ['kids', '孩子账号'], ['set', '设置'], ['help', '使用建议']];
  let body = '';
  if (pTab === 'week') body = weekHTML();
  else if (pTab === 'wish') body = wishHTML();
  else if (pTab === 'stats') body = statsHTML();
  else if (pTab === 'progress') body = progressHTML();
  else if (pTab === 'chars') body = charsHTML();
  else if (pTab === 'set') body = settingsHTML();
  else if (pTab === 'kids') body = kidsHTML();
  else if (pTab === 'tests') body = testsHTML();
  else if (pTab === 'dicts') body = dictsHTML();
  else body = helpHTML();
  if (syncDue()) body = syncCardHTML() + body;
  app.innerHTML = topBar('家长区', (S.name ? esc(S.name) + ' · ' : '') + '认识 ' + knownCount() + ' 个字', '<button class="btn sm ghost" data-a="home">返回基地</button>') +
    '<main class="wrap parent"><nav class="tabs">' + tabs.map(function (t) { return '<button class="tab' + (t[0] === pTab ? ' on' : '') + '" data-a="ptab" data-t="' + t[0] + '">' + t[1] + '</button>'; }).join('') + '</nav>' + body + '</main>';
}

/* ---------- 每两周对一下学校进度 ---------- */
function syncCardHTML() {
  const L = LESSONS[S.progress];
  return '<div class="panel sec synccard"><h3>学校学到哪一课了？</h3><p class="small">米迪现在教到 <b>' + esc(L.bookName + ' · ' + L.unit + ' · ' + L.name) + '</b>。和学校差不多就点“一样”；学校快了或慢了，去“课本进度”里调一下。每两周问一次。</p>' +
    '<div class="row"><button class="btn mint" data-a="syncok">一样，不用改</button><button class="btn ghost" data-a="syncgo">去调整</button></div></div>';
}
/* ---------- 本周（家长周报） ---------- */
function weekStartOf(d) { const a = d.split('-').map(Number), dow = (new Date(a[0], a[1] - 1, a[2]).getDay() + 6) % 7; return addDays(d, -dow); }
function weekData(ws) {
  const t = today(), r = { days: [], studied: 0, a: 0, ok: 0, s: 0, nw: 0, dn: 0, dok: 0, wc: {} };
  for (let i = 0; i < 7; i++) {
    const d = addDays(ws, i), L = S.log[d] || {};
    r.days.push({ d: d, on: !!L.x, fut: d > t, today: d === t });
    if (L.x) r.studied++;
    r.a += L.a || 0; r.ok += L.ok || 0; r.s += L.s || 0; r.nw += L.n || 0;   // 新字按每天学习记录算（设满级星球、摸底点亮的不算）
    const wc = L.wc || {};
    Object.keys(wc).forEach(function (c) { const e = wc[c], m = r.wc[c] || (r.wc[c] = [0, e[1], '']); m[0] += e[0]; m[1] = e[1]; if (e[2]) m[2] = e[2]; });
  }
  const we = addDays(ws, 6);
  (S.dicts || []).forEach(function (x) { if (x.d >= ws && x.d <= we) { r.dn += x.n || 0; r.dok += x.ok || 0; } });
  return r;
}
function wrongWhy(e) {
  const n = e[0], o = e[2];
  return { see: o ? '和“' + esc(o) + '”分不清' : '认错了', read: '读错了', sound: '读音选错了', use: '组词时用错了字', write: '听写写错了', shape: '笔画数错了', part: '偏旁拼错了' }[e[1]] + '<br>' + n + ' 次';
}
function trendTxt(a, b, unit) { if (b == null) return ''; const d = a - b; return d > 0 ? '比上周多 ' + d + unit : d < 0 ? '比上周少 ' + (-d) + unit : '和上周一样'; }
function levelChartHTML() {
  const H = (S.levels || []).slice(-6);
  if (!H.length) return '<div class="panel wk-level"><h4>识字量</h4><p class="muted small">还没测过。孩子可以在首页“小测验”里点“我认识多少字？”，大约 5 分钟，每月测一次就能画出曲线。</p></div>';
  const mx = niceMax(Math.max.apply(null, H.map(function (x) { return x.n; }).concat([50]))), W = window.innerWidth < 600 ? 340 : 560, Ht = 150, x0 = 46, y0 = 16, ph = 110;
  const xs = function (i) { return H.length === 1 ? x0 + (W - x0) / 2 : x0 + 30 + i * ((W - x0 - 70) / (H.length - 1)); };
  const ys = function (v) { return y0 + ph - v / mx * ph; };
  const pts = H.map(function (x, i) { return xs(i).toFixed(1) + ',' + ys(x.n).toFixed(1); }).join(' ');
  const last = H[H.length - 1], prev = H.length > 1 ? H[H.length - 2] : null;
  return '<div class="panel wk-level"><h4>识字量（每月测一次）</h4><p class="sub">最近一次：' + last.d + '，大约 <b>' + last.n + '</b> 个字' + (prev ? '，比上次' + (last.n >= prev.n ? '多 ' + (last.n - prev.n) : '少 ' + (prev.n - last.n)) + ' 个' : '') + '</p>' +
    '<svg viewBox="0 0 ' + W + ' ' + Ht + '" role="img" aria-label="识字量曲线：' + H.map(function (x) { return x.d + ' 约 ' + x.n + ' 字'; }).join('，') + '">' +
    [0, .5, 1].map(function (f) { const y = (y0 + ph - f * ph).toFixed(1); return '<line x1="' + x0 + '" y1="' + y + '" x2="' + W + '" y2="' + y + '" stroke="rgba(110,124,220,.3)"/><text x="' + (x0 - 6) + '" y="' + (+y + 4) + '" fill="#9AA3E0" font-size="12" text-anchor="end">' + Math.round(mx * f) + '</text>'; }).join('') +
    (H.length > 1 ? '<polyline points="' + pts + '" fill="none" stroke="#FFD23F" stroke-width="3" stroke-linejoin="round"/>' : '') +
    H.map(function (x, i) { return '<circle cx="' + xs(i).toFixed(1) + '" cy="' + ys(x.n).toFixed(1) + '" r="5" fill="#FFD23F" stroke="#151A4F" stroke-width="2"/><text x="' + xs(i).toFixed(1) + '" y="' + (Ht - 4) + '" fill="#9AA3E0" font-size="12" text-anchor="middle">' + (+x.d.slice(5, 7)) + '月' + (+x.d.slice(8)) + '日</text>'; }).join('') +
    '</svg></div>';
}
/* 这一周的数字和文字：家长区“本周”页和周报图片共用 */
function weekInfo() {
  const t = today(), ws = weekStartOf(t), cur = weekData(ws), prev = weekData(addDays(ws, -7));
  const first = Object.keys(S.log || {}).sort()[0] || today();   // 第一次用之前的日子不算“没学”
  cur.days.forEach(function (x) { if (x.d < first) x.pre = true; });
  const missed = cur.days.filter(function (x) { return !x.on && !x.fut && !x.today && !x.pre; }).map(function (x) { return '周' + '一二三四五六日'.charAt(cur.days.indexOf(x)); });
  const acc = cur.a ? Math.round(cur.ok / cur.a * 100) : null, pacc = prev.a ? Math.round(prev.ok / prev.a * 100) : null;
  const mins = cur.studied ? Math.round(cur.s / cur.studied / 60) : 0;
  const L = LESSONS[Math.min(S.progress, BASE_LESSONS - 1)];
  const wl = Object.keys(cur.wc).sort(function (a, b) { return cur.wc[b][0] - cur.wc[a][0]; }).slice(0, 6);
  // 下周米迪会怎么安排：只写 App 真的会做的事（纯文字，网页里再转义）
  const plan = [];
  const see = wl.filter(function (c) { return cur.wc[c][1] === 'see' && cur.wc[c][2]; }), wr = wl.filter(function (c) { return cur.wc[c][1] === 'write'; });
  if (wl.length) plan.push('答错的字第二天会再出现。');
  if (see.length) plan.push(see.map(function (c) { return '“' + c + '”和“' + cur.wc[c][2] + '”'; }).join('、') + '这几对容易混，打陨石时会把它们放在一起考。');
  if (wr.length) plan.push('写错的' + wr.map(function (c) { return '“' + c + '”'; }).join('') + '，第二天在写一写里再写，打陨石里也会辨一辨。');
  if (reviewDayName()) plan.push(reviewDayName() + '是复习日，不学新字，把不牢的字擦亮。');
  if (cur.studied && cur.studied < 4 && !cur.days[6].fut) plan.push('这周只学了 ' + cur.studied + ' 天。每天学 10 分钟，比隔几天学一次记得牢。');
  const trN = cur.days.reduce(function (n, x) { return n + ((S.log[x.d] || {}).tr || 0); }, 0);
  if (trN) plan.push('这周有 ' + trN + ' 次米迪看孩子连着答错，请孩子先休息了。如果常这样，可以在设置里少学几个新字。');
  if (!plan.length) plan.push('照常就好。');
  const accTip = acc == null ? '这周还没答题' : acc >= 80 ? '80% 以上，节奏合适' : acc >= 65 ? '有点吃力，答错的字会更快再出现' : '比较吃力，可以在设置里少学几个新字';
  return { t: t, ws: ws, we: addDays(ws, 6), cur: cur, prev: prev, hasPrev: prev.studied > 0, missed: missed, acc: acc, pacc: pacc, accTip: accTip, mins: mins, L: L, wl: wl, plan: plan };
}
function mdTxt(d) { return (+d.slice(5, 7)) + '月' + (+d.slice(8)) + '日'; }
function weekHTML() {
  const w = weekInfo(), cur = w.cur, prev = w.prev, ws = w.ws, wl = w.wl, L = w.L;
  const head = '<div class="panel wk-head"><div><small class="muted">' + mdTxt(ws) + ' – ' + mdTxt(w.we) + '</small>' +
    '<b>这周学了 ' + cur.studied + ' 天</b><span class="muted small">' + (w.missed.length ? w.missed.join('、') + '没学' : (cur.studied ? '到今天为止每天都学了' : '这周还没开始')) + '</span></div>' +
    '<div class="wk-dots">' + cur.days.map(function (x, i) { return '<span class="' + (x.on ? 'on' : x.fut || x.pre ? 'fut' : x.today ? 'td' : 'off') + '"><i></i>' + '一二三四五六日'.charAt(i) + '</span>'; }).join('') + '</div></div>';
  const tiles = '<div class="tiles wk-tiles">' +
    '<div class="tile"><small>新认识的字</small><b class="y">' + cur.nw + '</b><span>' + (w.hasPrev ? trendTxt(cur.nw, prev.nw, ' 个') + '<br>' : '') + '学到' + esc(L.bookName) + '“' + esc(L.name) + '”</span></div>' +
    '<div class="tile"><small>会写的字</small><b class="c">' + writeCount() + '</b><span>' + (cur.dn ? '这周听写 ' + cur.dn + ' 个，写对 ' + cur.dok + ' 个' : '这周还没听写') + '</span></div>' +
    '<div class="tile"><small>答题答对</small><b class="g">' + (w.acc == null ? '—' : w.acc + '%') + '</b><span>' + (w.acc != null && w.pacc != null ? '上周 ' + w.pacc + '%<br>' : '') + w.accTip + '</span></div>' +
    '<div class="tile"><small>每天用时</small><b class="p">' + w.mins + '<em> 分钟</em></b><span>' + (cur.studied ? '学了的日子平均' : '这周还没学') + '</span></div></div>';
  const wrong = '<div class="panel"><h4>这周反复出错的字</h4>' + (wl.length
    ? '<div class="wk-wrong">' + wl.map(function (c) { return '<button class="wk-w" data-a="say" data-c="' + esc(c) + '"><b>' + esc(c) + '</b><span>' + wrongWhy(cur.wc[c]) + '</span></button>'; }).join('') + '</div>' +
      '<div class="row"><button class="btn sm ghost" data-a="sheetgo" data-k="week">把这些字排成练字纸</button></div>'
    : '<p class="muted small">' + (!cur.a ? '这周还没有答题记录。' : cur.days.some(function (x) { return S.wcSince && x.d < S.wcSince && S.log[x.d] && S.log[x.d].a; }) ? '从 ' + (+S.wcSince.slice(5, 7)) + ' 月 ' + (+S.wcSince.slice(8)) + ' 日起记录答错的字（更新到这个版本的那天），之后答错的字会列在这里。' : '这周没有答错的字，真棒。') + '</p>') + '</div>';
  const tips = '<div class="panel wk-plan"><h4>下周米迪会这样安排</h4><ul>' + w.plan.map(function (x) { return '<li>' + esc(x) + '</li>'; }).join('') + '</ul><p class="small">不用您做什么。想多练可以在“听写本”里选写错过的字。</p></div>';
  const share = '<div class="panel wk-share"><p class="small">把这周的情况存成一张图片，用微信发给不在身边的家人。</p><button class="btn mint sm" data-a="weekimg">存成图片</button></div>';
  return head + share + tiles + levelChartHTML() + wishWeekHTML(ws) + wrong + tips + certPanelHTML();
}
function writeCount() { return Object.keys(S.wr || {}).filter(function (c) { const k = S.wr[c]; return k && k.r > 0 && k.l >= 1; }).length; }
function levelRowsHTML() {
  const H = (S.levels || []).slice().reverse();
  if (!H.length) return '';
  return '<div class="panel" style="margin-bottom:14px"><h3>识字量测试</h3><p class="small muted">按课本 10 册分档抽测，听音在长得像的字里找，结果已经扣掉了蒙对的可能，是个大概数。</p><div class="scroll"><table class="tbl"><thead><tr><th>日期</th><th>大约认识</th><th>测了几个字</th></tr></thead><tbody>' +
    H.map(function (x) { return '<tr><td>' + x.d + '</td><td>' + x.n + ' 字</td><td>' + (x.q || '') + '</td></tr>'; }).join('') + '</tbody></table></div></div>';
}
/* ---------- 统计 ---------- */
function niceMax(v) { if (v <= 5) return 5; if (v <= 10) return 10; if (v <= 20) return 20; if (v <= 50) return Math.ceil(v / 10) * 10; return Math.ceil(v / 50) * 50; }
function statsHTML() {
  const t = today(), lg = function (d) { return S.log[d] || { a: 0, ok: 0, n: 0, s: 0, x: 0 }; };
  const L0 = lg(t);
  let wDays = 0, wSec = 0, wA = 0, wOk = 0;
  for (let i = 0; i < 7; i++) { const L = lg(addDays(t, -i)); if (L.x) wDays++; wSec += L.s || 0; wA += L.a; wOk += L.ok; }
  const unlocked = unlockedChars();
  const tiles = '<div class="tiles">' +
    '<div class="tile"><small>今天答题</small><b>' + L0.a + '</b><span>' + (L0.a ? '正确率 ' + Math.round(L0.ok / L0.a * 100) + '%' : '今天还没练') + '</span></div>' +
    '<div class="tile"><small>最近 7 天</small><b>' + wDays + ' 天</b><span>共 ' + Math.round(wSec / 60) + ' 分钟' + (wA ? ' · 正确率 ' + Math.round(wOk / wA * 100) + '%' : '') + '</span></div>' +
    '<div class="tile"><small>认识的字</small><b>' + knownCount() + '</b><span>已学课文里共 ' + unlocked.length + ' 个字</span></div>' +
    '<div class="tile"><small>完全记住（星球）</small><b>' + planetCount() + '</b><span>连续打卡 ' + streakNow() + ' 天</span></div></div>';
  // 近 14 天答题
  const days = []; for (let i = 13; i >= 0; i--) days.push(addDays(t, -i));
  const mx = niceMax(Math.max.apply(null, days.map(function (d) { return lg(d).a; }).concat([1])));
  const cols = days.map(function (d, i) {
    const L = lg(d), ok = L.ok, no = Math.max(0, L.a - L.ok);
    return '<div class="cl" data-a="ctip" data-i="' + i + '" data-tip="' + esc(d.slice(5).replace('-', '月') + '日：答对 ' + ok + '，答错 ' + no + '，学了 ' + Math.round((L.s || 0) / 60) + ' 分钟，新点亮 ' + (L.n || 0) + ' 字') + '">' +
      (ok ? '<i class="sg ok" style="height:' + (ok / mx * 100).toFixed(1) + '%"></i>' : '') + (no ? '<i class="sg no" style="height:' + (no / mx * 100).toFixed(1) + '%"></i>' : '') + '</div>';
  }).join('');
  const daily = '<div class="panel chart" id="ch-daily"><h4>近 14 天答题</h4><p class="sub">点柱子看当天详情</p><div class="lg"><span><i style="background:var(--s1)"></i>答对</span><span><i style="background:var(--s2)"></i>答错</span></div>' +
    '<div class="cols"><div class="yax"><span style="bottom:100%">' + mx + '</span><span style="bottom:50%">' + (mx / 2) + '</span><span style="bottom:0">0</span></div><div class="plot"><i class="gl" style="top:0"></i><i class="gl" style="top:50%"></i>' + cols + '</div></div>' +
    '<div class="xax">' + days.map(function (d, i) { return '<span>' + (i % 3 === 1 || i === 13 ? (i === 13 ? '今天' : +d.slice(8)) : '') + '</span>'; }).join('') + '</div>' +
    '<details class="data"><summary>查看数据表</summary><div class="scroll"><table class="tbl"><thead><tr><th>日期</th><th>答对</th><th>答错</th><th>分钟</th><th>新点亮</th></tr></thead><tbody>' +
    days.slice().reverse().map(function (d) { const L = lg(d); return '<tr><td>' + d + '</td><td>' + L.ok + '</td><td>' + Math.max(0, L.a - L.ok) + '</td><td>' + Math.round((L.s || 0) / 60) + '</td><td>' + (L.n || 0) + '</td></tr>'; }).join('') + '</tbody></table></div></details></div>';
  // 星星等级分布
  const cnt = [0, 0, 0, 0, 0]; unlocked.forEach(function (c) { cnt[stageIdx(lv(c))]++; });
  const tot = Math.max(1, unlocked.length);
  const dist = '<div class="panel chart"><h4>已学课文的字，点亮到哪一步了</h4><p class="sub">共 ' + unlocked.length + ' 个字，越往右越熟</p>' +
    '<div class="stack1">' + cnt.map(function (n, i) { return n ? '<i style="width:' + (n / tot * 100).toFixed(2) + '%;background:' + RAMP[i] + '" title="' + STAGE_NAMES[i] + ' ' + n + '"></i>' : ''; }).join('') + '</div>' +
    '<div class="lg" style="margin-top:10px">' + cnt.map(function (n, i) { return '<span><i style="background:' + RAMP[i] + '"></i>' + STAGE_NAMES[i] + ' ' + n + '</span>'; }).join('') + '</div></div>';
  // 各册进度
  const books = '<div class="panel chart"><h4>各册认识了多少</h4><p class="sub">统编版小学语文一至五年级识字表</p>' + BOOKS.map(function (b) {
    const all = Object.keys(CH).filter(function (c) { return CH[c].book === b.id; }), k = all.filter(function (c) { return lv(c) > 0; }).length;
    return '<div class="bk"><span>' + b.name + '</span><span class="tr"><i style="width:' + (k / all.length * 100).toFixed(1) + '%"></i></span><em>' + k + ' / ' + all.length + '</em></div>';
  }).join('') + '</div>';
  // 学习日历
  const now = new Date(), dow = (now.getDay() + 6) % 7, start = addDays(t, -(7 * 11 + dow));
  let cells = '';
  for (let i = 0; i < 84; i++) {
    const d = addDays(start, i), fut = d > t, a = lg(d).a;
    const h = fut ? 'fut' : a >= 40 ? 'h4' : a >= 20 ? 'h3' : a >= 10 ? 'h2' : a > 0 ? 'h1' : '';
    cells += '<i class="' + h + '"' + (fut ? '' : ' data-a="htip" data-tip="' + d + '：答了 ' + a + ' 题"') + '></i>';
  }
  const heat = '<div class="panel chart" id="ch-heat"><h4>学习日历</h4><p class="sub">最近 12 周，每格一天，颜色越亮答题越多</p><div class="heat">' + cells + '</div>' +
    '<div class="hl">少<i style="background:#232A5C"></i><i style="background:#1757ac"></i><i style="background:#2370cd"></i><i style="background:#338ced"></i><i style="background:#6aabf1"></i>多</div></div>';
  // 最难记的字
  const hard = Object.keys(S.cards).filter(function (c) { return S.cards[c].w > 0; }).sort(function (a, b) { const x = S.cards[a], y = S.cards[b]; return (y.w - y.r * .3) - (x.w - x.r * .3); }).slice(0, 10);
  const hardH = '<div class="panel"><h3>最难记的字</h3>' + (hard.length ? '<div class="scroll"><table class="tbl"><thead><tr><th>字</th><th>拼音</th><th>对 / 错</th><th>现在</th><th>下次复习</th></tr></thead><tbody>' +
    hard.map(function (c) { const k = S.cards[c]; return '<tr><td><button class="kc l' + k.l + '" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button></td><td>' + esc(info(c).py) + '</td><td>' + k.r + ' / ' + k.w + '</td><td>' + STAGE[k.l] + '</td><td>' + nextLabel(c) + '</td></tr>'; }).join('') + '</tbody></table></div><p class="small muted" style="margin-top:8px">这些字可以在生活里多找一找，或者写在卡片上贴在家里。</p>'
    : '<p class="muted">还没有答错过的字。</p>') + '</div>';
  return tiles + '<div class="home" style="margin-top:16px"><div>' + daily + dist + '</div><div>' + books + heat + '</div></div>' + hardH;
}
function showTip(el) {
  $$('.tipbox').forEach(function (n) { n.parentNode.removeChild(n); });
  $$('.cl.on').forEach(function (n) { n.classList.remove('on'); });
  const box = el.closest('.chart'); if (!box) return;
  const r = el.getBoundingClientRect(), b = box.getBoundingClientRect();
  const tip = document.createElement('div'); tip.className = 'tipbox'; tip.textContent = el.getAttribute('data-tip');
  box.appendChild(tip);
  const w = tip.offsetWidth, x = clamp(r.left - b.left + r.width / 2, w / 2 + 6, b.width - w / 2 - 6);
  tip.style.left = x + 'px'; tip.style.top = (r.top - b.top - 6) + 'px';
  el.classList.add('on');
}

/* ---------- 课本进度 ---------- */
function progressHTML() {
  const L = LESSONS[S.progress], pq = placeQueue().length, pu = priorLessonsUnlit(S.progress);
  const curLeft = L.chars.filter(function (c) { return lv(c) === 0; }).length;
  const firstUnlit = pu.lessons[0];
  return '<div class="panel sec"><h3>学校里学到哪一课了？</h3><p class="small muted">新字会从当前选定的这一课开始出。开着“自动进入下一课”时，学完一课会自动往后走；往后跳课时可以按需跳过或把前面设为满级星球，往回调到已学完的课会自动暂停自动进课。</p>' +
    '<div class="fld"><span>册</span>' + bookSelect('p-book', L.book) + '</div><div class="fld"><span>课</span><span id="p-lw">' + lessonSelect('p-lesson', L.book, L.idx) + '</span></div>' +
    '<div class="setrow"><label>学完一课自动进入下一课</label><div class="seg"><button class="' + (S.settings.auto !== false ? 'on' : '') + '" data-a="autoadv" data-v="1">开</button><button class="' + (S.settings.auto === false ? 'on' : '') + '" data-a="autoadv" data-v="0">关</button></div></div>' +
    '<div class="setrow"><label>预习下一课</label><div class="seg"><button class="' + (S.settings.preview ? 'on' : '') + '" data-a="prev" data-v="1">开</button><button class="' + (!S.settings.preview ? 'on' : '') + '" data-a="prev" data-v="0">关</button></div></div>' +
    '<div class="setrow"><label>孩子自己选择多学<small class="muted">（做完今天的航线后，每天最多再学 ' + EXTRA_MAX + ' 次，每次 ' + EXTRA_N + ' 个字；这一课学完了就提前学下一课）</small></label><div class="seg"><button class="' + (S.settings.more !== false ? 'on' : '') + '" data-a="morex" data-v="1">开</button><button class="' + (S.settings.more === false ? 'on' : '') + '" data-a="morex" data-v="0">关</button></div></div>' +
    '<p class="msg">现在：<b>' + esc(L.bookName + ' · ' + L.unit + ' · ' + L.name) + '</b>（' + (curLeft ? '本课还有 ' + curLeft + ' 字未点亮' : '本课已全部点亮') + '）。</p>' +
    (pu.chars.length ? '<div class="jnote"><p>前面还有 <b>' + pu.lessons.length + ' 课（' + pu.chars.length + ' 字）</b> 未点亮（最早：' + esc(firstUnlit.bookName + ' · ' + firstUnlit.name) + '）。</p><div class="row">' +
      '<button class="btn sm" data-a="catchup">去补学</button>' +
      (pq ? '<button class="btn sm ghost" data-a="place">快速摸底（' + pq + '）</button>' : '') +
      '<button class="btn sm mint" data-a="mprior">前面全部设为满级星球（' + pu.chars.length + ' 字）</button></div></div>' : '') + '</div>' +
    '<div class="panel sec"><h3>快速摸底</h3><p class="small muted">把学校已经教过、但还没点亮的字快速过一遍：孩子读，大人按“认识/不认识”。认识的直接变成亮星星，不认识的留在学习队列里。每次 20 个。</p>' +
    '<div class="row"><button class="btn mint" data-a="place"' + (pq ? '' : ' disabled') + '>开始摸底（还有 ' + pq + ' 个）</button></div></div>' +
    '<div class="panel sec"><h3>自定义字组</h3><p class="small muted">课外书、六年级生字、或者孩子总是认错的字，都可以建一个字组。字组里的字会和课本的字一起学。</p>' +
    (S.custom.length ? S.custom.map(function (g, i) { return '<div class="setrow"><label>' + esc(g.name) + '<small class="muted">（' + hanOnly(g.chars).length + ' 字）</small></label><button class="btn sm danger" data-a="cdel" data-i="' + i + '">删除</button></div>'; }).join('') : '') +
    '<label class="fld" for="c-name"><span>字组名字</span><input id="c-name" maxlength="20" placeholder="例如：课外书生字" autocomplete="off"></label>' +
    '<label class="fld" for="c-chars"><span>字（可以连着打，标点和空格会自动去掉）</span><textarea id="c-chars" placeholder="例如：秋季苹果"></textarea></label>' +
    '<div class="row"><button class="btn" data-a="cadd">添加字组</button></div><p class="small muted">内置字库里没有的字，拼音和组词是空的，可以到“字表”里补上。</p></div>';
}

/* ---------- 字表 ---------- */
function charsHTML() {
  const books = allBooks();
  if (!charBook || !books.some(function (b) { return b.id === charBook; })) charBook = (LESSONS[S.progress] || LESSONS[0]).book;
  return '<div class="panel sec"><div class="row" style="justify-content:space-between"><h3>字表</h3><input id="q-search" style="max-width:220px" placeholder="搜一个字" value="' + esc(charQ) + '" autocomplete="off"></div>' +
    bookPickerHTML(charBook, 'cbook') +
    '<div class="lg">' + STAGE_NAMES.map(function (n, i) { return '<span><i style="background:' + (i ? RAMP[i] : 'rgba(255,255,255,.12)') + '"></i>' + n + '</span>'; }).join('') + '</div>' +
    '<p class="small muted">点一个字可以修改拼音、组词、记忆小故事，或者直接标记认识。</p><div id="clist">' + charList() + '</div></div>';
}
function charList() {
  const q = hanOnly(charQ);
  if (q.length) {
    return q.map(function (c) {
      if (!CH[c]) return '<p class="muted">“' + esc(c) + '”不在字库里，可以在“课本进度 → 自定义字组”里添加。</p>';
      const L = LESSONS[CH[c].lesson];
      return '<div class="setrow"><button class="kc l' + lv(c) + '" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button><span style="flex:1">' + esc(info(c).py) + ' · ' + esc(L ? L.bookName + ' ' + L.name : '') + ' · ' + STAGE[lv(c)] + '</span></div>';
    }).join('');
  }
  return lessonsOf(charBook).map(function (L) {
    const open = lessonOpen(L);
    return '<div class="setrow" style="align-items:flex-start"><label style="width:9em;flex:none">' + esc(L.name) + (open ? '' : '<br><small class="muted">还没学到</small>') + '</label><div class="kchips" style="flex:1">' +
      L.chars.map(function (c) { return '<button class="kc l' + lv(c) + (open ? '' : ' lk') + '" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button>'; }).join('') + '</div></div>';
  }).join('');
}
function editModal(c) {
  const x = info(c), k = S.cards[c];
  modal('<h3 style="text-align:center;font:400 54px/1 var(--kai)">' + esc(c) + '</h3>' +
    '<label class="fld" for="ed-py"><span>拼音（带声调）</span><input id="ed-py" value="' + esc(x.py) + '" autocomplete="off"></label>' +
    '<label class="fld" for="ed-w"><span>组词（用逗号或空格隔开，第一个用来读音提示）</span><input id="ed-w" value="' + esc(x.words.join('，')) + '" autocomplete="off"></label>' +
    '<label class="fld" for="ed-s"><span>记一记（小故事，可以不填）</span><textarea id="ed-s">' + esc(x.story) + '</textarea></label>' +
    '<label class="fld" for="ed-e"><span>图片（一个表情符号，可以不填）</span><input id="ed-e" value="' + esc(x.emoji) + '" autocomplete="off"></label>' +
    '<p class="small muted">' + STAGE[lv(c)] + (k ? ' · 对 ' + k.r + ' 次，错 ' + k.w + ' 次' : '') + ' · 下次复习：' + nextLabel(c) + '</p>' +
    '<div class="row"><button class="btn go" data-a="edsave" data-c="' + esc(c) + '">保存</button><button class="btn ghost" data-a="mclose">取消</button></div>' +
    '<div class="row"><button class="btn sm ghost" data-a="edknow" data-c="' + esc(c) + '">标记为认识</button><button class="btn sm danger" data-a="edreset" data-c="' + esc(c) + '">重新学这个字</button></div>');
}

/* ---------- 听写本 ---------- */
function dictsHTML() {
  const T = Array.isArray(S.dicts) ? S.dicts : [], wr = dictWrongList(), ws = Object.keys(writableSet());
  const good = ws.filter(function (c) { return wrLv(c) >= 3; }).length, tried = ws.filter(function (c) { return S.wr && S.wr[c]; }).length;
  const last = T[0];
  const tiles = '<div class="tiles"><div class="tile"><small>听写次数</small><b>' + T.length + '</b><span>' + (last ? '最近一次 ' + last.d.slice(5).replace('-', '月') + '日' : '还没听写过') + '</span></div>' +
    '<div class="tile"><small>最近一次写对</small><b>' + (last ? Math.round(last.ok / Math.max(1, last.n) * 100) + '%' : '—') + '</b><span>' + (last ? last.ok + ' / ' + last.n + (last.peek ? ' · 偷看 ' + last.peek + ' 次' : '') : '') + '</span></div>' +
    '<div class="tile"><small>会写的字</small><b>' + good + '</b><span>学到的课里要会写 ' + ws.length + ' 个，写过 ' + tried + ' 个</span></div></div>';
  const start = '<div class="panel sec"><h3>开始听写</h3><p class="small muted">米迪报字或词，孩子用手指写在田字格里。每写一笔都会和这个字这一笔的样子、顺序比对，写错了马上提示，写完自动判断：写对、写出来但不熟（错笔多、看了提示或偷看）、不会写（点“不会写”，米迪示范后照着写一遍）。不熟和不会写的字过一两天会再听写，连续写对几次就算会写了。' +
    '一年级上册还有拼音听写：“拼一拼”选声母、韵母、声调（自动判断）；在四线三格里手写的拼音，写完和答案对一对，孩子或大人判断。<br>难度“轻松”“标准”时一二年级可以“偷看一下”；二年级以上（或进阶以上）报词语。<br>' +
    '写字表来自统编版课本（每册“写字表”）；一年级按课分好，二年级以上按课文顺序自动分到每一课，个别字可能差一两课。</p><div class="row">' +
    dictScopes().map(function (o) { return '<button class="btn' + (o[0] === 'wrong' ? ' mint' : '') + '" data-a="dstart" data-k="' + o[0] + '">' + o[1] + '</button>'; }).join('') + '</div></div>';
  const book = wr.length ? '<div class="panel sec"><h3>错字本（' + wr.length + '）</h3><div class="kchips">' + wr.map(function (c) { return '<button class="kc" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button>'; }).join('') + '</div><div class="row"><button class="btn mint" data-a="dstart" data-k="wrong">再听写这些字</button></div></div>' : '';
  const rows = T.length ? '<div class="panel"><h3>听写记录</h3><div class="scroll"><table class="tbl"><thead><tr><th>日期</th><th>范围</th><th>写对</th><th>写错的字</th></tr></thead><tbody>' +
    T.map(function (r) {
      const pct = Math.round(r.ok / Math.max(1, r.n) * 100);
      return '<tr><td>' + esc(r.d) + '</td><td>' + esc(dictScopeName(r.s)) + (r.py ? '<br><small class="muted">含拼音 ' + r.pyok + '/' + r.py + '</small>' : '') + '</td><td><span class="tpct"><i style="width:' + pct + '%"></i></span>' + r.ok + ' / ' + r.n + '</td><td><div class="kchips">' +
        (r.wrong ? Array.from(r.wrong).map(function (c) { return '<button class="kc" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button>'; }).join('') : '<span class="muted">全对</span>') + '</div></td></tr>';
    }).join('') + '</tbody></table></div></div>' : '<div class="panel"><h3>听写记录</h3><p class="muted">还没有听写记录。</p></div>';
  return tiles + start + book + sheetPanelHTML() + rows;
}

/* ---------- 测验记录 ---------- */
function testsHTML() {
  const T = Array.isArray(S.tests) ? S.tests : [], nL = learnedList().length;
  const gr = gradesAvail().map(function (g) {
    const all = Object.keys(CH).filter(function (c) { return CH[c].book && gradeOf(CH[c].book) === g; }), k = all.filter(function (c) { return lv(c) > 0; }).length;
    return '<div class="bk"><span>' + GRADE_NAMES[g] + '年级</span><span class="tr"><i style="width:' + (k / Math.max(1, all.length) * 100).toFixed(1) + '%"></i></span><em>' + k + ' / ' + all.length + '</em></div>';
  }).join('');
  const last = T[0];
  const tiles = '<div class="tiles"><div class="tile"><small>测验次数</small><b>' + T.length + '</b><span>' + (last ? '最近一次 ' + last.d.slice(5).replace('-', '月') + '日' : '还没测过') + '</span></div>' +
    '<div class="tile"><small>最近一次正确率</small><b>' + (last ? Math.round(last.ok / Math.max(1, last.n) * 100) + '%' : '—') + '</b><span>' + (last ? esc(testKindName(last.k)) + ' · ' + last.ok + ' / ' + last.n : '') + '</span></div></div>';
  const start = '<div class="panel sec"><h3>开始一次测验</h3><p class="small muted">孩子自己在首页点“小测验”也可以。题目有听音找字、看拼音找字、读组词（有语音识别时）。孩子那边不显示分数，答错时米迪会把正确的字指给他看。<br>测完后：学过但答错的字会提前复习；课本里还没在应用中学过、但孩子认识的字，会直接点亮，以后不用再从头学。</p><div class="row">' +
    '<button class="btn" data-a="tstart" data-k="level">我认识多少字？（约 5 分钟）</button>' +
    '<button class="btn mint" data-a="tstart" data-k="learned"' + (nL >= 5 ? '' : ' disabled') + '>学过的字（' + Math.min(15, nL) + ' 题）</button>' +
    gradesAvail().map(function (g) { return '<button class="btn" data-a="tstart" data-k="g' + g + '">' + GRADE_NAMES[g] + '年级的字（20 题）</button>'; }).join('') + '</div></div>';
  const rows = T.length ? '<div class="panel"><h3>测验记录</h3><div class="scroll"><table class="tbl"><thead><tr><th>日期</th><th>测的范围</th><th>答对</th><th>新点亮</th><th>答错的字</th></tr></thead><tbody>' +
    T.map(function (r) {
      const pct = Math.round(r.ok / Math.max(1, r.n) * 100);
      return '<tr><td>' + esc(r.d) + '</td><td>' + esc(testKindName(r.k)) + '</td><td><span class="tpct"><i style="width:' + pct + '%"></i></span>' + r.ok + ' / ' + r.n + '（' + pct + '%）</td><td>' + (r.known || 0) + '</td><td><div class="kchips">' +
        (r.wrong ? Array.from(r.wrong).map(function (c) { return '<button class="kc l' + lv(c) + '" data-a="edit" data-c="' + esc(c) + '">' + esc(c) + '</button>'; }).join('') : '<span class="muted">全对</span>') + '</div></td></tr>';
    }).join('') + '</tbody></table></div><p class="small muted" style="margin-top:8px">点答错的字可以看它现在的等级和下次复习时间。</p></div>'
    : '<div class="panel"><h3>测验记录</h3><p class="muted">还没有测验记录。</p></div>';
  const _lv = levelRowsHTML();
  return tiles + (_lv ? '<div style="margin-top:14px"></div>' + _lv : '') + start + '<div class="panel chart" style="margin-top:16px"><h4>各年级课本的字，点亮了多少</h4><p class="sub">包括每天学的、摸底和测验时直接点亮的</p>' + gr + '</div>' + rows;
}

/* ---------- 孩子账号 ---------- */
function kidsHTML() {
  return '<div class="panel sec"><h3>孩子账号</h3><p class="small muted">每个孩子的课本进度、星星、宝箱收藏和复习安排都是分开的。孩子在首页点自己的头像就能切换。读音、语音识别这些设置，新添加的孩子会照着现在这个孩子的来。</p>' +
    W.kids.map(function (k, i) {
      const cur = i === W.cur, known = Object.keys(k.cards || {}).filter(function (c) { return k.cards[c].l > 0; }).length;
      return '<div class="setrow kidrow">' + kidAva(k) + '<label class="kidl">' + esc(kidName(k)) + (cur ? ' <small class="muted">（正在学习）</small>' : '') + '<br><small class="muted">' + LEVELS[(function () { const sv = S; S = k; const l = level(); S = sv; return l; })()] + ' · 认识 ' + known + ' 字 · ' + (k.stars || 0) + ' 颗星星' + (k.spent ? '（可用 ' + starsLeft(k) + '）' : '') + ' · ' + esc(lessonLabel(k.progress)) + '</small></label>' +
        (cur ? '' : '<button class="btn sm" data-a="pswitch" data-i="' + i + '">切换到 TA</button>') +
        (W.kids.length > 1 ? '<button class="btn sm danger" data-a="pdel" data-i="' + i + '">删除</button>' : '') + '</div>';
    }).join('') +
    '<div class="row"><button class="btn mint" data-a="padd">＋ 添加一个孩子</button></div>' +
    '<p class="small muted">改名字：先切换到这个孩子，再到“设置”里改。</p></div>';
}

/* ---------- 设置 ---------- */
function onOff(k, label, note) { const on = S.settings[k] !== false; return '<div class="setrow tg"><label>' + label + '<small class="muted">（' + note + '）</small></label><div class="seg"><button class="' + (on ? 'on' : '') + '" data-a="onoff" data-k="' + k + '" data-v="1">开</button><button class="' + (on ? '' : 'on') + '" data-a="onoff" data-k="' + k + '" data-v="0">关</button></div></div>'; }
function segBtns(act, vals, cur, labels) { return '<div class="seg">' + vals.map(function (v, i) { return '<button class="' + (v === cur ? 'on' : '') + '" data-a="' + act + '" data-v="' + v + '">' + (labels ? labels[i] : v) + '</button>'; }).join('') + '</div>'; }
function todayPlanText() {
  const p = plan(), dn = typeof dailyDictSteps === 'function' ? dailyDictSteps(p.nw).length : 0;
  return '<br>今天' + (p.review ? '（复习日）' : '') + '：' + p.nw.length + ' 个新字、' + (p.due.length + p.slip.length + p.weak.length) + ' 个复习' + (dn ? '、' + dn + ' 个写字' : '') + '，大约 <b>' + dayMinutes(p, dn) + ' 分钟</b>' + (p.later ? '；有 ' + p.later + ' 个复习字顺延到明天' : '') + '。';
}
function settingsHTML() {
  const st = S.settings;
  let eng = ''; if (NTTS) { try { eng = NTTS.engine() || ''; } catch (e) { } }
  const voice = NTTS ? ({ ok: '使用平板自带的中文语音' + (eng ? '（' + esc(eng) + '）' : '') + '。', init: '语音正在准备，过几秒再按“试听”。', nolang: '平板的语音引擎不支持中文。请在平板“设置”里搜索“文字转语音”，选择或下载中文语音；或者关闭声音。', fail: '平板没有可用的语音引擎。请关闭声音，听音题会换成读字题。' }[nStatus()] || '')
    : !WTTS ? '这个浏览器不能朗读。请关闭声音，听音题会换成读字题。' : voicesSeen ? (zhVoice ? '找到中文语音：' + esc(zhVoice.name) : '这台设备没有中文语音，听音题会换成读字题。') : '如果按“试听”没有声音，请关闭声音。';
  return '<div class="panel sec">' +
    '<div class="setrow"><label for="s-name">孩子的名字</label><input id="s-name" maxlength="12" style="max-width:220px" value="' + esc(S.name) + '" autocomplete="off"></div>' +
    '<div class="setrow"><label>难度</label>' + segBtns('lvl', [-1, 0, 1, 2, 3, 4], levelAuto() ? -1 : S.settings.level, ['按年级', '轻松', '标准', '进阶', '挑战', '大师']) + '</div>' +
    '<p class="small muted">现在是“' + LEVELS[level()] + '”' + (levelAuto() ? '（按课本年级自动选：一二年级标准，三四年级进阶，五年级挑战）' : '') + '：' + LEVEL_TIPS[level()] + '每个孩子单独设置。</p>' +
    '<div class="setrow"><label>每天新字</label>' + segBtns('npd', [3, 5, 8, 10], st.newPerDay) + '</div>' +
    '<div class="setrow"><label>每天最多复习</label>' + segBtns('mrv', [10, 20, 30], st.maxReview) + '</div>' +
    '<div class="setrow"><label>每天最多做几题<small class="muted">（新字一个算 4 题，复习字 1 题，听写 1 题算 2 题）</small></label>' + segBtns('dcap', [0, 20, 30, 40], +st.dailyCap > 0 ? +st.dailyCap : 0, ['自动', '20', '30', '40']) + '</div>' +
    '<p class="small muted">建议选“自动”：每天至少 5 个新字（您选 3 个就是 3 个），到期的字按“每天最多复习”来，一天最多 60 题，大约 10～15 分钟。每天 5 个新字，配每天复习 30 个左右比较合适。选了 20、30、40 题时，复习的字会变少，容易越积越多。做不完的复习字顺延到明天，孩子也可以在“我的星空”里点“救星星”多复习。' + todayPlanText() + '</p>' +
    '<div class="setrow"><label>每次最多用<small class="muted">（只算孩子用的时间，家长区不算）</small></label>' + segBtns('usemax', [0, 15, 20, 30], useMax(), ['不限', '15 分钟', '20 分钟', '30 分钟']) + '</div>' +
    '<div class="setrow"><label>到点休息几分钟</label>' + segBtns('restmin', [5, 10, 15], restMin(), ['5 分钟', '10 分钟', '15 分钟']) + '</div>' +
    '<div class="setrow"><label>晚上几点以后不能用<small class="muted">（到早上 6 点）</small></label>' + segBtns('nightat', [0, 1200, 1230, 1260], nightAt(), ['不限', '20:00', '20:30', '21:00']) + '</div>' +
    '<p class="small muted">' + (useMax() > 0 ? '用满 ' + useMax() + ' 分钟，米迪会等这一题做完，请孩子休息 ' + restMin() + ' 分钟，休息完接着做。放下平板超过 ' + restMin() + ' 分钟也算休息过。大人答一道乘法题可以提前结束休息。' + (nightAt() ? '晚上 ' + Math.floor(nightAt() / 60) + ':' + pad(nightAt() % 60) + ' 以后到早上 6 点不能用，大人答对乘法题可以让孩子当晚再用。' : '') + '时长、休息和晚上的时间每个孩子分开设置。' + (S.useAcc ? '这一次已经用了 ' + Math.round(S.useAcc / 60) + ' 分钟。' : '') : '不限时间，只按上面的题量。') + '</p>' +
    '<div class="setrow"><label>复习日<small class="muted">（这一天不学新字，只复习、多写几个、把不牢的字擦亮）</small></label>' + segBtns('rday', [-1, 6, 0], st.reviewDay == null ? 0 : +st.reviewDay, ['关', '周六', '周日']) + '</div>' +
    '<div class="setrow"><label>读音</label>' + segBtns('aud', [1, 0], st.audio ? 1 : 0, ['开', '关']) + '</div>' +
    '<div class="setrow"><label>读音速度</label>' + segBtns('rate', [.65, .8, 1], st.rate < .75 ? .65 : st.rate < .9 ? .8 : 1, ['慢', '适中', '正常']) + '</div>' +
    '<div class="setrow"><label>游戏音效</label>' + segBtns('sfxo', [1, 0], st.sfx ? 1 : 0, ['开', '关']) + '</div>' +
    '<div class="setrow"><label>认完新字练一练<small class="muted">（要会写的字看笔顺描一遍，只认的字在词里找一找）</small></label><div class="seg"><button class="' + (S.settings.trace !== false ? 'on' : '') + '" data-a="trc" data-v="1">开</button><button class="' + (S.settings.trace === false ? 'on' : '') + '" data-a="trc" data-v="0">关</button></div></div>' +
    '<div class="setrow"><label>每日航线带听写<small class="muted">（读一读后顺手写几题）</small></label>' + segBtns('ddict', [0, 2, 4], st.dailyDict == null ? 2 : st.dailyDict, ['关', '2 题', '4 题']) + '</div>' +
    '<div class="setrow"><label>拼音</label>' + segBtns('pym', ['learn', 'all', 'off'], st.pinyin, ['学习时显示', '全部显示', '不显示']) + '</div>' +
    '<p class="small muted">“学习时显示”：新字、星空、星图、组词都标拼音；做题时不显示，等答完再显示，这样孩子是在认字，不是在读拼音。刚开始学、拼音还不熟时可以选“全部显示”。</p>' +
    '<div class="setrow"><label>米迪听你读（语音识别）</label>' + segBtns('asro', [1, 0], st.asr ? 1 : 0, ['开', '关']) + '</div>' +
    '<div class="setrow"><div class="micwrap"><span class="halo" aria-hidden="true"></span><button class="mic sm" id="mic" data-a="asrtest">' + micInner('试一试') + '</button></div><span class="small muted" style="flex:1 1 200px">' + (asrSupported() ? ({ offline: '使用应用自带的离线语音识别，不用联网。', system: '使用平板自带的语音识别服务。', web: '浏览器支持语音识别（需要联网）。' }[asrKind()] || '') + '读字题里孩子按麦克风读，米迪听出读对了就自动算对；没听对不算错，还可以请大人判断。' : '这台设备没有语音识别服务，读字题请大人判断。') + '</span></div>' +
    '<div class="setrow"><button class="btn sm" data-a="test">' + SPK + '试听</button><span class="small muted" style="flex:1 1 200px">' + voice + '</span></div></div>' +
    '<div class="panel sec"><h3>2.6 新玩法</h3><p class="small muted">都放在原来的航线里按天轮换，不加新的站，每天的题量和时间不变。复习日只复习，这几样都不出。不想要哪个就关掉。</p>' +
    onOff('wgame', '词语小游戏', '找朋友、连一连、排句子，和拼字隔天轮换；认识 20 个字以后才出') +
    onOff('pin', '拼字', '把 1～2 道复习题换成拼字：偏旁加声旁拼成字') +
    onOff('sent', '读一读带一句话', '用当天新字的短句，顶替 2 道复习题；现在有一年级上下册') +
    onOff('poems', '古诗和儿歌', '星空里每册的古诗、儿歌，米迪读一句孩子跟一句') +
    onOff('pos', '写字的占格提示', '听写写完后，在格子里画出该写的位置，米迪说字写大了、小了还是偏了') +
    onOff('tired', '累了就停', '连着答错、乱点时，米迪请孩子先休息，做完的都保存') + '</div>' +
    '<div class="panel sec"><h3>备份进度</h3>' +
    (NSTORE && NSTORE.hasFileBackup && NSTORE.hasFileBackup() ? '<p class="small">已开启自动本地备份：每次保存都会同步一份到平板的「文档 / 米迪认字 / midi-renzi-backup.json」，卸载应用不会删除；重装后点“从备份文件恢复”即可找回。</p>' : '') +
    '<p class="small muted">进度只存在这台设备上。卸载应用、换设备之前，也可以复制备份码，用微信发给自己保存好。' + (W.kids.length > 1 ? '“全部孩子”的备份码可以一次恢复所有孩子；“' + esc(kidName(S)) + '”的备份码只包含 TA 一个人。' : '') + '</p>' +
    '<div class="row"><button class="btn" data-a="exp">复制' + (W.kids.length > 1 ? '“' + esc(kidName(S)) + '”的' : '') + '备份码</button>' + (W.kids.length > 1 ? '<button class="btn" data-a="expall">复制全部孩子的备份码</button>' : '') + '<button class="btn" data-a="impf">从备份文件恢复</button></div><input type="file" id="bk-file" accept=".json,application/json,text/plain" class="hide"><textarea id="bk-out" readonly class="hide" aria-label="备份码"></textarea>' +
    '<label class="fld" for="bk-in"><span>恢复进度：把备份码粘贴到这里</span><textarea id="bk-in"></textarea></label>' +
    '<div class="row"><button class="btn" data-a="imp">恢复</button><button class="btn danger" data-a="wipe">清空全部数据</button></div></div>';
}
function helpHTML() {
  const tips = [
    ['每天固定时间，十分钟就停', '比如放学后或睡前。时间短、天天有，比一次练很久记得牢。'],
    ['跟着课本进度走', '每学完一课，就到“课本进度”里往后调一课。每天的新字只从学过的课里出；孩子做完当天的航线，还想学的话可以自己点“再点亮几颗”，这一课学完了就提前学下一课（可以在“课本进度”里关掉）。'],
    ['第一次用先做快速摸底', '学校已经教过的字，认识的直接点亮，不用从头学，省下的时间留给真正不会的字。'],
    ['读字题要大人陪着', '“读给爸爸妈妈听”和“快速摸底”需要大人听孩子读再按按钮。拿不准就按“还不会”，这个字会更早再出现。'],
    ['不用担心忘记', '学过的字会在 1、2、4、7、15、30 天后再出现；答错就缩短间隔，第二天再见。'],
    ['多表扬，别批评', '答错时孩子要点一下正确的字才能继续，这本身就是一次记忆。大人别说“怎么又忘了”，说“这颗星星还不够亮，明天再点亮它”。'],
    ['看“最难记的字”', '统计里列出了错得最多的字，可以写成卡片贴在家里，或者在路牌、包装盒上找一找。'],
    ['读音不对就换语音或关掉', '读音来自平板自带的“文字转语音”。读得不准可以在平板设置里换一个中文语音，或者在这里关掉读音，听音题会换成读字题。']
  ];
  return '<div class="sec">' + tips.map(function (t) { return '<div class="tip"><b>' + t[0] + '</b>' + t[1] + '</div>'; }).join('') +
    '<p class="small muted">字表来源：统编版小学语文（人教社）一至五年级共十册书后识字表，共 ' + TEXT_CHARS + ' 字（一上 280、一下 410、二上 460、二下 450、三上 250、三下 250、四上 250、四下 250、五上 200、五下 200，不含各册重复出现的多音字）。拼音和组词按课本及常用读音整理，可在“字表”里修改。</p></div>';
}
function setProgress(newIdx) {
  const prev = S.progress;
  S.syncAt = today();
  S.progress = clamp(+newIdx || 0, 0, BASE_LESSONS - 1);
  const L = LESSONS[S.progress];
  // 往回调到已经全部点亮的课：自动暂停“自动进入下一课”，防止一回到首页又被推回后面
  if (S.progress < prev && !L.chars.some(function (c) { return lv(c) === 0; })) {
    let tip = '已调回 ' + L.bookName + ' · ' + L.name;
    if (S.settings.auto !== false) {
      S.settings.auto = false;
      tip = '这一课已全部点亮，已暂停“自动进入下一课”，保持与学校同步';
    }
    save(); showParent('progress'); toast(tip); return;
  }
  save(); showParent('progress');
  // 往后跳课且前面还有未点亮的字：弹窗让家长明确选择怎么处理
  if (S.progress > prev) {
    const pu = priorLessonsUnlit(S.progress);
    if (pu.chars.length) {
      const pq = placeQueue().length;
      modal('<h3>前面的字怎么处理？</h3>' +
        '<p><b>' + esc(L.bookName + ' · ' + L.name) + '</b> 之前还有 <b>' + pu.lessons.length + ' 课（' + pu.chars.length + ' 字）</b>没点亮。</p>' +
        '<div class="tkinds">' +
        '<button class="tkind wide" data-a="jmaster"><b>都会了，设为满级星球</b><small>直接标为已掌握，不安排每天复习；以后想抽查用“小测验”</small></button>' +
        '<button class="tkind wide" data-a="jskip"><b>先跳过，直接学这一课</b><small>今天直接从 ' + esc(L.name) + ' 开始，前面的课留着以后补</small></button>' +
        (pq ? '<button class="tkind wide" data-a="jplace"><b>先做快速摸底（' + pq + ' 字）</b><small>孩子读，大人按认识/不认识；不认识的自动排进学习队列</small></button>' : '') +
        '</div>', true);
      return;
    }
  }
  toast('已更新课本进度');
}
function copyText(text, ta) {
  function fallback() { try { ta.classList.remove('hide'); ta.value = text; ta.select(); document.execCommand('copy'); toast('已复制，也可以手动全选复制'); } catch (e) { toast('请手动全选复制下面的文字'); } }
  ta.value = text; ta.classList.remove('hide');
  if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(text).then(function () { toast('已复制备份码'); }, fallback); else fallback();
}

/* ========== 按钮动作 ========== */
const ACT = {
  dictpick: showDictPick, dstart: function (el) { closeModal(); startDict(el.getAttribute('data-k')); },
  dsay: function () { const st = cur(); if (st) speak(dictSay(st)); }, dpeek: dictPeek, tdemo: function () { if (TR.replay) TR.replay(); }, dclear: dictClear, dredo: dictRedo, dgiveup: dictGiveUp, ddone: dictDone, dok: dictOK, dno: dictNo, dmark: dictMarkDone,
  dpi: function (el) { pinSet(el, 'pi'); }, dpf: function (el) { pinSet(el, 'pf'); }, dpt: function (el) { pinSet(el, 'pt'); }, dpok: pinOK,
  testpick: showTestPick, tstart: function (el) { closeModal(); const k = el.getAttribute('data-k'); if (k === 'level') startLevelTest(); else startTest(k); }, lvgo: function () { startLevelTest(); },
  start: startDaily, free: startFree, rescue: startRescue, extra: function () { closeModal(); startExtra(); }, place: function () { closeModal(); startPlace(); }, home: showHome, next: next,
  map: function () { showMap(); },
  who: showWho, pickkid: pickKid,
  addkid: function () { closeModal(); askGate(newKidFlow); },
  wcancel: function () { const i = W.cur; const prev = W.prevCur || 0; removeKid(i); if (W.kids[prev]) switchKid(Math.min(prev, W.kids.length - 1)); showHome(); },
  padd: function () { newKidFlow(); },
  pswitch: function (el) { switchKid(+el.getAttribute('data-i')); showParent('kids'); toast('已切换到 ' + kidName(S)); },
  pdel: function (el) {
    const i = +el.getAttribute('data-i'), k = W.kids[i];
    confirmBox('删除“' + kidName(k) + '”的账号？TA 的星星、进度和收藏都会删掉，不能撤回。删除前可以先复制 TA 的备份码。', '删除', function () { removeKid(i); showParent('kids'); toast('已删除'); });
  }, badges: function () { showBadges('medals'); }, btab: function (el) { showBadges(el.getAttribute('data-t')); }, hsay: homeSay, friends: showFriends, bsay: buddySay, chest: openChest, tyes: teachYes, qreveal: qReveal, remorph: remorph, wear: wearIt, paint: paintIt, lnext: learnNext, tclear: traceClear, tno: teachNo, tpick: teachPick, story: function (el) { speak(el.getAttribute('data-t')); }, help: function () { const j = $('#judge2'); if (j) j.hidden = !j.hidden; }, parent: askGate, wgo: welcomeDone,
  mapbook: function (el) { showMap(el.getAttribute('data-b')); },
  look: function (el) { lookModal(el.getAttribute('data-c')); },
  say: function (el) { primeSpeech(); sayChar(el.getAttribute('data-c')); },
  word: function (el) { primeSpeech(); speak(el.getAttribute('data-w')); },
  mic: micTap,
  asrtest: function () {
    if (!asrSupported()) { toast('这台设备没有语音识别服务'); return; }
    const m = $('#mic');
    if (m && m.classList.contains('on')) { asrStop(); setMic('idle'); $('#micl').textContent = '试一试'; return; }
    setMic('listening');
    asrStart(function (ev) {
      if (ev.state === 'listening' || ev.state === 'processing' || ev.state === 'loading') { setMic(ev.state); if (ev.state === 'listening') toast('请说一个词，比如“天空”'); return; }
      setMic('idle'); const l = $('#micl'); if (l) l.textContent = '试一试';
      if (ev.state === 'result') toast('听到了：' + (ev.texts[0] || '（没听清）')); else if (ev.state === 'error') toast(asrErrText(ev.err));
    });
  },
  pym: function (el) { S.settings.pinyin = el.getAttribute('data-v'); save(); showParent('set'); },
  asro: function (el) { S.settings.asr = el.getAttribute('data-v') === '1'; save(); showParent('set'); },
  opt: chooseOpt, rok: function () { readAnswer(true); }, rno: function () { readAnswer(false); },
  jok: function () { judgeAnswer(true); }, jno: function () { judgeAnswer(false); },
  quit: function () { confirmBox('现在返回基地吗？做完的部分已经保存了。', '返回基地', quitSession); },
  nosound: function () { modal('<h3>听不到声音？</h3><p>先看看平板是不是静音了、音量有没有开。还是没有声音，可能是平板读不了中文。</p><p>请家长在“家长 → 设置”里按“试听”检查，或者关掉读音，听音题会换成“读给爸爸妈妈听”。</p><div class="row"><button class="btn go" data-a="mclose">知道了</button></div>', true); },
  mok: function () { const f = pendingOk; pendingOk = null; closeModal(); if (f) f(); },
  mclose: function () { pendingOk = null; closeModal(); },
  wish: showWishes, wpick: wishPick, wsay: function () { speak(wishSay()); }, wredeem: wishRedeem,
  wedit: function (el) { wishEdit(el.getAttribute('data-id')); }, wicpick: wishIcPick, wsave: wishSave, wpre: wishPreset, wdel: wishDel, wdone: wishDone,
  weekimg: showWeekImg, weeksave: weekSave, sheetgo: sheetGo, sheetsave: sheetSave,
  cert: function (el) { showCert(el.getAttribute('data-k'), el.getAttribute('data-b')); }, certsave: certSave,
  gateok: function () { const i = $('#gate'); if (i && parseInt(i.value, 10) === gateAns) { closeModal(); const n = gateNext; gateNext = null; if (n) n(); else showParent(); } else toast('答案不对哦'); },
  ptab: function (el) { showParent(el.getAttribute('data-t')); },
  ctip: showTip, htip: showTip,
  trc: function (el) { S.settings.trace = el.getAttribute('data-v') === '1'; save(); showParent('set'); },
  autoadv: function (el) { S.settings.auto = el.getAttribute('data-v') === '1'; save(); showParent('progress'); },
  morex: function (el) { S.settings.more = el.getAttribute('data-v') === '1'; save(); showParent('progress'); },
  prev: function (el) { S.settings.preview = el.getAttribute('data-v') === '1'; save(); showParent('progress'); },
  mprior: function () {
    const L = LESSONS[S.progress], pu = priorLessonsUnlit(S.progress);
    if (!pu.chars.length) { toast('前面的字已经都点亮了'); return; }
    confirmBox('把 ' + L.bookName + ' · ' + L.name + ' 之前还没点亮的 ' + pu.chars.length + ' 个字（共 ' + pu.lessons.length + ' 课）直接设为满级星球（已掌握，不安排每天复习）？以后想抽查可以用“小测验”。', '设为满级星球', function () {
      const k = masterBefore(S.progress); showParent('progress'); toast('已将 ' + k + ' 个字设为满级星球');
    });
  },
  catchup: function () {
    const pu = priorLessonsUnlit(S.progress);
    if (!pu.lessons.length) { toast('前面没有未学完的课'); return; }
    const first = pu.lessons[0];
    S.progress = first.idx; save(); showParent('progress');
    toast('已切到 ' + first.bookName + ' · ' + first.name);
  },
  jmaster: function () {
    const k = masterBefore(S.progress); closeModal(); showParent('progress');
    toast('已将 ' + k + ' 个字设为满级星球');
  },
  jskip: function () {
    const L = LESSONS[S.progress]; closeModal();
    toast('已切到 ' + L.name + '，前面未学的课可随时回来补');
  },
  jplace: function () { closeModal(); startPlace(); },
  cadd: function () {
    const chars = hanOnly($('#c-chars').value), name = $('#c-name').value.trim() || ('字组' + (S.custom.length + 1));
    if (!chars.length) { toast('请先输入字'); return; }
    S.custom.push({ name: name.slice(0, 20), chars: chars.join('') }); rebuildCustom(); save(); toast('已添加 ' + chars.length + ' 个字'); showParent('progress');
  },
  cdel: function (el) { const i = +el.getAttribute('data-i'); confirmBox('删除字组“' + S.custom[i].name + '”？已经学过的进度会保留。', '删除', function () { S.custom.splice(i, 1); rebuildCustom(); save(); showParent('progress'); }); },
  cbook: function (el) { charBook = el.getAttribute('data-b'); charQ = ''; showParent('chars'); },
  edit: function (el) { editModal(el.getAttribute('data-c')); },
  edsave: function (el) {
    const c = el.getAttribute('data-c'), b = CH[c] || {}, e = {};
    const py = $('#ed-py').value.trim().slice(0, 20), w = $('#ed-w').value.split(/[,，、;；\s]+/).map(function (x) { return x.trim(); }).filter(Boolean).slice(0, 4);
    const s = $('#ed-s').value.trim().slice(0, 140), em = Array.from($('#ed-e').value.trim()).slice(0, 4).join('');
    if (py !== b.py) e.py = py; if (w.join(',') !== (b.words || []).join(',')) e.words = w; if (s !== b.story) e.story = s; if (em !== b.emoji) e.emoji = em;
    if (Object.keys(e).length) S.edits[c] = e; else delete S.edits[c];
    save(); closeModal(); toast('已保存'); if (screen === 'parent') showParent();
  },
  edknow: function (el) { const c = el.getAttribute('data-c'), k = cardOf(c); if (k.l < 3) { k.l = 3; k.d = addDays(today(), 4); k.s = k.s || today(); } save(); closeModal(); toast('已标记为认识'); showParent(); },
  edreset: function (el) { const c = el.getAttribute('data-c'); confirmBox('把“' + c + '”变回星尘，重新学？', '重新学', function () { delete S.cards[c]; save(); showParent(); }); },
  lvl: function (el) { const v = +el.getAttribute('data-v'); if (v < 0) delete S.settings.level; else S.settings.level = v; save(); showParent('set'); toast('难度：' + LEVELS[level()]); },
  dcap: function (el) { const v = +el.getAttribute('data-v'); if (v > 0) S.settings.dailyCap = v; else delete S.settings.dailyCap; save(); showParent('set'); },
  onoff: function (el) { S.settings[el.getAttribute('data-k')] = el.getAttribute('data-v') === '1'; save(); showParent('set'); },
  usemax: function (el) { S.settings.useMax = +el.getAttribute('data-v'); save(); showParent('set'); },
  restmin: function (el) { S.settings.restMin = +el.getAttribute('data-v'); save(); showParent('set'); },
  restgo: function () { endRest(); },
  nightat: function (el) { S.settings.nightAt = +el.getAttribute('data-v'); save(); showParent('set'); },
  restkey: function () { askGate(function () { endRest(); }, REST.mode === 'night' ? '已经过了睡觉时间，让孩子今晚再用一会儿' : '提前结束休息，让孩子接着用'); },
  rday: function (el) { S.settings.reviewDay = +el.getAttribute('data-v'); save(); showParent('set'); },
  syncok: function () { S.syncAt = today(); save(); showParent(); toast('好的，两周后再问'); },
  syncgo: function () { S.syncAt = today(); save(); showParent('progress'); },
  storyopen: function (el) { if (!maskEl.hidden) closeModal(); openStory(el.getAttribute('data-id'), screen === 'done' ? 'home' : 'map'); },
  stline: function (el) { if (!STY) return; const k = +el.getAttribute('data-k'); if (!STY.done[k]) { STY.i = k; STY.tries = 0; renderStory(); } speak(STY.s.lines[k]); },
  stsay: function () { if (STY && !STY.listening) speak(STY.s.lines[STY.i] || STY.s.title); },
  stmic: function () { storyMic(); },
  stok: function () { if (!STY || STY.listening || STY.done[STY.i]) return; const k = STY.i; sfx('ok'); speak(pick(VOICE_PRAISE)); const g = {}; Array.from(STY.s.lines[k]).filter(isHan).forEach(function (c, i) { g[i] = true; }); storyLineDone(k, asrOn() ? STY.gold[k] : g); },
  sthome: function () { storyHome(); },
  wgtap: wgTap, wgl: wgLeft, wgr: wgRight, wgc: wgCard, pza: function (el) { pzSet(el, 'a'); }, pzb: function (el) { pzSet(el, 'b'); },
  sntsay: function () { const st = cur(); if (st && st.k === 'sent' && !st.listening) speak(st.line); }, sntmic: function () { sentMic(); },
  sntok: function () { const st = cur(); if (st && st.k === 'sent' && !st.listening) { const g = {}; Array.from(st.line).filter(isHan).forEach(function (c, i) { g[i] = true; }); if (!asrOn()) st.gold = g; showSentStep(st, '读得真好！'); sentDone(st); } },
  poemopen: function (el) { if (!maskEl.hidden) closeModal(); openPoem(el.getAttribute('data-id'), 'map'); },
  poemall: function () { if (STY && STY.poem) speak(STY.s.title + '。' + STY.s.lines.join('')); },
  fch: function (el) { findTap(el); }, cpredo: function () { const st = cur(); if (st && st.t === 'copy') { st.done = false; showCopyStep(st); } },
  npd: function (el) { S.settings.newPerDay = +el.getAttribute('data-v'); save(); showParent('set'); },
  mrv: function (el) { S.settings.maxReview = +el.getAttribute('data-v'); save(); showParent('set'); },
  aud: function (el) { S.settings.audio = el.getAttribute('data-v') === '1'; save(); showParent('set'); },
  sfxo: function (el) { S.settings.sfx = el.getAttribute('data-v') === '1'; save(); showParent('set'); sfx('ok'); },
  ddict: function (el) { S.settings.dailyDict = +el.getAttribute('data-v'); save(); showParent('set'); },
  rate: function (el) { S.settings.rate = +el.getAttribute('data-v'); save(); showParent('set'); speak('天，天空的天'); },
  test: function () { if (!audioOn()) { toast(S.settings.audio ? '这台设备读不了中文' : '读音已关闭'); return; } primeSpeech(); speak('天，天空的天'); },
  exp: function () { save(); copyText(JSON.stringify(S), $('#bk-out')); },
  expall: function () { save(); copyText(JSON.stringify(W), $('#bk-out')); },
  impf: function () {
    if (NSTORE && NSTORE.pickBackup) { NSTORE.pickBackup(); return; }
    const f = $('#bk-file'); if (f) { f.value = ''; f.click(); }
  },
  imp: function () {
    const raw = $('#bk-in').value.trim(); if (!raw) { toast('请先粘贴备份码'); return; }
    importBackup(raw);
  },
  wipe: function () { confirmBox(W.kids.length > 1 ? '清空这台设备上所有孩子（' + W.kids.length + ' 个）的进度、星星和勋章？这一步不能撤回。' : '清空所有进度、星星和勋章？这一步不能撤回。', '清空', function () { S = fresh(); W = { v: 2, cur: 0, kids: [S] }; rebuildCustom(); save(); showWelcome(); }); }
};
const NAV1 = ['next', 'lnext', 'stok', 'sntok', 'rok', 'rno', 'jok', 'jno'];
let navT = 0;
document.addEventListener('click', function (e) {
  const el = e.target.closest ? e.target.closest('[data-a]') : null;
  if (!el) { if (e.target === maskEl) { pendingOk = null; closeModal(); } if (!e.target.closest || !e.target.closest('.cl')) $$('.tipbox').forEach(function (n) { n.parentNode.removeChild(n); }); return; }
  if (el.disabled) return;
  const a = el.getAttribute('data-a');
  // 孩子常常连点两下：换了画面以后，第二下会落在新画面同一个位置的按钮上（跳过描红、多跳一句诗），这一下不算
  if (NAV1.indexOf(a) >= 0) { const t = Date.now(); if (t - navT < 300) return; navT = t; }
  const f = ACT[a]; if (f) f(el, e);
});
document.addEventListener('mouseover', function (e) { const el = e.target.closest ? e.target.closest('[data-a=ctip],[data-a=htip]') : null; if (el) showTip(el); });
document.addEventListener('change', function (e) {
  const id = e.target.id;
  if (id === 'w-book') { $('#w-lw').innerHTML = lessonSelect('w-lesson', e.target.value, -1); const mw = $('#w-mw'); if (mw) mw.innerHTML = priorMasterHTML(e.target.value, +$('#w-lesson').value); }
  if (id === 'w-lesson') { const mw = $('#w-mw'); if (mw) mw.innerHTML = priorMasterHTML($('#w-book').value, +e.target.value); }
  if (id === 'p-book') { $('#p-lw').innerHTML = lessonSelect('p-lesson', e.target.value, -1); setProgress(+$('#p-lesson').value); }
  if (id === 'p-lesson') setProgress(+e.target.value);
  if (id === 'bk-file' && e.target.files && e.target.files[0]) {
    const rd = new FileReader();
    rd.onload = function () { importBackup(String(rd.result || '')); };
    rd.onerror = function () { toast('读取备份文件失败'); };
    rd.readAsText(e.target.files[0]);
  }
});
function importBackup(raw) {
  let o; try { o = JSON.parse(String(raw || '').trim()); } catch (e) { toast('备份码不对，请完整复制'); return; }
  const fromWel = screen === 'welcome';
  if (o && Array.isArray(o.kids) && o.kids.length) {
    confirmBox('这是 ' + o.kids.length + ' 个孩子的备份码。用它替换这台设备上所有孩子的进度？', '恢复', function () {
      W = { v: 2, cur: 0, kids: o.kids.map(merge) }; W.cur = clamp(+o.cur || 0, 0, W.kids.length - 1);
      S = W.kids[W.cur]; rebuildCustom(); save(); toast('已恢复');
      if (fromWel) showHome(); else showParent('kids');
    });
    return;
  }
  if (!o || typeof o.cards !== 'object') { toast('备份码不对，请完整复制'); return; }
  const same = W.kids.findIndex(function (k) { return o.id && k.id === o.id; });
  confirmBox(W.kids.length > 1 ? '用备份码替换“' + kidName(S) + '”现在的进度？' : '用备份码替换现在的进度？', '恢复', function () {
    const id = S.id, col = S.color; S = merge(o);
    if (same < 0 || same !== W.cur) { S.id = id; S.color = col; }
    W.kids[W.cur] = S; rebuildCustom(); save(); toast('已恢复');
    if (fromWel) showHome(); else showParent('stats');
  });
}
window.onBackupFile = function (raw) {
  if (!raw) { toast('读取备份文件失败'); return; }
  importBackup(raw);
};
document.addEventListener('input', function (e) {
  if (e.target.id === 's-name') { S.name = e.target.value.trim().slice(0, 12); save(); }
  if (e.target.id === 'q-search') { charQ = e.target.value; $('#clist').innerHTML = charList(); }
});
document.addEventListener('keydown', function (e) {
  if (e.key === 'Enter' && e.target.id === 'gate') ACT.gateok();
  if (e.key === 'Escape' && !maskEl.hidden) ACT.mclose();
});
document.addEventListener('pointerdown', function () { ac(); }, { once: true });
/* 安卓返回键：先关弹窗，再退出任务，再回基地，最后才退出应用 */
window.appBack = function () {
  if (!maskEl.hidden) { ACT.mclose(); return 'handled'; }
  if (session && screen === 'session') { ACT.quit(); return 'handled'; }
  if (screen === 'story') { storyHome(); return 'handled'; }
  if (screen !== 'home' && screen !== 'welcome') { showHome(); return 'handled'; }
  return 'exit';
};

/* ========== 启动 ========== */
load();
engineInit();
showHome();
