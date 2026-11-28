package com.real1editor.enough.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.real1editor.enough.EnoughApplication
import com.real1editor.enough.blocker.BlockerCoordinator
import com.real1editor.enough.data.repository.TrackedAppRepository
import com.real1editor.enough.monitor.BlockerLauncher
import com.real1editor.enough.monitor.DailyLimitEvaluator
import com.real1editor.enough.monitor.LimitOutcome
import com.real1editor.enough.monitor.UsageEventPoller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Foreground service that counts active foreground seconds for tracked apps
 * and fires warnings / kick-out when a budget is reached.
 */
class UsageTrackerService : Service() {

    private val serviceJob = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Default + serviceJob)

    private lateinit var repository: TrackedAppRepository
    private lateinit var poller: UsageEventPoller
    private lateinit var notifications: NotificationHelper
    private lateinit var blockerLauncher: BlockerLauncher
    private lateinit var blockerCoordinator: BlockerCoordinator

    private val warnedPackages = mutableSetOf<String>()
    private val limitNotifiedPackages = mutableSetOf<String>()
    private var lastForegroundPackage: String? = null

    override fun onCreate() {
        super.onCreate()
        val container = (application as EnoughApplication).container
        repository = container.repository
        poller = container.usageEventPoller
        notifications = container.notificationHelper
        blockerLauncher = container.blockerLauncher
        blockerCoordinator = container.blockerCoordinator

        notifications.createChannels()
        startForeground(
            NotificationHelper.MONITORING_ID,
            notifications.monitoringNotification(null, 0L),
        )

        scope.launch {
            while (isActive) {
                pollOnce()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun pollOnce() {
        repository.resetIfNeeded(LocalDate.now().toString())

        val foregroundPackage = poller.foregroundPackage(System.currentTimeMillis())
        if (foregroundPackage.isNullOrBlank()) {
            lastForegroundPackage = null
            updateMonitoringNotification(null, 0L)
            return
        }

        val rule = repository.getRule(foregroundPackage)
        if (rule == null) {
            lastForegroundPackage = foregroundPackage
            updateMonitoringNotification(null, 0L)
            return
        }

        repository.addElapsed(foregroundPackage, 1L)
        val current = repository.getRule(foregroundPackage) ?: return
        val elapsed = current.elapsedSecondsToday

        var launchBlocker = false
        when (DailyLimitEvaluator.evaluate(current, elapsed)) {
            LimitOutcome.NONE -> {
                // A fresh day (or a budget increase) releases the lock again.
                warnedPackages.remove(foregroundPackage)
                limitNotifiedPackages.remove(foregroundPackage)
                blockerCoordinator.unlock(foregroundPackage)
            }
            LimitOutcome.WARNING -> {
                blockerCoordinator.unlock(foregroundPackage)
                if (warnedPackages.add(foregroundPackage)) {
                    notifications.postWarning(current, elapsed)
                }
            }
            LimitOutcome.LIMIT_REACHED -> {
                if (limitNotifiedPackages.add(foregroundPackage)) {
                    notifications.postLimitReached(current)
                }
                if (current.kickOutEnabled && !blockerCoordinator.isLocked(foregroundPackage)) {
                    blockerCoordinator.lock(foregroundPackage)
                    launchBlocker = true
                }
            }
        }

        // Re-entry guard: if the user gets back into a locked app, immediately
        // put the blocker on top again (until the daily reset releases it).
        if (current.kickOutEnabled &&
            blockerCoordinator.isLocked(foregroundPackage) &&
            foregroundPackage != lastForegroundPackage
        ) {
            launchBlocker = true
        }

        if (launchBlocker) {
            blockerLauncher.show(
                packageName = current.packageName,
                appName = current.appName,
                limitMinutes = current.dailyLimitMinutes,
                elapsedSeconds = elapsed,
            )
        }
        lastForegroundPackage = foregroundPackage

        updateMonitoringNotification(current, elapsed)
    }

    private fun updateMonitoringNotification(
        rule: com.real1editor.enough.data.model.TrackedAppRule?,
        elapsedSeconds: Long,
    ) {
        NotificationManagerCompat.from(this).notify(
            NotificationHelper.MONITORING_ID,
            notifications.monitoringNotification(rule, elapsedSeconds),
        )
    }

    companion object {
        private const val POLL_INTERVAL_MS = 1_000L

        fun start(context: Context) {
            val intent = Intent(context, UsageTrackerService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                @Suppress("DEPRECATION")
                context.startService(intent)
            }
        }
    }
}
