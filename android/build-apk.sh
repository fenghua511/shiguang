#!/usr/bin/env bash
# 重新打包 Android 安装包。
#
# 依赖（Ubuntu/Debian）：
#   apt install android-sdk-build-tools libsmali-java dalvik-exchange default-jdk-headless
#
# 用法：
#   ./android/build-apk.sh                       # 用默认签名密钥
#   KEYSTORE=~/my.jks KS_PASS=xxx ./android/build-apk.sh
#
# 产物：release/shiguang-<version>.apk
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID="$ROOT/android"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

# ---- 工具 ----
BT="${BUILD_TOOLS:-/usr/lib/android-sdk/build-tools/29.0.3}"
PLATFORM="${PLATFORM:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
AAPT2="$BT/aapt2"
ZIPALIGN="$BT/zipalign"
APKSIGNER="$BT/apksigner"

for t in "$AAPT2" "$ZIPALIGN" "$APKSIGNER" "$PLATFORM"; do
  [ -e "$t" ] || { echo "缺少 $t" >&2; exit 1; }
done
for c in javac smali dalvik-exchange unzip; do
  command -v "$c" >/dev/null || { echo "缺少命令 $c" >&2; exit 1; }
done

# ---- 版本 ----
VERSION="$(cd "$ROOT" && git describe --tags --abbrev=0 2>/dev/null | sed 's/^v//' || true)"
VERSION="${VERSION:-0.0.0}"
VERSION_CODE="${VERSION_CODE:-$(echo "$VERSION" | awk -F. '{printf "%d", $1*10000+$2*100+$3}')}"
echo "==> 打包 v$VERSION (code $VERSION_CODE)"

# ---- 0. 先构建网页 ----
( cd "$ROOT" && node build.mjs )

# ---- 1. 编译资源 ----
echo "==> 编译资源"
mkdir -p "$WORK/res" "$WORK/gen" "$WORK/classes"
"$AAPT2" compile --dir "$ANDROID/res" -o "$WORK/res/res.zip"

# manifest 里的版本号以脚本为准
sed -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$VERSION\"/" \
    -e "s/android:versionCode=\"[^\"]*\"/android:versionCode=\"$VERSION_CODE\"/" \
    "$ANDROID/AndroidManifest.xml" > "$WORK/AndroidManifest.xml"

"$AAPT2" link -o "$WORK/base.apk" \
  -I "$PLATFORM" \
  --manifest "$WORK/AndroidManifest.xml" \
  --java "$WORK/gen" \
  "$WORK/res/res.zip"

# ---- 2. 编译 Java 壳 ----
echo "==> 编译 Java"
javac -source 8 -target 8 -bootclasspath "$PLATFORM" -cp "$PLATFORM" \
  -d "$WORK/classes" -Xlint:-options \
  "$ANDROID"/java/com/dsh/shiguang/apps/MainActivity.java \
  "$WORK/gen"/com/dsh/shiguang/apps/R.java
dalvik-exchange --dex --output="$WORK/classes.dex" "$WORK/classes"

# ---- 3. 汇编小部件 smali ----
echo "==> 汇编 smali"
smali a "$ANDROID/smali" -o "$WORK/classes2.dex"

# 校验：小部件里硬编码的布局 id 必须和这次构建的一致
LAYOUT_ID="$(grep -o 'dd_widget=0x[0-9a-f]*' "$WORK/gen/com/dsh/shiguang/apps/R.java" | cut -d= -f2)"
BUILT_ID="$(grep -o 'LAYOUT_ID:I = 0x[0-9a-f]*' "$ANDROID/smali/com/dsh/shiguang/apps/DdWidget.smali" | grep -o '0x[0-9a-f]*')"
if [ "$LAYOUT_ID" != "$BUILT_ID" ]; then
  echo "错误：dd_widget 布局 id 变了（smali 里是 $BUILT_ID，新构建是 $LAYOUT_ID）" >&2
  echo "请把 android/smali/.../DdWidget.smali 里的 LAYOUT_ID 改成 $LAYOUT_ID 再打包。" >&2
  exit 1
fi
echo "    布局 id 一致：$LAYOUT_ID"

# ---- 4. 组装 ----
echo "==> 组装"
python3 - "$WORK" "$ROOT" <<'PY'
import sys, zipfile
work, root = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(f'{work}/base.apk') as zin, \
     zipfile.ZipFile(f'{work}/unsigned.apk', 'w', zipfile.ZIP_DEFLATED) as zout:
    for item in zin.infolist():
        zout.writestr(item, zin.read(item.filename))
    zout.write(f'{work}/classes.dex', 'classes.dex')
    zout.write(f'{work}/classes2.dex', 'classes2.dex')
    zout.write(f'{root}/dist/index.html', 'assets/index.html')
PY

"$ZIPALIGN" -f -p 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"

# ---- 5. 签名 ----
KEYSTORE="${KEYSTORE:-$HOME/keystore/shiguang-release.jks}"
KS_PASS="${KS_PASS:-shiguang-2026}"
KS_ALIAS="${KS_ALIAS:-shiguang}"
[ -f "$KEYSTORE" ] || { echo "找不到密钥库 $KEYSTORE（可用 KEYSTORE= 指定）" >&2; exit 1; }

echo "==> 签名"
mkdir -p "$ROOT/release"
OUT="$ROOT/release/shiguang-$VERSION.apk"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --v1-signing-enabled true --v2-signing-enabled true \
  --out "$OUT" "$WORK/aligned.apk"

"$APKSIGNER" verify --print-certs "$OUT" | head -2
echo
echo "完成：$OUT ($(du -k "$OUT" | cut -f1) KB)"
