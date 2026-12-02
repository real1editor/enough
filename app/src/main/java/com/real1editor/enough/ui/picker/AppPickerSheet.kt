package com.real1editor.enough.ui.picker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import com.real1editor.enough.R
import com.real1editor.enough.data.model.LaunchableApp
import com.real1editor.enough.ui.components.AppIconAvatar
import com.real1editor.enough.ui.components.EnoughCard
import com.real1editor.enough.ui.components.StatusTone
import com.real1editor.enough.ui.theme.AccentStrong
import com.real1editor.enough.ui.theme.Border
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.SurfaceElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerSheet(
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onPick: (LaunchableApp) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, apps) {
        if (query.isBlank()) {
            apps
        } else {
            apps.filter {
                it.appName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.picker_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentStrong,
                    unfocusedBorderColor = Border,
                    focusedLabelColor = AccentStrong,
                    unfocusedLabelColor = Muted,
                    cursorColor = AccentStrong,
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground,
                ),
            )

            if (filtered.isEmpty()) {
                EnoughCard(
                    modifier = Modifier.padding(top = 16.dp),
                    contentPadding = 20.dp,
                ) {
                    Text(
                        text = stringResource(R.string.picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                }
                return@Column
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onPick(app) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppIconAvatar(
                            packageName = app.packageName,
                            glyph = app.appName.take(1).ifBlank { "·" }.uppercase(),
                            tone = StatusTone.Accent,
                            size = 40.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = OnBackground,
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleLarge,
                            color = Muted,
                        )
                    }
                    HorizontalDivider(color = Border)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPickerSheetPreview() {
    EnoughTheme {
        AppPickerSheet(
            apps = listOf(
                LaunchableApp("com.zhiliaoapp.musically", "TikTok"),
                LaunchableApp("com.instagram.android", "Instagram"),
            ),
            onDismiss = {},
            onPick = {},
        )
    }
}
