package com.real1editor.enough.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.real1editor.enough.R
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.ui.components.BudgetPicker
import com.real1editor.enough.ui.components.EnoughCard
import com.real1editor.enough.ui.components.EnoughSecondaryButton
import com.real1editor.enough.ui.components.GlyphAvatar
import com.real1editor.enough.ui.components.StatusPill
import com.real1editor.enough.ui.components.StatusTone
import com.real1editor.enough.ui.components.TabularText
import com.real1editor.enough.ui.components.UsageProgress
import com.real1editor.enough.ui.components.statusColor
import com.real1editor.enough.ui.theme.Coral
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.SurfaceElevated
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
    val tone = when {
        elapsed >= rule.limitSeconds -> StatusTone.Blocked
        elapsed >= rule.warningThresholdSeconds -> StatusTone.Pending
        else -> StatusTone.Active
    }

    EnoughCard(
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlyphAvatar(
                glyph = rule.appName.take(1).ifBlank { "·" }.uppercase(),
                tone = tone,
                size = 46.dp,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            ) {
                Text(
                    text = rule.appName,
                    style = MaterialTheme.typography.titleLarge,
                    color = OnBackground,
                )
                Text(
                    text = rule.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            TextButton(onClick = onRemove) {
                Text(
                    text = stringResource(R.string.card_remove),
                    color = Coral,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.blocker_time_spent),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(
                    text = stringResource(
                        when (tone) {
                            StatusTone.Blocked -> R.string.blocker_status
                            StatusTone.Pending -> R.string.permission_needed_label
                            else -> R.string.home_guard_active
                        },
                    ),
                    tone = tone,
                )
            }
            TabularText(
                text = TimeUtils.formatElapsed(elapsed),
                style = MaterialTheme.typography.headlineMedium,
                color = statusColor(tone),
            )
            UsageProgress(progress = progress, tone = tone)

            TabularText(
                text = stringResource(R.string.card_budget, rule.dailyLimitMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        // Kick-Out and its budget control belong to the same control group, so
        // they sit closer together than the surrounding content sections.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.card_kickout),
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBackground,
                    )
                    if (cooldownSeconds > 0) {
                        TabularText(
                            text = stringResource(R.string.card_cooldown, cooldownSeconds),
                            style = MaterialTheme.typography.bodySmall,
                            color = statusColor(StatusTone.Pending),
                        )
                    }
                }
                Switch(
                    checked = rule.kickOutEnabled,
                    onCheckedChange = { enable ->
                        blockedAttempt = onToggleKickOut(enable) > 0L
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnBackground,
                        checkedTrackColor = statusColor(StatusTone.Active),
                        uncheckedThumbColor = Muted,
                        uncheckedTrackColor = SurfaceElevated,
                    ),
                )
            }

            EnoughSecondaryButton(
                text = stringResource(
                    if (expanded) R.string.card_hide_budget else R.string.card_edit_budget,
                ),
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (expanded) {
            BudgetPicker(minutes = rule.dailyLimitMinutes, onChange = onLimitChange)
        }
    }

    if (showCooldownDialog) {
        AlertDialog(
            onDismissRequest = { blockedAttempt = false },
            containerColor = SurfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.cooldown_title),
                    color = OnBackground,
                )
            },
            text = {
                Text(
                    text = pluralStringResource(
                        R.plurals.cooldown_message,
                        count = cooldownSeconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                        cooldownSeconds,
                    ),
                    color = Muted,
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

@Preview(showBackground = true)
@Composable
private fun TrackedAppCardPreview() {
    EnoughTheme {
        androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
            TrackedAppCard(
                rule = TrackedAppRule(
                    packageName = "com.example.app",
                    appName = "Example",
                    dailyLimitMinutes = 60,
                    elapsedSecondsToday = 31 * 60L,
                    kickOutEnabled = true,
                ),
                nowMillis = 0L,
                onRemove = {},
                onLimitChange = {},
                onToggleKickOut = { 0L },
            )
        }
    }
}
