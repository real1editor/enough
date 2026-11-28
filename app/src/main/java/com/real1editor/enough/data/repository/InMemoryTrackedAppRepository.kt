package com.real1editor.enough.data.repository

import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * In-memory repository used by JVM unit tests. Mirrors the Room contract
 * without requiring an Android device.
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
        mutate(packageName) { rule ->
            rule.copy(elapsedSecondsToday = rule.elapsedSecondsToday + seconds)
        }
    }

    override suspend fun resetIfNeeded(today: String) = mutex.withLock {
        rules.value = rules.value.mapValues { (_, rule) ->
            if (rule.lastResetDate != today) {
                rule.copy(
                    elapsedSecondsToday = 0L,
                    lastResetDate = today,
                    warningShown = false,
                    limitNotified = false,
                    locked = false,
                )
            } else {
                rule
            }
        }
    }

    override suspend fun setCooldown(packageName: String, unlockAtMillis: Long) = mutex.withLock {
        mutate(packageName) { it.copy(cooldownUnlockTimestamp = unlockAtMillis) }
    }

    override suspend fun setKickOut(
        packageName: String,
        enabled: Boolean,
        unlockAtMillis: Long,
    ) = mutex.withLock {
        mutate(packageName) {
            it.copy(
                kickOutEnabled = enabled,
                cooldownUnlockTimestamp = unlockAtMillis,
                // Disabling releases an active lock; enabling keeps it intact.
                locked = if (enabled) it.locked else false,
            )
        }
    }

    override suspend fun setWarningShown(packageName: String, shown: Boolean) = mutex.withLock {
        mutate(packageName) { it.copy(warningShown = shown) }
    }

    override suspend fun setLimitNotified(packageName: String, notified: Boolean) = mutex.withLock {
        mutate(packageName) { it.copy(limitNotified = notified) }
    }

    override suspend fun setLocked(packageName: String, locked: Boolean) = mutex.withLock {
        mutate(packageName) { it.copy(locked = locked) }
    }

    override suspend fun clearAlerts(packageName: String) = mutex.withLock {
        mutate(packageName) {
            it.copy(warningShown = false, limitNotified = false, locked = false)
        }
    }

    private fun mutate(
        packageName: String,
        transform: (TrackedAppRule) -> TrackedAppRule,
    ) {
        val current = rules.value[packageName] ?: return
        rules.value = rules.value + (packageName to transform(current))
    }
}
