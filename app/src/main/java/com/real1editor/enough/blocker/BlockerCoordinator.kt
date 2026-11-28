package com.real1editor.enough.blocker

import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Keeps the in-memory lock state so a locked app cannot be re-opened before
 * its daily reset, and enforces the optional friction cooldown on toggles.
 */
class BlockerCoordinator {

    private val lockedPackages = MutableStateFlow<Set<String>>(emptySet())
    val lockedApps: StateFlow<Set<String>> = lockedPackages.asStateFlow()

    fun isLocked(packageName: String): Boolean = packageName in lockedPackages.value

    fun lock(packageName: String) {
        lockedPackages.value = lockedPackages.value + packageName
    }

    fun unlock(packageName: String) {
        lockedPackages.value = lockedPackages.value - packageName
    }

    fun unlockAll() {
        lockedPackages.value = emptySet()
    }

    fun canToggleKickOut(rule: TrackedAppRule, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!rule.kickOutEnabled) return true
        return nowMillis >= rule.cooldownUnlockTimestamp
    }

    fun remainingCooldownSeconds(
        rule: TrackedAppRule,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long = ((rule.cooldownUnlockTimestamp - nowMillis) / 1000L).coerceAtLeast(0L)
}
