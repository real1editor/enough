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
}
