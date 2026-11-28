package com.real1editor.enough.monitor

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build

/**
 * Tracks the current foreground package from usage-event transitions.
 *
 * The service polls every second, but a foreground app does not emit a new
 * event every second, so this class keeps the last observed state between
 * polls instead of relying on a short query window alone.
 */
class UsageEventPoller(context: Context) {

    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    private var activePackage: String? = null
    private var lastQueryMillis: Long = System.currentTimeMillis() - INITIAL_LOOKBACK_MS

    @Synchronized
    fun foregroundPackage(nowMillis: Long): String? {
        val from = maxOf(lastQueryMillis - OVERLAP_MS, nowMillis - MAX_LOOKBACK_MS)
        val events = usageStatsManager.queryEvents(from, nowMillis)
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                ACTIVITY_RESUMED -> activePackage = event.packageName
                ACTIVITY_PAUSED -> if (activePackage == event.packageName) activePackage = null
            }
        }

        lastQueryMillis = nowMillis
        return activePackage
    }

    private companion object {
        const val OVERLAP_MS = 1_000L
        const val MAX_LOOKBACK_MS = 600_000L
        const val INITIAL_LOOKBACK_MS = 600_000L

        val ACTIVITY_RESUMED: Int
            get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                UsageEvents.Event.ACTIVITY_RESUMED
            } else {
                @Suppress("DEPRECATION")
                UsageEvents.Event.MOVE_TO_FOREGROUND
            }
        val ACTIVITY_PAUSED: Int
            get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                UsageEvents.Event.ACTIVITY_PAUSED
            } else {
                @Suppress("DEPRECATION")
                UsageEvents.Event.MOVE_TO_BACKGROUND
            }
    }
}
