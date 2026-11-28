package com.real1editor.enough.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.real1editor.enough.EnoughApplication
import com.real1editor.enough.data.datastore.SettingsDataStore
import com.real1editor.enough.data.model.TrackedAppRule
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Foreground service that counts active foreground seconds for tracked apps
 * and fires warnings / kick-out when a budget is reached.
 *
 * Alert and lock state is persisted with each rule, so notifications are not
 * repeated and locks survive a service restart. The monitoring toggle is also
 * checked on every poll because START_STICKY may bring the service back even
 * after the user paused monitoring; in that case the service stops itself and
 * removes its foreground notification.
 */
class UsageTrackerService : Service() {

    private val serviceJob = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Default + serviceJob)

    private lateinit var repository: TrackedAppRepository
    private lateinit var settings: SettingsDataStore
    private lateinit var poller: UsageEventPoller
    private lateinit var notifications: NotificationHelper
    private lateinit var blockerLauncher: BlockerLauncher

    private var lastForegroundPackage: String? = null

    override fun onCreate() {
        super.onCreate()
        val container = (application as EnoughApplication).container
        repository = container.repository
        settings = container.settings
        poller = container.usageEventPoller
        notifications = container.notificationHelper
        blockerLauncher = container.blockerLauncher

        notifications.createChannels()
        startForeground(
            NotificationHelper.MONITORING_ID,
            notifications.monitoringNotification(null, 0L),
        )

        scope.launch {
            // START_STICKY can restart the service while monitoring is paused.
            if (!settings.monitoringEnabled.first()) {
                stopMonitoring()
                return@launch
            }
            while (isActive) {
                pollOnce()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        scope.launch {
            if (!settings.monitoringEnabled.first()) stopMonitoring()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun pollOnce() {
        // START_STICKY can restart us after the user paused monitoring.
        if (!settings.monitoringEnabled.first()) {
            stopMonitoring()
            return
        }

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
                // A fresh day or a budget increase releases alerts and any lock.
                if (current.warningShown || current.limitNotified || current.locked) {
                    repository.clearAlerts(foregroundPackage)
                }
            }

            LimitOutcome.WARNING -> {
                if (!current.warningShown) {
                    // Persist first: a crash after posting would otherwise replay
                    // the same notification on the next service restart.
                    repository.setWarningShown(foregroundPackage, true)
                    notifications.postWarning(current, elapsed)
                }
                // Budget was raised after a lock: keep the warning already sent.
                if (current.limitNotified) {
                    repository.setLimitNotified(foregroundPackage, false)
                }
                if (current.locked) repository.setLocked(foregroundPackage, false)
            }

            LimitOutcome.LIMIT_REACHED -> {
                if (!current.limitNotified) {
                    repository.setLimitNotified(foregroundPackage, true)
                    notifications.postLimitReached(current)
                }
                if (current.kickOutEnabled && !current.locked) {
                    repository.setLocked(foregroundPackage, true)
                    launchBlocker = true
                }
            }
        }

        // Re-entry guard: a locked app immediately gets the blocker again,
        // including after a service/process restart.
        if (current.kickOutEnabled &&
            current.locked &&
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

    private fun stopMonitoring() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateMonitoringNotification(rule: TrackedAppRule?, elapsedSeconds: Long) {
        notifications.postMonitoring(rule, elapsedSeconds)
    }

    companion object {
        private const val POLL_INTERVAL_MS = 1_000L

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, UsageTrackerService::class.java),
            )
        }
    }
}
