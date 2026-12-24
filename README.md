# 拾光 · 生日与节日（原生 Kotlin 版）

记录家人生日和节日的纯本地小工具。**从 v3.0 起，Android App 已从「网页 + WebView + smali 壳」重构为原生 Kotlin + Jetpack Compose**，界面、农历内核、提醒辅助、备份/日历导出与桌面小组件全部保留并原生实现。

- **包名 / 签名不变**：`com.dsh.shiguang.apps`，沿用原发布密钥签名，可直接覆盖安装 v2.9 升级，无需卸载。
- **旧数据自动迁移**：首次启动原生版时，会在后台隐藏 WebView 中读取旧版 `localStorage["shiguang_v1"]`，清洗校验后一次性写入原生存储。22 位农历生日实测无损迁移；原生的覆盖/合并导入与旧版 JSON 备份格式完全互通。
- **不联网**：没有 `INTERNET` 权限，没有服务器、没有账号，所有数据只存在这台手机里。
- **在线网页版（旧版界面保留）**：<https://fenghua511.github.io/shiguang/dist/index.html> —— 由 GitHub Pages 托管仓库 `dist/index.html`，与原生 App 数据各自独立、备份文件互通。

## 下载与安装（Android）

- **最新版下载（原生 v3.1.1）**：[从 Releases 下载 `shiguang-3.1.1.apk`](https://github.com/fenghua511/shiguang/releases/latest/download/shiguang-3.1.1.apk)（Android 5.0+，约 1.3 MB，versionCode `30002`），或打开 [Releases 页](https://github.com/fenghua511/shiguang/releases/latest)。
- 仓库内签名安装包副本：`release/shiguang-3.1.1.apk`。
- 安装包为自签名，第一次安装需在系统里允许「安装未知应用」。从 v2.9 / v3.x 覆盖安装时安装器会显示「签名一致」。
- 仓库里的 APK 是通用空数据版本（内置 22 个常用节日，不含任何姓名或日期）；已安装用户升级时会自动保留并迁移自己的数据。

## 功能一览

- **今天**：最近一个生日/节日倒计时大卡（今天 / 明天 / N 天后、周岁提示）、接下来 14 个日子列表（按距离远近排序）、今日农历与节气提示。
- **生日**：公历 / 农历（含闰月）生日、出生年份（可留空）、关系快捷标签与自定义、备注；自动换算每年公历日期、按下次生日排序、周岁/虚岁提示（将满 X 岁）；2 月 29 日出生平年自动落到 2 月 28 日；农历三十生日在小月（29 天）自动落到当月廿九并标注「（过廿九）」；支持编辑、删除。
- **节日**：内置 22 个常用节日（公历固定日、农历、除夕、二十四节气清明、母亲节/父亲节「第几个星期几」），支持自定义公历/农历节日（自定义图标、闰月、编辑、删除）。
- **提醒辅助**：提前 0（不标红）/ 3 / 7 / 14 / 30 天标红；可在「显示哪些节日」里单独开关每个内置节日。
- **写进手机日历（真正到点提醒）**：一键生成未来 10 年的 `.ics` 日历文件（含提前/当天提醒 VALARM、RFC 5545 转义与 75 字节折行、农历逐年按真实公历日期写入），原生版支持：
  - **保存到文件**（系统文件保存器，任选位置）
  - **分享日历文件**（微信 / 文件助手等）
  - **用日历应用打开**（调起支持 `.ics` 的日历应用）
  - **复制完整日历内容**
- **数据备份与导入**：
  - 导出备份：预览 JSON 文字、复制备份文字、保存为 `.json` 文件
  - 导入备份：粘贴 JSON 文字（覆盖导入 / 只合并不覆盖）、从设备文件选择备份文件
  - 清空全部数据（保留原版双重确认）
- **从文字批量添加**：把家族群里的出生表整段粘贴，自动识别 `1990-05-12` / `1990年5月12日` / `5月12日` / `19900512`（无空格连写也能识别）/ 农历汉字（如「闰六月初八」「腊月廿三」），解析后先展示勾选预览，确认才写入。
- **深色 / 浅色**：跟随系统自动切换，保留原版暖橙视觉（环境光晕、圆角白卡与纯 Canvas 柔和投影、不透明悬浮胶囊底栏；不用半透明填充叠加 elevation 阴影，避免部分机型透出灰边与底栏鬼影）。
- **动效导航栏（与 com.dsh.openwrtstatus 同款手感）**：KernelSU FloatingBottomBar 风格胶囊导航——宽玻璃指示器按 `cubic-bezier(.22,1,.36,1)` 420ms 平滑滑动，图标+文字组按 `cubic-bezier(.34,1.56,.64,1)` 回弹缩放（选中 1.12×、按住 1.16×、拖拽悬停 1.18×），颜色 280ms 过渡；支持在底栏上**按住左右拖拽**切换标签（拖动时指示器放大 1.06× 跟手、跨格震动反馈、暖色径向光晕跟随、松手落点切换）或轻点切换；切标签时页面卡片按 `.page.on` 风格错峰淡入上移（间隔 40ms）。
- **桌面小组件**：两种卡片「拾光 · 生日」「拾光 · 节日」，可各放一个、互不影响，支持桌面拉伸调整大小。

## 工程结构

```text
settings.gradle.kts / build.gradle.kts / gradle.properties   Gradle 工程配置（AGP 8.7.3 + Kotlin 2.0.21 + Compose）
gradlew / gradlew.bat / gradle/wrapper/                      Gradle Wrapper（8.11.1）
app/build.gradle.kts                                       App 模块构建与签名配置
app/src/main/AndroidManifest.xml                           清单（两个小组件、FileProvider、权限）
app/src/main/java/com/dsh/shiguang/apps/
  MainActivity.kt                                          Compose 入口、SAF 文件读写、分享与日历打开
  domain/                                                  纯 Kotlin 领域层（无 Android 依赖，可单测）
    Json.kt                                                自包含 JSON 解析/序列化（对齐 JS 类型语义）
    LunarData.kt                                           1900–2100 农历/节气表（由旧表原样生成）
    Lunar.kt                                               公农历互转、闰月、二十四节气、DateInfo 历法数学
    Models.kt / Domain.kt                                  模型、事件计算、数据清洗、批量解析、ICS、备份导入
  data/
    ShiguangStore.kt                                       原生存储（SharedPreferences JSON + StateFlow）+ 快照读取
    LegacyWebViewMigrator.kt                               首次启动从旧 WebView localStorage 迁移数据
  ui/
    MainViewModel.kt                                       数据状态、增删改查与 Toast 事件
    ShiguangRoot.kt / Components.kt / Sheets.kt            主骨架、公共组件与全部底部弹层
    screens/                                               今天、生日、节日、设置四个页面
    theme/                                                 配色（深/浅色）与原 SVG 矢量图标
  DdWidget.kt / DdFestivalWidget.kt / widget/              原生 Kotlin 桌面小组件与刷新调度
app/src/test/.../DomainTest.kt                            JUnit 单元测试（农历往返、ICS 安全、清洗、解析、导入）
.github/workflows/android.yml                              GitHub Actions 自动跑单元测试与编译
```

## 本地构建与测试

需要 JDK 17 与 Android SDK（API 34+）。

```bash
# 跑 JVM 单元测试（无需手机、无需模拟器）
./gradlew testDebugUnitTest

# 打 Debug 包
./gradlew assembleDebug

# 打正式签名包（启用 R8 压缩）
./gradlew assembleRelease
```

### 签名配置（密码不再写进仓库）

仓库的 `build.gradle.kts` 不硬编码密钥密码。本机签名通过不进 git 的 `local.properties`（或环境变量）提供：

```properties
# local.properties
sdk.dir=/你的/Android/SDK路径
keystore.path=/你的路径/shiguang-release.jks
keystore.password=你的密码
keystore.alias=shiguang
```

也可用环境变量 `KEYSTORE`、`KS_PASS`、`KS_ALIAS`，版本号可用 `APP_VERSION_NAME` / `APP_VERSION_CODE` 覆盖（默认读取 `app/build.gradle.kts` 中的 `3.0` / `30000`）。若未配置密钥文件，Release 任务会产出未签名包而不是报错，方便他人 fork 构建。

产物输出在 `app/build/outputs/apk/release/app-release.apk`。

> 在无 x86 模拟层的 ARM64 手机（如本机 Ubuntu proot）上构建时：Google Maven 与 `/opt/android-sdk` 自带的 `aapt2` / `zipalign` 是 x86_64 二进制，需换用系统 `android-sdk-build-tools` 的 ARM64 版（`android.aapt2FromMavenOverride` 与含 ARM64 `zipalign` 的 build-tools 目录）。

## 桌面小组件（Kotlin 原生重写）

- 保留原类名 `.DdWidget`（生日）与 `.DdFestivalWidget`（节日），从 v2.9 覆盖升级后，桌面上**已经放好**的组件无需重新添加即可继续使用。
- 数据直接读取原生数据仓库快照，不再经过「`dday.txt` + `SharedPreferences("oa")` + ContentProvider 监听」多套文件同步，从结构上消除了旧版「三处文件名对不上导致卡片空白 / 清空了还显示旧数据」的故障。
- 刷新时机：App 内任何数据修改立即刷新；每小时系统兜底刷新（`updatePeriodMillis`）；每天 0 点闹钟刷新（优先 `setExactAndAllowWhileIdle`，系统不允许精确闹钟时自动退回免权限 `setWindow`，不申请精确闹钟权限）；系统日期 / 时间 / 时区变化时立即刷新；点卡片打开 App。

## 数据与隐私

- 所有数据只存在本机原生存储（`SharedPreferences("shiguang_native_store")`），JSON 结构与旧版备份一致（字段 `v / people / customs / settings.lead / settings.off`）。
- 卸载 App 或清除应用数据会删除本机数据，建议定期用「设置 → 导出备份 → 保存成文件」备份。
- 权限说明：
  - `POST_NOTIFICATIONS`：通知权限声明（非联网权限，Android 13+ 需运行时授权）。
  - `com.dsh.shiguang.apps.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`：AndroidX Core 自动声明的**自签名内部权限**，仅用于防止外部应用伪造发给本 App 的动态广播，其他应用无法持有，不涉及任何隐私或网络能力。
  - **没有 `INTERNET`**、没有通讯录 / 短信 / 存储 / 定位 / 摄像头 / 无障碍权限。
- 杀毒/安全中心可能因「自签名 + 非应用商店渠道」给出启发式提示（如 `Gray` 类标签），并非扫到恶意代码，可自行审计源码确认。

## 旧版网页版（保留参考，原生版不再使用）

仓库仍保留 v2.9 的网页版源码与旧打包脚本，未做删除，便于对比和回退：

- `src/app.html`、`src/lunarInfo.js`、`src/lTermInfo.js`：旧版单文件网页源码
- `build.mjs` → `dist/index.html`：旧版网页构建脚本与产物（GitHub Pages 当前指向它）
- `test/run.mjs`、`test/dom.mjs`：旧版 JS 测试（`node test/run.mjs`；DOM 测试需自行安装 `jsdom`）
- `android/`：旧版 WebView 壳与 smali 小组件源码、手动打包脚本 `build-apk.sh`（**原生版不使用此目录打包**，新代码在 `app/`）

## 历史问题记录

- **农历三十生日遇小月出现负数倒计时（v3.1 已修）**：小月只有 29 天没有三十时，`occLunarYear` 原先直接返回 null；若往后连续年份都无三十（如 2027、2028 农历六月均无三十），`candidatesOf` 窗口内只剩过去日期，`nextDateOf` 兜底返回今年已过去的日期，导致显示 `-134 天后`、排在最前且周岁提示错误。现改为：小月无三十时落到当月最后一天（廿九）过生日（与 2月29日 平年落 2月28日 一致），卡片标注「（过廿九）」，ICS 与小组件同步生效；`nextDateOf` 不再兜底返回过去日期。网页版 `src/app.html` 同步修复。
- **v2.8 安装包串入别的 App / 未签名（v2.9 已修）**：旧 `shiguang-2.8.apk` 混入 `openwrtstatus` 代码且无签名块；v2.9 重做干净壳并只保留 `com.dsh.shiguang.apps` 类。
- **农历表 4 年错误（v2.9 已修，原生版沿用修正表）**：1933 / 1996 / 2033 / 2060 年数据修正（含 2033 闰十一月），201 年数据与 `lunar-javascript`、`lunardate` 交叉校验通过，原生 Kotlin 单元测试另做了 1901–2099 共 7164 次公农历往返校验。
- **v2.9 小组件空白（604d464 已修，v3.0 原生重写根治）**：旧壳写入偏好名与小组件读取文件名不一致导致空白；v3.0 起小组件直接读取原生数据仓库，不再有多份副本同步问题。

## 许可

[MIT](LICENSE)
