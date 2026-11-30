package com.real1editor.enough.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.real1editor.enough.R
import com.real1editor.enough.data.model.PermissionState
import com.real1editor.enough.ui.components.EnoughCard
import com.real1editor.enough.ui.components.EnoughSecondaryButton
import com.real1editor.enough.ui.components.GlyphAvatar
import com.real1editor.enough.ui.components.SectionHeading
import com.real1editor.enough.ui.components.StatusPill
import com.real1editor.enough.ui.components.StatusTone
import com.real1editor.enough.ui.components.statusColor
import com.real1editor.enough.ui.theme.Background
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground

@Composable
fun PermissionOnboardingCard(
    state: PermissionState,
    onOpenUsageAccess: () -> Unit,
    onOpenOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
) {
    if (state.allGranted) {
        EnoughCard(
            contentPadding = 20.dp,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlyphAvatar(glyph = "✓", tone = StatusTone.Active, size = 46.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.permission_ready),
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBackground,
                    )
                    Text(
                        text = stringResource(R.string.permission_ready_caption),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
            StatusPill(
                text = stringResource(R.string.permission_granted_label),
                tone = StatusTone.Active,
            )
        }
        return
    }

    EnoughCard(
        contentPadding = 20.dp,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeading(
            title = stringResource(R.string.permission_title),
            subtitle = stringResource(R.string.permission_pending_caption),
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PermissionRow(
                glyph = "⏱",
                label = stringResource(R.string.permission_usage_access),
                detail = stringResource(R.string.permission_usage_access_detail),
                granted = state.usageAccess,
                onClick = onOpenUsageAccess,
            )
            PermissionRow(
                glyph = "▣",
                label = stringResource(R.string.permission_overlay),
                detail = stringResource(R.string.permission_overlay_detail),
                granted = state.overlay,
                onClick = onOpenOverlay,
            )
            PermissionRow(
                glyph = "◉",
                label = stringResource(R.string.permission_notifications),
                detail = stringResource(R.string.permission_notifications_detail),
                granted = state.notifications,
                onClick = onRequestNotifications,
            )
        }
    }
}

@Composable
private fun PermissionRow(
    glyph: String,
    label: String,
    detail: String,
    granted: Boolean,
    onClick: () -> Unit,
) {
    val tone = if (granted) StatusTone.Active else StatusTone.Pending
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GlyphAvatar(glyph = glyph, tone = tone, size = 42.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = OnBackground,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Text(
                text = stringResource(
                    if (granted) R.string.permission_granted_label
                    else R.string.permission_needed_label,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = statusColor(tone),
            )
        }
        if (!granted) {
            EnoughSecondaryButton(
                text = stringResource(R.string.permission_grant),
                onClick = onClick,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionReadyPreview() {
    EnoughTheme {
        Box(Modifier.padding(16.dp)) {
            PermissionOnboardingCard(
                state = PermissionState(true, true, true),
                onOpenUsageAccess = {},
                onOpenOverlay = {},
                onRequestNotifications = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionPendingPreview() {
    EnoughTheme {
        Box(
            Modifier
                .background(Background)
                .padding(16.dp),
        ) {
            PermissionOnboardingCard(
                state = PermissionState(usageAccess = true),
                onOpenUsageAccess = {},
                onOpenOverlay = {},
                onRequestNotifications = {},
            )
        }
    }
}
