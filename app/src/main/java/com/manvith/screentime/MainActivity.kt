package com.manvith.screentime
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.manvith.screentime.core.designsystem.theme.ScreenTimeTheme
import com.manvith.screentime.core.navigation.ScreenTimeNavHost
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent { ScreenTimeTheme { ScreenTimeNavHost() } }
    }
}
