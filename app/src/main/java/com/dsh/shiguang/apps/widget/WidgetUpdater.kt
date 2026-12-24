package com.dsh.shiguang.apps.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.text.SpannableString
import android.text.style.RelativeSizeSpan
import android.widget.RemoteViews
import com.dsh.shiguang.apps.DdFestivalWidget
import com.dsh.shiguang.apps.DdWidget
import com.dsh.shiguang.apps.MainActivity
import com.dsh.shiguang.apps.R
import com.dsh.shiguang.apps.data.ShiguangStore
import com.dsh.shiguang.apps.domain.WEEK
import com.dsh.shiguang.apps.domain.buildEvents
import com.dsh.shiguang.apps.domain.dayDiff
import com.dsh.shiguang.apps.domain.lunarOfDate
import com.dsh.shiguang.apps.domain.todayDate
import java.util.Calendar

object WidgetUpdater {

    const val ACTION_TICK = "com.dsh.shiguang.apps.WIDGET_TICK"
    const val ACTION_REFRESH = "com.dsh.shiguang.apps.WIDGET_REFRESH"

    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        val mgr = AppWidgetManager.getInstance(appContext) ?: return
        updateProviders(appContext, mgr, DdWidget::class.java, 0)
        updateProviders(appContext, mgr, DdFestivalWidget::class.java, 1)
        scheduleNextMidnight(appContext)
    }

    fun refreshForMode(context: Context, mode: Int) {
        val appContext = context.applicationContext
        val mgr = AppWidgetManager.getInstance(appContext) ?: return
        val cls = if (mode == 1) DdFestivalWidget::class.java else DdWidget::class.java
        updateProviders(appContext, mgr, cls, mode)
    }

    private fun updateProviders(context: Context, mgr: AppWidgetManager, cls: Class<*>, mode: Int) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, cls)) ?: return
        if (ids.isEmpty()) return
        val views = buildViews(context, mode)
        mgr.updateAppWidget(ids, views)
    }

    fun buildViews(context: Context, mode: Int): RemoteViews {
        val db = ShiguangStore.loadSnapshot(context)
        val today = todayDate()
        val kind = if (mode == 1) "fest" else "birth"
        val ev = buildEvents(db, today).firstOrNull { it.kind == kind }

        val views = RemoteViews(context.packageName, R.layout.widget_day)
        if (ev == null) {
            views.setTextViewText(R.id.widget_title, "拾光")
            views.setTextViewText(R.id.widget_num, if (mode == 1) "节日" else "生日")
            views.setTextViewText(
                R.id.widget_sub,
                if (mode == 1) "打开拾光添加节日" else "打开拾光添加生日"
            )
        } else {
            val n = dayDiff(today, ev.next)
            val isBirth = ev.kind == "birth"
            val title = if (n == 0) {
                "今天是 ${ev.name}" + (if (isBirth) " 的生日" else "")
            } else {
                "距 ${ev.name}" + (if (isBirth) " 生日还有" else " 还有")
            }

            val numText = "${n}天"
            val span = SpannableString(numText)
            span.setSpan(
                RelativeSizeSpan(0.34f),
                numText.length - 1,
                numText.length,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            val datePart = "${ev.next.month}月${ev.next.day}日 ${WEEK[ev.next.dayOfWeek]}"
            val prefix = if (n == 0 && isBirth) "生日快乐 " else ""
            val lt = lunarOfDate(ev.next).replace("农历", "")
            val sub = prefix + datePart + (if (lt.isNotEmpty()) " · $lt" else "")

            views.setTextViewText(R.id.widget_title, title)
            views.setTextViewText(R.id.widget_num, span)
            views.setTextViewText(R.id.widget_sub, sub)
        }

        val launch = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, mode, launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)
        return views
    }

    /** 下一次 00:00:15 刷新：优先精确闹钟（系统允许时），否则免权限窗口闹钟兜底。 */
    fun scheduleNextMidnight(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val now = Calendar.getInstance()
            val next = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 15)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_MONTH, 1)
            }
            val pi = PendingIntent.getBroadcast(
                context, 0x5d0002,
                Intent(context, DdWidget::class.java).setAction(ACTION_TICK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAt = next.timeInMillis
            var exactDone = false
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                try {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                    exactDone = true
                } catch (_: SecurityException) {
                } catch (_: Throwable) {
                }
            }
            if (!exactDone) {
                am.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, 10 * 60 * 1000L, pi)
            }
        } catch (_: Throwable) {
        }
    }
}
