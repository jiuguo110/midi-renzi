/* ========== 游戏引擎：PixiJS（WebGL）画星空、火箭、特效 ==========
   world 画布在网页内容后面：星空、火箭、外星朋友
   fx 画布在网页内容前面：激光、爆炸、飞向计分板的星星、彩带
   没有 WebGL 时自动退回纯网页效果，功能不受影响。 */
const FX = { ok: false };
const RM = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
let WAPP = null, FAPP = null, texDot = null, texSpark = null, texStreak = null;
let starLayer = null, alienLayer = null, wfx = null, fxLayer = null, rocket = null;
let stars = [], wparts = [], parts = [], aliensOn = [], T = 0, warp = 0, warpT = 0, shootIn = 4;
let rMode = 'hide', rAim = 0, rAimT = 0, rJump = 0, rShake = 0, rBoost = 0, blinkT = 3;

function canvasTex(w, h, draw) { const c = document.createElement('canvas'); c.width = w; c.height = h; draw(c.getContext('2d'), w, h); return PIXI.Texture.from(c); }
function engineInit() {
  if (!window.PIXI) return;
  try {
    // 性能：平板是 2 倍屏，按 1 倍分辨率画背景和特效（像素少 4 倍），不开抗锯齿
    const opt = { resizeTo: window, backgroundAlpha: 0, antialias: false, resolution: 1, autoDensity: true, powerPreference: 'high-performance' };
    WAPP = new PIXI.Application(opt);
    FAPP = new PIXI.Application(opt);
  } catch (e) { WAPP = FAPP = null; return; }
  WAPP.view.id = 'world'; FAPP.view.id = 'fx';
  document.body.insertBefore(WAPP.view, document.body.firstChild);
  document.body.appendChild(FAPP.view);
  WAPP.ticker.maxFPS = 30; FAPP.ticker.maxFPS = 60;   // 背景星空慢慢飘，30 帧就够
  document.addEventListener('visibilitychange', function () { if (document.hidden) WAPP.ticker.stop(); else WAPP.ticker.start(); });
  texDot = canvasTex(32, 32, function (g) { const r = g.createRadialGradient(16, 16, 0, 16, 16, 16); r.addColorStop(0, 'rgba(255,255,255,1)'); r.addColorStop(.3, 'rgba(255,255,255,.85)'); r.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = r; g.fillRect(0, 0, 32, 32); });
  texSpark = canvasTex(48, 48, function (g) {
    const r = g.createRadialGradient(24, 24, 0, 24, 24, 24); r.addColorStop(0, 'rgba(255,255,255,.9)'); r.addColorStop(.25, 'rgba(255,255,255,.25)'); r.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = r; g.fillRect(0, 0, 48, 48);
    g.fillStyle = '#fff'; g.beginPath(); g.moveTo(24, 2); g.quadraticCurveTo(27, 21, 46, 24); g.quadraticCurveTo(27, 27, 24, 46); g.quadraticCurveTo(21, 27, 2, 24); g.quadraticCurveTo(21, 21, 24, 2); g.fill();
  });
  texStreak = canvasTex(8, 96, function (g) { const r = g.createLinearGradient(0, 0, 0, 96); r.addColorStop(0, 'rgba(255,255,255,0)'); r.addColorStop(.85, 'rgba(255,255,255,.9)'); r.addColorStop(1, 'rgba(255,255,255,0)'); g.fillStyle = r; g.fillRect(2, 0, 4, 96); });
  starLayer = new PIXI.Container(); alienLayer = new PIXI.Container(); wfx = new PIXI.Container();
  rocket = makeRocket();
  WAPP.stage.addChild(starLayer, alienLayer, wfx, rocket);
  fxLayer = new PIXI.Container(); FAPP.stage.addChild(fxLayer);
  buildStars();
  const t0 = rocketTarget('hide'); rocket.position.set(t0.x, t0.y); rocket.scale.set(t0.s);
  WAPP.ticker.add(worldTick); FAPP.ticker.add(fxTick);
  let rz = 0; window.addEventListener('resize', function () { clearTimeout(rz); rz = setTimeout(buildStars, 120); });
  FX.ok = true;
}
function buildStars() {
  if (!starLayer) return;
  starLayer.removeChildren(); stars = [];
  const W = innerWidth, H = innerHeight, n = clamp(Math.round(W * H / 9000), 50, RM ? 60 : 110);
  const tints = [0xFFFFFF, 0xCFE3FF, 0xFFE9B0, 0xFFD0E8];
  for (let i = 0; i < n; i++) {
    const layer = i % 3, s = new PIXI.Sprite(texDot);
    s.anchor.set(.5); s.x = Math.random() * W; s.y = Math.random() * H;
    s.bs = [0.16, 0.26, 0.4][layer] * (0.7 + Math.random() * 0.6); s.sp = [0.12, 0.3, 0.65][layer];
    s.ba = [0.45, 0.7, 0.95][layer]; s.f = 0.6 + Math.random() * 2; s.ph = Math.random() * 6.28;
    s.tint = tints[Math.floor(Math.random() * tints.length)]; s.blendMode = PIXI.BLEND_MODES.ADD;
    s.scale.set(s.bs); starLayer.addChild(s); stars.push(s);
  }
}
/* 火箭：窗口里坐着米迪，支持切换宝箱开出的火箭涂装 */
function drawRocketHull(g, pid) {
  const p = paintCfg(pid);
  g.clear();
  g.beginFill(p.hex); g.drawPolygon([-20, 16, -46, 50, -44, 68, -16, 48]); g.drawPolygon([20, 16, 46, 50, 44, 68, 16, 48]); g.endFill();
  g.beginFill(0xF4F6FF); g.drawEllipse(0, 4, 26, 58); g.endFill();
  g.beginFill(0xC6CEF2, .8); g.drawEllipse(14, 8, 8, 44); g.endFill();
  g.beginFill(p.hex); g.moveTo(-21, -30); g.bezierCurveTo(-19, -46, -8, -58, 0, -60); g.bezierCurveTo(8, -58, 19, -46, 21, -30); g.quadraticCurveTo(0, -37, -21, -30); g.endFill();
  g.beginFill(0xFFB830); g.drawRoundedRect(-24, 30, 48, 7, 3.5); g.endFill();
  g.beginFill(0x6C75B8); g.drawRoundedRect(-13, 58, 26, 9, 4); g.endFill();
  g.beginFill(p.dhex); g.drawRoundedRect(-3.5, 34, 7, 32, 3.5); g.endFill();
  g.lineStyle(5, 0x9AA6E0); g.beginFill(0x6FE3C4); g.drawCircle(0, -6, 15); g.endFill(); g.lineStyle(0);
  g.beginFill(0xFF8FB1, .8); g.drawEllipse(-9, 0, 2.8, 1.7); g.drawEllipse(9, 0, 2.8, 1.7); g.endFill();
  g.lineStyle(1.8, 0x1B1F3B); g.moveTo(-3.2, 1.5); g.quadraticCurveTo(0, 4.5, 3.2, 1.5); g.lineStyle(0);
  g.beginFill(0xFFFFFF, .55); g.drawEllipse(-6, -14, 4.5, 2.6); g.endFill();
}
function makeRocket() {
  const c = new PIXI.Container();
  const flame = new PIXI.Graphics(); c.addChild(flame);
  const g = new PIXI.Graphics();
  const pid = (S && S.paint) || '';
  drawRocketHull(g, pid);
  c.addChild(g);
  const eyes = new PIXI.Graphics();
  eyes.beginFill(0x1B1F3B); eyes.drawEllipse(-5, 0, 2.8, 3.8); eyes.drawEllipse(5, 0, 2.8, 3.8); eyes.endFill();
  eyes.beginFill(0xFFFFFF); eyes.drawCircle(-4, -1.6, 1.1); eyes.drawCircle(6, -1.6, 1.1); eyes.endFill();
  eyes.position.set(0, -6); c.addChild(eyes);
  c.flame = flame; c.eyes = eyes; c.hull = g; c.paintId = pid;
  return c;
}
function rocketPaint() {
  if (!rocket || !rocket.hull) return;
  const pid = (S && S.paint) || '';
  if (rocket.paintId !== pid) { drawRocketHull(rocket.hull, pid); rocket.paintId = pid; }
}
function drawFlame(f, p) {
  f.clear();
  const L = (22 + Math.random() * 10) * p;
  f.beginFill(0xFF7A3D, .95); f.moveTo(-11, 64); f.quadraticCurveTo(-9, 64 + L * .6, 0, 64 + L); f.quadraticCurveTo(9, 64 + L * .6, 11, 64); f.closePath(); f.endFill();
  f.beginFill(0xFFE07A, .95); f.moveTo(-6, 64); f.quadraticCurveTo(-4, 64 + L * .4, 0, 64 + L * .62); f.quadraticCurveTo(4, 64 + L * .4, 6, 64); f.closePath(); f.endFill();
}
function rocketTarget(m) {
  const W = innerWidth, H = innerHeight, s = clamp(Math.min(W, H) / 720, .55, 1.15);
  if (m === 'home') return { x: W - 66 * s, y: H - 96 * s, s: s * .85 };
  if (m === 'session' || m === 'done') return { x: W - 64 * s, y: H - 86 * s, s: s * .72 };
  if (m === 'launch') return { x: W / 2, y: -260, s: s * 1.1 };
  if (m === 'center') return { x: W / 2, y: H * .62, s: s * 1.2 };
  return { x: W / 2, y: H + 260, s: s };
}
function rocketMode(m) { rMode = m; }
function rocketNose() { return rocket ? rocket.toGlobal(new PIXI.Point(0, -60)) : { x: innerWidth / 2, y: innerHeight }; }
function worldTick() {
  const dm = WAPP.ticker.deltaMS, d = Math.min(dm / 16.67, 3); T += dm / 1000;
  warp += (warpT - warp) * Math.min(1, .07 * d);
  const W = innerWidth, H = innerHeight, wf = RM ? 0 : warp;
  for (let i = 0; i < stars.length; i++) {
    const s = stars[i];
    s.y += s.sp * (1 + wf * 22) * d;
    if (s.y > H + 30) { s.y = -30; s.x = Math.random() * W; }
    s.scale.x = s.bs; s.scale.y = s.bs * (1 + wf * 9);
    s.alpha = s.ba * (.62 + .38 * Math.sin(T * s.f + s.ph));
  }
  shootIn -= dm / 1000;
  if (shootIn <= 0 && !RM) {
    shootIn = 5 + Math.random() * 6;
    const p = new PIXI.Sprite(texStreak); p.anchor.set(.5, 1); p.x = Math.random() * W * .8 + W * .2; p.y = -20; p.rotation = .9; p.scale.set(.7, 1.4); p.alpha = .9; p.blendMode = PIXI.BLEND_MODES.ADD;
    p.vx = -7; p.vy = 6; p.life = 1; p.decay = .012; wfx.addChild(p); wparts.push(p);
  }
  // 火箭
  if (rocket) {
    const t = rocketTarget(rMode), k = Math.min(1, (rMode === 'launch' ? .05 : .08) * d);
    rocket.x += (t.x - rocket.x) * k; rocket.y += (t.y + Math.sin(T * 2.2) * 6 - rJump * 26 - rocket.y) * k * 1.5;
    rocket.scale.set(rocket.scale.x + (t.s - rocket.scale.x) * k);
    rJump = Math.max(0, rJump - .05 * d);
    rAimT = Math.max(0, rAimT - dm / 1000); if (rAimT <= 0) rAim *= .9;
    rocket.rotation += (rAim + (rShake > 0 ? Math.sin(T * 60) * .12 * rShake : 0) + Math.sin(T * 1.3) * .03 - rocket.rotation) * Math.min(1, .25 * d);
    rShake = Math.max(0, rShake - .04 * d);
    rBoost += ((rMode === 'launch' ? 2.2 : 1) + warp * 1.5 - rBoost) * .1;
    drawFlame(rocket.flame, rBoost);
    blinkT -= dm / 1000; rocket.eyes.scale.y = blinkT < .12 ? .15 : 1; if (blinkT < 0) blinkT = 2.5 + Math.random() * 3;
    if (Math.random() < .5 * d && rocket.y < H + 100) {
      const n = rocket.toGlobal(new PIXI.Point((Math.random() - .5) * 14, 70));
      const p = new PIXI.Sprite(texDot); p.anchor.set(.5); p.position.set(n.x, n.y); p.tint = Math.random() < .5 ? 0xFF9A4D : 0xFFD54A; p.blendMode = PIXI.BLEND_MODES.ADD;
      const a = rocket.rotation + Math.PI / 2 + (Math.random() - .5) * .5, v = 2 + Math.random() * 2;
      p.vx = Math.cos(a) * v; p.vy = Math.sin(a) * v; p.life = 1; p.decay = .05; p.s0 = .35 * rocket.scale.x; p.scale.set(p.s0);
      wfx.addChild(p); wparts.push(p);
    }
  }
  for (let i = wparts.length - 1; i >= 0; i--) {
    const p = wparts[i]; p.x += p.vx * d; p.y += p.vy * d; p.life -= p.decay * d; p.alpha = Math.max(0, p.life);
    if (p.s0) p.scale.set(p.s0 * (.3 + .7 * p.life));
    if (p.life <= 0) { p.destroy(); wparts.splice(i, 1); }
  }
  for (let i = 0; i < aliensOn.length; i++) {
    const a = aliensOn[i];
    a.x = a.cx * W + Math.sin(T * a.fx + a.ph) * a.ax; a.y = a.cy * H + Math.sin(T * a.fy + a.ph * 2) * a.ay;
    a.rotation = Math.sin(T * 1.5 + a.ph) * .15;
  }
}
/* 外星朋友在基地附近飞 */
const ALIEN_SPOTS = [[.08, .55], [.9, .35], [.12, .85], [.85, .72], [.5, .12], [.3, .35], [.7, .2], [.2, .15], [.62, .9]];
function showAliens(on) {
  if (!alienLayer) return;
  alienLayer.removeChildren(); aliensOn = [];
  if (!on) return;
  visitorsFor(S.stars).forEach(function (a, i) {
    const svg = alienSVG(ALIENS.indexOf(a), 160);
    const sp = new PIXI.Sprite(PIXI.Texture.from('data:image/svg+xml;charset=utf8,' + encodeURIComponent(svg)));
    sp.anchor.set(.5); sp.width = sp.height = 1; sp.alpha = .92;
    const sz = clamp(Math.min(innerWidth, innerHeight) / 9, 46, 82);
    sp.texture.baseTexture.on('loaded', function () { sp.width = sp.height = sz; });
    if (sp.texture.baseTexture.valid) sp.width = sp.height = sz;
    const spot = ALIEN_SPOTS[i % ALIEN_SPOTS.length];
    sp.cx = spot[0]; sp.cy = spot[1]; sp.ax = 18 + Math.random() * 24; sp.ay = 12 + Math.random() * 18; sp.fx = .3 + Math.random() * .4; sp.fy = .4 + Math.random() * .5; sp.ph = Math.random() * 6.28;
    alienLayer.addChild(sp); aliensOn.push(sp);
  });
}
function engineScene(name) {
  if (!FX.ok) return;
  rocketPaint();
  rocketMode(name === 'home' ? 'hide' : name === 'session' ? 'session' : name === 'done' ? 'done' : 'hide');
  showAliens(name === 'home' || name === 'done' || name === 'map' || name === 'badges');
}

/* ---------- 前景特效 ---------- */
function fxWake() { if (FAPP && !FAPP.ticker.started) FAPP.ticker.start(); }
function spark(x, y, vx, vy, tint, sc, decay, tex) {
  const p = new PIXI.Sprite(tex || texSpark); p.anchor.set(.5); p.position.set(x, y); p.tint = tint; p.blendMode = PIXI.BLEND_MODES.ADD;
  p.vx = vx; p.vy = vy; p.life = 1; p.decay = decay; p.s0 = sc; p.scale.set(sc); p.spin = (Math.random() - .5) * .3; p.drag = .94; p.g = 0;
  fxLayer.addChild(p); parts.push(p); return p;
}
function fxPoint(el) { const r = el.getBoundingClientRect(); return { x: r.left + r.width / 2, y: r.top + r.height / 2 }; }
const BURST = [0xFFD54A, 0xFF8A4C, 0x45E3B5, 0x5AD8FF, 0xFF5F8F, 0xFFFFFF];
function fxBoom(x, y, big) {
  if (!FX.ok) return; fxWake();
  const n = RM ? 10 : (big ? 46 : 30);
  for (let i = 0; i < n; i++) { const a = Math.random() * 6.28, v = (big ? 4 : 3) + Math.random() * 6; spark(x, y, Math.cos(a) * v, Math.sin(a) * v, BURST[i % BURST.length], .35 + Math.random() * .5, .018 + Math.random() * .02); }
  for (let i = 0; i < 10; i++) { const a = Math.random() * 6.28, v = 1 + Math.random() * 3; const p = spark(x, y, Math.cos(a) * v, Math.sin(a) * v, 0x9AA0C8, .5 + Math.random() * .4, .02, texDot); p.blendMode = PIXI.BLEND_MODES.NORMAL; p.alpha = .7; }
  const ring = new PIXI.Graphics(); ring.position.set(x, y); ring.life = 1; ring.decay = .045; ring.ring = 1; fxLayer.addChild(ring); parts.push(ring);
}
function fxLaser(x, y, cb) {
  if (!FX.ok) { if (cb) cb(); return; }
  fxWake();
  const n = rocketNose();
  rAim = clamp(Math.atan2(x - rocket.x, rocket.y - y), -.8, .8); rAimT = .5;
  const g = new PIXI.Graphics();
  g.lineStyle(14, 0x5AD8FF, .35); g.moveTo(n.x, n.y); g.lineTo(x, y);
  g.lineStyle(6, 0x9FF0FF, .9); g.moveTo(n.x, n.y); g.lineTo(x, y);
  g.lineStyle(2, 0xFFFFFF, 1); g.moveTo(n.x, n.y); g.lineTo(x, y);
  g.life = 1; g.decay = .09; g.laser = 1; fxLayer.addChild(g); parts.push(g);
  setTimeout(function () { if (cb) cb(); }, 110);
}
function fxStarsTo(x, y, el, n, cb) {
  if (!FX.ok || !el) { if (cb) cb(); return; }
  fxWake();
  const t = fxPoint(el);
  for (let i = 0; i < n; i++) {
    const p = spark(x, y, 0, 0, 0xFFD54A, .55, 0);
    p.fly = { x0: x + (Math.random() - .5) * 40, y0: y + (Math.random() - .5) * 40, cx: (x + t.x) / 2 + (Math.random() - .5) * 200, cy: Math.min(y, t.y) - 80 - Math.random() * 100, x1: t.x, y1: t.y, t: -i * .12, cb: i === n - 1 ? cb : null };
  }
}
function fxConfetti() {
  if (!FX.ok || RM) return; fxWake();
  const W = innerWidth;
  for (let i = 0; i < 90; i++) {
    const p = spark(Math.random() * W, -20 - Math.random() * innerHeight * .5, (Math.random() - .5) * 2, 2 + Math.random() * 3, BURST[i % BURST.length], .35 + Math.random() * .35, .004, texSpark);
    p.g = .04; p.drag = .995; p.blendMode = PIXI.BLEND_MODES.NORMAL;
  }
}
function fxWarp(ms, k) { warpT = k; setTimeout(function () { warpT = 0; }, ms); }
function rocketHappy() { rJump = 1; }
function rocketSad() { rShake = 1; }
function fxTick() {
  const d = Math.min(FAPP.ticker.deltaMS / 16.67, 3);
  for (let i = parts.length - 1; i >= 0; i--) {
    const p = parts[i];
    if (p.fly) {
      const f = p.fly; f.t += .028 * d;
      if (f.t < 0) { p.alpha = 0; continue; }
      const t = Math.min(1, f.t), u = 1 - t;
      p.x = u * u * f.x0 + 2 * u * t * f.cx + t * t * f.x1; p.y = u * u * f.y0 + 2 * u * t * f.cy + t * t * f.y1;
      p.alpha = 1; p.rotation += .2 * d; p.scale.set(.55 - .25 * t);
      if (t >= 1) { if (f.cb) f.cb(); sfx('star'); p.destroy(); parts.splice(i, 1); }
      continue;
    }
    p.life -= p.decay * d;
    if (p.ring) { const r = (1 - p.life) * 110; p.clear(); p.lineStyle(4 * p.life + 1, 0xFFFFFF, p.life * .8); p.drawCircle(0, 0, r); }
    else if (p.laser) { p.alpha = p.life; }
    else {
      p.vx *= Math.pow(p.drag, d); p.vy = p.vy * Math.pow(p.drag, d) + p.g * d;
      p.x += p.vx * d; p.y += p.vy * d; p.rotation += p.spin * d;
      p.alpha = Math.max(0, Math.min(1, p.life * 1.4)); p.scale.set(p.s0 * (.35 + .65 * p.life));
      if (p.y > innerHeight + 40) p.life = 0;
    }
    if (p.life <= 0) { p.destroy(); parts.splice(i, 1); }
  }
  if (!parts.length) { FAPP.render(); FAPP.ticker.stop(); }
}

/* ---------- 音效（现场合成，不需要声音文件） ---------- */
let actx = null, noiseBuf = null;
function ac() { try { actx = actx || new (window.AudioContext || window.webkitAudioContext)(); if (actx.state === 'suspended') actx.resume(); } catch (e) { actx = null; } return actx; }
function tone(f0, f1, dur, type, vol, delay) {
  const a = ac(); if (!a) return;
  const t = a.currentTime + (delay || 0), o = a.createOscillator(), g = a.createGain();
  o.type = type || 'sine'; o.frequency.setValueAtTime(f0, t); if (f1) o.frequency.exponentialRampToValueAtTime(f1, t + dur);
  g.gain.setValueAtTime(.0001, t); g.gain.exponentialRampToValueAtTime(vol || .2, t + .015); g.gain.exponentialRampToValueAtTime(.0001, t + dur);
  o.connect(g); g.connect(a.destination); o.start(t); o.stop(t + dur + .05);
}
function noise(dur, f0, f1, vol, delay) {
  const a = ac(); if (!a) return;
  if (!noiseBuf) { noiseBuf = a.createBuffer(1, Math.floor(a.sampleRate * 1.8), a.sampleRate); const dd = noiseBuf.getChannelData(0); for (let i = 0; i < dd.length; i++) dd[i] = Math.random() * 2 - 1; }
  const t = a.currentTime + (delay || 0), s = a.createBufferSource(), f = a.createBiquadFilter(), g = a.createGain();
  s.buffer = noiseBuf; f.type = 'lowpass'; f.frequency.setValueAtTime(f0, t); f.frequency.exponentialRampToValueAtTime(f1, t + dur);
  g.gain.setValueAtTime(vol, t); g.gain.exponentialRampToValueAtTime(.0001, t + dur);
  s.connect(f); f.connect(g); g.connect(a.destination); s.start(t); s.stop(t + dur);
}
function sfx(k) {
  if (!S || !S.settings.sfx) return;
  if (k === 'laser') tone(1500, 160, .2, 'square', .07);
  else if (k === 'boom') { noise(.5, 2000, 70, .32); tone(130, 40, .35, 'sine', .25); }
  else if (k === 'ok') { tone(880, 0, .12, 'sine', .16); tone(1320, 0, .2, 'sine', .14, .1); }
  else if (k === 'no') tone(250, 170, .25, 'triangle', .14);
  else if (k === 'star') tone(1700, 2400, .08, 'sine', .06);
  else if (k === 'combo') [880, 1108, 1320, 1760].forEach(function (f, i) { tone(f, 0, .12, 'triangle', .1, i * .07); });
  else if (k === 'beep') tone(660, 0, .14, 'square', .07);
  else if (k === 'go') tone(990, 0, .35, 'square', .08);
  else if (k === 'launch') { noise(1.8, 180, 3000, .22); tone(80, 300, 1.6, 'sawtooth', .05); }
  else if (k === 'warp') tone(220, 1400, .45, 'sine', .06);
  else if (k === 'win') [523, 659, 784, 1047, 1319].forEach(function (f, i) { tone(f, 0, .3, 'triangle', .12, i * .1); });
  else if (k === 'click') tone(520, 0, .05, 'sine', .05);
}
