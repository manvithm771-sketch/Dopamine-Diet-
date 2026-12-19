package com.manvith.screentime.core.designsystem.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
private val AppColorScheme = lightColorScheme(primary = Primary, onPrimary = OnPrimary, secondary = Secondary, background = Background, surface = Surface, onSurface = OnSurface)
@Composable
fun ScreenTimeTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = AppColorScheme, content = content) }
