package com.real1editor.enough.data.repository

import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.Flow

interface TrackedAppRepository {
    fun observeRules(): Flow<List<TrackedAppRule>>
    suspend fun getRule(packageName: String): TrackedAppRule?
    suspend fun upsert(rule: TrackedAppRule)
    suspend fun delete(packageName: String)
    suspend fun addElapsed(packageName: String, seconds: Long)
    suspend fun resetIfNeeded(today: String)
    suspend fun setCooldown(packageName: String, unlockAtMillis: Long)
    suspend fun setKickOut(packageName: String, enabled: Boolean, unlockAtMillis: Long)
    suspend fun setWarningShown(packageName: String, shown: Boolean)
    suspend fun setLimitNotified(packageName: String, notified: Boolean)
    suspend fun setLocked(packageName: String, locked: Boolean)
    suspend fun clearAlerts(packageName: String)
}
