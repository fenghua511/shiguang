package com.dsh.shiguang.apps

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.dsh.shiguang.apps.widget.WidgetUpdater

/** 拾光 · 生日桌面小组件（Kotlin 原生实现，取代原 smali）。 */
open class DdWidget : AppWidgetProvider() {

    open fun mode(): Int = 0

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, WidgetUpdater.buildViews(context, mode()))
        }
        WidgetUpdater.scheduleNextMidnight(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        appWidgetManager.updateAppWidget(appWidgetId, WidgetUpdater.buildViews(context, mode()))
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.scheduleNextMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetUpdater.ACTION_TICK,
            WidgetUpdater.ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> WidgetUpdater.refreshAll(context)
        }
    }
}
