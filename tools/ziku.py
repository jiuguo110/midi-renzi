"""字库的读写。数据就是 App 里带的那几个文件，只有这一份：
    native/assets/n/chars.txt    一行一个字：字|拼音|组词|图片|记一记|多音字|组词拼音
    native/assets/n/data.json    课本、写字表、故事、古诗、短句、字族
    native/assets/n/strokes.bin  笔画（tools/build_strokes.py 写）
    native/assets/n/art.txt      矢量图，每行：名字<Tab>svg，直接改这个文件
各个 build_*.py 只改自己那一块。"""
import json, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
N = os.path.join(ROOT, 'native', 'assets', 'n')
KEYS = ['books', 'write', 'stories', 'poems', 'sentences', 'family']


def _all():
    with open(os.path.join(N, 'data.json'), encoding='utf-8') as f: return json.load(f)


def get(key): return _all()[key]


def put(key, v):
    """换掉 data.json 里的一块，返回这一块有多少字节"""
    assert key in KEYS, key
    o = _all(); o[key] = v
    with open(os.path.join(N, 'data.json'), 'w', encoding='utf-8') as f: f.write(json.dumps({k: o[k] for k in KEYS}, ensure_ascii=False, separators=(',', ':')))
    return len(json.dumps(v, ensure_ascii=False, separators=(',', ':')).encode())


def rows():
    """字表的每一行"""
    with open(os.path.join(N, 'chars.txt'), encoding='utf-8') as f: return [l for l in f.read().split('\n') if l.strip()]


def put_rows(rs):
    with open(os.path.join(N, 'chars.txt'), 'w', encoding='utf-8') as f: f.write('\n'.join(rs) + '\n')
