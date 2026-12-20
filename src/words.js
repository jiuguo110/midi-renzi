/* ========== 词语小游戏、拼字（放进每天航线的“打陨石”这一站，按天轮换） ==========
   规矩：不加新的站、不加首页按钮；每天总题量不变——词语小游戏顶替 2 道复习题，拼字题直接把复习题换个题型考，不多出题。
   单数天：拼字（复习字里挑 1～2 个能拆成“形旁 + 声旁”的字，听读音把偏旁和声旁拼起来，日 + 青 = 晴，数据用字族的 family.js）。
   双数天：词语小游戏一关，三种轮着来：反义词找朋友 → 叠词连一连 → 排句子（一年级“字词句运用”里常见的题）。
   某一种家长关掉了、或者还用不了（拼字要先认识几个字族里的字），那天就换另一种；两种都关就和以前一样。
   点错了晃一晃、不出红叉。拼字题算一次复习（第一次就拼对才算答对）；词语小游戏不算对错，做完给 1 颗星。 */
const ANTONYM = ['大小', '多少', '上下', '左右', '前后', '来去', '出入', '开关', '黑白', '长短', '高矮', '快慢', '冷热', '远近', '早晚', '哭笑', '买卖', '正反', '东西', '南北', '古今', '老少', '真假', '对错', '新旧', '里外', '轻重', '粗细', '深浅', '方圆', '甜苦', '胖瘦', '有无', '男女', '是非', '问答', '升降', '干湿'];
// 叠词（ABB）：[前一个字, 后两个字]
const ABB = [['绿', '油油'], ['白', '花花'], ['红', '通通'], ['亮', '晶晶'], ['金', '灿灿'], ['黑', '乎乎'], ['胖', '乎乎'], ['毛', '茸茸'], ['笑', '眯眯'], ['静', '悄悄'], ['香', '喷喷'], ['暖', '洋洋'], ['慢', '吞吞'], ['气', '呼呼'], ['甜', '丝丝'], ['圆', '溜溜'], ['热', '乎乎'], ['水', '汪汪'], ['光', '闪闪'], ['蓝', '盈盈']];
// 排句子：用“/”分开的词卡，本项目原创，挑词序只有一种说法的句子
const SENT_CARDS = ['小鸟/在/树上/唱歌', '我/爱/我的/家', '小鱼/在/水里/游', '妈妈/给我/买了/一本书', '我们/一起/去/上学', '天上/有/一个/大月亮', '小狗/跑到/门口/等我', '秋天/的/树叶/黄了', '弟弟/在/画/一朵花', '我/会/写/自己的名字', '雪花/从/天上/飘下来', '小猫/在/草地上/睡觉', '爷爷/在/公园里/下棋', '太阳/从/东方/升起来', '青蛙/在/河边/唱歌', '我/每天/早上/读书'];
function localDay() { const d = new Date(); return Math.floor((d.getTime() - d.getTimezoneOffset() * 60000) / 864e5); }
/* 今天“打陨石”里玩哪一种：'pin' 拼字 / 'word' 词语小游戏 / '' 都不玩 */
function todayGame() {
  const pinOK = S.settings.pin !== false && pzReady(), wOK = S.settings.wgame !== false && knownCount() >= 20;   // 认识 20 个字以后才玩词语小游戏，不然一个字都不认识没法玩
  return localDay() % 2 ? (pinOK ? 'pin' : wOK ? 'word' : '') : (wOK ? 'word' : pinOK ? 'pin' : '');
}
function wgKnownRatio(s) { const cs = Array.from(s).filter(isHan); return cs.length ? cs.filter(function (c) { return lv(c) > 0; }).length / cs.length : 0; }
function wgPick(list, n, textOf) {   // 认识的字多的题先出
  const sc = shuffle(list).map(function (x) { return { x: x, r: wgKnownRatio(textOf(x)) }; });
  sc.sort(function (a, b) { return b.r - a.r; });
  return sc.slice(0, n).map(function (o) { return o.x; });
}
/* 词语小游戏的一关（按天轮着来） */
function wordRound(kind) {
  kind = kind || ['anti', 'abb', 'sent'][Math.floor(localDay() / 2) % 3];
  if (kind === 'anti') { const pairs = wgPick(ANTONYM, 4, function (p) { return p; }); return { t: 'anti', pairs: pairs, tiles: shuffle(pairs.join('').split('')), got: [], sel: null }; }
  if (kind === 'abb') {
    const items = [], tails = {};
    wgPick(ABB, ABB.length, function (x) { return x[0] + x[1]; }).forEach(function (x) { if (items.length < 4 && !tails[x[1]]) { tails[x[1]] = 1; items.push(x); } });
    return { t: 'abb', items: items, right: shuffle(items.map(function (x) { return x[1]; })), got: [], sel: null };
  }
  const cards = wgPick(SENT_CARDS, 1, function (s) { return s.replace(/\//g, ''); })[0].split('/');
  return { t: 'sent', cards: cards, pool: shuffle(cards.map(function (c, i) { return i; })), built: [] };
}
function wordSay(w) {
  return w.t === 'anti' ? '找朋友！意思相反的两个字是好朋友，比如大和小。点一个字，再点它的好朋友。'
    : w.t === 'abb' ? '连一连！比如绿油油。先点左边的字，再点右边和它连在一起的。'
      : '排句子！按顺序点词卡，排成一句通顺的话。';
}
function showWordStep(st) {
  rocketMode('hide');
  const w = st.w; let body = '', tip = '';
  if (w.t === 'anti') {
    tip = '找朋友！<br><small>意思相反的两个字</small>';
    body = '<p class="dtag">' + ICO.starW + '词语小游戏 · 找朋友</p><div class="wg-tiles">' + w.tiles.map(function (c, i) { const g = w.got.indexOf(i) >= 0; return '<button class="wg-t' + (g ? ' got' : '') + (w.sel === i ? ' sel' : '') + '" data-a="wgtap" data-i="' + i + '"' + (g ? ' disabled' : '') + '>' + (pyShow('learn') && !(lv(c) > 0) ? '<small>' + esc(info(c).py) + '</small>' : '') + '<b>' + esc(c) + '</b></button>'; }).join('') + '</div>';
  } else if (w.t === 'abb') {
    tip = '连一连！<br><small>先点左边，再点右边</small>';
    body = '<p class="dtag">' + ICO.starW + '词语小游戏 · 连一连</p><div class="wg-abb"><div class="wg-col">' + w.items.map(function (x, i) { const g = w.got.indexOf(i) >= 0; return '<button class="wg-t' + (g ? ' got' : '') + (w.sel === i ? ' sel' : '') + '" data-a="wgl" data-i="' + i + '"' + (g ? ' disabled' : '') + '>' + wgPy(x[0]) + '<b>' + esc(x[0]) + '</b>' + (g ? '<em>' + esc(x[1]) + '</em>' : '') + '</button>'; }).join('') + '</div>' +
      '<div class="wg-col">' + w.right.map(function (t, i) { const g = w.got.some(function (k) { return w.items[k][1] === t; }); return '<button class="wg-t wide' + (g ? ' got' : '') + '" data-a="wgr" data-i="' + i + '"' + (g ? ' disabled' : '') + '>' + wgPy(t) + '<b>' + esc(t) + '</b></button>'; }).join('') + '</div></div>';
  } else {
    tip = '排句子！<br><small>按顺序点词卡</small>';
    body = '<p class="dtag">' + ICO.starW + '词语小游戏 · 排句子</p><div class="wg-line">' + w.cards.map(function (c, i) { return '<span class="wg-slot' + (w.built[i] != null ? ' on' : '') + '">' + (w.built[i] != null ? esc(w.cards[w.built[i]]) : '') + '</span>'; }).join('') + '<span class="wg-dot">。</span></div>' +
      '<div class="wg-tiles cards">' + w.pool.map(function (k) { const used = w.built.indexOf(k) >= 0; return '<button class="wg-t card' + (used ? ' got' : '') + '" data-a="wgc" data-k="' + k + '"' + (used ? ' disabled' : '') + '><b>' + esc(w.cards[k]) + '</b></button>'; }).join('') + '</div>';
  }
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-word">' + body + '</main><footer class="s2foot">' + buddy(tip, wordSay(w)) + '</footer></div>';
  if (!st.said) { st.said = 1; later(function () { speak(session.say); }, 400); }
}
/* 没学过的字标拼音：一个词里有没学过的字，就把整个词的拼音标上（家长关了拼音就不标） */
function wgPy(t) {
  const cs = Array.from(t).filter(isHan);
  return pyShow('learn') && cs.some(function (c) { return !(lv(c) > 0); }) ? '<small>' + esc(cs.map(function (c) { return info(c).py; }).join(' ')) + '</small>' : '';
}
function wgWob(el) { if (!el) return; el.classList.remove('wob'); void el.offsetWidth; el.classList.add('wob'); sfx('no'); }
function wordWin(st) {
  if (st.done) return; st.done = true;
  const g = giveStars(1, false); S.stat.wgames = (S.stat.wgames || 0) + 1; save(); updHud();
  sfx('ok'); const m = $('.s2main'); if (m) { const p = fxPoint(m); fxBoom(p.x, p.y, true); if (g) fxStarsTo(p.x, p.y, $('#scount'), 2, bumpStars); }
  buddyMood('joy', '全做对啦！');
  later(next, 2200);
}
function wgTap(el) {
  const st = cur(); if (!st || st.k !== 'word' || st.done) return;
  const w = st.w, i = +el.getAttribute('data-i'), c = w.tiles[i];
  speak(c);
  if (w.sel == null || w.sel === i) { w.sel = w.sel === i ? null : i; showWordStep(st); return; }
  const a = w.tiles[w.sel], pair = w.pairs.filter(function (p) { return (p[0] === a && p[1] === c) || (p[1] === a && p[0] === c); })[0];
  if (pair) {
    w.got.push(w.sel, i); w.sel = null; sfx('click'); showWordStep(st);
    later(function () { speak(pair[0] + '和' + pair[1] + '，是好朋友！'); }, 300);
    if (w.got.length >= w.tiles.length) later(function () { wordWin(st); }, 1400);
  } else { w.sel = null; showWordStep(st); wgWob($('[data-a=wgtap][data-i="' + i + '"]')); later(function () { speak(a + '和' + c + '，不是一对哦。'); }, 300); }
}
function wgLeft(el) { const st = cur(); if (!st || st.k !== 'word' || st.done) return; const i = +el.getAttribute('data-i'); st.w.sel = i; speak(st.w.items[i][0]); showWordStep(st); }
function wgRight(el) {
  const st = cur(); if (!st || st.k !== 'word' || st.done) return;
  const w = st.w, t = w.right[+el.getAttribute('data-i')];
  if (w.sel == null) { speak('先点左边的字。'); return; }
  const x = w.items[w.sel];
  if (x[1] === t) { w.got.push(w.sel); w.sel = null; sfx('click'); showWordStep(st); speak(x[0] + x[1]); if (w.got.length >= w.items.length) later(function () { wordWin(st); }, 1400); }
  else { wgWob(el); speak(x[0] + t + '？不对哦，再找找。'); }
}
function wgCard(el) {
  const st = cur(); if (!st || st.k !== 'word' || st.done) return;
  const w = st.w, k = +el.getAttribute('data-k'), pos = w.built.length;
  if (w.cards[k] === w.cards[pos]) {   // 一样的词卡（比如两个“在”）放哪个都行
    w.built.push(k); sfx('click'); speak(w.cards[k]); showWordStep(st);
    if (w.built.length === w.cards.length) { later(function () { speak(w.cards.join('') + '。排对啦！'); }, 400); later(function () { wordWin(st); }, 1800); }
  } else { wgWob(el); speak('想一想，下一个是哪个词？'); }
}

/* ---------- 拼字（复习题的一种题型） ---------- */
// 形旁要有名字（family.js 的 m 表），声旁要是字表里的字，拼出来的字要学过
function pzOK(c) { const F = famData(), p = F && F.p[c]; return !!(p && CH[c] && F.m && F.m[p[0]] && CH[p[1]] && p[1] !== c && !/[\u3400-\u4dbf]/.test(p[0] + p[1])); }
function pzPool() { const F = famData(); return F ? Object.keys(F.p).filter(function (c) { return lv(c) > 0 && pzOK(c); }) : []; }
function pzReady() { return pzPool().length >= 4; }
function pzMake(c) {
  const F = famData(), p = F.p[c], pool = pzPool(), sems = [], phs = [];
  pool.forEach(function (x) { const q = F.p[x]; if (sems.indexOf(q[0]) < 0) sems.push(q[0]); if (phs.indexOf(q[1]) < 0) phs.push(q[1]); });
  return { sem: p[0], ph: p[1], so: shuffle(shuffle(sems.filter(function (s) { return s !== p[0]; })).slice(0, 2).concat([p[0]])), po: shuffle(shuffle(phs.filter(function (s) { return s !== p[1]; })).slice(0, 2).concat([p[1]])), a: null, b: null };
}
function showPinStep(st) {
  rocketMode('hide');
  if (!st.pz) st.pz = pzMake(st.c);
  const x = st.pz, F = famData(), ok = x.a === x.sem && x.b === x.ph;
  const slot = function (v, cls) { return '<span class="pz-slot ' + cls + (v ? ' on' : '') + '">' + (v ? esc(v) : '') + '</span>'; };
  const btn = function (v, act, used) { return '<button class="wg-t pz' + (used ? ' got' : '') + '" data-a="' + act + '" data-v="' + esc(v) + '"' + (used ? ' disabled' : '') + '><b>' + esc(v) + '</b>' + (act === 'pza' && F.m[v] ? '<small>' + esc(F.m[v]) + '</small>' : '') + '</button>'; };
  const body = '<p class="dtag">' + ICO.starW + '拼一拼</p><div class="pz-eq">' + slot(x.a, 'sem') + '<i>+</i>' + slot(x.b, 'ph') + '<i>=</i><span class="pz-ans' + (ok ? ' on' : '') + '">' + (ok ? esc(st.c) : '？') + '</span></div>' +
    '<div class="pz-rows"><div class="pz-row"><small>管意思</small>' + x.so.map(function (v) { return btn(v, 'pza', x.a === v); }).join('') + '</div>' +
    '<div class="pz-row"><small>管读音</small>' + x.po.map(function (v) { return btn(v, 'pzb', x.b === v); }).join('') + '</div></div>' +
    '<div class="earw"><button class="earb small" data-a="say" data-c="' + esc(st.c) + '" aria-label="再听一遍">' + EAR_SVG + '</button><span>再听一遍</span></div>';
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-quiz t-pz">' + body + '</main><footer class="s2foot">' + buddy(ok ? '拼出来啦！' : '拼一拼，<br><small>米迪说的是哪个字？</small>', '拼一拼：' + promptOf(st.c) + '。它和什么有关？怎么读？') + '</footer></div>';
  if (!st.said) { st.said = 1; later(function () { speak(session.say); }, 400); }
}
function pzSet(el, k) {
  const st = cur(); if (!st || st.k !== 'quiz' || st.t !== 'pz' || !st.pz) return;
  const x = st.pz; if (x.a === x.sem && x.b === x.ph) return;
  const v = el.getAttribute('data-v'), want = k === 'a' ? x.sem : x.ph;
  if (v !== want) {
    wgWob(el);
    if (!st.done) { st.wo = ''; result(st, false); }   // 第一次就拼对才算答对，拼错了照样拼完
    const m = famData().m[v];
    // 话框也换成提示：关了读音、或者没听清时也看得到（不认字的孩子听米迪说）
    buddyMood('wow', k === 'a' ? '想一想，<br><small>' + esc(st.c) + '和什么有关？</small>' : '不对哦，<br><small>听一听读音</small>');
    speak(k === 'a' ? (m ? v + '，' + m + '。' : '') + '想一想，' + st.c + '和什么有关？' : '不对哦，听一听' + promptOf(st.c).split('，')[0] + '的读音。');
    return;
  }
  x[k] = v; sfx('click');
  if (x.a === x.sem && x.b === x.ph) {
    const first = !st.done;
    if (first) result(st, true);
    showPinStep(st); sfx('ok');
    const p = fxPoint($('.pz-ans')); fxBoom(p.x, p.y, true);
    if (first && session.gave > 0) fxStarsTo(p.x, p.y, $('#scount'), 3, bumpStars);
    buddyMood('joy', '拼出来啦！');
    speak(x.sem + '加' + x.ph + '，是' + promptOf(st.c));
    later(next, 2600);
  } else showPinStep(st);
}
