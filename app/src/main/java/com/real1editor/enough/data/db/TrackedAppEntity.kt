package com.real1editor.enough.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracked_apps")
data class TrackedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int,
    val elapsedSecondsToday: Long = 0L,
    val kickOutEnabled: Boolean = false,
    val warnAtPercent: Int = 80,
    val lastResetDate: String = "",
    val cooldownUnlockTimestamp: Long = 0L,
    val warningShown: Boolean = false,
    val limitNotified: Boolean = false,
    val locked: Boolean = false,
)
