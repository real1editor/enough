package com.real1editor.enough.blocker

import com.real1editor.enough.data.model.TrackedAppRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockerCoordinatorTest {

    private val coordinator = BlockerCoordinator()

    private val rule = TrackedAppRule(
        packageName = "com.example.video",
        appName = "Video",
        dailyLimitMinutes = 30,
        kickOutEnabled = true,
        cooldownUnlockTimestamp = 10_000L,
    )

    @Test
    fun `disabled kick-out can always be toggled`() {
        assertTrue(coordinator.canToggleKickOut(rule.copy(kickOutEnabled = false), nowMillis = 0L))
    }

    @Test
    fun `enabled kick-out cannot be disabled during cooldown`() {
        assertFalse(coordinator.canToggleKickOut(rule, nowMillis = 9_999L))
    }

    @Test
    fun `enabled kick-out can be disabled exactly at unlock time`() {
        assertTrue(coordinator.canToggleKickOut(rule, nowMillis = 10_000L))
    }

    @Test
    fun `remaining cooldown is floored to seconds`() {
        assertEquals(9L, coordinator.remainingCooldownSeconds(rule, nowMillis = 1_000L))
    }

    @Test
    fun `remaining cooldown never goes negative`() {
        assertEquals(0L, coordinator.remainingCooldownSeconds(rule, nowMillis = 99_999L))
    }
}
