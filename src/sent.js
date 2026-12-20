/* ========== 每课一两句短句 ==========
   每天航线“读一读”这一站的最后，用今天新学的字读一句话（内容在 sentences.js，tools/build_sentences.py 生成，现在有一年级上下册）。
   今天的新字标黄色，没学过的字头上有拼音。有语音识别就读给米迪听，听对六成就算读好；没有就读完点“读好了”。读句子不算对错。 */
/* 挑句子：至少要有一个今天的新字；没学过的字（今天的新字不算）不能超过一半，不然满句拼音，孩子读不了。
   含新字多的优先，一样多就挑没学过的字少的。一句都不合适就不出（plan 也就不让出复习题的位置）。 */
function sentFor(nw) {
  if (typeof SENTENCES === 'undefined' || !nw || !nw.length) return null;
  let best = null;
  const seen = {};
  nw.forEach(function (c) {
    const x = CH[c], L = x && LESSONS[x.lesson]; if (!L || L.custom) return;
    (SENTENCES[L.book + '|' + L.name] || []).forEach(function (line) {
      if (seen[line]) return; seen[line] = 1;
      const n = nw.filter(function (z) { return line.indexOf(z) >= 0; }).length;
      const han = Array.from(line).filter(isHan), unk = han.filter(function (z) { return !(lv(z) > 0) && nw.indexOf(z) < 0; }).length;
      if (n < 1 || unk * 2 > han.length) return;
      if (!best || n > best.n || (n === best.n && unk < best.unk)) best = { line: line, n: n, unk: unk };
    });
  });
  return best ? { k: 'sent', line: best.line, nw: nw.slice() } : null;
}
function sentCells(st) {
  let hi = 0;
  return Array.from(st.line).map(function (ch) {
    if (!isHan(ch)) return '<span class="sp">' + esc(ch) + '</span>';
    const i = hi++, isNew = st.nw.indexOf(ch) >= 0, known = lv(ch) > 0 || isNew, gold = st.gold && st.gold[i];
    return '<span class="sc' + (gold ? ' gold' : '') + (isNew ? ' nwc' : '') + (known ? '' : ' unk') + '"><small>' + (known ? '' : esc(info(ch).py)) + '</small><b>' + esc(ch) + '</b></span>';
  }).join('');
}
function showSentStep(st, msg) {
  rocketMode('hide');
  const asr = asrOn();
  if (st.tries == null) st.tries = 0;
  const body = '<div class="sentw"><p class="dtag">' + ICO.starW + '用今天学的字，读一句话</p><div class="stpage sentp"><div class="stl now"><span class="stx">' + sentCells(st) + '</span></div></div>' +
    '<p class="stleg"><span><i class="n"></i>今天学的字</span>' + (st.line.split('').some(function (c) { return isHan(c) && !(lv(c) > 0) && st.nw.indexOf(c) < 0; }) ? '<span><i class="u"></i>没学过，看拼音</span>' : '') + '</p><p class="asr" id="asrmsg">' + (msg || '') + '</p></div>';
  const say = st.listening ? '米迪在听……' : asr ? '用今天学的字读一句话！<br><small>按麦克风读给我听</small>' : '读给爸爸妈妈听！<br><small>读完点“读好了”</small>';
  const foot = '<div class="stbtns"><button class="stear" data-a="sntsay" aria-label="听米迪读一遍">' + EAR_SVG + '</button>' +
    (asr ? '<button class="stmic' + (st.listening ? ' on' : '') + '" data-a="sntmic" aria-label="读给米迪听"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="2.5" width="7" height="12" rx="3.5" fill="#fff"/><path d="M5 11a7 7 0 0014 0M12 18v3.5" stroke="#fff" stroke-width="2.2" fill="none" stroke-linecap="round"/></svg></button>' : '') +
    (!asr || st.tries >= 1 ? '<button class="stok" data-a="sntok"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg><span>读好了</span></button>' : '') + '</div>';
  app.innerHTML = '<div class="s2">' + hud() + '<main class="s2main k-sent">' + body + '</main><footer class="s2foot">' + buddy(say, msg ? '' : (asr ? '用今天学的字，读一句话。按麦克风，读给米迪听。' : '用今天学的字，读一句话，读给爸爸妈妈听。')) + foot + '</footer></div>';
  if (!msg) later(function () { speak(session.say); }, 400);
}
function sentDone(st, praise) {
  if (st.done) return; st.done = true;
  const g = giveStars(1, false);
  sfx('ok'); speak(praise || pick(VOICE_PRAISE));
  S.stat.sents = (S.stat.sents || 0) + 1; save(); updHud();
  const h = $('.sentp'); if (h) { const p = fxPoint(h); fxBoom(p.x, p.y, true); if (g) fxStarsTo(p.x, p.y, $('#scount'), 2, bumpStars); }
  buddyMood('joy', '读得真好！');
  later(next, 1500);
}
function sentMic() {
  const st = cur(); if (!st || st.k !== 'sent' || st.listening || st.done) return;
  st.listening = true; showSentStep(st, '米迪在听，读完停一下……');
  asrStart(function (ev) {
    const s2 = cur(); if (s2 !== st) return;
    if (ev.state === 'listening' || ev.state === 'processing') return;
    st.listening = false;
    if (ev.state === 'error') { st.tries++; showSentStep(st, asrErrText(ev.err)); return; }
    const m = storyMatch(st.line, ev.texts || []);
    st.gold = m.gold;
    if (m.ratio >= 0.6) { showSentStep(st, '读得真好！'); sentDone(st); }
    else if (++st.tries >= 2) { showSentStep(st, '读得很认真！'); sentDone(st, '读得很认真！'); }
    else { showSentStep(st, '米迪没听清，听米迪读一遍，再读一次吧。'); speak('米迪没听清。听我读一遍：' + st.line + '你再读一次吧。'); }
  });
}
