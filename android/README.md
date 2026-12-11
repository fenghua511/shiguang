# Android 壳

拾光的安装包 = 一个 WebView 壳 + `dist/index.html` + 两个桌面小部件。

```
AndroidManifest.xml              清单（包名 com.dsh.shiguang.apps，无网络权限）
java/.../MainActivity.java       壳：加载 assets/index.html，把数据写进 SharedPreferences
smali/.../                     桌面小部件（DdWidget / DdFestivalWidget / DdSyncProvider）
res/                           图标、布局、小部件配置
build-apk.sh                   一键打包
```

## 打包

```bash
apt install android-sdk-build-tools libsmali-java dalvik-exchange default-jdk-headless
./android/build-apk.sh
```

产物在 `release/shiguang-<tag>.apk`，版本号取最近的 git tag。

签名密钥默认读 `~/keystore/shiguang-release.jks`，可用
`KEYSTORE= KS_PASS= KS_ALIAS=` 覆盖。

## 小部件那块为什么是 smali

桌面小部件的原始 Java 源码没有入库，只有反编译出来的 smali。
`DdWidget` 里把 `layout/dd_widget` 的资源 id 写死成常量 `LAYOUT_ID`，
**改资源顺序会让这个 id 变化**，小部件就会崩。

`build-apk.sh` 每次打包都会比对 smali 里的 `LAYOUT_ID` 和本次构建出的
`R.layout.dd_widget`，不一致直接报错退出，并告诉你该改成多少。
照着改 `android/smali/com/dsh/shiguang/apps/DdWidget.smali` 第 9 行即可。

如果哪天找到了原始 Java 源码，直接换回 java/ 目录编译，删掉 smali 即可。

## 权限

`POST_NOTIFICATIONS` 一项，用于小部件刷新失败时提示。
没有 `INTERNET` —— 这个 App 不联网。
