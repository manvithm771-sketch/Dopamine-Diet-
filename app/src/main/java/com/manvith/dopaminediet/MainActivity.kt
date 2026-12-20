package com.manvith.dopaminediet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import com.manvith.dopaminediet.core.designsystem.theme.DopamineDietTheme
import com.manvith.dopaminediet.core.navigation.DopamineDietNavHost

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
