# 泰提斯·轻序 · 开发与维护手册（正式合并版）

> **文档版本**：1.0.0 · **最后更新**：2026-12-31  
> **适用范围**：本手册包含两部分：第一部分是可跨项目复用的 Android 原生开发与桌面小部件经验；第二部分是「泰提斯·轻序」项目专属规则。  
> **阅读建议**：人类读者、发布附件与对外交付可阅读本合并版；AI 在新项目中只需要读取拆分版《Android 通用开发与小部件手册》，仅在维护「泰提斯·轻序」时再读取项目专属手册，以节省上下文 token。  
> **仓库**：<https://github.com/Jinli66/qingxu-android> · **发布**：<https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0>

---

## 目录

- [第一部分：Android 通用开发与小部件指南](#第一部分android-通用开发与小部件指南)
- [第二部分：泰提斯·轻序项目专属手册](#第二部分泰提斯轻序项目专属手册)

---

## 第一部分：Android 通用开发与小部件指南
> 用途：以后做新的 Android 原生 APP 或桌面小部件时，只把这份文件交给 AI 即可。  
> 本文件不包含任何具体 App 的业务需求；如果任务是维护某个已有 App，再额外提供那个 App 的专属文档。  
> 最后更新：2026-12-31

---

### 1. 一句话定位与使用方式

这是一套已经在 Windows 本机实际跑通的 Android 开发工作流：**Kotlin + Jetpack Compose + Room + DataStore + 原生 AppWidget**。  
用户不懂代码，需要 AI 从环境检查、设计、编码、编译、自动化测试、真机安装到文档交付全流程负责，不要中途把技术选择推回给用户。

**给新 AI 的开场提示词：**

> 你是我的 Android 开发助手。请完整阅读 `D:\DeskBox\其他\APP\操作文档-Android通用.md`，再按我这次的新需求设计并实现。先识别本机已安装的工具，只补缺失依赖；设计比功能数量重要；每个阶段实际编译、测试、安装验证；最终交付可安装 APK、源码和更新后的文档。

---

### 2. 用户的设计理念（优先级高于功能数量）

后续无论做 APP 还是小部件，默认沿用以下审美与交互原则，除非用户明确改口：

1. **关键词：年轻、欢快、轻松、明亮、圆润、现代、整齐、简洁、方便。**
2. **设计比功能堆砌重要。** 宁可少做几个复杂功能，也不要显得臃肿、老气、杂乱。
3. **少写说明文字。** 年轻用户一上手就该看懂；能用标签、图标、占位符表达的，不要加整段“功能介绍、声明、注意事项”。
4. **配色：**
   - 浅色：页面底色 `#F5F8FD`，卡片白/近白，品牌蓝 `#2563EB`，主文字 `#0F172A`，次要文字 `#64748B`。
   - 深色：页面底色 `#0B1220`，卡片 `#111B2E`，品牌蓝 `#60A5FA`，主文字 `#F1F5F9`。
   - 语义色固定、克制：蓝 `#3B82F6`（主/工作）、橙 `#F59E0B`（提醒/次）、绿 `#22C55E`（完成/休息）、红用于危险操作。
5. **圆润：** 大卡片圆角 20–24dp，内层卡片 16–18dp，按钮/分段控件 12–16dp，主按钮和胶囊控件全圆角。
6. **克制：** 避免大面积花哨渐变、玻璃拟态、廉价动效；只做很轻的背景过渡，整体干净整齐。
7. **触感与反馈：**
   - 连续选择必须是一整条无缝圆角底色，不能在相邻格之间出现断缝/缺口。
   - 单日选中用实心品牌色圆 + 白字，不要“圆环套圆点”的重影。
   - 滑块必须是**白色圆形滑块**，不要竖条或默认 Material3 新样式（自己画 `Canvas` 滑块，见 §7.3）。
   - 成功提示放**顶部**做短暂胶囊，1.5–2 秒自动消失，不要放底部挡按钮；也不要永久停留。
   - 保留清晰的“今天 / 选中 / 未选中 / 禁用”状态差异。
8. **APP 与小部件要像同一套产品：** 语义色、圆角、字体粗细、间距比例统一；不要小部件一个风格、APP 另一个风格。
9. **跨品牌优先：** 用 Android 公共 API（AppWidget、Room、DataStore、SAF、AlarmClock 等），不依赖某品牌私有接口；小米/HyperOS 只做兼容验证。
10. **不造假：** 没做的功能不要显示“已同步/已完成/自动推算”；不承诺未实现的能力。
11. **图标/插画：** 能用自绘的带高光阴影 PNG/SVG 就自绘，不要直接用系统 emoji 字符充当精致图标（emoji 在不同机型风格不一且常显廉价）。

---

### 3. 本机环境与路径（全局，不含具体 App 业务）

| 项 | 位置 |
| --- | --- |
| 用户工作区 | `D:\DeskBox\其他\APP` |
| 真实工程目录（**必须纯 ASCII**） | `D:\QingXuAndroid`（只放已存在的这个工程；新项目另建 ASCII 目录，如 `D:\NewAppAndroid`） |
| 工作区里的工程入口 | `D:\DeskBox\其他\APP\QingXuAndroid`（目录联接，只用于访问） |
| JDK | `D:\QingXuDev\jdk-21`（Microsoft OpenJDK 21.0.13.1 LTS） |
| Android Studio | `C:\Program Files\Android\Android Studio`（2026.2.3.7） |
| Android SDK | `D:\QingXuDev\android-sdk` |
| ADB | `D:\QingXuDev\android-sdk\platform-tools\adb.exe` |
| Build Tools | `D:\QingXuDev\android-sdk\build-tools\37.0.0` |
| SDK Platform | `android-36`（API 36） |
| Gradle 缓存 | `D:\QingXuDev\gradle-home`（Wrapper 8.13 已缓存） |
| Python（工具脚本） | `C:\Users\Admin\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe` |
| 默认调试签名 | `%USERPROFILE%\.android\debug.keystore` |

#### 3.1 构建前环境变量（PowerShell）

```powershell
$env:JAVA_HOME = 'D:\QingXuDev\jdk-21'
$env:ANDROID_HOME = 'D:\QingXuDev\android-sdk'
$env:ANDROID_SDK_ROOT = 'D:\QingXuDev\android-sdk'
$env:GRADLE_USER_HOME = 'D:\QingXuDev\gradle-home'
```

- 环境检查通过后**只补缺失项**，不要重复下载/重装已可用工具。
- 之前 Temurin 的 zip 因网络波动下载失败过，但本机已安装 Microsoft OpenJDK 21，**不需要再下载 Temurin**。
- Gradle 官方直连较慢时可用镜像下载，但必须校验官方 SHA-256；更推荐直接用已缓存 Wrapper。
- 工程不要放在中文路径下：AGP/测试进程会报非 ASCII 路径或类加载失败。

#### 3.2 设备

| 设备 | 标识 | 用途 |
| --- | --- | --- |
| 用户小米真机（REDMI K90 Max，Android 17 / HyperOS） | `IBAIKVPZOZ6XIBDU` | 覆盖安装、真机界面检查、小部件真实显示、最终验收 |
| MuMu Android 15 模拟器 | `127.0.0.1:16416`（显示名 `SM-G9900 - 15`） | **所有 connected 自动化测试只在这里跑** |

如果模拟器没连接：`adb connect 127.0.0.1:16416`。先用 `adb devices -l` 确认真机/模拟器都在线。

---

### 4. 新项目/迭代的标准流程

#### 阶段 0：环境与需求
1. 检查本机已安装的 JDK / SDK / Gradle / Git / Android Studio / 模拟器 / 设备连接，只补缺失依赖。
2. 先给出环境检查与安装计划，得到确认后再安装（用户确认过工具链可沿用）。
3. 明确“不造假功能”的边界：没有需求支撑的计算、同步、登录不做。

#### 阶段 1：最小可启动工程
- 新建 ASCII 路径工程，Kotlin + Compose，配置 Gradle Wrapper。
- `compileSdk = 36`、`targetSdk = 36`、`minSdk = 26` 是目前已验证可用的组合（可按需求调整，但别随意跨太大版本）。
- 先做到能编译、能安装、能冷启动，再继续做功能。

#### 阶段 2：数据层与功能
- Room 实体/DAO/迁移、DataStore 设置、Repository 事务。
- 先写纯 JVM 逻辑（日期、草稿状态机、JSON 编解码、规则计算）和单元测试，再做 UI。
- Compose 单 Activity + ViewModel + StateFlow；页面模块化，不把所有设置堆在一个长页面。
- 每个阶段都编译、测试、汇报；不要一次性生成完再修。

#### 阶段 3：小部件
- 原生 `AppWidgetProvider` + `RemoteViews`，不是网页壳，也不要只在 APP 里做个假卡片。
- 4×4 作为主形态，兼容 4×2 / 2×2；具体细节见 §6。
- 先让模拟器注册成功，再在用户真机手动添加验证；MIUI/HyperOS 入口常在「全部应用 → 安卓小部件」最底部。

#### 阶段 4：发布与交付
- 跑 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`、`assembleRelease`。
- 用 `apksigner` 校验签名，`adb install -r` 覆盖安装真机（绝不 uninstall）。
- 启动并看 logcat 是否有崩溃、`InflateException`，截图确认。
- 把 APK、文档、SHA-256、变更记录放进 `dist/`，同步备份操作文档。

---

### 5. 构建、测试、安装命令模板

```powershell
## 单元测试 + Debug 构建
Set-Location D:\YourAndroidProject
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug

## 模拟器设备测试（必须在模拟器，绝不在真机跑 connected 测试！）
$env:ANDROID_SERIAL = '127.0.0.1:16416'
.\gradlew.bat --no-daemon --console=plain connectedDebugAndroidTest

## 发布构建
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleRelease

## 签名校验
$env:JAVA_HOME = 'D:\QingXuDev\jdk-21'
& 'D:\QingXuDev\android-sdk\build-tools\37.0.0\apksigner.bat' verify --verbose --print-certs 'D:\YourAndroidProject\app\build\outputs\apk\release\app-release.apk'
```

#### 5.1 真机覆盖安装（保留数据）

```powershell
$adb = 'D:\QingXuDev\android-sdk\platform-tools\adb.exe'
& $adb -s IBAIKVPZOZ6XIBDU shell input keyevent KEYCODE_WAKEUP
& $adb -s IBAIKVPZOZ6XIBDU install -r 'D:\YourAndroidProject\dist\YourApp-vX.Y.Z.apk'
& $adb -s IBAIKVPZOZ6XIBDU shell am start -W -n com.example.app/.MainActivity
```

- 小米锁屏/休眠时可能返回 `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`；不是 APK 坏了，先唤醒解锁再试。
- **绝不在真机跑 `connectedDebugAndroidTest` / `connectedAndroidTest`**：它会卸载重装、清空用户真实数据。
- 绝不对用户真机执行 `uninstall`、`pm clear`、清理桌面、清空真实数据。
- 真机只做无破坏检查：启动、截图、logcat、界面点击（避免提交有副作用的操作）。
- 安装前确认签名证书未变；换签名会导致必须卸载旧包，先让用户导出备份。
- 发布包通常是 non-debuggable，`run-as` 失败是正常现象，不代表数据丢失。

#### 5.2 真机截图与 UI 辅助

```powershell
& $adb -s IBAIKVPZOZ6XIBDU shell screencap -p /sdcard/ui.png
& $adb -s IBAIKVPZOZ6XIBDU pull /sdcard/ui.png 'D:\Project\artifacts\ui.png'
& $adb -s IBAIKVPZOZ6XIBDU shell uiautomator dump /sdcard/ui.xml
& $adb -s IBAIKVPZOZ6XIBDU pull /sdcard/ui.xml 'D:\Project\artifacts\ui.xml'
& $adb -s IBAIKVPZOZ6XIBDU logcat -d -t 300 AndroidRuntime:E '*:S'
```

注意：某些机型 `adb pull` 出的 PNG 扩展名，实际字节可能是 WebP；读图工具若报格式不符，复制成 `.webp` 或转换后再看。PowerShell 5.1 读 UTF-8 文档易乱码，查看文档用 `read` 工具而不是默认 `Get-Content`。

---

### 6. 原生桌面小部件（AppWidget / RemoteViews）实战规范

#### 6.1 RemoteViews 只支持极少数控件（最高频大坑）

已验证可以安全使用的：`LinearLayout`、`FrameLayout`、`TextView`、`ImageView`（以及 Button/ProgressBar 等少量系统 @RemoteView 控件）。

**不要用：**
- `<Space>`：报 `InflateException: Error inflating class Space: Unsupported view type in widget layout`
- 普通 `<View>`：同样报错 `Error inflating class View: Unsupported view type in widget layout`
- ConstraintLayout、ComposeView、自定义 View、CardView、LottieAnimationView 等

**替代方案：**
- 间隔：用 `android:layout_marginTop` / `padding`（不要塞 Space）
- 分隔线/节假日线/背景底色条：用 `TextView`（透明字、固定宽高、background drawable）或 `FrameLayout`（background drawable）
- 背景图：`ImageView` + `centerCrop`
- 文字粗细/颜色/圆角/选中底：用 TextView + shape drawable，颜色靠 `setTextColor` / `setBackgroundResource`
- 每次改了布局 XML，**一定要在真机/模拟器看 logcat** 查是否有 `InflateException`，并实际截图确认。

#### 6.2 小部件结构与尺寸
- `AppWidgetProviderInfo`（`res/xml/...`）：
  - 主形态 4×4：`minWidth/minHeight = 250dp`，`targetCellWidth/Height = 4`，`minResizeWidth/Height = 110dp`，`resizeMode="horizontal|vertical"`，`updatePeriodMillis=0`（靠事件更新），`previewImage` 必须配置（小米小部件列表需要）。
  - 4×4 高度 ≥380dp 可切换高版布局，固定行高避免日期上下过稀；普通 4×4 用权重。
- 布局生成脚本（可选但推荐）：用 Python 生成 42 格布局与 drawable，避免手写重复 XML；**生成脚本后必须重新运行脚本再编译**。
- 布局内不要留下不支持控件；可以写脚本扫描所有 `<Element` 名白名单校验。
- 固定高亮“今天”，不跟随 APP 内选中日期跑；翻月只改显示月份，底部摘要仍显示今天。今天即使与排班色条重合，也要用实心品牌色圆 + 白字/对勾突出。
- 小部件主题默认只跟随系统深浅色，不读取 APP 内的主题设置，避免 APP 切深色后小部件白字看不清。
- 同一天有多类型排班时，连接条/底条用主类型（按固定顺序）或渐变；底部图例只在圆点/连接条模式显示，文字模式隐藏。
- 小部件与 APP 共用同一套设计语言：星期和日期放在同一个浅色圆角模块里，比例一致；如果已整合为模块，底部横线就删掉（用户不喜欢重复分隔）。

#### 6.3 交互与刷新
- 点击翻月/回到今天：用 `PendingIntent.getBroadcast` + 唯一 requestCode + `FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`；Intent 用 data URI 区分 widgetId/action。
- 点击日期/底部摘要：`PendingIntent.getActivity` 深链到 MainActivity（如 `scheme://open/widget/{id}/date/{epochDay}`），带 extras 在 `onNewIntent`/`onCreate` 处理。
- 刷新时机：`ACTION_APPWIDGET_UPDATE`、`onAppWidgetOptionsChanged`、`ACTION_DATE_CHANGED`、`ACTION_TIME_CHANGED`、`ACTION_TIMEZONE_CHANGED`、`ACTION_BOOT_COMPLETED`、`ACTION_MY_PACKAGE_REPLACED`，以及 APP 内数据变更后主动 `updateAll()`。
- Provider 里用 `goAsync()` + 协程读取数据库，结束务必 `finish()`；异常要捕获避免系统 ANR/崩溃。
- 每次更新从数据库/DataStore/SharedPreferences 读最新数据；不要缓存旧列表导致保存后小部件不更新。
- 更新后真机若桌面仍显示旧样子：先看 logcat 是否 `InflateException`；覆盖安装会触发 `MY_PACKAGE_REPLACED` 自动刷新，不需要也不应该清用户桌面/卸载应用。
- HyperOS 入口：桌面长按 → 小部件 → 全部应用 → 安卓小部件 → 最底部；模拟器 Lawnchair 也能测试添加/拖动（拖拽可用 `input motionevent` 手势）。

#### 6.4 小部件里的图片/图标
- 备注星标、日期底条、节假日线等都用 drawable/PNG；用 `TextView` 背景或 `ImageView` 设置。
- 如果要动态换图标，可用 `RemoteViews.setImageViewResource`；需要漂亮效果就预生成多密度 PNG，不要用 emoji 字符当正式图标。

---

### 7. UI/UX 通用避坑清单

#### 7.1 Compose 页面
- **设置页不要做成一条很长的混合页**：拆成可点击模块入口（如 外观 / 日历 / 背景 / 数据与备份 / 关于），每个模块独立子页；首页只保留入口图标。
- 不要把“仅本机/隐私说明”放得满屏都是；简短一张说明卡即可。
- 所有可点击的列表/设置要有正确返回栈（`BackHandler` 与顶部返回一致），模块页返回回设置主页，设置主页返回首页。
- 长按/返回/取消要避免意外清空用户输入；未保存修改退出前二次确认。
- 顶部提示用自定义 Top Toast + `LaunchedEffect(message)` 延时清除；如果新消息覆盖旧消息，注意用状态或 cancel 旧协程，**不能永久停留**。
- 启动页如果是 Compose 覆盖层，测试类 UI 测试要等待它消失（给覆盖层 `testTag("launch_screen")`，用 `waitUntil { onAllNodesWithTag(...).fetchSemanticsNodes().isEmpty() }`，不要用固定 `Thread.sleep`）。

#### 7.2 选中态/连续底色
- 连续区间用 `drawBehind` 按每行画整段 `RoundRect`，或每个格以“是否为同类型相邻”为条件决定左右圆角为 0；不要在每格各画一个圆角胶囊导致接缝。
- 不要让父布局 `clip(RoundedCornerShape(12.dp))` 把满宽底条裁出缺口；只裁需要圆角的单个背景或内容。
- 单日选中不要同时画外圈和内圆（容易看起来重影）；用实心底色 + 白字，或在连接条模式下加深同色底条 + 深色加粗字。
- 有节假日线时，绿线要独立于选中底色/排班底色（放在日期上方独立位置，颜色可半透明区分跨月）；不要和底色混成一团。
- 跨月日期显示节假日标记时要降低透明度（例如当月 80%、非当月 46%），保证能看出是相邻月份。
- 月份/年份选择可做成两级：点年月标题→月份网格；点年份标题→年份网格（如 2020–2029，可前后翻十年），比只支持月度左右翻更现代。

#### 7.3 滑块（Material3 坑）
- 新版 Material3 `Slider` 的 thumb 可能显示为竖直胶囊条，看起来像“竖线”很丑。
- 自己用 `Canvas` 写 `BrandSlider`：圆角蓝色轨道 + 未选浅灰轨道 + 白色圆滑块（11dp 半径）+ 轻阴影/品牌色细描边；支持点击跳转、横向拖动、`semantics { progressBarRangeInfo; setProgress }`、禁用透明度；用 `rememberUpdatedState` 避免手势闭包捕获旧值；`onSizeChanged` 获取宽度。
- 所有 slider（不透明度、背景透明度等）统一用这个组件。

#### 7.4 插画/图标
- 用户提供的头像/插画做应用图标时：生成多密度 `mipmap-*`（adaptive foreground/background + 圆角 legacy + 圆形），同时生成应用内 `BrandMark` PNG，保证桌面图标、启动页、关于页一致。
- 需要“立体金星”这类小图标：用 Pillow 绘制多层渐变、高光、阴影、细描边 PNG（64–96px 多倍），放 `drawable-nodpi`；不要直接用 `⭐` 字符，不同手机字体渲染差异大。
- 想更有质感但不想做复杂动画时，静态带高光/阴影的 3D 风图标是安全选择；用户也接受“动态或静态，至少好看”。

---

### 8. 数据层/系统集成经验

#### 8.1 Room 与迁移
- 数据库升级必须写 `Migration(old, new)`，`addMigrations(...)`，不要 `fallbackToDestructiveMigration`（会丢用户数据）。
- 新增表/字段后更新 schema 导出；DAO 用 `OnConflictStrategy.REPLACE/ABORT` 按语义选；多类型批量保存用 `database.withTransaction { ... }` 一次提交。
- 应用层常驻数据用 `StateFlow`（ViewModel 用 `stateIn`）；保存前先在内存构建变更映射，保存后更新内存缓存避免读旧值。
- 备份 JSON 增加新字段必须是可选并带默认值，旧版本备份仍能解码；`ignoreUnknownKeys = true`。

#### 8.2 文件与背景图
- 本地/网络图限制大小（如 5MB），在 IO 线程校验/解码/裁剪；预览先暂存临时文件，点“应用”才原子替换正式文件；支持恢复默认。
- 三处背景（APP / 小部件 / 启动页）独立文件，默认透明度可不同（如 APP 100%、小部件 32%）；保存后通知小部件刷新。
- 网络图只允许 https；检查 HTTP code/Content-Length；失败给出简短错误，不崩溃。
- 调用 SAF 选择图片/导出 JSON 用系统文件选择器，不申请宽泛存储权限。

#### 8.3 闹钟/系统集成（谨慎）
- 老式系统时间滚轮 Dialog、某些品牌时钟的“修改闹钟”界面很难看，用户明确不要；如果要做时间选择，优先在 APP 内用现代 Material3 `TimePicker`。
- `AlarmClock.ACTION_SET_ALARM` 在不同品牌表现不同：有的会打开时钟 App，有的忽略 `EXTRA_SKIP_UI=true` 仍跳转界面；没有时钟 App 的设备会直接失败（ActivityNotFoundException）。不要向用户承诺“调度成功”，但需要 `SET_ALARM` 权限声明与 `<queries>`（若使用 resolveActivity）。
- 如系统闹钟不可控/用户嫌丑，用户可能要求直接删除功能；删除要彻底：删 `AlarmUtils`、UI 入口、权限、`<queries>`、字符串文案与测试；并提醒之前写入系统时钟的测试闹钟需要手动删。
- 本项目最终结论：**不要恢复闹钟功能**。

---

### 9. 工具与资源脚本

- Gradle Wrapper 固定版本放工程内，`.gradle`、`build`、`.kotlin` 不入库。
- Python（预装 Pillow/numpy 等）做资源生成：
  - 小部件布局生成脚本（写 `app/src/main/res/layout/*.xml` 与 drawable shape）
  - 预览图生成脚本（`drawable-nodpi/widget_preview_4x4.png`，保证和真实小部件一致：分组模块、今天实心圆、星标/节假日线等）
  - 应用图标生成脚本、星标/小插画生成脚本
- 修改生成脚本后必须重新运行并检查生成结果（例如 grep 是否残留不支持的 `Space`/`View`），再 Gradle 编译。
- 脚本里的 XML 字符串注意 `dp/sp` 不要重复拼成 `spsp`（曾导致 AAPT 报错 `12spsp is incompatible`）。
- Kotlin 中多段渐变构造若用 `List<Pair<Float, Color>>` 要 `Brush.verticalGradient(*stops.toTypedArray())`。

---

### 10. 给下一位 AI 的执行纪律与提示模板

#### 10.1 执行纪律
- 每一步先在内部想清楚再改；改文件前先读文件，不凭记忆覆盖。
- 一次改一类问题，改完就编译/测试；不要一口气改几十个文件后不验证。
- 用户报告问题优先复现/看日志（`adb logcat`），不要猜；例如小部件加载失败要先查 `InflateException` 具体哪个控件。
- 用户对设计不满意时，不要只解释“这是 Material 默认样式”；直接换实现（自绘滑块、自绘 PNG、自画无缝底条等）。
- 用户没确认的破坏性操作（清空真实排班、卸载应用、重置手机）不要做；自动化测试只在模拟器。
- 不要在回复里贴大篇策略/免责声明；直接交付代码、验证结果和必要说明。
- 文档分层：**通用经验写全局文档，业务专属信息写项目专属文档**；不要把所有细节塞给未来每个新项目的 AI。

#### 10.2 新 Android 项目开场提示词（复制给 AI）

> 你是我的 Android 开发助手。先完整阅读 `D:\DeskBox\其他\APP\操作文档-Android通用.md`。我的新需求是：{这里写需求}。  
> 设计原则高于功能数量：年轻、欢快、轻松、明亮、圆润、现代、整齐、简洁、方便；减少说明文字；APP 与小部件同一套视觉语言。  
> 本机工具链在 `D:\QingXuDev`（JDK 21、Android SDK、Gradle 缓存）已就绪，不要重复安装；工程放纯 ASCII 路径。  
> 小米真机序列号 `IBAIKVPZOZ6XIBDU`，MuMu Android 15 模拟器 `127.0.0.1:16416`。所有 connected 自动化测试只能在模拟器跑；真机只允许 `adb install -r` 覆盖安装，不卸载、不清数据、不在真机跑 connected 测试。  
> 小部件只能用 RemoteViews 支持的控件（FrameLayout/LinearLayout/TextView/ImageView 等），不要用 Space 或普通 View；改完布局先跑资源生成脚本再编译，并看 logcat 确认无 `InflateException`。  
> 按阶段实现：先环境检查与计划，再最小可启动工程，再业务与数据层，再小部件，最后实际编译、单元测试、模拟器设备测试、release 构建、签名校验、真机覆盖安装验证，并交付 APK、更新专属文档。

#### 10.3 已有 App 的维护提示词

> 先读全局文档 `D:\DeskBox\其他\APP\操作文档-Android通用.md`；如果任务涉及「泰提斯·轻序」，再读 `D:\QingXuAndroid\docs\轻序-专属操作手册.md`。  
> 先读要改的源码，定位日志/根因，再做最小改动；每次改完跑 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`、`assembleRelease`、`apksigner`、真机 `install -r`，更新专属文档与变更记录。

---

### 11. 通用交付检查清单

- [ ] 源码干净可构建（无敏感 token、无本机路径硬编码进 APK 功能）
- [ ] 单元测试通过；模拟器设备测试通过
- [ ] Debug/Release APK 构建成功；Release 用 `apksigner` 校验通过
- [ ] 真机覆盖安装成功（保留数据），冷启动无崩溃，小部件无 `InflateException`
- [ ] 关键界面截图确认设计质量（间距、圆角、色彩、选中态、提示位置）
- [ ] APK 命名含版本号（如 `AppName-v1.0.0.apk`），提供大小与 SHA-256
- [ ] `README.md`、`CHANGELOG.md`、发布报告、项目专属文档已更新
- [ ] 明确告知已知限制与未做功能，不夸大

---

*具体项目交接请另读对应专属文档；不要把某一项目的业务规则写进全局文档。*
---

## 第二部分：泰提斯·轻序项目专属手册
> 仅用于维护「泰提斯·轻序」这个 App。新做其他安卓软件时不需要读本文，只读全局手册 `D:\DeskBox\其他\APP\操作文档-Android通用.md`。  
> 最后更新：2026-12-31（最终发布版 `1.0.0 / versionCode 7`）

---

### 0. 当前状态

**「泰提斯·轻序」已经完成并发布 1.0.0**：原生 Android APP（Kotlin + Jetpack Compose）+ 真正原生桌面小部件 AppWidget，不是网页套壳。

| 项 | 值 |
| --- | --- |
| 应用名 / 简称 | 泰提斯·轻序 / 轻序 |
| 包名 | `com.qingxu.app` |
| 开发者 | 锦鲤 |
| versionName / versionCode | `1.0.0` / `7` |
| minSdk / target / compile | 26 / 36 / 36 |
| 工程真实路径 | `D:\QingXuAndroid`（必须是 ASCII） |
| 工作区目录联接 | `D:\DeskBox\其他\APP\QingXuAndroid` |
| 最终 APK | `D:\QingXuAndroid\dist\泰提斯·轻序-v1.0.0.apk` |
| APK 大小 | `14,272,547` 字节 |
| APK SHA-256 | `32B1ED07F43AB1582F93ACC40F1E3B41AEDE2E9EA8FAEFCF49C301798DD46AD6` |
| 签名 | APK Signature Scheme v2 通过；本机 Android Debug 证书（个人安装，不是商店签名） |
| GitHub 仓库 | `https://github.com/Jinli66/qingxu-android`（Release v1.0.0） |

> 全局工具链路径、通用设计原则、RemoteViews 规则、构建/测试/安装命令、避雷经验都在 `D:\DeskBox\其他\APP\操作文档-Android通用.md`。本文只写轻序专属内容。

---

### 1. 轻序的产品定位与设计参数

- 一句话：一个年轻、明亮、圆润、极简的**工时与排班助手**，带原生桌面月历小部件。
- 用户核心诉求：简洁、美观、统一；少写说明文字；功能实用但不要臃肿；后续换品牌安卓手机也尽量可用（使用公共 API）。
- 配色：
  - 浅色：背景 `#F5F8FD`，卡片白，品牌蓝 `#2563EB`，主文字 `#0F172A`，次要文字 `#64748B`。
  - 深色：背景 `#0B1220`，卡片 `#111B2E`，品牌蓝 `#60A5FA`，主文字 `#F1F5F9`。
  - 排班语义色固定：值班蓝 `#3B82F6`、值周橙 `#F59E0B`、休息绿 `#22C55E`。
- 圆角：大卡片 20–24dp，按钮/分段 12–16dp，主卡片带很轻边框。
- 应用图标/启动页品牌图：来自用户提供头像 `artwork/icon_source.jpg`，由 `tools/generate_icons.py` 生成各密度 mipmap、`drawable-nodpi/app_mark.png`；不要换回旧字母图标。
- 背景使用轻渐变，但 `QingXuBackground` 必须用不透明 `lerp(background, primary, alpha)`，不要在深色背景上叠半透明白/蓝导致左上角透白。

---

### 2. 最终功能规则（改代码前先读）

#### 2.1 首页 / 月历
- 顶栏：品牌图标 + 「泰提斯·轻序」+ 「工时与排班助手」+ 右上角设置图标。**「仅本机」不在首页顶栏**，在设置主页底部说明卡里。
- 分段页签：工时打卡 / 值班排班。
- 月历：星期日起始/周一起始可在设置切换；可选显示非当月日期；可选月历显示农历/节日；详情卡始终显示备注摘要或「添加备注、日程」。
- 节假日：**只标国家法定休息日，普通周末不标绿**。当前规则：元旦、春节（除夕 + 初一至初三）、清明、劳动节 5/1–5/2、端午、中秋、国庆 10/1–10/3；特别处理 2026、2027 元旦为 1 月 1–3 日。跨月日期也显示，当月绿色较明显（约 0.80），非当月淡绿（约 0.46）。APP 日历、编辑页、小部件都要同步。
- 月份/年份选择：点「2026年12月」打开月份网格；在月份网格里点「2026年」展开年份网格（2020–2029，可前后翻十年）；主日历和批量排班页都支持。组件 `ui/components/MonthYearPickerDialog.kt`。
- 选中有备注的日期：数字替换为立体金色五角星 PNG（不是 emoji 字符），星标居中显示在选中/今天背景上。

#### 2.2 排班与批量编辑
- 三种类型：值班 `DUTY`、值周 `WEEK_DUTY`、休息 `REST`；同一天可同时存在多种类型（数据库唯一键 `epochDay + type`）。
- 首页标记风格：圆点 `DOTS`、文字 `TEXT`、连接条 `BAND`。连接条是**日期数字背后的圆角半透明底色条**，不是下划线；只有连续且同类型才连在一起；断开的日期必须断开；多类型时 APP 首页可用 verticalGradient 分层，小部件取主类型（按枚举顺序）并用更深色突出今天。底部图例在圆点/连接条显示彩色圆点 + 文字，文字模式隐藏。
- 批量排班 `ScheduleDraft`：
  - 草稿按类型保存 `selections: Map<ScheduleType, Set<LocalDate>>` 与 `baselines`。
  - 打开编辑器时加载当前月所有类型已有安排；当前编辑类型初始选中为其已有日期。
  - 连续模式：点起点、点终点形成区间；已完成区间保留，可继续点下一段不连续区间；同周连续格用 Canvas 整段胶囊无缝绘制；单点模式逐日开关；支持撤销。
  - **切换值班/值周/休息保留所有类型未保存的草稿**；一次「保存排班」在 `repository.applyScheduleDraft(changes)` 单事务提交所有类型新增/移除。`canSave = 有任何类型 selections != baselines`。
  - 编辑页不再出现小圆点：其他类型在日期下方用彩色小字 `班 / 周 / 休` 表示；当前类型选中用彩色底条。全局模式看清所有类型。
  - 「清空选择」只清空当前类型未保存草稿；「清空本月」二次确认后调用 `repository.clearMonthSchedules(month)` 删除当月全部类型。按钮在底部汇总区。
- 保存成功等在**顶部**显示胶囊提示，约 1.9 秒自动消失，不能放底部遮挡按钮。

#### 2.3 当天备注（唯一底部卡片用途）
- 首页底部日期卡片不再进入排班编辑；显示日期 + 备注摘要；未填写时显示「添加备注、日程」。点击打开 `DayNoteDialog`（最多 500 字，可清除、保存）。
- 有备注日期在 APP 月历、批量编辑页、小部件都显示立体金星；没有备注恢复显示日期数字。
- **闹钟功能已彻底删除，不要恢复**：不要 `AlarmUtils`、`SET_ALARM` 权限、`AlarmClock` 意图、旧式系统时间滚轮。之前真机测试写入的 23:43 系统闹钟需要用户在时钟 App 手动删（APP 无法自动删系统闹钟）。
- 备注表 `day_notes`（epochDay 主键，text，updatedAt），随 JSON 备份 `dayNotes` 字段导出/导入。

#### 2.4 工时打卡
- 每个月一次打卡（幂等，同月重复点击不新增记录）；显示本月状态、打卡时间、历史记录列表，可删除记录。
- 不做上下班工时/加班/薪资推算。

#### 2.5 设置模块
- 主页只放可点击模块入口：**外观 / 日历 / 背景 / 数据与备份 / 关于** + 底部「仅本机」说明卡。
- 外观：深色模式（跟随系统/浅色/深色，**只影响 APP；小部件跟随系统深浅色**）；内容卡片不透明度滑块（白色圆点 `BrandSlider`）。
- 日历：每周起始日；排班标记显示方式（圆点/文字/连接条）；显示非当月日期；月历显示农历/节日；下方一小条色线说明节假日。
- 背景：APP 背景、桌面小部件背景、启动页背景三处独立。支持本地/网络 https 图片（≤5MB），透明度、裁切填满/完整显示、恢复默认；小部件带真实预览，启动页带 9:16 实时预览，APP 背景无预览。
- 数据与备份：JSON 导出（SAF CreateDocument）、导入确认、清空本机数据；备份含排班、打卡、备注；`schemaVersion = 1`，`ignoreUnknownKeys`，旧备份缺 `dayNotes` 默认空。
- 关于：可点开页面，品牌图标、名称、版本号、开发者「锦鲤」。
- 返回栈：模块子页返回设置主页，设置主页返回首页；关于页返设置。

#### 2.6 桌面小部件（原生 AppWidget）
- `res/xml/qingxu_widget_info.xml`：默认 4×4（`minWidth/minHeight=250dp`、`targetCellWidth/Height=4`）、`minResizeWidth/Height=110dp`、`resizeMode="horizontal|vertical"`、`updatePeriodMillis=0`、`previewImage=@drawable/widget_preview_4x4`。
- 三种形态：4×4 月历（优先，标准/高版）、4×2 近期安排、2×2 今日摘要。`WidgetRenderer.classify(width,height)` 按宽度/高度选择布局。
- 4×4 布局要点：
  - 顶部只放年月 + 翻月箭头 + 今天；**星期行和日期网格放在同一个浅色圆角模块内**（`widget_dates_module`），星期行下移，间距比例和 APP 一致。
  - **底部不再有横线**（用户明确要求二选一：已模块化就删横线，不要加回来）。
  - **固定高亮今天**，不跟随 APP 内选中日期；翻月只改变显示月份；今天若是当前月日期用实心品牌蓝圆 + 白字（`widget_date_selected`），即使压在连接条上也明显；底部摘要固定显示今天日期/班次。
  - 连接条模式：每个日期格背后一个 `widget_band_${index}`（FrameLayout），按前后同主类型决定圆角（full/start/end/single），今天用 `selected_` 加深色；图例右下角彩色圆点。
  - 圆点/文字模式：显示 `班/周/休` 小标记或圆点；图例在圆点模式显示。
  - 备注日期：`ImageView widget_note_${index}`（在日期处显示 `note_star.png`）；今天/选中同时有备注时显示星标并套选中背景。`WidgetRenderer.build(..., notedDates: Set<LocalDate>)` 由 `QingXuWidgetUpdater` 从 `repository.observeDayNotes` 取。
  - 节假日绿线：`widget_holiday_${index}`（TextView 透明字+ background），跨月用 `widget_holiday_line_muted`；2027 年 1 月 1–3 日已验证真机显示。
- **RemoteViews 只能使用 FrameLayout、LinearLayout、TextView、ImageView（以及极少数系统控件）**；绝不能出现 `<Space>` 或普通 `<View>`，否则 MIUI 报 `InflateException: Error inflating class ... Unsupported view type in widget layout`。布局和 drawable 由 `tools/generate_widget_layouts.py` 生成：改完脚本必须运行 `python tools/generate_widget_layouts.py`，再编译；脚本内形状/圆角都集中管理。
- 资源生成脚本：
  - `tools/generate_widget_layouts.py`：4×4/4×4_tall/4×2/2×2 XML + drawable（日期底色 wash/selected、节假日线、footer divider 已弃用但脚本可能仍生成不引用）。
  - `tools/generate_widget_preview.py`：`drawable-nodpi/widget_preview_4x4.png`（小米列表用预览图；尽量同步最新小部件样式）。
  - `tools/generate_star_icon.py`：`drawable-nodpi/note_star.png`（立体金色星标 96×96，Pillow 渐变/高光/阴影）。
  - `tools/generate_icons.py`：从 `artwork/icon_source.jpg` 生成应用图标。
- 小部件背景：`WidgetRenderer.paletteFor(context)` **只跟随系统深浅色**，不读 `settings.themeMode`；自定义背景 `widgetBackground` 只在 `present && imageAlpha>0` 时加载，存 `files/backgrounds/widget_background.img`。
- 小部件点击：翻月/今天广播用 `PendingIntent.getBroadcast`（requestCode 唯一，`FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`），日期/底部点击打开 `MainActivity`（`qingxu://open/widget/{id}/date/{epochDay}` + extras，`singleTop` 处理 onNewIntent）。
- HyperOS 真机入口：桌面长按 → 小部件 → 全部应用 → 安卓小部件 → 最底部「泰提斯·轻序」；之前用户桌面已有 `widgetId 108/110` 等，不要清理桌面。小部件更新后检查 `adb logcat` 无 `InflateException` 并实际截图。

---

### 3. 源码地图（实际路径）

包根：`D:\QingXuAndroid\app\src\main\java\com\qingxu\app\`

| 文件/包 | 作用 |
| --- | --- |
| `AppInfo.kt` | 应用名、简称、副标题、开发者「锦鲤」、版本 |
| `MainActivity.kt` | 单 Activity，edge-to-edge，处理小部件深链 |
| `QingXuApplication.kt` | 手动依赖容器 `AppContainer`（db、repo、settings、background、widgetUpdater） |
| `domain/Models.kt` | ScheduleType、MarkerStyle、ThemeMode、WeekStart、CropMode、BackgroundTarget、AppSettings、ScheduleItem、AttendanceRecord、DayNote、BackgroundConfig |
| `domain/DateLogic.kt` | 月历网格、按日期聚合类型、下次值班、日期格式化等纯逻辑 |
| `domain/ScheduleDraft.kt` | 多类型草稿状态机（selections/baselines Map、连续区间累计、单点、撤销、清空选择） |
| `domain/BackupCodec.kt` | JSON 编解码（schedules、attendances、dayNotes；schemaVersion=1） |
| `data/local/Entities.kt` | ScheduleEntity、AttendanceEntity、DayNoteEntity |
| `data/local/Daos.kt` | ScheduleDao、AttendanceDao、DayNoteDao |
| `data/local/QingXuDatabase.kt` | Room DB version 2 + `MIGRATION_1_2` 建 `day_notes` 表 |
| `data/QingXuRepository.kt` | `applyScheduleDraft(changes)` 单事务多类型保存、`clearMonthSchedules(month)`、打卡幂等、备份合并、备注读写、清空 |
| `data/SettingsStore.kt` | DataStore 保存主题、周起始、标记风格、农历/节日、透明度、三处背景配置（含 revision） |
| `data/BackgroundRepository.kt` | 背景图片校验/暂存/提交/读取，5MB 限制，独立文件 |
| `ui/MainViewModel.kt` | 所有页面路由/状态/编辑草稿/保存/清空本月/备注/背景/备份恢复/设置更新 |
| `ui/QingXuApp.kt` | 主题、背景、页面切换、返回栈、启动页覆盖、顶部自动消失提示 |
| `ui/components/Components.kt` | SoftCard、BrandMark、BrandSlider（白圆滑块）、SegmentedControl、SettingToggleRow、Background 组件、rememberFileImage |
| `ui/components/MonthYearPickerDialog.kt` | 月份/年份两级选择 Dialog |
| `ui/screens/HomeScreen.kt` | 首页、月历 DayCell（底条/选中/备注星标/节假日）、详情备注卡、工时打卡 Tab |
| `ui/screens/ScheduleEditorScreen.kt` | 全局批量排班编辑（无缝连续、其他类型小字、撤销、清空选择、清空本月、保存） |
| `ui/screens/DayNoteDialog.kt` | 仅备注编辑弹窗（无闹钟） |
| `ui/screens/SettingsScreen.kt` | 设置主页 + 外观/日历/背景子页 + 关于入口 + 仅本机卡 |
| `ui/screens/BackgroundEditorScreen.kt` | 三种背景编辑器、WidgetBackgroundPreview、启动页实时预览 |
| `ui/screens/LaunchScreen.kt` | 启动页视觉 `LaunchVisual`（启动页和预览共用） |
| `ui/screens/DataScreen.kt` | 导出/导入/清空本机数据 |
| `ui/screens/AboutScreen.kt` | 关于页（开发者、版本） |
| `ui/theme/Theme.kt` | 浅/深色颜色、字体、圆角、语义色 |
| `util/LunarCalendar.kt` | Android ICU 离线农历/节日 |
| `util/HolidayCalendar.kt` | 法定节假日规则（含 2026/2027 元旦 1/1–1/3、除夕+春节、清明、劳动节、端午、中秋、国庆；不标周末） |
| `widget/QingXuWidgetProvider.kt` | AppWidgetProvider（更新、翻月、今天、日期/时区/开机/覆盖安装刷新；goAsync） |
| `widget/QingXuWidgetUpdater.kt` | 读取排班/设置/背景/备注日期，构建并更新每个 widgetId |
| `widget/WidgetRenderer.kt` | RemoteViews 渲染（三种尺寸、今日固定高亮、连接条/圆点/文字、备注星标、节假日线、图例） |
| `widget/WidgetStateStore.kt` | 每个 widgetId 的显示月份/状态 SharedPreferences |

资源：
- `app/src/main/res/layout/widget_calendar_{4x4,4x4_tall,4x2,2x2}.xml`（生成文件，不要手改后忘跑生成器）
- `app/src/main/res/drawable/widget_*.xml`（布局生成器生成）
- `app/src/main/res/drawable-nodpi/{app_mark.png,note_star.png,widget_preview_4x4.png}`
- `app/src/main/res/mipmap-*` 应用图标
- `app/src/main/res/xml/qingxu_widget_info.xml`

测试：
- `app/src/test/java/com/qingxu/app/`：DateLogicTest、ScheduleDraftTest、BackupCodecTest、AppInfoTest（JVM 单测，最近一次 **26/26**）。
- `app/src/androidTest/java/com/qingxu/app/`：MainActivityTest、HolidayCalendarInstrumentedTest、RepositoryInstrumentedTest、WidgetInstrumentedTest（模拟器设备测试 **16/16**）。

---

### 4. 数据存储

| 数据 | 位置 |
| --- | --- |
| Room 数据库 | `/data/data/com.qingxu.app/databases/qingxu.db`（表 schedules、attendance、day_notes；DB version 2，`MIGRATION_1_2`） |
| DataStore 设置 | `/data/data/com.qingxu.app/files/datastore/qingxu_settings.preferences_pb` |
| 背景图片 | `/data/data/com.qingxu.app/files/backgrounds/{app|widget|launch}_background.img`（另有 preview/tmp） |
| 小部件状态 | SharedPreferences `qingxu_widget_state.xml`，key `state_{widgetId}` |
| 导出备份 | 用户通过 SAF 选择位置，APP 不自动保存 |

- 调试版可用 `run-as com.qingxu.app ls/cat` 检查；**release 版不可调试，`run-as` 会失败，这是正常现象**。不要去切 debug 只为看数据而冒丢签名/数据风险。
- 发布版个人安装使用 Android Debug 证书签名（`app/build.gradle.kts` 中 release `signingConfig = signingConfigs.getByName("debug")`），更新必须保持同签名才能 `install -r` 覆盖保留数据。

---

### 5. 轻序专属避雷清单（历史血泪）

| 问题 | 根因 / 正确做法 |
| --- | --- |
| 小部件出现“载入窗口小部件时出现问题” | 真机 logcat 会明确报 `InflateException: Error inflating class Space/View: Unsupported view type in widget layout`。RemoteViews 不支持 Space/View；小部件布局只允许 FrameLayout/LinearLayout/TextView/ImageView。已用脚本白名单扫描验证；改生成器后必须重新生成再编译。 |
| 小部件星期和日期分成两块、日期上下间距太开 | 4×4 高版（heightDp≥380）用固定行高 44dp；`widget_dates_module` 包住星期行+日历；星期行下移和 APP 比例一致。 |
| 小部件底部横线不好看 | 已删除 footer divider 引用/布局；日期模块和底部留白已经分隔，不要再加横线。 |
| 小部件高亮跟着 APP 选中的日期跑 | `WidgetRenderer.bindFull` 只用 `today` 做高亮和摘要，不读 `WidgetStateStore.state.selected` 做视觉选中。 |
| 今天和值班/值周连接条重合看不出 | 今天始终用实心蓝圆 + 白字 `widget_date_selected`，底条用浅 wash；连接条模式 today 底条用 selected_ 加深。 |
| 小部件白字看不清/APP 切深色影响小部件 | `paletteFor(context)` 只读系统 `uiMode`，不读 `settings.themeMode`。 |
| 小部件跨月节假日线缺失 | Renderer 不限制 `cell.inCurrentMonth`；当月 `widget_holiday_line`，跨月 `widget_holiday_line_muted`；2027-01-01..03 已验证真机（1、2、3 都有淡绿线）。 |
| 小部件部分日期没有立体星 | 备注日期通过 `notedDates` 传入 `WidgetRenderer.build`；`QingXuWidgetUpdater` 必须同时读取 `repository.dayNotes.first()`。布局有 `widget_note_${index}` ImageView；今天有备注时它叠在选中圆上，星标居中。 |
| 小部件列表在小米找不到 | 需要 `previewImage`，Provider 默认 4×4 + minResize 110dp；HyperOS 入口在 全部应用→安卓小部件 最底部；更新后等桌面刷新/重新添加。 |
| 修改小部件布局后真机仍旧 | 改完脚本必须运行生成器，再重编 release/debug；覆盖安装触发 `MY_PACKAGE_REPLACED` 自动刷新，不要清手机桌面。 |
| 编辑页出现小圆点且无法清除 | 旧版把其他类型画成小圆点；现已改为日期下方彩色小字 `班/周/休`，全局视图一行看全所有类型；不要恢复圆点。 |
| 切换类型后刚才没保存的选择丢失 | `ScheduleDraft` 必须按类型保存 `selections`/`baselines` Map；`MainViewModel.changeDraftType` 只改 `type`，不重置草稿；保存 `applyScheduleDraft` 一次事务提交全部类型差异；不要改回单个 selected。 |
| 连续选择中间有缺口 | 编辑器用 Canvas `drawBehind` 按每行连续区段画一整段圆角胶囊；首页连接条按前后同类型决定圆角；不要逐格画独立胶囊。 |
| 单日选中出现“重影圆” | 不要“外圈选中圆 + 内部数字圆”叠加；用实心品牌蓝圆 + 白字，或在连接条模式加深底色 + 深色加粗数字。 |
| 选中底条被裁出缺口 | 日期 Column 不要 `clip(RoundedCornerShape(12.dp))` 裁掉满宽底条；只裁背景自身如果需要。 |
| Material3 Slider 显示竖直胶囊条 | 用项目内 `BrandSlider`（白圆滑块 + 阴影），外观/背景透明度都替换了；不要恢复默认 Slider。 |
| 顶部“备注已保存”一直不消失 | `QingXuApp` 顶部提示 `LaunchedEffect(message)` 约 1.9s 清空 `toastText`（并避免旧协程清掉新消息）；测试时等待一会截图确认消失。底部 Snackbar 已弃用。 |
| 成功提示挡底部按钮 | 提示统一在 `Alignment.TopCenter` + statusBarsPadding；不要放底部。 |
| 深色左上角白块 | `QingXuBackground` 渐变用不透明 `lerp(background, primary, .065f)`，不要叠半透明白/蓝在背景层。 |
| 启动页挡住 UI 测试点击 | `LaunchScreen` 带 `testTag("launch_screen")`；测试用 `waitUntil { onAllNodesWithTag("launch_screen").fetchSemanticsNodes().isEmpty() }`（约 0.9s + 260ms 淡出）；不要用固定 sleep 或删掉启动页。 |
| 启动页背景没有预览 | `LaunchVisual` 被真实启动页与编辑页预览共用；预览 380dp 高、0.62 比例；改透明度/裁切实时反映；APP 背景不需要预览。 |
| 关于页只是卡片点不开 | `AboutScreen` 独立页面，可从设置主页“关于”进入，显示版本 1.0.0、开发者锦鲤。 |
| 闹钟功能老旧/失败/用户不要 | 已删除 `AlarmUtils`、`AlarmClock` 逻辑、`SET_ALARM` 权限、TimePicker/闹钟入口。**不要恢复**；只保留备注。之前测试写入真机系统时钟的 23:43 闹钟需要用户自己删。 |
| 备注星标丑陋 | 不用 `⭐` 字符；用 `tools/generate_star_icon.py` 生成多层渐变高光阴影 PNG（96px），APP 月历/编辑页/小部件共用。需要更大/更立体只改脚本重新生成。 |
| 跨月显示的 1 月 1 日没绿线 | 节假日判断不限制 `inCurrentMonth`；跨月用淡绿（0.46 alpha）；同时 `HolidayCalendar` 对 2026/2027 元旦标记 1/1–1/3。 |
| 只支持按月翻很麻烦 | 点击年月标题 → `MonthYearPickerDialog`；月份网格点年份 → 年份网格（前后十年可翻）。首页和编辑页都接入。 |
| 只改了 `tools/generate_widget_layouts.py` 没生效 | 必须运行 `python tools/generate_widget_layouts.py` 再 Gradle 编译。脚本里同时生成 drawable 形状（wash/selected/holiday/normal/muted）。 |
| 生成布局 XML 出现 `12spsp` AAPT 报错 | 生成器模板里 `textSize="{n}sp"` 不能重复加 `sp`；改脚本后先编译验证。 |
| `Brush.verticalGradient` 参数编译失败 | 多段 `List<Pair<Float, Color>>` 用 `Brush.verticalGradient(*stops.toTypedArray())`。 |
| 换了 JDK/下载 Temurin 失败 | 用已安装 Microsoft OpenJDK 21：`D:\QingXuDev\jdk-21`；不要重复下载。 |
| 中文路径 AAPT/测试失败 | 工程必须 `D:\QingXuAndroid`，工作区目录联接只用于访问。 |
| 真机 `INSTALL_FAILED_USER_RESTRICTED` | 手机锁屏/休眠；先 `KEYCODE_WAKEUP` 解锁再 `install -r`；不要卸载。 |
| 真机跑 connected 测试数据全丢 | 绝对只在模拟器 `127.0.0.1:16416` 跑 `connectedDebugAndroidTest`；真机只 `install -r`。 |
| `run-as` release 失败 | release 非 debuggable 正常，不代表数据丢失。 |
| 修改 release 签名后无法覆盖安装 | 必须保持同一 debug keystore；若将来换正式签名须先让用户导出 JSON 备份。 |
| 修改备注/备份结构不兼容旧备份 | `BackupFile/dayNotes` 使用默认空列表 + `ignoreUnknownKeys`；Room 新增表必须写 Migration（现有 v1→v2 建 `day_notes`）。 |

---

### 6. 设备、构建与验证现状

- 真机：`IBAIKVPZOZ6XIBDU`（REDMI K90 Max，Android 17 / HyperOS）；用户每天使用，**已有真实排班/备注/自定义背景/桌面小部件（widgetId 如 108/110）**，绝不能卸载/清数据/清桌面。
- 模拟器：`127.0.0.1:16416`（MuMu Android 15，Lawnchair）；所有 `connectedDebugAndroidTest` 在这里跑。
- 最近验收：
  - JVM 单测 4 suites / 26 tests / 0 failures；
  - Android 15 模拟器设备测试 16/16；
  - Release `assembleRelease` 成功，`apksigner verify --verbose --print-certs` v2 通过（debug cert SHA-256 `ce8fd9fd42e49261772f2f7d8c73246019acee977f01c569b4aa62d4bbb0203c`）；
  - 真机覆盖安装 `versionCode=7 / versionName=1.0.0` 成功，原数据保留；冷启动正常；小部件无 `InflateException`；
  - 真机跨日（2027-01-01 00:00 后）确认小部件自动显示 12 月 31 日并固定高亮今天；备注星标显示在 APP 月历及小部件（1 月 2 日）。
- 构建/测试命令、签名校验、真机安装模板都在全局手册 §5；本地路径见 §0/工具链。
- 资源生成器调用（Python 路径见全局手册）：
  ```powershell
  $py = 'C:\Users\Admin\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe'
  & $py 'D:\QingXuAndroid\tools\generate_icons.py'
  & $py 'D:\QingXuAndroid\tools\generate_star_icon.py'
  & $py 'D:\QingXuAndroid\tools\generate_widget_layouts.py'
  & $py 'D:\QingXuAndroid\tools\generate_widget_preview.py'
  ```
  改布局/图标/星标后先跑对应脚本再编译。

#### 6.1 发布 APK 步骤（以后更新版本）

1. 修改 `app/build.gradle.kts` 的 `versionCode`（每次发布 +1）和 `versionName`（如 1.0.1）；不要改签名配置。
2. 确保生成资源最新；运行 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`（`ANDROID_SERIAL=127.0.0.1:16416`）、`assembleRelease`。
3. `apksigner verify --verbose --print-certs` 检查；复制到 `dist\泰提斯·轻序-vX.Y.Z.apk`，更新 `SHA256.txt`、`README.md`、`CHANGELOG.md`、`docs/final-release-report.md` 和本文件。
4. 真机 `adb install -r`（先唤醒解锁），冷启动并查 logcat 无崩溃/无 `InflateException`，看 `versionCode/versionName`。
5. 如需发 GitHub：更新仓库源码与 `docs\轻序-专属操作手册.md`、创建 GitHub Release/tag（如 `v1.0.1`），上传 APK 与校验文件；个人用途使用 debug 签名即可，不声称是商店签名。

---

### 7. 明确不做（不要误以为已有/不要擅自加回）

- 云同步、账号登录、服务器：没有；不显示“已同步”。
- 上下班工时、加班、薪资自动计算：规格未定义，未做。
- 系统闹钟/提醒：已删除，**不要恢复**。
- 应用商店正式签名：当前使用 debug 证书供个人安装；换签名会丢覆盖安装能力，必须先备份。
- 小部件 4×2/2×2 是摘要卡片，不是完整月历；4×4 才是完整月历。
- 不要清理用户真机已有排班/备注/背景/桌面小部件；测试写入逻辑放模拟器与单测。

---

### 8. GitHub 发布信息（2026-12-31）

- 仓库：`https://github.com/Jinli66/qingxu-android`
- 默认分支：`main`
- 标签/Release：`v1.0.0`（泰提斯·轻序 v1.0.0）
- Release 页面：`https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0`
- Release 附件：
  - `QingXu-v1.0.0.apk`：`https://github.com/Jinli66/qingxu-android/releases/download/v1.0.0/QingXu-v1.0.0.apk`（14,272,547 字节，SHA-256 `32B1ED07F43AB1582F93ACC40F1E3B41AEDE2E9EA8FAEFCF49C301798DD46AD6`）
  - `Handbook.md`：正式合并版《开发与维护手册》（通用经验 + 轻序专属规则）
  - `SHA256.txt`
  - `Android-Development-Guide.md`
  - `QingXu-Project-Guide.md`
- 上传内容：工程源码（不含 `.gradle`、`build`、`local.properties`、临时截图/缓存）、文档、Release APK。
- 仓库文档导航：`README.md`（项目介绍与截图预览）、`docs/HANDBOOK.md`（合并版主文档）、`docs/操作文档-Android通用.md` 与 `docs/轻序-专属操作手册.md`（面向 AI 的拆分版）。
- 本地文档分工：
  - 全局通用：`D:\DeskBox\其他\APP\操作文档-Android通用.md`
  - 轻序专属：`D:\QingXuAndroid\docs\轻序-专属操作手册.md`（工作区副本 `D:\DeskBox\其他\APP\操作文档-轻序专属.md` 同步）
  - 旧的合并版 `操作文档.md` 已拆分删除，避免下一位 AI 把它整份读入浪费 token。

---

### 9. 给继续维护轻序的 AI 的提示词

> 你是我的 Android 开发助手。先读全局手册 `D:\DeskBox\其他\APP\操作文档-Android通用.md`，再读轻序专属手册 `D:\QingXuAndroid\docs\轻序-专属操作手册.md`。  
> 工程实际路径 `D:\QingXuAndroid`（ASCII），工作区 `D:\DeskBox\其他\APP\QingXuAndroid` 是目录联接。设计优先：年轻、欢快、轻松、明亮、圆润、现代、整齐、简洁、方便；少写说明，APP 与小部件统一风格。  
> 小米真机 `IBAIKVPZOZ6XIBDU` 只做 `adb install -r` 覆盖安装、启动、截图、logcat；绝不卸载/清数据/清桌面/跑 connected 测试。全部 connected 自动化测试只在 MuMu 模拟器 `127.0.0.1:16416` 跑。  
> 修改前先读源码；改小部件布局/图标/星标后先跑 `tools/` 对应 Python 生成脚本再编译；小部件只能用 RemoteViews 支持的 FrameLayout/LinearLayout/TextView/ImageView，绝不能出现 Space/View；小部件固定高亮今天、不跟随 APP 选中、底部不要加横线、备注用立体金星、闹钟功能不要加回。  
> 每次改完：`testDebugUnitTest` → 模拟器 `connectedDebugAndroidTest` → `assembleRelease` → `apksigner` 校验 → 真机 `install -r` 验证；更新专属手册、README、CHANGELOG、发布报告；版本升级时递增 `versionCode` 并考虑 GitHub Release。
