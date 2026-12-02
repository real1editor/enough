package com.real1editor.enough.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.real1editor.enough.BuildConfig
import com.real1editor.enough.R
import com.real1editor.enough.data.model.LaunchableApp
import com.real1editor.enough.data.model.PermissionState
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.ui.components.EnoughCard
import com.real1editor.enough.ui.components.EnoughPrimaryButton
import com.real1editor.enough.ui.components.GlyphAvatar
import com.real1editor.enough.ui.components.SectionHeading
import com.real1editor.enough.ui.components.StatusPill
import com.real1editor.enough.ui.components.StatusTone
import com.real1editor.enough.ui.components.statusColor
import com.real1editor.enough.ui.onboarding.PermissionOnboardingCard
import com.real1editor.enough.ui.picker.AppPickerSheet
import com.real1editor.enough.ui.theme.Background
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.SurfaceElevated

@Composable
fun HomeScreen(
    state: HomeUiState,
    apps: List<LaunchableApp>,
    onAddApp: (LaunchableApp) -> Unit,
    onRemoveApp: (String) -> Unit,
    onLimitChange: (String, Int) -> Unit,
    onToggleKickOut: (TrackedAppRule, Boolean) -> Long,
    onMonitoringChange: (Boolean) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onTestBlocker: () -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }
    // Only warn when a rule actually relies on Kick-Out; monitoring alone does
    // not need overlay access. Monitoring preconditions are intentionally unchanged.
    val needsOverlayForKickOut = !state.permissions.overlay &&
        state.rules.any { it.kickOutEnabled }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = OnBackground,
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(
                        if (state.monitoringEnabled) R.string.home_monitoring_on
                        else R.string.home_monitoring_off,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.monitoringEnabled) {
                        statusColor(StatusTone.Active)
                    } else {
                        Muted
                    },
                )
                Switch(
                    checked = state.monitoringEnabled,
                    onCheckedChange = onMonitoringChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnBackground,
                        checkedTrackColor = statusColor(StatusTone.Active),
                        uncheckedThumbColor = Muted,
                        uncheckedTrackColor = SurfaceElevated,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        PermissionOnboardingCard(
            state = state.permissions,
            onOpenUsageAccess = onOpenUsageAccess,
            onOpenOverlay = onOpenOverlay,
            onRequestNotifications = onRequestNotifications,
        )

        if (needsOverlayForKickOut) {
            Spacer(modifier = Modifier.height(16.dp))
            EnoughCard {
                StatusPill(
                    text = stringResource(R.string.overlay_guard_banner_title),
                    tone = StatusTone.Pending,
                )
                Text(
                    text = stringResource(R.string.overlay_guard_banner_detail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
                TextButton(
                    onClick = onOpenOverlay,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.overlay_guard_banner_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionHeading(
            title = stringResource(R.string.home_tracked_apps),
            subtitle = stringResource(R.string.home_add_app_subtitle),
        )

        Spacer(modifier = Modifier.height(16.dp))
        EnoughPrimaryButton(
            text = stringResource(R.string.home_add_app),
            glyph = "＋",
            onClick = { showPicker = true },
        )

        // Debug-only verification hook. Never compiled into the release UI.
        if (BuildConfig.DEBUG) {
            DebugBlockerTrigger(onClick = onTestBlocker)
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.rules.isEmpty()) {
                item {
                    EnoughCard(contentPadding = 24.dp) {
                        GlyphAvatar(glyph = "✦", tone = StatusTone.Accent, size = 52.dp)
                        Text(
                            text = stringResource(R.string.home_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = OnBackground,
                        )
                        Text(
                            text = stringResource(R.string.home_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                        )
                    }
                }
            }
            items(state.rules, key = { it.packageName }) { rule ->
                TrackedAppCard(
                    rule = rule,
                    nowMillis = state.nowMillis,
                    overlayGranted = state.permissions.overlay,
                    onGrantOverlay = onOpenOverlay,
                    onRemove = { onRemoveApp(rule.packageName) },
                    onLimitChange = { minutes -> onLimitChange(rule.packageName, minutes) },
                    onToggleKickOut = { enable -> onToggleKickOut(rule, enable) },
                )
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showPicker) {
        AppPickerSheet(
            apps = apps,
            onDismiss = { showPicker = false },
            onPick = { app ->
                onAddApp(app)
                showPicker = false
            },
        )
    }
}

@Composable
private fun DebugBlockerTrigger(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.home_test_blocker))
            Text(
                text = stringResource(R.string.home_test_blocker_caption),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    EnoughTheme {
        HomeScreen(
            state = HomeUiState(
                rules = listOf(
                    TrackedAppRule(
                        packageName = "com.example.app",
                        appName = "Example",
                        dailyLimitMinutes = 60,
                        elapsedSecondsToday = 12 * 60L,
                        kickOutEnabled = true,
                    ),
                ),
                permissions = PermissionState(),
                monitoringEnabled = true,
            ),
            apps = emptyList(),
            onAddApp = {},
            onRemoveApp = {},
            onLimitChange = { _, _ -> },
            onToggleKickOut = { _, _ -> 0L },
            onMonitoringChange = {},
            onOpenUsageAccess = {},
            onOpenOverlay = {},
            onRequestNotifications = {},
            onTestBlocker = {},
        )
    }
}
