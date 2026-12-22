/* ========== 存成图片：周报图片、练字纸 ==========
   都用 canvas 画，安卓里用 AndroidStore.saveImage 存到相册（和 2.5 的奖状一样），网页版下载。 */
const SANS = '"PingFang SC","Noto Sans CJK SC","Source Han Sans SC","Microsoft YaHei",sans-serif';
const KAI = '"KaiTi","STKaiti","Kaiti SC","楷体","AR PL UKai CN","Noto Serif CJK SC",serif';
/* 存一张图：返回 'ok' 存进相册 / 'fail' 没存成 / 'old' 平板系统太老不能存 / 'down' 网页版已下载 */
function saveImg(url, name) {
  if (!url) return 'fail';
  if (window.AndroidStore && AndroidStore.saveImage) {
    let r = ''; try { r = AndroidStore.saveImage(url.split(',')[1], name); } catch (e) { }
    if (r === 'ok') return 'ok';
    return window.AndroidStore.hasFileBackup && !AndroidStore.hasFileBackup() ? 'old' : 'fail';   // 安卓 10 以下存不了相册
  }
  if (window.AndroidStore) return 'old';
  const a = document.createElement('a'); a.href = url; a.download = name; document.body.appendChild(a); a.click(); a.remove();
  return 'down';
}
function canSaveImg() { return !!(window.AndroidStore && AndroidStore.saveImage); }
function saveTip() { return canSaveImg() ? '存到相册：相册 → 米迪认字。' : window.AndroidStore ? '这台平板的系统版本不能直接保存，请截图。' : '会下载成图片文件。'; }
function canvasURL(cv) { try { return cv.toDataURL('image/png'); } catch (e) { return ''; } }
function rrect(g, x, y, w, h, r) { g.beginPath(); g.moveTo(x + r, y); g.arcTo(x + w, y, x + w, y + h, r); g.arcTo(x + w, y + h, x, y + h, r); g.arcTo(x, y + h, x, y, r); g.arcTo(x, y, x + w, y, r); g.closePath(); }

/* ---------- 周报图片：竖版 1080 宽，微信里一屏看完 ---------- */
function wrongWhyTxt(e) { return ({ see: e[2] ? '和“' + e[2] + '”分不清' : '认错了', read: '读错了', sound: '读音选错了', use: '组词用错了字', write: '听写写错了', shape: '笔画数错了', part: '偏旁拼错了' }[e[1]] || '认错了') + ' ' + e[0] + ' 次'; }
function drawWeekImg() {
  const w = weekInfo(), cur = w.cur, W0 = 1080, P = 60, CW = W0 - P * 2;
  const cv = document.createElement('canvas'); cv.width = W0; cv.height = 4000;
  let g = cv.getContext('2d');
  // 先用一块大画布画，最后按实际高度裁出来
  g.fillStyle = '#F4F6FF'; g.fillRect(0, 0, W0, cv.height);
  g.fillStyle = '#151A4F'; g.fillRect(0, 0, W0, 230);
  g.fillStyle = '#FFD23F'; g.font = 'bold 54px ' + SANS; g.textBaseline = 'alphabetic'; g.textAlign = 'left';
  g.fillText(kidName(S) + ' 的认字周报', P, 110);
  g.fillStyle = '#C9CEF5'; g.font = '34px ' + SANS;
  g.fillText(mdTxt(w.ws) + ' – ' + mdTxt(w.we) + ' · 米迪认字', P, 170);
  let y = 270;
  const card = function (h) { g.fillStyle = '#fff'; rrect(g, P, y, CW, h, 26); g.fill(); g.strokeStyle = '#DDE1F7'; g.lineWidth = 2; g.stroke(); };
  // 这周学了几天
  card(200);
  g.fillStyle = '#151A4F'; g.font = 'bold 44px ' + SANS; g.fillText('这周学了 ' + cur.studied + ' 天', P + 36, y + 70);
  g.fillStyle = '#6B73B0'; g.font = '30px ' + SANS;
  g.fillText(w.missed.length ? w.missed.join('、') + '没学' : (cur.studied ? '到今天为止每天都学了' : '这周还没开始'), P + 36, y + 120);
  cur.days.forEach(function (x, i) {
    const cx = P + 36 + 50 + i * ((CW - 172) / 6), cy = y + 160 - 0;
    g.beginPath(); g.arc(cx, cy, 17, 0, Math.PI * 2);
    g.fillStyle = x.on ? '#3DDC97' : x.fut || x.pre ? '#E9ECFA' : x.today ? '#FFE9A8' : '#FFC9C9'; g.fill();
    g.fillStyle = '#6B73B0'; g.font = '24px ' + SANS; g.textAlign = 'center'; g.fillText('一二三四五六日'.charAt(i), cx + 34, cy + 9); g.textAlign = 'left';
  });
  y += 230;
  // 四个数字
  const tiles = [
    ['新认识的字', String(cur.nw), '#E0A800', '学到' + w.L.bookName + '“' + w.L.name + '”'],
    ['会写的字', String(writeCount()), '#1F9BCF', cur.dn ? '这周听写 ' + cur.dn + ' 个，写对 ' + cur.dok + ' 个' : '这周还没听写'],
    ['答题答对', w.acc == null ? '—' : w.acc + '%', '#1FAA6B', w.accTip],
    ['每天用时', w.mins + ' 分钟', '#7C5CE0', cur.studied ? '学了的日子平均' : '这周还没学']
  ];
  const tw = (CW - 30) / 2, th = 250;
  tiles.forEach(function (t, i) {
    const x = P + (i % 2) * (tw + 30), yy = y + Math.floor(i / 2) * (th + 30);
    g.fillStyle = '#fff'; rrect(g, x, yy, tw, th, 26); g.fill(); g.strokeStyle = '#DDE1F7'; g.lineWidth = 2; g.stroke();
    g.fillStyle = '#6B73B0'; g.font = '30px ' + SANS; g.fillText(t[0], x + 30, yy + 56);
    g.fillStyle = t[2]; g.font = 'bold 76px ' + SANS; g.fillText(t[1], x + 30, yy + 146);
    g.fillStyle = '#6B73B0'; g.font = '26px ' + SANS;
    wrapText(g, t[3], tw - 60).slice(0, 2).forEach(function (l, k) { g.fillText(l, x + 30, yy + 196 + k * 34); });
  });
  y += th * 2 + 60;
  // 识字量
  const H = S.levels || [];
  if (H.length) {
    const a = H[H.length - 1], b = H.length > 1 ? H[H.length - 2] : null;
    card(120); g.fillStyle = '#151A4F'; g.font = 'bold 36px ' + SANS;
    g.fillText('识字量测试：大约认识 ' + a.n + ' 个字', P + 36, y + 58);
    g.fillStyle = '#6B73B0'; g.font = '28px ' + SANS; g.fillText(a.d + (b ? '，比上次' + (a.n >= b.n ? '多 ' + (a.n - b.n) : '少 ' + (b.n - a.n)) + ' 个' : ''), P + 36, y + 100);
    y += 150;
  }
  // 反复出错的字
  const wl = w.wl, rows = Math.ceil(wl.length / 3), wh = wl.length ? 100 + rows * 150 : 150;
  card(wh); g.fillStyle = '#151A4F'; g.font = 'bold 36px ' + SANS; g.fillText('这周反复出错的字', P + 36, y + 62);
  if (!wl.length) { g.fillStyle = '#6B73B0'; g.font = '30px ' + SANS; g.fillText(cur.a ? '这周没有答错的字。' : '这周还没有答题记录。', P + 36, y + 115); }
  wl.forEach(function (c, i) {
    const cw = (CW - 72 - 40) / 3, x = P + 36 + (i % 3) * (cw + 20), yy = y + 92 + Math.floor(i / 3) * 150;
    g.fillStyle = '#FFF4E0'; rrect(g, x, yy, cw, 130, 18); g.fill();
    g.fillStyle = '#151A4F'; g.font = '84px ' + KAI; g.fillText(c, x + 18, yy + 98);
    g.fillStyle = '#8A5A00'; g.font = '24px ' + SANS;
    // 原因一行（太长就两行），次数单独一行，不会把“1”和“次”拆开
    const e = cur.wc[c], why = wrongWhyTxt(e).replace(/ \d+ 次$/, '');
    wrapText(g, why, cw - 130).slice(0, 2).concat([e[0] + ' 次']).forEach(function (l, k) { g.fillText(l, x + 118, yy + 46 + k * 30); });
  });
  y += wh + 30;
  // 下周安排
  g.font = '30px ' + SANS;
  const lines = []; w.plan.forEach(function (p) { wrapText(g, p, CW - 110).forEach(function (l, k) { lines.push([l, k === 0]); }); });
  const ph = 100 + lines.length * 46;
  g.fillStyle = '#FFF8E7'; rrect(g, P, y, CW, ph, 26); g.fill(); g.strokeStyle = '#F1E2BC'; g.lineWidth = 2; g.stroke();
  g.fillStyle = '#151A4F'; g.font = 'bold 36px ' + SANS; g.fillText('下周米迪会这样安排', P + 36, y + 62);
  g.font = '30px ' + SANS;
  lines.forEach(function (l, k) { if (l[1]) { g.beginPath(); g.arc(P + 50, y + 104 + k * 46, 6, 0, Math.PI * 2); g.fillStyle = '#E0A800'; g.fill(); } g.fillStyle = '#151A4F'; g.fillText(l[0], P + 72, y + 114 + k * 46); });
  y += ph + 30;
  // 心愿单
  const pend = typeof pendingRedeems === 'function' ? pendingRedeems() : [];
  const wk = (S.redeems || []).filter(function (r) { return r.d >= w.ws && r.d <= w.we; });
  if (wk.length || pend.length) {
    g.font = '30px ' + SANS;
    const t = (wk.length ? '这周用星星换了：' + wk.map(function (r) { return r.name; }).join('、') + '。' : '') + (pend.length ? '还有 ' + pend.length + ' 个没兑现：' + pend.map(function (r) { return r.name; }).join('、') + '。' : '都兑现了。');
    const tl = wrapText(g, t, CW - 72), hh = 90 + tl.length * 42;
    card(hh); g.fillStyle = '#151A4F'; g.font = 'bold 36px ' + SANS; g.fillText('心愿单', P + 36, y + 62);
    g.font = '30px ' + SANS; tl.forEach(function (l, k) { g.fillText(l, P + 36, y + 108 + k * 42); });
    y += hh + 30;
  }
  g.fillStyle = '#9AA3E0'; g.font = '26px ' + SANS; g.textAlign = 'center';
  g.fillText('米迪认字 · ' + today() + ' 生成', W0 / 2, y + 30); g.textAlign = 'left';
  y += 60;
  // 裁到实际高度
  const out = document.createElement('canvas'); out.width = W0; out.height = Math.min(cv.height, y);
  out.getContext('2d').drawImage(cv, 0, 0);
  return canvasURL(out);
}
let weekURL = '';
function showWeekImg() {
  weekURL = drawWeekImg();
  if (!weekURL) { toast('这台设备画不了图片，请截图'); return; }
  modal('<h3>这周的周报</h3><div class="imgprev"><img class="weekimg" alt="周报图片" src="' + weekURL + '"></div><p class="small muted">' + saveTip() + '存好后在微信里选这张图发出去。</p>' +
    '<div class="row"><button class="btn go" data-a="weeksave">' + (canSaveImg() ? '保存到相册' : window.AndroidStore ? '知道了' : '下载图片') + '</button><button class="btn ghost" data-a="mclose">关闭</button></div>', true);
}
function weekSave() {
  const r = saveImg(weekURL, '米迪认字周报-' + kidName(S) + '-' + today() + '.png');
  if (r === 'ok') { toast('保存好了：相册 → 米迪认字'); closeModal(); }
  else if (r === 'fail') toast('没保存成功，请截图');
  else if (r === 'old') toast('这台平板的系统太老，存不了相册，请截图');
  else closeModal();
}

/* ---------- 练字纸：A4 竖版田字格，一行一个字 ----------
   每行：第 1 格黑色范字（上面标拼音和笔画数），第 2～4 格灰色描红，后面空格自己写。
   字形用听写的笔画数据（strokes.js，楷体标准字形），没有笔画数据的字用系统楷体字体。 */
const SHEET = { W: 1654, H: 2339, M: 100, cols: 8, rows: 9, gray: 3 };
function sheetSources() {
  const w = weekInfo(), ws = w.ws, we = w.we, wk = [];
  (S.dicts || []).forEach(function (r) { if (r.d >= ws && r.d <= we) Array.from(r.cs || r.wrong || '').forEach(function (c) { if (wk.indexOf(c) < 0) wk.push(c); }); });
  const wrongWeek = w.wl.slice();
  Object.keys(w.cur.wc).forEach(function (c) { if (wrongWeek.indexOf(c) < 0) wrongWeek.push(c); });
  const L = typeof dictLesson === 'function' ? dictLesson() : null;
  return [
    ['wrong', '错字本', typeof dictWrongList === 'function' ? dictWrongList() : []],
    ['dict', '这周听写的字', wk],
    ['week', '这周答错的字', wrongWeek],
    ['lesson', L ? '这一课要会写的字（' + L.name + '）' : '这一课要会写的字', L ? Array.from(lessonWrite(L)) : []]
  ];
}
function sheetChars(k) { const s = sheetSources().filter(function (x) { return x[0] === k; })[0]; return s ? s[2] : []; }
function sheetPanelHTML() {
  const src = sheetSources();
  return '<div class="panel sec sheetp"><h3>练字纸</h3><p class="small muted">把字排成田字格练字纸，一行一个字：第一格是范字，后面三格描红，剩下的自己写。保存到相册后可以打印（A4 纸）。每张 ' + SHEET.rows + ' 个字，字多会分成几张。</p><div class="row wrapr">' +
    src.map(function (x) { return '<button class="btn' + (x[2].length ? '' : ' ghost') + '" data-a="sheetgo" data-k="' + x[0] + '"' + (x[2].length ? '' : ' disabled') + '>' + esc(x[1]) + '（' + x[2].length + '）</button>'; }).join('') + '</div>' +
    '<label class="fld" for="sh-in"><span>或者自己写几个字</span><input id="sh-in" maxlength="60" placeholder="例如：秋季苹果" autocomplete="off"></label><div class="row"><button class="btn ghost" data-a="sheetgo" data-k="own">用这些字做练字纸</button></div></div>';
}
function sheetCell(g, x, y, s) {
  g.save();
  g.strokeStyle = '#D9534F'; g.lineWidth = 3; g.strokeRect(x, y, s, s);
  g.setLineDash([10, 8]); g.lineWidth = 1.6; g.strokeStyle = '#E8A09D';
  g.beginPath(); g.moveTo(x + s / 2, y); g.lineTo(x + s / 2, y + s); g.moveTo(x, y + s / 2); g.lineTo(x + s, y + s / 2); g.stroke();
  g.restore();
}
/* 在 (x,y) 边长 s 的格子里写字：有笔画数据就按 Hanzi Writer 的坐标画（1024 方格，y 轴向上，基线 900） */
function sheetChar(g, c, x, y, s, color) {
  const d = window.MIDI_STROKES && MIDI_STROKES[c];
  g.save(); g.fillStyle = color;
  if (d && typeof Path2D !== 'undefined') {
    const k = s / 1024 * 0.92;
    g.translate(x + s * 0.04, y + s * 0.04); g.scale(k, k); g.transform(1, 0, 0, -1, 0, 900);
    d.strokes.forEach(function (p) { g.fill(new Path2D(p)); });
  } else {
    g.font = Math.round(s * 0.8) + 'px ' + KAI; g.textAlign = 'center'; g.textBaseline = 'middle';
    g.fillText(c, x + s / 2, y + s / 2 + s * 0.04);
  }
  g.restore();
}
function drawSheet(chars, page, pages, title) {
  const W0 = SHEET.W, H0 = SHEET.H, M = SHEET.M, cols = SHEET.cols;
  const cv = document.createElement('canvas'); cv.width = W0; cv.height = H0;
  const g = cv.getContext('2d');
  g.fillStyle = '#fff'; g.fillRect(0, 0, W0, H0);
  g.fillStyle = '#222'; g.textBaseline = 'alphabetic';
  g.font = 'bold 54px ' + SANS; g.textAlign = 'left'; g.fillText('练字纸 · ' + title, M, M + 40);
  g.font = '34px ' + SANS; g.textAlign = 'right'; g.fillStyle = '#555';
  g.fillText(kidName(S) + '　' + today() + (pages > 1 ? '　第 ' + (page + 1) + ' / ' + pages + ' 张' : ''), W0 - M, M + 40);
  g.textAlign = 'left';
  const s = Math.floor((W0 - M * 2) / cols), top = M + 110, rowH = Math.floor((H0 - top - M) / SHEET.rows), py = rowH - s;   // 每行上面留出写拼音的地方
  chars.forEach(function (c, r) {
    const y = top + r * rowH + py;
    const x0 = M + Math.floor((W0 - M * 2 - s * cols) / 2);
    const p = info(c).py, n = strokeN(c);
    g.fillStyle = '#333'; g.font = '30px ' + SANS;
    // 有笔顺数据的字标笔画数；没有数据的字（比如“姓”“校”）不乱写，请家长对照课本
    g.fillText((p || '') + (n ? '　' + n + ' 笔' : '　笔顺看课本'), x0 + 6, y - 14);
    for (let i = 0; i < cols; i++) {
      const x = x0 + i * s;
      sheetCell(g, x, y, s);
      if (i === 0) sheetChar(g, c, x, y, s, '#111');
      else if (i <= SHEET.gray) sheetChar(g, c, x, y, s, '#CFCFCF');
    }
  });
  g.fillStyle = '#999'; g.font = '26px ' + SANS; g.textAlign = 'center';
  g.fillText('米迪认字 · 先看范字，再描三遍，后面自己写', W0 / 2, H0 - M / 2);
  return canvasURL(cv);
}
let sheetURLs = [], sheetTitle = '';
function sheetGo(el) {
  const k = el.getAttribute('data-k');
  let cs = k === 'own' ? hanOnly(($('#sh-in') || {}).value || '') : sheetChars(k);
  if (!cs.length) { toast(k === 'own' ? '先写几个字' : '这里还没有字'); return; }
  cs = cs.slice(0, 45);   // 最多 5 张
  sheetTitle = k === 'own' ? '自己选的字' : (sheetSources().filter(function (x) { return x[0] === k; })[0] || ['', '练字'])[1].replace(/（.*$/, '');
  modal('<h3>练字纸</h3><p class="small muted">正在排版……</p>', true);
  loadStrokes(function () {
    const pages = [];
    for (let i = 0; i < cs.length; i += SHEET.rows) pages.push(cs.slice(i, i + SHEET.rows));
    sheetURLs = pages.map(function (p, i) { return drawSheet(p, i, pages.length, sheetTitle); });
    if (maskEl.hidden) return;
    if (!sheetURLs[0]) { modal('<h3>练字纸</h3><p>这台设备画不了图片。</p><div class="row"><button class="btn go" data-a="mclose">知道了</button></div>', true); return; }
    modal('<h3>练字纸 · ' + esc(sheetTitle) + '</h3><p class="small">' + cs.length + ' 个字：' + esc(cs.join('')) + (pages.length > 1 ? '，共 ' + pages.length + ' 张' : '') + '</p>' +
      '<div class="imgprev sheetprev">' + sheetURLs.map(function (u, i) { return '<img alt="练字纸第 ' + (i + 1) + ' 张" src="' + u + '">'; }).join('') + '</div>' +
      '<p class="small muted">' + saveTip() + '打印时选 A4 纸、“适合页面”。</p>' +
      '<div class="row"><button class="btn go" data-a="sheetsave">' + (canSaveImg() ? '保存到相册' + (pages.length > 1 ? '（' + pages.length + ' 张）' : '') : window.AndroidStore ? '知道了' : '下载图片') + '</button><button class="btn ghost" data-a="mclose">关闭</button></div>', true);
  });
}
function sheetSave() {
  let ok = 0, last = '';
  sheetURLs.forEach(function (u, i) { last = saveImg(u, '米迪认字练字纸-' + kidName(S) + '-' + today() + (sheetURLs.length > 1 ? '-' + (i + 1) : '') + '.png'); if (last === 'ok') ok++; });
  if (last === 'ok' || ok) { toast('保存好了 ' + ok + ' 张：相册 → 米迪认字'); closeModal(); }
  else if (last === 'fail') toast('没保存成功，请截图');
  else if (last === 'old') toast('这台平板的系统太老，存不了相册，请截图');
  else closeModal();
}
