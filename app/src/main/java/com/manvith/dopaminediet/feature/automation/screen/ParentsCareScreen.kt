package com.manvith.dopaminediet.feature.automation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Entry point for the Remindo Parents Care feature.
 *
 * UI and local device-to-device communication will be implemented in later steps.
 */
@Composable
fun ParentsCareScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Parents Care")
    }
}
