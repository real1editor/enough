package com.real1editor.enough.data.repository

import com.real1editor.enough.data.model.TrackedAppRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryTrackedAppRepositoryTest {

    private val repository = InMemoryTrackedAppRepository()

    private val rule = TrackedAppRule(
        packageName = "com.example.video",
        appName = "Video",
        dailyLimitMinutes = 30,
        lastResetDate = "2026-11-28",
    )

    @Test
    fun `elapsed time accumulates`() = runBlocking {
        repository.upsert(rule)
        repository.addElapsed(rule.packageName, 10L)
        repository.addElapsed(rule.packageName, 5L)
        assertEquals(15L, repository.getRule(rule.packageName)?.elapsedSecondsToday)
    }

    @Test
    fun `new day resets time and all alert state`() = runBlocking {
        repository.upsert(
            rule.copy(
                elapsedSecondsToday = 100L,
                warningShown = true,
                limitNotified = true,
                locked = true,
            ),
        )

        repository.resetIfNeeded("2026-11-29")

        val reset = repository.getRule(rule.packageName)!!
        assertEquals(0L, reset.elapsedSecondsToday)
        assertEquals("2026-11-29", reset.lastResetDate)
        assertFalse(reset.warningShown)
        assertFalse(reset.limitNotified)
        assertFalse(reset.locked)
    }

    @Test
    fun `same day reset leaves state untouched`() = runBlocking {
        repository.upsert(rule.copy(elapsedSecondsToday = 42L, warningShown = true))
        repository.resetIfNeeded("2026-11-28")
        val unchanged = repository.getRule(rule.packageName)!!
        assertEquals(42L, unchanged.elapsedSecondsToday)
        assertTrue(unchanged.warningShown)
    }

    @Test
    fun `alert flags are persisted independently`() = runBlocking {
        repository.upsert(rule)
        repository.setWarningShown(rule.packageName, true)
        repository.setLimitNotified(rule.packageName, true)
        repository.setLocked(rule.packageName, true)

        val updated = repository.getRule(rule.packageName)!!
        assertTrue(updated.warningShown)
        assertTrue(updated.limitNotified)
        assertTrue(updated.locked)

        repository.clearAlerts(rule.packageName)
        val cleared = repository.getRule(rule.packageName)!!
        assertFalse(cleared.warningShown)
        assertFalse(cleared.limitNotified)
        assertFalse(cleared.locked)
    }

    @Test
    fun `upsert preserves alert flags`() = runBlocking {
        repository.upsert(rule.copy(warningShown = true, locked = true))
        repository.upsert(repository.getRule(rule.packageName)!!.copy(dailyLimitMinutes = 60))
        val updated = repository.getRule(rule.packageName)!!
        assertEquals(60, updated.dailyLimitMinutes)
        assertTrue(updated.warningShown)
        assertTrue(updated.locked)
    }

    @Test
    fun `delete removes the rule`() = runBlocking {
        repository.upsert(rule)
        repository.delete(rule.packageName)
        assertNull(repository.getRule(rule.packageName))
        assertTrue(repository.observeRules().first().isEmpty())
    }

    @Test
    fun `cooldown is persisted`() = runBlocking {
        repository.upsert(rule)
        repository.setCooldown(rule.packageName, 12_345L)
        assertEquals(12_345L, repository.getRule(rule.packageName)?.cooldownUnlockTimestamp)
    }

    @Test
    fun `disabling kick-out releases the lock without clobbering other state`() = runBlocking {
        repository.upsert(
            rule.copy(
                elapsedSecondsToday = 123L,
                kickOutEnabled = true,
                warningShown = true,
                limitNotified = true,
                locked = true,
                cooldownUnlockTimestamp = 9_999L,
            ),
        )

        repository.setKickOut(rule.packageName, enabled = false, unlockAtMillis = 0L)

        val updated = repository.getRule(rule.packageName)!!
        assertFalse(updated.kickOutEnabled)
        assertFalse(updated.locked)
        assertEquals(0L, updated.cooldownUnlockTimestamp)
        assertEquals(123L, updated.elapsedSecondsToday)
        assertTrue(updated.warningShown)
        assertTrue(updated.limitNotified)
    }

    @Test
    fun `enabling kick-out keeps an existing lock`() = runBlocking {
        repository.upsert(rule.copy(locked = true))
        repository.setKickOut(rule.packageName, enabled = true, unlockAtMillis = 5_000L)
        val updated = repository.getRule(rule.packageName)!!
        assertTrue(updated.kickOutEnabled)
        assertTrue(updated.locked)
        assertEquals(5_000L, updated.cooldownUnlockTimestamp)
    }
}
