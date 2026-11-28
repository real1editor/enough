package com.real1editor.enough.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.real1editor.enough.EnoughApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Restarts monitoring after boot / app update, respecting the user's toggle. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESTART_ACTIONS) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val container = (appContext as EnoughApplication).container
                if (container.settings.monitoringEnabled.first() &&
                    container.permissionManager.hasUsageAccess()
                ) {
                    UsageTrackerService.start(appContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val RESTART_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
