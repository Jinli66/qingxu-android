# 泰提斯·轻序（QingXu）

[English](#english) · [中文](#泰提斯轻序)

**原生 Android 工时与排班助手 · 真正的桌面小部件**  
Kotlin + Jetpack Compose + Room + DataStore + AppWidget（不是网页套壳）

[![Release](https://img.shields.io/github/v/release/Jinli66/qingxu-android?label=release&color=2563EB)](https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0)
[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.12-4285F4)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/license-personal%20project-lightgrey)](#说明)

> 极简、明亮、圆润的本地排班与打卡工具。设计比功能堆砌更重要。  
> 开发者：**锦鲤** · 当前版本：**1.0.0（versionCode 7）**

---

## 预览

| 首页月历 | 批量排班 | 设置 | 4×4 小部件预览 |
| :---: | :---: | :---: | :---: |
| ![首页](docs/screenshots/home.png) | ![排班编辑](docs/screenshots/schedule-editor.png) | ![设置](docs/screenshots/settings.png) | ![小部件](docs/screenshots/widget-preview.png) |

---

## 功能亮点

- **原生 Compose 界面**：明亮浅色 / 深色主题；圆润卡片与分段控件；白色圆形滑块；顶部自动消失的轻提示。
- **月历与节假日**：支持周日/周一起始、农历与节日开关、非当月日期淡显；法定节假日顶部绿线（含跨月与 2027 年元旦 1–3 日）；点击年月可展开月份 / 年份网格。
- **排班**：值班 / 值周 / 休息三类；圆点、文字、连接条三种标记；支持同一天多类型；连接条为日期背后圆角底色，只有连续同类型才连接。
- **全局批量编辑**：打开即显示已有排班；切换类型保留各类型未保存草稿；连续模式支持多段不连续区间；单点模式、撤销、清空选择、清空本月；一次保存事务提交全部类型。
- **当天备注**：底部日期卡片填写备注 / 日程（最多 500 字）；有备注日期在 APP 与小部件中显示立体金色星标。
- **工时打卡**：每月一次幂等打卡、历史记录与删除。
- **独立背景**：APP 背景、桌面小部件背景、启动页背景三处独立；支持本地图片或 https 链接（≤5MB）、透明度、裁切填满 / 完整显示、恢复默认；小部件和启动页带实时预览。
- **数据与备份**：JSON 导出 / 导入（排班、打卡、备注）、清空本机数据；导入先校验、单事务合并；无云同步、不伪造同步状态。
- **原生桌面小部件**：4×4 月历（首选）、4×2 近期安排、2×2 今日摘要；固定高亮今天；底部图例；跨月节假日；备注星标；点击日期深链打开对应日期。
- **模块化设置**：外观、日历、背景、数据与备份、关于独立入口；关于页展示开发者与版本号。
- **仅本机**：排班、打卡、备注、背景只保存在本机，无需账号与网络。

### 明确不做

- 云同步 / 账号登录
- 上下班工时、加班与薪资自动推算
- 系统闹钟 / 提醒（已按需求移除，不恢复）
- 应用商店正式签名（当前为个人安装 Debug 证书）

---

## 设计理念

本项目首先是一套**审美与交互规范**，其次才是功能集合：

1. **年轻、欢快、轻松、明亮、圆润、现代、整齐、简洁、方便**
2. **设计优先于功能数量**：宁可少堆功能，也不让界面臃肿、老气、杂乱
3. **少写说明文字**：靠清晰的标签、图标与占位符表达，而不是大段“功能声明”
4. **克制的色彩系统**：页面 `#F5F8FD`、品牌蓝 `#2563EB`、卡片白；语义色固定且精简
5. **圆润一致**：卡片 20–24dp、按钮 12–16dp、主按钮胶囊
6. **交互细节**：连续选择无缝底色；单日选中实心品牌色 + 白字；滑块为白色圆点；提示置顶且自动消失；有备注的日期用立体金色星标
7. **APP 与小部件像一套产品**：共享语义色、字体层级与间距比例；星期和日期放在同一个浅色模块内
8. **跨品牌优先**：使用 Android 公共 API，适配小米 HyperOS 但不绑定私有接口
9. **不造假功能**：未实现的同步、计算不会伪装成已存在

---

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 | Kotlin 2.2.21 |
| UI | Jetpack Compose（BOM 2025.12.00）、Material 3、单 Activity + 状态路由 |
| 本地数据库 | Room 2.8.5（KSP 2.2.21-2.0.5） |
| 偏好设置 | DataStore Preferences 1.2.1 |
| 序列化 | kotlinx.serialization JSON 1.9.0 |
| 小部件 | 原生 Android AppWidget（RemoteViews） |
| 构建 | Android Gradle Plugin 8.13.2、Gradle 8.13、JDK 21 |
| SDK | compileSdk / targetSdk 36，minSdk 26 |
| 架构 | 单 Activity + ViewModel + StateFlow + Repository + Room/DataStore |

---

## 项目结构

```text
.
├─ app/
│  ├─ src/main/java/com/qingxu/app/
│  │  ├─ data/          Room 实体、DAO、数据库、Repository、SettingsStore、背景仓库
│  │  ├─ domain/        日期逻辑、排班草稿状态机、JSON 备份编解码、数据模型
│  │  ├─ ui/            MainViewModel、页面、组件、主题、启动页
│  │  ├─ util/          农历与法定节假日规则
│  │  └─ widget/        AppWidgetProvider、Updater、Renderer、状态存储
│  ├─ src/main/res/     布局、图标、背景、小部件资源
│  ├─ src/test/         JVM 单元测试
│  ├─ src/androidTest/  模拟器设备端测试
│  └─ schemas/          Room 数据库导出 schema
├─ docs/                开发与维护手册、发布报告、截图
├─ tools/               图标 / 星标 / 小部件布局 / 预览图生成脚本
├─ artwork/             原始图标素材
├─ gradle/              Gradle Wrapper 与版本目录
├─ dist/                本地发布产物（不提交源码仓库）
└─ CHANGELOG.md
```

---

## 快速开始

### 环境

- JDK 21（Microsoft OpenJDK 21 已验证）
- Android SDK：Platform 36、Build Tools 37.0.0、Platform Tools
- Gradle Wrapper 已随仓库提供，无需额外安装 Gradle

PowerShell 设置环境变量：

```powershell
$env:JAVA_HOME = 'D:\QingXuDev\jdk-21'
$env:ANDROID_HOME = 'D:\QingXuDev\android-sdk'
$env:ANDROID_SDK_ROOT = 'D:\QingXuDev\android-sdk'
$env:GRADLE_USER_HOME = 'D:\QingXuDev\gradle-home'
Set-Location D:\QingXuAndroid
```

> 工程必须放在纯 ASCII 路径（如 `D:\QingXuAndroid`），避免 AGP 对中文路径报错。路径可按本机实际安装位置调整。

### 构建与测试

```powershell
# JVM 单元测试 + Debug APK
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug

# 设备端 UI/数据/小部件测试：仅在模拟器运行！
$env:ANDROID_SERIAL = '127.0.0.1:16416'
.\gradlew.bat --no-daemon --console=plain connectedDebugAndroidTest

# Release APK
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleRelease

# 签名校验
& 'D:\QingXuDev\android-sdk\build-tools\37.0.0\apksigner.bat' verify --verbose --print-certs '.\app\build\outputs\apk\release\app-release.apk'
```

当前验证结果：

- JVM 单元测试：**26 / 26 通过**
- Android 15 模拟器设备测试：**16 / 16 通过**
- 真机小米（HyperOS / Android 17）：覆盖安装成功、冷启动正常、小部件无加载异常、原数据保留

### 安装到手机

从 [Releases](https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0) 下载 `QingXu-v1.0.0.apk`，或使用 ADB 覆盖安装（保留数据）：

```powershell
$adb = 'D:\QingXuDev\android-sdk\platform-tools\adb.exe'
& $adb -s IBAIKVPZOZ6XIBDU install -r '.\dist\泰提斯·轻序-v1.0.0.apk'
& $adb -s IBAIKVPZOZ6XIBDU shell am start -n com.qingxu.app/.MainActivity
```

> 真机请勿运行 `connectedDebugAndroidTest`（会卸载重装并清除数据）。小米小部件入口：桌面长按 → 小部件 → 全部应用 → 安卓小部件 → 最底部「泰提斯·轻序」。

---

## 文档

为避免每次让 AI 读取无关内容，文档同时提供**合并版（面向人）**与**拆分版（面向 AI，节省 token）**：

| 文档 | 用途 |
| --- | --- |
| [`docs/HANDBOOK.md`](docs/HANDBOOK.md) | **正式合并版《开发与维护手册》**：完整设计理念、Android 通用经验、轻序专属规则、构建测试、避雷清单 |
| [`docs/操作文档-Android通用.md`](docs/操作文档-Android通用.md) | 拆分版：跨项目通用 Android 原生开发与小部件指南（未来做其他软件只读这份） |
| [`docs/轻序-专属操作手册.md`](docs/轻序-专属操作手册.md) | 拆分版：仅维护本项目时阅读的规则、源码地图、数据与避坑 |
| [`CHANGELOG.md`](CHANGELOG.md) | 版本更新记录 |
| [`docs/final-release-report.md`](docs/final-release-report.md) | 1.0.0 发布与真机验证报告 |

给 AI 的阅读指令：

- 做**新的 Android 软件或小部件**：只读 `docs/操作文档-Android通用.md`
- 维护**泰提斯·轻序**：先读通用手册，再读 `docs/轻序-专属操作手册.md`（或直接读 `docs/HANDBOOK.md`）

---

## 版本与发布

- 当前版本：**1.0.0**（`versionCode = 7`）
- 包名：`com.qingxu.app`
- 标签：`v1.0.0`
- Release：[泰提斯·轻序 v1.0.0](https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0)
- APK 附件：[`QingXu-v1.0.0.apk`](https://github.com/Jinli66/qingxu-android/releases/download/v1.0.0/QingXu-v1.0.0.apk)（14,272,547 字节）
- Release 同时提供 [`Handbook.md`](https://github.com/Jinli66/qingxu-android/releases/download/v1.0.0/Handbook.md)（合并手册）、通用手册、项目专属手册与 `SHA256.txt`
- SHA-256：`32B1ED07F43AB1582F93ACC40F1E3B41AEDE2E9EA8FAEFCF49C301798DD46AD6`
- 签名：APK Signature Scheme v2 通过（本机 Android Debug 证书，仅供个人安装；商店发布需替换为正式签名，换签名会导致无法覆盖旧安装，请先导出 JSON 备份）

发布新版本时：

1. 修改 `app/build.gradle.kts` 的 `versionCode`（递增）与 `versionName`
2. 运行 `testDebugUnitTest`、模拟器 `connectedDebugAndroidTest`、`assembleRelease`
3. 用 `apksigner` 校验签名与 SHA-256
4. 更新文档与 `CHANGELOG.md`，提交并打标签 `vX.Y.Z`
5. 创建 GitHub Release 并上传 APK 与文档附件

---

## 说明

- 个人项目；未声明开源许可证，代码与文档归作者锦鲤所有。
- 不包含云同步、账号登录、薪资工时推算、系统闹钟功能。
- 如需反馈或继续开发，请阅读 [`docs/HANDBOOK.md`](docs/HANDBOOK.md) 中的数据安全、测试与避雷章节。

---

<a id="english"></a>
## English (Brief)

**QingXu** is a native Android shift-scheduling and attendance app built with Kotlin, Jetpack Compose, Room, DataStore, and a real AppWidget (4×4 calendar, 4×2 summary, 2×2 today card — no WebView wrapper). It features a bright, friendly, rounded UI; multi-type shift drafting with atomic save; per-day notes with a glossy star marker; a month/year picker; holiday markers; three independent backgrounds (app / widget / launch); JSON backup and restore; and a local-only privacy model.

- Release: [v1.0.0](https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0)
- Full handbook (Chinese): [`docs/HANDBOOK.md`](docs/HANDBOOK.md)
- General Android guide (for AI reuse): [`docs/操作文档-Android通用.md`](docs/操作文档-Android通用.md)
- Project-specific guide: [`docs/轻序-专属操作手册.md`](docs/轻序-专属操作手册.md)
