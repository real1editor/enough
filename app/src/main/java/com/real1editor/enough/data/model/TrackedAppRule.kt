package com.real1editor.enough.data.model

/**
 * One user-defined budget for one installed app.
 *
 * Kept as a plain model in the domain layer so the monitoring engine does not
 * depend on Room directly (Slice 3 supplies the Room-backed implementation).
 *
 * The three boolean flags are persisted so warning/limit notifications are not
 * repeated and a locked app stays locked across service or process restarts.
 */
data class TrackedAppRule(
    val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int,
    val elapsedSecondsToday: Long = 0L,
    val kickOutEnabled: Boolean = false,
    val warnAtPercent: Int = DEFAULT_WARN_PERCENT,
    val lastResetDate: String = "",
    val cooldownUnlockTimestamp: Long = 0L,
    val warningShown: Boolean = false,
    val limitNotified: Boolean = false,
    val locked: Boolean = false,
) {
    val limitSeconds: Long
        get() = dailyLimitMinutes.coerceAtLeast(1) * 60L

    val warningThresholdSeconds: Long
        get() = limitSeconds * warnAtPercent.coerceIn(1, 99) / 100

    companion object {
        const val DEFAULT_WARN_PERCENT = 80
    }
}
