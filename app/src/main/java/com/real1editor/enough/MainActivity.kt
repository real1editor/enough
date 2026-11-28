package com.real1editor.enough

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.real1editor.enough.service.UsageTrackerService
import com.real1editor.enough.ui.dashboard.HomeScreen
import com.real1editor.enough.ui.dashboard.HomeViewModel
import com.real1editor.enough.ui.theme.EnoughTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.refreshPermissions() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = (application as EnoughApplication).container

        setContent {
            EnoughTheme {
                val state by viewModel.uiState.collectAsState()
                val apps = remember { container.appLabelResolver.launchableApps() }

                HomeScreen(
                    state = state,
                    apps = apps,
                    onAddApp = { app -> viewModel.addApp(app) },
                    onRemoveApp = { packageName -> viewModel.removeApp(packageName) },
                    onLimitChange = { packageName, minutes ->
                        viewModel.setLimit(packageName, minutes)
                    },
                    onToggleKickOut = viewModel::toggleKickOut,
                    onMonitoringChange = { enabled -> viewModel.setMonitoring(enabled) },
                    onOpenUsageAccess = {
                        startActivity(container.permissionManager.usageAccessIntent())
                    },
                    onOpenOverlay = {
                        startActivity(container.permissionManager.overlayIntent())
                    },
                    onRequestNotifications = { requestNotificationPermission() },
                    onTestBlocker = { launchTestBlocker() },
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !container.permissionManager.hasNotifications()
        ) {
            requestNotificationPermission()
        }
        viewModel.startMonitoringIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissions()
        viewModel.startMonitoringIfNeeded()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshPermissions()
        }
    }

    private fun launchTestBlocker() {
        startActivity(Intent(this, BlockerActivity::class.java).apply {
            putExtra(BlockerActivity.EXTRA_APP_NAME, "TikTok")
            putExtra(BlockerActivity.EXTRA_PACKAGE_NAME, "com.zhiliaoapp.musically")
            putExtra(BlockerActivity.EXTRA_MINUTES, 30)
            putExtra(BlockerActivity.EXTRA_SECONDS, 31L * 60)
        })
    }
}
