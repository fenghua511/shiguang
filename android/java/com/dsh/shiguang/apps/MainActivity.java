package com.dsh.shiguang.apps;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

/**
 * 拾光的主界面壳。
 *
 * 只做四件事：铺一个 WebView、加载 assets/index.html、把 {"user":..,"oa":..}
 * 写进 SharedPreferences("DdSync")、保存后通知桌面小部件刷新。
 * 不联网、不申请网络权限、不读通讯录/存储/定位。
 *
 * 适配要点（都是踩过的坑）：
 * - targetSdk 34 必须用 android-34 的 jar 编译，低版本 jar 编出来的包在
 *   新系统上会被判成「为旧版 Android 打造」并跑兼容模式。
 * - WebView 文本缩放会被系统「字体大小」放大，导致布局错乱，必须 setTextZoom(100)。
 * - 深色模式要给 WebView 算法暗化留出「跟随系统」，否则页面白底闪一下。
 * - 全面屏要自己处理 insets，否则内容被状态栏/导航栏压住。
 */
public class MainActivity extends Activity {

    private WebView web;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sp = getSharedPreferences("oa", MODE_PRIVATE);   // 小部件读的是 "oa" 这个文件，不是 "DdSync"（那是日志 TAG）

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        // localStorage 存生日数据，必须开，否则刷新就没了
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);          // 页面只从 assets 读，不需要文件系统
        s.setAllowContentAccess(false);
        s.setGeolocationEnabled(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        // 系统「显示大小 / 字体大小」不要影响页面，否则排版全乱
        s.setTextZoom(100);
        if (Build.VERSION.SDK_INT >= 21) {
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            s.setSafeBrowsingEnabled(false);   // 纯本地页面，不需要联网检查
        }
        if (Build.VERSION.SDK_INT >= 29 && Build.VERSION.SDK_INT < 33) {
            // API 29~32：ForceDark 交给页面自己的 prefers-color-scheme 处理。
            // FORCE_DARK_OFF = 1（不变暗），避免系统把浅色页面强行反色成脏灰。
            s.setForceDark(WebSettings.FORCE_DARK_OFF);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            // API 33+ 用新 API；页面已有 dark 配色，这里允许算法暗化作为兜底
            s.setAlgorithmicDarkeningAllowed(true);
        }

        web.addJavascriptInterface(new Bridge(), "Native");

        setEdgeToEdge();
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** 状态栏/导航栏透明 + 图标颜色跟随深浅色，避免内容被系统栏压住。 */
    private void setEdgeToEdge() {
        try {
            Window w = getWindow();
            w.setStatusBarColor(Color.TRANSPARENT);
            w.setNavigationBarColor(Color.TRANSPARENT);

            if (Build.VERSION.SDK_INT >= 30) {
                w.setDecorFitsSystemWindows(false);
                WindowInsetsController c = w.getInsetsController();
                if (c != null) {
                    boolean dark = isNightMode();
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                             | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    c.setSystemBarsAppearance(dark ? 0 : mask, mask);
                }
            } else if (Build.VERSION.SDK_INT >= 23) {
                View dv = w.getDecorView();
                int flags = dv.getSystemUiVisibility();
                if (isNightMode()) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                dv.setSystemUiVisibility(flags);
            }

            // 页面要自己留出系统栏高度时读这两个值（页面暂无依赖，保留给以后）
            if (Build.VERSION.SDK_INT >= 30) {
                web.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        return insets;
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isNightMode() {
        try {
            int m = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return m == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 系统深浅色变化时同步页面（页面用 prefers-color-scheme 自动响应）。 */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (web != null) {
            web.setBackgroundColor(isNightMode() ? 0xFF141110 : 0xFFFBF6F0);
            setEdgeToEdge();
        }
    }

    /** 网页侧只用到 window.Native.saveAuth(lines, flag)。 */
    private class Bridge {
        @JavascriptInterface
        public void saveAuth(String data, String flag) {
            if (data == null) data = "";

            // 两处都要写：
            // 1) SharedPreferences("oa").user —— ContentProvider 靠监听它触发刷新
            // 2) filesDir/dday.txt —— DdWidget.loadData() 优先读这个文件，
            //    只要它存在就会盖过 SharedPreferences。不写这里，小组件永远是旧内容。
            sp.edit().putString("user", data).putString("oa", flag == null ? "" : flag).apply();
            writeDdayFile(data);
            // DdWidget 是包内已有的 smali 实现，用反射调用，避免编译期依赖
            try {
                Class<?> c = Class.forName("com.dsh.shiguang.apps.DdWidget");
                c.getMethod("refreshAll", android.content.Context.class)
                 .invoke(null, MainActivity.this);
            } catch (Throwable ignored) {
            }
        }
    }

    /** 把同样的内容落到 filesDir/dday.txt。小部件读文件优先于读偏好。 */
    private void writeDdayFile(String data) {
        java.io.FileOutputStream out = null;
        try {
            java.io.File f = new java.io.File(getFilesDir(), "dday.txt");
            out = new java.io.FileOutputStream(f, false);   // 覆盖写，避免残留旧行
            out.write(data.getBytes("UTF-8"));
            out.flush();
        } catch (Throwable ignored) {
        } finally {
            if (out != null) {
                try { out.close(); } catch (Throwable ignored) { }
            }
        }
    }

    /** 返回键：WebView 有历史就先回退，否则退出。 */
    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            ((ViewGroup) web.getParent()).removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
