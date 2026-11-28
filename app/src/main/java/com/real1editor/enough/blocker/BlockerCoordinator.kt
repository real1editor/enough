package com.real1editor.enough.blocker

import com.real1editor.enough.data.model.TrackedAppRule

/**
 * Pure policy helper for the friction lock.
 *
 * Lock state itself lives in [TrackedAppRule.locked] (persisted in Room) so a
 * locked app cannot be re-opened after the monitoring service or the whole
 * process is restarted. This class only computes cooldown decisions.
 */
class BlockerCoordinator {

    fun canToggleKickOut(
        rule: TrackedAppRule,
        nowMillis: Long = System.currentTimeMillis(),
    ): Boolean = !rule.kickOutEnabled || nowMillis >= rule.cooldownUnlockTimestamp

    fun remainingCooldownSeconds(
        rule: TrackedAppRule,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long = ((rule.cooldownUnlockTimestamp - nowMillis) / 1_000L).coerceAtLeast(0L)
}
