package com.dsh.shiguang.apps;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

/**
 * 拾光的主界面壳。
 *
 * 只做四件事：铺一个 WebView、加载 assets/index.html、把 {"user":..,"oa":..}
 * 写进 SharedPreferences("DdSync")、保存后通知桌面小部件刷新。
 * 不联网、不申请网络权限、不读通讯录/存储/定位。
 */
public class MainActivity extends Activity {

    private WebView web;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sp = getSharedPreferences("DdSync", MODE_PRIVATE);

        // 状态栏透明，避免白色状态栏压住深色页面
        try {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
        } catch (Throwable ignored) {
        }

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.setBackgroundColor(Color.TRANSPARENT);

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }

        web.addJavascriptInterface(new Bridge(), "Native");

        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** 网页侧只用到 window.Native.saveAuth(lines, flag)。 */
    private class Bridge {
        @JavascriptInterface
        public void saveAuth(String data, String flag) {
            if (data == null) data = "";
            sp.edit().putString("user", data).putString("oa", flag == null ? "" : flag).apply();
            // DdWidget 是包内已有的 smali 实现，用反射调用，避免编译期依赖
            try {
                Class<?> c = Class.forName("com.dsh.shiguang.apps.DdWidget");
                c.getMethod("refreshAll", android.content.Context.class)
                 .invoke(null, MainActivity.this);
            } catch (Throwable ignored) {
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
