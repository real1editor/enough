package com.real1editor.enough.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.real1editor.enough.MainActivity
import com.real1editor.enough.R
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.util.TimeUtils

class NotificationHelper(private val context: Context) {

    init {
        createChannels()
    }

    fun createChannels() {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channels = listOf(
            NotificationChannel(
                CHANNEL_MONITORING,
                context.getString(R.string.channel_monitoring),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = context.getString(R.string.channel_monitoring_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            },
            NotificationChannel(
                CHANNEL_WARNINGS,
                context.getString(R.string.channel_warnings),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_warnings_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            },
            NotificationChannel(
                CHANNEL_LIMITS,
                context.getString(R.string.channel_limits),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_limits_desc)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            },
        )
        manager.createNotificationChannels(channels)
    }

    fun monitoringNotification(activeRule: TrackedAppRule?, elapsedSeconds: Long): Notification {
        val text = if (activeRule == null) {
            context.getString(R.string.notification_monitoring_idle)
        } else {
            context.getString(
                R.string.notification_monitoring_active,
                activeRule.appName,
                TimeUtils.formatElapsed(elapsedSeconds),
                activeRule.dailyLimitMinutes,
            )
        }

        return baseBuilder(CHANNEL_MONITORING)
            .setContentTitle(context.getString(R.string.notification_monitoring_title))
            .setContentText(text)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    fun postMonitoring(rule: TrackedAppRule?, elapsedSeconds: Long) {
        notify(MONITORING_ID, monitoringNotification(rule, elapsedSeconds))
    }

    fun postWarning(rule: TrackedAppRule, elapsedSeconds: Long) {
        val remainingMinutes = ((rule.limitSeconds - elapsedSeconds) / 60).coerceAtLeast(0)
        val notification = baseBuilder(CHANNEL_WARNINGS)
            .setContentTitle(
                context.getString(R.string.notification_warning_title, rule.appName),
            )
            .setContentText(
                context.getString(R.string.notification_warning_text, remainingMinutes.toInt()),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()
        notify(WARNING_ID, notification)
    }

    fun postLimitReached(rule: TrackedAppRule) {
        val notification = baseBuilder(CHANNEL_LIMITS)
            .setContentTitle(context.getString(R.string.notification_limit_title))
            .setContentText(
                context.resources.getQuantityString(
                    R.plurals.notification_limit_text,
                    rule.dailyLimitMinutes,
                    rule.appName,
                    rule.dailyLimitMinutes,
                ),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setVibrate(longArrayOf(0, 250, 120, 250))
            .setAutoCancel(true)
            .build()
        notify(LIMIT_ID, notification)
    }

    private fun baseBuilder(channelId: String): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, flags)

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_enough)
            .setContentIntent(pendingIntent)
            .setColor(0xFF7B61FF.toInt())
    }

    private fun notify(id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    companion object {
        const val MONITORING_ID = 1001
        private const val WARNING_ID = 1002
        private const val LIMIT_ID = 1003

        private const val CHANNEL_MONITORING = "enough_monitoring"
        private const val CHANNEL_WARNINGS = "enough_warnings"
        private const val CHANNEL_LIMITS = "enough_limits"
    }
}
