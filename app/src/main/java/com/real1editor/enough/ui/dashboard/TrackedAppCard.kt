package com.real1editor.enough.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.real1editor.enough.R
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.ui.components.BudgetPicker
import com.real1editor.enough.ui.theme.Accent
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.Surface
import com.real1editor.enough.ui.theme.Warning
import com.real1editor.enough.util.TimeUtils

@Composable
fun TrackedAppCard(
    rule: TrackedAppRule,
    nowMillis: Long,
    onRemove: () -> Unit,
    onLimitChange: (Int) -> Unit,
    onToggleKickOut: (Boolean) -> Long,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var blockedAttempt by remember { mutableStateOf(false) }

    val cooldownSeconds = if (rule.kickOutEnabled) {
        ((rule.cooldownUnlockTimestamp - nowMillis) / 1_000L).coerceAtLeast(0L)
    } else {
        0L
    }
    // Only surface the dialog when the user actually tried to disable Kick-Out
    // too early; merely having an active cooldown should not block the UI.
    val showCooldownDialog = blockedAttempt && cooldownSeconds > 0L

    val elapsed = rule.elapsedSecondsToday
    val progress = if (rule.limitSeconds > 0) {
        (elapsed.toFloat() / rule.limitSeconds).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(20.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = rule.appName, style = MaterialTheme.typography.titleMedium)
                Text(text = rule.packageName, style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            TextButton(onClick = onRemove) {
                Text(stringResource(R.string.card_remove), color = Warning)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(
                R.string.card_usage,
                TimeUtils.formatElapsed(elapsed),
                rule.dailyLimitMinutes,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = if (progress >= 1f) Warning else Accent,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.card_kickout),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (cooldownSeconds > 0) {
                    Text(
                        text = stringResource(R.string.card_cooldown, cooldownSeconds),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warning,
                    )
                }
            }
            Switch(
                checked = rule.kickOutEnabled,
                onCheckedChange = { enable ->
                    blockedAttempt = onToggleKickOut(enable) > 0L
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = { expanded = !expanded }) {
            Text(
                text = if (expanded) {
                    stringResource(R.string.card_hide_budget)
                } else {
                    stringResource(R.string.card_edit_budget)
                },
            )
        }

        if (expanded) {
            BudgetPicker(minutes = rule.dailyLimitMinutes, onChange = onLimitChange)
        }
    }

    if (showCooldownDialog) {
        AlertDialog(
            onDismissRequest = { blockedAttempt = false },
            title = { Text(stringResource(R.string.cooldown_title)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.cooldown_message,
                        count = cooldownSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                        cooldownSeconds,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = { blockedAttempt = false }) {
                    Text(stringResource(R.string.cooldown_ok))
                }
            },
        )
    }
}
