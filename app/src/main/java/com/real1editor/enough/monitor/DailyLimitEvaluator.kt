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
        return if (elapsedSeconds >= rule.warningThresholdSeconds) {
            LimitOutcome.WARNING
        } else {
            LimitOutcome.NONE
        }
    }
}
