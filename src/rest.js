/* ========== 使用时长和休息提醒 ==========
   家长设“每次最多用几分钟”（默认 20 分钟，可以关）。孩子在孩子的画面里（不算家长区）用满时间，
   米迪就请孩子休息（默认 10 分钟）：做题时等这一题做完、读故事时等这一句读完，再盖上休息画面，不打断正在做的事。
   休息完点“继续”，接着刚才的地方做；大人答一道乘法题可以提前结束休息。
   关掉应用、放下平板超过休息时长，也算休息过了，重新计时。
   还差一分钟时米迪会说出来（做题时等这一题做完再说，不和题目的读音抢）。
   晚上几点以后不能用（S.settings.nightAt，从午夜算起的分钟，0 = 不限）：到点盖上“该睡觉啦”，一直到早上 6 点；
   大人答对乘法题可以让孩子今晚再用（S.nightOK 记下是哪一晚）。
   存档：S.useAcc 这一次用了几秒，S.useAt 上次计时的时间，S.restUntil 休息到什么时候（毫秒，0 表示没在休息）。 */
const REST = { on: false, cont: null, iv: 0, last: 0, warned: false, warnSay: false, mode: 'rest' };
const WARN_TXT = '再玩一分钟，就要休息啦';
function nightAt() { const v = S && S.settings ? S.settings.nightAt : undefined; return v == null ? 0 : +v; }
/* 现在是哪一晚：午夜到早上 6 点算前一天晚上 */
function nightKey() { const d = new Date(), t = d.getHours() * 60 + d.getMinutes(); return t < 360 ? addDays(today(), -1) : today(); }
function nightDue() {
  if (!S || !S.onboarded) return false;
  const m = nightAt(); if (!m) return false;
  const d = new Date(), t = d.getHours() * 60 + d.getMinutes();
  return (t >= m || t < 360) && S.nightOK !== nightKey();
}
function useMax() { const v = S && S.settings ? S.settings.useMax : undefined; return v == null ? 20 : +v; }
function restMin() { const v = S && S.settings ? S.settings.restMin : undefined; return v == null ? 10 : +v; }
function restDue() {
  if (!S || !S.onboarded) return false;
  if (S.restUntil && Date.now() < S.restUntil) return true;
  return useMax() > 0 && (S.useAcc || 0) >= useMax() * 60;
}
/* 在这一步之前，该休息了就先盖上休息画面，休息完再 cont()。返回 true 表示已经拦下 */
function restGate(cont) {
  if (REST.on) { REST.cont = cont || REST.cont; return true; }
  if (nightDue()) { showRest(cont, 'night'); return true; }
  if (restDue()) { showRest(cont); return true; }
  // 做题时到了“还差一分钟”：在两题之间说出来，说完再出下一题
  if (REST.warnSay) { REST.warnSay = false; speak(WARN_TXT); later(function () { if (!REST.on) cont(); }, 2600); return true; }
  return false;
}
function useTick() {
  const now = Date.now(), gap = REST.last ? (now - REST.last) / 1000 : 0; REST.last = now;
  if (!S) return;
  if (REST.on) { if (REST.mode === 'night' && !nightDue()) endRest(); return; }
  if (S.useAt && now - S.useAt >= restMin() * 60000) { S.useAcc = 0; REST.warned = false; }   // 离开得够久，算休息过了
  if (S.restUntil && now >= S.restUntil) S.restUntil = 0;
  // 只算孩子的画面；切到后台、锁屏时定时器会停，两次计时隔太久就不算
  if (document.hidden || screen === 'parent' || screen === 'welcome' || gap <= 0 || gap > 20) return;
  S.useAcc = (S.useAcc || 0) + gap; S.useAt = now;
  const mx = useMax() * 60;
  if (mx > 0 && !REST.warned && S.useAcc >= mx - 60 && S.useAcc < mx) {
    REST.warned = true; toast(WARN_TXT, 5000);
    if (['session', 'story', 'wgame'].indexOf(screen) >= 0) REST.warnSay = true; else speak(WARN_TXT);
  }
  // 不在做题、不在读故事的画面（首页、星空、奖章……）：到点直接休息，休息完回首页
  const free = ['session', 'story', 'wgame'].indexOf(screen) < 0;
  if (free && nightDue()) showRest(showHome, 'night');
  else if (free && restDue()) showRest(showHome);
}
function restLeft() { return Math.max(0, Math.ceil(((S.restUntil || 0) - Date.now()) / 1000)); }
function mmss(t) { return Math.floor(t / 60) + ':' + pad(t % 60); }
function showRest(cont, mode) {
  if (REST.on) return;
  REST.on = true; REST.cont = cont || null; REST.warned = false; REST.warnSay = false; REST.mode = mode || 'rest';
  const tt = $('#toast'); if (tt) tt.classList.remove('on');
  clearTimers();
  if (REST.mode === 'night') { restOverlay(); restRender(); speak('现在是睡觉时间啦，米迪也要睡觉了。明天再来玩吧！'); return; }
  if (!S.restUntil || Date.now() >= S.restUntil) S.restUntil = Date.now() + restMin() * 60000;
  S.useAcc = 0; save();
  restOverlay();
  restRender();
  const mins = Math.max(1, Math.round(restLeft() / 60));
  speak('玩了好一会儿啦！眼睛累了，我们休息 ' + mins + ' 分钟。站起来动一动，看看窗外远处。');
  clearInterval(REST.iv);
  REST.iv = setInterval(function () { if (!REST.on) return clearInterval(REST.iv); const left = restLeft(), el = $('#restt'); if (el) el.textContent = mmss(left); if (left <= 0) { clearInterval(REST.iv); restRender(); speak('休息好啦！我们继续吧。'); } }, 1000);
}
function restOverlay() {
  let ov = $('#restov');
  if (!ov) { ov = document.createElement('div'); ov.id = 'restov'; ov.className = 'restov'; document.body.appendChild(ov); }
}
function restRender() {
  const ov = $('#restov'); if (!ov) return;
  if (REST.mode === 'night') {
    ov.innerHTML = '<div class="restbox"><div class="restmidi zz">' + wearHat(mascotSVG('happy')) + '<span class="zzz" aria-hidden="true">Z<i>z</i><b>z</b></span></div>' +
      '<h2>该睡觉啦</h2><p>现在是睡觉时间，米迪也要睡觉了。<br>明天再来玩吧！</p>' +
      '<button class="btn ghost sm restkey" data-a="restkey">大人允许今晚再用一会儿</button></div>';
    return;
  }
  const left = restLeft(), done = left <= 0;
  ov.innerHTML = '<div class="restbox">' + '<div class="restmidi' + (done ? '' : ' zz') + '">' + wearHat(mascotSVG(done ? 'joy' : 'happy')) + (done ? '' : '<span class="zzz" aria-hidden="true">Z<i>z</i><b>z</b></span>') + '</div>' +
    (done ? '<h2>休息好啦！</h2><p>眼睛舒服多了，我们继续吧。</p><button class="gobtn restgo" data-a="restgo">' + ICO.play + '<span>继续</span></button>'
      : '<h2>休息一下吧</h2><p>玩了好一会儿啦！站起来动一动，<br>看看窗外远处的树和天空。</p><div class="restt" id="restt" aria-label="还要休息">' + mmss(left) + '</div>' +
      '<button class="btn ghost sm restkey" data-a="restkey">大人提前结束休息</button>') + '</div>';
}
function endRest() {
  clearInterval(REST.iv); REST.on = false;
  if (REST.mode === 'night') { REST.mode = 'rest'; if (nightDue()) S.nightOK = nightKey(); save(); }   // 大人允许了：今晚不再拦
  else { S.restUntil = 0; S.useAcc = 0; S.useAt = Date.now(); save(); }
  const ov = $('#restov'); if (ov) ov.parentNode.removeChild(ov);
  const c = REST.cont; REST.cont = null;
  if (c) c(); else showHome();
}
setInterval(useTick, 5000);

/* ========== 累了就停 ==========
   孩子连着答错、或者题刚出来就乱点答错，多半是累了或者烦了。这时米迪说“我们休息一下吧”，提前结束这一次（做完的都保存了），
   不硬做。只看打陨石、读一读这类认字题；识字量测试、摸底、听写不管。家长可以在设置里关掉。
   判断：最近 5 题里错 4 题，或者连错 3 题，或者最近 5 题里有 3 题是题目出来不到 1.5 秒就点错的。一次航线最多提醒一次。 */
const TIRED_MODES = ['daily', 'free', 'rescue', 'extra', 'test'];
function tiredNote(ok) {
  if (!session || S.settings.tired === false || TIRED_MODES.indexOf(session.mode) < 0) return;
  const R = session.recent || (session.recent = []);
  R.push({ ok: ok, fast: !ok && session.shownAt && Date.now() - session.shownAt < 1500 });
  if (R.length > 5) R.shift();
  if (session.tiredAsked) return;
  const wrong = R.filter(function (x) { return !x.ok; }).length, fast = R.filter(function (x) { return x.fast; }).length;
  const run3 = R.length >= 3 && R.slice(-3).every(function (x) { return !x.ok; });
  if ((R.length >= 5 && wrong >= 4) || run3 || fast >= 3) session.tired = true;
}
/* next() 里：该停了，就在这一题的画面上让米迪说“休息一下吧”，过几秒回到首页（不加新画面）。做完的都已经保存。 */
let tiredHome = false;
function tiredGate() {
  if (!session) return false;
  if (session.ending) return true;
  if (!session.tired || session.tiredAsked) return false;
  if (session.i >= session.steps.length - 2) return false;   // 只剩一两题，做完就好
  session.tiredAsked = true; session.tired = false; session.ending = true;
  logAdd({ tr: 1 }); save();
  const say = '米迪有点累了，你是不是也累了？我们休息一下吧，做完的都记住了，等会儿再来。';
  buddyMood('happy', '我们休息一下吧！<br><small>做完的都记住啦</small>');
  $$('.opt,.nextb,[data-a]').forEach(function (b) { if (!b.closest('.s2top') && !b.closest('.hud')) b.disabled = true; });
  speak(say);
  later(function () { tiredHome = true; quitSession(); }, 4500);
  return true;
}
