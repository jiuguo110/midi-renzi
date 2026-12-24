# CLAUDE.md

米迪认字：给小学孩子的太空主题认字 App（安卓 WebView 套壳 + 离线网页），内置统编版小学语文一至五年级十册识字表（2905 字）。界面仍坚持让不识字的一年级孩子也能独立玩，同时支持多孩账号（如一年级 + 三年级共用一台华为 MatePad 11，2560×1600，竖屏为主）。面向用户的说明见 `README.md`，产品设计见 `产品设计.md`。

**从 3.0.0 起，发给孩子用的是安卓原生版**（`native/`，Java，不用 WebView）。改功能、修问题都改 `native/`；`src/` 的网页版停在 2.6.2，只用来和原生版对逻辑。原生版的说明见 `docs/原生版计划和对照清单.md`、`docs/原生版测试报告.md`。下面讲 `src/`、WebView、`tools/webtest` 的内容都是网页版的。

## 语言和风格

- 界面文字、代码注释、提交信息、文档都用中文。
- 界面文字面向不识字的一年级孩子：短句、口语，重要提示要配读音（`speak()`）。
- git 作者：`jiuguo110`（邮箱 `jiuguo110@users.noreply.github.com`）。

## 目录

| 路径 | 内容 |
| --- | --- |
| `src/core.js` | 工具函数、字库和课本、存档（多个孩子）、复习算法、多学、小测验、勋章、读音、语音识别 |
| `src/ui.js` | 孩子的画面：首页“今日航线”、做题、学字、描红、宝箱、星空、奖章、谁在学习 |
| `src/reward.js` | 心愿单（`starsLeft()` 可用星星、孩子“我的心愿”画面、家长区心愿单标签）、连续天数每周可漏一天（`graceOK`/`nextStreak`）、奖状（canvas 画图，安卓 `AndroidStore.saveImage` 存相册） |
| `src/story.js` | 小故事阅读：解锁、逐句读给米迪听（语音识别比对）、读完奖励，存档 `S.stories` |
| `src/stories.js` | 小故事内容，自动生成：`python3 tools/build_stories.py`（原文在 `tools/stories_raw.py`，脚本会报每篇学过的字占比和要标拼音的字） |
| `app/src/main/assets/family.js` | 字族数据（形旁 + 声旁），自动生成：`python3 tools/build_family.py dictionary.txt`（Make Me A Hanzi，LGPL-3.0，单独文件，不并进 index.html） |
| `src/rest.js` | 使用时长和休息（`useTick()` 计时、`restGate()` 在两步之间拦下、`showRest()` 休息画面）、晚上几点以后不能用（`nightDue()`） |
| `src/print.js` | 周报存成图片（`drawWeekImg()`）、练字纸（`drawSheet()`），canvas 画图，安卓 `AndroidStore.saveImage` 存相册 |
| `src/words.js` | 词语小游戏（找朋友、连一连、排句子）和拼字，放在“打陨石”这一站，`todayGame()` 按天轮换 |
| `src/sent.js` | 读一读带一句话：`sentFor()` 挑含今天新字、没学过的字不超过一半的短句 |
| `src/sentences.js` | 短句内容，自动生成：`python3 tools/build_sentences.py`（原文在 `tools/sentences_raw.py`） |
| `src/poems.js` | 古诗和儿歌内容（一年级上册到二年级下册 31 首），跟读复用 `story.js` |
| `src/dict.js` | 听写：拼音（四线三格、拼一拼）、田字格按笔画自动判断（Hanzi Writer），会写进度 `S.wr`、听写记录 `S.dicts` |
| `src/write.js` | 每课要会写的字（写字表），自动生成：`python3 tools/build_write.py` |
| `src/parent.js` | 家长区（统计、课本进度、字表、测验记录、孩子账号、设置、使用建议）、按钮动作表 `ACT`、启动 |
| `src/engine.js` | PixiJS 太空背景、火箭、特效、音效 |
| `src/art.js` | 米迪和外星朋友的 SVG |
| `src/style.css` | 全部样式 |
| `src/data.js` | 字表数据，**自动生成，不要手改**（用 `tools/build_data.py`） |
| `tools/` | 字表源数据、生成脚本、打包脚本、自动测试 |
| `tools/webtest/` | Playwright 网页走查脚本 |
| `app/` | 安卓工程：`MainActivity.java`（WebView、`AndroidTTS`/`AndroidStore`/`AndroidASR` 桥、返回键、屏幕常亮），离线语音识别模型在 `app/src/main/assets/asr/` |
| `dist/米迪认字.html` | 合成后的离线网页（生成物，但要提交） |

## 在哪里跑

**优先用本机（这台 Mac）**：打包（`bash build.sh`，约 5 秒）、网页走查、`adb` 装到平板实测，都直接在本机做。平板一般已经用 USB 连着，可以直接装。云端环境只在本机做不了时才用。

## 常用命令

```bash
# 原生版：试用包（和孩子的“米迪认字”并排装，互不影响）
VERSION_CODE=3 bash build-native.sh
# 原生版：正式包（盖在“米迪认字”上，用原来的钥匙；没有钥匙会停下）
MIDI_OFFICIAL=1 bash build-native.sh

# 改了 src/ 之后：合成 dist/米迪认字.html 和 app/src/main/assets/index.html（两个都要提交）
python3 tools/build_html.py

# 改了写字表（tools/write_raw.py）之后
python3 tools/build_write.py
# 笔画数据（听写用，app/src/main/assets/strokes.js）：npm pack hanzi-writer-data 解包后
python3 tools/build_strokes.py package

# 改了字表（tools/books_raw.py、fix_words.txt、curated.txt）之后
python3 tools/build_data.py        # 需要 pip install pypinyin jieba

# 打包 APK（发新版本时同步改 build.sh 和 app/build.gradle 里的默认版本号）
bash build.sh
```

本机已装好 Android SDK 命令行工具（`~/Library/Android/sdk`，含 `build-tools/35.0.0` 和 `platforms/android-35`），`build.sh` 会自动识别，直接 `bash build.sh` 即可本地打包。

## 测试

改完代码，至少跑相关的网页走查，三种尺寸都要看：竖屏 `800 1280 P`、横屏 `1280 800 L`、手机 `390 844 M`。

```bash
cd tools/webtest
python3 session_walkthrough.py 800 1280 P   # 一天的完整航线
python3 accounts.py 800 1280 P              # 多个孩子
python3 features.py 800 1280 P              # 再学几颗、提前探险、小测验
python3 edge_cases.py                       # 没声音、自由练习、摸底、返回键、按钮大小
python3 games.py 1280 800 L; python3 trace.py 390 844 M; python3 starmap.py; python3 morph.py; python3 asr_ui.py; python3 home_sizes.py
python3 v25.py 800 1280 P                   # 2.5：识字量测试、家长周报、字族、小故事（也跑 L、M 尺寸）
python3 wish.py 800 1280 P                  # 2.5：心愿单、连续天数漏一天、奖状（也跑 L、M 尺寸）
python3 v26.py 800 1280 P                   # 2.6：周报图片、练字纸、休息和晚上时间、古诗跟读（也跑 L、M 尺寸）
python3 v26b.py 800 1280 P                  # 2.6：短句、词语游戏、拼字、累了就停、占格提示、题量不变（也跑 L、M 尺寸）
python3 v26q.py 800 1280 P                  # 2.6：降级、离线、多孩子、存档、跨午夜、家长锁、边界
python3 run_all.py 输出目录                  # 全部跑一遍（GitHub Actions 也跑这个），网页走查需要 pip install playwright pillow
SHARD=1/3 python3 run_all.py 输出目录        # 只跑三组里的第 1 组（GitHub Actions 分 3 组同时跑，再用 tools/ci/merge_web.py 合并）
git show v1.4:dist/米迪认字.html > old14.html && python3 three_days.py   # 老存档升级 + 连续 3 天
```

- 测试入口：`window.__midi`，例如 `__midi.cur()`、`__midi.S()`，以及 `__midi.run('任意表达式')`，它在应用内部作用域里执行。打包后的脚本在闭包里，`S`、`W` 这些变量不是全局的。
- 测试里用假的 `AndroidStore`、`AndroidTTS`、`AndroidASR`，写法照着已有脚本抄。
- 截图后要自己看一遍布局，脚本只能检查逻辑。
- 要快进时间（休息、跨午夜）用 `pg.clock.fast_forward()`，按计时器的间隔一段段跳；不要用 `pg.clock.run_for()` 跳几分钟，它会把太空背景一帧帧都画出来，CI 上一次要十几分钟。
- 新加的走查脚本加进 `run_all.py` 的 `TESTS`；要跑 30 秒以上的，在 `EST` 里写上大概秒数，分组时才平均。

### 平板实测

- **平板连着时，优先在平板上测**，不用先跑网页走查；网页走查留给 GitHub 自动测试，或者平板不在的时候。
- 测试版要能读状态：`VERSION_CODE`、`VERSION_NAME` 要和 `build.sh` 一致，不然系统提示“已存在更高版本”装不上。
- 平板用 USB 连 Mac，`adb devices` 能看到设备序列号。
- `adb install -r 米迪认字.apk` 时，华为平板会弹出安装确认，**必须有人在平板上点**。macOS 没有 `timeout`，用 `perl -e 'alarm 170; exec @ARGV' adb install -r ...` 限时。
- WebView 没开远程调试，只能截图加点击。`../_pad/` 里有辅助脚本：`shot.sh`（截图）、`tap.sh`（按截图坐标点击，截图宽 625）、`answer.py`（自动答测验）、`draw.py`（按笔画中线在格子里写字，测听写）。
- 流畅度：`adb shell dumpsys gfxinfo cn.midi.renzi reset`，操作一会儿后再看 `Janky frames`。首页应低于 5%。
- 实测新功能时，**新建一个测试孩子账号**，测完在家长区删掉，不要动真实孩子的进度。
- 先装试用包实测，用户说可以了再装正式包。装正式包前，先把平板“文档/米迪认字/midi-renzi-backup.json”拉到电脑上存一份，装完对一遍。
- 要退回网页版：`git switch --detach v2.6.2`，用原来的钥匙、比平板上更大的 `VERSION_CODE` 打包，直接盖上去，进度还在。
- 应用是 `singleTask`，只开一个页面。不要用 `am start -n` 打开后又从桌面打开来测“重开”，以前会叠出两个页面、互相覆盖存档。

## 设计规则（改界面时必须遵守）

- 一年级孩子不识字也能玩：每一屏米迪都会说话（`buddy()` 加 `speak()`），主按钮大，放在右下角。
- 答错不扣星、不出现红叉：被点的晃一晃，正确的发光，孩子点对了才继续。
- 孩子能点的按钮至少 88px（`edge_cases.py` 会检查）。
- `.tr`、`.s2`、`.tpick`、`.bpick`、`.mcheck`、`.jnote`、`.fpill`、`.rtag`、`.rankcard`、`.achc`、`.btab`、`.dresscard` 这类短类名、`data-a` 动作名（如 `mprior`、`jmaster`、`jskip`、`jplace`、`catchup`、`paint`、`btab`、`ddict`、`impf`），曾经撞过名（`.tr` 宝箱和进度条、`tpick` 测验和“米迪认错了”、`.center` 和 `.modal.center`）。新增前先 `grep` 一下。
- 手指描一描：`traceCov()` 返回 `{ cov, cell, done, prog }`，用 8×8 分格 + 2% 手指容差判定（`cov >= 0.85 && cell >= 0.9`），防止漏掉整笔就提前判完成。
- 流畅度：太空背景限 30 帧、分辨率 1、关抗锯齿；CSS 循环动画只动 `transform` 和 `opacity`，不要用 `box-shadow` 或 `filter` 做循环动画。

## 数据和存档

- 存档是一个 JSON 字符串，安卓里存在 `AndroidStore`（SharedPreferences），网页里存在 `localStorage` 的 `midi-renzi-v1`。
- 格式（2.1 起）：`{v:2, cur, kids:[孩子1, 孩子2…]}`。`S` 是当前孩子，`W` 是整个存档，`save()` 会把 `S` 写回 `W.kids[W.cur]`。`S.paint` 存当前装备的火箭涂装 ID（空字符串为默认红白火箭），换涂装时同时重绘首页小火箭和 PixiJS 飞船。
- 老格式（只有一个孩子）在 `load()` 里自动升级成第一个孩子，**改存档结构时必须保证老存档能升级**，并用 `accounts.py`、`three_days.py` 验证。
- 2.1 的存档装回 2.0 或更早的版本会读不出进度。
- 难度 `level()`：0 轻松 / 1 标准 / 2 进阶 / 3 挑战 / 4 大师（只能手动选），没设（`S.settings.level` 为空）时按 `curGrade()` 自动选。听写的会写进度在 `S.wr`（和认字的 `S.cards` 分开），记录在 `S.dicts`。
- 2.5 新增存档字段（老存档没有时都按空处理）：`S.log[日期].wc` 这天答错的字 `{字: [次数, 错在哪, 混淆的字]}`（家长周报用）；`S.cards[字].cf` 和哪个字分不清（下次放进选项）；`S.levels` 识字量测试记录 `[{d, n, q}]`；`S.stories` 读过的故事 `{id: {d, n, last}}`；心愿单 `S.wishes [{id, name, ic, cost}]`、`S.goal`、`S.spent`（换掉的星星）、`S.redeems [{id, wid, name, ic, cost, d, done}]`；`S.graceAt` 上次用“漏一天”的日期；`S.log[日期].ps` 这天练习得的星星（每天上限 `PRACTICE_CAP`，发星星用 `giveStars()`）。**`S.stars` 是累计星星**（外星朋友、奖章按它算），孩子看到的星星数一律用 `starsLeft()`。识字量测试（`session.mode === 'level'`）不改 `S.cards`、不记每天答题数。
- 2.6 新增存档字段（老存档没有时都按空处理）：`S.poems` 读过的古诗儿歌 `{id: {d, n, last}}`；`S.stat.poems`、`S.stat.wgames`、`S.stat.sents` 次数；`S.useAcc` 这一次用了几秒、`S.useAt` 上次计时的时间、`S.restUntil` 休息到什么时候（毫秒，0 = 没在休息）；`S.nightOK` 大人允许哪一晚再用（日期）；`S.log[日期].tr` 这天“累了就停”的次数。新设置：`useMax`（每次最多用几分钟，默认 20，0 = 不限）、`restMin`（休息几分钟，默认 10）、`nightAt`（晚上几点以后不能用，从午夜算的分钟，0 = 不限）、`wgame`、`pin`、`sent`、`poems`、`pos`、`tired`（新玩法开关，没设 = 开）。
- 2.6.2 新增 `S.dayDone {d, n, r, w, N, npd}`：今天的航线已经做掉几个新字、复习、写字（`dayDone()`），中途退出再进来时 `plan()` 会扣掉。`dueList()` 先排 1～2 级的字（昨天刚学、刚答错），再按日期。“去救它们”是 `session.mode === 'rescue'`，算正式复习。
- 复习日（`reviewDay`，默认 0 = 周日，-1 = 不要）只复习、不学新字、不出 2.6 的新玩法；但这天没有可复习的字时（比如第一天）照常学新字（`isReviewDay()`）。走查脚本开头要设 `S.settings.reviewDay=-1`，不然周日跑会失败。
- 复习等级 0–6，间隔 `[0,1,2,4,7,15,30]` 天。新字优先从当前选定的课 `S.progress`（含预习下一课）+ 摸底标“不认识”的字（`k.l===0 && k.p`）+ 自定义字组出；往后跳课时弹窗三选一（设满级星球 / 先跳过 / 快速摸底），往回调到已全部点亮的课会自动暂停 `autoAdvance`；“多学”和“提前探险”不改课本进度。
- **高年级一键设满级星球**：选定较高册次时，可把前面册次未点亮的字设为 `{ l: 6, d: '' }`（`d` 为空，不进每日 `dueList()`，`nextLabel()` 显示“已掌握”；小测验答错会自动降 1 级并排进明天复习）。后续修改复习或统计逻辑时必须保留对 `!k.d` 的兼容。
- **字表顺序不可前插**：`S.progress` 存的是 `LESSONS` 下标，`tools/books_raw.py` 里 `1a`～`5b` 的顺序和课数不要往前插改，新增册次只能追加在末尾，否则老存档课本进度会错位。

## 签名钥匙

- 签名钥匙与 `keystore.properties` **不提交到仓库**（见 `.gitignore`），本机原钥匙备份在仓库外（`~/.android/midi-renzi.jks`），通过本地 `keystore.properties` 引用。
- `build.sh` 找不到配置和钥匙时会生成一把新钥匙。用新钥匙打的包装不上已经装了旧版的平板，只能卸载重装，进度会丢。所以发正式更新前务必确认本地 `keystore.properties` 指向原钥匙。

## Git 和发布

- 远程：`https://github.com/jiuguo110/midi-renzi.git`。主分支 `main`；旧版留在标签 `v1.4`、`v2.0-beta9`。
- 大改动先拉分支，测好再合并回 `main`。推送前先问用户。
- `米迪认字.apk`、`build-out/`、测试截图都不提交（见 `.gitignore`）。
- 这台 Mac 已通过 `gh auth login` 登录 `jiuguo110`，可直接 `git push`（需保持代理或 TUN 开启）。推送前先问用户。
- 发新版：
  1. 改 `build-native.sh` 里的 `OFFICIAL_CODE`（加 1）和 `OFFICIAL_NAME`，和标签对不上，自动打包会报错。`build.sh`、`app/build.gradle` 是网页版的，不用改。
  2. 写 `docs/release-notes/v<版本号>.md`：中文更新说明，按“改了什么 / 升级说明”写给家长看，最后附 `compare/上个标签...这个标签` 链接。没有这个文件时，发布页只有 GitHub 自动生成的一行“Full Changelog”。
  3. 更新 README 的“当前版本”和标签表。
  4. 合并到 `main`，打标签 `git tag -a v<版本号>`，问过用户后推送 `main` 和标签。GitHub Actions（`.github/workflows/release.yml`）会编译、签名、建 Release 并上传 APK；Release 已存在时会补传 APK 并用说明文件更新说明。
