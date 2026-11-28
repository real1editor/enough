package com.real1editor.enough.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.real1editor.enough.EnoughApplication
import com.real1editor.enough.data.datastore.SettingsDataStore
import com.real1editor.enough.data.model.LaunchableApp
import com.real1editor.enough.data.model.PermissionState
import com.real1editor.enough.data.model.TrackedAppRule
import com.real1editor.enough.service.UsageTrackerService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val rules: List<TrackedAppRule> = emptyList(),
    val permissions: PermissionState = PermissionState(),
    val monitoringEnabled: Boolean = true,
    val cooldownSeconds: Int = SettingsDataStore.DEFAULT_COOLDOWN_SECONDS,
    val nowMillis: Long = 0L,
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as EnoughApplication).container
    private val permissions = MutableStateFlow(container.permissionManager.currentState())

    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    val uiState = combine(
        container.repository.observeRules(),
        container.settings.monitoringEnabled,
        container.settings.cooldownSeconds,
        permissions,
        clock,
    ) { rules, monitoring, cooldown, permissionState, now ->
        HomeUiState(
            rules = rules,
            permissions = permissionState,
            monitoringEnabled = monitoring,
            cooldownSeconds = cooldown,
            nowMillis = now,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), HomeUiState())

    fun refreshPermissions() {
        permissions.value = container.permissionManager.currentState()
    }

    fun startMonitoringIfNeeded() {
        if (uiState.value.monitoringEnabled && uiState.value.permissions.usageAccess) {
            UsageTrackerService.start(getApplication())
        }
    }

    fun setMonitoring(enabled: Boolean) = viewModelScope.launch {
        container.settings.setMonitoringEnabled(enabled)
        if (enabled) {
            UsageTrackerService.start(getApplication())
        } else {
            getApplication<Application>().stopService(
                android.content.Intent(getApplication(), UsageTrackerService::class.java),
            )
        }
    }

    fun addApp(app: LaunchableApp) = viewModelScope.launch {
        container.repository.upsert(
            TrackedAppRule(
                packageName = app.packageName,
                appName = app.appName,
                dailyLimitMinutes = DEFAULT_LIMIT_MINUTES,
                lastResetDate = LocalDate.now().toString(),
            ),
        )
    }

    fun removeApp(packageName: String) = viewModelScope.launch {
        // Deleting the rule also removes its persisted lock/alerts.
        container.repository.delete(packageName)
    }

    fun setLimit(packageName: String, minutes: Int) = viewModelScope.launch {
        val rule = container.repository.getRule(packageName) ?: return@launch
        container.repository.upsert(
            rule.copy(dailyLimitMinutes = minutes.coerceIn(1, 600)),
        )
    }

    /**
     * Applies a Kick-Out toggle. Enabling starts the friction cooldown so it
     * cannot be immediately disabled mid-binge; disabling during that window is
     * rejected. Returns remaining seconds (0 means the change was applied).
     */
    fun toggleKickOut(rule: TrackedAppRule, enable: Boolean): Long {
        if (!enable && !container.blockerCoordinator.canToggleKickOut(rule)) {
            return container.blockerCoordinator.remainingCooldownSeconds(rule)
        }

        viewModelScope.launch {
            // Re-read before writing so a stale UI snapshot cannot clobber usage
            // or alert state written by the monitoring service in the meantime.
            val current = container.repository.getRule(rule.packageName) ?: return@launch
            if (!enable && !container.blockerCoordinator.canToggleKickOut(current)) {
                return@launch
            }
            val unlockAt = if (enable) {
                System.currentTimeMillis() + uiState.value.cooldownSeconds * 1_000L
            } else {
                0L
            }
            container.repository.setKickOut(rule.packageName, enable, unlockAt)
        }
        return 0L
    }

    companion object {
        private const val DEFAULT_LIMIT_MINUTES = 30
    }
}
