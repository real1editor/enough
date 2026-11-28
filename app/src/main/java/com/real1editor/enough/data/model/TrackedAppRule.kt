package com.real1editor.enough.data.model

/**
 * One user-defined budget for one installed app.
 *
 * Kept as a plain model in the domain layer so the monitoring engine does not
 * depend on Room directly (Slice 3 supplies the Room-backed implementation).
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
) {
    val limitSeconds: Long
        get() = dailyLimitMinutes.coerceAtLeast(1) * 60L

    companion object {
        const val DEFAULT_WARN_PERCENT = 80
    }
}
