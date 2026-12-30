# 泰提斯·轻序｜工时与排班助手（Android 原生版）

> 原生 Kotlin + Jetpack Compose APP + 原生 AppWidget 桌面小部件。不是网页套壳。

- **当前状态：已完成并发布 1.0.0（versionCode 7）**
- 包名：`com.qingxu.app`
- 开发：锦鲤
- 最终安装包：`dist\泰提斯·轻序-v1.0.0.apk`
- 通用 Android 开发/小部件手册（其他软件也适用）：[`docs/操作文档-Android通用.md`](docs/操作文档-Android通用.md)
- 轻序项目专属手册（仅维护本项目时阅读）：[`docs/轻序-专属操作手册.md`](docs/轻序-专属操作手册.md)
- GitHub 仓库与发布：[`Jinli66/qingxu-android`](https://github.com/Jinli66/qingxu-android) · [`v1.0.0 Release`](https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0)

## 设计取向

年轻、欢快、轻松、明亮；圆润、现代、整齐、简洁、方便。减少说明文字，不堆砌功能；小部件和 APP 保持同一套视觉语言。后续开发同类软件请沿用该方向。

## 功能

- 原生月历：周日起/周一起始、农历与节日、法定节假日顶部绿线（跨月淡绿）、月份/年份两级快速跳转
- 排班：值班 / 值周 / 休息；圆点 / 文字 / 连接条标记；同一天可多类型
- 批量排班：全局视图显示所有类型已有安排；连续区间累计选择、单点、撤销；跨类型草稿一次保存；清空选择 / 清空本月
- 当天备注：底部日期卡片进入备注/日程，有备注的日期在 APP 与小部件中显示立体金色星标
- 工时打卡：每月一次、本月状态、历史记录、删除
- 背景：APP / 小部件 / 启动页三处独立自定义，本地或网络图片，支持透明度、裁切、恢复默认与实时预览
- 设置：外观、日历、背景、数据与备份、关于分模块
- 数据：JSON 导出/导入（含排班、打卡、备注）、清空本机数据
- 桌面小部件：原生 4×4 月历（优先）、4×2 近期安排、2×2 今日摘要；固定高亮今天；底部图例；今天是实心蓝圆；无底部横线；小米 HyperOS 入口：桌面长按 → 小部件 → 全部应用 → 安卓小部件 → 最底部「泰提斯·轻序」
- 不做：云同步、工时/薪资自动计算、闹钟（已按需求删除）

## 路径与工具链

| 项 | 位置 |
| --- | --- |
| 工程实际目录（必须 ASCII） | `D:\QingXuAndroid` |
| 工作区目录联接 | `D:\DeskBox\其他\APP\QingXuAndroid` |
| JDK | `D:\QingXuDev\jdk-21`（Microsoft OpenJDK 21.0.13.1） |
| Android SDK | `D:\QingXuDev\android-sdk`（platform 36、build-tools 37.0.0、platform-tools 37.0.3） |
| Gradle 缓存 | `D:\QingXuDev\gradle-home`（Wrapper 8.13） |
| 最终交付目录 | `D:\QingXuAndroid\dist` |
| 截图证据 | `D:\QingXuAndroid\artifacts` |

## 构建与测试

```powershell
$env:JAVA_HOME = 'D:\QingXuDev\jdk-21'
$env:ANDROID_HOME = 'D:\QingXuDev\android-sdk'
$env:ANDROID_SDK_ROOT = 'D:\QingXuDev\android-sdk'
$env:GRADLE_USER_HOME = 'D:\QingXuDev\gradle-home'
Set-Location D:\QingXuAndroid

# Debug + 单元测试
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug

# 设备端测试：仅限模拟器！真机跑 connected 会卸载清数据
$env:ANDROID_SERIAL = '127.0.0.1:16416'
.\gradlew.bat --no-daemon --console=plain connectedDebugAndroidTest

# 发布包
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleRelease

# 签名校验（需 JAVA_HOME）
& 'D:\QingXuDev\android-sdk\build-tools\37.0.0\apksigner.bat' verify --verbose --print-certs '.\dist\泰提斯·轻序-v1.0.0.apk'
```

## 安装到小米手机（保留数据）

小米真机序列号：`IBAIKVPZOZ6XIBDU`。

```powershell
$adb = 'D:\QingXuDev\android-sdk\platform-tools\adb.exe'
& $adb -s IBAIKVPZOZ6XIBDU shell input keyevent KEYCODE_WAKEUP
& $adb -s IBAIKVPZOZ6XIBDU install -r 'D:\QingXuAndroid\dist\泰提斯·轻序-v1.0.0.apk'
& $adb -s IBAIKVPZOZ6XIBDU shell am start -n com.qingxu.app/.MainActivity
```

> 真机锁屏/睡眠时可能返回 `INSTALL_FAILED_USER_RESTRICTED`，先解锁。不要解锁 Bootloader，不需要 root。不要卸载应用，否则本地数据会丢。

## 最终验证

- JVM 单元测试：**26/26 通过**
- Android 15 模拟器设备测试：**16/16 通过**
- Release APK：`dist\泰提斯·轻序-v1.0.0.apk`，`14,272,547` 字节
- SHA-256：`32B1ED07F43AB1582F93ACC40F1E3B41AEDE2E9EA8FAEFCF49C301798DD46AD6`
- 签名：v2 通过，Android Debug 证书（个人安装）
- 真机：release 覆盖安装成功，冷启动正常，小部件无加载异常，原数据保留

详细交接见 [`docs/轻序-专属操作手册.md`](docs/轻序-专属操作手册.md)、通用手册 [`docs/操作文档-Android通用.md`](docs/操作文档-Android通用.md) 与 [`docs/final-release-report.md`](docs/final-release-report.md)。
