package com.dsh.shiguang.apps.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.dsh.shiguang.apps.domain.Json
import com.dsh.shiguang.apps.domain.JsonValue
import com.dsh.shiguang.apps.widget.WidgetUpdater

/**
 * 首次升级到原生版时，在后台隐藏 WebView 中打开与旧版完全相同的 URL
 * （file:///android_asset/index.html），读取旧 localStorage["shiguang_v1"]。
 * 不发起任何网络请求（已加载的是 APK 内置 assets）。
 */
object LegacyWebViewMigrator {

    @SuppressLint("SetJavaScriptEnabled")
    fun migrateIfNeeded(context: Context, store: ShiguangStore, onDone: (Boolean) -> Unit = {}) {
        if (!store.shouldRunLegacyMigration()) {
            onDone(false)
            return
        }
        val handler = Handler(Looper.getMainLooper())
        handler.post {
            var webView: WebView? = null
            var finished = false

            val cleanup = {
                webView?.let { wv ->
                    try {
                        wv.stopLoading()
                        wv.destroy()
                    } catch (_: Throwable) {
                    }
                }
                webView = null
            }

            val finish: (String?) -> Unit = { raw ->
                if (!finished) {
                    finished = true
                    val imported = store.importLegacyIfNeeded(raw)
                    store.markLegacyMigrationDone()
                    if (imported) WidgetUpdater.refreshAll(context)
                    cleanup()
                    onDone(imported)
                }
            }

            handler.postDelayed({ finish(null) }, 8000L)

            try {
                val wv = WebView(context)
                webView = wv
                val s: WebSettings = wv.settings
                s.javaScriptEnabled = true
                s.domStorageEnabled = true
                s.allowFileAccess = false
                s.allowContentAccess = false
                s.blockNetworkLoads = true
                wv.webViewClient = object : WebViewClient() {
                    @Deprecated("Deprecated in Java")
                    override fun onPageFinished(view: WebView, url: String) {
                        readLocalStorage(view, finish)
                    }
                }
                wv.loadUrl("file:///android_asset/index.html")
                // 双保险：个别系统 WebView 不回调 onPageFinished 时也尝试读一次
                handler.postDelayed({
                    if (!finished) webView?.let { readLocalStorage(it, finish) }
                }, 1200L)
            } catch (_: Throwable) {
                finish(null)
            }
        }
    }

    private fun readLocalStorage(view: WebView, finish: (String?) -> Unit) {
        try {
            view.evaluateJavascript("(function(){try{return localStorage.getItem('shiguang_v1');}catch(e){return null;}})()") { value ->
                val raw: String? = when (value) {
                    null, "null" -> null
                    else -> (Json.parseOrNull(value) as? JsonValue.Str)?.value
                }
                finish(raw)
            }
        } catch (_: Throwable) {
            finish(null)
        }
    }
}
