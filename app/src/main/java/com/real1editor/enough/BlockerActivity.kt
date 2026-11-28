package com.real1editor.enough

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.real1editor.enough.ui.theme.Accent
import com.real1editor.enough.ui.theme.Background
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.Surface
import com.real1editor.enough.ui.theme.Warning
import com.real1editor.enough.util.TimeUtils

/**
 * Full-screen, non-dismissible interception surface shown over the app whose
 * daily budget has been spent. Only the "Exit to Home" action finishes it.
 */
class BlockerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName = intent.getStringExtra(EXTRA_APP_NAME).orEmpty()
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val limitMinutes = intent.getIntExtra(EXTRA_MINUTES, 0)
        val elapsedSeconds = intent.getLongExtra(EXTRA_SECONDS, 0L)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            EnoughTheme {
                BlockerScreen(
                    appName = appName,
                    packageName = packageName,
                    limitMinutes = limitMinutes,
                    elapsedSeconds = elapsedSeconds,
                    onExitHome = ::exitToHome,
                )
            }
        }
    }

    private fun exitToHome() {
        val home = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(home)
        finish()
    }

    companion object {
        const val EXTRA_APP_NAME = "extra_app_name"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_MINUTES = "extra_minutes"
        const val EXTRA_SECONDS = "extra_seconds"
    }
}

@Composable
private fun BlockerScreen(
    appName: String,
    packageName: String,
    limitMinutes: Int,
    elapsedSeconds: Long,
    onExitHome: () -> Unit,
) {
    // Consume the system back gesture: there is intentionally no dismiss affordance.
    BackHandler(enabled = true) { /* no-op */ }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Warning.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "⏱", fontSize = 44.sp)
            }

            Text(
                text = stringResource(R.string.blocker_title),
                style = MaterialTheme.typography.displaySmall,
                color = OnBackground,
                textAlign = TextAlign.Center,
            )

            val message = if (appName.isNotBlank() && limitMinutes > 0) {
                pluralStringResource(
                    R.plurals.blocker_message,
                    count = limitMinutes,
                    limitMinutes,
                    appName,
                )
            } else {
                stringResource(R.string.blocker_message_unknown)
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = Muted,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.blocker_time_spent),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
                Text(
                    text = TimeUtils.formatElapsed(elapsedSeconds),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Warning,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onExitHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = OnBackground,
                ),
            ) {
                Text(text = stringResource(R.string.blocker_exit_home))
            }

            Text(
                text = stringResource(R.string.blocker_footer),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
