package com.real1editor.enough.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.real1editor.enough.data.model.LaunchableApp

class AppLabelResolver(private val context: Context) {

    fun labelFor(packageName: String): String = try {
        val info = context.packageManager.getApplicationInfo(packageName, 0)
        context.packageManager.getApplicationLabel(info).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        packageName
    }

    fun launchableApps(): List<LaunchableApp> {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = context.packageManager.queryIntentActivities(query, 0)
        return activities
            .mapNotNull { info ->
                val packageName = info.activityInfo.packageName
                if (packageName == context.packageName) return@mapNotNull null
                val label = info.loadLabel(context.packageManager).toString()
                LaunchableApp(packageName, label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }
}
