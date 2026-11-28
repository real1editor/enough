package com.real1editor.enough.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.real1editor.enough.BuildConfig
import com.real1editor.enough.R
import com.real1editor.enough.data.model.LaunchableApp
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.ui.onboarding.PermissionOnboardingCard
import com.real1editor.enough.ui.picker.AppPickerSheet
import com.real1editor.enough.ui.theme.Accent
import com.real1editor.enough.ui.theme.Background
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.Success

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = OnBackground,
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (state.monitoringEnabled) {
                        stringResource(R.string.home_monitoring_on)
                    } else {
                        stringResource(R.string.home_monitoring_off)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.monitoringEnabled) Success else Muted,
                )
                Switch(
                    checked = state.monitoringEnabled,
                    onCheckedChange = onMonitoringChange,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        PermissionOnboardingCard(
            state = state.permissions,
            onOpenUsageAccess = onOpenUsageAccess,
            onOpenOverlay = onOpenOverlay,
            onRequestNotifications = onRequestNotifications,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showPicker = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = OnBackground,
            ),
        ) {
            Text(stringResource(R.string.home_add_app))
        }

        // Slice 1 verification hook: only present in debug builds so the
        // release app never exposes a manual way to trigger the blocker.
        if (BuildConfig.DEBUG) {
            TextButton(
                onClick = onTestBlocker,
                modifier = Modifier.fillMaxWidth(),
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

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.rules.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.home_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Muted,
                        modifier = Modifier.padding(vertical = 32.dp),
                    )
                }
            }
            items(state.rules, key = { it.packageName }) { rule ->
                TrackedAppCard(
                    rule = rule,
                    nowMillis = state.nowMillis,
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
