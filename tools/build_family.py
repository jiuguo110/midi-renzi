# 生成字族数据 app/src/main/assets/family.js（build_html.py 会复制到 dist/）：认新字时显示“青字一家”，大师难度出“找一家人”。
# 数据来自 Make Me A Hanzi 的 dictionary.txt（源自 Unihan 和 CJKlib，LGPL-3.0，见 vendor/LGPL-makemeahanzi-dictionary.txt）。
# 只取形声字的“形旁（管意思）+ 声旁（管读音）”，只放字表里的字。family.js 是单独的文件，没有并进 index.html，方便按 LGPL 单独替换。
# 用法：curl -LO https://raw.githubusercontent.com/skishore/makemeahanzi/master/dictionary.txt && python3 tools/build_family.py dictionary.txt
import json, os, re, sys
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
src = open(os.path.join(ROOT, 'src', 'data.js'), encoding='utf-8').read()
raw = src[src.index('CHAR_RAW = `') + 12:]; raw = raw[:raw.index('`')]
chars = [l.split('|')[0] for l in raw.strip().split('\n') if l.strip()]
inset = set(chars)
D = {}
for line in open(sys.argv[1] if len(sys.argv) > 1 else 'dictionary.txt', encoding='utf-8'):
    o = json.loads(line); D[o['character']] = o
# 常见形旁的意思（孩子能听懂的说法）
MEAN = {'氵': '水', '冫': '冰', '讠': '说话', '言': '说话', '忄': '心', '心': '心', '扌': '手', '手': '手', '饣': '吃', '食': '吃', '纟': '丝线', '糸': '丝线',
 '钅': '金属', '金': '金属', '礻': '神明', '衤': '衣服', '衣': '衣服', '艹': '草', '木': '树木', '竹': '竹子', '⺮': '竹子', '犭': '动物', '亻': '人', '人': '人', '口': '嘴巴',
 '日': '太阳', '目': '眼睛', '女': '女孩', '足': '脚', '⻊': '脚', '月': '月亮或身体', '肉': '身体', '石': '石头', '土': '泥土', '火': '火', '灬': '火', '虫': '虫子',
 '鸟': '鸟', '马': '马', '车': '车', '雨': '雨', '山': '山', '王': '玉石', '玉': '玉石', '贝': '钱', '刂': '刀', '刀': '刀', '力': '力气', '宀': '房子', '广': '房子',
 '门': '门', '阝': '山坡或城', '辶': '走路', '走': '走路', '彳': '走路', '页': '头', '鱼': '鱼', '米': '米', '禾': '庄稼', '田': '田地', '疒': '生病', '穴': '洞',
 '耳': '耳朵', '舟': '船', '羊': '羊', '牛': '牛', '牜': '牛', '犬': '狗', '巾': '布', '弓': '弓', '酉': '酒', '皿': '盘子', '欠': '张嘴', '攵': '敲打', '殳': '敲打',
 '风': '风', '气': '气', '水': '水', '雨': '雨', '方': '方向', '子': '孩子', '豕': '猪', '隹': '鸟', '羽': '羽毛', '角': '角', '齿': '牙齿', '黑': '黑色', '白': '白色', '见': '看'}
P = {}
for c in chars:
    o = D.get(c); e = o and o.get('etymology')
    if not e: continue
    ph = sem = None
    if e.get('type') == 'pictophonetic' and e.get('phonetic'):
        ph, sem = e['phonetic'], e.get('semantic')
    else:
        m = re.search(r'(\S)\s*also provides the pronunciation', e.get('hint') or '')
        if m: ph = m.group(1)
    if not ph or ph == c: continue
    if not sem:
        dec = o.get('decomposition', '')
        if len(dec) == 3 and dec[0] in '⿰⿱' and ph in dec[1:]:
            sem = dec[1] if dec[2] == ph else dec[2] if dec[1] == ph else None
    P[c] = [sem or '', ph]
# 只留至少 3 个字（含声旁本身，如果它也在字表里）的字族
fam = {}
for c, (s, ph) in P.items(): fam.setdefault(ph, []).append(c)
keep = {ph for ph, v in fam.items() if len(v) + (1 if ph in inset else 0) >= 3}
P = {c: v for c, v in P.items() if v[1] in keep}
M = {s: MEAN[s] for s in {v[0] for v in P.values()} if s in MEAN}
js = ('/* 自动生成：python3 tools/build_family.py。字族数据（Make Me A Hanzi dictionary.txt，LGPL-3.0，见 vendor/LGPL-makemeahanzi-dictionary.txt） */\n'
      'window.MIDI_FAMILY = ' + json.dumps({'p': P, 'm': M}, ensure_ascii=False, separators=(',', ':')) + ';\n')
open(os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'family.js'), 'w', encoding='utf-8').write(js)
print('字族', len(keep), '个，涉及', len(P), '字，', round(len(js.encode()) / 1024), 'KB')
