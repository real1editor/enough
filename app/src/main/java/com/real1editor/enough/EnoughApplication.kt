package com.real1editor.enough

import android.app.Application
import com.real1editor.enough.blocker.BlockerCoordinator
import com.real1editor.enough.data.datastore.SettingsDataStore
import com.real1editor.enough.data.db.AppDatabase
import com.real1editor.enough.data.repository.RoomTrackedAppRepository
import com.real1editor.enough.data.repository.TrackedAppRepository
import com.real1editor.enough.monitor.BlockerLauncher
import com.real1editor.enough.monitor.UsageEventPoller
import com.real1editor.enough.permission.PermissionManager
import com.real1editor.enough.service.NotificationHelper
import com.real1editor.enough.util.AppLabelResolver

class EnoughApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency container; no DI framework needed for this app's size. */
class AppContainer(context: Application) {
    private val appContext = context.applicationContext

    val repository: TrackedAppRepository =
        RoomTrackedAppRepository(AppDatabase.get(appContext).trackedAppDao())
    val settings = SettingsDataStore(appContext)
    val notificationHelper = NotificationHelper(appContext)
    val usageEventPoller = UsageEventPoller(appContext)
    val blockerLauncher = BlockerLauncher(appContext)
    val blockerCoordinator = BlockerCoordinator()
    val permissionManager = PermissionManager(appContext)
    val appLabelResolver = AppLabelResolver(appContext)
}
