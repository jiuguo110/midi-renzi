# CLAUDE.md

米迪认字：给小学孩子的太空主题认字 App（安卓原生，Java，完全离线），内置统编版小学语文一至五年级十册识字表（2905 字）。界面仍坚持让不识字的一年级孩子也能独立玩，同时支持多孩账号（如一年级 + 三年级共用一台华为 MatePad 11，2560×1600，竖屏为主）。面向用户的说明见 `README.md`，产品设计见 `产品设计.md`。

从 3.0.0 起是安卓原生程序，仓库里没有网页代码（html、js）。2.6.2 以前的网页版在标签 `v2.6.2` 里。原生版的说明见 `docs/原生版计划和对照清单.md`、`docs/原生版测试报告.md`。

## 语言和风格

- 界面文字、代码注释、提交信息、文档都用中文。
- 界面文字面向不识字的一年级孩子：短句、口语，重要提示要配读音（`Voice.say()`、`App.say()`）。
- git 作者：`jiuguo110`（邮箱 `jiuguo110@users.noreply.github.com`）。

## 目录

| 路径 | 内容 |
| --- | --- |
| `native/java/cn/midi/renzi/core/` | 只有逻辑，不依赖安卓：`Core` 存档、复习算法、每天的安排、勋章、干扰项；`Sess`/`Step` 一次任务；`DictL`/`Ink` 听写和按笔画判断；`Words` 词语游戏和拼字；`Sent` 短句、故事、古诗；`Reward` 星星、心愿单、奖状；`Week` 周报；`Rest` 使用时长和休息；`Lib` 读字库 |
| `native/java/cn/midi/renzi/ui/` | 画面：`Home` 首页，`Play`/`Learn`/`Quiz`/`Games`/`DictUi`/`SentUi` 做题，`End` 完成页，`Sky` 星空，`StoryUi` 故事古诗，`Badges`、`Wish`、`Tests`、`Parent`/`ParSet` 家长区，`Space`/`Fx` 星空背景和特效，`Voice` 朗读，`Ears` 录音识别，`Store` 存档和备份；`Box`/`St`/`Ui` 是搭界面的小工具 |
| `native/assets/n/` | 字库和矢量图：`chars.txt`、`data.json`、`strokes.bin` 由 `tools/build_*.py` 生成，**不要手改**；`art.txt` 每行“名字<Tab>svg”，直接改 |
| `native/debug/` | 调试包才有的测试接口 `Bridge` |
| `native/test/` | 测试：`Duizhao.java` 和 `golden/`（逻辑核对）、`shots/`（在电脑上点画面、截图） |
| `app/src/main/` | 清单、图标、离线语音识别（模型、运行库、`AsrCore`、`Endpointer`） |
| `tools/` | 字表源数据 `*_raw.py`、生成脚本 `build_*.py`（读写字库用 `ziku.py`）、`duizhao/` 逻辑核对、`nativetest/` 画面和模拟器测试 |

## 在哪里跑

**优先用本机（这台 Mac）**：打包（`bash build-native.sh`，约 10 秒）、逻辑核对、`adb` 装到平板实测，都直接在本机做。平板一般已经用 USB 连着，可以直接装。云端环境只在本机做不了时才用。

## 常用命令

```bash
# 试用包（和孩子的“米迪认字”并排装，互不影响）
VERSION_CODE=3 bash build-native.sh
# 正式包（盖在“米迪认字”上，用原来的钥匙；没有钥匙会停下）
MIDI_OFFICIAL=1 bash build-native.sh

# 改了字库的源数据以后，跑对应的一个（直接写进 native/assets/n/）
python3 tools/build_data.py        # 字表、课本，要 pip install pypinyin jieba
python3 tools/build_write.py       # 写字表；还有 build_stories.py、build_poems.py、build_sentences.py
python3 tools/build_strokes.py package    # 笔画：npm pack hanzi-writer-data 解包后
```

本机已装好 Android SDK 命令行工具（`~/Library/Android/sdk`，含 `build-tools/35.0.0` 和 `platforms/android-35`），脚本会自动找到。

## 测试

```bash
bash tools/duizhao/run.sh          # 改了 core/ 或字库必跑：2 万多步和存好的答案逐步比，约 1 分钟
bash tools/duizhao/run.sh 更新      # 故意改了规则，看过不一样的地方都是想要的，再存成新答案一起提交
BT=… ANDROID_JAR=… bash tools/nativetest/rob.sh 'Flow#fresh' 'Fit#land' 'Shots#kids@横'   # 改了画面：在电脑上点、截图
```

- GitHub Actions（`native.yml`）：推送时跑逻辑核对和画面测试；PR 标成“可以看了”再加三台平板模拟器（一天的任务、各个画面、从 2.6.2 升级）。
- 截图后要自己看一遍布局，脚本只能检查逻辑。

### 平板实测

- **平板连着时，优先在平板上测**。装试用包测，`MIDI_DEBUG=1` 的包带测试接口，`tools/nativetest/bridge.py` 可以问“现在是哪个画面、按钮在哪”，再用 adb 真的点。
- 版本号（`VERSION_CODE`）不能比平板上装着的低，不然系统提示“已存在更高版本”装不上。
- 平板用 USB 连 Mac，`adb devices` 能看到设备序列号。
- `adb install -r 米迪认字.apk` 时，华为平板会弹出安装确认，**必须有人在平板上点**。macOS 没有 `timeout`，用 `perl -e 'alarm 170; exec @ARGV' adb install -r ...` 限时。
- 正式包没有测试接口，只能截图加点击。`../_pad/` 里有辅助脚本：`shot.sh`（截图）、`tap.sh`（按截图坐标点击，截图宽 625）、`answer.py`（自动答测验）、`draw.py`（按笔画中线在格子里写字，测听写）。
- 流畅度：`adb shell dumpsys gfxinfo cn.midi.renzi reset`，操作一会儿后再看 `Janky frames`。首页应低于 5%。
- 实测新功能时，**新建一个测试孩子账号**，测完在家长区删掉，不要动真实孩子的进度。
- 先装试用包实测，用户说可以了再装正式包。装正式包前，先把平板“文档/米迪认字/midi-renzi-backup.json”拉到电脑上存一份，装完对一遍。
- 要退回旧的 2.6.2：`git switch --detach v2.6.2`，用原来的钥匙、比平板上更大的 `VERSION_CODE` 运行那里的 `build.sh`，直接盖上去，进度还在。
- 应用是 `singleTask`，只开一个页面。不要用 `am start -n` 打开后又从桌面打开来测“重开”，以前会叠出两个页面、互相覆盖存档。

## 设计规则（改界面时必须遵守）

- 一年级孩子不识字也能玩：每一屏米迪都会说话（`Play.frame()` 带米迪的话和读音），主按钮大，放在右下角。
- 答错不扣星、不出现红叉：被点的晃一晃，正确的发光，孩子点对了才继续。
- 孩子能点的按钮至少 88（画面测试会检查）；平板横屏、竖屏都要不用上下拖就看得到全部按钮（`Fit` 会检查）。
- 流畅度：星空背景限 30 帧，火箭在动时 60 帧；切到后台停下来。

## 数据和存档

- 存档是一个 JSON 字符串，存在 SharedPreferences `midi` 的 `state` 里，每次保存同步一份到“文档/米迪认字/midi-renzi-backup.json”。不认识的字段原样保留。
- 格式（2.1 起）：`{v:2, cur, kids:[孩子1, 孩子2…]}`。`S` 是当前孩子，`W` 是整个存档，`save()` 会把 `S` 写回 `W.kids[W.cur]`。`S.paint` 存当前装备的火箭涂装 ID（空字符串为默认红白火箭）。
- 老格式（只有一个孩子）在 `load()` 里自动升级成第一个孩子，**改存档结构时必须保证老存档能升级**，并跑 `tools/duizhao/run.sh` 和模拟器的“升级”测试。
- 2.1 的存档装回 2.0 或更早的版本会读不出进度。
- 难度 `level()`：0 轻松 / 1 标准 / 2 进阶 / 3 挑战 / 4 大师（只能手动选），没设（`S.settings.level` 为空）时按 `curGrade()` 自动选。听写的会写进度在 `S.wr`（和认字的 `S.cards` 分开），记录在 `S.dicts`。
- 2.5 新增存档字段（老存档没有时都按空处理）：`S.log[日期].wc` 这天答错的字 `{字: [次数, 错在哪, 混淆的字]}`（家长周报用）；`S.cards[字].cf` 和哪个字分不清（下次放进选项）；`S.levels` 识字量测试记录 `[{d, n, q}]`；`S.stories` 读过的故事 `{id: {d, n, last}}`；心愿单 `S.wishes [{id, name, ic, cost}]`、`S.goal`、`S.spent`（换掉的星星）、`S.redeems [{id, wid, name, ic, cost, d, done}]`；`S.graceAt` 上次用“漏一天”的日期；`S.log[日期].ps` 这天练习得的星星（每天上限 `PRACTICE_CAP`，发星星用 `giveStars()`）。**`S.stars` 是累计星星**（外星朋友、奖章按它算），孩子看到的星星数一律用 `starsLeft()`。识字量测试（`session.mode === 'level'`）不改 `S.cards`、不记每天答题数。
- 2.6 新增存档字段（老存档没有时都按空处理）：`S.poems` 读过的古诗儿歌 `{id: {d, n, last}}`；`S.stat.poems`、`S.stat.wgames`、`S.stat.sents` 次数；`S.useAcc` 这一次用了几秒、`S.useAt` 上次计时的时间、`S.restUntil` 休息到什么时候（毫秒，0 = 没在休息）；`S.nightOK` 大人允许哪一晚再用（日期）；`S.log[日期].tr` 这天“累了就停”的次数。新设置：`useMax`（每次最多用几分钟，默认 20，0 = 不限）、`restMin`（休息几分钟，默认 10）、`nightAt`（晚上几点以后不能用，从午夜算的分钟，0 = 不限）、`wgame`、`pin`、`sent`、`poems`、`pos`、`tired`（新玩法开关，没设 = 开）。
- 2.6.2 新增 `S.dayDone {d, n, r, w, N, npd}`：今天的航线已经做掉几个新字、复习、写字（`dayDone()`），中途退出再进来时 `plan()` 会扣掉。`dueList()` 先排 1～2 级的字（昨天刚学、刚答错），再按日期。“去救它们”是 `session.mode === 'rescue'`，算正式复习。
- 复习日（`reviewDay`，默认 0 = 周日，-1 = 不要）只复习、不学新字、不出 2.6 的新玩法；但这天没有可复习的字时（比如第一天）照常学新字（`isReviewDay()`）。
- 复习等级 0–6，间隔 `[0,1,2,4,7,15,30]` 天。新字优先从当前选定的课 `S.progress`（含预习下一课）+ 摸底标“不认识”的字（`k.l===0 && k.p`）+ 自定义字组出；往后跳课时弹窗三选一（设满级星球 / 先跳过 / 快速摸底），往回调到已全部点亮的课会自动暂停 `autoAdvance`；“多学”和“提前探险”不改课本进度。
- **高年级一键设满级星球**：选定较高册次时，可把前面册次未点亮的字设为 `{ l: 6, d: '' }`（`d` 为空，不进每日 `dueList()`，`nextLabel()` 显示“已掌握”；小测验答错会自动降 1 级并排进明天复习）。后续修改复习或统计逻辑时必须保留对 `!k.d` 的兼容。
- **字表顺序不可前插**：`S.progress` 存的是 `LESSONS` 下标，`tools/books_raw.py` 里 `1a`～`5b` 的顺序和课数不要往前插改，新增册次只能追加在末尾，否则老存档课本进度会错位。

## 签名钥匙

- 签名钥匙与 `keystore.properties` **不提交到仓库**（见 `.gitignore`），本机原钥匙备份在仓库外（`~/.android/midi-renzi.jks`），通过本地 `keystore.properties` 引用。
- 打正式包找不到原来的钥匙会直接停下。用新钥匙打的包装不上已经装了旧版的平板，只能卸载重装，进度会丢。发正式更新前务必确认本地 `keystore.properties` 指向原钥匙。

## Git 和发布

- 远程：`https://github.com/jiuguo110/midi-renzi.git`。主分支 `main`；旧版留在标签 `v1.4`、`v2.0-beta9`。
- 大改动先拉分支，测好再合并回 `main`。推送前先问用户。
- `米迪认字.apk`、`build-out/`、测试截图都不提交（见 `.gitignore`）。
- 这台 Mac 已通过 `gh auth login` 登录 `jiuguo110`，可直接 `git push`（需保持代理或 TUN 开启）。推送前先问用户。
- 发新版：
  1. 改 `build-native.sh` 里的 `OFFICIAL_CODE`（加 1）和 `OFFICIAL_NAME`，和标签对不上，自动打包会报错。
  2. 写 `docs/release-notes/v<版本号>.md`：中文更新说明，按“改了什么 / 升级说明”写给家长看，最后附 `compare/上个标签...这个标签` 链接。没有这个文件时，发布页只有 GitHub 自动生成的一行“Full Changelog”。
  3. 更新 README 的“当前版本”和标签表。
  4. 合并到 `main`，打标签 `git tag -a v<版本号>`，问过用户后推送 `main` 和标签。GitHub Actions（`.github/workflows/release.yml`）会编译、签名、建 Release 并上传 APK；Release 已存在时会补传 APK 并用说明文件更新说明。
