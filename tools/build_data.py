"""生成 src/data.js：教材字表 + 每个字的拼音、组词、多音字、图片和记忆小故事。
拼音和组词由 pypinyin、jieba 词频自动生成；常用字用手工整理的数据覆盖（curated.txt）。"""
import json, math, os, re
from pypinyin import pinyin, lazy_pinyin, Style
import jieba
from books_raw import BOOKS

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)

# 1. 手工整理的字（来自上一版：拼音、组词、图片、记一记）
CUR = {}
for line in open(os.path.join(HERE, 'curated.txt'), encoding='utf-8'):
    p = line.rstrip('\n').split('|')
    if len(p) >= 5 and p[0]:
        CUR[p[0]] = dict(py=p[1], words=[w for w in p[2].split(',') if w], emoji=p[3], story=p[4])

# 2. 全部教材字，记录第一次出现的册序（用来判断组词里的字孩子学没学过）
order, first_book, repeat = [], {}, set()
for bi, (bid, name, units) in enumerate(BOOKS):
    for u, ls in units:
        for l, s in ls:
            for c in s:
                if c in first_book:
                    repeat.add(c)
                else:
                    first_book[c] = bi; order.append(c)
ALL = set(order)

# 3. 词频词典
freq = {}
dict_path = os.path.join(os.path.dirname(jieba.__file__), 'dict.txt')
for line in open(dict_path, encoding='utf-8'):
    w, f, *_ = line.split()
    if 2 <= len(w) <= 3 and re.fullmatch(r'[一-鿿]+', w):
        freq[w] = int(f)
by_char = {}
for w in freq:
    for c in set(w):
        if c in ALL:
            by_char.setdefault(c, []).append(w)

ABSTRACT = set('制度性化业务规模式际政经济管理统系织项资源产品价格额率标准策略措施则案议党政府局委署法律权益企融税审核监督营销股份投诉讼责任诉违央职称级维码程序')
BAD = set('死杀尸奸淫性毒枪赌嫖娼妓屎尿屁蠢傻贱婊裸屌操逼癌鬼魔葬坟墓灾祸刑罪囚狱尸血腥暴乱邪')
def ok_word(w, c):
    return not any(ch in BAD and ch != c for ch in w)

# 多音字：课本里最常用的读音、组词，和另一个读音（手工校正）
POLY = {
 '数': ('shù', '数学,数字', 'shǔ 数一数'), '行': ('xíng', '行走,步行', 'háng 银行'), '了': ('le', '好了,来了', 'liǎo 了解'),
 '的': ('de', '我的,好的', 'dí 的确'), '没': ('méi', '没有', 'mò 淹没'), '着': ('zhe', '看着,走着', 'zháo 着急'),
 '好': ('hǎo', '你好,好人', 'hào 爱好'), '长': ('cháng', '长短,长江', 'zhǎng 长大'), '喝': ('hē', '喝水', 'hè 喝彩'),
 '只': ('zhī', '一只,两只', 'zhǐ 只有'), '空': ('kōng', '天空,空气', 'kòng 空白'), '更': ('gèng', '更好,更多', 'gēng 更新'),
 '场': ('chǎng', '广场,操场', 'cháng 一场雨'), '圈': ('quān', '圆圈,一圈', 'juàn 羊圈'), '得': ('dé', '得到,得分', 'de 觉得'),
 '背': ('bèi', '背后,后背', 'bēi 背书包'), '种': ('zhǒng', '种子,一种', 'zhòng 种树'), '都': ('dōu', '都是,都有', 'dū 首都'),
 '乐': ('lè', '快乐,乐园', 'yuè 音乐'), '当': ('dāng', '当然,当时', 'dàng 上当'), '觉': ('jué', '觉得,感觉', 'jiào 睡觉'),
 '分': ('fēn', '分开,分钟', 'fèn 水分'), '结': ('jié', '结果,结束', 'jiē 结实'), '朝': ('zhāo', '朝霞,朝阳', 'cháo 朝向'),
 '教': ('jiāo', '教书,教你', 'jiào 教室'), '呀': ('ya', '好呀,是呀', ''), '扇': ('shàn', '扇子', 'shān 扇动'),
 '斗': ('dòu', '战斗,斗争', 'dǒu 北斗'), '为': ('wèi', '为了,因为', 'wéi 成为'), '干': ('gān', '干净,饼干', 'gàn 干活'),
 '哪': ('nǎ', '哪里,哪个', ''), '难': ('nán', '难过,困难', 'nàn 灾难'), '转': ('zhuǎn', '转身,转弯', 'zhuàn 转动'),
 '发': ('fā', '出发,发芽', 'fà 头发'), '炸': ('zhà', '爆炸', 'zhá 炸鸡'), '号': ('hào', '号码,口号', 'háo 号叫'),
 '尽': ('jìn', '尽力,不尽', 'jǐn 尽管'), '盛': ('shèng', '茂盛,盛开', 'chéng 盛饭'), '倒': ('dào', '倒水,倒立', 'dǎo 倒下'),
 '铺': ('pū', '铺开,铺路', 'pù 卧铺'), '重': ('zhòng', '重要,很重', 'chóng 重复'), '似': ('sì', '好似,相似', 'shì 似的'),
 '冲': ('chōng', '冲出,冲向', ''), '漂': ('piāo', '漂浮,漂流', 'piào 漂亮'), '量': ('liáng', '量一量,商量', 'liàng 力量'),
 '扫': ('sǎo', '打扫,扫地', 'sào 扫帚'), '地': ('dì', '大地,土地', 'de 慢慢地'), '啊': ('a', '好啊,是啊', ''),
 '还': ('hái', '还有,还是', 'huán 还书'), '便': ('biàn', '方便,便利', 'pián 便宜'), '系': ('xì', '关系,系统', 'jì 系鞋带'),
 '曲': ('qǔ', '歌曲,曲子', 'qū 弯曲'), '假': ('jiǎ', '真假,假如', 'jià 放假'), '处': ('chù', '到处,好处', 'chǔ 相处'),
 '应': ('yīng', '应该,应当', 'yìng 回应'), '扎': ('zhā', '扎针,扎根', 'zā 包扎'), '待': ('dài', '等待,对待', 'dāi 待一会儿'),
 '藏': ('cáng', '躲藏,收藏', 'zàng 宝藏'), '相': ('xiāng', '相同,互相', 'xiàng 照相'), '少': ('shǎo', '多少,很少', 'shào 少年'),
 '和': ('hé', '和平,我和你', 'huo 暖和'), '看': ('kàn', '看书,好看', 'kān 看家'), '中': ('zhōng', '中间,中国', 'zhòng 打中'),
 '大': ('dà', '大小,大人', 'dài 大夫'), '数': ('shù', '数学,数字', 'shǔ 数一数'),
 '叼': ('diāo', '叼着,叼走', ''), '咦': ('yí', '咦，真奇怪', ''),
}

def pick_words(c):
    cands = []
    for w in by_char.get(c, []):
        if not ok_word(w, c): continue
        others = [x for x in w if x != c]
        known = all(x in ALL and first_book[x] <= first_book[c] for x in others)
        inall = all(x in ALL for x in others)
        easy = all(x in ALL and first_book[x] <= 1 for x in others)   # 另一个字是一年级的字
        abstract = any(x in ABSTRACT for x in others)
        s = (math.log(freq[w] + 1) + (3 if known else 1.2 if inall else 0) + (1.5 if easy else 0)
             + (0.8 if len(w) == 2 else 0) - (2.5 if abstract else 0))
        cands.append((s, w))
    cands.sort(reverse=True)
    out, main = [], None
    for s, w in cands:
        if any(w in o or o in w for o in out): continue
        r = reading_in(w, c)
        if main and r != main: continue   # 两个组词要用同一个读音
        out.append(w); main = main or r
        if len(out) == 2: break
    return out

def reading_in(word, c):
    py = pinyin(word, style=Style.TONE, errors='ignore')
    for ch, r in zip(word, py):
        if ch == c: return r[0]
    return None

def alt_readings(c, main):
    rs = pinyin(c, style=Style.TONE, heteronym=True)[0]
    out = []
    for r in rs:
        if r == main: continue
        best = None
        for w in sorted(by_char.get(c, []), key=lambda w: -freq[w]):
            if ok_word(w, c) and reading_in(w, c) == r:
                best = w; break
        if best: out.append(r + ' ' + best)
        if len(out) == 2: break
    return out

# 自动组词不合适的字，手工改成孩子熟悉的词
FIX = {}
for line in open(os.path.join(HERE, 'fix_words.txt'), encoding='utf-8'):
    p = line.strip().split('|')
    if len(p) == 3 and p[0]: FIX[p[0]] = (p[1], p[2])

def word_py(w):
    # 课本注音只标“一”“不”的变调，三声变调不标
    a = lazy_pinyin(w, style=Style.TONE)
    t = lazy_pinyin(w, style=Style.TONE, tone_sandhi=True)
    out = [t[i] if ch in '一不' else a[i] for i, ch in enumerate(w)] if len(a) == len(w) else a
    return ' '.join(out).replace(' ， ', '，').replace(' ，', '，')

rows = []
for c in order:
    cur = CUR.get(c)
    if cur and cur['words']:
        words, py = cur['words'], cur['py']
    else:
        words = pick_words(c)
        py = reading_in(words[0], c) if words else None
        py = py or pinyin(c, style=Style.TONE)[0][0]
        if cur and cur['py']: py = cur['py']
    alt = []
    if c in FIX:
        py, ws = FIX[c]; words = ws.split(',')
    if c in POLY:
        py, ws, a = POLY[c]
        words = ws.split(',')
        alt = [a] if a else []
    emoji = cur['emoji'] if cur else ''
    story = cur['story'] if cur else ''
    wpy = [word_py(w) for w in words]   # 组词的拼音（多音字按词读）
    rows.append('|'.join([c, py, ','.join(words), emoji, story, ';'.join(alt), ','.join(wpy)]))

books_js = [{'id': bid, 'name': name, 'units': [{'name': u, 'lessons': [[l, s] for l, s in ls]} for u, ls in units]}
            for bid, name, units in BOOKS]
js = ('/* 自动生成：python3 tools/build_data.py。教材：统编版小学语文 2024 修订版 书后识字表 */\n'
      'const BOOKS = ' + json.dumps(books_js, ensure_ascii=False, separators=(',', ':')) + ';\n'
      '/* 字|拼音|组词|图片|记一记|多音字|组词拼音 */\nconst CHAR_RAW = `\n' + '\n'.join(rows) + '\n`;\n')
open(os.path.join(ROOT, 'src', 'data.js'), 'w', encoding='utf-8').write(js)
print('chars', len(rows), 'curated', sum(1 for c in order if c in CUR), 'polyphone', len(repeat), 'bytes', len(js.encode()))
