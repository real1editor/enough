package com.real1editor.enough.monitor

import android.content.Context
import android.content.Intent
import com.real1editor.enough.BlockerActivity

/** Opens the blocker as a new task on top of whichever app is foreground. */
class BlockerLauncher(private val context: Context) {

    fun show(packageName: String, appName: String, limitMinutes: Int, elapsedSeconds: Long) {
        val intent = Intent(context, BlockerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(BlockerActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(BlockerActivity.EXTRA_APP_NAME, appName)
            putExtra(BlockerActivity.EXTRA_MINUTES, limitMinutes)
            putExtra(BlockerActivity.EXTRA_SECONDS, elapsedSeconds)
        }
        context.startActivity(intent)
    }
}
