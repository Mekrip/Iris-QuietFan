# Iris QuietFan

[English](../README.md) | [Deutsch](README.de.md) | [Français](README.fr.md) | [Español](README.es.md) | [Türkçe](README.tr.md) | **中文**

一款独立的开源 Android TV / Google TV 工具，用于在 **JMGO（坚果）Iris Ultra** 升级至固件 `V1.1.51.4`（该版本将最低待机风扇转速提高至 `30% / 35%`）后，恢复安静且受温度实时监控的风扇控制（`20% / 25%`）—— **无需 Root、无需解锁 Bootloader、安装后无需连接电脑**。

> [!WARNING]
> **免责声明与散热安全提示**
> - 本项目为**非官方独立开源社区项目**，与坚果（JMGO / 深圳市火乐科技发展有限公司）无任何关联、授权或官方支持关系。
> - 尽管本应用**不会 Root 投影仪**，也不会修改任何系统或固件文件，但调整高功率激光投影仪的散热风扇策略仍存在一定热风险；如发生硬件故障，**可能导致官方保修失效**。
> - **使用风险由用户自行承担。** 您可以随时在应用内一键停用（或直接卸载应用），将控制权 100% 交回 JMGO 原厂自动/PID 温控。

---

## 目录

- [开发背景](#开发背景)
- [兼容性](#兼容性)
- [快速开始](#快速开始)
- [温控安全曲线](#温控安全曲线)
- [技术原理与开发者说明](#技术原理与开发者说明)
- [从源码自行编译](#从源码自行编译)
- [开源协议](#开源协议)

---

## 开发背景

固件 `V1.1.51.4` 将 JMGO Iris Ultra 的最低风扇转速从 `20% / 25%` 提高到了 `30% / 35%`，导致即使激光器温度很低（仅 `~36-39 °C`，低于原厂 `48 °C` PID 目标温度约 10 °C），风扇依然有明显噪音。

**Iris QuietFan** 作为一款轻量级 Google TV 应用直接运行在投影仪端，并在后台持续监控温度：
- 温度较低时恢复原本安静的 **`20% / 25%`** 档位。
- 温度升高时平滑提升转速（带 `1.5 °C` 滞回区间，防止转速频繁跳变）。
- 当激光温度达到 **`≥ 49.0 °C`**、DMD 达到 **`≥ 60.0 °C`**、传感器读取失败、进入待机或手动关闭应用时，**自动将完整控制权交回 JMGO 原厂自动/PID 温控**。
- 完全保留出厂高温保护机制（`52.5 °C → 45%` 直至 `55.5 °C → 95%`，以及 `57 °C` 激光 / `71 °C` DMD 紧急断电保护）。

---

## 兼容性

| 型号 | 平台 / 固件 | 状态 |
|---|---|---|
| **JMGO Iris Ultra**（`KD21AN`） | Android 14 / Google TV，`V1.1.51.4` | **已实测确认** |
| **JMGO Iris Ultra Max**（`KD11AX`） | Android 14 / Google TV，`V1.1.51.4` | **极可能兼容** *（尚未实测——共用相同 `shillong` 平台、相同 `30/35%` PID 下限及相同中间件服务；应用已自动兼容 3 路与 4 路激光温度传感器）* |

> 如果您在 **Iris Ultra Max** 或其他固件版本上测试了 **Iris QuietFan**，欢迎通过 Issue 或 Discussion 分享反馈！

---

## 快速开始

### 1. 下载 APK
从本仓库的 **Releases** 页面下载最新的 `IrisQuietFan.apk`（也可参考下方开发者指南自行编译）。

### 2. 在投影仪上安装 APK

#### 方式 A：通过 U 盘安装（最简单，无需额外应用）
1. 将 `IrisQuietFan.apk` 复制到 U 盘中，并插入投影仪的 USB 接口。
2. 在 Google TV 桌面打开 JMGO 预装的 **文件管理** 应用。
3. 进入 U 盘目录，选中 `IrisQuietFan.apk` 并确认 **安装**。

#### 方式 B：通过手机无线传输
1. 在手机和投影仪上（通过 Play 商店）均安装 **Send Files to TV**。
2. 从手机将 `IrisQuietFan.apk` 发送至投影仪。
3. 在投影仪上打开接收到的文件并确认 **安装**。

#### 方式 C：通过电脑 ADB 安装
```bash
adb connect <投影仪IP>:<端口>
adb install -r IrisQuietFan.apk
# 可选：防止 Android Doze 省电模式暂停后台监控
adb shell dumpsys deviceidle whitelist +org.irisquietfan.app
```

### 3. 使用 JMGO 遥控器操作
1. 在 Google TV 应用列表中打开 **Iris QuietFan**。首次启动时请阅读并确认 **重要声明**（可直接在声明页切换界面语言）。
2. 查看右上角状态：应显示 **● 已连接系统服务**，下方立即显示实时温度（**激光最高温度**、**DMD 芯片**、**风扇 1 / 2**）。
3. 按下 **开启静音风扇控制 (20% / 25%)**：
   - 当温度较低时，双风扇会平稳降至 `20% / 25%`。
   - 此时您可以按主页键返回桌面，正常观看 Netflix、YouTube 或 HDMI 画面——后台温控会持续运行。
4. **更多设置与功能：**
   - **温控模式与专家自定义：** 可在 **清凉保守**、**均衡推荐（默认）**、**极致静音** 或 **专家自定义**（自由设定各档温度与转速，并可单独启用或跳过中间档位）之间切换。所有预设模式均以安静的 `20% / 25%` 起步。
   - **开机自启（含延迟选项）：** 支持 **关闭**、**立即启用**、**延迟 15 秒**、**延迟 30 秒** 或 **延迟 60 秒**（延迟期间保持原厂自动温控，以快速散去开机初期热量）。
   - **快速降温（Fast Cooling）与风扇测试：** 可一键开启 **快速降温**（双风扇 `90%` 运行 **3 分钟**，随时可取消），也可对 **风扇 1**、**风扇 2** 或 **双风扇** 进行 5 秒 `75%` 单体测试。
   - **国旗语言选择菜单：** 默认跟随系统语言（支持 `中文`、`English`、`Deutsch`、`Français`、`Español`、`Türkçe`，其他语言默认英语），可通过带国旗图标的菜单随时切换。
   - **检查更新（应用内直接更新）：** 启动时自动检测（或点击按钮手动检测）GitHub（`Mekrip/Iris-QuietFan`）最新版本。若有新版本，顶部将出现蓝色横幅，点击即可直接下载并调用系统安装器升级（首次需在系统设置中允许*“安装未知应用”*）。
5. **随时恢复 100% 原厂控制：**
   - 随时点击 **关闭并完全交回原厂自动温控**，后台服务会立刻停止，原厂 PID 温控立即接管。
   - 卸载应用后，投影仪不会残留任何系统修改。

---

## 温控安全曲线

后台服务每 **3 秒** 轮询一次内部激光 NTC 传感器（`L1-L3`，Ultra Max 含 `L4`）与 DMD 传感器。所有预设模式均从 `20% / 25%` 起步：

| 模式 | 静音档 | 中间 / 标准档 | 交回 JMGO 原厂自动/PID |
|---|---|---|---|
| **清凉保守** | `< 43.0 °C` → `20% / 25%` | `43.0 - 45.9 °C` → `30% / 35%` | **激光 `≥ 46.0 °C` 或 DMD `≥ 58.0 °C`** |
| **均衡推荐** *（默认）* | `< 45.0 °C` → `20% / 25%` | `45.0 - 48.9 °C` → `30% / 35%` | **激光 `≥ 49.0 °C` 或 DMD `≥ 60.0 °C`** |
| **极致静音** | `< 47.0 °C` → `20% / 25%` | `47.0 - 50.9 °C` → `25% / 30%` | **激光 `≥ 51.0 °C` 或 DMD `≥ 60.0 °C`** |
| **专家自定义** | 自定义（`≥ 20% / 25%`） | 可选中间档与标准档（均可独立跳过） | **自定义（硬性安全上限：`≤ 52.0 °C` 激光 / `60 °C` DMD）** |
| **传感器异常 / 待机 / 关机 / 应用关闭** | — | — | **立即交回 JMGO 原厂自动/PID** |

- **避开共振区间：** **清凉保守** 与 **均衡推荐** 刻意跳过 `24% - 29%` 区间（部分 Iris Ultra 在该转速下可能出现轻微共振）。需要 `25% / 30%` 中间档的用户可选择 **极致静音** 或 **专家自定义**。
- **滞回防抖（`1.5 °C` / `2.5 °C`）：** 避免在阈值附近频繁升降速。
- **原厂保护始终有效：** 即使在 **专家自定义** 模式下，交回阈值也硬性限制在 `≤ 52.0 °C` 激光以内（早于 JMGO `52.5 °C → 45%` 至 `55.5 °C → 95%` 高温提速段），且固件底层 `57.0 °C` 激光 / `71.0 °C` DMD 紧急断电保护始终有效。

---

## 技术原理与开发者说明

### 原因定位过程
1. **实时遥测与 Sysfs 观察：**
   - 在未 Root 的原厂 Iris Ultra（`MT9689`，Android 14 / Google TV，`V1.1.51.4`）上通过只读 ADB 检查发现：即使三路激光 NTC 温度仅为 `36.3-38.1 °C`、DMD 为 `38-39 °C`，`/sys/class/jmgo_fan/duty` 仍持续锁在 `30 35`。
2. **固件 PID 配置分析：**
   - 投影仪中间件服务（`jmgomiddle-01`，位于 `com.jmgo.hippo`）可通过 `dumpsys jmgomiddle-01 --config` 输出当前运行配置。
   - 在 `V1.1.51.4` 中，Iris Ultra（`hw_version = 8`）的 `FAN_PID_CONTROL_CONFIG` 被设为 `{48, 30, 35, 45}`（`[目标温度, 最低风扇, 最高风扇, 切换温度]`），将 PID 下限锁在 `30`（对应 `FAN_CURVE` 中的 `30% / 35%`）。
   - 但 `FAN_CURVE` 中仍保留着安静档位 `{20, 20, 25}`，同平台 `shillong` 的其他配置亦使用 `{46, 20, 35, 44.0}`（下限 `20` → `20% / 25%`）。
   - Iris Ultra Max（`hw_version = 7`，4 路激光传感器）同样将下限提高到了 `30`（`{50, 30, 35, 47.0}`），因此本应用原生兼容 4 路激光传感器。

### 内部工作机制
- **无需 Root、零系统修改：** `/system_ext` 受 `dm-verity`（`enforcing`）与已锁定 Bootloader（`oem.lock = 1`）保护；本应用不触碰任何系统分区。
- **标准 Android Binder IPC：** 投影仪中间件导出了系统服务（`com.jmgo.hippo` / `action.jmgo.middleware.service`）。`JmgoBridge.java` 通过标准 `Context.bindService()` 绑定并获取 DLP 管理器 Binder（`IJmGOSystemService` 事务 `5` → `IJmGODlpManagerService`）：
  - `getString(261)` - 读取实时 JSON 传感器温度（`dmd_temperatures`、`laser1..4_temperatures`、`camera_temperatures`）。
  - `getInt(112)` / `setInt(112, mode)` - 读写风扇模式（`0` = JMGO 原厂自动/PID，`2` = 暂停 PID 以设置自定义转速）。
  - `getIntArray(167)` / `setIntArray(167, [fan1, fan2])` - 读写双风扇 PWM 占空比（应用内部安全下限锁定在 `20% / 25%`）。
- **生命周期安全保障：** `FanControlService` 作为 `specialUse` 前台服务运行，监听 `ACTION_SCREEN_OFF` 与 `ACTION_SHUTDOWN`，在待机、传感器异常、超温或 `onDestroy()` 时均无条件执行 `setInt(112, 0)`。
- **在线更新与远程公告（`GitHubClient.java`）：**
  - 启动时（及手动检测时）请求 `https://api.github.com/repos/Mekrip/Iris-QuietFan/releases/latest`（仅限 HTTPS，APK 下载严格限制为 GitHub 域名），并通过极简只读 `ContentProvider`（`ApkFileProvider.java`）拉起系统安装界面。
  - 同时读取 `main` 分支的 [`announcements.json`](../announcements.json)：维护者只需在 GitHub 上编辑该文件（将 `"active"` 设为 `true` 并递增 `"id"`），即可向应用内推送多语言通知横幅（`"info"`、`"warning"` 或 `"alert"`），用户点击关闭后不会重复弹出。
  - 不收集、不上传任何遥测或个人数据，仅向 GitHub 发起只读 GET 请求。

> **提示：** 未来 JMGO 官方固件更新可能会重新原生恢复 `20% / 25%` 安静档位（届时无需本应用），也可能会限制对 `action.jmgo.middleware.service` 的访问（届时本应用仅提示“未连接”，投影仪会自动继续使用原厂自动温控）。

---

## 从源码自行编译

本项目**零 Gradle、零第三方依赖**，直接使用标准 Android SDK 工具即可在约 3 秒内完成编译。

### 环境要求
- **JDK 11+**（`javac` 与 `keytool`，自动检测 Android Studio 内置 JBR）
- **Android SDK**：
  - `build-tools`（如 `34.0.0` - `36.1.0`）
  - `platforms/android-34`（或更高版本）

### Windows（PowerShell）
```powershell
.\build.ps1
```
输出文件：`.\build\IrisQuietFan-v<version>.apk`

### Linux / macOS
```bash
chmod +x build.sh
./build.sh
```
输出文件：`./build/IrisQuietFan-v<version>.apk`

### 可选：使用自定义签名密钥
默认情况下，编译脚本会在本地生成一个匿名 `debug.keystore`（已加入 `.gitignore`）。如需使用自己的发布密钥签名，可在编译前设置以下环境变量：
- `KEYSTORE_PATH`
- `KEYSTORE_PASS`
- `KEY_ALIAS`
- `KEY_PASS`

---

## 开源协议

基于 [MIT 协议](../LICENSE) 开源发布。
