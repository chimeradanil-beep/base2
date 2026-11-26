package com.appblock.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val Bg = Color(0xFF0F1218)
    val Surface = Color(0xFF171B23)
    val SurfaceHigh = Color(0xFF1F2430)
    val Accent = Color(0xFF9DB4FF)
    val Ok = Color(0xFF7BD9A5)
    val Warn = Color(0xFFF2B16B)
    val Text = Color(0xFFE8EAF0)
    val Muted = Color(0xFF8E96A8)
}

private val Scheme = darkColorScheme(
    primary = AppColors.Accent,
    onPrimary = Color(0xFF0F1218),
    background = AppColors.Bg,
    onBackground = AppColors.Text,
    surface = AppColors.Surface,
    onSurface = AppColors.Text,
    surfaceVariant = AppColors.SurfaceHigh,
    onSurfaceVariant = AppColors.Muted,
    outline = Color(0xFF2B3140),
)

@Composable
fun AppblockTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
