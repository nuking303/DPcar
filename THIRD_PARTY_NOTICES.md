# Third-Party Notices / 第三方组件声明

DPCar 0.1.0 以 **GNU AGPL-3.0** 发布，是 **QPlay 0.8.4**（deku772，https://github.com/deku772/QPlay，AGPL-3.0）
的修改版（fork）。许可证全文见 [licenses/AGPL-3.0.txt](licenses/AGPL-3.0.txt)，修改说明见 [NOTICE](NOTICE)。
本文件汇总随本仓库分发的第三方组件；对不同目录的混合许可，各部分分别适用其原许可。

## 1. 源代码级组件

| 组件 | 位置 | 许可 | 说明 |
|---|---|---|---|
| QPlay 0.8.4（上游） | 全仓库（改写自 QPlay） | AGPL-3.0 | 上游版权声明保留（含 `source/COPYRIGHT_MICHAEL_REID_GPLv3AFFERO.txt`） |
| OpenHC | `third_party/openhc/` | GPL-3.0-only | 协议栈；保留其 `LICENSE`、`docs/THIRD_PARTY_NOTICES.md` 与 `docs/licenses/`。GPLv3 与 AGPLv3 依 §13 组合；GPL 全文见 `licenses/GPL-3.0.txt` |
| DiPlay / xcertplay（CarPlay 协议栈） | `source/app/src/main/java/com/shilapi/xcertplay/**` | GPL-3.0 | 上游：https://github.com/shihabal3amri/DiPlay 、https://github.com/5415/xcertplay ；172 个移植文件已加来源/许可/修改头，聚合声明见 `source/app/src/main/assets/CARPLAY-STACK-NOTICE.txt` |
| Baidu CarLife 车机端协议代码 | `source/app/src/main/java/com/baidu/**`（70 个文件） | Apache-2.0 | Copyright 2017 The Baidu Authors；每个文件保留原许可头；文本见 `licenses/Apache-2.0.txt` |
| Baidu CarLife protobuf 生成类 | `source/app/libs/carlife-protobuf.jar` | Apache-2.0 | 由 Baidu CarLife 协议定义生成（`com.baidu.carlife.*`），供上面代码使用 |

## 2. 随包分发的二进制/资源

| 组件 | 位置 | 许可 | 说明 |
|---|---|---|---|
| BouncyCastle（bcprov-jdk18on 1.78.1，Gradle 依赖） | 打包入 APK | Bouncy Castle License（MIT 风格） | 文本见 `licenses/BouncyCastle.txt` |
| libusb 1.0（`libusb1.0.so`，arm64-v8a / armeabi-v7a） | `source/app/src/main/jniLibs/` | LGPL-2.1-or-later | 动态链接；源码见 https://github.com/libusb/libusb ；文本见 `licenses/LGPL-2.1.txt` |
| Leaflet 1.9.4（`leaflet.js` / `leaflet.css`） | `source/app/src/main/assets/leaflet/` | BSD-2-Clause | © 2010-2023 Volodymyr Agafonkin / CloudMade；文本见 `licenses/BSD-2-Clause-Leaflet.txt` |
| ICCOA 演示证书数据（`ccd.data`） | `source/app/src/main/assets/ccd.data` | 仅作协议演示标识 | 解码后为「测试车机 / 0001 / 0001」演示证书（含 ICCOA 签名，无任何私钥），CarLink 广播用来声明车机型号；非机密材料，若 ICCOA SDK 授权有额外要求请以 SDK 协议为准 |

## 3. Gradle / Maven 依赖（以各自 POM 声明为准，均为与 AGPL 兼容的宽松许可）

AndroidX / Jetpack（Apache-2.0）、Material Components（Apache-2.0）、Kotlin 标准库与 kotlinx.serialization（Apache-2.0）、
protobuf-java（BSD-3-Clause）、jMDNS（Apache-2.0）、ZXing core（Apache-2.0）、Glide（BSD-3-Clause / MIT）、
Shizuku API/Provider（Apache-2.0）、libsu（Apache-2.0）、Concentus（见其 Maven 声明）、BouncyCastle bcprov-jdk18on（Bouncy Castle License）。
完整坐标见 `source/app/build.gradle.kts` 与 `third_party/openhc/**/build.gradle.kts`。

## 4. 曾随上游存在、DPCar 0.1.0 已移除（不再分发）

- `assets/offline-mfi/{certificate.p7b, identity.pk8}` — 实验性 Apple MFi 配件身份与私钥，对外分发存在法律风险，已删除。
- `assets/openhc-identity.json` — 真实 HiCar 设备身份（rootKey/constA/constB）；OpenHC 约定不随源码发布，已删除；本地自备方式见 `third_party/openhc/README.md`。
- `assets/byd-hud-icons/**` — BYDMate 导航方向图标，PolyForm Noncommercial 1.0.0（Required Notice: Copyright AndyShaman），与 AGPL 的商用自由冲突且 BYD HUD 工厂码路径不依赖它，已删除。
- `jniLibs/*/libovmsink.so`、`libusbio.so` — 厂商 HiCar/投屏 SDK 原生库（由 ucarhusdk 编译，无源码/许可），已删除。
- `app/libs/icar-sdk.dex` — ICCOA CarLink 专有 SDK。**不在仓库中**（`.gitignore` 忽略 `*.dex`）；本地私有构建如需 CarLink 支持请自备并自行确认 SDK 授权，勿提交。
- `app/libs/galaxy_lite.jar`、`app/libs/bcprov-jdk15-146.jar`、`assets/carlife/**`（百度 CarLife 帮助页资源）、`assets/ic_ucar_default.png` — 未使用或来源不明的第三方遗留资源，已删除。

## 5. 交互界面法律声明

关于页（`AboutFragment`）展示：AGPL-3.0 发布、不提供任何担保、本仓库链接及 AGPL/THIRD_PARTY_NOTICES 链接。
各子页 GPL/AGPL 代码（OpenHC、DiPlay/xcertplay 移植文件）的来源与许可在源码头及本文件与 `licenses/` 中提供。
