# 拾光 · 生日与节日

一个记录家人生日和节日的小工具，单文件网页应用，可直接在浏览器打开，也可以塞进 Android WebView 壳当成 App 用。

没有服务器、没有账号、没有联网请求：所有数据存在本机 `localStorage` 里。

**在线试用**：<https://fenghua511.github.io/shiguang/dist/index.html> —— GitHub Pages 托管，数据同样只存在你自己的浏览器里。

**下载安装（Android）**：[Releases 页下载 `shiguang-2.8.apk`](https://github.com/fenghua511/shiguang/releases/latest)（57 KB，Android 5.0+）—— 手机浏览器打开即可下载安装。安装包是自签名的，第一次装需要在系统里允许「安装未知应用」，提示「未知开发者」时选择仍要安装。

## 功能

- **生日**：支持公历和农历，农历生日自动换算成每年对应的公历日期
- **节日**：内置春节、元宵、清明、端午、中秋、国庆等常用节日，也支持自定义
- **倒计时**：首页显示最近的一个日子还有几天，列表按距离远近排序
- **标红提醒**：可以设置提前多少天把日子标红
- **导入系统日历**：一键生成 `.ics` 文件，导入手机日历后每年都会提醒（这是最可靠的到点提醒方式）
- **深色 / 浅色**：跟随系统
- **桌面小部件**：Android 版有两种卡片，一种只显示生日、一种只显示节日，可以各放一个（见下）

## 文件结构

```
src/app.html        主界面（HTML + CSS + JS 全在这一个文件里）
src/lunarInfo.js    农历 1900-2100 的大小月 / 闰月数据表
src/lTermInfo.js    二十四节气数据表
build.mjs           把上面两张表注入 app.html，生成 dist/index.html
dist/index.html     构建产物，可直接用浏览器打开
```

## 构建

需要 Node.js 18+：

```bash
node build.mjs
```

跑测试：

```bash
node test/run.mjs   # 纯逻辑：农历、事件、ICS、数据校验
node test/dom.mjs   # 真实 DOM：启动、渲染、XSS、交互（需 jsdom）
```

构建完直接双击 `dist/index.html`，或者用手机浏览器打开即可（推荐 Chrome / Edge，WebView 也支持）。

## 桌面小组件

Android 版带 **两种** 2×2 卡片，在桌面添加时自由选择：

- **拾光 · 生日**：只显示最近的一个生日和倒计时
- **拾光 · 节日**：只显示最近的一个节日和倒计时

两个卡片可以同时放在桌面上，互不影响。

- 数据来源：App 里添加的生日和节日，打开或保存后自动同步到**本机**，不联网
- 没有数据时显示「打开拾光添加生日」；安装包里**不含任何姓名或日期**
- 刷新：两种卡片一起刷新，在 App 里改完生日/节日，回到桌面就已经是新的（同一进程内监听，按下保存即刷新）；App 没打开时每 5 分钟左右兜底刷新一次，每天 0 点整准时翻页；安装、开机、改尺寸后也会立刻刷新

## 打包成 Android App

本项目的界面就是一个 `assets/index.html`。最省事的做法：

1. 新建一个 Android 工程，放一个 `WebView` 的 `MainActivity`；
2. 把 `dist/index.html` 拷到 `app/src/main/assets/index.html`；
3. `webView.loadUrl("file:///android_asset/index.html");` 打开，开启 `setJavaScriptEnabled(true)` 和 `setDomStorageEnabled(true)`。

注意 `setDomStorageEnabled(true)` 必须打开，否则 `localStorage` 不工作、数据存不住。

## 数据与隐私

- 所有生日、节日都存在本机，不上传任何地方
- 卸载 App 会一起清掉数据，建议定期用「设置 → 导出」备份
- 导出到系统日历的 `.ics` 可以导入任何日历应用
- 安装包里**不含任何人的姓名或日期**：仓库里的 APK 是通用版本，打开是空列表，数据只在你手机上添加
- 桌面小部件只读取本机数据，不会联网，也不会把内容写进任何安装包或仓库
- Android 安装包只申请 **1 项权限**：`POST_NOTIFICATIONS`（小部件刷新失败时提示）
  - **没有 `INTERNET`**，App 不联网
  - 没有短信、通讯录、存储、定位、摄像头、无障碍权限
- 杀毒/安全中心可能把它标成「风险应用」，原因是自签名 + 非应用商店渠道（启发式标签如 `Android.Virus.Gray.*`），并非真的扫到恶意代码；介意的话在安全中心里「加入白名单」即可

## 已知问题

### v2.8 安装包串进了别的 App（v2.9 已修）

旧的 `release/shiguang-2.8.apk` 有两个问题：

1. 入口 Activity 实际是 `com.dsh.openwrtstatus.MainActivity`，包内混入了
   另一个项目（校园网/路由器自动登录）的代码——内含 `http://192.168.1.1`、
   `sh /etc/cudy-campus.sh status` 这类 shell 调用，以及 `getAuth` / `saveAuth`
   等凭证读写方法。装完点开图标进的是那个 App，不是拾光。
2. 这个 APK **没有签名块**（`apksigner` 报 `Missing META-INF/MANIFEST.MF`），
   实际上根本装不上。

v2.9 重做了壳：干净的 `WebView` + 保留原有的桌面小部件，
包内 15 个类全部属于 `com.dsh.shiguang.apps`，没有任何无关代码。
详见 [android/README.md](android/README.md)。

### 农历数据表曾经有 4 年错误（已修）

`src/lunarInfo.js` 旧表在 1933 / 1996 / 2033 / 2060 四年与实际历法不符，
其中 **2033 年漏了整个闰十一月**（2033 年实际是闰十一月）。已在 v2.9 修正，
现有数据由 `lunar-javascript` 逐月反推并与 `lunardate` 交叉校验，201 年全部通过。

## 许可

[MIT](LICENSE)
