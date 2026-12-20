package com.manvith.dopaminediet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.manvith.dopaminediet.core.designsystem.theme.DopamineDietTheme
import com.manvith.dopaminediet.platform.permission.PermissionManager
import com.manvith.dopaminediet.ui.navigation.DopamineDietNavHost
import com.manvith.dopaminediet.ui.onboarding.PermissionStartupGate
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var permissionManager: PermissionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DopamineDietTheme {
                PermissionStartupGate(permissionManager = permissionManager) {
                    DopamineDietNavHost()
                }
            }
        }
    }
}
