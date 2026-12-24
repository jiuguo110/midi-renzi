"""和原生调试包说话：问画面（Bridge.java），用 adb 真的点屏幕。"""
import json, socket, subprocess, time

PKG = 'cn.midi.renzi.yuansheng'


def adb(*a, out=True, timeout=60):
    r = subprocess.run(['adb', *map(str, a)], capture_output=out, timeout=timeout)
    return r.stdout.decode('utf-8', 'replace') if out else ''


class App:
    def __init__(self, pkg=PKG):
        self.pkg = pkg; self.s = None; self.moved = []

    def start(self):
        o = adb('shell', 'am', 'start', '-W', '-n', f'{self.pkg}/cn.midi.renzi.MainActivity'); self.s = None
        return next((int(x.split(':')[1]) for x in o.splitlines() if x.startswith('TotalTime')), -1)

    def stop(self): adb('shell', 'am', 'force-stop', self.pkg); self.s = None

    def ask(self, cmd):
        for i in range(40):
            try:
                if not self.s:
                    adb('forward', 'tcp:7788', 'localabstract:midi-test'); self.s = socket.create_connection(('127.0.0.1', 7788), 10); self.f = self.s.makefile('r', encoding='utf-8')
                self.s.sendall((cmd + '\n').encode()); l = self.f.readline()
                if l: return json.loads(l)
            except OSError: pass
            self.s = None; time.sleep(.25)
        raise RuntimeError('App 没有回应：' + cmd[:40])

    def look(self): return self.ask('look')

    def wait(self, f, sec=15, what=''):
        t = time.time()
        while time.time() - t < sec:
            o = self.look()
            if f(o): return o
            time.sleep(.15)
        if 'Application Not Responding' in adb('shell', 'dumpsys', 'window', 'windows'): adb('shell', 'am', 'broadcast', '-a', 'android.intent.action.CLOSE_SYSTEM_DIALOGS'); what += '（有系统弹窗挡着）'
        raise AssertionError(f'等不到：{what}（现在在 {o["screen"]} {o.get("k")} {o.get("t")} {o.get("phase")}）')

    @staticmethod
    def find(o, tag=None, say=None):
        for v in o['v']:
            if (tag and v['tag'] == tag) or (say and v['say'].startswith(say)): return v
        return None

    def tap(self, tag=None, say=None, sec=10):
        o = self.wait(lambda o: self.find(o, tag, say) and not o.get('soon'), sec, f'按钮 {tag or say}'); v = self.find(o, tag, say)
        if tag and self.ask('show ' + tag).get('moved'): time.sleep(.3); self.moved.append(f'{o["screen"]} {o.get("t") or ""} {tag}'); v = self.find(self.look(), tag, say) or v
        adb('shell', 'input', 'tap', v['x'], v['y']); return v

    def write(self):
        """照着笔顺写完一个字，返回写了几笔。画面切走就停。"""
        n = 0
        while True:
            p = self.ask('stroke')['p']
            if not p: return n
            cmd = [f'input motionevent DOWN {p[0]["x"]} {p[0]["y"]}'] + [f'input motionevent MOVE {q["x"]} {q["y"]}' for q in p[1:]] + [f'input motionevent UP {p[-1]["x"]} {p[-1]["y"]}']
            adb('shell', '; '.join(cmd)); n += 1; time.sleep(.2)

    def shot(self, path):
        with open(path, 'wb') as f: f.write(subprocess.run(['adb', 'exec-out', 'screencap', '-p'], capture_output=True, timeout=60).stdout)
