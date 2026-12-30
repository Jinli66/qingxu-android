# 最终发布报告｜泰提斯·轻序 1.0.0

日期：2026-12-31

## 构建信息

| 项 | 值 |
| --- | --- |
| 应用名 | 泰提斯·轻序 |
| 包名 | com.qingxu.app |
| 版本 | 1.0.0（versionCode 7） |
| minSdk / targetSdk / compileSdk | 26 / 36 / 36 |
| 发布包 | `dist/泰提斯·轻序-v1.0.0.apk` |
| 大小 | 14,272,547 字节 |
| SHA-256 | `32B1ED07F43AB1582F93ACC40F1E3B41AEDE2E9EA8FAEFCF49C301798DD46AD6` |
| 签名 | APK Signature Scheme v2 通过；Android Debug 证书（个人安装） |
| 签名证书 SHA-256 | `ce8fd9fd42e49261772f2f7d8c73246019acee977f01c569b4aa62d4bbb0203c` |
| GitHub 仓库 | `https://github.com/Jinli66/qingxu-android` |
| GitHub Release | `https://github.com/Jinli66/qingxu-android/releases/tag/v1.0.0` |

## 验证结果

- JVM 单元测试：4 个 suite，26 个测试，0 失败 0 错误。
- Android 15 模拟器（MuMu，`127.0.0.1:16416`）设备端测试：16/16 通过。
- 真机小米（`IBAIKVPZOZ6XIBDU`，Android 17 / HyperOS）：
  - 通过 `adb install -r` 将最终 release APK 覆盖安装到已安装 debug 版之上，签名相同，安装成功。
  - `dumpsys package` 确认 `versionCode=7`、`versionName=1.0.0`、`apkSigningVersion=2`。
  - 冷启动 `MainActivity` 成功，界面正常，无 AndroidRuntime 崩溃。
  - 覆盖安装后原数据保留，未卸载、未清数据、未清桌面小部件。
  - 日志无小部件 `InflateException`；真机截图确认小部件月历正常显示、备注日期显示立体金星。

## 交付物

- `dist/泰提斯·轻序-v1.0.0.apk`
- `docs/操作文档-Android通用.md`（跨项目通用 Android 开发/小部件手册）
- `docs/轻序-专属操作手册.md`（仅维护本项目时阅读）
- `dist/SHA256.txt`
- `dist/README.md`
- `dist/CHANGELOG.md`
- `dist/final-release-report.md`
- 工作区根目录：`操作文档-Android通用.md`、`操作文档-轻序专属.md`、`泰提斯·轻序-v1.0.0.apk`

## 备注

- 通用设计理念、路径、构建测试命令、踩坑避雷详见 `docs/操作文档-Android通用.md`；轻序专属功能、源码地图与规则详见 `docs/轻序-专属操作手册.md`。
- 源码、版本与 Release APK 已同步发布到 GitHub 仓库 `Jinli66/qingxu-android`（tag `v1.0.0`）。
- 早先真机测试系统闹钟时写入的 23:43 测试闹钟属于系统时钟数据，需用户在时钟 App 手动删除；APP 已无闹钟相关代码和权限。
