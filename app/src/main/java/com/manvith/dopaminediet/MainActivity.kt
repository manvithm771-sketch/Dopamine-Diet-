package com.manvith.dopaminediet
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.manvith.dopaminediet.core.designsystem.theme.DopamineDietTheme
import com.manvith.dopaminediet.core.navigation.DopamineDietNavHost
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent { DopamineDietTheme { DopamineDietNavHost() } }
    }
}
