# 2.6 起每天的航线里会出现新的题：读一句话（sent）、词语小游戏（word）、拼字（quiz 里的 pz）。
# 老的走查脚本用这里把它们做完，接着走后面的题；这几种题自己的检查在 v26b.py 里。
NEW_JS = """(()=>{const st=cur();if(!st)return;
if(st.k==='sent'){sentDone(st);}
else if(st.k==='word'){wordWin(st);}
else if(st.k==='quiz'&&st.t==='pz'){const x=st.pz;document.querySelector('[data-a=pza][data-v="'+x.sem+'"]').click();document.querySelector('[data-a=pzb][data-v="'+x.ph+'"]').click();}})()"""
# 模拟的语音识别：读一句话的题，“听到”的就是那句话
HEARD_JS = "(()=>{const s=__midi.cur();return s.k==='sent'?s.line:(__midi.readWord(s.c)||s.c)})()"
def is_new(s): return bool(s) and (s.get('k') in ('sent', 'word') or (s.get('k') == 'quiz' and s.get('t') == 'pz'))
def finish(pg): pg.evaluate('c=>__midi.run(c)', NEW_JS); pg.wait_for_timeout(3000)
