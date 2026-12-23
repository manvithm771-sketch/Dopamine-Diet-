package com.manvith.dopaminediet.platform.appblocking

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.manvith.dopaminediet.ui.dashboard.screentime.BlockedAppScreen
import com.manvith.dopaminediet.ui.theme.DopamineDietTheme

class BlockedAppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                returnToHome()
            }
        })
        showBlockedApp(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        showBlockedApp(intent)
    }

    private fun showBlockedApp(blockIntent: Intent) {
        val packageName = blockIntent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val appName = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault("This app")

        setContent {
            DopamineDietTheme {
                BlockedAppScreen(appName = appName) {
                    returnToHome()
                }
            }
        }
    }

    private fun returnToHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_blocked_package_name"
    }
}
