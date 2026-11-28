package com.real1editor.enough.monitor

import com.real1editor.enough.data.model.TrackedAppRule

enum class LimitOutcome {
    NONE,
    WARNING,
    LIMIT_REACHED,
}

object DailyLimitEvaluator {

    fun evaluate(rule: TrackedAppRule, elapsedSeconds: Long): LimitOutcome {
        if (elapsedSeconds >= rule.limitSeconds) return LimitOutcome.LIMIT_REACHED

        val warnPercent = rule.warnAtPercent.coerceIn(1, 99)
        val warnAt = rule.limitSeconds * warnPercent / 100
        return if (warnPercent > 0 && elapsedSeconds >= warnAt) {
            LimitOutcome.WARNING
        } else {
            LimitOutcome.NONE
        }
    }
}
