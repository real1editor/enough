package com.real1editor.enough.monitor

import com.real1editor.enough.data.model.TrackedAppRule
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyLimitEvaluatorTest {

    private val rule = TrackedAppRule(
        packageName = "com.example.video",
        appName = "Video",
        dailyLimitMinutes = 30,
    )

    @Test
    fun `returns NONE before the warning threshold`() {
        assertEquals(LimitOutcome.NONE, DailyLimitEvaluator.evaluate(rule, 1_439L))
    }

    @Test
    fun `returns WARNING exactly at the threshold`() {
        assertEquals(LimitOutcome.WARNING, DailyLimitEvaluator.evaluate(rule, 1_440L))
    }

    @Test
    fun `returns WARNING between threshold and limit`() {
        assertEquals(LimitOutcome.WARNING, DailyLimitEvaluator.evaluate(rule, 1_700L))
    }

    @Test
    fun `returns LIMIT_REACHED exactly at the limit`() {
        assertEquals(LimitOutcome.LIMIT_REACHED, DailyLimitEvaluator.evaluate(rule, 1_800L))
    }

    @Test
    fun `returns LIMIT_REACHED past the limit`() {
        assertEquals(LimitOutcome.LIMIT_REACHED, DailyLimitEvaluator.evaluate(rule, 3_600L))
    }

    @Test
    fun `honours a custom warning percentage`() {
        val custom = rule.copy(warnAtPercent = 50)
        assertEquals(LimitOutcome.NONE, DailyLimitEvaluator.evaluate(custom, 899L))
        assertEquals(LimitOutcome.WARNING, DailyLimitEvaluator.evaluate(custom, 900L))
    }
}
