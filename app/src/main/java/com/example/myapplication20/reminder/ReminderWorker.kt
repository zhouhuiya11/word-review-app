package com.example.myapplication20.reminder

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication20.data.AppDatabase
import com.example.myapplication20.domain.SpacedRepetition

/**
 * 每日复习提醒的后台任务（WorkManager）。
 * 读取主 App 的 Room 数据库统计到期单词数并发送通知；
 * 若用户未授予通知权限（Android 13+）或关闭了通知，则静默跳过、不影响 App 使用。
 */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val dao = AppDatabase.get(context).wordDao()
        val due = dao.getDue(System.currentTimeMillis(), SpacedRepetition.MASTERED_STAGE)
        if (due.isEmpty()) return Result.success()

        // 权限降级：没有通知权限时直接放弃本次提醒，不崩溃
        val canNotify = if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!canNotify || !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return Result.success()
        }

        Notifications.showReminder(
            context,
            due.size,
            "待复习：" + due.take(3).joinToString("、") { it.word }
        )
        return Result.success()
    }
}