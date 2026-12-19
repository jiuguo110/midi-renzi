/* ========== 词语小游戏、拼字游戏 ==========
   从“小测验”里进。都不算对错、不扣星，点错的晃一晃；每做对一个给 1 颗练习星星（每天练习星星有上限）。
   词语小游戏一局 4 关：反义词找朋友 → 叠词连一连 → 排句子 ×2（一年级下册“字词句运用”里常见的三种题）。
   拼字游戏一局 6 个字：听米迪读字，把“管意思”的偏旁和“管读音”的声旁拼起来（日 + 青 = 晴），数据用字族的 family.js。 */
const ANTONYM = ['大小', '多少', '上下', '左右', '前后', '来去', '出入', '开关', '黑白', '长短', '高矮', '快慢', '冷热', '远近', '早晚', '哭笑', '买卖', '正反', '东西', '南北', '古今', '老少', '真假', '对错', '新旧', '里外', '轻重', '粗细', '深浅', '方圆', '甜苦', '胖瘦', '有无', '天地', '日月', '先后', '内外', '男女', '是非', '进出', '问答', '远近', '升降', '冬夏', '干湿', '坐站'];
// 叠词（ABB）：[前一个字, 后两个字]，同一关里后两个字不重复
const ABB = [['绿', '油油'], ['白', '花花'], ['红', '通通'], ['亮', '晶晶'], ['金', '灿灿'], ['黑', '乎乎'], ['胖', '乎乎'], ['毛', '茸茸'], ['笑', '眯眯'], ['静', '悄悄'], ['香', '喷喷'], ['暖', '洋洋'], ['慢', '吞吞'], ['气', '呼呼'], ['甜', '丝丝'], ['圆', '溜溜'], ['热', '乎乎'], ['蓝', '盈盈'], ['水', '汪汪'], ['光', '闪闪']];
// 排句子：用“/”分开的词卡，本项目原创；顺序只有一种说法的句子
const SENT_CARDS = ['小鸟/在/树上/唱歌', '我/爱/我的/家', '小鱼/在/水里/游', '妈妈/给我/买了/一本书', '我们/一起/去/上学', '天上/有/一个/大月亮', '小狗/跑到/门口/等我', '秋天/的/树叶/黄了', '弟弟/在/画/一朵花', '我/会/写/自己的名字', '雪花/从/天上/飘下来', '小猫/在/草地上/睡觉', '爷爷/在/公园里/下棋', '太阳/从/东方/升起来', '青蛙/在/河边/唱歌', '我/每天/早上/读书'];
let WG = null;
function wgKnownRatio(s) { const cs = Array.from(s).filter(isHan); return cs.length ? cs.filter(function (c) { return lv(c) > 0; }).length / cs.length : 0; }
/* 挑认识得多的题，不够就用别的补 */
function wgPick(list, n, textOf) {
  const sc = shuffle(list).map(function (x) { return { x: x, r: wgKnownRatio(textOf(x)) }; });
  sc.sort(function (a, b) { return b.r - a.r; });
  return sc.slice(0, n).map(function (o) { return o.x; });
}
function startWordGame() {
  closeModal();
  if (restGate(startWordGame)) return;
  const uniq = ANTONYM.filter(function (p, i) { return ANTONYM.indexOf(p) === i; });
  const pairs = wgPick(uniq, 4, function (p) { return p; });
  const abb = [], tails = {};
  wgPick(ABB, ABB.length, function (x) { return x[0] + x[1]; }).forEach(function (x) { if (abb.length < 4 && !tails[x[1]]) { tails[x[1]] = 1; abb.push(x); } });
  const sents = wgPick(SENT_CARDS, 2, function (s) { return s.replace(/\//g, ''); });
  WG = { kind: 'word', lv: 0, stars: 0, levels: [{ t: 'anti', pairs: pairs }, { t: 'abb', items: abb }, { t: 'sent', cards: sents[0].split('/') }, { t: 'sent', cards: sents[1].split('/') }] };
  clearTimers(); screen = 'wgame'; engineScene('session'); rocketMode('hide'); primeSpeech(); ac();
  wgLevel();
}
function wgLevel() {
  const L = WG.levels[WG.lv]; if (!L) return wgFinish();
  L.got = []; L.sel = null; L.built = [];
  if (L.t === 'anti') L.tiles = shuffle(L.pairs.join('').split(''));
  if (L.t === 'abb') { L.left = L.items.map(function (x) { return x[0]; }); L.right = shuffle(L.items.map(function (x) { return x[1]; })); }
  if (L.t === 'sent') L.pool = shuffle(L.cards.map(function (c, i) { return i; }));
  wgRender();
  later(function () { speak(wgSay(L)); }, 400);
}
function wgSay(L) {
  return L.t === 'anti' ? '找朋友！意思相反的两个字是好朋友，比如大和小。点一个字，再点它的好朋友。'
    : L.t === 'abb' ? '连一连！绿油油，白花花。先点左边的字，再点右边和它连在一起的。'
      : '排句子！把词卡按顺序点一遍，排成一句通顺的话。';
}
function wgTop(title) {
  const n = WG.levels ? WG.levels.length : WG.items.length, i = WG.levels ? WG.lv : WG.i;
  return '<header class="s2top"><button class="homeb" data-a="wghome" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button>' +
    '<div class="stt"><b>' + title + '</b><small>第 ' + (i + 1) + ' / ' + n + ' 关</small></div><span class="spill">' + ICO.star + '<b>+' + WG.stars + '</b></span></header>';
}
function wgBud(text) { return '<div class="buddy"><button class="bmidi" data-a="wgsay" aria-label="听米迪说">' + wearHat(mascotSVG('happy')) + '</button><p class="bbub" id="bbub">' + text + '</p></div>'; }
function wgRender() {
  const L = WG.levels[WG.lv];
  let body = '', tip = '';
  if (L.t === 'anti') {
    tip = '意思相反的<br>两个字是好朋友';
    body = '<div class="wg-tiles">' + L.tiles.map(function (c, i) { const g = L.got.indexOf(i) >= 0; return '<button class="wg-t' + (g ? ' got' : '') + (L.sel === i ? ' sel' : '') + '" data-a="wgtap" data-i="' + i + '"' + (g ? ' disabled' : '') + '>' + (pyShow('learn') && !(lv(c) > 0) ? '<small>' + esc(info(c).py) + '</small>' : '') + '<b>' + esc(c) + '</b></button>'; }).join('') + '</div>';
  } else if (L.t === 'abb') {
    tip = '先点左边，<br>再点右边';
    body = '<div class="wg-abb"><div class="wg-col">' + L.left.map(function (c, i) { const g = L.got.indexOf(c) >= 0; return '<button class="wg-t' + (g ? ' got' : '') + (L.sel === i ? ' sel' : '') + '" data-a="wgl" data-i="' + i + '"' + (g ? ' disabled' : '') + '><b>' + esc(c) + '</b>' + (g ? '<em>' + esc(L.items[i][1]) + '</em>' : '') + '</button>'; }).join('') + '</div>' +
      '<div class="wg-col">' + L.right.map(function (t, i) { const g = L.got.some(function (c) { return L.items.filter(function (x) { return x[0] === c; })[0][1] === t; }); return '<button class="wg-t wide' + (g ? ' got' : '') + '" data-a="wgr" data-i="' + i + '"' + (g ? ' disabled' : '') + '><b>' + esc(t) + '</b></button>'; }).join('') + '</div></div>';
  } else {
    tip = '按顺序点词卡，<br>排成一句话';
    body = '<div class="wg-line">' + L.cards.map(function (c, i) { return '<span class="wg-slot' + (L.built[i] != null ? ' on' : '') + '">' + (L.built[i] != null ? esc(L.cards[L.built[i]]) : '') + '</span>'; }).join('') + '<span class="wg-dot">。</span></div>' +
      '<div class="wg-tiles cards">' + L.pool.map(function (k) { const used = L.built.indexOf(k) >= 0; return '<button class="wg-t card' + (used ? ' got' : '') + '" data-a="wgc" data-k="' + k + '"' + (used ? ' disabled' : '') + '><b>' + esc(L.cards[k]) + '</b></button>'; }).join('') + '</div>';
  }
  const title = { anti: '找朋友（反义词）', abb: '连一连（叠词）', sent: '排句子' }[L.t];
  app.innerHTML = '<div class="s2 wgame">' + wgTop(title) + '<main class="s2main">' + body + '</main><footer class="s2foot">' + wgBud(tip) + '</footer></div>';
}
function wgWob(el) { el.classList.remove('wob'); void el.offsetWidth; el.classList.add('wob'); sfx('no'); }
function wgStar(n) { const g = giveStars(n || 1, true); WG.stars += g; }
function wgTap(el) {
  const L = WG.levels[WG.lv], i = +el.getAttribute('data-i'), c = L.tiles[i];
  speak(c);
  if (L.sel == null || L.sel === i) { L.sel = L.sel === i ? null : i; wgRender(); return; }
  const a = L.tiles[L.sel], pair = L.pairs.filter(function (p) { return (p[0] === a && p[1] === c) || (p[1] === a && p[0] === c); })[0];
  if (pair) {
    L.got.push(L.sel, i); L.sel = null; sfx('ok'); wgStar(); wgRender();
    later(function () { speak(pair[0] + '和' + pair[1] + '，是好朋友！'); }, 300);
    if (L.got.length >= L.tiles.length) later(wgNext, 1600);
  } else { L.sel = null; wgRender(); const b = $('[data-a=wgtap][data-i="' + i + '"]'); if (b) wgWob(b); later(function () { speak(a + '和' + c + '，不是一对哦。'); }, 300); }
}
function wgLeft(el) { const L = WG.levels[WG.lv], i = +el.getAttribute('data-i'); L.sel = i; speak(L.left[i]); wgRender(); }
function wgRight(el) {
  const L = WG.levels[WG.lv], t = L.right[+el.getAttribute('data-i')];
  if (L.sel == null) { speak('先点左边的字。'); return; }
  const x = L.items[L.sel];
  if (x[1] === t) { L.got.push(x[0]); L.sel = null; sfx('ok'); wgStar(); wgRender(); speak(x[0] + x[1]); if (L.got.length >= L.items.length) later(wgNext, 1600); }
  else { wgWob(el); speak(x[0] + t + '？不对哦，再找找。'); }
}
function wgCard(el) {
  const L = WG.levels[WG.lv], k = +el.getAttribute('data-k'), pos = L.built.length;
  if (L.cards[k] === L.cards[pos]) {   // 同样的词卡（如两个“在”）放哪个都行
    L.built.push(k); sfx('click'); speak(L.cards[k]); wgRender();
    if (L.built.length === L.cards.length) { sfx('ok'); wgStar(2); wgRender(); later(function () { speak(L.cards.join('') + '。排对啦！'); }, 400); later(wgNext, 2600); }
  } else { wgWob(el); speak('想一想，下一个是哪个词？'); }
}
function wgNext() { if (!WG) return; WG.lv++; if (restGate(wgLevel)) return; wgLevel(); }
function wgFinish() {
  S.stat.wgames = (S.stat.wgames || 0) + 1; save();
  engineScene('done'); fxConfetti(); sfx('win');
  const kind = WG.kind;
  app.innerHTML = '<div class="s2 fin wgame"><main class="s2main"><h2 class="fint">' + (kind === 'pin' ? '拼字完成！' : '词语游戏完成！') + '</h2><p class="got">' + ICO.star + (WG.stars ? '+' + WG.stars : '<small>今天练习的星星拿满啦</small>') + '</p>' +
    (kind === 'pin' ? '<div class="litrow">' + WG.items.map(function (x) { return '<span class="litc">' + esc(x.c) + '</span>'; }).join('') + '</div>' : '') +
    '<div class="row center"><button class="btn mint" data-a="' + (kind === 'pin' ? 'pzgame' : 'wgame') + '">再玩一局</button></div></main>' +
    '<footer class="s2foot">' + wgBud('玩得真好！') + '<button class="nextb homego" data-a="wghome" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="#fff"/></svg></button></footer></div>';
  later(function () { speak(kind === 'pin' ? '拼字完成！你拼出了好多字！' : '词语游戏完成！玩得真好！'); }, 400);
}

/* ---------- 拼字游戏 ---------- */
// 形旁要有名字（family.js 的 m 表），声旁要是字表里的字，拼出来的字要学过
function pzPool() {
  const F = famData(); if (!F) return [];
  return Object.keys(F.p).filter(function (c) { const p = F.p[c]; return CH[c] && lv(c) > 0 && F.m && F.m[p[0]] && CH[p[1]] && p[1] !== c && !/[\u3400-\u4dbf]/.test(p[0] + p[1]); });
}
function pzReady() { return pzPool().length >= 4; }
function startPinGame() {
  closeModal();
  if (!famData()) { toast('拼字的数据还没准备好'); return; }
  const pool = pzPool(); if (pool.length < 4) { toast('再多认识几个字，就能玩拼字啦'); return; }
  if (restGate(startPinGame)) return;
  const F = famData(), sems = [], phs = [];
  pool.forEach(function (c) { const p = F.p[c]; if (sems.indexOf(p[0]) < 0) sems.push(p[0]); if (phs.indexOf(p[1]) < 0) phs.push(p[1]); });
  // 先挑错过的、刚学的
  const pick6 = shuffle(pool).sort(function (a, b) { const x = S.cards[a], y = S.cards[b]; return (y.w || 0) - (x.w || 0) || (x.l || 0) - (y.l || 0); }).slice(0, 6);
  const items = shuffle(pick6).map(function (c) {
    const p = F.p[c];
    const so = shuffle(sems.filter(function (s) { return s !== p[0]; })).slice(0, 2).concat([p[0]]);
    // 声旁干扰：优先用同一个形旁的别的字的声旁（晴→清、请的声旁都是青，就用其他字的）
    const po = shuffle(phs.filter(function (s) { return s !== p[1]; })).slice(0, 2).concat([p[1]]);
    return { c: c, sem: p[0], ph: p[1], so: shuffle(so), po: shuffle(po), a: null, b: null };
  });
  WG = { kind: 'pin', i: 0, stars: 0, items: items };
  clearTimers(); screen = 'wgame'; engineScene('session'); rocketMode('hide'); primeSpeech(); ac();
  pzShow();
}
function pzShow() {
  const x = WG.items[WG.i]; if (!x) return wgFinish();
  const F = famData(), ok = x.a === x.sem && x.b === x.ph;
  const slot = function (v, cls) { return '<span class="pz-slot ' + cls + (v ? ' on' : '') + '">' + (v ? esc(v) : '') + '</span>'; };
  const btn = function (v, act, used) { return '<button class="wg-t pz' + (used ? ' got' : '') + '" data-a="' + act + '" data-v="' + esc(v) + '"' + (used ? ' disabled' : '') + '><b>' + esc(v) + '</b>' + (act === 'pza' && F.m[v] ? '<small>' + esc(F.m[v]) + '</small>' : '') + '</button>'; };
  const body = '<div class="pz-eq">' + slot(x.a, 'sem') + '<i>+</i>' + slot(x.b, 'ph') + '<i>=</i><span class="pz-ans' + (ok ? ' on' : '') + '">' + (ok ? esc(x.c) : '？') + '</span></div>' +
    '<div class="pz-rows"><div class="pz-row"><small>管意思</small>' + x.so.map(function (v) { return btn(v, 'pza', x.a === v); }).join('') + '</div>' +
    '<div class="pz-row"><small>管读音</small>' + x.po.map(function (v) { return btn(v, 'pzb', x.b === v); }).join('') + '</div></div>';
  app.innerHTML = '<div class="s2 wgame">' + '<header class="s2top"><button class="homeb" data-a="wghome" aria-label="回基地"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button><div class="stt"><b>拼字游戏</b><small>第 ' + (WG.i + 1) + ' / ' + WG.items.length + ' 个字</small></div><span class="spill">' + ICO.star + '<b>+' + WG.stars + '</b></span></header>' +
    '<main class="s2main">' + body + '</main><footer class="s2foot">' + wgBud(ok ? '拼出来啦！' : '拼一拼，是哪个字？<br><small>点耳朵再听一遍</small>') + '<button class="earb small" data-a="pzsay" aria-label="再听一遍">' + EAR_SVG + '</button></footer></div>';
  if (x.a == null && x.b == null) later(function () { speak('拼一拼：' + promptOf(x.c)); }, 400);
}
function pzSet(el, k) {
  const x = WG.items[WG.i]; if (!x || (x.a === x.sem && x.b === x.ph)) return;
  const v = el.getAttribute('data-v'), want = k === 'a' ? x.sem : x.ph;
  if (v !== want) { wgWob(el); speak(k === 'a' ? (famData().m[v] ? v + '，' + famData().m[v] + '。' : '') + '不对哦，想一想这个字和什么有关。' : '不对哦，听一听这个字的读音。'); return; }
  x[k] = v; sfx('click');
  if (x.a === x.sem && x.b === x.ph) {
    sfx('ok'); wgStar(); pzShow();
    const p = fxPoint($('.pz-ans')); fxBoom(p.x, p.y, true);
    speak(x.sem + '加' + x.ph + '，是' + promptOf(x.c));
    later(function () { if (!WG) return; WG.i++; if (restGate(pzShow)) return; pzShow(); }, 2600);
  } else pzShow();
}
function wgHome() { WG = null; showHome(); }
