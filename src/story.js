/* ========== 小故事阅读 ==========
   每个单元一篇只用学过的字写的短故事（内容在 stories.js，由 tools/build_stories.py 生成）。
   这个单元的星星全部点亮就能读：一句一句读给米迪听，读对的字变金色；没学过的字头上有拼音。
   没有语音识别时，孩子读完点“读好了”。读故事不算对错，只说进步。 */
let STY = null;
function storyOf(book, unit) { return typeof STORIES === 'undefined' ? null : STORIES.filter(function (s) { return s.book === book && s.unit === unit; })[0] || null; }
function storyById(id) { return typeof STORIES === 'undefined' ? null : STORIES.filter(function (s) { return s.id === id; })[0] || null; }
function unitChars(book, unit) { const o = []; LESSONS.forEach(function (L) { if (!L.custom && L.book === book && L.unit === unit) L.chars.forEach(function (c) { if (o.indexOf(c) < 0) o.push(c); }); }); return o; }
function storyLit(s) { const cs = unitChars(s.book, s.unit); return { n: cs.filter(function (c) { return lv(c) > 0; }).length, all: cs.length }; }
function storyOpen(s) { const r = storyLit(s); return r.all > 0 && r.n === r.all; }
function storyRead(s) { return !!(S.stories && S.stories[s.id]); }
function isHan(ch) { return /[\u3400-\u9fff]/.test(ch); }
function storyPy(s, ch) { return (s.py && s.py[ch]) || info(ch).py || ''; }
/* 星空里每个单元最后一课的下面放一张故事卡 */
function storyCardHTML(L) {
  if (L.custom) return '';
  const last = LESSONS.filter(function (x) { return !x.custom && x.book === L.book && x.unit === L.unit; }).pop();
  if (!last || last.idx !== L.idx) return '';
  const s = storyOf(L.book, L.unit); if (!s) return '';
  const r = storyLit(s), open = r.n === r.all, read = storyRead(s);
  if (!open) return '<section class="cs stcard locked"><span class="stbook" aria-hidden="true">' + ICO_BOOK + '</span><div><b>' + esc(L.unit) + '的小故事</b><small>把这个单元的星星全点亮，就能读（' + r.n + ' / ' + r.all + '）</small></div></section>';
  return '<section class="cs stcard"><span class="stbook" aria-hidden="true">' + ICO_BOOK + '</span><div><b>小故事《' + esc(s.title) + '》</b><small>' + (read ? '读过 ' + S.stories[s.id].n + ' 次，再读一遍吧' : '新故事！读给米迪听') + '</small></div><button class="btn go" data-a="storyopen" data-id="' + esc(s.id) + '">' + (read ? '再读' : '去读') + '</button></section>';
}
const ICO_BOOK = '<svg viewBox="0 0 24 24"><path d="M3 5.5C6 4 9 4 12 6c3-2 6-2 9-.5V19c-3-1.5-6-1.5-9 .5-3-2-6-2-9-.5z" fill="#FFF8E7" stroke="#151A4F" stroke-width="1.4" stroke-linejoin="round"/><path d="M12 6v13.5" stroke="#151A4F" stroke-width="1.4"/><path d="M5.5 9h4M5.5 12h4M14.5 9h4M14.5 12h4" stroke="#E0A800" stroke-width="1.4" stroke-linecap="round"/></svg>';
function openStory(id, from) {
  const s = storyById(id); if (!s) return;
  if (restGate(function () { openStory(id, from); })) return;
  STY = { s: s, i: 0, done: s.lines.map(function () { return false; }), gold: s.lines.map(function () { return {}; }), tries: 0, from: from || 'map', listening: false };
  clearTimers(); screen = 'story'; engineScene('session'); rocketMode('hide'); primeSpeech(); ac();
  renderStory();
  later(function () { speak('小故事，' + s.title + '。' + (asrOn() ? '一句一句读给米迪听吧！先读第一句。' : '一句一句读出来，读完一句点一下“读好了”。')); }, 400);
}
function storyLineHTML(k) {
  const s = STY.s, line = s.lines[k], st = STY.done[k] ? 'done' : k === STY.i ? 'now' : 'todo';
  let hi = 0;
  const chars = Array.from(line), cells0 = chars.map(function (ch) {
    if (!isHan(ch)) return '<span class="sp">' + esc(ch) + '</span>';
    const idx = hi++, known = lv(ch) > 0, gold = STY.gold[k][idx];
    return '<span class="sc' + (gold ? ' gold' : '') + (known ? '' : ' unk') + '"><small>' + (known ? '' : esc(storyPy(s, ch))) + '</small><b>' + esc(ch) + '</b></span>';
  });
  // 标点不单独换行：和前一个字（后引号还带上后面的标点）放在一起；前引号和后一个字放在一起
  const groups = [];
  chars.forEach(function (ch, i) {
    const opener = /[“‘（《]/.test(ch), prevOpen = i > 0 && /[“‘（《]/.test(chars[i - 1]);
    if (!isHan(ch) && !opener && groups.length) groups[groups.length - 1] += cells0[i];
    else if (prevOpen && groups.length) groups[groups.length - 1] += cells0[i];
    else groups.push(cells0[i]);
  });
  const cells = groups.map(function (g) { return '<span class="sg">' + g + '</span>'; }).join('');
  const mark = st === 'done' ? '<i class="stm ok" aria-hidden="true"><svg viewBox="0 0 24 24"><path d="M6.5 12.5l3.5 3.5 7.5-8" fill="none" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg></i>'
    : st === 'now' ? '<i class="stm now" aria-hidden="true"><svg viewBox="0 0 24 24"><path d="M8 5l9 7-9 7z" fill="#151A4F"/></svg></i>' : '<i class="stm" aria-hidden="true"></i>';
  return '<button class="stl ' + st + '" data-a="stline" data-k="' + k + '" aria-label="第' + (k + 1) + '句：' + esc(line) + '">' + mark + '<span class="stx">' + cells + '</span></button>';
}
function renderStory(msg) {
  const s = STY.s, asr = asrOn(), all = STY.done.every(Boolean);
  const dots = STY.done.map(function (d, k) { return '<i class="' + (d ? 'ok' : k === STY.i ? 'now' : '') + '"></i>'; }).join('');
  app.innerHTML = '<div class="s2 stry"><header class="s2top"><button class="homeb" data-a="sthome" aria-label="回去"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="currentColor"/></svg></button>' +
    '<div class="stt"><b>' + (STY.poem ? esc(s.kind) : '小故事') + ' · ' + esc(s.title) + '</b><small>' + (STY.poem ? esc(s.author) : esc((BOOKS.filter(function (b) { return b.id === s.book; })[0] || {}).name || '') + ' · ' + esc(s.unit)) + '</small></div><span class="stdots" aria-label="读了 ' + STY.done.filter(Boolean).length + ' 句，共 ' + s.lines.length + ' 句">' + dots + '</span></header>' +
    '<main class="s2main"><div class="stpage' + (STY.poem ? ' poem' : '') + '">' + s.lines.map(function (l, k) { return storyLineHTML(k); }).join('') + '</div>' +
    '<p class="stleg"><span><i class="g"></i>读对的字</span><span><i class="u"></i>没学过，看拼音</span></p><p class="asr" id="asrmsg">' + (msg || '') + '</p></main>' +
    '<footer class="s2foot">' + storyBud(all ? (STY.poem ? '读完啦！' : '故事读完啦！') : STY.listening ? '米迪在听……' : STY.poem ? '米迪读一句，<br><small>你跟着读一句' + (asr ? '，按麦克风' : '，读完点“读好了”') + '</small>' : '读这一句：<br><small>' + (asr ? '按麦克风读给我听' : '读完点“读好了”') + '</small>') +
    '<div class="stbtns">' + (asr && STY.tries >= 1 && !STY.poem ? '' : '<button class="stear" data-a="stsay" aria-label="听米迪读这一句">' + EAR_SVG + '</button>') +
    (asr ? '<button class="stmic' + (STY.listening ? ' on' : '') + '" data-a="stmic" aria-label="读给米迪听"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="2.5" width="7" height="12" rx="3.5" fill="#fff"/><path d="M5 11a7 7 0 0014 0M12 18v3.5" stroke="#fff" stroke-width="2.2" fill="none" stroke-linecap="round"/></svg></button>' : '') +
    (!asr || STY.tries >= 1 ? '<button class="stok" data-a="stok"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg><span>读好了</span></button>' : '') + '</div></footer></div>';
  storyFit();
  const now = $('.stl.now'); if (now) now.scrollIntoView({ block: 'nearest' });
}
/* 句子多、屏幕矮时把字调小一点，整篇故事一屏放下（最小 26px） */
function storyFit() {
  const p = $('.stpage'), c = p && p.querySelector('.sc'); if (!c) return;
  const over = function () { return document.documentElement.scrollHeight - innerHeight > 2; };
  let f = parseFloat(getComputedStyle(c).fontSize), n = 0;
  while (over() && f > 26 && n++ < 14) { f = Math.max(26, f - 2); p.style.setProperty('--stf', f + 'px'); }
  // 还放不下（手机矮屏）：只让故事纸里面滚动，按钮一直在下面
  const d = document.documentElement.scrollHeight - innerHeight;
  if (d > 2) { p.style.maxHeight = Math.max(160, p.offsetHeight - d - 4) + 'px'; p.classList.add('scr'); }
}
function storyBud(text) { return '<div class="buddy"><button class="bmidi" data-a="stsay" aria-label="听米迪读这一句">' + wearHat(mascotSVG('happy')) + '</button><p class="bbub" id="bbub">' + text + '</p></div>'; }
function storyLineDone(k, gold) {
  STY.done[k] = true; if (gold) STY.gold[k] = gold;
  STY.tries = 0;
  const nx = STY.done.indexOf(false);
  if (nx < 0) return storyFinish();
  STY.i = nx;
  if (restGate(function () { if (STY) { renderStory(); poemLead(); } })) return;
  renderStory(); poemLead();
}
/* 古诗儿歌：每一句米迪先读，孩子再跟着读 */
function poemLead() { if (STY && STY.poem) { const k = STY.i; later(function () { if (STY && STY.i === k) speak(STY.s.lines[k]); }, 1100); } }
/* 识别出的话和这一句比：每个字，听到了这个字或者同音字就算读对 */
function storyMatch(line, texts) {
  const cs = Array.from(line).filter(isHan), gold = {}, heard = [];
  texts.forEach(function (t) { hanOnly(String(t || '')).forEach(function (h) { heard.push(h); }); });
  const hset = {}, rset = {};
  heard.forEach(function (h) { hset[h] = 1; if (CH[h]) readingsOf(h).forEach(function (r) { rset[r] = 1; }); });
  let n = 0;
  cs.forEach(function (c, i) { if (hset[c] || (CH[c] && readingsOf(c).some(function (r) { return rset[r]; }))) { gold[i] = true; n++; } });
  return { ratio: cs.length ? n / cs.length : 0, gold: gold, heard: String(texts[0] || '') };
}
function storyMic() {
  if (!STY || STY.listening || STY.done[STY.i]) return;
  const k = STY.i, line = STY.s.lines[k];
  STY.listening = true; renderStory('米迪在听，读完停一下……');
  asrStart(function (ev) {
    if (!STY) return;
    if (ev.state === 'listening' || ev.state === 'processing') return;
    STY.listening = false;
    if (ev.state === 'error') { STY.tries++; renderStory(asrErrText(ev.err)); return; }
    const m = storyMatch(line, ev.texts || []);
    if (m.ratio >= 0.6) {
      sfx('ok'); speak(pick(VOICE_PRAISE));
      STY.gold[k] = m.gold; STY.done[k] = true; renderStory('读得真好！');
      later(function () { if (STY) storyLineDone(k, m.gold); }, 1100);
    } else {
      STY.tries++;
      if (STY.tries >= 2) {   // 读了两次还没听清，不为难孩子：读对的字点亮，接着读下一句
        STY.gold[k] = m.gold; renderStory('读得很认真！我们读下一句。');
        speak('读得很认真！我们读下一句。');
        later(function () { if (STY) storyLineDone(k, m.gold); }, 1400);
      } else {
        STY.gold[k] = m.gold; renderStory('米迪没听清，听米迪读一遍，再读一次吧。');
        speak('米迪没听清。听我读一遍：' + line + '你再读一次吧。');
      }
    }
  });
}
function storyFinish() {
  if (STY.fin) return; STY.fin = true;   // 一次只算读完一遍
  if (STY.poem) return poemFinish();
  const s = STY.s, first = !storyRead(s);
  if (!S.stories) S.stories = {};
  const r = S.stories[s.id] || (S.stories[s.id] = { d: today(), n: 0 });
  r.n++; r.last = today();
  const add = first ? giveStars(3, false) : giveStars(1, true);   // 重读算练习，受每天上限限制
  S.stat.stories = (S.stat.stories || 0) + 1;
  const badges = checkBadges(); save();
  engineScene('done'); fxConfetti(); sfx('win');
  const say = '故事读完啦！' + (first ? '你自己读完了一个故事，真了不起！' : '又读了一遍，读得越来越好了！');
  app.innerHTML = '<div class="s2 fin stry"><main class="s2main"><h2 class="fint">《' + esc(s.title) + '》读完啦！</h2><p class="got">' + ICO.star + (add ? '+' + add : '<small>今天练习的星星拿满啦</small>') + '</p>' +
    '<div class="stpage small">' + s.lines.map(function (l, k) { return storyLineHTML(k); }).join('') + '</div>' +
    (badges.length ? '<div class="newthing">' + medalSVG(badges[0], true) + '<div>获得新奖章：' + badges.map(function (b) { return esc(b.name); }).join('、') + '</div></div>' : '') +
    '<div class="row center"><button class="btn mint big stfinb" data-a="storyopen" data-id="' + esc(s.id) + '">再读一遍</button></div></main>' +
    '<footer class="s2foot">' + storyBud(first ? '你自己读完了<br>一个故事！' : '读得越来越好了！') +
    '<button class="nextb homego" data-a="sthome" aria-label="回去"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="#fff"/></svg></button></footer></div>';
  later(function () { speak(say); }, 400);
}
function storyHome() { asrStop(); const s = STY && STY.s, from = STY && STY.from; STY = null; if (from === 'home' || !s) showHome(); else showMap(s.book); }

/* ========== 古诗和儿歌跟读 ==========
   内容在 poems.js（tools/build_poems.py 生成，只收公版古诗、蒙学读物和民间歌谣）。不用解锁，学校学到哪首就读哪首。
   和小故事用同一个页面：米迪先读一句，孩子跟着读一句；没学过的字头上有拼音。存档 S.poems {id: {d, n, last}} */
function poemList(book) { return typeof POEMS === 'undefined' ? [] : POEMS.filter(function (p) { return p.book === book; }); }
function poemById(id) { return typeof POEMS === 'undefined' ? null : POEMS.filter(function (p) { return p.id === id; })[0] || null; }
function poemShelfHTML(book) {
  const L = poemList(book); if (!L.length || S.settings.poems === false) return '';
  return '<section class="pshelf"><div class="psh">' + ICO_BOOK + '<b>古诗和儿歌</b><small>米迪读一句，你跟着读一句</small></div><div class="pbtns">' +
    L.map(function (p) { const r = S.poems && S.poems[p.id]; return '<button class="pbtn2' + (r ? ' read' : '') + '" data-a="poemopen" data-id="' + esc(p.id) + '"><b>' + esc(p.title) + '</b><small>' + esc(p.kind === '古诗' ? p.author : p.kind) + (r ? ' · 读过 ' + r.n + ' 次' : '') + '</small></button>'; }).join('') + '</div></section>';
}
function openPoem(id, from) {
  const s = poemById(id); if (!s) return;
  if (restGate(function () { openPoem(id, from); })) return;
  STY = { s: s, poem: true, i: 0, done: s.lines.map(function () { return false; }), gold: s.lines.map(function () { return {}; }), tries: 0, from: from || 'map', listening: false };
  clearTimers(); screen = 'story'; engineScene('session'); rocketMode('hide'); primeSpeech(); ac();
  renderStory();
  later(function () { speak(s.title + '。' + s.author.replace(' · ', '，') + '。米迪读一句，你跟着读一句。' + s.lines[0]); }, 400);
}
function poemFinish() {
  const s = STY.s;
  if (!S.poems) S.poems = {};
  const first = !S.poems[s.id], r = S.poems[s.id] || (S.poems[s.id] = { d: today(), n: 0 });
  r.n++; r.last = today();
  const add = first ? giveStars(2, false) : giveStars(1, true);
  S.stat.poems = (S.stat.poems || 0) + 1;
  save();
  engineScene('done'); fxConfetti(); sfx('win');
  const say = '《' + s.title + '》读完啦！' + (first ? '你跟米迪读完了一首' + (s.kind === '古诗' ? '古诗' : '儿歌') + '，真棒！' : '多读几遍，就能背下来啦！');
  app.innerHTML = '<div class="s2 fin stry"><main class="s2main"><h2 class="fint">《' + esc(s.title) + '》读完啦！</h2><p class="got">' + ICO.star + (add ? '+' + add : '<small>今天练习的星星拿满啦</small>') + '</p>' +
    '<div class="stpage poem small">' + s.lines.map(function (l, k) { return storyLineHTML(k); }).join('') + '</div>' +
    '<div class="row center"><button class="btn mint big stfinb" data-a="poemopen" data-id="' + esc(s.id) + '">再读一遍</button><button class="btn ghost big stfinb" data-a="poemall">听米迪读一遍</button></div></main>' +
    '<footer class="s2foot">' + storyBud(first ? '读完一首啦！' : '越读越熟啦！') +
    '<button class="nextb homego" data-a="sthome" aria-label="回去"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 11l9-7 9 7v9h-6v-6H9v6H3z" fill="#fff"/></svg></button></footer></div>';
  later(function () { speak(say); }, 400);
}
