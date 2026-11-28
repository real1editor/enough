package com.real1editor.enough.ui.onboarding

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.real1editor.enough.R
import com.real1editor.enough.data.model.PermissionState
import com.real1editor.enough.ui.theme.Surface
import com.real1editor.enough.ui.theme.Success
import com.real1editor.enough.ui.theme.Warning

@Composable
fun PermissionOnboardingCard(
    state: PermissionState,
    onOpenSettings: (Intent) -> Unit,
    onRequestNotifications: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(20.dp))
            .padding(18.dp),
    ) {
        if (state.allGranted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "●", color = Success)
                Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                Text(
                    text = stringResource(R.string.permission_ready),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            return@Column
        }

        Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))

        PermissionRow(
            label = stringResource(R.string.permission_usage_access),
            granted = state.usageAccess,
            onClick = { onOpenSettings(Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
        )
        PermissionRow(
            label = stringResource(R.string.permission_overlay),
            granted = state.overlay,
            onClick = {
                onOpenSettings(
                    Intent(
                        android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:${context.packageName}"),
                    ),
                )
            },
        )
        PermissionRow(
            label = stringResource(R.string.permission_notifications),
            granted = state.notifications,
            onClick = onRequestNotifications,
        )
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (granted) Success else Warning,
        )
        if (!granted) {
            OutlinedButton(onClick = onClick) {
                Text(text = stringResource(R.string.permission_grant))
            }
        }
    }
}
