package com.manvith.dopaminediet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.manvith.dopaminediet.core.designsystem.theme.DopamineDietTheme
import com.manvith.dopaminediet.ui.navigation.DopamineDietNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DopamineDietTheme {
                DopamineDietNavHost()
            }
        }
    }
}
