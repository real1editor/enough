package com.real1editor.enough.data.repository

import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Temporary Slice 2 repository. Slice 3 replaces this with the Room-backed
 * implementation while keeping the same contract for the monitoring engine.
 */
class InMemoryTrackedAppRepository : TrackedAppRepository {

    private val mutex = Mutex()
    private val rules = MutableStateFlow<Map<String, TrackedAppRule>>(emptyMap())

    override fun observeRules(): Flow<List<TrackedAppRule>> = rules.map { it.values.toList() }

    override suspend fun getRule(packageName: String): TrackedAppRule? = mutex.withLock {
        rules.value[packageName]
    }

    override suspend fun upsert(rule: TrackedAppRule) = mutex.withLock {
        rules.value = rules.value + (rule.packageName to rule)
    }

    override suspend fun delete(packageName: String) = mutex.withLock {
        rules.value = rules.value - packageName
    }

    override suspend fun addElapsed(packageName: String, seconds: Long) = mutex.withLock {
        val current = rules.value[packageName] ?: return@withLock
        rules.value = rules.value + (
            packageName to current.copy(
                elapsedSecondsToday = current.elapsedSecondsToday + seconds,
            )
        )
    }

    override suspend fun resetIfNeeded(today: String) = mutex.withLock {
        rules.value = rules.value.mapValues { (_, rule) ->
            if (rule.lastResetDate != today) {
                rule.copy(elapsedSecondsToday = 0L, lastResetDate = today)
            } else {
                rule
            }
        }
    }

    override suspend fun setCooldown(packageName: String, unlockAtMillis: Long) = mutex.withLock {
        val current = rules.value[packageName] ?: return@withLock
        rules.value = rules.value + (
            packageName to current.copy(cooldownUnlockTimestamp = unlockAtMillis)
        )
    }
}
