# Android 通用开发与小部件操作手册（跨项目）

> 用途：以后做新的 Android 原生 APP 或桌面小部件时，只把这份文件交给 AI 即可。  
> 本文件不包含任何具体 App 的业务需求；如果任务是维护某个已有 App，再额外提供那个 App 的专属文档。  
> 最后更新：2026-12-31

---

## 1. 一句话定位与使用方式

这是一套已经在 Windows 本机实际跑通的 Android 开发工作流：**Kotlin + Jetpack Compose + Room + DataStore + 原生 AppWidget**。  
用户不懂代码，需要 AI 从环境检查、设计、编码、编译、自动化测试、真机安装到文档交付全流程负责，不要中途把技术选择推回给用户。

**给新 AI 的开场提示词：**

> 你是我的 Android 开发助手。请完整阅读 `D:\DeskBox\其他\APP\操作文档-Android通用.md`，再按我这次的新需求设计并实现。先识别本机已安装的工具，只补缺失依赖；设计比功能数量重要；每个阶段实际编译、测试、安装验证；最终交付可安装 APK、源码和更新后的文档。

---

## 2. 用户的设计理念（优先级高于功能数量）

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

## 3. 本机环境与路径（全局，不含具体 App 业务）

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

### 3.1 构建前环境变量（PowerShell）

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

### 3.2 设备

| 设备 | 标识 | 用途 |
| --- | --- | --- |
| 用户小米真机（REDMI K90 Max，Android 17 / HyperOS） | `IBAIKVPZOZ6XIBDU` | 覆盖安装、真机界面检查、小部件真实显示、最终验收 |
| MuMu Android 15 模拟器 | `127.0.0.1:16416`（显示名 `SM-G9900 - 15`） | **所有 connected 自动化测试只在这里跑** |

如果模拟器没连接：`adb connect 127.0.0.1:16416`。先用 `adb devices -l` 确认真机/模拟器都在线。

---

## 4. 新项目/迭代的标准流程

### 阶段 0：环境与需求
1. 检查本机已安装的 JDK / SDK / Gradle / Git / Android Studio / 模拟器 / 设备连接，只补缺失依赖。
2. 先给出环境检查与安装计划，得到确认后再安装（用户确认过工具链可沿用）。
3. 明确“不造假功能”的边界：没有需求支撑的计算、同步、登录不做。

### 阶段 1：最小可启动工程
- 新建 ASCII 路径工程，Kotlin + Compose，配置 Gradle Wrapper。
- `compileSdk = 36`、`targetSdk = 36`、`minSdk = 26` 是目前已验证可用的组合（可按需求调整，但别随意跨太大版本）。
- 先做到能编译、能安装、能冷启动，再继续做功能。

### 阶段 2：数据层与功能
- Room 实体/DAO/迁移、DataStore 设置、Repository 事务。
- 先写纯 JVM 逻辑（日期、草稿状态机、JSON 编解码、规则计算）和单元测试，再做 UI。
- Compose 单 Activity + ViewModel + StateFlow；页面模块化，不把所有设置堆在一个长页面。
- 每个阶段都编译、测试、汇报；不要一次性生成完再修。

### 阶段 3：小部件
- 原生 `AppWidgetProvider` + `RemoteViews`，不是网页壳，也不要只在 APP 里做个假卡片。
- 4×4 作为主形态，兼容 4×2 / 2×2；具体细节见 §6。
- 先让模拟器注册成功，再在用户真机手动添加验证；MIUI/HyperOS 入口常在「全部应用 → 安卓小部件」最底部。

### 阶段 4：发布与交付
- 跑 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`、`assembleRelease`。
- 用 `apksigner` 校验签名，`adb install -r` 覆盖安装真机（绝不 uninstall）。
- 启动并看 logcat 是否有崩溃、`InflateException`，截图确认。
- 把 APK、文档、SHA-256、变更记录放进 `dist/`，同步备份操作文档。

---

## 5. 构建、测试、安装命令模板

```powershell
# 单元测试 + Debug 构建
Set-Location D:\YourAndroidProject
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug

# 模拟器设备测试（必须在模拟器，绝不在真机跑 connected 测试！）
$env:ANDROID_SERIAL = '127.0.0.1:16416'
.\gradlew.bat --no-daemon --console=plain connectedDebugAndroidTest

# 发布构建
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleRelease

# 签名校验
$env:JAVA_HOME = 'D:\QingXuDev\jdk-21'
& 'D:\QingXuDev\android-sdk\build-tools\37.0.0\apksigner.bat' verify --verbose --print-certs 'D:\YourAndroidProject\app\build\outputs\apk\release\app-release.apk'
```

### 5.1 真机覆盖安装（保留数据）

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

### 5.2 真机截图与 UI 辅助

```powershell
& $adb -s IBAIKVPZOZ6XIBDU shell screencap -p /sdcard/ui.png
& $adb -s IBAIKVPZOZ6XIBDU pull /sdcard/ui.png 'D:\Project\artifacts\ui.png'
& $adb -s IBAIKVPZOZ6XIBDU shell uiautomator dump /sdcard/ui.xml
& $adb -s IBAIKVPZOZ6XIBDU pull /sdcard/ui.xml 'D:\Project\artifacts\ui.xml'
& $adb -s IBAIKVPZOZ6XIBDU logcat -d -t 300 AndroidRuntime:E '*:S'
```

注意：某些机型 `adb pull` 出的 PNG 扩展名，实际字节可能是 WebP；读图工具若报格式不符，复制成 `.webp` 或转换后再看。PowerShell 5.1 读 UTF-8 文档易乱码，查看文档用 `read` 工具而不是默认 `Get-Content`。

---

## 6. 原生桌面小部件（AppWidget / RemoteViews）实战规范

### 6.1 RemoteViews 只支持极少数控件（最高频大坑）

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

### 6.2 小部件结构与尺寸
- `AppWidgetProviderInfo`（`res/xml/...`）：
  - 主形态 4×4：`minWidth/minHeight = 250dp`，`targetCellWidth/Height = 4`，`minResizeWidth/Height = 110dp`，`resizeMode="horizontal|vertical"`，`updatePeriodMillis=0`（靠事件更新），`previewImage` 必须配置（小米小部件列表需要）。
  - 4×4 高度 ≥380dp 可切换高版布局，固定行高避免日期上下过稀；普通 4×4 用权重。
- 布局生成脚本（可选但推荐）：用 Python 生成 42 格布局与 drawable，避免手写重复 XML；**生成脚本后必须重新运行脚本再编译**。
- 布局内不要留下不支持控件；可以写脚本扫描所有 `<Element` 名白名单校验。
- 固定高亮“今天”，不跟随 APP 内选中日期跑；翻月只改显示月份，底部摘要仍显示今天。今天即使与排班色条重合，也要用实心品牌色圆 + 白字/对勾突出。
- 小部件主题默认只跟随系统深浅色，不读取 APP 内的主题设置，避免 APP 切深色后小部件白字看不清。
- 同一天有多类型排班时，连接条/底条用主类型（按固定顺序）或渐变；底部图例只在圆点/连接条模式显示，文字模式隐藏。
- 小部件与 APP 共用同一套设计语言：星期和日期放在同一个浅色圆角模块里，比例一致；如果已整合为模块，底部横线就删掉（用户不喜欢重复分隔）。

### 6.3 交互与刷新
- 点击翻月/回到今天：用 `PendingIntent.getBroadcast` + 唯一 requestCode + `FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE`；Intent 用 data URI 区分 widgetId/action。
- 点击日期/底部摘要：`PendingIntent.getActivity` 深链到 MainActivity（如 `scheme://open/widget/{id}/date/{epochDay}`），带 extras 在 `onNewIntent`/`onCreate` 处理。
- 刷新时机：`ACTION_APPWIDGET_UPDATE`、`onAppWidgetOptionsChanged`、`ACTION_DATE_CHANGED`、`ACTION_TIME_CHANGED`、`ACTION_TIMEZONE_CHANGED`、`ACTION_BOOT_COMPLETED`、`ACTION_MY_PACKAGE_REPLACED`，以及 APP 内数据变更后主动 `updateAll()`。
- Provider 里用 `goAsync()` + 协程读取数据库，结束务必 `finish()`；异常要捕获避免系统 ANR/崩溃。
- 每次更新从数据库/DataStore/SharedPreferences 读最新数据；不要缓存旧列表导致保存后小部件不更新。
- 更新后真机若桌面仍显示旧样子：先看 logcat 是否 `InflateException`；覆盖安装会触发 `MY_PACKAGE_REPLACED` 自动刷新，不需要也不应该清用户桌面/卸载应用。
- HyperOS 入口：桌面长按 → 小部件 → 全部应用 → 安卓小部件 → 最底部；模拟器 Lawnchair 也能测试添加/拖动（拖拽可用 `input motionevent` 手势）。

### 6.4 小部件里的图片/图标
- 备注星标、日期底条、节假日线等都用 drawable/PNG；用 `TextView` 背景或 `ImageView` 设置。
- 如果要动态换图标，可用 `RemoteViews.setImageViewResource`；需要漂亮效果就预生成多密度 PNG，不要用 emoji 字符当正式图标。

---

## 7. UI/UX 通用避坑清单

### 7.1 Compose 页面
- **设置页不要做成一条很长的混合页**：拆成可点击模块入口（如 外观 / 日历 / 背景 / 数据与备份 / 关于），每个模块独立子页；首页只保留入口图标。
- 不要把“仅本机/隐私说明”放得满屏都是；简短一张说明卡即可。
- 所有可点击的列表/设置要有正确返回栈（`BackHandler` 与顶部返回一致），模块页返回回设置主页，设置主页返回首页。
- 长按/返回/取消要避免意外清空用户输入；未保存修改退出前二次确认。
- 顶部提示用自定义 Top Toast + `LaunchedEffect(message)` 延时清除；如果新消息覆盖旧消息，注意用状态或 cancel 旧协程，**不能永久停留**。
- 启动页如果是 Compose 覆盖层，测试类 UI 测试要等待它消失（给覆盖层 `testTag("launch_screen")`，用 `waitUntil { onAllNodesWithTag(...).fetchSemanticsNodes().isEmpty() }`，不要用固定 `Thread.sleep`）。

### 7.2 选中态/连续底色
- 连续区间用 `drawBehind` 按每行画整段 `RoundRect`，或每个格以“是否为同类型相邻”为条件决定左右圆角为 0；不要在每格各画一个圆角胶囊导致接缝。
- 不要让父布局 `clip(RoundedCornerShape(12.dp))` 把满宽底条裁出缺口；只裁需要圆角的单个背景或内容。
- 单日选中不要同时画外圈和内圆（容易看起来重影）；用实心底色 + 白字，或在连接条模式下加深同色底条 + 深色加粗字。
- 有节假日线时，绿线要独立于选中底色/排班底色（放在日期上方独立位置，颜色可半透明区分跨月）；不要和底色混成一团。
- 跨月日期显示节假日标记时要降低透明度（例如当月 80%、非当月 46%），保证能看出是相邻月份。
- 月份/年份选择可做成两级：点年月标题→月份网格；点年份标题→年份网格（如 2020–2029，可前后翻十年），比只支持月度左右翻更现代。

### 7.3 滑块（Material3 坑）
- 新版 Material3 `Slider` 的 thumb 可能显示为竖直胶囊条，看起来像“竖线”很丑。
- 自己用 `Canvas` 写 `BrandSlider`：圆角蓝色轨道 + 未选浅灰轨道 + 白色圆滑块（11dp 半径）+ 轻阴影/品牌色细描边；支持点击跳转、横向拖动、`semantics { progressBarRangeInfo; setProgress }`、禁用透明度；用 `rememberUpdatedState` 避免手势闭包捕获旧值；`onSizeChanged` 获取宽度。
- 所有 slider（不透明度、背景透明度等）统一用这个组件。

### 7.4 插画/图标
- 用户提供的头像/插画做应用图标时：生成多密度 `mipmap-*`（adaptive foreground/background + 圆角 legacy + 圆形），同时生成应用内 `BrandMark` PNG，保证桌面图标、启动页、关于页一致。
- 需要“立体金星”这类小图标：用 Pillow 绘制多层渐变、高光、阴影、细描边 PNG（64–96px 多倍），放 `drawable-nodpi`；不要直接用 `⭐` 字符，不同手机字体渲染差异大。
- 想更有质感但不想做复杂动画时，静态带高光/阴影的 3D 风图标是安全选择；用户也接受“动态或静态，至少好看”。

---

## 8. 数据层/系统集成经验

### 8.1 Room 与迁移
- 数据库升级必须写 `Migration(old, new)`，`addMigrations(...)`，不要 `fallbackToDestructiveMigration`（会丢用户数据）。
- 新增表/字段后更新 schema 导出；DAO 用 `OnConflictStrategy.REPLACE/ABORT` 按语义选；多类型批量保存用 `database.withTransaction { ... }` 一次提交。
- 应用层常驻数据用 `StateFlow`（ViewModel 用 `stateIn`）；保存前先在内存构建变更映射，保存后更新内存缓存避免读旧值。
- 备份 JSON 增加新字段必须是可选并带默认值，旧版本备份仍能解码；`ignoreUnknownKeys = true`。

### 8.2 文件与背景图
- 本地/网络图限制大小（如 5MB），在 IO 线程校验/解码/裁剪；预览先暂存临时文件，点“应用”才原子替换正式文件；支持恢复默认。
- 三处背景（APP / 小部件 / 启动页）独立文件，默认透明度可不同（如 APP 100%、小部件 32%）；保存后通知小部件刷新。
- 网络图只允许 https；检查 HTTP code/Content-Length；失败给出简短错误，不崩溃。
- 调用 SAF 选择图片/导出 JSON 用系统文件选择器，不申请宽泛存储权限。

### 8.3 闹钟/系统集成（谨慎）
- 老式系统时间滚轮 Dialog、某些品牌时钟的“修改闹钟”界面很难看，用户明确不要；如果要做时间选择，优先在 APP 内用现代 Material3 `TimePicker`。
- `AlarmClock.ACTION_SET_ALARM` 在不同品牌表现不同：有的会打开时钟 App，有的忽略 `EXTRA_SKIP_UI=true` 仍跳转界面；没有时钟 App 的设备会直接失败（ActivityNotFoundException）。不要向用户承诺“调度成功”，但需要 `SET_ALARM` 权限声明与 `<queries>`（若使用 resolveActivity）。
- 如系统闹钟不可控/用户嫌丑，用户可能要求直接删除功能；删除要彻底：删 `AlarmUtils`、UI 入口、权限、`<queries>`、字符串文案与测试；并提醒之前写入系统时钟的测试闹钟需要手动删。
- 本项目最终结论：**不要恢复闹钟功能**。

---

## 9. 工具与资源脚本

- Gradle Wrapper 固定版本放工程内，`.gradle`、`build`、`.kotlin` 不入库。
- Python（预装 Pillow/numpy 等）做资源生成：
  - 小部件布局生成脚本（写 `app/src/main/res/layout/*.xml` 与 drawable shape）
  - 预览图生成脚本（`drawable-nodpi/widget_preview_4x4.png`，保证和真实小部件一致：分组模块、今天实心圆、星标/节假日线等）
  - 应用图标生成脚本、星标/小插画生成脚本
- 修改生成脚本后必须重新运行并检查生成结果（例如 grep 是否残留不支持的 `Space`/`View`），再 Gradle 编译。
- 脚本里的 XML 字符串注意 `dp/sp` 不要重复拼成 `spsp`（曾导致 AAPT 报错 `12spsp is incompatible`）。
- Kotlin 中多段渐变构造若用 `List<Pair<Float, Color>>` 要 `Brush.verticalGradient(*stops.toTypedArray())`。

---

## 10. 给下一位 AI 的执行纪律与提示模板

### 10.1 执行纪律
- 每一步先在内部想清楚再改；改文件前先读文件，不凭记忆覆盖。
- 一次改一类问题，改完就编译/测试；不要一口气改几十个文件后不验证。
- 用户报告问题优先复现/看日志（`adb logcat`），不要猜；例如小部件加载失败要先查 `InflateException` 具体哪个控件。
- 用户对设计不满意时，不要只解释“这是 Material 默认样式”；直接换实现（自绘滑块、自绘 PNG、自画无缝底条等）。
- 用户没确认的破坏性操作（清空真实排班、卸载应用、重置手机）不要做；自动化测试只在模拟器。
- 不要在回复里贴大篇策略/免责声明；直接交付代码、验证结果和必要说明。
- 文档分层：**通用经验写全局文档，业务专属信息写项目专属文档**；不要把所有细节塞给未来每个新项目的 AI。

### 10.2 新 Android 项目开场提示词（复制给 AI）

> 你是我的 Android 开发助手。先完整阅读 `D:\DeskBox\其他\APP\操作文档-Android通用.md`。我的新需求是：{这里写需求}。  
> 设计原则高于功能数量：年轻、欢快、轻松、明亮、圆润、现代、整齐、简洁、方便；减少说明文字；APP 与小部件同一套视觉语言。  
> 本机工具链在 `D:\QingXuDev`（JDK 21、Android SDK、Gradle 缓存）已就绪，不要重复安装；工程放纯 ASCII 路径。  
> 小米真机序列号 `IBAIKVPZOZ6XIBDU`，MuMu Android 15 模拟器 `127.0.0.1:16416`。所有 connected 自动化测试只能在模拟器跑；真机只允许 `adb install -r` 覆盖安装，不卸载、不清数据、不在真机跑 connected 测试。  
> 小部件只能用 RemoteViews 支持的控件（FrameLayout/LinearLayout/TextView/ImageView 等），不要用 Space 或普通 View；改完布局先跑资源生成脚本再编译，并看 logcat 确认无 `InflateException`。  
> 按阶段实现：先环境检查与计划，再最小可启动工程，再业务与数据层，再小部件，最后实际编译、单元测试、模拟器设备测试、release 构建、签名校验、真机覆盖安装验证，并交付 APK、更新专属文档。

### 10.3 已有 App 的维护提示词

> 先读全局文档 `D:\DeskBox\其他\APP\操作文档-Android通用.md`；如果任务涉及「泰提斯·轻序」，再读 `D:\QingXuAndroid\docs\轻序-专属操作手册.md`。  
> 先读要改的源码，定位日志/根因，再做最小改动；每次改完跑 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`、`assembleRelease`、`apksigner`、真机 `install -r`，更新专属文档与变更记录。

---

## 11. 通用交付检查清单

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
