package com.accompany.checkin.service

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.accompany.checkin.MainActivity
import com.accompany.checkin.R
import com.accompany.checkin.util.Constants

class AlarmReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val notificationType = intent.getStringExtra(EXTRA_NOTIFICATION_TYPE) ?: return
        
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val (title, message) = when (notificationType) {
            TYPE_MORNING -> Pair(
                "☀️ 早晨打卡提醒",
                "新的一天开始了，记得完成晨间陪伴任务"
            )
            TYPE_EVENING -> Pair(
                "🌙 晚间打卡提醒",
                "今天的表现怎么样？来完成晚间打卡吧"
            )
            else -> return
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            activityIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationType.hashCode(), notification)
    }

    companion object {
        const val EXTRA_NOTIFICATION_TYPE = "notification_type"
        const val TYPE_MORNING = "morning_reminder"
        const val TYPE_EVENING = "evening_reminder"
    }
}
