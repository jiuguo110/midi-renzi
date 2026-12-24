/* 对照：判笔画（Hanzi Writer 3.7.3 原代码）、占格提示、读音和读句子的匹配、日期、使用时长和休息。用法和 gen.js 一样 */
'use strict';
const fs = require('fs'), path = require('path'), vm = require('vm');
const [, , NM, OUT, N0, SEED0] = process.argv, N = +(N0 || 200), ROOT = path.join(__dirname, '..', '..'), rd = f => fs.readFileSync(path.join(ROOT, f), 'utf8');
function mb(a) { return function () { a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a >>> 15, 1 | a); t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t; return ((t ^ t >>> 14) >>> 0) / 4294967296; }; }
const R = mb(+(SEED0 || 1)), ri = (a, b) => a + Math.floor(R() * (b - a + 1)), one = a => a[Math.floor(R() * a.length)], maybe = p => R() < p, fr = Math.fround;
const HW = {}; new Function('out', 'window', fs.readFileSync(path.join(NM, 'hanzi-writer/dist/index.esm.js'), 'utf8').replace(/^export .*$/m, '') + '\nout.match = strokeMatches; out.parse = parseCharData;')(HW, {});
/* 网页版的几个函数单独拿出来用 */
const el = { style: {}, classList: { add() { }, remove() { } }, appendChild() { } }, box = { console, Math, Date, JSON, parseFloat, parseInt, setTimeout() { return 0; }, setInterval() { return 0; }, clearTimeout() { }, clearInterval() { }, document: { getElementById: () => el, addEventListener() { }, querySelector: () => null, querySelectorAll: () => [], createElement: () => el, body: el }, localStorage: { getItem: () => null, setItem() { }, removeItem() { } }, addEventListener() { }, innerWidth: 1137, innerHeight: 679, requestAnimationFrame() { }, scrollTo() { } };
box.window = box; vm.createContext(box); vm.runInContext(rd('app/src/main/assets/family.js') + rd('app/src/main/assets/strokes.js'), box);
const order = rd('tools/build_html.py').match(/\['data\.js'[^\]]*\]/)[0].match(/[\w.]+\.js/g);
vm.runInContext('(function () {\n' + order.map(f => rd('src/' + f)).join('\n').replace(/load\(\);\s*engineInit\(\);\s*showHome\(\);/, 'load();') + '\nwindow.__E = function (__c) { return eval(__c); };\n})();', box);
const C = {}, E = k => C[k] || (C[k] = box.__E(k)), MS = box.MIDI_STROKES, KEYS = Object.keys(MS), out = fs.openSync(OUT, 'w'), put = o => fs.writeSync(out, JSON.stringify(o) + '\n'); let nOK = 0, nS = 0;
let T0 = Date.now(); const lap = t => { console.log(t, Date.now() - T0, '毫秒'); T0 = Date.now(); };
/* 一笔：照着中线写，再加抖动、平移、缩放、反着写、写成别的笔画、写半截、乱画 */
function scribble(ms, num) {
  let m = ms[num]; const kind = ri(0, 9); if (kind === 0) m = one(ms); if (kind === 1) return Array.from({ length: ri(1, 30) }, () => [fr(ri(0, 1024)), fr(ri(-124, 900))]);
  const j = one([0, 8, 20, 45, 90]), dx = one([0, 0, 1]) * ri(-220, 220), dy = one([0, 0, 1]) * ri(-220, 220), k = one([1, 1, .5, .75, 1.3]), a = one([0, 0, .15, -.3, .6]), n = ri(1, 14); let p = [];
  for (let i = 1; i < m.length; i++) for (let t = 0; t < n; t++) p.push([m[i - 1][0] + (m[i][0] - m[i - 1][0]) * t / n, m[i - 1][1] + (m[i][1] - m[i - 1][1]) * t / n]); p.push(m[m.length - 1]);
  if (kind === 2) p = p.slice(0, Math.max(1, Math.floor(p.length * R()))); if (kind === 3) p.reverse(); const c = p[0];
  p = p.map(q => { const x = (q[0] - c[0]) * k, y = (q[1] - c[1]) * k; return [fr(c[0] + x * Math.cos(a) - y * Math.sin(a) + dx + (R() - .5) * j), fr(c[1] + x * Math.sin(a) + y * Math.cos(a) + dy + (R() - .5) * j)]; });
  if (maybe(.2)) p.splice(1, 0, p[0].slice()); return p;
}
for (let i = 0; i < N * 40; i++) {
  const c = one(KEYS), ms = MS[c].medians, num = ri(0, ms.length - 1), pts = scribble(ms, num), leni = one([1, 1.4, 1.5]), outline = maybe(.5);
  const r = HW.match({ points: pts.map(p => ({ x: p[0], y: p[1] })) }, HW.parse(c, MS[c]), num, { leniency: leni, isOutlineVisible: outline, averageDistanceThreshold: 350 }); nS++; if (r.isMatch) nOK++;
  put({ f: 'ink', c, num, pts, leni, outline, ok: !!r.isMatch, back: !!r.meta.isStrokeBackwards });
}
lap('判笔画');
for (let i = 0; i < N * 5; i++) {
  const c = one(KEYS), k = one([1, 1, .6, 1.4, .2, 3.5]), dx = ri(-300, 300), dy = ri(-300, 300), pts = [].concat(...MS[c].medians).map(p => [fr((p[0] - 512) * k + 512 + dx), fr((p[1] - 388) * k + 388 + dy)]), h = E('posHint')(c, pts.map(p => ({ x: p[0], y: p[1] })));
  put({ f: 'pos', c, pts, k: h ? h.k : '', txt: h ? h.txt : '' });
}
lap('占格'); const ALL = E('Object.keys(CH)'), byPy = {}; ALL.forEach(c => E('readingsOf')(c).forEach(r => (byPy[r] = byPy[r] || []).push(c)));
for (let i = 0; i < N * 10; i++) {
  const c = one(ALL), x = E('info')(c), texts = []; for (let j = ri(0, 3); j--;) texts.push(one([c, (x.words[0] || c) + '。', one(byPy[E('readingsOf')(c)[0]] || [c]), one(ALL) + one(ALL), '10个3', 'abc', '，' + one(ALL), '']));
  const m = E('asrMatch')(c, texts); put({ f: 'asr', c, texts, ok: !!m.ok, heard: m.heard || '', rd: E('readingsOf')(c), sim: E('simOf')(c), fill: E('fillWords')(c), tone: E('toneOpts')(x.py), poly: E('polyList')(c).map(p => [p.py, p.w]), py: x.words.map(w => E('wordPy')(c, w)), say: E('promptOf')(c), wi: E('writeIdx')(c) });
}
lap('读音'); const LINES = E('STORIES').concat(E('POEMS')).flatMap(s => s.lines).concat(...Object.values(E('SENTENCES')));
for (let i = 0; i < N * 5; i++) { const line = one(LINES); let t = Array.from(line).filter(() => maybe(.7)).map(c => maybe(.1) ? one(ALL) : c).join(''); if (maybe(.05)) t = ''; const texts = maybe(.05) ? [] : [t], m = E('storyMatch')(line, texts); put({ f: 'line', line, texts, r: m.ratio, gold: Object.keys(m.gold || {}).filter(k => m.gold[k]).map(Number), heard: m.heard || '' }); }
for (let i = 0; i < N * 5; i++) { const d = E('ymd')(new Date(2020, 0, 1 + ri(0, 6000))), n = ri(-800, 800), e = E('addDays')(d, n); put({ f: 'day', d, n, e, diff: E('diffDays')(d, e), ws: E('weekStartOf')(d), md: E('mdTxt')(d) }); }
fs.closeSync(out); console.log('判笔画', nS, '笔（写对', nOK, '笔）→', OUT);
