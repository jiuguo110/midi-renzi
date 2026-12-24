/* 把网页版里画图用的矢量图（米迪、外星朋友、奖章、图标、宝贝……）原样导出给原生版用：native/assets/n/art.txt
   每行：名字<Tab>svg。图只在 src/ 里维护一份，改了就重跑：node tools/build_native_art.js */
'use strict';
const fs = require('fs'), path = require('path'), vm = require('vm'), ROOT = path.join(__dirname, '..'), rd = f => fs.readFileSync(path.join(ROOT, f), 'utf8');
const el = { style: {}, classList: { add() { }, remove() { } }, appendChild() { } }, box = { console, Math, Date, JSON, parseFloat, parseInt, setTimeout() { return 0; }, setInterval() { return 0; }, clearTimeout() { }, clearInterval() { }, document: { getElementById: () => el, addEventListener() { }, querySelector: () => null, querySelectorAll: () => [], createElement: () => el, body: el }, localStorage: { getItem: () => null, setItem() { }, removeItem() { } }, addEventListener() { }, innerWidth: 1137, innerHeight: 679, requestAnimationFrame() { }, scrollTo() { } };
box.window = box; vm.createContext(box);
const order = rd('tools/build_html.py').match(/\['data\.js'[^\]]*\]/)[0].match(/[\w.]+\.js/g);
vm.runInContext('(function () {\n' + order.map(f => rd('src/' + f)).join('\n').replace(/load\(\);\s*engineInit\(\);\s*showHome\(\);/, 'load();') + '\nwindow.__E = function (__c) { return eval(__c); };\n})();', box);
const E = box.__E, out = [], put = (k, v) => out.push(k + '\t' + String(v).replace(/ aria-hidden="true"/g, '').replace(/\s*\n\s*/g, ' '));
Object.entries(E('ICO')).forEach(([k, v]) => put('ico.' + k, k === 'sky' ? v.replace('<path ', '<path fill="none" ') : v));   // 星座那根线网页上会填黑一个角，这里不填
Object.entries(E('WISH_IC')).forEach(([k, v]) => put('wish.' + k, v));
[['spk', 'SPK'], ['planet', 'PLANET_IC'], ['logo', 'LOGO'], ['book', 'ICO_BOOK'], ['ear', 'EAR_SVG'], ['mic', 'MIC'], ['chest', 'CHEST_C']].forEach(([k, v]) => put(k, E(v)));
['happy', 'joy', 'wow', 'sad'].forEach(m => put('midi.' + m, E('mascotSVG')(m)));
E('ALIENS').forEach((a, i) => put('alien.' + i, E('alienSVG')(i)));
Object.keys(E('PAINTS')).forEach(k => put('rocket.' + k, E('rocketIconSVG')(k)));
E('BADGES').forEach(b => { put('medal.' + b.id + '.1', E('medalSVG')(b, true)); put('medal.' + b.id + '.0', E('medalSVG')(b, false)); });
E('TREASURE').forEach(t => put('t.' + t.id, E('treasureSVG')(t)));
Object.entries(E('MORPH')).forEach(([c, m]) => { put('morph.' + c + '.1', '<svg viewBox="0 0 100 100">' + m[0] + '</svg>'); put('morph.' + c + '.2', '<svg viewBox="0 0 100 100"><g fill="none" stroke="#FFD23F" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">' + m[1] + '</g></svg>'); put('morph.' + c + '.name', m[2]); });
put('mouth', E('MOUTH_ALIEN')(true));
fs.writeFileSync(path.join(ROOT, 'native/assets/n/art.txt'), out.join('\n') + '\n'); console.log('画了', out.length, '张，', fs.statSync(path.join(ROOT, 'native/assets/n/art.txt')).size, '字节');
