/* ========== 美术：米迪、外星朋友、勋章、星球（全部是矢量图） ========== */
let svgUid = 0;

/* 米迪：米迪星来的小宇航员。mood: happy / joy / wow / sad */
function mascotSVG(mood, cls) {
  const u = 'm' + (++svgUid);
  mood = mood || 'happy';
  const eyes = mood === 'joy'
    ? '<path d="M70 104q8-11 16 0M114 104q8-11 16 0" stroke="#1B1F3B" stroke-width="5.5" fill="none" stroke-linecap="round"/>'
    : mood === 'sad'
      ? '<g class="eyes"><ellipse cx="78" cy="106" rx="8" ry="10" fill="#1B1F3B"/><ellipse cx="122" cy="106" rx="8" ry="10" fill="#1B1F3B"/><circle cx="81" cy="102" r="3" fill="#fff"/><circle cx="125" cy="102" r="3" fill="#fff"/><path d="M66 90l17 6M134 90l-17 6" stroke="#1B1F3B" stroke-width="3.5" stroke-linecap="round"/></g>'
      : '<g class="eyes"><ellipse cx="78" cy="102" rx="9" ry="12" fill="#1B1F3B"/><ellipse cx="122" cy="102" rx="9" ry="12" fill="#1B1F3B"/><circle cx="81.5" cy="97" r="3.8" fill="#fff"/><circle cx="125.5" cy="97" r="3.8" fill="#fff"/><circle cx="75.5" cy="108" r="1.7" fill="#fff" opacity=".7"/><circle cx="119.5" cy="108" r="1.7" fill="#fff" opacity=".7"/></g>';
  const mouth = mood === 'wow'
    ? '<ellipse cx="100" cy="127" rx="7" ry="8.5" fill="#7A2E3B"/>'
    : mood === 'sad'
      ? '<path d="M89 131q11-8 22 0" stroke="#1B1F3B" stroke-width="4.5" fill="none" stroke-linecap="round"/>'
      : '<path d="M85 120q15 16 30 0z" fill="#7A2E3B" stroke="#1B1F3B" stroke-width="4" stroke-linejoin="round"/><path d="M92 128q8 4 16 0" stroke="#FF8FB1" stroke-width="4" stroke-linecap="round" fill="none"/>';
  return '<svg class="midi ' + (cls || '') + '" viewBox="0 0 200 230" aria-hidden="true"><defs>' +
    '<radialGradient id="' + u + 'f" cx="40%" cy="35%" r="70%"><stop offset="0" stop-color="#B4F7E4"/><stop offset="1" stop-color="#3FCFAA"/></radialGradient>' +
    '<radialGradient id="' + u + 'g" cx="32%" cy="28%" r="78%"><stop offset="0" stop-color="#fff" stop-opacity=".38"/><stop offset=".55" stop-color="#9FD8FF" stop-opacity=".1"/><stop offset="1" stop-color="#6FB7FF" stop-opacity=".32"/></radialGradient>' +
    '<linearGradient id="' + u + 's" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff"/><stop offset="1" stop-color="#C5CDF2"/></linearGradient></defs>' +
    '<g class="body"><g class="arm-l"><rect x="36" y="166" width="22" height="42" rx="11" fill="url(#' + u + 's)" transform="rotate(20 47 170)"/></g>' +
    '<path d="M54 180q0-28 46-28t46 28v30q0 14-14 14H68q-14 0-14-14z" fill="url(#' + u + 's)"/>' +
    '<rect x="83" y="182" width="34" height="24" rx="7" fill="#2B3270"/><path d="M100 186.5l3.2 6.4 7 1-5.1 5 1.2 7-6.3-3.3-6.3 3.3 1.2-7-5.1-5 7-1z" fill="#FFD54A"/>' +
    '<g class="arm-r"><rect x="142" y="146" width="22" height="44" rx="11" fill="url(#' + u + 's)" transform="rotate(-28 153 186)"/><circle cx="168" cy="146" r="12" fill="#3FCFAA"/></g></g>' +
    '<ellipse cx="100" cy="176" rx="46" ry="11" fill="#8E9AE0"/>' +
    '<g class="head"><path d="M82 60L71 39M118 60L129 39" stroke="#3FCFAA" stroke-width="5.5" stroke-linecap="round"/>' +
    '<circle class="ant" cx="69" cy="35" r="8" fill="#FFD54A"/><circle class="ant" cx="131" cy="35" r="8" fill="#FF8FB1"/>' +
    '<ellipse cx="100" cy="108" rx="57" ry="52" fill="url(#' + u + 'f)"/>' + eyes +
    '<ellipse cx="62" cy="121" rx="9" ry="5.5" fill="#FF8FB1" opacity=".8"/><ellipse cx="138" cy="121" rx="9" ry="5.5" fill="#FF8FB1" opacity=".8"/>' + mouth +
    '<circle cx="100" cy="100" r="79" fill="url(#' + u + 'g)" stroke="#D6ECFF" stroke-width="5"/>' +
    '<path d="M46 80q14-36 52-42" stroke="#fff" stroke-width="7" stroke-linecap="round" fill="none" opacity=".55"/><circle cx="148" cy="66" r="5" fill="#fff" opacity=".5"/></g></svg>';
}

/* 外星朋友：攒够星星就会来基地做客 */
const ALIENS = [
  { name: '小绿', thr: 20, c: '#6EE07A', d: '#3FB34E', eyes: 1, shape: 'round', ant: 2 },
  { name: '泡泡', thr: 50, c: '#FF8FC8', d: '#E0609F', eyes: 2, shape: 'blob', ant: 0, spots: 1 },
  { name: '豆豆', thr: 100, c: '#6FB7FF', d: '#3F86D8', eyes: 3, shape: 'round', ant: 1 },
  { name: '喵星星', thr: 160, c: '#FFD54A', d: '#E0A915', eyes: 2, shape: 'cat', ant: 0 },
  { name: '跳跳', thr: 240, c: '#FF9A4D', d: '#E06B1F', eyes: 2, shape: 'tall', ant: 2 },
  { name: '咕噜', thr: 350, c: '#B58CFF', d: '#8459E0', eyes: 1, shape: 'blob', ant: 1, mouth: 'big' },
  { name: '闪闪', thr: 500, c: '#5EE6F0', d: '#22B3C2', eyes: 2, shape: 'crystal', ant: 0 },
  { name: '团团', thr: 700, c: '#F2F4FF', d: '#B9C1EC', eyes: 2, shape: 'fluffy', ant: 0 },
  { name: '星星王', thr: 950, c: '#FFB830', d: '#D98A00', eyes: 2, shape: 'round', ant: 0, crown: 1 }
];
function alienSVG(i, size) {
  const a = ALIENS[i];
  let s = '<ellipse cx="37" cy="91" rx="10" ry="5.5" fill="' + a.d + '"/><ellipse cx="63" cy="91" rx="10" ry="5.5" fill="' + a.d + '"/>';
  if (a.ant === 1) s += '<path d="M50 30V12" stroke="' + a.d + '" stroke-width="3.5" stroke-linecap="round"/><circle cx="50" cy="10" r="5.5" fill="#FFE27A"/>';
  if (a.ant === 2) s += '<path d="M40 34L32 14M60 34L68 14" stroke="' + a.d + '" stroke-width="3.5" stroke-linecap="round"/><circle cx="31" cy="12" r="5.5" fill="#FFE27A"/><circle cx="69" cy="12" r="5.5" fill="#FF8FB1"/>';
  const f = 'fill="' + a.c + '"';
  if (a.shape === 'round') s += '<circle cx="50" cy="58" r="32" ' + f + '/>';
  if (a.shape === 'blob') s += '<path d="M17 63C17 37 33 26 50 26c21 0 35 14 33 34-2 21-13 30-33 30-21 0-33-10-33-27z" ' + f + '/>';
  if (a.shape === 'tall') s += '<rect x="25" y="20" width="50" height="70" rx="25" ' + f + '/>';
  if (a.shape === 'cat') s += '<path d="M22 44L20 14L42 30zM78 44L80 14L58 30z" ' + f + '/><circle cx="50" cy="58" r="32" ' + f + '/>';
  if (a.shape === 'crystal') s += '<path d="M50 16L82 46L72 90H28L18 46z" ' + f + '/><path d="M50 16L60 46L50 90M18 46H82" stroke="#fff" stroke-opacity=".45" stroke-width="2" fill="none"/>';
  if (a.shape === 'fluffy') s += [[34, 52, 18], [66, 52, 18], [50, 40, 20], [36, 72, 19], [64, 72, 19], [50, 62, 25]].map(function (p) { return '<circle cx="' + p[0] + '" cy="' + p[1] + '" r="' + p[2] + '" ' + f + '/>'; }).join('');
  s += '<ellipse cx="37" cy="44" rx="9" ry="5" fill="#fff" opacity=".35" transform="rotate(-25 37 44)"/>';
  if (a.spots) s += '<circle cx="26" cy="66" r="4" fill="' + a.d + '"/><circle cx="74" cy="70" r="5" fill="' + a.d + '"/><circle cx="68" cy="40" r="3" fill="' + a.d + '"/>';
  const eye = function (x, y, r) { return '<circle cx="' + x + '" cy="' + y + '" r="' + r + '" fill="#fff"/><circle cx="' + (x + r * .15) + '" cy="' + (y + r * .1) + '" r="' + (r * .58) + '" fill="#1B1F3B"/><circle cx="' + (x + r * .35) + '" cy="' + (y - r * .3) + '" r="' + (r * .22) + '" fill="#fff"/>'; };
  if (a.eyes === 1) s += eye(50, 53, 12);
  if (a.eyes === 2) s += eye(39, 55, 8.5) + eye(61, 55, 8.5);
  if (a.eyes === 3) s += eye(35, 57, 6.8) + eye(50, 47, 6.8) + eye(65, 57, 6.8);
  s += '<ellipse cx="30" cy="70" rx="5" ry="3" fill="#FF6F9F" opacity=".5"/><ellipse cx="70" cy="70" rx="5" ry="3" fill="#FF6F9F" opacity=".5"/>';
  s += a.mouth === 'big' ? '<ellipse cx="50" cy="73" rx="10" ry="7" fill="#7A2E3B"/><ellipse cx="50" cy="76" rx="5" ry="2.5" fill="#FF8FB1"/>' : '<path d="M42 71q8 7 16 0" stroke="#1B1F3B" stroke-width="3" fill="none" stroke-linecap="round"/>';
  if (a.crown) s += '<path d="M33 31L37 13L44 24L50 9L56 24L63 13L67 31z" fill="#FFE27A" stroke="#D98A00" stroke-width="2" stroke-linejoin="round"/><circle cx="50" cy="20" r="2.5" fill="#FF5F8F"/>';
  return '<svg viewBox="0 0 100 100"' + (size ? ' width="' + size + '" height="' + size + '"' : '') + ' aria-hidden="true">' + s + '</svg>';
}

/* 勋章 */
const TIER = { gold: ['#FFE68A', '#E0A915', '#B8820F'], silver: ['#F2F5FF', '#A8B3E3', '#7A86C0'], bronze: ['#FFC69A', '#D9824A', '#A85C2C'], star: ['#A8F5E0', '#3FCFAA', '#1F8E72'] };
function medalSVG(b, on) {
  const u = 'g' + (++svgUid), t = on ? TIER[b.tier] : ['#5A6194', '#3A4170', '#2A305A'];
  return '<svg viewBox="0 0 100 120" aria-hidden="true"><defs><radialGradient id="' + u + '" cx="38%" cy="32%" r="70%"><stop offset="0" stop-color="' + t[0] + '"/><stop offset="1" stop-color="' + t[1] + '"/></radialGradient></defs>' +
    '<path d="M30 4h16l8 38H38zM70 4H54l-8 38h16z" fill="' + (on ? '#FF5F8F' : '#444A78') + '"/><path d="M38 4h8l6 32h-8z" fill="' + (on ? '#5AD8FF' : '#3A4070') + '"/>' +
    '<circle cx="50" cy="74" r="38" fill="' + t[2] + '"/><circle cx="50" cy="71" r="36" fill="url(#' + u + ')"/><circle cx="50" cy="71" r="27" fill="none" stroke="#fff" stroke-opacity=".45" stroke-width="2" stroke-dasharray="3 4"/>' +
    '<text x="50" y="' + (b.glyph.length > 2 ? 79 : 82) + '" text-anchor="middle" font-size="' + (b.glyph.length > 2 ? 20 : b.glyph.length > 1 ? 26 : 32) + '" font-weight="900" fill="' + (on ? '#3A2500' : '#8A90C0') + '" font-family="sans-serif">' + esc(b.glyph) + '</text>' +
    (on ? '' : '<rect x="38" y="92" width="24" height="18" rx="4" fill="#2A305A"/><path d="M43 92v-5a7 7 0 0 1 14 0v5" stroke="#2A305A" stroke-width="4" fill="none"/>') + '</svg>';
}

/* 星球（完成页） */
function planetSVG(cls) {
  const u = 'p' + (++svgUid);
  return '<svg class="' + (cls || '') + '" viewBox="0 0 240 200" aria-hidden="true"><defs><radialGradient id="' + u + '" cx="35%" cy="30%" r="75%"><stop offset="0" stop-color="#FFE9A8"/><stop offset=".45" stop-color="#FF9A6A"/><stop offset="1" stop-color="#C2366E"/></radialGradient></defs>' +
    '<path d="M28 120c-20 18 6 30 92 8s128-62 104-74" stroke="#FFD54A" stroke-width="9" fill="none" stroke-linecap="round" opacity=".85"/>' +
    '<circle cx="120" cy="100" r="64" fill="url(#' + u + ')"/><circle cx="96" cy="82" r="11" fill="#000" opacity=".1"/><circle cx="148" cy="122" r="15" fill="#000" opacity=".09"/><circle cx="140" cy="70" r="6" fill="#000" opacity=".1"/>' +
    '<path d="M224 54c18 14-28 50-104 74" stroke="#FFD54A" stroke-width="9" fill="none" stroke-linecap="round"/>' +
    '<path d="M30 30l3 7 7 3-7 3-3 7-3-7-7-3 7-3zM206 150l2.5 6 6 2.5-6 2.5-2.5 6-2.5-6-6-2.5 6-2.5z" fill="#fff"/></svg>';
}

/* 小图标与火箭涂装 */
const PAINTS = {
  '': { main: '#FF5F7A', dark: '#E04E66', hex: 0xFF5F7A, dhex: 0xE04E66 },
  'paint-mint': { main: '#3DDC97', dark: '#1FA971', hex: 0x3DDC97, dhex: 0x1FA971 },
  'paint-gold': { main: '#FFD23F', dark: '#D99B00', hex: 0xFFD23F, dhex: 0xD99B00 },
  'paint-purple': { main: '#B28DFF', dark: '#8459E0', hex: 0xB28DFF, dhex: 0x8459E0 },
  'paint-pink': { main: '#FF8FB1', dark: '#E05A88', hex: 0xFF8FB1, dhex: 0xE05A88 },
  'paint-sky': { main: '#4CC9F0', dark: '#2196C4', hex: 0x4CC9F0, dhex: 0x2196C4 },
  'paint-flame': { main: '#FF7A3D', dark: '#D44D13', hex: 0xFF7A3D, dhex: 0xD44D13 }
};
function paintCfg(id) { return PAINTS[id] || PAINTS['']; }
function rocketIconSVG(id) {
  const p = paintCfg(id);
  return '<svg viewBox="0 0 40 40" aria-hidden="true"><path d="M12 26l-6 4 2-8zM28 26l6 4-2-8z" fill="' + p.main + '"/><path d="M20 3c7 6 9 14 7 24H13c-2-10 0-18 7-24z" fill="#F4F6FF"/><path d="M20 3c3.5 3 5.5 7 6.4 12H13.6C14.5 10 16.5 6 20 3z" fill="' + p.main + '"/><circle cx="20" cy="17" r="4.5" fill="#45E3B5" stroke="#9AA6E0" stroke-width="2"/><path d="M15 28h10l-2 7h-6z" fill="#FFB830"/></svg>';
}
const SPK = '<svg class="ic" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 9h4l5-4v14l-5-4H4z" fill="currentColor"/><path d="M16 8.5a5 5 0 0 1 0 7M18.5 6a8.5 8.5 0 0 1 0 12" stroke="currentColor" stroke-width="2" fill="none" stroke-linecap="round"/></svg>';
const ROCKET_IC = rocketIconSVG('');
const PLANET_IC = '<svg viewBox="0 0 40 40" aria-hidden="true"><circle cx="20" cy="20" r="11" fill="#FF9A6A"/><ellipse cx="20" cy="21" rx="18" ry="5" fill="none" stroke="#FFD54A" stroke-width="2.5" transform="rotate(-15 20 21)"/></svg>';
const LOGO = '<svg class="logo" viewBox="0 0 64 64" aria-hidden="true"><circle cx="32" cy="32" r="30" fill="#2B2F7A"/><circle cx="32" cy="32" r="30" fill="none" stroke="#FFD54A" stroke-width="3"/><path d="M24 40l-7 5 3-10zM40 40l7 5-3-10z" fill="#FF5F7A"/><path d="M32 10c9 8 11 18 8 31H24c-3-13-1-23 8-31z" fill="#F4F6FF"/><circle cx="32" cy="25" r="6" fill="#45E3B5" stroke="#9AA6E0" stroke-width="2.5"/><circle cx="30" cy="24" r="1.3" fill="#1B1F3B"/><circle cx="34" cy="24" r="1.3" fill="#1B1F3B"/><path d="M26 43h12l-3 9h-6z" fill="#FFB830"/></svg>';
