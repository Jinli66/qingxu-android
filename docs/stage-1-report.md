# 阶段 1 报告：工程初始化、最小 APK 与设备验证

日期：2026-12-30

## 1. 实际完成内容

- 按确认后的安装计划补齐缺失工具链，未重复安装已有 MuMu。
- 安装并验证 JDK 21、Android Studio 2026.2.3.7、Android SDK 命令行工具、Platform Tools、Android 36 Platform、Build Tools 37.0.0、Git 2.56.1。
- 创建纯英文路径工程 `D:\QingXuAndroid`，并在工作区建立 `QingXuAndroid` 目录联接。
- 建立 Kotlin + Jetpack Compose 最小原生工程、Gradle Kotlin DSL 配置、集中版本目录和 Gradle Wrapper 8.13。
- 编写阶段 1 启动页、自适应深浅主题、启动图标、1 个单元测试类和 1 个 Compose 设备端测试。
- 实际构建 debug APK，分别安装到小米真机和 MuMu Android 15 模拟器，启动并截图，运行设备端测试。
- 保存测试日志、XML 结果、截图、APK 哈希和签名校验记录到 `artifacts\stage1\`。

本阶段没有实现排班、打卡、Room 或小部件业务，也没有伪造任何统计或同步状态。

## 2. 执行的命令与构建任务

```text
gradlew.bat --no-daemon --console=plain clean assembleDebug testDebugUnitTest
ANDROID_SERIAL=IBAIKVPZOZ6XIBDU gradlew.bat connectedDebugAndroidTest
ANDROID_SERIAL=127.0.0.1:16416 gradlew.bat connectedDebugAndroidTest
adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk
adb -s <serial> shell am start -W -n com.qingxu.app/.MainActivity
```

关键版本：AGP 8.13.2、Gradle 8.13、Kotlin 2.2.21、Compose BOM 2025.12.00、JDK 21.0.13.1、compileSdk/targetSdk 36、minSdk 26。

## 3. 设备状态

| 设备 | 实际识别信息 |
| --- | --- |
| 小米真机 | 序列号 `IBAIKVPZOZ6XIBDU`，型号 `2604FRK1EC`，代号 `prague`，品牌 Redmi，Android 17 / API 37，HyperOS OS4.0.6.0.XAACNXM，arm64-v8a，1280×2772，520 dpi，默认 Launcher `com.miui.home` |
| 模拟器 | MuMu Android 15 / API 35，端口 `127.0.0.1:16416`，Launcher `app.lawnchair`，1080×1920，480 dpi |

真机最初未被枚举，用户重新连接数据线后系统同时识别到 MTP 和 ADB Interface，ADB 授权成功。后续优先使用真机验收。

## 4. 测试结果

### 单元测试

- `AppInfoTest`：2/2 通过，0 失败。
- 记录：`artifacts\stage1\unit_test_result.xml`

### 小米真机 Android 17 设备端测试

- `MainActivityTest.stageOneStatusIsVisible`：1/1 通过。
- 实际结果：`BUILD SUCCESSFUL`，手机日志见 `artifacts\stage1\phone_android17_connected_test.log`。
- 最终 APK 已重新安装到手机并停在阶段 1 启动页，截图 `artifacts\stage1\phone_stage1_final.png`。

### MuMu Android 15 设备端测试

- `MainActivityTest.stageOneStatusIsVisible`：1/1 通过，0 失败，耗时约 0.75 秒。
- XML：`artifacts\stage1\emulator_android15_connected_result.xml`
- 日志：`artifacts\stage1\emulator_android15_connected_test.log`
- 截图：`artifacts\stage1\emulator_a15_stage1.png`

### APK

- 路径：`app\build\outputs\apk\debug\app-debug.apk`
- 大小：11,684,846 字节
- SHA-256：`3A0C188771F976B7E3C5E23C55555F56C3933D089FB41F91C3E302F7AE5B9B7C`
- `apksigner verify`：通过；APK Signature Scheme v2 为 true，签名者为 Android Debug 证书。
- 记录：`artifacts\stage1\apk_signature_verification.txt`

## 5. 失败项、原因与修复

1. **JDK GitHub 下载被中止**
   - 原因：GitHub 附件下载连接不稳定，官方工具下载收到 terminated。
   - 修复：改用微软官方 Microsoft Build of OpenJDK 21 ZIP，核对长度并实际运行 `java`、`javac` 成功。

2. **Gradle 官方直链下载极慢**
   - 原因：`services.gradle.org` 跳转到 GitHub 附件后速度约几十 KB/s，超时。
   - 修复：从腾讯云可信镜像下载 Gradle 8.13，使用 Gradle 官方 `.sha256` 值核对，SHA-256 完全一致：`20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78`。分发包预先放入 Wrapper 缓存，`gradlew.bat --version` 通过。

3. **AGP 默认拒绝中文工程路径**
   - 错误：`Your project path contains non-ASCII characters.`
   - 初次处理：尝试 `android.overridePathCheck=true`。
   - 根本修复：工程迁移到 `D:\QingXuAndroid`，移除覆盖开关，并在工作区建立目录联接。

4. **中文路径下单元测试工作进程类加载失败**
   - 错误：`java.lang.ClassNotFoundException: com.qingxu.app.AppInfoTest`，但 `.class` 文件实际存在。
   - 原因：Gradle 测试工作进程的类路径参数在含中文字符的工程路径下未正确解析。
   - 修复：使用纯英文规范路径重新构建，`testDebugUnitTest` 成功。

5. **Android 17 真机上旧版 Espresso 失败**
   - 错误：`java.lang.NoSuchMethodException: android.hardware.input.InputManager.getInstance []`
   - 原因：原 Espresso 3.6.1 通过已移除的反射接口等待空闲；不是应用启动失败。
   - 修复：升级 Espresso 3.7.0、AndroidX Test Core/Runner 1.7.0、AndroidX JUnit 1.3.0，真机与模拟器测试均通过。

## 6. 已知边界

- 当前仅为阶段 1 原生空壳；所有业务与小部件功能尚未实现。
- 阶段 1 只能证明 Android 15 模拟器可安装、启动、运行 Compose 界面与设备测试。
- 是否能在桌面长按菜单或小部件列表中选择并添加本应用的小部件，需要阶段 4 实现 AppWidget Provider 后再验证；模拟器桌面行为不能代替 HyperOS 真机验收。
- Debug APK 使用调试证书，只适合开发测试；正式分发需另行准备签名，不把私钥写入仓库。

## 7. 下一阶段计划

阶段 2：先建立 UI 设计系统和响应式手机布局，按设计资料实现排班月历与日期详情，再分步接入批量排班、工时打卡、设置、自定义背景和数据管理；每完成一组页面即用 Gradle 构建并在小米真机/模拟器上实机检查。
