package com.example.myapplication20.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.myapplication20.R
import com.example.myapplication20.wordRepository
import com.example.myapplication20.domain.SpacedRepetition
import com.example.myapplication20.ui.ReviewActivity
import com.example.myapplication20.ui.WordListActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 伴生模块 P1：桌面小组件（AppWidget + RemoteViews）。
 * 独立运行在桌面（主屏），直接读取主 App 的 Room 数据库：
 *   - 展示今日待复习单词数、已掌握进度；
 *   - “开始复习”一键进入主 App 的复习队列；“词库”进入词库管理。
 */
class WordWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        refresh(context)
    }

    override fun onEnabled(context: Context) {
        refresh(context)
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /** 从主 App 的 Room 数据库读取数据并刷新所有桌面小组件 */
        fun refresh(context: Context) {
            val appContext = context.applicationContext
            scope.launch {
                try {
                    val manager = AppWidgetManager.getInstance(appContext)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(appContext, WordWidgetProvider::class.java)
                    )
                    if (ids.isEmpty()) return@launch
                    val all = appContext.wordRepository().getAll()
                    val now = System.currentTimeMillis()
                    val due = all.count {
                        !SpacedRepetition.isMastered(it.stage) && it.nextReviewAt <= now
                    }
                    val mastered = all.count { SpacedRepetition.isMastered(it.stage) }
                    val views = buildViews(appContext, due, mastered, all.size)
                    manager.updateAppWidget(ids, views)
                } catch (e: Exception) {
                    // 桌面组件刷新失败不影响主程序
                }
            }
        }

        private fun buildViews(context: Context, due: Int, mastered: Int, total: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_word)
            views.setTextViewText(R.id.tv_widget_due, "待复习 $due 词")
            views.setTextViewText(R.id.tv_widget_sub, "已掌握 $mastered / $total")

            val reviewIntent = Intent(context, ReviewActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val reviewPi = PendingIntent.getActivity(
                context, 1, reviewIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_widget_review, reviewPi)
            views.setOnClickPendingIntent(R.id.widget_root, reviewPi)

            val wordsIntent = Intent(context, WordListActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val wordsPi = PendingIntent.getActivity(
                context, 2, wordsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_widget_words, wordsPi)
            return views
        }
    }
}