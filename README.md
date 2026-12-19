# 米迪认字

给小学孩子的太空主题认字游戏：跟着小外星人米迪坐火箭，每天认几个新字、复习快忘的字，读给米迪听。覆盖统编版小学语文一至五年级十册课本的识字表，共 2905 个字，完全离线运行。产品说明见 `产品设计.md`。

- **当前版本**：[v2.4.1](https://github.com/jiuguo110/midi-renzi/releases/latest)（`main` 分支）：覆盖小学 1–5 年级（10 册 2905 字）、每日 5 站航线（认新字 → 打陨石 → 读一读 → 写一写 → 开宝箱）、认字和写字连起来（今天认、当天看着写、第二天听写）、按年级控制每天题量、每周复习日、笔顺听写与难度分级、宇航员军衔与火箭换装、灵活切课、多孩账号、自动本地备份（卸载不丢）。
- **直接安装**：安卓平板或手机直接到 [Releases 页面](https://github.com/jiuguo110/midi-renzi/releases/latest) 下载 `米迪认字.apk` 安装即可，无需编译。
- **做法**：界面是一个离线网页（PixiJS 画太空背景），装在安卓 WebView 壳里；读音用平板自带的文字转语音，语音识别用 APK 自带的离线模型。
- **适用**：Android 5.0 及以上、64 位的平板或手机。纯血鸿蒙（HarmonyOS NEXT）装不了。

## 界面预览

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="230" alt="首页 5 站航线"><br><sub>首页 · 每日 5 站航线</sub></td>
    <td align="center"><img src="docs/screenshots/learn.png" width="230" alt="认新字"><br><sub>认新字 · 象形字与组词</sub></td>
    <td align="center"><img src="docs/screenshots/dict.png" width="230" alt="写一写听写"><br><sub>写一写 · 田字格笔顺听写</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/map.png" width="230" alt="我的星空"><br><sub>我的星空 · 课文星座进度</sub></td>
    <td align="center"><img src="docs/screenshots/badges.png" width="230" alt="我的奖章"><br><sub>我的奖章 · 宇航员军衔</sub></td>
    <td align="center"><img src="docs/screenshots/friends.png" width="230" alt="朋友与装扮"><br><sub>朋友与装扮 · 实时换装</sub></td>
  </tr>
</table>

## 快速开始

```bash
git clone https://github.com/jiuguo110/midi-renzi.git   # 仓库约 100MB，含 78MB 的语音识别模型
cd midi-renzi
open dist/米迪认字.html           # 先在电脑浏览器里玩一下（没有语音识别）
```

改代码只改 `src/` 和 `tools/`，然后运行 `python3 tools/build_html.py` 重新生成 `dist/米迪认字.html` 和 `app/src/main/assets/index.html`，再按下面的“重新打包”生成 APK。

## 分支和标签

| 名字 | 内容 |
| --- | --- |
| `main` 分支 | 最新版，平时都在这里改 |
| `v2.4.1` 标签 | 2.4.1：新增“大师”难度（同音字选词、数笔画、第几笔）；手机拼一拼、平板横屏做题页排版修复 |
| `v2.4.0` 标签 | 2.4：认字流程调整——只认的字找一找、要会写的字笔顺描红、当天看着写第二天听写、写错字辨形近字、每日题量上限、复习日、星空“会写了”、两周对一次学校进度、手机首页适配 |
| `v2.3.0` 标签 | 2.3 正式版：小学 1–5 年级、5 站航线带听写、成就与装扮系统、自动本地备份 |
| `v2.0-beta9` 标签 | 2.0 新界面，beta9 |
| `v1.4` 标签 | 1.4 旧界面：离线语音识别、读组词、语音动效、屏幕常亮 |

以后做大改动可以先拉一个新分支，测好了再合并回 `main`。

## 2.5 新功能（开发中，`feature/v2.5` 分支）

- **家长周报**：家长区第一个标签“本周”。这周学了几天（7 个小圆点）、新认识几个字、会写几个、答题答对比例、每天用时，和上周比；识字量曲线；这周反复出错的字和错在哪（和哪个字分不清、读错、听写写错）；下周米迪会怎么安排（只写应用真的会做的事）。答错时记下和哪个字分不清，下次打陨石会把这两个字放在一起考，认对了就不再特意考。
- **识字量测试**：小测验里的“我认识多少字？”，按课本 10 册分 10 档，每档抽 6 个字，听音在长得像的字里找；连续两档答对不到一半就停，大约 5 分钟。估算时扣掉了蒙对的可能（4 选 1）。孩子看到火箭飞到多高（云朵 50 / 月亮 300 / 火星 800 / 木星 1600 / 银河 2900 字），家长在周报和测验记录里看到每次的结果。测试不改认字进度，也不算进每天的答题记录。做完当天航线后，首页每月提醒一次。
- **字族识字**：认新字时，形声字拆成“形旁管意思 + 声旁管读音”（如 晴 = 日 太阳 + 青），下面一排“青字一家”：认识的亮着，今天学的发光，没学的暗着也能点着听。大师难度加“字族辨字”题：清晴请情里听音找一个。字族数据在单独的 `family.js` 里（见“许可”）。
- **小故事阅读**：一年级上下册每个单元一篇原创短故事（共 16 篇），尽量只用学过的字，没学过的字头上标拼音。一个单元的星星全点亮就解锁：结束页和“我的星空”里那个单元下面都有入口。一句一句读给米迪听（离线语音识别），读对的字变金色；读两次还没听清也不为难孩子，接着读下一句。没有语音识别时，读完点“读好了”。第一次读完 3 颗星，再读 1 颗星。
- **新奖章**：火箭测高（测一次识字量）、小读者（读完一个故事）、故事大王（读完 8 个不同的故事）。

## 2.2 难度和 2.3 听写

- **难度**（家长区 → 设置，每个孩子单独设）：按年级 / 轻松 / 标准 / 进阶 / 挑战。默认按课本年级：一二年级标准，三四年级进阶，五年级挑战。进阶以上：干扰项用同音、近音、形近字；新题型“组词补字”“看字选拼音（分声调）”“多音字”（二年级以上）。轻松：每天最多 3 个新字，做题一直显示拼音。
- **听写**（首页“听写”）：范围有这一课 / 这个单元 / 写错过的字。
  - 一年级上册先听写拼音：“拼一拼”（选声母、韵母、声调，自动判断）或在四线三格里手写（对答案）。
  - 汉字写在田字格里，**按笔画自动判断对错，也检查笔顺**（[Hanzi Writer](https://github.com/chanind/hanzi-writer)，MIT；笔画数据 hanzi-writer-data / Make Me A Hanzi，Arphic Public License，见 `vendor/`）。一二年级“轻松”“标准”可以“偷看一下”；二年级以上或进阶以上报词语。
  - “不会写”时米迪示范一遍再照着写。会写的进度单独记（`S.wr`），写错的过一两天再听写。家长区“听写本”有记录和错字本。
- **写字表数据**：`tools/write_raw.py`（来源 xgzb.top，按页面标注字数核对过；一年级按课分好），`tools/build_write.py` 生成 `src/write.js`（二年级以上按识字表自动对齐到课，个别字可能差一两课）。笔画数据：`python3 tools/build_strokes.py <hanzi-writer-data 解包目录>` 生成 `app/src/main/assets/strokes.js`（约 5MB，第一次听写时才加载）。

## 2.1 新功能

- **覆盖小学一至五年级（10 册，2905 字）**：内置统编版小学语文一上至五下全部十册书后识字表；星空、字表改为“年级 + 上/下册”两级切换；高年级孩子设置进度时，可一键把前面册次的字直接设为满级星球（已掌握、不安排日常复习，需要抽查时用小测验）。
- **多个孩子**：首页点左上角的头像，选“谁在学习”。每个孩子的课本进度、星星、宝箱收藏、复习安排、测验记录都是分开的。添加孩子要过家长算术题；家长区新增“孩子账号”页，可以切换、删除。老存档自动变成第一个孩子。备份码可以只备份当前孩子，也可以一次备份全部孩子。
- **孩子自己选择多学**：做完当天航线后，首页出现“还想学？再点亮 3 颗新星星”，每天最多 2 次。这一课的字学完了（关了自动进下一课时），就“提前探险”下一课，课本进度不变；提前学过的字在星空里显示成“提前探险”的星座。家长可以在“课本进度”里关掉。
- **小测验**：首页“小测验”，可以测“学过的字”（15 题，优先抽错过的、快忘的）或“X 年级的字”（课本里均匀抽 20 题，包括还没在应用里学过的）。题型有听音找字、看拼音找字、读组词（有语音识别时）。孩子那边不显示分数，答错时正确的字会发光。测完后：学过但答错的字明天复习；没学过但认识的字直接点亮成亮星星。家长区新增“测验记录”页：每次的范围、正确率、答错的字，以及各年级课本的字点亮了多少。

注意：2.1 的存档格式改成了多个孩子，装回 2.0 或更早的版本会读不出进度。要降级，先在家长区复制备份码。

## 2.0 新版

按设计稿 https://claude.ai/artifact/WBkef5xoGyq6dbnLCY4tzp 改的新界面，核心是“一年级孩子不识字也能玩”：

- **首页“今日航线”**：米迪说出今天要做什么（点米迪再听），4 站航线：认新字 → 打陨石 → 读一读 → 开宝箱，一个大“出发”按钮。
- **做题页**：顶上是回基地、航线进度和星星；米迪在左下角陪着，每一屏都会说提示；主按钮在右下角。
- **认新字**：大字卡点一下读字，组词卡点一下读词；日 月 山 人 木 水 火 口 目会从图画变成字；然后练一练：要会写的字（带“✏️要会写”标签）看笔顺动画再跟着描，只要求认的字在词里“找一找”（家长区可关）。
- **写一写**：今天新认识的要会写的字先“看着写”（不计成绩）；第二天正式听写，优先写前 1～3 天认识的字，只写已经认识的字。听写写错的字，第二天在打陨石里用长得像的字辨一辨。
- **难度**：轻松、标准、进阶、挑战、大师五档（按年级自动选最高到挑战）。“大师”要家长手动选，在挑战的基础上多四种题：同音字选词（晴天/情天/清天）、字族辨字（清晴请情里找一个）、数一数这个字有几笔、红色的这一笔是第几笔。
- **每天题量**：按年级设上限（一年级 25 题、二年级 30 题、三年级以上 36 题，家长可改），超出的复习字顺延到明天；家长区“设置”里能看到今天大约几分钟。
- **复习日**：默认每周日不学新字，只复习、多写几个、把不牢的字擦亮（家长区可改为周六或关闭）。
- **我的星空**：听写写对过的字，星星右下角有一支小铅笔，表示“会写了”。
- **对一下学校进度**：每两周家长按钮上会出现红点，进家长区确认一下学校学到哪一课。
- **打陨石 / 飞碟 / 喂外星朋友**：没有文字提示，大耳朵按钮再听一遍；喂外星朋友是把字糖果拖进嘴里。按天轮换。没有声音时变成“看拼音找字”。
- **米迪认错了，你来教**：复习时每天最多 2 次，米迪把字故意读成形近字，孩子纠正他。
- **读一读**：组词大卡 + 大圆麦克风；“大人帮忙”点开才有“读对了/还不会”。
- **答错不扣星、不出现红叉**：被点的晃一晃，正确的发光，米迪再读一遍。
- **开宝箱**：每天随机开出帽子、贴纸或火箭涂装；帽子会戴在米迪头上。外星朋友页里有宝箱收藏。
- **我的星空**：每课是一个星座，亮度表示记得多牢；该复习的字会变暗闪烁（快熄灭了），可以一键“去救它们”。
- **学完一课自动进入下一课**（家长区 → 学习进度，可关）。

想装回 1.4 旧版：`git switch --detach v1.4`，再 `./build.sh` 重新打包安装；用完 `git switch main` 回来。

### 2.0 各测试版

| 版本 | 改了什么 |
| --- | --- |
| beta | 首页改成“今日航线” |
| beta2 | 做题页、读一读、开宝箱换成新设计 |
| beta3 | 星座星图、快熄灭的星星、米迪认错了你来教、喂外星朋友 |
| beta4 | 手指描一描、学完自动进下一课、宝箱收藏 |
| beta5 | 字从图画里变出来；家长区可关手指描一描 |
| beta6 | 没有声音时也有小游戏（看拼音找字） |
| beta7 | 考考爸爸妈妈；修月亮贴纸、宝箱盖挡住星星数 |
| beta8 | 奖章页换成新样式的顶栏 |
| beta9 | 解决平板上卡顿（见下） |

### 流畅度（beta9）

在 MatePad 11 上用 `adb shell dumpsys gfxinfo cn.midi.renzi` 量掉帧比例：首页 64% → 0.6%，认新字 43% → 2.8%，星空滑动、喂外星朋友都在 1% 以下。做法：太空背景用 1 倍分辨率、关抗锯齿、限制 30 帧，星星数量减少，CSS 动画只动 `transform`/`opacity`，切到后台时暂停绘制。以后加动画也照这个规矩，不要用 `box-shadow`、`filter` 做循环动画。

## 网页自动走查

`tools/webtest/` 里是 Playwright 脚本，直接打开 `dist/米迪认字.html`，用假的朗读/语音识别把整个流程点一遍，截图放在当前目录：

```bash
pip install playwright && playwright install chromium
cd tools/webtest
python3 session_walkthrough.py 800 1280 P   # 一天的完整航线（竖屏）
python3 games.py 1280 800 L                 # 米迪认错了你来教、喂外星朋友（横屏）
python3 trace.py 390 844 M                  # 手指描一描（手机尺寸）
python3 accounts.py 800 1280 P              # 多个孩子：老存档升级、添加、切换、删除、备份
python3 features.py 800 1280 P              # 再学几颗、提前探险、小测验、测验记录
python3 edge_cases.py                       # 没有声音、自由练习、摸底、返回键、按钮大小
python3 starmap.py; python3 morph.py; python3 asr_ui.py; python3 full_flow.py 800 1280 P
git show v1.4:dist/米迪认字.html > old14.html && python3 three_days.py   # 1.4 存档升级 + 连续 3 天
```

## 装到平板上

APK 不放进 git（见 `.gitignore`），要先按“重新打包”生成 `米迪认字.apk`。平板用 USB 连着电脑时，最省事的是 `adb install -r 米迪认字.apk`；华为平板会在屏幕上弹出安装确认，要有人点一下。

不用数据线时：

1. 把 `米迪认字.apk` 发到平板，用 QQ、网盘、数据线都可以。用微信发时文件名可能变成 `米迪认字.apk.1`，改回 `.apk` 就行。
2. 点开安装。提示“未知来源应用”时按提示允许。
   **华为平板**：如果开着“纯净模式”，要先在“设置”里搜索“纯净模式”并退出，才能安装应用商店以外的应用。纯血鸿蒙（HarmonyOS NEXT / 5.0 以后）装不了 APK，可以在“设置 → 关于平板”里看系统版本。
3. 第一次打开，家长填孩子名字，选“学校学到哪一课”，然后建议做一次快速摸底。

## 读音

读音来自平板自带的“文字转语音”。到 **家长 → 设置** 按“试听”检查：

- 能读出“天，天空的天”就正常。
- 提示语音引擎不支持中文：在平板“设置”里搜索“文字转语音”，选择或下载中文语音。
- 实在没有中文语音：关掉读音，听音题会换成“读给爸爸妈妈听”。

## 语音识别（米迪听你读）

读字题里有麦克风按钮，孩子按一下读出来，米迪听出读对了就自动算对；没听对不算错，大人还可以按“读对了/还不会”。

- 第一次按麦克风，平板会问能不能使用麦克风，请选“允许”。
- 开了语音识别时，读字题会在大字下面显示一个组词（比如“人”显示“大**人**”），请孩子读这个词。两个字的词比单个字好认得多，所以判断更准。
- 从 1.2 版起，APK 里自带离线语音识别（不用联网，也不依赖平板系统的识别服务），所以安装包大约 93MB。
- 每次打开应用后第一次用，米迪要花几秒“准备耳朵”（加载模型），按钮上会显示“米迪在准备耳朵…”。
- 到 **家长 → 设置** 按“米迪听你读”旁边的“试一试”，说一个词，看米迪听到了什么。
- 按下麦克风后，按钮变成跟着声音跳动的声波，周围有光圈随音量变大变小；读完后变成跳动的小点，表示“米迪在想”。
- 只支持 64 位平板（华为 MatePad 11 是 64 位的，没问题）。
- 离线识别加载失败时，会改用平板系统自带的识别服务；也没有的话，麦克风按钮自动隐藏，读字题照旧由大人判断。
- 不想用可以在设置里关掉。

## 屏幕常亮

应用打开时屏幕一直亮着，不会自动休眠锁屏（从 1.4 版起）。切到别的应用、回到桌面或按电源键后，平板照常休眠。

## 拼音

默认“学习时显示”：新字、星空、星图、组词都标拼音，做题时不显示、答完再显示。可以在 **家长 → 设置 → 拼音** 改成“全部显示”或“不显示”。

## 进度和备份

- 进度存在应用里。**卸载会删除进度**，卸载或换平板前，先在 **家长 → 设置** 复制备份码，用微信发给自己存好。
- 用同一把签名钥匙打包的新版本可以直接覆盖安装，进度不会丢。

## 文件

| 文件 | 用途 |
| --- | --- |
| `米迪认字.apk` | 安装包（打包生成，不在 git 里） |
| `dist/米迪认字.html` | 网页版，电脑或平板浏览器直接打开就能用 |
| `keystore.properties` | 本地签名配置（不在 git 里，指定 `storeFile`/`storePassword`/`keyAlias`/`keyPassword`）；未配置时首次打包会在本地自动生成钥匙 |
| `tools/webtest/` | 网页自动走查脚本（Playwright） |
| `tools/asr_device_test.py` | 在平板上自动测语音识别 |
| `src/` | 源代码：`style.css` 样式，`art.js` 米迪和外星朋友，`core.js` 字库和复习算法，`engine.js` 游戏引擎和音效，`ui.js` 孩子的画面，`parent.js` 家长区，`data.js` 字表（自动生成） |
| `tools/books_raw.py` | 一至五年级十册识字表，按单元和课 |
| `tools/build_data.py` | 生成 `src/data.js`：拼音、组词、多音字（需要 `pip install pypinyin jieba`） |
| `tools/fix_words.txt`、`curated.txt` | 人工校对的组词、拼音、记忆小故事、图片 |
| `tools/build_html.py` | 把源文件和 PixiJS 合成一个离线网页 |
| `tools/make_icons.py` | 用米迪的矢量图生成应用图标（需要 playwright） |
| `vendor/pixi.min.js` | PixiJS 7.4.2（MIT 许可） |
| `app/` | 安卓项目：`MainActivity.java` 是 WebView 套壳、读音接口、存储接口和返回键 |

## 重新打包

```bash
# 改了字表时
python3 tools/build_data.py
# 合成网页并打包 APK（自动找 ~/Library/Android/sdk，其他位置用 BT、ANDROID_JAR 指定）
bash build.sh
```

## 发布新版本

1. 把 `build.sh` 和 `app/build.gradle` 里的 `versionCode` 加 1，`versionName` 改成新版本号（例如 `2.3.1`）。
2. 提交后打标签并推送：

   ```bash
   git tag v2.3.1
   git push origin main v2.3.1
   ```

3. GitHub Actions（`.github/workflows/release.yml`）会在云端编译、签名，并把 `midi-renzi-v2.3.1.apk` 发布到 Releases。标签和 `versionName` 不一致、或者 `build.sh` 和 `app/build.gradle` 的版本号不一致时，工作流会直接报错。签名用的钥匙存在仓库的 Actions Secrets 里（`KEYSTORE_BASE64`、`KEYSTORE_PASS`、`KEY_ALIAS`、`KEY_PASS`）。

需要：Android SDK 的 build-tools（用到 `aapt2`、`d8`、`apksigner`、`zipalign`）和 platform 35 的 `android.jar`，JDK 11 及以上，Python 3。

**签名钥匙**：仓库不含私钥。第一次运行 `build.sh` 会在本地自动生成一把 `midi.jks`（已被 `.gitignore` 忽略），或者在仓库根目录创建 `keystore.properties`（填 `storeFile`、`storePassword`、`keyAlias`、`keyPassword`）指向你自己的签名钥匙。**请自行备份好你的签名钥匙**——换新钥匙打的包无法覆盖安装旧版，只能卸载重装（卸载前先在家长区复制备份码）。版本号也要同步改 `build.sh` 和 `app/build.gradle` 里的默认值。

也可以用 Android Studio 打开这个文件夹，选 Build → Build APK(s)。打包前先运行 `python3 tools/build_html.py`，把网页更新进 `app/src/main/assets/index.html`。工程已设置成用 `midi.jks` 签名，并使用 Android Gradle Plugin 8.5.2；没有附带 Gradle Wrapper，Android Studio 会提示使用本机 Gradle。Gradle 工程文件没有在打包环境里实际运行过，`米迪认字.apk` 是用 `build.sh` 打包并校验过的。

## 加课外字或六年级生字

在 `tools/books_raw.py` 的 `BOOKS` 里按同样格式加一册（册编号、册名、单元、课名、字），然后运行 `tools/build_data.py` 和 `build.sh`。家长也可以直接在应用的“课本进度 → 自定义字组”里添加。

## 离线语音识别用到的开源项目

- 识别引擎：[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) v2.0.4（Apache 2.0 许可，见 `LICENSE-sherpa-onnx`）。Java 接口代码在 `app/src/main/java/com/k2fsa/sherpa/onnx/`，安卓原生库在 `app/src/main/jniLibs/arm64-v8a/`。
- 识别模型：Paraformer 中文小模型 int8 版（来自 FunASR / ModelScope，sherpa-onnx 转换版本），在 `app/src/main/assets/asr/`。
- 自己写的部分：`AsrCore.java`（调用识别器）、`Endpointer.java`（按音量判断孩子开始说话、说完了）、`MainActivity.java` 里的录音和桥接。

## 许可

本项目自己编写的代码采用 [MIT 许可](LICENSE)。仓库里的第三方组件和数据沿用各自的许可：

| 组件 | 许可 | 许可文件 |
| --- | --- | --- |
| PixiJS 7.4.2 | MIT | `vendor/PIXI-LICENSE` |
| Hanzi Writer | MIT | `vendor/LICENSE-hanzi-writer` |
| 笔画数据 hanzi-writer-data（源自 Make Me A Hanzi） | Arphic Public License | `vendor/ARPHICPL-hanzi-writer-data.txt` |
| 字族数据 `family.js`（Make Me A Hanzi 的 dictionary.txt，源自 Unihan 和 CJKlib） | LGPL-3.0 | `vendor/LGPL-makemeahanzi-dictionary.txt` |
| sherpa-onnx | Apache 2.0 | `app/src/main/java/com/k2fsa/sherpa/onnx/LICENSE-sherpa-onnx` |
| Paraformer 中文语音识别模型（FunASR / ModelScope） | 以模型原始发布方的许可为准 | — |

字表按统编版小学语文课本的识字表、写字表整理，仅供家庭学习使用。小故事（`tools/stories_raw.py`）是本项目原创，和项目代码一样用 MIT 许可。

字族数据单独放在 `app/src/main/assets/family.js`，没有并进 `index.html`，可以按 LGPL 单独替换：下载新的 `dictionary.txt` 后运行 `python3 tools/build_family.py dictionary.txt` 重新生成。

## 在平板上自动测试语音识别（不用人开口）

平板用 USB 连好 Mac，能用 `adb devices` 看到，装好 1.3 及以上版本后运行：

```bash
python3 tools/asr_device_test.py          # 默认测 24 个字，第一次生成音频要几分钟
python3 tools/asr_device_test.py --n 20   # 少测一些
```

脚本用 Mac 自带的中文语音把组词读成音频（还会调高音调模拟孩子的声音），推到平板上，让应用用和孩子读时一样的断句和识别逐个识别，再按应用里的规则算出“读对的词判对了多少”“故意读错的被误判成对的有多少”，以及平板上识别一个词要多久。

还有一个单次测试的办法：把一段 16kHz 单声道的 wav 推到 `/sdcard/Android/data/cn.midi.renzi/files/asrtest/mic.wav`，再按麦克风，应用会用这段音频代替麦克风（用一次就删掉），可以测整个界面流程。日志标签是 `MidiASR`：`adb logcat -s MidiASR`。
