# DPCar

**DPCar** 是一个运行在 **Android 车机端** 的手机投屏接收端：把 CarLink（ICCOA CarLink，小米 CarWith / OPPO Car+ / vivo Jovi InCar）、HiCar、CarLife+、CarPlay 等手机原生车联能力接到车机大屏上。手机端不需要额外安装 App，不依赖浏览器，也不要求车机 root。

- 当前版本：**0.1.0**（versionCode 1）
- 应用 ID：`com.dpcar.app`
- 最低系统：Android 7.0+（minSdk 16 / targetSdk 36）
- 架构：arm64-v8a + armeabi-v7a
- 许可：AGPL-3.0（见 [LICENSE](LICENSE)）

> 本项目是基于开源项目 QPlay 0.8.4（其本身基于 Headunit Revived / DiAuto / OpenHC）改版的 DPCar 0.1.0：重新设计了整套界面（方案 A+ 浅色 Bento 卡片）、更换品牌与包名、去掉赞赏码/QQ 群/公众号/更新检测按钮，并把检查更新与关于页指向本仓库。**改代码前先看 [`docs/技术档案.md`](docs/技术档案.md)**（含界面度量、已踩坑与验证方法）。

## 主要功能

- **四种车联方式**：CarLink（ICCOA CarLink，小米 / OPPO / vivo）、HiCar（OpenHC 协议栈）、CarLife+（USB 有线）、CarPlay（实验性）。
- **首页**：三栏 Bento 布局 —— 左侧模式卡、中间投屏状态（配对码 / HiCar 连接码 + 二维码、打开投屏 / 断开连接）、连接与画面设置卡、右侧车机 IP 与手机连接指南；支持 720×1280 竖屏单列布局。
- **设置**：设置根页 + 完整设置列表（基本 / 高级页签、左侧分类导航）、DPI、键位、深色模式、权限、关于、设备信息等子页；主题色、圆角、卡片全部统一为 DPCar 设计语言。
- **引导页**：11 步首次设置向导（欢迎/语言、安全提示、连接方式、显示、DPI、外观、自动化、定位、车型、权限、就绪）。
- **检查更新**：从本仓库 `nuking303/DPcar` 的 GitHub Releases 读取 `DPcar-<版本>.apk` 与 `DPcar-<版本>.apk.sha256`。

## 目录结构

```
source/                 Android 工程（Gradle / Kotlin DSL）
  app/                  主模块（UI、ICCOA/HiCar/CarLife/CarPlay 接入）
  contract/             投屏契约模块
  app/libs/             ICCOA SDK（icar-sdk.dex 等）、CarLife protobuf 等预置库
  app/stubs/            ICCOA SDK 编译期存根
third_party/openhc/     OpenHC（HiCar 协议核心与平台层，以 composite build 引入）
docs/                   技术档案、构建交接与各专题说明
```

## 构建

环境：JDK 17、Android SDK（platform 36 / build-tools 35.0.0）、Gradle Wrapper 8.13（随仓库）。

```bash
cd source
# 指定 Android SDK（或设置 ANDROID_HOME 环境变量）
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Linux / macOS: ./gradlew ; Windows: gradlew.bat
./gradlew :app:assembleGithubRelease --no-daemon
```

产物：`source/app/build/outputs/apk/github/release/DPcar-0.1.0.apk`（构建脚本会自动注入 ICCOA SDK 的 `classes3.dex` 并以配置的 keystore 重签）。

### 签名说明

仓库**不包含**发布签名文件（`source/key.properties`、`*.jks` 均已剔除）。自行构建请在 `source/` 下准备 `key.properties`：

```properties
storeFile=<keystore 文件名，放在 source/ 下>
storePassword=<密码>
keyAlias=<别名>
keyPassword=<密码>
```

没有发布会话密钥时可先构建 debug 包：`./gradlew :app:assembleGithubDebug`（applicationId 为 `com.dpcar.app.debug`）。

## 版本与发布约定（检查更新）

在 GitHub Releases 发布新版本时：

1. tag 使用 `v<版本号>`（例如 `v0.1.0`），版本号写入 `source/app/build.gradle.kts` 的 `versionName` / `versionCode`。
2. 上传 `DPcar-<版本号>.apk` 与 `DPcar-<版本号>.apk.sha256`（内容为 APK 的 SHA-256 十六进制串）。
3. 应用内「检查更新」通过 GitHub Releases API 读取这两个资产并校验 sha256 后安装。

## 许可与致谢

本项目沿用上游 AGPL-3.0 许可。协议栈与参考实现来源：Headunit Revived（andrerinas）、OpenHC、wheelplay（fython）、DiPlay、xcertplay、BYDMate，以及 ICCOA CarLink SDK、百度 CarLife SDK、BouncyCastle、jMDNS、AndroidX、Material Components 等。详见 `docs/技术档案.md` 与 `source/LICENSE`。
