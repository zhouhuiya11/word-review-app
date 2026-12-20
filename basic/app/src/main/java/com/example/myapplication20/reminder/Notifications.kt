package com.example.myapplication20.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.myapplication20.R
import com.example.myapplication20.ui.ReviewActivity

object Notifications {

    const val CHANNEL_ID = "review_reminder"
    const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "每日复习提醒",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "每天 20:00 提醒待复习的单词" }
                manager.createNotificationChannel(channel)
            }
        }
    }

    /** 发送待复习提醒通知，点击后进入复习页 */
    fun showReminder(context: Context, due: Int, preview: String) {
        ensureChannel(context)
        val intent = Intent(context, ReviewActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("单词记忆：今天有 $due 个单词待复习")
            .setContentText(preview.ifBlank { "点击开始复习" })
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // 没有通知权限时静默失败（降级：App 内仍可查看待复习列表）
        }
    }
}