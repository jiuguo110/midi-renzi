# 米迪认字 自动测试完整报告

提交 `a788b6e`　[这次运行](https://github.com/jiuguo110/midi-renzi/actions/runs/51597982507)

**平板模拟器**：15 / 15 通过（sdk_gphone64_x86_64，2560x1600，安卓 API 33）　**网页走查**：30 / 30 通过

安装包 91.3 MB（main 上是 91.3 MB，多了 0 KB），最低安卓 API 21（安卓 5.0）

> 模拟器上的语音识别（arm64 库）和读音（模拟器自带语音）测不准，测试里改成大人判断；最后还要在 MatePad 上实测。

## 平板模拟器

### ✓ 启动和欢迎页（27s）

- ✓ 网页打开了
- ✓ 安卓接口连上了（存档、读音）

<img src="img/01_%E6%AC%A2%E8%BF%8E%E9%A1%B5_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/02_%E6%AC%A2%E8%BF%8E%E9%A1%B5_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 起名字，进入基地（20s）

- ✓ 首页出来了

<img src="img/03_%E9%A6%96%E9%A1%B5_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/04_%E9%A6%96%E9%A1%B5_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 每天的航线（认新字、打陨石、读一读、写一写、开宝箱）（138s）

- ✓ 做完 23 步，出现完成画面
- ✓ 今天算打卡了
- ✓ 回到首页

<img src="img/05_%E8%88%AA%E7%BA%BF_learn-.jpg" width="360"> <img src="img/06_%E8%88%AA%E7%BA%BF_quiz-listen.jpg" width="360"> <img src="img/07_%E8%88%AA%E7%BA%BF_quiz-read.jpg" width="360"> <img src="img/08_%E8%88%AA%E7%BA%BF_sent-.jpg" width="360"> <img src="img/09_%E8%88%AA%E7%BA%BF_dict-pin.jpg" width="360"> <img src="img/10_%E8%88%AA%E7%BA%BF%E5%AE%8C%E6%88%90_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/11_%E8%88%AA%E7%BA%BF%E5%AE%8C%E6%88%90_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 我的星空和古诗儿歌（49s）

- ✓ 星空里有“古诗和儿歌”
- ✓ 打开《咏鹅》
- ✓ 读完一首诗
- ✓ 记下读过了
- ✓ 按返回键回到首页

<img src="img/12_%E6%98%9F%E7%A9%BA_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/13_%E6%98%9F%E7%A9%BA_%E7%AB%96%E5%B1%8F.jpg" width="360"> <img src="img/14_%E5%8F%A4%E8%AF%97%E8%B7%9F%E8%AF%BB_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/15_%E5%8F%A4%E8%AF%97%E8%B7%9F%E8%AF%BB_%E7%AB%96%E5%B1%8F.jpg" width="360"> <img src="img/16_%E5%8F%A4%E8%AF%97%E8%AF%BB%E5%AE%8C.jpg" width="360">

### ✓ 小测验、奖章、心愿（12s）

- ✓ 小测验选项
- ✓ 返回首页

<img src="img/17_%E5%B0%8F%E6%B5%8B%E9%AA%8C.jpg" width="360"> <img src="img/18_%E5%A5%96%E7%AB%A0.jpg" width="360">

### ✓ 家长区和本周周报（23s）

- ✓ 答对乘法题进入家长区

<img src="img/55_%E5%AE%B6%E9%95%BF%E5%8C%BA%E6%9C%AC%E5%91%A8_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/56_%E5%AE%B6%E9%95%BF%E5%8C%BA%E6%9C%AC%E5%91%A8_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 周报存成图片（存到相册）（13s）

- ✓ 画出周报图片
- ✓ 提示“保存好了”：保存好了：相册 → 米迪认字
- ✓ 相册里有这张图

<img src="img/57_%E5%91%A8%E6%8A%A5%E5%9B%BE%E7%89%87.jpg" width="360">

### ✓ 错字练字纸（存到相册）（22s）

- ✓ 排出练字纸
- ✓ 相册里有练字纸

<img src="img/58_%E7%BB%83%E5%AD%97%E7%BA%B8_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/59_%E7%BB%83%E5%AD%97%E7%BA%B8_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 设置和休息提醒（32s）

- ✓ 默认每次 20 分钟、休息 10 分钟
- ✓ 到时间出现休息画面
- ✓ 大人提前结束休息

<img src="img/60_%E8%AE%BE%E7%BD%AE.jpg" width="360"> <img src="img/61_%E4%BC%91%E6%81%AF%E7%94%BB%E9%9D%A2_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/62_%E4%BC%91%E6%81%AF%E7%94%BB%E9%9D%A2_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 中断和返回：休息时按返回键、读诗读到一半关掉 App（38s）

- ✓ 在星空页到时间也会休息
- ✓ 休息时按返回键，休息画面还在
- ✓ 大人结束休息
- ✓ 读到一半关掉，再打开回到首页，不卡住

<img src="img/19_%E4%B8%AD%E6%96%AD%E5%90%8E%E9%87%8D%E5%BC%80.jpg" width="360">

### ✓ 退出再打开，进度还在（12s）

- ✓ 名字、打卡、读过的诗都还在

<img src="img/20_%E9%87%8D%E6%96%B0%E6%89%93%E5%BC%80.jpg" width="360">

### ✓ 读一读里的短句（29s）

- ✓ 航线里有用今天新字的短句
- ✓ 读好了进下一步

<img src="img/63_%E7%9F%AD%E5%8F%A5_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/64_%E7%9F%AD%E5%8F%A5_%E7%AB%96%E5%B1%8F.jpg" width="360">

### ✓ 打陨石里的词语小游戏和拼字（67s）

- ✓ 词语小游戏 anti
- ✓ 词语小游戏 abb
- ✓ 词语小游戏 sent
- ✓ 拼字题
- ✓ 拼出字来

<img src="img/65_%E8%AF%8D%E8%AF%AD%E6%B8%B8%E6%88%8F_anti_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/66_%E8%AF%8D%E8%AF%AD%E6%B8%B8%E6%88%8F_anti_%E7%AB%96%E5%B1%8F.jpg" width="360"> <img src="img/67_%E8%AF%8D%E8%AF%AD%E6%B8%B8%E6%88%8F_abb.jpg" width="360"> <img src="img/68_%E8%AF%8D%E8%AF%AD%E6%B8%B8%E6%88%8F_sent.jpg" width="360"> <img src="img/69_%E6%8B%BC%E5%AD%97_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/70_%E6%8B%BC%E5%AD%97_%E7%AB%96%E5%B1%8F.jpg" width="360"> <img src="img/71_%E6%8B%BC%E5%AD%97%E5%AE%8C%E6%88%90.jpg" width="360">

### ✓ 累了就停（不加新画面）（17s）

- ✓ 米迪说休息一下吧
- ✓ 自己回到首页

<img src="img/72_%E7%B4%AF%E4%BA%86%E5%B0%B1%E5%81%9C.jpg" width="360">

### ✓ 家长区的新玩法开关（14s）

- ✓ 6 个开关都在

<img src="img/73_%E6%96%B0%E7%8E%A9%E6%B3%95%E5%BC%80%E5%85%B3_%E6%A8%AA%E5%B1%8F.jpg" width="360"> <img src="img/74_%E6%96%B0%E7%8E%A9%E6%B3%95%E5%BC%80%E5%85%B3_%E7%AB%96%E5%B1%8F.jpg" width="360">

## 网页走查（电脑浏览器模拟平板和手机）

### ✓ 2.6 新功能：周报图片、练字纸、休息提醒、古诗跟读 · 平板竖屏（59s）

- ✓ “本周”页有“存成图片”按钮
- ✓ 画出了周报图片
- ✓ 图片大小合适：[1080, 1760]
- ✓ 存进相册：米迪认字周报-迪迪-2026-12-24.png
- ✓ 存好后关掉弹窗
- ✓ 练字纸有 4 种来源 + 自己写：[['wrong', False, '错字本（2）'], ['dict', False, '这周听写的字（4）'], ['week', False, '这周答错的字（3）'], ['lesson', False, '这一课要会写的字（语文园地一）（4）'], ['own', False, '用这些字做练字纸']]
- ✓ “这周听写的字”数到 4 个
- ✓ 错字本做出 1 张练字纸
- ✓ A4 大小：[1654, 2339]
- ✓ 练字纸存进相册
- ✓ 18 个字分成 2 张
- ✓ 2 张都存了
- ✓ 周报里能把错字排成练字纸
- ✓ 默认每次 20 分钟、休息 10 分钟
- ✓ 设置里能改时长
- ✓ 改成 15 分钟
- ✓ 没到时间不休息
- ✓ 差一点到时间时还能接着做
- ✓ 到时间，做完这一题就盖上休息画面
- ✓ 休息时记住做到哪一题、休息到几点
- ✓ 米迪说休息一下
- ✓ 大人提前结束休息，回到刚才那一题
- ✓ 还在休息时间里，回首页也是休息画面
- ✓ 休息时间到，出现“继续”
- ✓ 点继续回到首页
- ✓ 设成“不限”就不休息
- ✓ 还差一分钟：首页上米迪说出来，提示留 5 秒
- ✓ 做题时不打断这一题的读音
- ✓ 两题之间说“再玩一分钟”
- ✓ 说完接着出下一题
- ✓ 默认不限晚上时间
- ✓ 过了设定时间：首页盖上“该睡觉啦”
- ✓ 睡觉画面一屏放下
- ✓ 大人允许要先答乘法题
- ✓ 答对后今晚不再拦
- ✓ 当晚回首页也不再拦
- ✓ 做题时过了时间：这一题做完再盖上
- ✓ 时间改掉以后自动收起，回到刚才的题
- ✓ 设置里有“晚上几点以后不能用”，写明每个孩子分开设置
- ✓ 一上星空里有古诗儿歌：9 首
- ✓ 打开《咏鹅》
- ✓ 古诗页不用上下拖
- ✓ 没学过的字有拼音
- ✓ 读完一首诗，记下来了
- ✓ 读完页的按钮不小于 88px：[88, 88]
- ✓ 米迪先读一句给孩子听
- ✓ 回到星空，显示读过 1 次

<img src="img/v26_P__N_P_dicts.jpg" width="240"> <img src="img/v26_P__N_P_map.jpg" width="240"> <img src="img/v26_P__N_P_night.jpg" width="240"> <img src="img/v26_P__N_P_poem.jpg" width="240"> <img src="img/v26_P__N_P_poemfin.jpg" width="240"> <img src="img/v26_P__N_P_rest.jpg" width="240"> <img src="img/v26_P__N_P_restdone.jpg" width="240"> <img src="img/v26_P__N_P_set.jpg" width="240"> <img src="img/v26_P__N_P_sheet.jpg" width="240"> <img src="img/v26_P__N_P_sheet_raw.jpg" width="240"> <img src="img/v26_P__N_P_weekimg.jpg" width="240"> <img src="img/v26_P__N_P_weekimg_raw.jpg" width="240">

### ✓ 2.6 新功能：周报图片、练字纸、休息提醒、古诗跟读 · 平板横屏（50s）

- ✓ “本周”页有“存成图片”按钮
- ✓ 画出了周报图片
- ✓ 图片大小合适：[1080, 1760]
- ✓ 存进相册：米迪认字周报-迪迪-2026-12-24.png
- ✓ 存好后关掉弹窗
- ✓ 练字纸有 4 种来源 + 自己写：[['wrong', False, '错字本（2）'], ['dict', False, '这周听写的字（4）'], ['week', False, '这周答错的字（3）'], ['lesson', False, '这一课要会写的字（语文园地一）（4）'], ['own', False, '用这些字做练字纸']]
- ✓ “这周听写的字”数到 4 个
- ✓ 错字本做出 1 张练字纸
- ✓ A4 大小：[1654, 2339]
- ✓ 练字纸存进相册
- ✓ 18 个字分成 2 张
- ✓ 2 张都存了
- ✓ 周报里能把错字排成练字纸
- ✓ 默认每次 20 分钟、休息 10 分钟
- ✓ 设置里能改时长
- ✓ 改成 15 分钟
- ✓ 没到时间不休息
- ✓ 差一点到时间时还能接着做
- ✓ 到时间，做完这一题就盖上休息画面
- ✓ 休息时记住做到哪一题、休息到几点
- ✓ 米迪说休息一下
- ✓ 大人提前结束休息，回到刚才那一题
- ✓ 还在休息时间里，回首页也是休息画面
- ✓ 休息时间到，出现“继续”
- ✓ 点继续回到首页
- ✓ 设成“不限”就不休息
- ✓ 还差一分钟：首页上米迪说出来，提示留 5 秒
- ✓ 做题时不打断这一题的读音
- ✓ 两题之间说“再玩一分钟”
- ✓ 说完接着出下一题
- ✓ 默认不限晚上时间
- ✓ 过了设定时间：首页盖上“该睡觉啦”
- ✓ 睡觉画面一屏放下
- ✓ 大人允许要先答乘法题
- ✓ 答对后今晚不再拦
- ✓ 当晚回首页也不再拦
- ✓ 做题时过了时间：这一题做完再盖上
- ✓ 时间改掉以后自动收起，回到刚才的题
- ✓ 设置里有“晚上几点以后不能用”，写明每个孩子分开设置
- ✓ 一上星空里有古诗儿歌：9 首
- ✓ 打开《咏鹅》
- ✓ 古诗页不用上下拖
- ✓ 没学过的字有拼音
- ✓ 读完一首诗，记下来了
- ✓ 读完页的按钮不小于 88px：[88, 88]
- ✓ 米迪先读一句给孩子听
- ✓ 回到星空，显示读过 1 次

<img src="img/v26_L__N_L_dicts.jpg" width="240"> <img src="img/v26_L__N_L_map.jpg" width="240"> <img src="img/v26_L__N_L_night.jpg" width="240"> <img src="img/v26_L__N_L_poem.jpg" width="240"> <img src="img/v26_L__N_L_poemfin.jpg" width="240"> <img src="img/v26_L__N_L_rest.jpg" width="240"> <img src="img/v26_L__N_L_restdone.jpg" width="240"> <img src="img/v26_L__N_L_set.jpg" width="240"> <img src="img/v26_L__N_L_sheet.jpg" width="240"> <img src="img/v26_L__N_L_sheet_raw.jpg" width="240"> <img src="img/v26_L__N_L_weekimg.jpg" width="240"> <img src="img/v26_L__N_L_weekimg_raw.jpg" width="240">

### ✓ 2.6 新功能：周报图片、练字纸、休息提醒、古诗跟读 · 手机（41s）

- ✓ “本周”页有“存成图片”按钮
- ✓ 画出了周报图片
- ✓ 图片大小合适：[1080, 1760]
- ✓ 存进相册：米迪认字周报-迪迪-2026-12-24.png
- ✓ 存好后关掉弹窗
- ✓ 练字纸有 4 种来源 + 自己写：[['wrong', False, '错字本（2）'], ['dict', False, '这周听写的字（4）'], ['week', False, '这周答错的字（3）'], ['lesson', False, '这一课要会写的字（语文园地一）（4）'], ['own', False, '用这些字做练字纸']]
- ✓ “这周听写的字”数到 4 个
- ✓ 错字本做出 1 张练字纸
- ✓ A4 大小：[1654, 2339]
- ✓ 练字纸存进相册
- ✓ 18 个字分成 2 张
- ✓ 2 张都存了
- ✓ 周报里能把错字排成练字纸
- ✓ 默认每次 20 分钟、休息 10 分钟
- ✓ 设置里能改时长
- ✓ 改成 15 分钟
- ✓ 没到时间不休息
- ✓ 差一点到时间时还能接着做
- ✓ 到时间，做完这一题就盖上休息画面
- ✓ 休息时记住做到哪一题、休息到几点
- ✓ 米迪说休息一下
- ✓ 大人提前结束休息，回到刚才那一题
- ✓ 还在休息时间里，回首页也是休息画面
- ✓ 休息时间到，出现“继续”
- ✓ 点继续回到首页
- ✓ 设成“不限”就不休息
- ✓ 还差一分钟：首页上米迪说出来，提示留 5 秒
- ✓ 做题时不打断这一题的读音
- ✓ 两题之间说“再玩一分钟”
- ✓ 说完接着出下一题
- ✓ 默认不限晚上时间
- ✓ 过了设定时间：首页盖上“该睡觉啦”
- ✓ 睡觉画面一屏放下
- ✓ 大人允许要先答乘法题
- ✓ 答对后今晚不再拦
- ✓ 当晚回首页也不再拦
- ✓ 做题时过了时间：这一题做完再盖上
- ✓ 时间改掉以后自动收起，回到刚才的题
- ✓ 设置里有“晚上几点以后不能用”，写明每个孩子分开设置
- ✓ 一上星空里有古诗儿歌：9 首
- ✓ 打开《咏鹅》
- ✓ 古诗页不用上下拖
- ✓ 没学过的字有拼音
- ✓ 读完一首诗，记下来了
- ✓ 读完页的按钮不小于 88px：[88, 88]
- ✓ 米迪先读一句给孩子听
- ✓ 回到星空，显示读过 1 次

<img src="img/v26_M__N_M_dicts.jpg" width="240"> <img src="img/v26_M__N_M_map.jpg" width="240"> <img src="img/v26_M__N_M_night.jpg" width="240"> <img src="img/v26_M__N_M_poem.jpg" width="240"> <img src="img/v26_M__N_M_poemfin.jpg" width="240"> <img src="img/v26_M__N_M_rest.jpg" width="240"> <img src="img/v26_M__N_M_restdone.jpg" width="240"> <img src="img/v26_M__N_M_set.jpg" width="240"> <img src="img/v26_M__N_M_sheet.jpg" width="240"> <img src="img/v26_M__N_M_sheet_raw.jpg" width="240"> <img src="img/v26_M__N_M_weekimg.jpg" width="240"> <img src="img/v26_M__N_M_weekimg_raw.jpg" width="240">

### ✓ 2.6 第二批：短句、词语游戏、拼字、累了就停、占格提示、题量不变、家长都能关 · 平板竖屏（110s）

- ✓ 第一天赶上复习日：照常学新字，有“出发”
- ✓ 有合适的句子才占复习题的位置
- ✓ 一课的字大多没学（满句拼音）就不出
- ✓ 句子里一个今天的新字都没有就不出
- ✓ 一课的字学了一半以上：航线里有一句话
- ✓ 句子里有今天的新字：天地人，你我他。 / 天地一二三
- ✓ 没学过的字不超过一半
- ✓ 短句页按钮都够大
- ✓ 短句在“读一读”这一站，不是新站
- ✓ 今天学的字标出来了
- ✓ 短句页不用上下拖
- ✓ 读对了自动进下一步
- ✓ 家长关掉“读一读带一句话”就没有短句
- ✓ 新玩法开不开，都不超过每天题量上限 44（关 40，开 40）
- ✓ 首页写的大约几分钟差不多（关 15 分钟，开 15 分钟）
- ✓ 词语小游戏（anti）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（anti）
- ✓ 不用上下拖（anti）
- ✓ 点错一对不算，晃一晃
- ✓ anti 做完进下一题
- ✓ 词语小游戏（abb）在航线里
- ✓ 在“打陨石”这一站
- ✓ 连一连：没学过的字标拼音
- ✓ 按钮都够大（abb）
- ✓ 不用上下拖（abb）
- ✓ 连错不算
- ✓ abb 做完进下一题
- ✓ 词语小游戏（sent）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（sent）
- ✓ 不用上下拖（sent）
- ✓ 顺序点错不算
- ✓ sent 做完进下一题
- ✓ 认识一上的字以后拼字能用：32 个字
- ✓ 1～2 道复习题换成拼字：1 道
- ✓ 复习字都拼不了时另挑能拼的字：[2, True, 2]
- ✓ 跳到拼字题
- ✓ 拼字页不用上下拖
- ✓ 拼字页按钮都够大
- ✓ 第一次拼错算一次答错（复习会早点再来）
- ✓ 拼错了话框里也有提示（关了读音也看得到）
- ✓ 拼对了显示“地”
- ✓ 拼完进下一题
- ✓ 擦掉重写：写对的那一格还在，没写的那格是空的（8529/0）
- ✓ 连错 3 题，米迪在这一题的画面上说休息一下（不加新画面）
- ✓ 过几秒回到首页，米迪请孩子先休息一下
- ✓ 做完航线后累了：首页请孩子休息，不催“再玩一会”，也不摆“还想学”
- ✓ 再回首页时一切照常
- ✓ 记下这天累了（周报里会提）
- ✓ 家长关掉“累了就停”就不提醒
- ✓ 照标准写：写在中间，大小合适
- ✓ 写小了、写大了都能看出来
- ✓ 偏右提示往左、偏下提示往上：写得有点偏，往左一点，写在格子中间。 / 写得有点偏，往上一点，写在格子中间。
- ✓ 没有笔画坐标就不说
- ✓ 家长关掉占格提示就不说
- ✓ 写偏了：格子里画出“应该在这里”、写的范围和箭头
- ✓ 虚线框上写着“应该在这里”
- ✓ 设置里的开/关都靠右对齐，不掉到下一行
- ✓ 开关齐全：['wgame', 'pin', 'sent', 'poems', 'pos', 'tired']
- ✓ 首页下面还是 4 个按钮
- ✓ 航线还是 4～5 站

<img src="img/v26b_P__B_P_pin.jpg" width="240"> <img src="img/v26b_P__B_P_pin_done.jpg" width="240"> <img src="img/v26b_P__B_P_posmark.jpg" width="240"> <img src="img/v26b_P__B_P_sent.jpg" width="240"> <img src="img/v26b_P__B_P_settings.jpg" width="240"> <img src="img/v26b_P__B_P_tired.jpg" width="240"> <img src="img/v26b_P__B_P_word_abb.jpg" width="240"> <img src="img/v26b_P__B_P_word_abb_done.jpg" width="240"> <img src="img/v26b_P__B_P_word_anti.jpg" width="240"> <img src="img/v26b_P__B_P_word_anti_done.jpg" width="240"> <img src="img/v26b_P__B_P_word_sent.jpg" width="240"> <img src="img/v26b_P__B_P_word_sent_done.jpg" width="240">

### ✓ 2.6 第二批：短句、词语游戏、拼字、累了就停、占格提示、题量不变、家长都能关 · 平板横屏（114s）

- ✓ 第一天赶上复习日：照常学新字，有“出发”
- ✓ 有合适的句子才占复习题的位置
- ✓ 一课的字大多没学（满句拼音）就不出
- ✓ 句子里一个今天的新字都没有就不出
- ✓ 一课的字学了一半以上：航线里有一句话
- ✓ 句子里有今天的新字：天地人，你我他。 / 天地一二三
- ✓ 没学过的字不超过一半
- ✓ 短句页按钮都够大
- ✓ 短句在“读一读”这一站，不是新站
- ✓ 今天学的字标出来了
- ✓ 短句页不用上下拖
- ✓ 读对了自动进下一步
- ✓ 家长关掉“读一读带一句话”就没有短句
- ✓ 新玩法开不开，都不超过每天题量上限 44（关 40，开 40）
- ✓ 首页写的大约几分钟差不多（关 15 分钟，开 15 分钟）
- ✓ 词语小游戏（anti）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（anti）
- ✓ 不用上下拖（anti）
- ✓ 点错一对不算，晃一晃
- ✓ anti 做完进下一题
- ✓ 词语小游戏（abb）在航线里
- ✓ 在“打陨石”这一站
- ✓ 连一连：没学过的字标拼音
- ✓ 按钮都够大（abb）
- ✓ 不用上下拖（abb）
- ✓ 连错不算
- ✓ abb 做完进下一题
- ✓ 词语小游戏（sent）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（sent）
- ✓ 不用上下拖（sent）
- ✓ 顺序点错不算
- ✓ sent 做完进下一题
- ✓ 认识一上的字以后拼字能用：32 个字
- ✓ 1～2 道复习题换成拼字：1 道
- ✓ 复习字都拼不了时另挑能拼的字：[2, True, 2]
- ✓ 跳到拼字题
- ✓ 拼字页不用上下拖
- ✓ 拼字页按钮都够大
- ✓ 第一次拼错算一次答错（复习会早点再来）
- ✓ 拼错了话框里也有提示（关了读音也看得到）
- ✓ 拼对了显示“地”
- ✓ 拼完进下一题
- ✓ 擦掉重写：写对的那一格还在，没写的那格是空的（8349/0）
- ✓ 连错 3 题，米迪在这一题的画面上说休息一下（不加新画面）
- ✓ 过几秒回到首页，米迪请孩子先休息一下
- ✓ 做完航线后累了：首页请孩子休息，不催“再玩一会”，也不摆“还想学”
- ✓ 再回首页时一切照常
- ✓ 记下这天累了（周报里会提）
- ✓ 家长关掉“累了就停”就不提醒
- ✓ 照标准写：写在中间，大小合适
- ✓ 写小了、写大了都能看出来
- ✓ 偏右提示往左、偏下提示往上：写得有点偏，往左一点，写在格子中间。 / 写得有点偏，往上一点，写在格子中间。
- ✓ 没有笔画坐标就不说
- ✓ 家长关掉占格提示就不说
- ✓ 写偏了：格子里画出“应该在这里”、写的范围和箭头
- ✓ 虚线框上写着“应该在这里”
- ✓ 设置里的开/关都靠右对齐，不掉到下一行
- ✓ 开关齐全：['wgame', 'pin', 'sent', 'poems', 'pos', 'tired']
- ✓ 首页下面还是 4 个按钮
- ✓ 航线还是 4～5 站

<img src="img/v26b_L__B_L_pin.jpg" width="240"> <img src="img/v26b_L__B_L_pin_done.jpg" width="240"> <img src="img/v26b_L__B_L_posmark.jpg" width="240"> <img src="img/v26b_L__B_L_sent.jpg" width="240"> <img src="img/v26b_L__B_L_settings.jpg" width="240"> <img src="img/v26b_L__B_L_tired.jpg" width="240"> <img src="img/v26b_L__B_L_word_abb.jpg" width="240"> <img src="img/v26b_L__B_L_word_abb_done.jpg" width="240"> <img src="img/v26b_L__B_L_word_anti.jpg" width="240"> <img src="img/v26b_L__B_L_word_anti_done.jpg" width="240"> <img src="img/v26b_L__B_L_word_sent.jpg" width="240"> <img src="img/v26b_L__B_L_word_sent_done.jpg" width="240">

### ✓ 2.6 第二批：短句、词语游戏、拼字、累了就停、占格提示、题量不变、家长都能关 · 手机（98s）

- ✓ 第一天赶上复习日：照常学新字，有“出发”
- ✓ 有合适的句子才占复习题的位置
- ✓ 一课的字大多没学（满句拼音）就不出
- ✓ 句子里一个今天的新字都没有就不出
- ✓ 一课的字学了一半以上：航线里有一句话
- ✓ 句子里有今天的新字：天地人，你我他。 / 天地一二三
- ✓ 没学过的字不超过一半
- ✓ 短句页按钮都够大
- ✓ 短句在“读一读”这一站，不是新站
- ✓ 今天学的字标出来了
- ✓ 短句页不用上下拖
- ✓ 读对了自动进下一步
- ✓ 家长关掉“读一读带一句话”就没有短句
- ✓ 新玩法开不开，都不超过每天题量上限 44（关 40，开 40）
- ✓ 首页写的大约几分钟差不多（关 15 分钟，开 15 分钟）
- ✓ 词语小游戏（anti）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（anti）
- ✓ 不用上下拖（anti）
- ✓ 点错一对不算，晃一晃
- ✓ anti 做完进下一题
- ✓ 词语小游戏（abb）在航线里
- ✓ 在“打陨石”这一站
- ✓ 连一连：没学过的字标拼音
- ✓ 按钮都够大（abb）
- ✓ 不用上下拖（abb）
- ✓ 连错不算
- ✓ abb 做完进下一题
- ✓ 词语小游戏（sent）在航线里
- ✓ 在“打陨石”这一站
- ✓ 按钮都够大（sent）
- ✓ 不用上下拖（sent）
- ✓ 顺序点错不算
- ✓ sent 做完进下一题
- ✓ 认识一上的字以后拼字能用：32 个字
- ✓ 1～2 道复习题换成拼字：1 道
- ✓ 复习字都拼不了时另挑能拼的字：[2, True, 2]
- ✓ 跳到拼字题
- ✓ 拼字页不用上下拖
- ✓ 拼字页按钮都够大
- ✓ 第一次拼错算一次答错（复习会早点再来）
- ✓ 拼错了话框里也有提示（关了读音也看得到）
- ✓ 拼对了显示“地”
- ✓ 拼完进下一题
- ✓ 擦掉重写：写对的那一格还在，没写的那格是空的（2360/0）
- ✓ 连错 3 题，米迪在这一题的画面上说休息一下（不加新画面）
- ✓ 过几秒回到首页，米迪请孩子先休息一下
- ✓ 做完航线后累了：首页请孩子休息，不催“再玩一会”，也不摆“还想学”
- ✓ 再回首页时一切照常
- ✓ 记下这天累了（周报里会提）
- ✓ 家长关掉“累了就停”就不提醒
- ✓ 照标准写：写在中间，大小合适
- ✓ 写小了、写大了都能看出来
- ✓ 偏右提示往左、偏下提示往上：写得有点偏，往左一点，写在格子中间。 / 写得有点偏，往上一点，写在格子中间。
- ✓ 没有笔画坐标就不说
- ✓ 家长关掉占格提示就不说
- ✓ 写偏了：格子里画出“应该在这里”、写的范围和箭头
- ✓ 虚线框上写着“应该在这里”
- ✓ 设置里的开/关都靠右对齐，不掉到下一行
- ✓ 开关齐全：['wgame', 'pin', 'sent', 'poems', 'pos', 'tired']
- ✓ 首页下面还是 4 个按钮
- ✓ 航线还是 4～5 站

<img src="img/v26b_M__B_M_pin.jpg" width="240"> <img src="img/v26b_M__B_M_pin_done.jpg" width="240"> <img src="img/v26b_M__B_M_posmark.jpg" width="240"> <img src="img/v26b_M__B_M_sent.jpg" width="240"> <img src="img/v26b_M__B_M_settings.jpg" width="240"> <img src="img/v26b_M__B_M_tired.jpg" width="240"> <img src="img/v26b_M__B_M_word_abb.jpg" width="240"> <img src="img/v26b_M__B_M_word_abb_done.jpg" width="240"> <img src="img/v26b_M__B_M_word_anti.jpg" width="240"> <img src="img/v26b_M__B_M_word_anti_done.jpg" width="240"> <img src="img/v26b_M__B_M_word_sent.jpg" width="240"> <img src="img/v26b_M__B_M_word_sent_done.jpg" width="240">

### ✓ 2.6 全面检查：降级、离线、多孩子、存档、跨午夜、家长锁、边界、流畅度 · 平板竖屏（60s）

- ✓ 没有读音也能画周报
- ✓ 老平板存不了相册时提示截图：这台平板的系统太老，存不了相册，请截图
- ✓ 没有语音识别时古诗页是“读好了”按钮
- ✓ 没有读音、没有识别也能读完一首诗
- ✓ 离线也能做练字纸
- ✓ 离线能打开古诗
- ✓ 全程没有联网请求：[]
- ✓ 新孩子用自己的设置和记录，不带哥哥的
- ✓ 妹妹的练字纸来源是空的
- ✓ 周报图片是妹妹的名字
- ✓ 妹妹在休息，切到哥哥不受影响
- ✓ 哥哥读过的诗还在
- ✓ 2.5.0 的进度、星星、心愿、故事都在
- ✓ 老存档用默认时长，不会一打开就休息
- ✓ 老听写记录（没有全部字）也能用写错的字做练字纸
- ✓ 备份码恢复后，读过的诗、时长设置、开关都在
- ✓ 周报按周一换周：2026-12-14 → 2026-12-21
- ✓ 跨过午夜，用的时间接着算，到 20 分钟照样休息
- ✓ 休息 10 分钟到了出现“继续”
- ✓ 乘法答错进不了家长区（时长设置、练字纸、周报都在里面）
- ✓ 答错乘法题不能提前结束休息
- ✓ 新孩子没有记录也能画周报
- ✓ 没有错字时练字纸按钮是灰的
- ✓ 没写字就点，提示“先写几个字”
- ✓ 记录很多也能画完周报：[1080, 2264]
- ✓ 200 个错字最多排 45 个、5 张：5 张
- ✓ 动画关键帧只改 transform、opacity：全部合规
- ✓ 2.6 新加的循环动画只用已有的轻量动画：['animation:bob 3s ease-in-out infinite', 'animation:float 3s ease-in-out infinite']

<img src="img/v26q_P__Q_P_bigweek.jpg" width="240"> <img src="img/v26q_P__Q_P_emptyweek.jpg" width="240"> <img src="img/v26q_P__Q_P_noaudio_poem.jpg" width="240">

### ✓ 一天的完整航线 · 平板竖屏（61s）

- ✓ 跑完没有报错

<img src="img/session_walkthrough_P__S_P_chest.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_dict-pin.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_finish.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_home2.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_learn-.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_quiz-listen.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_quiz-read.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_readfail.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_readmiss.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_sent-.jpg" width="240"> <img src="img/session_walkthrough_P__S_P_wrong.jpg" width="240">

### ✓ 一天的完整航线 · 平板横屏（59s）

- ✓ 跑完没有报错

<img src="img/session_walkthrough_L__S_L_chest.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_dict-pin.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_finish.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_home2.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_learn-.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_quiz-listen.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_quiz-read.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_readfail.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_readmiss.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_sent-.jpg" width="240"> <img src="img/session_walkthrough_L__S_L_wrong.jpg" width="240">

### ✓ 多个孩子 · 平板竖屏（57s）

- ✓ 存成多账号格式，1 个孩子
- ✓ 名字、星星、字卡、帽子都在
- ✓ 首页头像是“迪”，只有一个孩子时没有切换标记
- ✓ 进入新孩子设置页，有“不添加了”
- ✓ 读音速度、拼音设置照着第一个孩子
- ✓ 没填名字不能出发
- ✓ 首页换成“哥”，0 颗星星，出现切换标记
- ✓ 哥哥的课本进度是二年级上册
- ✓ 迪迪 54 颗星星
- ✓ 哥哥学的字不会出现在迪迪这里
- ✓ 迪迪还是一年级上册
- ✓ 记得上次是迪迪，2 个孩子都在
- ✓ 切到哥哥后重开，还是哥哥，进度在
- ✓ 列出 2 个孩子
- ✓ 家长区切到迪迪
- ✓ 有“复制全部孩子的备份码”
- ✓ 备份码：全部 2 个 / 单个是迪迪
- ✓ 删掉哥哥，只剩迪迪，最后一个不能删
- ✓ 全部备份码恢复出 2 个孩子
- ✓ 单人备份码只替换当前孩子
- ✓ 临时多了一个
- ✓ “不添加了”回到首页，还是 2 个
- ✓ 妹妹得了 18 颗星星，迪迪还是 54

<img src="img/accounts_P__A_P1_home.jpg" width="240"> <img src="img/accounts_P__A_P2_who.jpg" width="240"> <img src="img/accounts_P__A_P3_home2.jpg" width="240"> <img src="img/accounts_P__A_P4_who2.jpg" width="240"> <img src="img/accounts_P__A_P5_kids.jpg" width="240"> <img src="img/accounts_P__A_P6_who3.jpg" width="240">

### ✓ 再学几颗、提前探险、小测验 · 平板竖屏（189s）

- ✓ 航线做完后有“还想学”按钮：还想学？再点亮 1 颗新星星
- ✓ 第 1 次多学：又点亮了新星星！ ['learn:', 'quiz:listen', 'quiz:read']
- ✓ 多学不再开宝箱
- ✓ 结束页有“再点亮”
- ✓ 第 2 次后结束页没有“再点亮”
- ✓ 首页也没有了（今天用完 2 次）
- ✓ 多学点亮了新字：5 → 9
- ✓ 首页大按钮是“提前探险”：提前探险 识字3 口耳目手足 · 3 个新字
- ✓ 探险成功，课本进度还是第 0 课
- ✓ 星空里出现“提前探险”的星座
- ✓ 15 题，不重复，题型 ['listen', 'py', 'read']
- ✓ 记录：答对 10 / 15，错 五口三耳人
- ✓ 答错的字明天复习
- ✓ 测验答错不会插入重做题
- ✓ 20 题都是二年级的字，分布在 20 课（75–142）
- ✓ 全对：20 个二年级的字直接点亮
- ✓ 直接点亮的字是“亮星星”（3 级）
- ✓ 测验记录 2 行
- ✓ 课本进度里有“孩子自己选择多学”开关
- ✓ 家长关掉后首页没有“还想学”
- ✓ 拿到“测验小勇士”奖章

<img src="img/features_P__F_P1_done.jpg" width="240"> <img src="img/features_P__F_P2_extra.jpg" width="240"> <img src="img/features_P__F_P3_ahead_home.jpg" width="240"> <img src="img/features_P__F_P4_map.jpg" width="240"> <img src="img/features_P__F_P5_pick.jpg" width="240"> <img src="img/features_P__F_P6_testfin.jpg" width="240"> <img src="img/features_P__F_P7_testfin2.jpg" width="240"> <img src="img/features_P__F_P8_parent.jpg" width="240">

### ✓ 没声音、自由练习、摸底、返回键、按钮大小（96s）

- ✓ 跑完没有报错

<img src="img/edge_cases__E_judge.jpg" width="240"> <img src="img/edge_cases__E_placefin.jpg" width="240">

### ✓ 小游戏 · 平板横屏（77s）

- ✓ 跑完没有报错

<img src="img/games_L__G_L_feed0.jpg" width="240"> <img src="img/games_L__G_L_feed1.jpg" width="240"> <img src="img/games_L__G_L_feed2.jpg" width="240"> <img src="img/games_L__G_L_feed3.jpg" width="240"> <img src="img/games_L__G_L_feedeat.jpg" width="240"> <img src="img/games_L__G_L_feedwrong.jpg" width="240"> <img src="img/games_L__G_L_teach0.jpg" width="240"> <img src="img/games_L__G_L_teach1.jpg" width="240"> <img src="img/games_L__G_L_teachpick.jpg" width="240"> <img src="img/games_L__G_L_teachwin.jpg" width="240"> <img src="img/games_L__G_L_teachyes.jpg" width="240">

### ✓ 手指描一描 · 手机（16s）

- ✓ 跑完没有报错

<img src="img/trace_M__T_M_0.jpg" width="240"> <img src="img/trace_M__T_M_done.jpg" width="240"> <img src="img/trace_M__T_M_messy.jpg" width="240">

### ✓ 星空（23s）

- ✓ 跑完没有报错

<img src="img/starmap__MAP_L.jpg" width="240"> <img src="img/starmap__MAP_M.jpg" width="240"> <img src="img/starmap__MAP_P.jpg" width="240">

### ✓ 字从图画里变出来（12s）

- ✓ 跑完没有报错

<img src="img/morph__MO_a.jpg" width="240"> <img src="img/morph__MO_b.jpg" width="240"> <img src="img/morph__MO_c.jpg" width="240">

### ✓ 读给米迪听（语音识别界面）（26s）

- ✓ 跑完没有报错

<img src="img/asr_ui__A_learn_py.jpg" width="240"> <img src="img/asr_ui__A_read_mic.jpg" width="240"> <img src="img/asr_ui__A_right.jpg" width="240"> <img src="img/asr_ui__A_wrong.jpg" width="240">

### ✓ 首页各种屏幕尺寸（18s）

- ✓ 跑完没有报错

<img src="img/home_sizes__H_L.jpg" width="240"> <img src="img/home_sizes__H_M.jpg" width="240"> <img src="img/home_sizes__H_P.jpg" width="240"> <img src="img/home_sizes__H_P_friends.jpg" width="240">

### ✓ 救星星、复习积压时的新字数 · 平板竖屏（17s）

- ✓ 星空：48 颗快熄灭，按钮写“先救 15 颗”
- ✓ 救星星按钮不小于 88px：88
- ✓ 抽的 15 个都是快熄灭的字，做了算复习
- ✓ 救完 15 颗，还剩 33 颗（答错的明天再来）：33
- ✓ 完成页写救回几颗、还剩几颗，可以接着救
- ✓ “再救”按钮不小于 88px：88
- ✓ 救星星有星星拿
- ✓ 回到星空，数字真的变少了
- ✓ 全救完：星空全都亮起来
- ✓ 全救完，星空不再提示
- ✓ 10 题里 6 个快熄灭的算复习，其他只是练习
- ✓ 练完不再提示
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的

<img src="img/rescue_P__RS_P_fin.jpg" width="240"> <img src="img/rescue_P__RS_P_map.jpg" width="240">

### ✓ 救星星、复习积压时的新字数 · 平板横屏（18s）

- ✓ 星空：48 颗快熄灭，按钮写“先救 15 颗”
- ✓ 救星星按钮不小于 88px：88
- ✓ 抽的 15 个都是快熄灭的字，做了算复习
- ✓ 救完 15 颗，还剩 33 颗（答错的明天再来）：33
- ✓ 完成页写救回几颗、还剩几颗，可以接着救
- ✓ “再救”按钮不小于 88px：88
- ✓ 救星星有星星拿
- ✓ 回到星空，数字真的变少了
- ✓ 全救完：星空全都亮起来
- ✓ 全救完，星空不再提示
- ✓ 10 题里 6 个快熄灭的算复习，其他只是练习
- ✓ 练完不再提示
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的

<img src="img/rescue_L__RS_L_fin.jpg" width="240"> <img src="img/rescue_L__RS_L_map.jpg" width="240">

### ✓ 救星星、复习积压时的新字数 · 手机（15s）

- ✓ 星空：48 颗快熄灭，按钮写“先救 15 颗”
- ✓ 救星星按钮不小于 88px：88
- ✓ 抽的 15 个都是快熄灭的字，做了算复习
- ✓ 救完 15 颗，还剩 33 颗（答错的明天再来）：33
- ✓ 完成页写救回几颗、还剩几颗，可以接着救
- ✓ “再救”按钮不小于 88px：88
- ✓ 救星星有星星拿
- ✓ 回到星空，数字真的变少了
- ✓ 全救完：星空全都亮起来
- ✓ 全救完，星空不再提示
- ✓ 10 题里 6 个快熄灭的算复习，其他只是练习
- ✓ 练完不再提示
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的
- ✓ 选 10 个、积压 48：今天 5 个新字（以前 2 个）
- ✓ 题量最多 60
- ✓ 积压再多，每天也至少 5 个新字（自动、40 题、30 题都是）
- ✓ 家长自己选了每天最多 20 题，仍然照家长的

<img src="img/rescue_M__RS_M_fin.jpg" width="240"> <img src="img/rescue_M__RS_M_map.jpg" width="240">

### ✓ 真平板尺寸：每个画面一屏放下 · 华为平板横屏（101s）

- ✓ 首页（还没出发） 一屏放下
- ✓ 航线(pin) 0 learn/ 一屏放下
- ✓ 航线(pin) 5 quiz/listen 一屏放下
- ✓ 航线(pin) 12 quiz/pz 一屏放下
- ✓ 航线(pin) 13 quiz/teach 一屏放下
- ✓ 航线(pin) 14 quiz/read 一屏放下
- ✓ 航线(pin) 17 quiz/pic 一屏放下
- ✓ 航线(pin) 33 sent/ 一屏放下
- ✓ 航线(pin) 34 dict/ch 一屏放下
- ✓ 航线(word) 0 learn/ 一屏放下
- ✓ 航线(word) 5 quiz/listen 一屏放下
- ✓ 航线(word) 10 quiz/read 一屏放下
- ✓ 航线(word) 13 quiz/teach 一屏放下
- ✓ 航线(word) 16 word/ 一屏放下
- ✓ 航线(word) 21 quiz/pic 一屏放下
- ✓ 航线(word) 32 sent/ 一屏放下
- ✓ 航线(word) 33 dict/ch 一屏放下
- ✓ 词语小游戏 anti 一屏放下
- ✓ 词语小游戏 abb 一屏放下
- ✓ 词语小游戏 sent 一屏放下
- ✓ 首页（航线做完） 一屏放下
- ✓ 首页（累了停下） 一屏放下
- ✓ 谁在学习 一屏放下
- ✓ 小测验选择 一屏放下
- ✓ 听写选择 一屏放下
- ✓ 我的心愿 一屏放下
- ✓ 小故事 一屏放下
- ✓ 古诗 一屏放下
- ✓ 古诗读完 一屏放下
- ✓ 开宝箱 一屏放下
- ✓ 识字量测试 一屏放下
- ✓ 小测验 一屏放下
- ✓ 休息 一屏放下
- ✓ 该睡觉 一屏放下

<img src="img/scan_land_PL__S_PL_23.jpg" width="240"> <img src="img/scan_land_PL__S_PL_24.jpg" width="240"> <img src="img/scan_land_PL__S_PL_25.jpg" width="240"> <img src="img/scan_land_PL__S_PL_38.jpg" width="240"> <img src="img/scan_land_PL__S_PL_39.jpg" width="240"> <img src="img/scan_land_PL__S_PL_40.jpg" width="240"> <img src="img/scan_land_PL__S_PL_41.jpg" width="240"> <img src="img/scan_land_PL__S_PL_42.jpg" width="240"> <img src="img/scan_land_PL__S_PL_43.jpg" width="240"> <img src="img/scan_land_PL__S_PL_44.jpg" width="240"> <img src="img/scan_land_PL__S_PL_46.jpg" width="240"> <img src="img/scan_land_PL__S_PL_47.jpg" width="240">

### ✓ 真平板尺寸：每个画面一屏放下 · 华为平板竖屏（94s）

- ✓ 首页（还没出发） 一屏放下
- ✓ 航线(pin) 0 learn/ 一屏放下
- ✓ 航线(pin) 5 quiz/listen 一屏放下
- ✓ 航线(pin) 10 quiz/teach 一屏放下
- ✓ 航线(pin) 12 quiz/read 一屏放下
- ✓ 航线(pin) 20 quiz/pic 一屏放下
- ✓ 航线(pin) 21 quiz/pz 一屏放下
- ✓ 航线(pin) 33 sent/ 一屏放下
- ✓ 航线(pin) 34 dict/ch 一屏放下
- ✓ 航线(word) 0 learn/ 一屏放下
- ✓ 航线(word) 5 quiz/listen 一屏放下
- ✓ 航线(word) 12 quiz/teach 一屏放下
- ✓ 航线(word) 16 word/ 一屏放下
- ✓ 航线(word) 21 quiz/read 一屏放下
- ✓ 航线(word) 25 quiz/pic 一屏放下
- ✓ 航线(word) 32 sent/ 一屏放下
- ✓ 航线(word) 33 dict/ch 一屏放下
- ✓ 词语小游戏 anti 一屏放下
- ✓ 词语小游戏 abb 一屏放下
- ✓ 词语小游戏 sent 一屏放下
- ✓ 首页（航线做完） 一屏放下
- ✓ 首页（累了停下） 一屏放下
- ✓ 谁在学习 一屏放下
- ✓ 小测验选择 一屏放下
- ✓ 听写选择 一屏放下
- ✓ 我的心愿 一屏放下
- ✓ 小故事 一屏放下
- ✓ 古诗 一屏放下
- ✓ 古诗读完 一屏放下
- ✓ 开宝箱 一屏放下
- ✓ 识字量测试 一屏放下
- ✓ 小测验 一屏放下
- ✓ 休息 一屏放下
- ✓ 该睡觉 一屏放下

<img src="img/scan_land_PP__S_PP_23.jpg" width="240"> <img src="img/scan_land_PP__S_PP_24.jpg" width="240"> <img src="img/scan_land_PP__S_PP_25.jpg" width="240"> <img src="img/scan_land_PP__S_PP_38.jpg" width="240"> <img src="img/scan_land_PP__S_PP_40.jpg" width="240"> <img src="img/scan_land_PP__S_PP_41.jpg" width="240"> <img src="img/scan_land_PP__S_PP_42.jpg" width="240"> <img src="img/scan_land_PP__S_PP_43.jpg" width="240"> <img src="img/scan_land_PP__S_PP_44.jpg" width="240"> <img src="img/scan_land_PP__S_PP_46.jpg" width="240"> <img src="img/scan_land_PP__S_PP_47.jpg" width="240">

### ✓ 2.5：识字量测试、家长周报、字族、小故事 · 平板竖屏（28s）

- ✓ 首页有“我认识多少字？”提醒
- ✓ 结果页和记录：[{"d":"2026-12-24","n":690,"q":24}]
- ✓ 测试没改认字进度
- ✓ 结果页不用上下拖
- ✓ 本周页有天数和识字量曲线
- ✓ 本周页没有横向溢出
- ✓ 认“晴”时有青字一家，认识的亮着
- ✓ 认新字页不用上下拖
- ✓ 星空里第一单元下面有故事入口
- ✓ 故事页不用上下拖
- ✓ 读完一个故事，记下来了
- ✓ 拿到“小读者”奖章
- ✓ 回到星空

<img src="img/v25_P__V_P_family.jpg" width="240"> <img src="img/v25_P__V_P_level.jpg" width="240"> <img src="img/v25_P__V_P_story.jpg" width="240"> <img src="img/v25_P__V_P_storyfin.jpg" width="240"> <img src="img/v25_P__V_P_week.jpg" width="240">

### ✓ 2.5：识字量测试、家长周报、字族、小故事 · 平板横屏（25s）

- ✓ 首页有“我认识多少字？”提醒
- ✓ 结果页和记录：[{"d":"2026-12-24","n":690,"q":24}]
- ✓ 测试没改认字进度
- ✓ 结果页不用上下拖
- ✓ 本周页有天数和识字量曲线
- ✓ 本周页没有横向溢出
- ✓ 认“晴”时有青字一家，认识的亮着
- ✓ 认新字页不用上下拖
- ✓ 星空里第一单元下面有故事入口
- ✓ 故事页不用上下拖
- ✓ 读完一个故事，记下来了
- ✓ 拿到“小读者”奖章
- ✓ 回到星空

<img src="img/v25_L__V_L_family.jpg" width="240"> <img src="img/v25_L__V_L_level.jpg" width="240"> <img src="img/v25_L__V_L_story.jpg" width="240"> <img src="img/v25_L__V_L_storyfin.jpg" width="240"> <img src="img/v25_L__V_L_week.jpg" width="240">

### ✓ 2.5：识字量测试、家长周报、字族、小故事 · 手机（22s）

- ✓ 首页有“我认识多少字？”提醒
- ✓ 结果页和记录：[{"d":"2026-12-24","n":690,"q":24}]
- ✓ 测试没改认字进度
- ✓ 结果页不用上下拖
- ✓ 本周页有天数和识字量曲线
- ✓ 本周页没有横向溢出
- ✓ 认“晴”时有青字一家，认识的亮着
- ✓ 认新字页不用上下拖
- ✓ 星空里第一单元下面有故事入口
- ✓ 故事页不用上下拖
- ✓ 读完一个故事，记下来了
- ✓ 拿到“小读者”奖章
- ✓ 回到星空

<img src="img/v25_M__V_M_family.jpg" width="240"> <img src="img/v25_M__V_M_level.jpg" width="240"> <img src="img/v25_M__V_M_story.jpg" width="240"> <img src="img/v25_M__V_M_storyfin.jpg" width="240"> <img src="img/v25_M__V_M_week.jpg" width="240">

### ✓ 2.5：心愿单、连续天数、奖状 · 平板竖屏（33s）

- ✓ 首页点“家长”：问题框不显示多余的字
- ✓ 没有心愿时首页不显示心愿
- ✓ 平均每天 60 颗星
- ✓ 点常用心愿：周末去公园 420 颗（60×7），自动成为目标
- ✓ 自己写的心愿保存了（名字、价格、图）
- ✓ 价格乱填不保存
- ✓ 改价格
- ✓ 心愿单页没有横向溢出
- ✓ 首页显示离公园还差 120 颗
- ✓ 首页加了心愿后不溢出
- ✓ 点进“我的心愿”，三个心愿
- ✓ 目标星星不够时没有“换”按钮
- ✓ 选动画当目标，星星够了出现“换！”
- ✓ 我的心愿页不用上下拖
- ✓ 要家长确认（写着用 120 颗换什么，按钮是“确认”）
- ✓ 答错不扣星星
- ✓ 换了：可用星星 180，累计还是 300
- ✓ 外星朋友不会因为换东西走掉
- ✓ 弹出“换到啦！”
- ✓ 孩子能看到“等爸爸妈妈兑现”
- ✓ 还剩 180 颗，动画可以再换一次
- ✓ 首页星星显示可用的 180
- ✓ 周报里有这周换的心愿和没兑现的
- ✓ 点“已兑现”
- ✓ 删心愿
- ✓ 漏了一天，火苗还在
- ✓ 首页米迪说“昨天没来也没关系，火苗还在”
- ✓ 今天学完接着算第 6 天，记下用过一次
- ✓ 一周里漏第二次就重新开始
- ✓ 连着漏两天重新开始
- ✓ 周报里有“奖状”
- ✓ 画出奖状图片
- ✓ 安卓上按钮是“保存到相册”
- ✓ 保存到相册：把图片交给安卓，弹窗关掉
- ✓ 网页版可以下载奖状
- ✓ 识字量进步也能领奖状
- ✓ 再玩一会：一天最多得 30 颗
- ✓ 每天的任务不受限制；拿满后重读故事不再加
- ✓ 宝箱收齐后开出 5 颗星星，不再重复
- ✓ 老存档没有心愿字段时按空处理

<img src="img/wish_P__WS_P_cert.jpg" width="240"> <img src="img/wish_P__WS_P_certmodal.jpg" width="240"> <img src="img/wish_P__WS_P_edit.jpg" width="240"> <img src="img/wish_P__WS_P_got.jpg" width="240"> <img src="img/wish_P__WS_P_home.jpg" width="240"> <img src="img/wish_P__WS_P_parent.jpg" width="240"> <img src="img/wish_P__WS_P_parent0.jpg" width="240"> <img src="img/wish_P__WS_P_wishes.jpg" width="240">

### ✓ 2.5：心愿单、连续天数、奖状 · 平板横屏（35s）

- ✓ 首页点“家长”：问题框不显示多余的字
- ✓ 没有心愿时首页不显示心愿
- ✓ 平均每天 60 颗星
- ✓ 点常用心愿：周末去公园 420 颗（60×7），自动成为目标
- ✓ 自己写的心愿保存了（名字、价格、图）
- ✓ 价格乱填不保存
- ✓ 改价格
- ✓ 心愿单页没有横向溢出
- ✓ 首页显示离公园还差 120 颗
- ✓ 首页加了心愿后不溢出
- ✓ 点进“我的心愿”，三个心愿
- ✓ 目标星星不够时没有“换”按钮
- ✓ 选动画当目标，星星够了出现“换！”
- ✓ 我的心愿页不用上下拖
- ✓ 要家长确认（写着用 120 颗换什么，按钮是“确认”）
- ✓ 答错不扣星星
- ✓ 换了：可用星星 180，累计还是 300
- ✓ 外星朋友不会因为换东西走掉
- ✓ 弹出“换到啦！”
- ✓ 孩子能看到“等爸爸妈妈兑现”
- ✓ 还剩 180 颗，动画可以再换一次
- ✓ 首页星星显示可用的 180
- ✓ 周报里有这周换的心愿和没兑现的
- ✓ 点“已兑现”
- ✓ 删心愿
- ✓ 漏了一天，火苗还在
- ✓ 首页米迪说“昨天没来也没关系，火苗还在”
- ✓ 今天学完接着算第 6 天，记下用过一次
- ✓ 一周里漏第二次就重新开始
- ✓ 连着漏两天重新开始
- ✓ 周报里有“奖状”
- ✓ 画出奖状图片
- ✓ 安卓上按钮是“保存到相册”
- ✓ 保存到相册：把图片交给安卓，弹窗关掉
- ✓ 网页版可以下载奖状
- ✓ 识字量进步也能领奖状
- ✓ 再玩一会：一天最多得 30 颗
- ✓ 每天的任务不受限制；拿满后重读故事不再加
- ✓ 宝箱收齐后开出 5 颗星星，不再重复
- ✓ 老存档没有心愿字段时按空处理

<img src="img/wish_L__WS_L_cert.jpg" width="240"> <img src="img/wish_L__WS_L_certmodal.jpg" width="240"> <img src="img/wish_L__WS_L_edit.jpg" width="240"> <img src="img/wish_L__WS_L_got.jpg" width="240"> <img src="img/wish_L__WS_L_home.jpg" width="240"> <img src="img/wish_L__WS_L_parent.jpg" width="240"> <img src="img/wish_L__WS_L_parent0.jpg" width="240"> <img src="img/wish_L__WS_L_wishes.jpg" width="240">

### ✓ 2.5：心愿单、连续天数、奖状 · 手机（20s）

- ✓ 首页点“家长”：问题框不显示多余的字
- ✓ 没有心愿时首页不显示心愿
- ✓ 平均每天 60 颗星
- ✓ 点常用心愿：周末去公园 420 颗（60×7），自动成为目标
- ✓ 自己写的心愿保存了（名字、价格、图）
- ✓ 价格乱填不保存
- ✓ 改价格
- ✓ 心愿单页没有横向溢出
- ✓ 首页显示离公园还差 120 颗
- ✓ 首页加了心愿后不溢出
- ✓ 点进“我的心愿”，三个心愿
- ✓ 目标星星不够时没有“换”按钮
- ✓ 选动画当目标，星星够了出现“换！”
- ✓ 我的心愿页不用上下拖
- ✓ 要家长确认（写着用 120 颗换什么，按钮是“确认”）
- ✓ 答错不扣星星
- ✓ 换了：可用星星 180，累计还是 300
- ✓ 外星朋友不会因为换东西走掉
- ✓ 弹出“换到啦！”
- ✓ 孩子能看到“等爸爸妈妈兑现”
- ✓ 还剩 180 颗，动画可以再换一次
- ✓ 首页星星显示可用的 180
- ✓ 周报里有这周换的心愿和没兑现的
- ✓ 点“已兑现”
- ✓ 删心愿
- ✓ 漏了一天，火苗还在
- ✓ 首页米迪说“昨天没来也没关系，火苗还在”
- ✓ 今天学完接着算第 6 天，记下用过一次
- ✓ 一周里漏第二次就重新开始
- ✓ 连着漏两天重新开始
- ✓ 周报里有“奖状”
- ✓ 画出奖状图片
- ✓ 安卓上按钮是“保存到相册”
- ✓ 保存到相册：把图片交给安卓，弹窗关掉
- ✓ 网页版可以下载奖状
- ✓ 识字量进步也能领奖状
- ✓ 再玩一会：一天最多得 30 颗
- ✓ 每天的任务不受限制；拿满后重读故事不再加
- ✓ 宝箱收齐后开出 5 颗星星，不再重复
- ✓ 老存档没有心愿字段时按空处理

<img src="img/wish_M__WS_M_cert.jpg" width="240"> <img src="img/wish_M__WS_M_certmodal.jpg" width="240"> <img src="img/wish_M__WS_M_edit.jpg" width="240"> <img src="img/wish_M__WS_M_got.jpg" width="240"> <img src="img/wish_M__WS_M_home.jpg" width="240"> <img src="img/wish_M__WS_M_parent.jpg" width="240"> <img src="img/wish_M__WS_M_parent0.jpg" width="240"> <img src="img/wish_M__WS_M_wishes.jpg" width="240">

### ✓ 老存档升级 + 连续 3 天（190s）

- ✓ 跑完没有报错

<img src="img/three_days__D_day1_chest.jpg" width="240"> <img src="img/three_days__D_day1_home.jpg" width="240"> <img src="img/three_days__D_day1_reopen.jpg" width="240"> <img src="img/three_days__D_day2_chest.jpg" width="240"> <img src="img/three_days__D_day2_home.jpg" width="240"> <img src="img/three_days__D_day2_reopen.jpg" width="240"> <img src="img/three_days__D_day3_chest.jpg" width="240"> <img src="img/three_days__D_day3_home.jpg" width="240"> <img src="img/three_days__D_day3_reopen.jpg" width="240"> <img src="img/three_days__D_upgrade_home.jpg" width="240">
